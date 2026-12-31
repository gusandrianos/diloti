package io.github.gusandrianos.diloti.feature.new_match.impl.di

import io.github.gusandrianos.diloti.core.navigation.FeatureEntry
import io.github.gusandrianos.diloti.feature.new_match.impl.NewMatchEntry
import io.github.gusandrianos.diloti.feature.new_match.impl.ui.NewMatchViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val newMatchModule = module {
    single { NewMatchEntry() } bind FeatureEntry::class
    viewModelOf(::NewMatchViewModel)
}
