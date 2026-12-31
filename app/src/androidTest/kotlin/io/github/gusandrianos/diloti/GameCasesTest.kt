package io.github.gusandrianos.diloti

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasNoClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.gusandrianos.diloti.AppRobot.Companion.CARDS
import io.github.gusandrianos.diloti.AppRobot.Companion.GOOD_TEN
import io.github.gusandrianos.diloti.AppRobot.Companion.GOOD_TWO
import io.github.gusandrianos.diloti.core.game.api.model.Side
import io.github.gusandrianos.diloti.core.ui.R as UiR
import io.github.gusandrianos.diloti.feature.game_details.impl.R as GameDetailsR
import io.github.gusandrianos.diloti.feature.match.impl.R as MatchR
import io.github.gusandrianos.diloti.feature.new_match.impl.R as NewMatchR
import io.github.gusandrianos.diloti.feature.round_entry.impl.R as RoundEntryR
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The situations of a real game that decide who wins and what can still be changed. */
@RunWith(AndroidJUnit4::class)
class GameCasesTest {
    @get:Rule(order = 0)
    val inMemoryDatabase = InMemoryDatabaseRule()

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<MainActivity>()

    private val app by lazy { AppRobot(compose, "Kostas", "Maria") }

    @Test
    fun aTieAboveTheTargetNeedsAnotherRound() = with(app) {
        startMatch()
        addRound(Side.FIRST, xeris = 2 to 3)
        waitForScore(31, 30)
        addRound(Side.SECOND, xeris = 3 to 2)
        waitForScore(61, 61)
        addRound(Side.SECOND)
        waitForWinner("Maria")
        waitForScore(61, 72)
        assertNoMoreRounds()
    }

    @Test
    fun theHigherScoreWinsWhenBothPassTheTarget() = with(app) {
        startMatch()
        addRound(Side.FIRST, xeris = 2 to 3)
        addRound(Side.FIRST, xeris = 3 to 4)
        waitForWinner("Kostas")
        waitForScore(72, 70)
        assertNoMoreRounds()
    }

    @Test
    fun splitCardsGiveNobodyPoints(): Unit = with(app) {
        startMatch()
        addRound {
            choose(text(UiR.string.split_cards), CARDS)
            choose("Kostas", GOOD_TEN)
            choose("Maria", GOOD_TWO)
            chooseAces(ofFirst = 2)
        }
        waitForScore(4, 3)
        openGame(1)
        val split = text(GameDetailsR.string.round_cards, text(UiR.string.split_cards))
        compose.onNode(round(1) and hasClickAction()).assert(hasText(split, substring = true))
    }

    @Test
    fun aSeriesLocksEarlierGamesAndEndsWithEnoughWins() = with(app) {
        startMatch(bestOf = 3)
        addRound(Side.FIRST, xeris = 5 to 0)
        waitFor(text(MatchR.string.match_game_won, "Kostas", 1))
        waitForScore(61, 0)
        addRound(Side.SECOND, button = text(MatchR.string.match_start_game, 2))
        waitForScore(0, 11)
        openGame(1)
        waitFor(text(GameDetailsR.string.game_locked_hint))
        compose.onNode(round(1)).assert(hasNoClickAction())
        described(UiR.string.back).performClick()

        addRound(Side.FIRST, xeris = 6 to 0)
        waitForWinner("Kostas")
        waitForScore(2, 0)
        assertNoMoreRounds()
    }

    @Test
    fun aCorrectionCannotEndTheGameBeforeItsLastRound() = with(app) {
        startMatch()
        addRound(Side.FIRST, xeris = 4 to 0)
        addRound(Side.SECOND)
        waitForScore(51, 11)
        openGame(1)
        openRound(1)
        addXeris("Kostas", 1)
        click(RoundEntryR.string.entry_save)
        waitFor(text(RoundEntryR.string.entry_error_ends_early))
        described(UiR.string.close).performClick()
        waitFor(text(GameDetailsR.string.game_edit_hint))
        waitForScore(51, 11)
    }

    @Test
    fun twoTeamsOfTwoScoreAsTwoSides() = with(AppRobot(compose, "Kostas & Eleni", "Maria & Nikos")) {
        openNewMatch()
        click(NewMatchR.string.new_match_two_teams)
        typeName(NewMatchR.string.new_match_player, "Kostas", index = 0)
        typeName(NewMatchR.string.new_match_partner, "Eleni", index = 0)
        typeName(NewMatchR.string.new_match_player, "Maria", index = 1)
        compose.onNodeWithText(text(NewMatchR.string.new_match_start)).assertIsNotEnabled()
        typeName(NewMatchR.string.new_match_partner, "Nikos", index = 1)
        confirmNewMatch()
        addRound(Side.SECOND, xeris = 1 to 5)
        waitForWinner("Maria & Nikos")
        waitForScore(10, 61)
    }

    private fun AppRobot.assertNoMoreRounds() =
        compose.onNodeWithText(text(MatchR.string.match_add_round)).assertDoesNotExist()
}
