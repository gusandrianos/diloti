package io.github.gusandrianos.diloti.feature.round_entry.impl.ui

import io.github.gusandrianos.diloti.core.game.api.RoundChange
import io.github.gusandrianos.diloti.core.game.api.model.MAX_XERIS_PER_ROUND
import io.github.gusandrianos.diloti.core.game.api.model.Match
import io.github.gusandrianos.diloti.core.game.api.model.MostCards
import io.github.gusandrianos.diloti.core.game.api.model.Round
import io.github.gusandrianos.diloti.core.game.api.model.Score
import io.github.gusandrianos.diloti.core.game.api.model.Side
import io.github.gusandrianos.diloti.core.game.api.model.scoreOf
import java.io.Serializable

internal class RoundEntryView {
    /** [otherRounds] is the game score without the round on screen. [match] is null while loading. */
    data class State(
        val match: Match? = null,
        val roundNumber: Int = 1,
        val otherRounds: Score = Score(),
        val isEditing: Boolean = false,
        val draft: RoundDraft = RoundDraft(),
        val error: RoundChange? = null,
        val isClosed: Boolean = false
    ) {
        val total: Score get() = otherRounds + draft.score
    }
}

/**
 * A round being filled in. The choices start empty so that a forgotten one is noticed.
 * Serializable so that it can be restored after Android stops the app in the background.
 */
internal data class RoundDraft(
    val mostCards: MostCards? = null,
    val goodTen: Side? = null,
    val goodTwo: Side? = null,
    val firstAces: Int? = null,
    val firstXeris: Int = 0,
    val secondXeris: Int = 0,
) : Serializable {
    val score: Score get() = scoreOf(mostCards, goodTen, goodTwo, firstAces, firstXeris, secondXeris)
    val canAddXeri: Boolean get() = firstXeris + secondXeris < MAX_XERIS_PER_ROUND

    /** Null while a choice is missing. */
    fun toRound(id: Long): Round? = Round(
        mostCards = mostCards ?: return null,
        goodTen = goodTen ?: return null,
        goodTwo = goodTwo ?: return null,
        firstAces = firstAces ?: return null,
        firstXeris = firstXeris,
        secondXeris = secondXeris,
        id = id
    )

    companion object {
        private const val serialVersionUID = 1L

        fun from(round: Round) = RoundDraft(
            mostCards = round.mostCards,
            goodTen = round.goodTen,
            goodTwo = round.goodTwo,
            firstAces = round.firstAces,
            firstXeris = round.firstXeris,
            secondXeris = round.secondXeris
        )
    }
}
