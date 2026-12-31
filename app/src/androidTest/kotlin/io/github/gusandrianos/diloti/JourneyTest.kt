package io.github.gusandrianos.diloti

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.gusandrianos.diloti.AppRobot.Companion.CARDS
import io.github.gusandrianos.diloti.AppRobot.Companion.GOOD_TEN
import io.github.gusandrianos.diloti.AppRobot.Companion.GOOD_TWO
import io.github.gusandrianos.diloti.core.ui.R as UiR
import io.github.gusandrianos.diloti.feature.home.impl.R as HomeR
import io.github.gusandrianos.diloti.feature.match.impl.R as MatchR
import io.github.gusandrianos.diloti.feature.round_entry.impl.R as RoundEntryR
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Plays through the real app: new match, a winning round, a correction, and deletion. */
@RunWith(AndroidJUnit4::class)
class JourneyTest {
    @get:Rule(order = 0)
    val inMemoryDatabase = InMemoryDatabaseRule()

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun scoreAMatchFromStartToFinish() = with(AppRobot(compose, "Kostas", "Maria")) {
        startMatch()
        addRound {
            compose.onNodeWithText(text(RoundEntryR.string.entry_save)).assertIsNotEnabled()
            choose("Kostas", CARDS)
            choose("Kostas", GOOD_TEN)
            choose("Maria", GOOD_TWO)
            chooseAces(ofFirst = 3)
            addXeris("Kostas", 6)
            compose.onNodeWithText(text(RoundEntryR.string.entry_total, 69, 2)).assertExists()
        }
        waitForWinner("Kostas")
        compose.onNodeWithText(text(MatchR.string.match_add_round)).assertDoesNotExist()

        openGame(1)
        openRound(1)
        described(RoundEntryR.string.entry_xeri_remove, "Kostas").performScrollTo().performClick()
        click(RoundEntryR.string.entry_save)
        waitFor(text(UiR.string.playing))
        waitForScore(59, 2)

        described(UiR.string.back).performClick()
        waitFor(text(MatchR.string.match_add_round))
        described(UiR.string.delete).performClick()
        waitFor(text(MatchR.string.match_delete_title))
        click(UiR.string.delete)
        waitFor(text(HomeR.string.home_empty_title))
    }
}
