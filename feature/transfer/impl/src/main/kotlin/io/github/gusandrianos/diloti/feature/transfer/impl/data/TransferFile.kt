package io.github.gusandrianos.diloti.feature.transfer.impl.data

import io.github.gusandrianos.diloti.core.game.api.MatchRecord
import io.github.gusandrianos.diloti.core.game.api.model.Game
import io.github.gusandrianos.diloti.core.game.api.model.MAX_NAME_LENGTH
import io.github.gusandrianos.diloti.core.game.api.model.Match
import io.github.gusandrianos.diloti.core.game.api.model.MostCards
import io.github.gusandrianos.diloti.core.game.api.model.Player
import io.github.gusandrianos.diloti.core.game.api.model.Round
import io.github.gusandrianos.diloti.core.game.api.model.Side
import io.github.gusandrianos.diloti.core.game.api.model.isSameName
import io.github.gusandrianos.diloti.core.game.api.model.matchLengths
import kotlinx.serialization.Serializable
import java.time.Instant

internal const val FILE_APP = "diloti"

/** Raise this when an older app could no longer read the file correctly. */
internal const val FILE_VERSION = 1

private const val MAX_UID_LENGTH = 64

/** Read before the rest, so that a file from a newer app is recognised whatever else it holds. */
@Serializable
internal data class TransferHeader(val app: String, val version: Int)

/** The shared file. It is separate from the database tables so that either can change alone. */
@Serializable
internal data class TransferFile(val app: String, val version: Int, val matches: List<TransferMatch>)

@Serializable
internal data class TransferMatch(
    val uid: String,
    val firstPlayer: String,
    val secondPlayer: String,
    val bestOf: Int,
    val createdOn: Long,
    val updatedOn: Long,
    val games: List<TransferGame>,
)

@Serializable
internal data class TransferGame(val playedOn: Long, val rounds: List<TransferRound>)

@Serializable
internal data class TransferRound(
    val mostCards: MostCards,
    val goodTen: Side,
    val goodTwo: Side,
    val firstAces: Int,
    val firstXeris: Int,
    val secondXeris: Int,
)

internal fun MatchRecord.toTransfer() = TransferMatch(
    uid = uid,
    firstPlayer = match.players.first.name,
    secondPlayer = match.players.second.name,
    bestOf = match.bestOf,
    createdOn = match.createdOn.toEpochMilli(),
    updatedOn = updatedOn.toEpochMilli(),
    games = match.games.map { game -> TransferGame(game.playedOn.toEpochMilli(), game.rounds.map { it.toTransfer() }) },
)

private fun Round.toTransfer() = TransferRound(mostCards, goodTen, goodTwo, firstAces, firstXeris, secondXeris)

private fun TransferRound.toDomain() = Round(mostCards, goodTen, goodTwo, firstAces, firstXeris, secondXeris)

/**
 * Files can be edited or damaged on the way, so this throws [IllegalArgumentException] for anything
 * that could not have been played.
 */
internal fun TransferMatch.toRecord(): MatchRecord {
    require(uid.isNotBlank() && uid.length <= MAX_UID_LENGTH) { "Bad match id" }
    require(listOf(firstPlayer, secondPlayer).all { it.isNotBlank() && it.length <= MAX_NAME_LENGTH }) { "Bad name" }
    require(!isSameName(firstPlayer, secondPlayer)) { "Both sides have the same name" }
    require(bestOf in matchLengths) { "Bad match length" }
    val match = Match(
        players = Player(firstPlayer.trim()) to Player(secondPlayer.trim()),
        games = games.map { game -> Game(game.rounds.map { it.toDomain() }, Instant.ofEpochMilli(game.playedOn)) },
        bestOf = bestOf,
        createdOn = Instant.ofEpochMilli(createdOn),
    )
    require(match.isPossible) { "The games could not have been played" }
    return MatchRecord(uid, Instant.ofEpochMilli(updatedOn), match)
}
