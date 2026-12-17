package anhiutangerinee.kittisu.data.theme

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.File
import kotlin.io.path.createTempDirectory

class NovaThemeCodecTest {

    @Test
    fun `encrypt and decrypt round-trip preserves payload and checks header`() {
        val plain = "SukiSU-Nova Theme Payload 12345".toByteArray(Charsets.UTF_8)
        val encrypted = NovaThemeCodec.encrypt(plain)

        assertTrue(NovaThemeCodec.hasValidHeader(encrypted))
        assertFalse(NovaThemeCodec.hasValidHeader("PK\u0003\u0004".toByteArray()))
        assertArrayEquals(plain, NovaThemeCodec.decrypt(encrypted))
    }

    @Test
    fun `reads plain and adaptive sukisu packages cleanly`() {
        val tempDir = createTempDirectory("nova_pkg_test").toFile()
        try {
            val adaptiveJson = """
                {
                  "version": 5,
                  "adaptive": true,
                  "customHomeTitle": "Aurora Nova",
                  "light": {
                    "themeMode": 1,
                    "keyColor": -14575885,
                    "colorStyle": "TonalSpot",
                    "cardBackgroundAlphaPercent": 86,
                    "customBackgroundScrimPercent": 20,
                    "homeLayout": "immersive"
                  },
                  "dark": {
                    "themeMode": 2,
                    "keyColor": -12627531,
                    "colorStyle": "Vibrant",
                    "cardBackgroundAlphaPercent": 80,
                    "customBackgroundScrimPercent": 45
                  }
                }
            """.trimIndent()
            val lightImg = byteArrayOf(1, 2, 3, 4)
            val darkImg = byteArrayOf(5, 6, 7, 8)
            val pkgBytes = NovaThemeCodec.buildTestPackageBytes(
                themeJson = adaptiveJson,
                entries = mapOf(
                    "background_light" to lightImg,
                    "background_dark" to darkImg,
                )
            )

            val parsed = NovaThemeCodec.readPackage(ByteArrayInputStream(pkgBytes), tempDir)
            assertTrue(parsed.isAdaptive)
            assertEquals("Aurora Nova", parsed.data.customHomeTitle)
            assertEquals("immersive", parsed.effectiveVariant(isDark = false).homeLayout)
            assertEquals("Vibrant", parsed.effectiveVariant(isDark = true).colorStyle)
            assertArrayEquals(lightImg, parsed.effectiveBackground(isDark = false)?.readBytes())
            assertArrayEquals(darkImg, parsed.effectiveBackground(isDark = true)?.readBytes())
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `parses catalog json and guards unsafe asset paths`() {
        val sampleCatalog = """
            {
              "schema": 1,
              "generatedAt": "2026-12-17T12:00:00Z",
              "maintenance": false,
              "themes": [
                {
                  "id": "neon-wave",
                  "version": 3,
                  "name": "Neon Wave",
                  "author": "NovaAuthor",
                  "description": "Vibrant expressive theme",
                  "tags": ["dark", "adaptive"],
                  "adaptive": true,
                  "r18": false,
                  "size": 1048576,
                  "sha256": "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
                  "path": "themes/neon-wave-v3.sukisu",
                  "previewPath": "previews/neon-wave.webp",
                  "downloads": 1200,
                  "heat": 450
                }
              ]
            }
        """.trimIndent()

        val catalog = NovaThemeCodec.parseCatalogJson(sampleCatalog)
        assertFalse(catalog.maintenance)
        assertEquals(1, catalog.themes.size)
        val entry = catalog.themes.first()
        assertEquals("neon-wave", entry.id)
        assertTrue(entry.adaptive)
        assertEquals(1200L, entry.downloads)

        assertEquals(
            "https://themes.oddnexus.top/previews/neon-wave.webp",
            NovaThemeCodec.resolveAssetUrl("themes.oddnexus.top", entry.previewPath)
        )
        assertNull(NovaThemeCodec.resolveAssetUrl("https://themes.oddnexus.top/", "../secret"))
        assertNull(NovaThemeCodec.resolveAssetUrl("https://themes.oddnexus.top/", "https://evil.test/x"))
    }
}
