package io.github.gusandrianos.diloti.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.gusandrianos.diloti.core.game.api.model.Score
import io.github.gusandrianos.diloti.core.game.api.model.Team
import io.github.gusandrianos.diloti.core.ui.R
import io.github.gusandrianos.diloti.core.ui.theme.DilotiTheme
import io.github.gusandrianos.diloti.core.ui.theme.tabularNumbers

/** The score in large figures, readable from across the table. */
@Composable
fun Scoreboard(
    title: String,
    teams: Pair<Team, Team>,
    score: Score,
    details: String,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(
        R.string.score_description,
        teams.first.name,
        score.first,
        teams.second.name,
        score.second
    )
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = MaterialTheme.shapes.extraLarge,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .clearAndSetSemantics { contentDescription = description }
            ) {
                SideScore(teams.first, score.first, Modifier.weight(1f))
                SideScore(teams.second, score.second, Modifier.weight(1f))
            }
            Text(text = details, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun SideScore(team: Team, score: Int, modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Text(
            text = score.toString(),
            style = MaterialTheme.typography.displayLargeEmphasized.tabularNumbers(),
            maxLines = 1
        )
        Text(
            text = team.name,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview
@Composable
private fun ScoreboardPreview() {
    DilotiTheme {
        Scoreboard("Game 2", Team("Kostas") to Team("Maria"), Score(45, 38), "Best of 3 · Games 1–0")
    }
}
