package com.novacall.app.contacts

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable.clickable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.novacall.app.R
import com.novacall.app.core.designsystem.ContactAvatar
import com.novacall.app.core.designsystem.NovaCallTypography
import com.novacall.app.domain.model.Contact

/**
 * Contact detail screen - shows full contact information
 */
@Composable
fun ContactDetailScreen(
    contact: Contact,
    navController: androidx.navigation.NavController,
    onBack: () -> Unit = { navController.popBackStack() }
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        // Back button
        Button(
            onClick = onBack,
            modifier = Modifier
                .width(48.dp)
                .height(48.dp)
                .align(Alignment.Start),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Filled.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(Modifier.height(16.dp))

        // Contact avatar
        ContactAvatar(
            contactName = contact.displayName,
            contentDescription = "${contact.displayName}'s profile picture",
            size = 100.dp
        )

        Spacer(Modifier.height(24.dp))

        // Contact name
        Text(
            text = contact.displayName,
            style = NovaCallTypography.displayMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        // Phone numbers
        if (contact.phoneNumbers.isNotEmpty()) {
            Text(
                text = contact.phoneNumbers.first(),
                style = NovaCallTypography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(32.dp))

        // Contact info sections
        // Organization
        if (contact.organization.isNotEmpty() || contact.jobTitle.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Organization:",
                    style = NovaCallTypography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (contact.organization.isNotEmpty()) contact.organization else contact.jobTitle,
                    style = NovaCallTypography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Address
        if (contact.address.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Address:",
                    style = NovaCallTypography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = contact.address,
                    style = NovaCallTypography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Email addresses
        if (contact.emails.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Email:",
                    style = NovaCallTypography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = contact.emails.first(),
                    style = NovaCallTypography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.clickable(onClick = {
                        // TODO: Send email
                    })
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        // Action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Call button
            OutlinedButton(
                onClick = {
                    // TODO: Make call to this contact
                },
                modifier = Modifier.weight(1f),
                content = {
                    Text("Call", style = NovaCallTypography.labelLarge)
                }
            )

            // Message button
            OutlinedButton(
                onClick = {
                    // TODO: Send message
                },
                modifier = Modifier.weight(1f),
                content = {
                    Text("Message", style = NovaCallTypography.labelLarge)
                }
            )

            // Favorite toggle
            OutlinedButton(
                onClick = {
                    // TODO: Toggle favorite
                },
                modifier = Modifier.width(80.dp).height(32.dp),
                enabled = true,
                content = {
                    Text(
                        text = if (contact.isFavorite) "Unfavorite" : "Favorite",
                        style = NovaCallTypography.labelLarge
                    )
                }
            )
        }
    }
}