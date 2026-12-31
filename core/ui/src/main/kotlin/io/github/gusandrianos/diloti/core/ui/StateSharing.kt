package io.github.gusandrianos.diloti.core.ui

import kotlinx.coroutines.flow.SharingStarted

private const val STOP_DELAY_MILLIS = 5_000L

/** Keeps state alive across a rotation and stops reading the database when the screen is gone. */
val whileScreenVisible = SharingStarted.WhileSubscribed(STOP_DELAY_MILLIS)
