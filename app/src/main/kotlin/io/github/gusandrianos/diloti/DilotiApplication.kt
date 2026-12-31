package io.github.gusandrianos.diloti

import android.app.Application
import io.github.gusandrianos.diloti.core.game.impl.di.gameModule
import io.github.gusandrianos.diloti.feature.game_details.impl.di.gameDetailsModule
import io.github.gusandrianos.diloti.feature.home.impl.di.homeModule
import io.github.gusandrianos.diloti.feature.match.impl.di.matchModule
import io.github.gusandrianos.diloti.feature.new_match.impl.di.newMatchModule
import io.github.gusandrianos.diloti.feature.round_entry.impl.di.roundEntryModule
import io.github.gusandrianos.diloti.feature.transfer.impl.di.transferModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class DilotiApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@DilotiApplication)
            modules(
                gameModule(),
                homeModule,
                newMatchModule,
                matchModule,
                gameDetailsModule,
                roundEntryModule,
                transferModule
            )
        }
    }
}
