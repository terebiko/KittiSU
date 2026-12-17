package anhiutangerinee.kittisu.ui.util

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.util.Log
import androidx.core.content.edit
import java.io.File

/**
 * Opt-in helper (ported from SukiSU-Nova) to delete a module's source ZIP after a
 * successful installation. Disabled by default; refuses to delete outside app cache
 * for `file://` URIs and delegates `content://` deletions to the owning provider.
 */
object ModuleZipDeletion {
    private const val PREFS_NAME = "settings"
    private const val PREF_KEY = "delete_zip_after_install"
    private const val TAG = "ModuleZipDeletion"

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(PREF_KEY, false)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putBoolean(PREF_KEY, enabled)
        }
    }

    internal fun shouldDeleteSourceAfterInstall(enabled: Boolean, installSucceeded: Boolean): Boolean =
        enabled && installSucceeded

    fun deleteInstalledModuleZip(context: Context, uri: Uri): Boolean {
        val deleted = deleteModuleZip(
            scheme = uri.scheme,
            filePath = uri.path,
            cacheDir = context.cacheDir,
            isDocument = { DocumentsContract.isDocumentUri(context, uri) },
            deleteDocument = { DocumentsContract.deleteDocument(context.contentResolver, uri) },
            deleteRow = { context.contentResolver.delete(uri, null, null) },
        )
        if (!deleted) {
            Log.w(TAG, "Module zip was not deleted: $uri")
        }
        return deleted
    }

    internal fun deleteModuleZip(
        scheme: String?,
        filePath: String?,
        cacheDir: File,
        isDocument: () -> Boolean,
        deleteDocument: () -> Boolean,
        deleteRow: () -> Int,
    ): Boolean = when (scheme) {
        ContentResolver.SCHEME_FILE -> deletePrivateCacheZip(filePath, cacheDir)
        ContentResolver.SCHEME_CONTENT -> runCatching {
            if (isDocument()) deleteDocument() else deleteRow() > 0
        }.getOrDefault(false)
        else -> false
    }

    internal fun deletePrivateCacheZip(path: String?, cacheDir: File): Boolean {
        val file = path?.let(::File)?.let { runCatching { it.canonicalFile }.getOrNull() } ?: return false
        val cacheRoot = runCatching { cacheDir.canonicalFile }.getOrNull() ?: return false
        return if (file.toPath().startsWith(cacheRoot.toPath()) && file.isFile) {
            runCatching { file.delete() }.getOrDefault(false)
        } else {
            false
        }
    }
}
