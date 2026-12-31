package io.github.gusandrianos.diloti.feature.transfer.impl.di

import io.github.gusandrianos.diloti.feature.transfer.api.TransferActions
import io.github.gusandrianos.diloti.feature.transfer.impl.data.MatchTransfer
import io.github.gusandrianos.diloti.feature.transfer.impl.data.TransferFiles
import io.github.gusandrianos.diloti.feature.transfer.impl.ui.TransferMenuActions
import io.github.gusandrianos.diloti.feature.transfer.impl.ui.TransferViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val transferModule = module {
    single<TransferActions> { TransferMenuActions() }
    single { MatchTransfer(get()) }
    single { TransferFiles(androidContext()) }
    viewModelOf(::TransferViewModel)
}
