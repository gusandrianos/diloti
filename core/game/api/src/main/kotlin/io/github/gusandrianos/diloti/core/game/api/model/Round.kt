package io.github.gusandrianos.diloti.core.game.api.model

const val ACES_IN_DECK = 4

/**
 * The 48 cards dealt to the players are played one at a time. The first one cannot score a xeri, and
 * a xeri empties the table, so the next card cannot score one either. That leaves every second card.
 */
const val MAX_XERIS_PER_ROUND = 24

private const val MOST_CARDS_POINTS = 4
private const val GOOD_TEN_POINTS = 2
private const val GOOD_TWO_POINTS = 1
private const val ACE_POINTS = 1
private const val XERI_POINTS = 10

/** Everything that scored in one round. [goodTen] is the ten of diamonds, [goodTwo] the two of clubs. */
data class Round(
    val mostCards: MostCards,
    val goodTen: Side,
    val goodTwo: Side,
    val firstAces: Int,
    val firstXeris: Int = 0,
    val secondXeris: Int = 0,
    val id: Long = NEW_ID,
) {
    init {
        require(firstAces in 0..ACES_IN_DECK) { "Aces must be between 0 and $ACES_IN_DECK" }
        require(firstXeris >= 0 && secondXeris >= 0) { "Xeris cannot be negative" }
        require(firstXeris + secondXeris <= MAX_XERIS_PER_ROUND) { "Too many xeris for one round" }
    }

    val aces: Score get() = Score(firstAces, ACES_IN_DECK - firstAces)
    val xeris: Score get() = Score(firstXeris, secondXeris)
    val score: Score get() = scoreOf(mostCards, goodTen, goodTwo, firstAces, firstXeris, secondXeris)

    companion object {
        /** Marks a round that has not been stored yet. */
        const val NEW_ID = 0L
    }
}

/** Scores a round that may be partly filled in. Items that are still null score nothing. */
fun scoreOf(
    mostCards: MostCards?,
    goodTen: Side?,
    goodTwo: Side?,
    firstAces: Int?,
    firstXeris: Int,
    secondXeris: Int,
): Score = listOfNotNull(
    mostCards?.side?.let { Score.of(it, MOST_CARDS_POINTS) },
    goodTen?.let { Score.of(it, GOOD_TEN_POINTS) },
    goodTwo?.let { Score.of(it, GOOD_TWO_POINTS) },
    firstAces?.let { Score(it * ACE_POINTS, (ACES_IN_DECK - it) * ACE_POINTS) },
    Score(firstXeris * XERI_POINTS, secondXeris * XERI_POINTS),
).fold(Score(), Score::plus)
