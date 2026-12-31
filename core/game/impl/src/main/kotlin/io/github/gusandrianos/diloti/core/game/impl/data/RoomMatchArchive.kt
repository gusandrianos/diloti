package io.github.gusandrianos.diloti.core.game.impl.data

import androidx.room3.withWriteTransaction
import io.github.gusandrianos.diloti.core.game.api.MatchArchive
import io.github.gusandrianos.diloti.core.game.api.MatchRecord
import io.github.gusandrianos.diloti.core.game.api.MergeResult
import io.github.gusandrianos.diloti.core.game.api.model.Round
import java.time.Instant

internal class RoomMatchArchive(private val database: DilotiDatabase) : MatchArchive {
    private val dao = database.matchDao()

    override suspend fun records(): List<MatchRecord> = dao.getMatches().map {
        MatchRecord(it.match.uid, Instant.ofEpochMilli(it.match.updatedOn), it.toDomain())
    }

    override suspend fun merge(records: List<MatchRecord>): MergeResult = database.withWriteTransaction {
        var added = 0
        var updated = 0
        for (record in records) {
            val stored = dao.findMatch(record.uid)
            if (stored == null) {
                insert(record)
                added++
            } else if (record.updatedOn.toEpochMilli() > stored.updatedOn) {
                dao.deleteMatch(stored.id)
                insert(record, stored.id)
                updated++
            }
        }
        MergeResult(added, updated)
    }

    private suspend fun insert(record: MatchRecord, id: Long = 0) {
        val match = record.match
        val matchId = dao.insertMatch(
            MatchEntity(
                firstPlayer = match.players.first.name,
                secondPlayer = match.players.second.name,
                bestOf = match.bestOf,
                createdOn = match.createdOn.toEpochMilli(),
                updatedOn = record.updatedOn.toEpochMilli(),
                uid = record.uid,
                id = id,
            )
        )
        for (game in match.games) {
            val gameId = dao.insertGame(GameEntity(matchId = matchId, playedOn = game.playedOn.toEpochMilli()))
            for (round in game.rounds) dao.insertRound(round.copy(id = Round.NEW_ID).toEntity(gameId))
        }
    }
}
