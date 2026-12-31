package io.github.gusandrianos.diloti.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import io.github.gusandrianos.diloti.core.game.api.model.Match
import io.github.gusandrianos.diloti.core.game.api.model.Score
import io.github.gusandrianos.diloti.core.ui.R
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** The score that matters now: points while a game is on, games won once a series is over. */
val Match.headlineScore: Score
    get() = when {
        inProgress -> currentGame?.score ?: Score()
        bestOf > 1 -> gamesWon
        else -> games.last().score
    }

@Composable
fun Match.lengthText(): String =
    if (bestOf > 1) stringResource(R.string.best_of, bestOf) else stringResource(R.string.single_game)

/** The game being played and the games won so far. */
@Composable
fun Match.seriesText(): String = if (bestOf == 1) {
    lengthText()
} else {
    joinDetails(lengthText(), stringResource(R.string.games_won, gamesWon.first, gamesWon.second))
}

fun joinDetails(vararg details: String) = details.joinToString(" · ")

@Composable
fun Instant.dateText(): String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(this, locale) {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
            .withLocale(locale)
            .withZone(ZoneId.systemDefault())
            .format(this)
    }
}
