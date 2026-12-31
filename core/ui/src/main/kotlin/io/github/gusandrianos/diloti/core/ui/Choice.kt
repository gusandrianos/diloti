package io.github.gusandrianos.diloti.core.ui

/** An option in a [ChoiceGroup]. [description] is what a screen reader says instead of [label]. */
data class Choice<T>(val value: T, val label: String, val description: String = label)
