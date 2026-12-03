package com.komoui.demo.pages.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.komoui.components.Button
import com.komoui.components.ButtonVariant
import com.komoui.components.sonner.SonnerAction
import com.komoui.components.sonner.SonnerProvider
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SonnerPage() {
    val scope = rememberCoroutineScope()

    Layout {
        Text(
            "Sonner",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Spacer(modifier = Modifier.height(4.dp))

        ContentPageWithTitle("1. Sonner (snackbar)") {
            Button(
                onClick = {
                    scope.launch {
                        SonnerProvider.showMessage(
                            "This is a snackbar",
                            "Something important just happened."
                        )
                    }
                }
            ) {
                Text("Open snackbar")
            }
        }

        ContentPageWithTitle("2. Sonner with action") {
            Button(
                onClick = {
                    scope.launch {
                        SonnerProvider.showMessage(
                            "This is a snackbar",
                            "Something important just happened.",
                            action = SonnerAction("Action") {
                                scope.launch { SonnerProvider.showMessage("Action clicked") }
                            }
                        )
                    }
                }
            ) {
                Text("Open snackbar with action")
            }
        }

        ContentPageWithTitle("3. Sonner destructive") {
            Button(
                variant = ButtonVariant.Destructive,
                onClick = {
                    scope.launch {
                        SonnerProvider.showError(
                            "This is error event",
                            "Something went wrong with your request",
                            withDismissAction = true,
                        )
                    }
                }
            ) {
                Text("Open snackbar")
            }
        }

        ContentPageWithTitle("4. Sonner promise") {
            // The page container is a Box, so the two buttons need their own Row.
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        scope.launch {
                            SonnerProvider.promise(
                                loading = "Saving changes...",
                                success = { "Changes saved" },
                                error = { "Could not save changes" },
                            ) {
                                delay(2000)
                            }
                        }
                    }
                ) {
                    Text("Promise success")
                }

                Button(
                    variant = ButtonVariant.Destructive,
                    onClick = {
                        scope.launch {
                            SonnerProvider.promise<Unit>(
                                loading = "Saving changes...",
                                success = { "Changes saved" },
                                error = { "Could not save changes" },
                            ) {
                                delay(2000)
                                error("Request failed")
                            }
                        }
                    }
                ) {
                    Text("Promise error")
                }
            }
        }
    }
}