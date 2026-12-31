package io.github.gusandrianos.diloti.core.game.impl.data

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import androidx.room3.Relation
import io.github.gusandrianos.diloti.core.game.api.model.Game
import io.github.gusandrianos.diloti.core.game.api.model.Match
import io.github.gusandrianos.diloti.core.game.api.model.MostCards
import io.github.gusandrianos.diloti.core.game.api.model.Round
import io.github.gusandrianos.diloti.core.game.api.model.Side
import io.github.gusandrianos.diloti.core.game.api.model.Team
import java.time.Instant

/**
 * The partners are null unless four people play.
 * [uid] identifies the match on every phone it is shared with. [updatedOn] tells which copy is newer.
 */
@Entity(tableName = "matches", indices = [Index("uid", unique = true)])
internal data class MatchEntity(
    val firstPlayer: String,
    val secondPlayer: String,
    val firstPartner: String?,
    val secondPartner: String?,
    val bestOf: Int,
    val createdOn: Long,
    val updatedOn: Long,
    val uid: String,
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
)

@Entity(
    tableName = "games",
    foreignKeys = [
        ForeignKey(
            entity = MatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["matchId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("matchId")],
)
internal data class GameEntity(
    val matchId: Long,
    val playedOn: Long,
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
)

@Entity(
    tableName = "rounds",
    foreignKeys = [
        ForeignKey(
            entity = GameEntity::class,
            parentColumns = ["id"],
            childColumns = ["gameId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("gameId")],
)
internal data class RoundEntity(
    val gameId: Long,
    val mostCards: MostCards,
    val goodTen: Side,
    val goodTwo: Side,
    val firstAces: Int,
    val firstXeris: Int,
    val secondXeris: Int,
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
)

internal data class GameWithRounds(
    @Embedded val game: GameEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["gameId"])
    val rounds: List<RoundEntity>,
)

internal data class MatchWithGames(
    @Embedded val match: MatchEntity,
    @Relation(entity = GameEntity::class, parentColumns = ["id"], entityColumns = ["matchId"])
    val games: List<GameWithRounds>,
)

internal fun MatchWithGames.toDomain() = Match(
    teams = Team(match.firstPlayer, match.firstPartner) to Team(match.secondPlayer, match.secondPartner),
    // Room does not order relations. Ids grow with every insert, so they give the playing order.
    games = games.sortedBy { it.game.id }.map { it.toDomain() },
    bestOf = match.bestOf,
    createdOn = Instant.ofEpochMilli(match.createdOn),
    id = match.id,
)

private fun GameWithRounds.toDomain() = Game(
    rounds = rounds.sortedBy { it.id }.map { it.toDomain() },
    playedOn = Instant.ofEpochMilli(game.playedOn),
    id = game.id,
)

private fun RoundEntity.toDomain() = Round(
    mostCards = mostCards,
    goodTen = goodTen,
    goodTwo = goodTwo,
    firstAces = firstAces,
    firstXeris = firstXeris,
    secondXeris = secondXeris,
    id = id,
)

internal fun Round.toEntity(gameId: Long) = RoundEntity(
    gameId = gameId,
    mostCards = mostCards,
    goodTen = goodTen,
    goodTwo = goodTwo,
    firstAces = firstAces,
    firstXeris = firstXeris,
    secondXeris = secondXeris,
    id = id,
)
