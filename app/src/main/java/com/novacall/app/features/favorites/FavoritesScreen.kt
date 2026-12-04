package com.novacall.app.features.favorites

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verifier
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.novacall.app.R
import com.novacall.app.core.designsystem.NovaCallTypography
import com.novacall.app.core.navigation.NovaCallScaffold
import com.novacall.app.domain.model.Contact

/**
 * Favorites screen - shows favorite contacts
 */
@Composable
fun FavoritesScreen(
    navController: androidx.navigation.NavController
) {
    var searchQuery by remember { mutableStateOf("") }
    var showFavoritesOnly by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        // Search and filter section
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Center
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search favorites", style = NovaCallTypography.labelLarge) },
                placeholder = { Text("Name or number", style = NovaCallTypography.bodyMedium) },
                modifier = Modifier.weight(1f),
                leadingIcon = {
                    Icon(
                        imageVector = androidx.compose.material.icons.Filled.Search,
                        contentDescription = "Search favorites"
                    )
                }
            )

            Button(
                onClick = {
                    showFavoritesOnly = !showFavoritesOnly
                },
                modifier = Modifier.width(40.dp).height(32.dp),
                enabled = true
            ) {
                Icon(
                    imageVector = if (showFavoritesOnly) {
                        androidx.compose.material.icons.Filled.Favorite
                    } else {
                        androidx.compose.material.icons.Filled.FavoriteBorder
                    },
                    contentDescription = "Show all contacts",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Divider(modifier = Modifier.fillMaxWidth().padding(8.dp))

        // Favorites list (placeholder)
        if (searchQuery.isNotEmpty()) {
            Text(
                text = "No favorites found matching \"$searchQuery\"",
                style = NovaCallTypography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                modifier = Modifier.padding(32.dp)
            )
        } else {
            // Sample favorite contacts
            var favoriteIndex = 0
            var contacts = remember {
                listOf(
                    Contact(
                        id = "1",
                        displayName = "Alice Johnson",
                        photoUri = "",
                        phoneNumbers = ["+1 (555) 123-4567"],
                        isFavorite = true
                    ),
                    Contact(
                        id = "2",
                        displayName = "Bob Smith",
                        photoUri = "",
                        phoneNumbers = ["+1 (555) 987-6543"],
                        isFavorite = true
                    ),
                    Contact(
                        id = "3",
                        displayName = "Charlie Brown",
                        photoUri = "",
                        phoneNumbers = ["+1 (555) 456-7890"],
                        isFavorite = true
                    )
                )
            }

            // Filter
            val filteredContacts = when {
                searchQuery.isEmpty() && showFavoritesOnly -> contacts.filter { it.isFavorite }
                searchQuery.isNotEmpty() -> contacts.filter {
                    it.displayName.contains(searchQuery, ignoreCase = true) ||
                    it.phoneNumbers.any { it.contains(searchQuery, ignoreCase = true) }
                }
                else -> contacts
            }

            if (filteredContacts.isEmpty()) {
                Text(
                    text = "No ${if (showFavoritesOnly) "favorites" else "contacts"} found",
                    style = NovaCallTypography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    modifier = Modifier.padding(32.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    items(filteredContacts.size) { index ->
                        ContactFavoriteItem(
                            contact = filteredContacts[index],
                            onCall = {
                                // TODO: Make call
                                navController.navigate("home")
                            },
                            onMessage = {
                                // TODO: Send message
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Favorite contact list item
 */
@Composable
fun ContactFavoriteItem(
    contact: Contact,
    onCall: () -> Unit,
    onMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Contact avatar
        ContactAvatar(
            contactName = contact.displayName,
            contentDescription = "${contact.displayName}'s avatar",
            size = 40.dp
        )

        // Contact info
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = contact.displayName,
                style = NovaCallTypography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (contact.phoneNumbers.isNotEmpty()) {
                Text(
                    text = contact.phoneNumbers.first(),
                    style = NovaCallTypography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }

        // Action buttons
        Spacer(Modifier.width(8.dp))
        OutlinedButton(
            onClick = onCall,
            modifier = Modifier.width(64.dp).height(24.dp),
            content = {
                Text("Call", style = NovaCallTypography.labelSmall)
            }
        )

        OutlinedButton(
            onClick = onMessage,
            modifier = Modifier.width(64.dp).height(24.dp),
            content = {
                Text("Msg", style = NovaCallTypography.labelSmall)
            }
        )
    }
}