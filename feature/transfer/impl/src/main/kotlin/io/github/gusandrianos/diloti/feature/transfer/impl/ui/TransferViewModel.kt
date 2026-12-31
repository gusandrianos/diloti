package io.github.gusandrianos.diloti.feature.transfer.impl.ui

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.gusandrianos.diloti.core.game.api.MatchArchive
import io.github.gusandrianos.diloti.feature.transfer.impl.data.TransferFiles
import io.github.gusandrianos.diloti.feature.transfer.impl.ui.TransferView.Message
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

internal class TransferViewModel(
    private val archive: MatchArchive,
    private val files: TransferFiles
) : ViewModel() {
    private val _state = MutableStateFlow(TransferView.State())
    val state = _state.asStateFlow()

    val fileName: String get() = files.fileName()

    fun onShare() = launchFileWork {
        val file = files.newSharedFile()
        archive.exportTo(file)
        _state.update { it.copy(shareUri = files.uriOf(file)) }
    }

    fun onSave(uri: Uri) = launchFileWork {
        val file = files.newSharedFile()
        archive.exportTo(file)
        files.copyOut(file, uri)
        show(Message.Saved)
    }

    fun onImport(uri: Uri) = launchFileWork {
        show(Message.Import(archive.importFrom(files.copyIn(uri))))
    }

    fun onMessageShown() = _state.update { it.copy(message = null) }

    fun onShareOpened() = _state.update { it.copy(shareUri = null) }

    private fun show(message: Message) = _state.update { it.copy(message = message) }

    private fun launchFileWork(work: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                work()
            } catch (e: IOException) {
                Log.w("Transfer", "File access failed", e)
                show(Message.FileError)
            }
        }
    }
}
