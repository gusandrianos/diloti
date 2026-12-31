package io.github.gusandrianos.diloti

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import io.github.gusandrianos.diloti.core.navigation.FeatureEntry
import io.github.gusandrianos.diloti.core.ui.theme.DilotiTheme
import io.github.gusandrianos.diloti.feature.home.api.HomeRoute
import org.koin.android.ext.android.getKoin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val features = getKoin().getAll<FeatureEntry>()
        setContent {
            DilotiTheme {
                Screens(features)
            }
        }
    }
}

@Composable
private fun Screens(features: List<FeatureEntry>) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = HomeRoute) {
        for (feature in features) with(feature) { register(navController) }
    }
}
