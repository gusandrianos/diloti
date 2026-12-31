package io.github.gusandrianos.diloti.feature.round_entry.impl.di

import io.github.gusandrianos.diloti.core.navigation.FeatureEntry
import io.github.gusandrianos.diloti.feature.round_entry.impl.RoundEntryEntry
import io.github.gusandrianos.diloti.feature.round_entry.impl.ui.RoundEntryViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val roundEntryModule = module {
    single { RoundEntryEntry() } bind FeatureEntry::class
    viewModelOf(::RoundEntryViewModel)
}
