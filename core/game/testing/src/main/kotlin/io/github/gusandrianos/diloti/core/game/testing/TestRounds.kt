package io.github.gusandrianos.diloti.core.game.testing

import io.github.gusandrianos.diloti.core.game.api.model.MostCards
import io.github.gusandrianos.diloti.core.game.api.model.Round
import io.github.gusandrianos.diloti.core.game.api.model.Side

/** The first side takes all 11 fixed points, plus the given xeris. */
fun firstSweeps(firstXeris: Int = 0, secondXeris: Int = 0, id: Long = Round.NEW_ID) =
    Round(MostCards.FIRST, Side.FIRST, Side.FIRST, firstAces = 4, firstXeris, secondXeris, id)

/** The second side takes all 11 fixed points, plus the given xeris. */
fun secondSweeps(firstXeris: Int = 0, secondXeris: Int = 0, id: Long = Round.NEW_ID) =
    Round(MostCards.SECOND, Side.SECOND, Side.SECOND, firstAces = 0, firstXeris, secondXeris, id)
