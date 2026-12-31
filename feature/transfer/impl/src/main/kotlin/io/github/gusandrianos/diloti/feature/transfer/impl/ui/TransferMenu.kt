package io.github.gusandrianos.diloti.feature.transfer.impl.ui

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.gusandrianos.diloti.core.game.api.ImportResult
import io.github.gusandrianos.diloti.core.ui.BarButton
import io.github.gusandrianos.diloti.feature.transfer.impl.R
import io.github.gusandrianos.diloti.feature.transfer.impl.ui.TransferView.Message
import org.koin.androidx.compose.koinViewModel

/** Android has no type for database files. This one keeps the file name as it is. */
private const val FILE_TYPE = "application/octet-stream"

/** Other apps give database files different types, so the picker offers every file. */
private val importTypes = arrayOf("*/*")

@Composable
internal fun TransferMenu(
    hasMatches: Boolean,
    snackbarHostState: SnackbarHostState,
    transferViewModel: TransferViewModel = koinViewModel()
) {
    val state by transferViewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val save = rememberLauncherForActivityResult(CreateDocument(FILE_TYPE)) { it?.let(transferViewModel::onSave) }
    val open = rememberLauncherForActivityResult(OpenDocument()) { it?.let(transferViewModel::onImport) }

    val message = state.message?.text()
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            transferViewModel.onMessageShown()
        }
    }
    LaunchedEffect(state.shareUri) {
        state.shareUri?.let {
            transferViewModel.onShareOpened()
            context.share(it)
        }
    }
    Menu(
        hasMatches = hasMatches,
        onShare = transferViewModel::onShare,
        onSave = { save.launch(transferViewModel.fileName) },
        onImport = { open.launch(importTypes) }
    )
}

@Composable
private fun Menu(hasMatches: Boolean, onShare: () -> Unit, onSave: () -> Unit, onImport: () -> Unit) {
    var isOpen by remember { mutableStateOf(false) }

    @Composable
    fun Item(text: Int, enabled: Boolean, onClick: () -> Unit) = DropdownMenuItem(
        text = { Text(stringResource(text)) },
        enabled = enabled,
        onClick = {
            isOpen = false
            onClick()
        }
    )

    Box {
        BarButton(R.drawable.ic_more, stringResource(R.string.transfer_menu)) { isOpen = true }
        DropdownMenu(expanded = isOpen, onDismissRequest = { isOpen = false }) {
            Item(R.string.transfer_share, hasMatches, onShare)
            Item(R.string.transfer_save, hasMatches, onSave)
            Item(R.string.transfer_import, enabled = true, onImport)
        }
    }
}

@Composable
private fun Message.text(): String = when (this) {
    Message.Saved -> stringResource(R.string.transfer_saved)
    Message.FileError -> stringResource(R.string.transfer_error_file)
    is Message.Import -> when (result) {
        ImportResult.Invalid -> stringResource(R.string.transfer_error_invalid)
        ImportResult.FromNewerApp -> stringResource(R.string.transfer_error_newer)
        is ImportResult.Imported -> if (result.added + result.updated == 0) {
            stringResource(R.string.transfer_nothing_new)
        } else {
            stringResource(R.string.transfer_imported, result.added, result.updated)
        }
    }
}

private fun Context.share(uri: Uri) {
    val send = Intent(Intent.ACTION_SEND)
        .setType(FILE_TYPE)
        .putExtra(Intent.EXTRA_STREAM, uri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    // The share sheet needs the clip data to show the file name.
    send.clipData = ClipData.newRawUri(null, uri)
    startActivity(Intent.createChooser(send, null))
}
