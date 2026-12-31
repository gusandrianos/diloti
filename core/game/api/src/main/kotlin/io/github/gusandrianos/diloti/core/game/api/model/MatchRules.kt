package io.github.gusandrianos.diloti.core.game.api.model

const val MAX_NAME_LENGTH = 30
val matchLengths = listOf(1, 3, 5, 7)

/** Checks a match that comes from outside the app, where the form did not check it. */
fun Match.isValidMatch(): Boolean {
    val names = listOf(players.first.name, players.second.name)
    return names.all { it.isNotBlank() && it.length <= MAX_NAME_LENGTH } &&
        !isSameName(names.first(), names.last()) &&
        bestOf in matchLengths &&
        isPossible
}

/** The sides need different names, otherwise their scores cannot be told apart. */
fun isSameName(first: String, second: String) = first.trim().equals(second.trim(), ignoreCase = true)
