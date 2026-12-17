package anhiutangerinee.kittisu.ui.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.io.path.createTempDirectory

class ModuleZipDeletionTest {

    @Test
    fun `deletes only when opted in and install succeeded`() {
        assertTrue(ModuleZipDeletion.shouldDeleteSourceAfterInstall(enabled = true, installSucceeded = true))
        assertFalse(ModuleZipDeletion.shouldDeleteSourceAfterInstall(enabled = false, installSucceeded = true))
        assertFalse(ModuleZipDeletion.shouldDeleteSourceAfterInstall(enabled = true, installSucceeded = false))
        assertFalse(ModuleZipDeletion.shouldDeleteSourceAfterInstall(enabled = false, installSucceeded = false))
    }

    @Test
    fun `deletes private cache file but refuses files outside cacheDir`() {
        val tempRoot = createTempDirectory("zip_del_test").toFile()
        try {
            val cacheDir = File(tempRoot, "cache").apply { mkdirs() }
            val insideZip = File(cacheDir, "mod.zip").apply { writeText("zip") }
            val outsideZip = File(tempRoot, "outside.zip").apply { writeText("keep") }

            assertTrue(ModuleZipDeletion.deletePrivateCacheZip(insideZip.absolutePath, cacheDir))
            assertFalse(insideZip.exists())

            assertFalse(ModuleZipDeletion.deletePrivateCacheZip(outsideZip.absolutePath, cacheDir))
            assertTrue(outsideZip.exists())
        } finally {
            tempRoot.deleteRecursively()
        }
    }

    @Test
    fun `routes content scheme deletion to document or row provider`() {
        val dummyCache = File("/tmp")
        var docCalled = false
        val docDeleted = ModuleZipDeletion.deleteModuleZip(
            scheme = "content",
            filePath = null,
            cacheDir = dummyCache,
            isDocument = { true },
            deleteDocument = { docCalled = true; true },
            deleteRow = { 0 },
        )
        assertTrue(docDeleted)
        assertTrue(docCalled)

        val rowDeleted = ModuleZipDeletion.deleteModuleZip(
            scheme = "content",
            filePath = null,
            cacheDir = dummyCache,
            isDocument = { false },
            deleteDocument = { false },
            deleteRow = { 1 },
        )
        assertTrue(rowDeleted)
    }
}
