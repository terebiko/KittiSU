package anhiutangerinee.kittisu.data.theme

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FilterInputStream
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.crypto.Cipher
import javax.crypto.CipherOutputStream
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Pure JVM + Android compatible codec for FinaSU / FolkPatch `.fpt` theme packages
 * and online store index parsing (`https://folk.mysqil.com/api/themes`).
 *
 * Binary wire format of `.fpt`:
 *   [16-byte random IV][AES-256-CBC (PKCS5Padding) ciphertext of a flat ZIP]
 *   AES key = SHA-256("FolkPatchThemeSecretKey2025")
 *   Flat ZIP contains `theme.json` + top-level resource files (no subdirectories).
 */
object FptThemeCodec {
    private const val SECRET = "FolkPatchThemeSecretKey2025"
    private const val STORE_HTTP_HOST = "folk.mysqil.com"
    const val FINASU_THEMES_API_URL = "https://folk.mysqil.com/api/themes"

    private const val MAX_TOTAL_BYTES = 128L * 1024 * 1024
    private const val MAX_CONFIG_BYTES = 2L * 1024 * 1024
    private const val MAX_ENTRIES = 64

    const val KEY_FINASU_COLOR = "finasu_keyColor"
    const val KEY_LEGACY_FOLKSU_COLOR = "folksu_keyColor"

    /**
     * Exact FolkPatch / FinaSU named color catalog for full `.fpt` interoperability.
     */
    val FINASU_COLORS: Map<String, Int> = linkedMapOf(
        "indigo" to 0xFF4355B9.toInt(),
        "blue" to 0xFF0061A4.toInt(),
        "light_blue" to 0xFF006493.toInt(),
        "cyan" to 0xFF006876.toInt(),
        "teal" to 0xFF006A60.toInt(),
        "green" to 0xFF006E1A.toInt(),
        "light_green" to 0xFF006C48.toInt(),
        "lime" to 0xFF5B6300.toInt(),
        "yellow" to 0xFF695F00.toInt(),
        "amber" to 0xFF785900.toInt(),
        "orange" to 0xFF8B5000.toInt(),
        "deep_orange" to 0xFFB02F00.toInt(),
        "red" to 0xFFBB1614.toInt(),
        "pink" to 0xFFBC004B.toInt(),
        "purple" to 0xFF9A25AE.toInt(),
        "deep_purple" to 0xFF6F43C0.toInt(),
        "brown" to 0xFF9A4522.toInt(),
        "blue_grey" to 0xFF00668A.toInt(),
        "sakura" to 0xFF9B404F.toInt(),
        "ink_wash" to 0xFF424242.toInt(),
    )

    private val aesKey: SecretKeySpec by lazy {
        val hash = MessageDigest.getInstance("SHA-256").digest(SECRET.toByteArray(Charsets.UTF_8))
        SecretKeySpec(hash, "AES")
    }

    data class FptMetadata(
        val name: String = "",
        val type: String = "phone",
        val version: String = "1.0",
        val author: String = "",
        val description: String = "",
    ) {
        fun writeTo(json: JSONObject) {
            json.put("meta_name", name)
            json.put("meta_type", type)
            json.put("meta_version", version)
            json.put("meta_author", author)
            json.put("meta_description", description)
        }

        companion object {
            fun fromJson(json: JSONObject): FptMetadata = FptMetadata(
                name = json.optString("meta_name", ""),
                type = json.optString("meta_type", "phone"),
                version = json.optString("meta_version", "1.0"),
                author = json.optString("meta_author", ""),
                description = json.optString("meta_description", ""),
            )
        }
    }

    data class FptPackage(
        val json: JSONObject,
        val files: Map<String, File>,
        val metadata: FptMetadata,
    )

    data class RemoteFinaTheme(
        val id: String,
        val name: String,
        val author: String,
        val description: String,
        val version: String,
        val previewUrl: String,
        val downloadUrl: String,
        val downloadMirrors: List<String>,
        val downloadSha256: String,
        val type: String,
        val source: String,
    )

    data class LocalFinaTheme(
        val id: String,
        val name: String,
        val author: String,
        val description: String,
        val version: String,
        val fptPath: String,
        val previewPath: String?,
        val source: String,
        val type: String,
        val bgmTrackName: String?,
    )

    /**
     * Upgrades plain HTTP URLs on `folk.mysqil.com` to HTTPS so Android Cleartext policy
     * and Coil can fetch previews and `.fpt` downloads cleanly. Leaves other hosts untouched.
     */
    fun normalizeStoreUrl(url: String): String {
        val trimmed = url.trim()
        if (!trimmed.startsWith("http://", ignoreCase = true)) return trimmed
        val authority = trimmed.substring(7).substringBefore('/').substringBefore('?').substringBefore('#')
        val host = authority.substringAfter('@').substringBefore(':')
        if (host.equals(STORE_HTTP_HOST, ignoreCase = true) ||
            host.endsWith(".$STORE_HTTP_HOST", ignoreCase = true)
        ) {
            return "https://" + trimmed.substring(7)
        }
        return trimmed
    }

    /**
     * Parses the JSON array returned by `https://folk.mysqil.com/api/themes`.
     */
    fun parseStoreThemesJson(rawJson: String): List<RemoteFinaTheme> {
        val trimmed = rawJson.trim()
        val array = when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            trimmed.startsWith("{") -> {
                val obj = JSONObject(trimmed)
                obj.optJSONArray("themes") ?: obj.optJSONArray("data") ?: JSONArray()
            }
            else -> return emptyList()
        }
        val result = ArrayList<RemoteFinaTheme>(array.length())
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val id = item.opt("id")?.toString()?.trim().orEmpty()
            val name = item.optString("name", "").trim()
            val primaryDownload = normalizeStoreUrl(item.optString("download_url", ""))
            val mirrors = buildList {
                if (primaryDownload.isNotBlank()) add(primaryDownload)
                val mirrorArr = item.optJSONArray("download_mirrors")
                if (mirrorArr != null) {
                    for (m in 0 until mirrorArr.length()) {
                        val candidate = normalizeStoreUrl(mirrorArr.optString(m, ""))
                        if (candidate.isNotBlank() && candidate !in this) {
                            add(candidate)
                        }
                    }
                }
            }
            if (name.isBlank() || mirrors.isEmpty()) continue
            result.add(
                RemoteFinaTheme(
                    id = id.ifBlank { "${name.hashCode()}" },
                    name = name,
                    author = item.optString("author", "Unknown").ifBlank { "Unknown" },
                    description = item.optString("description", ""),
                    version = item.optString("version", "1.0").ifBlank { "1.0" },
                    previewUrl = normalizeStoreUrl(item.optString("preview_url", "")),
                    downloadUrl = mirrors.first(),
                    downloadMirrors = mirrors,
                    downloadSha256 = item.optString("download_sha256", "").trim().lowercase(),
                    type = item.optString("type", "phone").ifBlank { "phone" },
                    source = item.optString("source", "community").ifBlank { "community" },
                )
            )
        }
        return result
    }

    fun zipStem(entryName: String): String =
        entryName.substringBefore('.').substringAfterLast('/')

    fun findFileByStems(files: Map<String, File>, vararg preferredStems: String): File? {
        for (stem in preferredStems) {
            val match = files.entries.firstOrNull { (name, _) ->
                zipStem(name).equals(stem, ignoreCase = true)
            }?.value
            if (match != null && match.isFile && match.length() > 0L) return match
        }
        return null
    }

    fun read(input: InputStream, extractDir: File): FptPackage {
        if (!extractDir.exists()) extractDir.mkdirs()
        val iv = readFully(input, 16) ?: throw IllegalArgumentException("Invalid FPT file: missing IV")
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding").apply {
            init(Cipher.DECRYPT_MODE, aesKey, IvParameterSpec(iv))
        }
        val boundedCiphertext = BoundedInputStream(input, MAX_TOTAL_BYTES + 4096)
        val decrypted = DecryptedStream(boundedCiphertext, cipher)

        var configJson: JSONObject? = null
        val extractedFiles = linkedMapOf<String, File>()
        var totalExtracted = 0L
        var entryCount = 0

        ZipInputStream(decrypted).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                entryCount++
                require(entryCount <= MAX_ENTRIES) { "FPT archive exceeds entry limit" }
                val name = entry.name
                require(
                    !entry.isDirectory &&
                        name.isNotBlank() &&
                        name !in setOf(".", "..") &&
                        '/' !in name &&
                        '\\' !in name &&
                        '\u0000' !in name
                ) { "Unsafe FPT ZIP entry: $name" }

                if (name == "theme.json") {
                    val bytes = readBoundedBytes(zip, MAX_CONFIG_BYTES)
                    totalExtracted += bytes.size
                    require(totalExtracted <= MAX_TOTAL_BYTES) { "Theme exceeds size limit" }
                    configJson = JSONObject(bytes.toString(Charsets.UTF_8))
                } else {
                    val outFile = File(extractDir, name)
                    val written = copyBounded(zip, outFile, MAX_TOTAL_BYTES - totalExtracted)
                    totalExtracted += written
                    if (written > 0L) {
                        extractedFiles[name] = outFile
                    } else {
                        outFile.delete()
                    }
                }
                zip.closeEntry()
            }
            drain(decrypted)
        }

        val json = configJson ?: throw IllegalArgumentException("Invalid FPT archive: missing theme.json")
        return FptPackage(
            json = json,
            files = extractedFiles,
            metadata = FptMetadata.fromJson(json),
        )
    }

    fun write(json: JSONObject, entries: Map<String, File>, output: OutputStream) {
        val configBytes = json.toString(2).toByteArray(Charsets.UTF_8)
        require(configBytes.size <= MAX_CONFIG_BYTES) { "Theme config exceeds size limit" }
        entries.forEach { (name, file) ->
            require(
                name.isNotBlank() &&
                    name !in setOf(".", "..", "theme.json", "original.json", "applied.json") &&
                    '/' !in name &&
                    '\\' !in name &&
                    '\u0000' !in name &&
                    file.isFile &&
                    file.length() > 0L
            ) { "Unsafe FPT ZIP entry: $name" }
        }
        val totalPayload = configBytes.size.toLong() + entries.values.sumOf { it.length() }
        require(totalPayload <= MAX_TOTAL_BYTES) { "Theme exceeds size limit" }

        val iv = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding").apply {
            init(Cipher.ENCRYPT_MODE, aesKey, IvParameterSpec(iv))
        }
        output.write(iv)
        CipherOutputStream(output, cipher).use { encrypted ->
            ZipOutputStream(BufferedOutputStream(encrypted)).use { zip ->
                zip.putNextEntry(ZipEntry("theme.json"))
                zip.write(configBytes)
                zip.closeEntry()
                var total = configBytes.size.toLong()
                entries.forEach { (name, file) ->
                    zip.putNextEntry(ZipEntry(name))
                    val written = file.inputStream().use { copyBounded(it, zip, MAX_TOTAL_BYTES - total) }
                    require(written > 0L) { "Empty FPT entry: $name" }
                    total += written
                    zip.closeEntry()
                }
            }
        }
    }

    fun sha256Hex(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buf = ByteArray(32 * 1024)
            while (true) {
                val read = input.read(buf)
                if (read < 0) break
                digest.update(buf, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    fun sanitizeFilename(raw: String): String {
        val cleaned = raw.trim().replace(Regex("[^a-zA-Z0-9._\\-\\u4e00-\\u9fa5]"), "_")
        return cleaned.take(48).ifBlank { "theme" }
    }

    private fun readBoundedBytes(input: InputStream, limit: Long): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        copyBounded(input, out, limit)
        return out.toByteArray()
    }

    private fun copyBounded(input: InputStream, file: File, limit: Long): Long =
        file.outputStream().use { copyBounded(input, it, limit) }

    private fun copyBounded(input: InputStream, output: OutputStream, limit: Long): Long {
        val buffer = ByteArray(64 * 1024)
        var total = 0L
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            total += read
            require(total <= limit) { "Theme exceeds size limit" }
            output.write(buffer, 0, read)
        }
        return total
    }

    private fun drain(input: InputStream) {
        val sink = ByteArray(64 * 1024)
        while (input.read(sink) >= 0) {
            // Ensure final AES padding block is validated
        }
    }

    private fun readFully(input: InputStream, size: Int): ByteArray? {
        val buffer = ByteArray(size)
        var offset = 0
        while (offset < size) {
            val read = input.read(buffer, offset, size - offset)
            if (read < 0) return null
            offset += read
        }
        return buffer
    }

    private class BoundedInputStream(source: InputStream, private val limit: Long) : FilterInputStream(source) {
        private var consumed = 0L

        override fun read(): Int {
            val value = `in`.read()
            if (value >= 0) account(1)
            return value
        }

        override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
            val count = `in`.read(buffer, offset, length)
            if (count > 0) account(count)
            return count
        }

        private fun account(count: Int) {
            consumed += count
            require(consumed <= limit) { "Theme exceeds size limit" }
        }
    }

    private class DecryptedStream(source: InputStream, private val cipher: Cipher) : InputStream() {
        private val buffered = BufferedInputStream(source)
        private val encrypted = ByteArray(64 * 1024)
        private var plain = ByteArray(0)
        private var position = 0
        private var finished = false

        override fun read(): Int {
            if (remaining() <= 0) return -1
            return plain[position++].toInt() and 0xFF
        }

        override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
            if (length == 0) return 0
            val available = remaining()
            if (available <= 0) return -1
            val count = minOf(length, available)
            System.arraycopy(plain, position, buffer, offset, count)
            position += count
            return count
        }

        override fun available(): Int = plain.size - position

        private fun remaining(): Int {
            while (plain.size - position <= 0 && !finished) {
                val read = buffered.read(encrypted)
                val chunk = if (read < 0) {
                    finished = true
                    cipher.doFinal()
                } else {
                    cipher.update(encrypted, 0, read)
                }
                if (chunk != null && chunk.isNotEmpty()) {
                    plain = if (position >= plain.size) chunk else plain.copyOfRange(position, plain.size) + chunk
                    position = 0
                }
            }
            return plain.size - position
        }
    }
}
