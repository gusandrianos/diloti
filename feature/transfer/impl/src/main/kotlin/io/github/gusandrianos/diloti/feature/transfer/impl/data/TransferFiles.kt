package io.github.gusandrianos.diloti.feature.transfer.impl.data

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.time.LocalDate

private const val MAX_FILE_BYTES = 50L * 1024 * 1024

/** Moves database files in and out of the app. Every function throws [IOException] on failure. */
internal class TransferFiles(private val context: Context) {
    fun fileName() = "diloti-${LocalDate.now()}.db"

    /** An empty place for a file that other apps can be given access to. Replaces the previous one. */
    suspend fun newSharedFile(): File = File(emptyFolder("shared"), fileName())

    fun uriOf(sharedFile: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.files", sharedFile)

    suspend fun copyOut(file: File, uri: Uri) = access(uri) {
        // "wt" also clears a longer file that is being replaced.
        val output = context.contentResolver.openOutputStream(uri, "wt") ?: throw FileNotFoundException("$uri")
        output.use { file.inputStream().use { input -> input.copyTo(it) } }
    }

    /** Copies the picked file into the app, because SQLite cannot open it where it is. */
    suspend fun copyIn(uri: Uri): File {
        val file = File(emptyFolder("import"), "import.db")
        access(uri) {
            val input = context.contentResolver.openInputStream(uri) ?: throw FileNotFoundException("$uri")
            input.use { file.outputStream().use { output -> it.copyLimited(output) } }
        }
        return file
    }

    private suspend fun emptyFolder(name: String): File = withContext(Dispatchers.IO) {
        File(context.cacheDir, name).apply {
            deleteRecursively()
            mkdirs()
        }
    }

    private suspend fun access(uri: Uri, block: () -> Unit) = withContext(Dispatchers.IO) {
        try {
            block()
        } catch (e: SecurityException) {
            throw IOException("No access to $uri", e)
        }
    }

    /** Any file can be picked, so a long video must not fill the storage. */
    private fun InputStream.copyLimited(output: OutputStream) {
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var total = 0L
        var count = read(buffer)
        while (count != -1) {
            total += count
            if (total > MAX_FILE_BYTES) throw IOException("File is too large")
            output.write(buffer, 0, count)
            count = read(buffer)
        }
    }
}
