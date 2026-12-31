package io.github.gusandrianos.diloti

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import io.github.gusandrianos.diloti.core.game.api.model.Side
import io.github.gusandrianos.diloti.core.game.impl.di.gameModule
import io.github.gusandrianos.diloti.core.ui.R as UiR
import io.github.gusandrianos.diloti.feature.game_details.impl.R as GameDetailsR
import io.github.gusandrianos.diloti.feature.home.impl.R as HomeR
import io.github.gusandrianos.diloti.feature.match.impl.R as MatchR
import io.github.gusandrianos.diloti.feature.new_match.impl.R as NewMatchR
import io.github.gusandrianos.diloti.feature.round_entry.impl.R as RoundEntryR
import org.junit.rules.ExternalResource
import org.koin.core.context.loadKoinModules

typealias AppRule = AndroidComposeTestRule<*, MainActivity>

/** Replaces the database before the app opens it, so that stored matches are left alone. */
class InMemoryDatabaseRule : ExternalResource() {
    override fun before() = loadKoinModules(gameModule(inMemory = true))
}

/** What a user does in the app, for a match between [first] and [second]. */
@OptIn(ExperimentalTestApi::class)
class AppRobot(private val compose: AppRule, private val first: String, private val second: String) {

    fun startMatch(bestOf: Int = 1) {
        openNewMatch()
        typeName(NewMatchR.string.new_match_first, first)
        typeName(NewMatchR.string.new_match_second, second)
        if (bestOf > 1) compose.onNode(hasText(bestOf.toString()) and hasClickAction()).performScrollTo().performClick()
        confirmNewMatch()
    }

    fun openNewMatch() {
        waitFor(text(HomeR.string.home_empty_title))
        click(HomeR.string.home_new_match)
        waitFor(text(NewMatchR.string.new_match_start))
    }

    /** [index] tells fields with the same label apart. */
    fun typeName(label: Int, name: String, index: Int = 0) {
        compose.onAllNodes(hasSetTextAction() and hasText(text(label)))[index].performScrollTo().performTextInput(name)
    }

    fun confirmNewMatch() {
        compose.onNodeWithText(text(NewMatchR.string.new_match_start)).performScrollTo().performClick()
        waitFor(text(MatchR.string.match_add_round))
    }

    /** [sweeper] takes everything except the xeris: 11 points. */
    fun addRound(
        sweeper: Side,
        xeris: Pair<Int, Int> = 0 to 0,
        button: String = text(MatchR.string.match_add_round)
    ) = addRound(button) {
        val name = if (sweeper == Side.FIRST) first else second
        choose(name, CARDS)
        choose(name, GOOD_TEN)
        choose(name, GOOD_TWO)
        chooseAces(if (sweeper == Side.FIRST) 4 else 0)
        addXeris(first, xeris.first)
        addXeris(second, xeris.second)
    }

    fun addRound(button: String = text(MatchR.string.match_add_round), fill: AppRobot.() -> Unit) {
        waitFor(button)
        compose.onNodeWithText(button).performClick()
        waitFor(text(RoundEntryR.string.entry_cards))
        fill()
        click(RoundEntryR.string.entry_save)
        compose.waitUntilDoesNotExist(hasText(text(RoundEntryR.string.entry_save)), TIMEOUT)
    }

    /** [group] is needed because the names of the sides are on several rows of buttons. */
    fun choose(label: String, group: Int) {
        compose.onAllNodes(hasText(label) and hasClickAction())[group].performScrollTo().performClick()
    }

    fun chooseAces(ofFirst: Int) {
        described(UiR.string.score_description, first, ofFirst, second, 4 - ofFirst).performScrollTo().performClick()
    }

    fun addXeris(name: String, count: Int) = repeat(count) {
        described(RoundEntryR.string.entry_xeri_add, name).performScrollTo().performClick()
    }

    fun openGame(number: Int) {
        // The title of the row also has a date or a status.
        val title = hasText(text(UiR.string.game_title, number), substring = true)
        compose.onNode(title and hasClickAction()).performScrollTo().performClick()
        waitFor(text(GameDetailsR.string.game_rounds))
    }

    fun openRound(number: Int) {
        compose.onNode(round(number) and hasClickAction()).performClick()
        waitFor(text(RoundEntryR.string.entry_cards))
    }

    fun round(number: Int) = hasText(text(UiR.string.round_title, number))

    /** Waits for the scoreboard, whose names and figures are read out as one sentence. */
    fun waitForScore(firstScore: Int, secondScore: Int) {
        val description = text(UiR.string.score_description, first, firstScore, second, secondScore)
        compose.waitUntilAtLeastOneExists(hasContentDescription(description), TIMEOUT)
    }

    fun waitForWinner(name: String) = waitFor(text(UiR.string.side_won, name))

    fun waitFor(text: String) = compose.waitUntilAtLeastOneExists(hasText(text), TIMEOUT)

    fun click(label: Int) {
        compose.onNodeWithText(text(label)).performClick()
    }

    fun described(id: Int, vararg args: Any): SemanticsNodeInteraction =
        compose.onNodeWithContentDescription(text(id, *args))

    /** Read from the app, so that the tests pass in every language. */
    fun text(id: Int, vararg args: Any): String = compose.activity.getString(id, *args)

    companion object {
        const val CARDS = 0
        const val GOOD_TEN = 1
        const val GOOD_TWO = 2
        private const val TIMEOUT = 5_000L
    }
}
