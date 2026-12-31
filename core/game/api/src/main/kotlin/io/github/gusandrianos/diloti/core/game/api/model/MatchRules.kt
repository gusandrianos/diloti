package io.github.gusandrianos.diloti.core.game.api.model

const val MAX_NAME_LENGTH = 30
val matchLengths = listOf(1, 3, 5, 7)

/** Everybody needs a different name, otherwise the scores cannot be told apart. */
fun areValidNames(names: List<String>): Boolean =
    names.all { it.isNotBlank() && it.length <= MAX_NAME_LENGTH } &&
        names.distinctBy { it.trim().lowercase() }.size == names.size

/** Checks a match that comes from outside the app, where the form did not check it. */
fun Match.isValidMatch(): Boolean =
    areValidNames(teams.first.members + teams.second.members) &&
        teams.first.members.size == teams.second.members.size &&
        bestOf in matchLengths &&
        isPossible
