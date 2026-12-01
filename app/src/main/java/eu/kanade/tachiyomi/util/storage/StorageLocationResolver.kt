package eu.kanade.tachiyomi.util.storage

import android.content.Context
import android.net.Uri
import android.os.Environment
import android.os.storage.StorageManager
import android.provider.DocumentsContract
import androidx.core.content.getSystemService
import eu.kanade.tachiyomi.util.system.StorageAccess
import java.io.File

/**
 * Maps a picked document tree to its plain file path when all files access makes that path writable.
 *
 * Android's Download provider only exposes a read-only document tree, so creating the download folders
 * through its URI fails. The same directory is writable through its file path with all files access.
 */
object StorageLocationResolver {

    private const val DOWNLOADS_AUTHORITY = "com.android.providers.downloads.documents"
    private const val EXTERNAL_STORAGE_AUTHORITY = "com.android.externalstorage.documents"

    fun resolve(context: Context, uri: Uri): Uri {
        if (!StorageAccess.hasAllFilesAccess(context)) return uri

        val path = when (uri.authority) {
            DOWNLOADS_AUTHORITY -> resolveDownloads(uri)
            EXTERNAL_STORAGE_AUTHORITY -> resolveExternalStorage(context, uri)
            else -> null
        } ?: return uri

        return Uri.fromFile(path)
    }

    private fun resolveDownloads(uri: Uri): File? {
        val documentId = treeDocumentId(uri) ?: return null
        return when {
            documentId == "downloads" -> File(
                Environment.getExternalStorageDirectory(),
                Environment.DIRECTORY_DOWNLOADS,
            )
            documentId.startsWith("raw:") -> File(documentId.removePrefix("raw:"))
            else -> null
        }
    }

    private fun resolveExternalStorage(context: Context, uri: Uri): File? {
        val documentId = treeDocumentId(uri) ?: return null
        val volumeId = documentId.substringBefore(':', "")
        val relativePath = documentId.substringAfter(':', "")

        val root = if (volumeId == "primary") {
            Environment.getExternalStorageDirectory()
        } else {
            context.getSystemService<StorageManager>()
                ?.storageVolumes
                ?.firstOrNull { it.uuid?.equals(volumeId, ignoreCase = true) == true }
                ?.directory
        } ?: return null

        return File(root, relativePath)
    }

    private fun treeDocumentId(uri: Uri): String? {
        return runCatching { DocumentsContract.getTreeDocumentId(uri) }.getOrNull()
    }
}
