package com.komoui.demo.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.komoui.themes.styles

// The iOS default transitions slide one page over the other, so every destination must be opaque.
internal fun NavGraphBuilder.opaqueComposable(route: String, content: @Composable () -> Unit) {
    composable(route) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.styles.background)) {
            content()
        }
    }
}
