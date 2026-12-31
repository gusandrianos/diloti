package io.github.gusandrianos.diloti.core.game.api

import java.io.File
import java.io.IOException

/** Copies of the whole database, for passing matches between phones. */
interface MatchArchive {
    /** Writes every stored match to [file], as a database of its own. Throws [IOException] on failure. */
    suspend fun exportTo(file: File)

    /**
     * Adds the matches in [file] that are missing here and replaces those that were changed later there.
     * All other matches stay as they are. One bad match rejects the whole file. The file may be modified.
     */
    suspend fun importFrom(file: File): ImportResult
}

sealed interface ImportResult {
    data class Imported(val added: Int, val updated: Int) : ImportResult
    data object Invalid : ImportResult
    data object FromNewerApp : ImportResult
}
