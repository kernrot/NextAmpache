package luci.sixsixsix.powerampache2.player

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.runBlocking
import android.util.Log
import luci.sixsixsix.powerampache2.BuildConfig
import java.io.File
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.security.MessageDigest

class ArtworkContentProvider : ContentProvider() {

    override fun onCreate(): Boolean = true

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        val ctx = context ?: throw FileNotFoundException("Context unavailable")
        val remoteUrl = uri.getQueryParameter(PARAM_URL)
            ?.takeIf { it.isNotBlank() }
            ?: throw FileNotFoundException("Missing url parameter")

        val cacheDir = File(ctx.cacheDir, CACHE_DIR_NAME).apply { mkdirs() }
        val file = File(cacheDir, "${sha256(remoteUrl)}.jpg")

        if (!file.exists() || file.length() == 0L) {
            val bitmap = runBlocking {
                val request = ImageRequest.Builder(ctx)
                    .data(remoteUrl)
                    .size(ARTWORK_SIZE_PX, ARTWORK_SIZE_PX)
                    .allowHardware(false)
                    .build()
                val result = ctx.imageLoader.execute(request)
                if (result is SuccessResult) {
                    (result.drawable as? BitmapDrawable)?.bitmap ?: result.drawable.toBitmap()
                } else {
                    null
                }
            } ?: throw FileNotFoundException("Could not load artwork for $remoteUrl")

            try {
                val tmp = File(cacheDir, "${file.name}.tmp")
                FileOutputStream(tmp).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
                }
                tmp.renameTo(file)
            } catch (e: Exception) {
                Log.e("ArtworkContentProvider", listOf<Any?>("ArtworkContentProvider.openFile", remoteUrl, e).joinToString(" "))
                throw FileNotFoundException("Failed to cache artwork: ${e.message}")
            }
        }

        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    }

    override fun getType(uri: Uri): String = "image/jpeg"

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = 0

    private fun sha256(input: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray())
            .joinToString("") { "%02x".format(it) }

    companion object {
        private const val CACHE_DIR_NAME = "aaos_artwork"
        private const val PARAM_URL = "url"
        private const val ARTWORK_SIZE_PX = 512

        fun buildContentUri(
            imageUrl: String,
            packageName: String = BuildConfig.APPLICATION_ID
        ): Uri? {
            if (imageUrl.isBlank()) return null
            if (imageUrl.startsWith("content://")) return Uri.parse(imageUrl)
            return Uri.Builder()
                .scheme("content")
                .authority("$packageName.artwork")
                .appendPath("art")
                .appendQueryParameter(PARAM_URL, imageUrl)
                .build()
        }

        fun buildContentUri(context: Context, imageUrl: String): Uri? =
            buildContentUri(imageUrl, context.packageName)
    }
}
