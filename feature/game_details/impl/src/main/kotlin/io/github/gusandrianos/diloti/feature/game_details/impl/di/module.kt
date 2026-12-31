package io.github.gusandrianos.diloti.feature.game_details.impl.di

import io.github.gusandrianos.diloti.core.navigation.FeatureEntry
import io.github.gusandrianos.diloti.feature.game_details.impl.GameDetailsEntry
import io.github.gusandrianos.diloti.feature.game_details.impl.ui.GameDetailsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val gameDetailsModule = module {
    single { GameDetailsEntry() } bind FeatureEntry::class
    viewModelOf(::GameDetailsViewModel)
}
