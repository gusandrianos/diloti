package io.github.gusandrianos.diloti.feature.transfer.impl.data

import io.github.gusandrianos.diloti.core.game.api.MatchArchive
import kotlinx.serialization.json.Json

internal sealed interface ImportResult {
    data class Imported(val added: Int, val updated: Int) : ImportResult
    data object Invalid : ImportResult
    data object FromNewerApp : ImportResult
}

/** Turns the stored matches into text that another phone can merge into its own. */
internal class MatchTransfer(private val archive: MatchArchive) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun export(): String =
        json.encodeToString(TransferFile(FILE_APP, FILE_VERSION, archive.records().map { it.toTransfer() }))

    /** Merges the matches in [text] into the archive. One bad match rejects the whole file. */
    suspend fun import(text: String): ImportResult = try {
        importChecked(text)
    } catch (_: IllegalArgumentException) {
        // Also covers SerializationException, which is thrown for anything that is not valid JSON.
        ImportResult.Invalid
    }

    private suspend fun importChecked(text: String): ImportResult {
        val header = json.decodeFromString<TransferHeader>(text)
        require(header.app == FILE_APP) { "Not a Diloti file" }
        if (header.version > FILE_VERSION) return ImportResult.FromNewerApp
        val records = json.decodeFromString<TransferFile>(text).matches.map { it.toRecord() }
        val result = archive.merge(records)
        return ImportResult.Imported(result.added, result.updated)
    }
}
