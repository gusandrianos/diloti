package io.github.gusandrianos.diloti

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.gusandrianos.diloti.core.game.impl.di.gameModule
import io.github.gusandrianos.diloti.core.ui.R as UiR
import io.github.gusandrianos.diloti.feature.game_details.impl.R as GameDetailsR
import io.github.gusandrianos.diloti.feature.home.impl.R as HomeR
import io.github.gusandrianos.diloti.feature.match.impl.R as MatchR
import io.github.gusandrianos.diloti.feature.new_match.impl.R as NewMatchR
import io.github.gusandrianos.diloti.feature.round_entry.impl.R as RoundEntryR
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.koin.core.context.loadKoinModules

/** Plays through the real app: new match, a winning round, a correction, and deletion. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class JourneyTest {
    /** Replaces the database before the app opens it, so that stored matches are left alone. */
    @get:Rule(order = 0)
    val inMemoryDatabase = object : ExternalResource() {
        override fun before() = loadKoinModules(gameModule(inMemory = true))
    }

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun scoreAMatchFromStartToFinish() {
        waitFor(text(HomeR.string.home_empty_title))
        compose.onNodeWithText(text(HomeR.string.home_new_match)).performClick()
        waitFor(text(NewMatchR.string.new_match_start))
        nameField(NewMatchR.string.new_match_first).performTextInput("Kostas")
        nameField(NewMatchR.string.new_match_second).performTextInput("Maria")
        compose.onNodeWithText(text(NewMatchR.string.new_match_start)).performScrollTo().performClick()

        waitFor(text(MatchR.string.match_add_round))
        compose.onNodeWithText(text(MatchR.string.match_add_round)).performClick()
        waitFor(text(RoundEntryR.string.entry_cards))
        compose.onNodeWithText(text(RoundEntryR.string.entry_save)).assertIsNotEnabled()
        choice("Kostas", 0).performClick()
        choice("Kostas", 1).performClick()
        choice("Maria", 2).performClick()
        described(UiR.string.score_description, "Kostas", 3, "Maria", 1).performScrollTo().performClick()
        repeat(6) { described(RoundEntryR.string.entry_xeri_add, "Kostas").performScrollTo().performClick() }
        compose.onNodeWithText(text(RoundEntryR.string.entry_total, 69, 2)).assertExists()
        compose.onNodeWithText(text(RoundEntryR.string.entry_save)).performClick()

        waitFor(text(UiR.string.side_won, "Kostas"))
        compose.onNodeWithText(text(MatchR.string.match_add_round)).assertDoesNotExist()
        compose.onNode(hasText(text(UiR.string.game_title, 1), substring = true) and hasClickAction()).performClick()
        waitFor(text(GameDetailsR.string.game_edit_hint))
        compose.onNode(hasText(text(UiR.string.round_title, 1)) and hasClickAction()).performClick()
        waitFor(text(RoundEntryR.string.entry_cards))
        described(RoundEntryR.string.entry_xeri_remove, "Kostas").performScrollTo().performClick()
        compose.onNodeWithText(text(RoundEntryR.string.entry_save)).performClick()
        val corrected = text(UiR.string.score_description, "Kostas", 59, "Maria", 2)
        compose.waitUntilAtLeastOneExists(hasContentDescription(corrected), TIMEOUT)
        compose.onNodeWithText(text(UiR.string.playing)).assertExists()

        described(UiR.string.back).performClick()
        waitFor(text(MatchR.string.match_add_round))
        described(UiR.string.delete).performClick()
        waitFor(text(MatchR.string.match_delete_title))
        compose.onNodeWithText(text(UiR.string.delete)).performClick()
        waitFor(text(HomeR.string.home_empty_title))
    }

    /** Read from the app, so that the test passes in every language. */
    private fun text(id: Int, vararg args: Any) = compose.activity.getString(id, *args)

    private fun waitFor(text: String) = compose.waitUntilAtLeastOneExists(hasText(text), TIMEOUT)

    private fun nameField(label: Int) = compose.onNode(hasSetTextAction() and hasText(text(label)))

    private fun described(id: Int, vararg args: Any) = compose.onNodeWithContentDescription(text(id, *args))

    private fun choice(name: String, group: Int): SemanticsNodeInteraction =
        compose.onAllNodes(hasText(name) and hasClickAction())[group].performScrollTo()

    private companion object {
        const val TIMEOUT = 5_000L
    }
}
