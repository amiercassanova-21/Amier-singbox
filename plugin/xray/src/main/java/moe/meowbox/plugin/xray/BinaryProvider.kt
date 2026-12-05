package moe.meowbox.plugin.xray

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import java.io.File
import java.io.FileNotFoundException

/**
 * Native binary provider exposing libxray.so to MeowBox via the SagerNet/husi/MeowBox
 * ACTION_NATIVE_PLUGIN contract.
 */
class BinaryProvider : ContentProvider() {

    override fun onCreate(): Boolean = true

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        val ctx = context ?: throw FileNotFoundException("Context unavailable")
        val binary = File(ctx.applicationInfo.nativeLibraryDir, "libxray.so")
        if (!binary.exists()) {
            throw FileNotFoundException("libxray.so not found in ${ctx.applicationInfo.nativeLibraryDir}")
        }
        return ParcelFileDescriptor.open(binary, ParcelFileDescriptor.MODE_READ_ONLY)
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor? = null

    override fun getType(uri: Uri): String = "application/octet-stream"

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?,
    ): Int = 0
}
