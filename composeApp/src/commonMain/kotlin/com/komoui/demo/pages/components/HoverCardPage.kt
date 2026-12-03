package com.komoui.demo.pages.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.komoui.components.Avatar
import com.komoui.components.Button
import com.komoui.components.ButtonVariant
import com.komoui.components.HoverCard
import com.komoui.demo.components.ContentPageWithTitle
import com.komoui.demo.components.Layout
import com.komoui.themes.styles

@Composable
fun HoverCardPage() {
    Layout {
        Text(
            "Hover Card",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
        )

        Text(
            text = "For sighted users to preview content available behind a link, on hover or long-press.",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        ContentPageWithTitle("1. Profile card") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HoverCard(
                    card = {
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Avatar(
                                model = "https://github.com/vercel.png",
                                fallbackText = "VC",
                                contentDescription = "@nextjs"
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("@nextjs", fontWeight = FontWeight.SemiBold)
                                Text("The React Framework – created and maintained by @vercel.")
                                Text(
                                    "Joined December 2021",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.styles.mutedForeground
                                )
                            }
                        }
                    }
                ) {
                    Button(onClick = { }, variant = ButtonVariant.Link) { Text("@nextjs") }
                }
                Text(
                    text = "Hover the link. On touch devices, long-press it instead and tap outside to close.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.styles.mutedForeground
                )
            }
        }

        ContentPageWithTitle("2. Custom delays") {
            HoverCard(
                openDelayMillis = 0,
                closeDelayMillis = 1000,
                card = { Text("Opens instantly and lingers for a second after you leave.") }
            ) {
                Button(onClick = { }, variant = ButtonVariant.Outline) { Text("Hover me") }
            }
        }

        ContentPageWithTitle("3. Disabled") {
            HoverCard(enabled = false, card = { Text("You will never see this") }) {
                Button(onClick = { }, variant = ButtonVariant.Outline) { Text("No card") }
            }
        }
    }
}
