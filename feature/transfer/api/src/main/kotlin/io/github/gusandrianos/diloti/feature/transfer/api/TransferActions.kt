package io.github.gusandrianos.diloti.feature.transfer.api

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable

/** Sharing, saving and importing matches, for a screen that wants to offer them. */
interface TransferActions {
    /** A menu button for a top bar. Results are shown in [snackbarHostState]. */
    @Composable
    fun Menu(hasMatches: Boolean, snackbarHostState: SnackbarHostState)
}
