package com.novacall.app.features.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextStyle
import com.novacall.app.R
import com.novacall.app.core.designsystem.NovaCallTypography
import com.novacall.app.core.designsystem.ContactAvatar
import com.novacall.app.core.navigation.BottomNavDestination
import com.novacall.app.core.navigation.NavGraph
import com.novacall.app.core.navigation.BottomNavigation
import com.novacall.app.core.navigation.NovaCallScaffold

/**
 * Home screen - main dashboard with bottom navigation
 */
@Composable
fun HomeScreen(
    navController: androidx.navigation.NavController,
    startDestination: String = "favorites"
) {
    // Set the start destination
    navController.startDestination = startDestination

    // Bottom navigation graph
    BottomNavigation(navController = navController)

    // Main content using scaffold
    NovaCallScaffold(
        navController = navController,
        selectedNav = BottomNavDestination.valueOf(startDestination.uppercase().takeIf { it in BottomNavDestination.values().map { it.name } } ?: BottomNavDestination.FAVORITES)
    ) {
        // Home content based on current destination
        when (navController.currentDestination?.route) {
            "favorites" -> {
                FavoritesContent(navController = navController)
            }
            "recents" -> {
                RecentsContent(navController = navController)
            }
            "contacts" -> {
                ContactsContent(navController = navController)
            }
            "keypad" -> {
                KeypadContent(navController = navController)
            }
            "profile" -> {
                ProfileContent(navController = navController)
            }
            else -> {
                FavoritesContent(navController = navController)
            }
        }
    }
}

/**
 * Favorites content section
 */
@Composable
fun FavoritesContent(
    navController: androidx.navigation.NavController
) {
    var filter by remember { mutableStateOf("all") }
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search favorites", style = NovaCallTypography.labelLarge) },
            placeholder = { Text("Search contacts", style = NovaCallTypography.bodyMedium) },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = {
                Icon(
                    imageVector = androidx.compose.material.icons.Filled.Search,
                    contentDescription = "Search"
                )
            }
        )

        // Empty state or favorites list
        if (searchQuery.isNotEmpty()) {
            Text(
                text = "No favorites found matching \"$searchQuery\"",
                style = NovaCallTypography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        } else {
            Text(
                text = "No favorites yet",
                style = NovaCallTypography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }

        // Add to favorites button
        Button(
            onClick = {
                // TODO: Add contact to favorites
            }
        ) {
            Text("Add to Favorites", style = NovaCallTypography.labelLarge)
        }
    }
}

/**
 * Recents content section
 */
@Composable
fun RecentsContent(
    navController: androidx.navigation.NavController
) {
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search recents", style = NovaCallTypography.labelLarge) },
            placeholder = { Text("Search calls", style = NovaCallTypography.bodyMedium) },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = {
                Icon(
                    imageVector = androidx.compose.material.icons.Filled.Search,
                    contentDescription = "Search calls"
                )
            }
        )

        // Placeholder for call list
        Text(
            text = "Recent calls will appear here",
            style = NovaCallTypography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            modifier = Modifier.padding(32.dp)
        )
    }
}

/**
 * Contacts content section
 */
@Composable
fun ContactsContent(
    navController: androidx.navigation.NavController
) {
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search contacts", style = NovaCallTypography.labelLarge) },
            placeholder = { Text("Name or number", style = NovaCallTypography.bodyMedium) },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = {
                Icon(
                    imageVector = androidx.compose.material.icons.Filled.Search,
                    contentDescription = "Search contacts"
                )
            }
        )

        // Contact list placeholder
        Text(
            text = "Contacts list will appear here",
            style = NovaCallTypography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            modifier = Modifier.padding(32.dp)
        )
    }
}

/**
 * Keypad content section
 */
@Composable
fun KeypadContent(
    navController: androidx.navigation.NavController
) {
    var dialedNumber by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        // Number buttons grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Row 1: Call, Clear, Del
            callButton("📞", onSelect = {})
            callButton("Clear", onSelect = { dialedNumber = "" })
            callButton("←", onSelect = { dialedNumber = dialedNumber.dropLast(1) })
        }

        // Row 2: 1, 2, 3
        callButton("1", onSelect = { dialedNumber += "1" })
        callButton("2", onSelect = { dialedNumber += "2" })
        callButton("3", onSelect = { dialedNumber += "3" })

        // Row 3: 4, 5, 6
        callButton("4", onSelect = { dialedNumber += "4" })
        callButton("5", onSelect = { dialedNumber += "5" })
        callButton("6", onSelect = { dialedNumber += "6" })

        // Row 4: 7, 8, 9
        callButton("7", onSelect = { dialedNumber += "7" })
        callButton("8", onSelect = { dialedNumber += "8" })
        callButton("9", onSelect = { dialedNumber += "9" })

        // Row 5: *, 0, #
        callButton("*", onSelect = { dialedNumber += "*" })
        callButton("0", onSelect = { dialedNumber += "0" })
        callButton("#", onSelect = { dialedNumber += "#" })

        // Dial button
        Spacer(Modifier.weight(1f))
        Button(
            onClick = {
                // TODO: Dial the number
                if (dialedNumber.isNotEmpty()) {
                    navController.navigate("outgoing-sim-call")
                }
            },
            modifier = Modifier
                .width(80.dp)
                .height(48.dp)
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(24.dp)),
            enabled = dialedNumber.isNotEmpty()
        ) {
            Text(
                text = "DIAL",
                style = NovaCallTypography.titleLarge.copy(
                    color = MaterialTheme.colorScheme.onPrimary
                ),
                textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.weight(1f))
    }
}

/**
 * Dial pad button style
 */
@Composable
fun callButton(
    label: String,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .background(
                if (enabled) MaterialTheme.colorScheme.surface
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onSelect)
    ) {
        Text(
            text = label,
            style = NovaCallTypography.displayMedium.copy(
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            ),
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Profile content section
 */
@Composable
fun ProfileContent(
    navController: androidx.navigation.NavController
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        // Profile avatar
        ContactAvatar(
            contactName = "Nova User",
            contentDescription = "User profile",
            size = 72.dp
        )

        Spacer(Modifier.height(16.dp))

        // User info
        Text(
            text = "Nova User",
            style = NovaCallTypography.displayMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = "novacall@example.com",
            style = NovaCallTypography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha: 0.6f)
        )

        Spacer(Modifier.height(24.dp))

        // Profile options
        OutlinedButton(
            onClick = {
                navController.navigate("settings")
            },
            modifier = Modifier.fillMaxWidth(),
            content = {
                Text("Settings", style = NovaCallTypography.labelLarge)
            }
        )

        OutlinedButton(
            onClick = {
                // TODO: Logout
            },
            modifier = Modifier.fillMaxWidth(),
            content = {
                Text("Logout", style = NovaCallTypography.labelLarge)
            }
        )
    }
}