package io.github.gusandrianos.diloti.feature.match.impl.di

import io.github.gusandrianos.diloti.core.navigation.FeatureEntry
import io.github.gusandrianos.diloti.feature.match.impl.MatchEntry
import io.github.gusandrianos.diloti.feature.match.impl.ui.MatchViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val matchModule = module {
    single { MatchEntry() } bind FeatureEntry::class
    viewModelOf(::MatchViewModel)
}
