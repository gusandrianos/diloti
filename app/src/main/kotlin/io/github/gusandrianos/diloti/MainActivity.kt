package io.github.gusandrianos.diloti

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.github.gusandrianos.diloti.core.navigation.FeatureEntry
import io.github.gusandrianos.diloti.core.navigation.Navigator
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
    val backStack = rememberNavBackStack(HomeRoute)
    val navigator = remember(backStack) { Navigator(backStack) }
    NavDisplay(
        backStack = backStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            // Gives every screen its own view models and clears them when it closes.
            rememberViewModelStoreNavEntryDecorator()
        ),
        transitionSpec = { slide(SlideDirection.Start) },
        popTransitionSpec = { slide(SlideDirection.End) },
        predictivePopTransitionSpec = { slide(SlideDirection.End) },
        entryProvider = entryProvider {
            for (feature in features) with(feature) { register(navigator) }
        }
    )
}

/** Both screens move together, as if they were next to each other. */
private fun AnimatedContentTransitionScope<*>.slide(direction: SlideDirection): ContentTransform {
    val animation = tween<IntOffset>(SLIDE_MILLIS, easing = FastOutSlowInEasing)
    return slideIntoContainer(direction, animation) togetherWith slideOutOfContainer(direction, animation)
}

private const val SLIDE_MILLIS = 350
