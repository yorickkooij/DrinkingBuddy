package com.example.drinkingbuddy.shared.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration

/** Small round watches (e.g. the 192dp / 384px emulator), where layouts need to give up some space. */
@Composable
fun isSmallScreen(): Boolean = LocalConfiguration.current.screenWidthDp < 200
