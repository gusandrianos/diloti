package io.github.gusandrianos.diloti.feature.transfer.impl.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import io.github.gusandrianos.diloti.feature.transfer.api.TransferActions

internal class TransferMenuActions : TransferActions {
    @Composable
    override fun Menu(hasMatches: Boolean, snackbarHostState: SnackbarHostState) =
        TransferMenu(hasMatches, snackbarHostState)
}
