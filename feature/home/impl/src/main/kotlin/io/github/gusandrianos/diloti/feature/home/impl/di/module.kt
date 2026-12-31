package io.github.gusandrianos.diloti.feature.home.impl.di

import io.github.gusandrianos.diloti.core.navigation.FeatureEntry
import io.github.gusandrianos.diloti.feature.home.impl.HomeEntry
import io.github.gusandrianos.diloti.feature.home.impl.ui.HomeViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val homeModule = module {
    single { HomeEntry() } bind FeatureEntry::class
    viewModelOf(::HomeViewModel)
}
