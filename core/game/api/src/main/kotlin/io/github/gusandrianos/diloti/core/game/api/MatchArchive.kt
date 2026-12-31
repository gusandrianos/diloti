package io.github.gusandrianos.diloti.core.game.api

import io.github.gusandrianos.diloti.core.game.api.model.Match
import java.time.Instant

/** Whole matches, for copying them between phones. */
interface MatchArchive {
    /** Every stored match, oldest first. */
    suspend fun records(): List<MatchRecord>

    /**
     * Adds the matches that are missing here and replaces those that have a later [MatchRecord.updatedOn].
     * All other matches stay as they are.
     */
    suspend fun merge(records: List<MatchRecord>): MergeResult
}

/** [uid] identifies the match on every phone it is copied to. The ids inside [match] are local. */
data class MatchRecord(val uid: String, val updatedOn: Instant, val match: Match)

data class MergeResult(val added: Int, val updated: Int)
