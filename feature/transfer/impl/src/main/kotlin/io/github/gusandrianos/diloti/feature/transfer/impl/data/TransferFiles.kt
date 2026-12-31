package io.github.gusandrianos.diloti.feature.transfer.impl.data

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStream
import java.time.LocalDate

private const val MAX_FILE_BYTES = 10 * 1024 * 1024

/** Reads and writes the files picked by the user. Every function throws [IOException] on failure. */
internal class TransferFiles(private val context: Context) {
    /** Writes [text] to a temporary file that other apps can be given access to. */
    suspend fun writeShared(text: String): Uri = withContext(Dispatchers.IO) {
        val folder = File(context.cacheDir, "shared")
        folder.deleteRecursively()
        folder.mkdirs()
        val file = File(folder, fileName())
        file.writeText(text)
        FileProvider.getUriForFile(context, "${context.packageName}.files", file)
    }

    suspend fun write(uri: Uri, text: String) = access(uri) {
        // "wt" also clears a longer file that is being replaced.
        val output = context.contentResolver.openOutputStream(uri, "wt") ?: throw FileNotFoundException(uri.toString())
        output.use { it.write(text.toByteArray()) }
    }

    suspend fun read(uri: Uri): String = access(uri) {
        val input = context.contentResolver.openInputStream(uri) ?: throw FileNotFoundException(uri.toString())
        input.use { it.readLimited() }.decodeToString()
    }

    fun fileName() = "diloti-${LocalDate.now()}.json"

    private suspend fun <T> access(uri: Uri, block: () -> T): T = withContext(Dispatchers.IO) {
        try {
            block()
        } catch (e: SecurityException) {
            throw IOException("No access to $uri", e)
        }
    }

    /** Any file can be picked, so a video must not be loaded into memory. */
    private fun InputStream.readLimited(): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var count = read(buffer)
        while (count != -1) {
            output.write(buffer, 0, count)
            if (output.size() > MAX_FILE_BYTES) throw IOException("File is too large")
            count = read(buffer)
        }
        return output.toByteArray()
    }
}
