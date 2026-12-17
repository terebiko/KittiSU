package anhiutangerinee.kittisu.data.theme

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.security.SecureRandom
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Codec for SukiSU-Nova `.sukisu` encrypted theme packages (`SKTH` + 12-byte GCM IV + AES-256-GCM ZIP)
 * and SukiSU-Nova Theme Store catalog/metadata JSON.
 */
object NovaThemeCodec {
    private val MAGIC = byteArrayOf('S'.code.toByte(), 'K'.code.toByte(), 'T'.code.toByte(), 'H'.code.toByte())
    private const val IV_SIZE = 12
    private const val TAG_BIT_LENGTH = 128
    private const val STREAM_BUFFER_SIZE = 256 * 1024
    private const val MAX_JSON_BYTES = 128 * 1024
    private const val MAX_IMAGE_BYTES = 64L * 1024L * 1024L

    const val MIN_SUPPORTED_VERSION = 1
    const val MAX_SUPPORTED_VERSION = 5

    // SukiSU-Nova open-source package key (from com.sukisu.nova.ui.util.ThemePackageCrypto)
    private val KEY_BYTES = byteArrayOf(
        0x41.toByte(), 0xdc.toByte(), 0x17.toByte(), 0x4e.toByte(),
        0x50.toByte(), 0x96.toByte(), 0xb4.toByte(), 0xee.toByte(),
        0x93.toByte(), 0x31.toByte(), 0x1c.toByte(), 0xc8.toByte(),
        0x92.toByte(), 0xb1.toByte(), 0x32.toByte(), 0xe2.toByte(),
        0x19.toByte(), 0x61.toByte(), 0x01.toByte(), 0x2b.toByte(),
        0x14.toByte(), 0xcf.toByte(), 0x21.toByte(), 0x79.toByte(),
        0x54.toByte(), 0x0f.toByte(), 0x20.toByte(), 0x3c.toByte(),
        0xa7.toByte(), 0x2a.toByte(), 0xb9.toByte(), 0xc1.toByte(),
    )

    private val secretKey = SecretKeySpec(KEY_BYTES, "AES")
    private val secureRandom = SecureRandom()

    data class NovaVariant(
        val themeMode: Int? = null,
        val keyColor: Int? = null,
        val colorStyle: String? = null,
        val colorSpec: String? = null,
        val cardBackgroundAlphaPercent: Int? = null,
        val customBackgroundBlurPercent: Int? = null,
        val customBackgroundScrimPercent: Int? = null,
        val hasBackground: Boolean? = null,
        val hasCardBackground: Boolean? = null,
        val hideHomeCardStatusText: Boolean? = null,
        val hideHomeCardDecoration: Boolean? = null,
        val homeLayout: String? = null,
        val enableBlur: Boolean? = null,
    )

    data class NovaThemeJson(
        val version: Int = 2,
        val base: NovaVariant = NovaVariant(),
        val adaptive: Boolean = false,
        val light: NovaVariant? = null,
        val dark: NovaVariant? = null,
        val customHomeTitle: String? = null,
    )

    data class ParsedNovaPackage(
        val data: NovaThemeJson,
        val backgroundFile: File? = null,
        val cardBackgroundFile: File? = null,
        val lightBackgroundFile: File? = null,
        val lightCardBackgroundFile: File? = null,
        val darkBackgroundFile: File? = null,
        val darkCardBackgroundFile: File? = null,
    ) {
        val isAdaptive: Boolean
            get() = data.adaptive && data.light != null && data.dark != null

        fun effectiveVariant(isDark: Boolean): NovaVariant =
            if (isAdaptive) {
                (if (isDark) data.dark else data.light) ?: data.base
            } else {
                data.base
            }

        fun effectiveBackground(isDark: Boolean): File? =
            if (isAdaptive) {
                (if (isDark) darkBackgroundFile else lightBackgroundFile) ?: backgroundFile
            } else {
                backgroundFile ?: (if (isDark) darkBackgroundFile else lightBackgroundFile)
            }

        fun effectiveCardBackground(isDark: Boolean): File? =
            if (isAdaptive) {
                (if (isDark) darkCardBackgroundFile else lightCardBackgroundFile) ?: cardBackgroundFile
            } else {
                cardBackgroundFile ?: (if (isDark) darkCardBackgroundFile else lightCardBackgroundFile)
            }
    }

    data class NovaStoreEntry(
        val id: String,
        val version: Int,
        val name: String,
        val author: String,
        val description: String,
        val tags: List<String>,
        val adaptive: Boolean,
        val r18: Boolean,
        val license: String,
        val formatVersion: Int,
        val size: Long,
        val sha256: String,
        val path: String,
        val previewPath: String,
        val screenshotPaths: List<String>,
        val updatedAt: String,
        val changelog: String,
        val downloads: Long,
        val heat: Long,
    )

    data class NovaStoreCatalog(
        val schema: Int,
        val generatedAt: String,
        val maintenance: Boolean,
        val themes: List<NovaStoreEntry>,
    )

    fun hasValidHeader(bytes: ByteArray): Boolean =
        bytes.size >= MAGIC.size && MAGIC.indices.all { bytes[it] == MAGIC[it] }

    fun hasValidHeader(file: File): Boolean {
        if (!file.isFile || file.length() < MAGIC.size + IV_SIZE) return false
        return runCatching {
            val head = ByteArray(MAGIC.size)
            file.inputStream().use { input ->
                var off = 0
                while (off < head.size) {
                    val r = input.read(head, off, head.size - off)
                    if (r < 0) return@use false
                    off += r
                }
                hasValidHeader(head)
            }
        }.getOrDefault(false)
    }

    fun encrypt(plainBytes: ByteArray): ByteArray {
        val iv = ByteArray(IV_SIZE)
        secureRandom.nextBytes(iv)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(TAG_BIT_LENGTH, iv))
        val cipherText = cipher.doFinal(plainBytes)
        val out = ByteArray(MAGIC.size + IV_SIZE + cipherText.size)
        System.arraycopy(MAGIC, 0, out, 0, MAGIC.size)
        System.arraycopy(iv, 0, out, MAGIC.size, IV_SIZE)
        System.arraycopy(cipherText, 0, out, MAGIC.size + IV_SIZE, cipherText.size)
        return out
    }

    fun decrypt(encryptedBytes: ByteArray): ByteArray {
        if (encryptedBytes.size < MAGIC.size + IV_SIZE) {
            throw IOException("Invalid .sukisu package: payload too small")
        }
        if (!hasValidHeader(encryptedBytes)) {
            throw IOException("Invalid .sukisu package: header mismatch")
        }
        val iv = encryptedBytes.copyOfRange(MAGIC.size, MAGIC.size + IV_SIZE)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(TAG_BIT_LENGTH, iv))
        return cipher.doFinal(encryptedBytes, MAGIC.size + IV_SIZE, encryptedBytes.size - MAGIC.size - IV_SIZE)
    }

    fun decryptingStream(input: InputStream): InputStream {
        val header = ByteArray(MAGIC.size + IV_SIZE)
        var off = 0
        while (off < header.size) {
            val read = input.read(header, off, header.size - off)
            if (read < 0) throw IOException("Invalid .sukisu package: truncated header")
            off += read
        }
        if (!hasValidHeader(header)) {
            throw IOException("Invalid .sukisu package: header mismatch")
        }
        val iv = header.copyOfRange(MAGIC.size, MAGIC.size + IV_SIZE)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(TAG_BIT_LENGTH, iv))
        return CipherSource(input, cipher)
    }

    /**
     * Streams decryption and extracts `theme.json` + background/card background images
     * from a `.sukisu` package into [extractDir].
     */
    fun readPackage(input: InputStream, extractDir: File): ParsedNovaPackage {
        if (!extractDir.exists()) extractDir.mkdirs()

        var themeJsonText: String? = null
        var bgFile: File? = null
        var cardBgFile: File? = null
        var lightBgFile: File? = null
        var lightCardBgFile: File? = null
        var darkBgFile: File? = null
        var darkCardBgFile: File? = null

        decryptingStream(input).use { decrypted ->
            BufferedInputStream(decrypted, STREAM_BUFFER_SIZE).use { buffered ->
                ZipInputStream(buffered).use { zip ->
                    var entry: ZipEntry? = zip.nextEntry
                    while (entry != null) {
                        val name = entry.name
                        if (!entry.isDirectory && !name.contains("..")) {
                            when (name) {
                                "theme.json" -> {
                                    themeJsonText = readBoundedBytes(zip, MAX_JSON_BYTES)
                                        .toString(Charsets.UTF_8)
                                }
                                "background" -> {
                                    bgFile = extractEntryToFile(zip, File(extractDir, "background.img"))
                                }
                                "card_background" -> {
                                    cardBgFile = extractEntryToFile(zip, File(extractDir, "card_background.img"))
                                }
                                "background_light" -> {
                                    lightBgFile = extractEntryToFile(zip, File(extractDir, "background_light.img"))
                                }
                                "card_background_light" -> {
                                    lightCardBgFile = extractEntryToFile(zip, File(extractDir, "card_background_light.img"))
                                }
                                "background_dark" -> {
                                    darkBgFile = extractEntryToFile(zip, File(extractDir, "background_dark.img"))
                                }
                                "card_background_dark" -> {
                                    darkCardBgFile = extractEntryToFile(zip, File(extractDir, "card_background_dark.img"))
                                }
                            }
                        }
                        zip.closeEntry()
                        entry = zip.nextEntry
                    }
                }
            }
        }

        val rawJson = themeJsonText ?: throw IOException("theme.json is missing from .sukisu package")
        val data = parseThemeJson(rawJson)
        return ParsedNovaPackage(
            data = data,
            backgroundFile = bgFile,
            cardBackgroundFile = cardBgFile,
            lightBackgroundFile = lightBgFile,
            lightCardBackgroundFile = lightCardBgFile,
            darkBackgroundFile = darkBgFile,
            darkCardBackgroundFile = darkCardBgFile,
        )
    }

    internal fun parseThemeJson(raw: String): NovaThemeJson {
        val obj = JSONObject(raw)
        val version = obj.optInt("version", 2)
        if (version !in MIN_SUPPORTED_VERSION..MAX_SUPPORTED_VERSION) {
            throw IOException("Unsupported .sukisu theme format v$version")
        }
        return NovaThemeJson(
            version = version,
            base = parseVariant(obj),
            adaptive = obj.optBoolean("adaptive", false),
            light = obj.optJSONObject("light")?.let(::parseVariant),
            dark = obj.optJSONObject("dark")?.let(::parseVariant),
            customHomeTitle = obj.optString("customHomeTitle").takeIf { it.isNotBlank() },
        )
    }

    private fun parseVariant(obj: JSONObject): NovaVariant = NovaVariant(
        themeMode = obj.optIntOrNull("themeMode"),
        keyColor = obj.optIntOrNull("keyColor"),
        colorStyle = obj.optStringOrNull("colorStyle"),
        colorSpec = obj.optStringOrNull("colorSpec"),
        cardBackgroundAlphaPercent = obj.optIntOrNull("cardBackgroundAlphaPercent"),
        customBackgroundBlurPercent = obj.optIntOrNull("customBackgroundBlurPercent"),
        customBackgroundScrimPercent = obj.optIntOrNull("customBackgroundScrimPercent"),
        hasBackground = obj.optBoolOrNull("hasBackground"),
        hasCardBackground = obj.optBoolOrNull("hasCardBackground"),
        hideHomeCardStatusText = obj.optBoolOrNull("hideHomeCardStatusText"),
        hideHomeCardDecoration = obj.optBoolOrNull("hideHomeCardDecoration"),
        homeLayout = obj.optStringOrNull("homeLayout"),
        enableBlur = obj.optBoolOrNull("enableBlur"),
    )

    fun parseCatalogJson(raw: String): NovaStoreCatalog {
        val obj = JSONObject(raw)
        val themesArr = obj.optJSONArray("themes") ?: JSONArray()
        val list = mutableListOf<NovaStoreEntry>()
        for (i in 0 until themesArr.length()) {
            val item = themesArr.optJSONObject(i) ?: continue
            val id = item.optString("id").trim()
            val name = item.optString("name").trim()
            val path = item.optString("path").trim()
            if (id.isEmpty() || name.isEmpty() || path.isEmpty()) continue
            list += NovaStoreEntry(
                id = id,
                version = item.optInt("version", 1),
                name = name,
                author = item.optString("author", "").trim(),
                description = item.optString("description", "").trim(),
                tags = item.optJSONArray("tags").toStringList(),
                adaptive = item.optBoolean("adaptive", false),
                r18 = item.optBoolean("r18", false),
                license = item.optString("license", "").trim(),
                formatVersion = item.optInt("formatVersion", 1),
                size = item.optLong("size", 0L),
                sha256 = item.optString("sha256", "").trim().lowercase(),
                path = path,
                previewPath = item.optString("previewPath", "").trim(),
                screenshotPaths = item.optJSONArray("screenshotPaths").toStringList(),
                updatedAt = item.optString("updatedAt", "").trim(),
                changelog = item.optString("changelog", "").trim(),
                downloads = item.optLong("downloads", 0L),
                heat = item.optLong("heat", 0L),
            )
        }
        return NovaStoreCatalog(
            schema = obj.optInt("schema", 1),
            generatedAt = obj.optString("generatedAt", ""),
            maintenance = obj.optBoolean("maintenance", false),
            themes = list,
        )
    }

    fun normalizeBaseUrl(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
        if (withScheme.contains('?') || withScheme.contains('#') || withScheme.endsWith(".json")) {
            return null
        }
        val uri = runCatching { java.net.URI(withScheme) }.getOrNull() ?: return null
        if (uri.host.isNullOrBlank()) return null
        return withScheme.trimEnd('/') + "/"
    }

    fun resolveAssetUrl(baseUrl: String, relativePath: String): String? {
        val base = normalizeBaseUrl(baseUrl) ?: return null
        val clean = relativePath.trim()
        if (clean.isEmpty() ||
            clean.contains("..") ||
            clean.startsWith("http://") ||
            clean.startsWith("https://")
        ) {
            return null
        }
        return base + clean.removePrefix("/")
    }

    internal fun buildTestPackageBytes(
        themeJson: String,
        entries: Map<String, ByteArray> = emptyMap(),
    ): ByteArray {
        val zipBytes = ByteArrayOutputStream().use { baos ->
            ZipOutputStream(baos).use { zos ->
                zos.putNextEntry(ZipEntry("theme.json"))
                zos.write(themeJson.toByteArray(Charsets.UTF_8))
                zos.closeEntry()
                entries.forEach { (name, bytes) ->
                    zos.putNextEntry(ZipEntry(name))
                    zos.write(bytes)
                    zos.closeEntry()
                }
            }
            baos.toByteArray()
        }
        return encrypt(zipBytes)
    }

    private fun readBoundedBytes(input: InputStream, maxBytes: Int): ByteArray {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        var total = 0
        while (true) {
            val read = input.read(buf)
            if (read < 0) break
            total += read
            if (total > maxBytes) throw IOException("theme.json exceeds size limit")
            out.write(buf, 0, read)
        }
        return out.toByteArray()
    }

    private fun extractEntryToFile(input: InputStream, target: File): File {
        var total = 0L
        val buf = ByteArray(64 * 1024)
        target.outputStream().use { out ->
            while (true) {
                val read = input.read(buf)
                if (read < 0) break
                total += read
                if (total > MAX_IMAGE_BYTES) {
                    throw IOException("Theme image exceeds 64 MiB limit")
                }
                out.write(buf, 0, read)
            }
        }
        return target
    }

    private fun JSONObject.optIntOrNull(key: String): Int? =
        if (has(key) && !isNull(key)) runCatching { getInt(key) }.getOrNull() else null

    private fun JSONObject.optBoolOrNull(key: String): Boolean? =
        if (has(key) && !isNull(key)) runCatching { getBoolean(key) }.getOrNull() else null

    private fun JSONObject.optStringOrNull(key: String): String? =
        if (has(key) && !isNull(key)) optString(key).takeIf { it.isNotBlank() } else null

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { idx ->
            optString(idx).trim().takeIf { it.isNotEmpty() }
        }
    }

    private class CipherSource(
        private val input: InputStream,
        private val cipher: Cipher,
    ) : InputStream() {
        private val encrypted = ByteArray(STREAM_BUFFER_SIZE)
        private val singleByte = ByteArray(1)
        private var plain = ByteArray(0)
        private var plainOffset = 0
        private var eof = false
        private var closed = false

        override fun read(): Int {
            val count = read(singleByte, 0, 1)
            return if (count < 0) -1 else singleByte[0].toInt() and 0xFF
        }

        override fun read(b: ByteArray, off: Int, len: Int): Int {
            if (off < 0 || len < 0 || off + len > b.size) throw IndexOutOfBoundsException()
            if (len == 0) return 0
            if (closed) throw IOException("Stream closed")
            while (plainOffset >= plain.size) {
                if (eof) return -1
                fill()
            }
            val count = minOf(len, plain.size - plainOffset)
            System.arraycopy(plain, plainOffset, b, off, count)
            plainOffset += count
            return count
        }

        private fun fill() {
            while (true) {
                val read = input.read(encrypted)
                if (read < 0) {
                    eof = true
                    plain = cipher.doFinal()
                    plainOffset = 0
                    return
                }
                if (read == 0) continue
                val decrypted = cipher.update(encrypted, 0, read)
                if (decrypted != null && decrypted.isNotEmpty()) {
                    plain = decrypted
                    plainOffset = 0
                    return
                }
            }
        }

        override fun close() {
            if (closed) return
            try {
                if (!eof) {
                    val sink = ByteArray(64 * 1024)
                    while (read(sink, 0, sink.size) >= 0) {
                        // Drain remainder to force GCM tag verification
                    }
                }
            } finally {
                closed = true
                input.close()
            }
        }
    }
}
