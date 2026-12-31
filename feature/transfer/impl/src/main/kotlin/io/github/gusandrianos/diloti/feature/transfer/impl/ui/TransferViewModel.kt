package io.github.gusandrianos.diloti.feature.transfer.impl.ui

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.gusandrianos.diloti.feature.transfer.impl.data.MatchTransfer
import io.github.gusandrianos.diloti.feature.transfer.impl.data.TransferFiles
import io.github.gusandrianos.diloti.feature.transfer.impl.ui.TransferView.Message
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

internal class TransferViewModel(
    private val transfer: MatchTransfer,
    private val files: TransferFiles
) : ViewModel() {
    private val _state = MutableStateFlow(TransferView.State())
    val state = _state.asStateFlow()

    val fileName: String get() = files.fileName()

    fun onShare() = launchFileWork {
        val uri = files.writeShared(transfer.export())
        _state.update { it.copy(shareUri = uri) }
    }

    fun onSave(uri: Uri) = launchFileWork {
        files.write(uri, transfer.export())
        show(Message.Saved)
    }

    fun onImport(uri: Uri) = launchFileWork {
        show(Message.Import(transfer.import(files.read(uri))))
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
