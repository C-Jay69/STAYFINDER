package com.example.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DisclaimerDialog(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        modifier = modifier.testTag("disclaimer_dialog_container"),
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Legal Scraping & API Disclaimer",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        icon = {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Legal Notice Icon",
                tint = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column {
                Text(
                    text = "StayFinder aggregates accommodation options for short-term and long-term rentals. Please note the following key constraints regarding scraping and third-party data extraction:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                val points = listOf(
                    "**Terms of Service (ToS)**: Many commercial platforms (like Airbnb, Booking.com, and Expedia) strictly forbid standard scraper bots in their robots.txt or programmatic clauses.",
                    "**Public APIs**: Real-world apps should always utilize official API partnerships (e.g., Expedia Rapid API, Booking Affiliate Suite) rather than raw HTML parsing to prevent service blocks.",
                    "**IP Rate Limits & CAPTCHAs**: Scraping without authorization leads to rapid IP bans and CAPTCHA screens from CDNs. Production applications must use proxy networks or headless server-side environments.",
                    "**Caching Compliance**: If scraping is permitted, maintaining accurate pricing is critical. Stale data must be expired quickly (within 15 minutes) to ensure user pricing accuracy."
                )

                points.forEach { point ->
                    Text(
                        text = "• " + point.replace("**", ""), // simplified styling or inline bold
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 3.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("disclaimer_dismiss_button")
            ) {
                Text(
                    text = "I Understand",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    )
}
