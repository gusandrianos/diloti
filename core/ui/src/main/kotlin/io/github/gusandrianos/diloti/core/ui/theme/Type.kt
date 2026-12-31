package io.github.gusandrianos.diloti.core.ui.theme

import androidx.compose.ui.text.TextStyle

/** Gives every digit the same width so that scores line up and do not shift as they change. */
fun TextStyle.tabularNumbers() = copy(fontFeatureSettings = "tnum")
