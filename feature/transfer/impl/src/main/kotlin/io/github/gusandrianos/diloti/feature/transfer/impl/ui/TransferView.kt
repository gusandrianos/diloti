package io.github.gusandrianos.diloti.feature.transfer.impl.ui

import android.net.Uri
import io.github.gusandrianos.diloti.feature.transfer.impl.data.ImportResult

internal class TransferView {
    /** [message] and [shareUri] are shown once and then cleared. */
    data class State(
        val message: Message? = null,
        val shareUri: Uri? = null
    )

    sealed interface Message {
        data object Saved : Message
        data object FileError : Message
        data class Import(val result: ImportResult) : Message
    }
}
