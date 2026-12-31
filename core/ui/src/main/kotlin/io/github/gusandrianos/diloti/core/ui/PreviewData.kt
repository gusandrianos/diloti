package io.github.gusandrianos.diloti.core.ui

import io.github.gusandrianos.diloti.core.game.api.model.Game
import io.github.gusandrianos.diloti.core.game.api.model.Match
import io.github.gusandrianos.diloti.core.game.api.model.MostCards
import io.github.gusandrianos.diloti.core.game.api.model.Round
import io.github.gusandrianos.diloti.core.game.api.model.Side
import io.github.gusandrianos.diloti.core.game.api.model.Team
import java.time.Instant

private val previewRound =
    Round(MostCards.FIRST, Side.SECOND, Side.FIRST, firstAces = 3, firstXeris = 2, secondXeris = 1, id = 1)

val previewMatch = Match(
    teams = Team("Kostas") to Team("Maria"),
    games = listOf(
        Game(rounds = List(3) { previewRound.copy(id = it + 1L) }, playedOn = Instant.EPOCH, id = 1),
        Game(rounds = listOf(previewRound), playedOn = Instant.EPOCH, id = 2),
    ),
    bestOf = 3,
    createdOn = Instant.EPOCH,
    id = 1,
)
