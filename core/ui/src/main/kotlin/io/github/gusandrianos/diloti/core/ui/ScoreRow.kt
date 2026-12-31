package io.github.gusandrianos.diloti.core.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.gusandrianos.diloti.core.game.api.model.Player
import io.github.gusandrianos.diloti.core.game.api.model.Score
import io.github.gusandrianos.diloti.core.game.api.model.Side
import io.github.gusandrianos.diloti.core.ui.theme.tabularNumbers

/** One entry in a grouped list: a caption, then a line with the score of each side. */
@Composable
fun ScoreRow(
    title: String,
    players: Pair<Player, Player>,
    score: Score,
    shape: Shape,
    modifier: Modifier = Modifier,
    details: String? = null,
    highlighted: Side? = score.leader,
    onClick: (() -> Unit)? = null,
) {
    val content = @Composable {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            PlayerRow(players.first, score.first, highlighted == Side.FIRST)
            PlayerRow(players.second, score.second, highlighted == Side.SECOND)
            if (details != null) {
                Text(
                    text = details,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
    val color = MaterialTheme.colorScheme.surfaceContainer
    if (onClick != null) {
        Surface(onClick = onClick, shape = shape, color = color, modifier = modifier.fillMaxWidth(), content = content)
    } else {
        Surface(
            shape = shape,
            color = color,
            modifier = modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {},
            content = content
        )
    }
}

@Composable
private fun PlayerRow(player: Player, score: Int, highlighted: Boolean) {
    val weight = if (highlighted) FontWeight.Bold else FontWeight.Normal
    Row {
        Text(
            text = player.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = weight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = score.toString(),
            style = MaterialTheme.typography.titleMedium.tabularNumbers(),
            fontWeight = weight,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}

/** Large corners on the outside of a group, small corners between its rows. */
fun groupedShape(index: Int, count: Int): Shape {
    val top = if (index == 0) 24.dp else 6.dp
    val bottom = if (index == count - 1) 24.dp else 6.dp
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}
