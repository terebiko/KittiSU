package anhiutangerinee.kittisu.data.theme

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File

class FptThemeCodecTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `normalizeStoreUrl upgrades folk mysqil http to https and leaves third party intact`() {
        assertEquals(
            "https://folk.mysqil.com/images/preview.webp",
            FptThemeCodec.normalizeStoreUrl("http://folk.mysqil.com/images/preview.webp")
        )
        assertEquals(
            "https://cdn.folk.mysqil.com/download/themes/374",
            FptThemeCodec.normalizeStoreUrl("http://cdn.folk.mysqil.com/download/themes/374")
        )
        assertEquals(
            "http://example.com/theme.fpt",
            FptThemeCodec.normalizeStoreUrl("http://example.com/theme.fpt")
        )
        assertEquals(
            "https://github.com/matsuzaka-yuki/FolkPatch-Mod/releases/download/v3/Night-Sky.fpt",
            FptThemeCodec.normalizeStoreUrl("https://github.com/matsuzaka-yuki/FolkPatch-Mod/releases/download/v3/Night-Sky.fpt")
        )
    }

    @Test
    fun `parseStoreThemesJson parses live folk mysqil response structure`() {
        val sample = """
            [
              {
                "id": 374,
                "name": "Night Sky",
                "author": "Matsuzaka Yuki",
                "description": "This is a beautiful night.",
                "version": "1.0",
                "type": "phone",
                "source": "github",
                "preview_url": "http://folk.mysqil.com/images/e7b02e6995cbe1926b25475d94aafa86.webp",
                "download_url": "https://github.com/matsuzaka-yuki/FolkPatch-Mod/releases/download/v3/Night-Sky.fpt",
                "download_mirrors": [
                  "https://github.com/matsuzaka-yuki/FolkPatch-Mod/releases/download/v3/Night-Sky.fpt",
                  "http://folk.mysqil.com/download/themes/374"
                ],
                "download_sha256": "12d8daecde593bdd02ed54e87d33b4aca0330387e4b0a10bf5b4df55c6d66ef8"
              }
            ]
        """.trimIndent()

        val themes = FptThemeCodec.parseStoreThemesJson(sample)
        assertEquals(1, themes.size)
        val t = themes.first()
        assertEquals("374", t.id)
        assertEquals("Night Sky", t.name)
        assertEquals("Matsuzaka Yuki", t.author)
        assertEquals("https://folk.mysqil.com/images/e7b02e6995cbe1926b25475d94aafa86.webp", t.previewUrl)
        assertEquals(2, t.downloadMirrors.size)
        assertEquals("https://folk.mysqil.com/download/themes/374", t.downloadMirrors[1])
        assertEquals("12d8daecde593bdd02ed54e87d33b4aca0330387e4b0a10bf5b4df55c6d66ef8", t.downloadSha256)
    }

    @Test
    fun `fpt encrypt and decrypt round trip preserves theme json and media assets`() {
        val bgFile = tempFolder.newFile("bg_src.jpg").apply {
            writeBytes(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte(), 1, 2, 3, 4))
        }
        val bgmFile = tempFolder.newFile("bgm_src.mp3").apply {
            writeBytes("ID3-fake-mp3-metadata".toByteArray())
        }

        val json = JSONObject().apply {
            put("meta_name", "Sova Neon")
            put("meta_author", "Thinh")
            put("meta_version", "2.0")
            put("customColor", "sakura")
            put(FptThemeCodec.KEY_FINASU_COLOR, 0xFF9B404F.toInt())
            put("isBackgroundEnabled", true)
            put("backgroundOpacity", 0.75)
            put("isMusicEnabled", true)
            put("musicFilename", "background_music.mp3")
            put("sovasu_buttonCornerStyle", "pill")
            put("sovasu_cardCornerRadiusDp", 20)
        }

        val outBytes = ByteArrayOutputStream()
        FptThemeCodec.write(
            json = json,
            entries = mapOf(
                "background.jpg" to bgFile,
                "background_music.mp3" to bgmFile,
            ),
            output = outBytes,
        )

        val encrypted = outBytes.toByteArray()
        assertTrue("Encrypted FPT must include 16-byte IV + ciphertext", encrypted.size > 32)

        val extractDir = tempFolder.newFolder("extracted")
        val decoded = FptThemeCodec.read(ByteArrayInputStream(encrypted), extractDir)

        assertEquals("Sova Neon", decoded.metadata.name)
        assertEquals("Thinh", decoded.metadata.author)
        assertEquals("sakura", decoded.json.getString("customColor"))
        assertEquals(0xFF9B404F.toInt(), decoded.json.getInt(FptThemeCodec.KEY_FINASU_COLOR))
        assertEquals("pill", decoded.json.getString("sovasu_buttonCornerStyle"))
        assertEquals(20, decoded.json.getInt("sovasu_cardCornerRadiusDp"))

        val extractedBg = FptThemeCodec.findFileByStems(decoded.files, "background")
        assertNotNull(extractedBg)
        assertTrue(extractedBg!!.readBytes().contentEquals(bgFile.readBytes()))

        val extractedBgm: File? = decoded.files["background_music.mp3"]
        assertNotNull(extractedBgm)
        assertTrue(extractedBgm!!.readBytes().contentEquals(bgmFile.readBytes()))
    }
}
