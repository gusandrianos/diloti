package io.github.gusandrianos.diloti.core.game.api.model

const val MAX_NAME_LENGTH = 30
val matchLengths = listOf(1, 3, 5, 7)

/** The sides need different names, otherwise their scores cannot be told apart. */
fun isSameName(first: String, second: String) = first.trim().equals(second.trim(), ignoreCase = true)
