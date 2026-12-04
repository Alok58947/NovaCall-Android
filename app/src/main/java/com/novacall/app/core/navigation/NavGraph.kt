package com.novacall.app.core.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerPane
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.semanticsPropertyKey
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.compose.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.popUpRoute
import com.novacall.app.features.auth.LoginActivity
import com.novacall.app.features.auth.RegistrationActivity
import com.novacall.app.features.contacts.ContactDetailActivity
import com.novacall.app.features.favorites.FavoritesActivity
import com.novacall.app.features.home.HomeActivity
import com.novacall.app.features.keypad.DialPadActivity
import com.novacall.app.features.profile.ProfileActivity
import com.novacall.app.features.settings.SettingsActivity
import com.novacall.app.telecom.IncomingCallActivity
import com.novacall.app.internetcalling.InternetCallActivity

/**
 * Bottom navigation items for Nova Call
 */
enum class BottomNavDestination {
    FAVORITES("Favorites", "favorite"),
    RECENTS("Recents", "history"),
    CONTACTS("Contacts", "contact_phone"),
    KEYPAD("Keypad", "keyboard"),
    PROFILE("Profile", "person");

    val label: String
    val icon: String

    BottomNavDestination(val label: String, val icon: String) {
        this.label = label
        this.icon = icon
    }
}

/**
 * Scaffold with Nova Call theming and bottom navigation
 */
@Composable
fun NovaCallScaffold(
    navDestination: BottomNavDestination = BottomNavDestination.FAVORITES,
    navController: NavController? = null,
    topBarContent: @Composable (() -> Unit)? = null,
    drawerContent: @Composable (() -> Unit)? = null,
    floatingActionButton: @Composable ((Dp) -> Unit)? = null,
    useLargeTitles: Boolean = false,
    content: @Composable () -> Unit
) {
    var selectedNav by remember { mutableStateOf(navDestination) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (topBarContent != null) {
                topBarContent()
            } else {
                TopAppBar(
                    modifier = Modifier.fillMaxWidth(),
                    title = {
                        when (selectedNav) {
                            BottomNavDestination.FAVORITES -> {
                                Text(
                                    text = "Favorites",
                                    style = NovaCallTypography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            BottomNavDestination.RECENTS -> {
                                Text(
                                    text = "Recents",
                                    style = NovaCallTypography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            BottomNavDestination.CONTACTS -> {
                                Text(
                                    text = "Contacts",
                                    style = NovaCallTypography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            BottomNavDestination.KEYPAD -> {
                                Text(
                                    text = "Keypad",
                                    style = NovaCallTypography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            BottomNavDestination.PROFILE -> {
                                Text(
                                    text = "Nova Call",
                                    style = NovaCallTypography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        // Search icon or profile icon
                        Icon(
                            imageVector = androidx.compose.material.icons.Filled.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                )
            }
        },
        bottomBar = {
            NavigationBar {
                selectedNav = it
            } {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (destination in BottomNavDestination.values) {
                        NavigationBarItem(
                            selected = selectedNav == destination,
                            onClick = {
                                selectedNav = destination
                                if (navController != null) {
                                    navController.navigate(
                                        when (destination) {
                                            BottomNavDestination.FAVORITES -> "favorites"
                                            BottomNavDestination.RECENTS -> "recents"
                                            BottomNavDestination.CONTACTS -> "contacts"
                                            BottomNavDestination.KEYPAD -> "keypad"
                                            BottomNavDestination.PROFILE -> "profile"
                                        }
                                    )
                                }
                            },
                            activeContentDescription = destination.label,
                            icon = {
                                Icon(
                                    imageVector = when (destination) {
                                        BottomNavDestination.FAVORITES -> androidx.compose.material.icons.Filled.FavoriteBorder
                                        BottomNavDestination.RECENTS -> androidx.compose.material.icons.Filled.History
                                        BottomNavDestination.CONTACTS -> androidx.compose.material.icons.Filled.PersonOutline
                                        BottomNavDestination.KEYPAD -> androidx.compose.material.icons.Filled.KeyboardArrowDown
                                        BottomNavDestination.PROFILE -> androidx.compose.material.icons.Filled.Person
                                    },
                                    contentDescription = destination.label,
                                    tint = if (selectedNav == destination) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            },
                            label = {
                                Text(
                                    text = destination.label,
                                    style = NovaCallTypography.labelSmall,
                                    color = if (selectedNav == destination) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        )
                    }
                }
            }
        },
        drawer = {
            if (drawerContent != null) {
                drawerContent()
            }
        },
        floatingActionButton = {
            if (floatingActionButton != null) {
                floatingActionButton(48.dp)
            }
        }
    ) {
        content()
    }
}

/**
 * Navigation graph setup for Nova Call
 */
@Composable
fun NavGraph(
    navController: NavController,
    startDestination: String = "home"
) {
    // Authentication flow - requires login/registration first
    composable("login") {
        LoginScreen(navController = navController)
    }

    composable("registration") {
        RegistrationScreen(navController = navController)
    }

    // Main flow after authentication
    composable("home") {
        HomeScreen(navController = navController)
    }

    composable("favorites") {
        FavoritesScreen(navController = navController)
    }

    composable("recents") {
        RecentsScreen(navController = navController)
    }

    composable("contacts") {
        ContactsScreen(navController = navController)
    }

    composable("keypad") {
        DialPadScreen(navController = navController)
    }

    composable("profile") {
        ProfileScreen(navController = navController)
    }

    composable("settings") {
        SettingsScreen(navController = navController)
    }

    // Calling flows
    composable("outgoing-sim-call") {
        SimCallScreen(navController = navController)
    }

    composable("internet-call") {
        InternetCallScreen(navController = navController)
    }

    composable("incoming-internet-call") {
        IncomingInternetCallScreen(navController = navController)
    }

    // Contact detail
    composable("contact-detail/{contactId}") {
        ContactDetailScreen(
            contactId = navBackStackEntry.arguments?.getString("contactId") ?: "",
            navController = navController
        )
    }
}

/**
 * Bottom navigation graph for the main app
 */
@Composable
fun BottomNavGraph(navController: NavController) {
    BottomNavigation {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Favorites
            NavHostControllerBottomNavItem(
                navController = navController,
                destination = BottomNavDestination.FAVORITES,
                selected = navController.currentDestination?.route == "favorites"
            )
            // Recents
            NavHostControllerBottomNavItem(
                navController = navController,
                destination = BottomNavDestination.RECENTS,
                selected = navController.currentDestination?.route == "recents"
            )
            // Contacts
            NavHostControllerBottomNavItem(
                navController = navController,
                destination = BottomNavDestination.CONTACTS,
                selected = navController.currentDestination?.route == "contacts"
            )
            // Keypad - centered, expands
            {
                Spacer(Modifier.weight(1f))
                NavHostControllerBottomNavItem(
                    navController = navController,
                    destination = BottomNavDestination.KEYPAD,
                    selected = navController.currentDestination?.route == "keypad"
                )
                Spacer(Modifier.weight(1f))
            }
            // Profile
            NavHostControllerBottomNavItem(
                navController = navController,
                destination = BottomNavDestination.PROFILE,
                selected = navController.currentDestination?.route == "profile"
            )
        }
    }
}

/**
 * Helper for bottom nav items with navigation controller
 */
@Composable
fun NavHostControllerBottomNavItem(
    navController: NavController,
    destination: BottomNavDestination,
    selected: Boolean,
    content: @Composable () -> Unit
) {
    Button(
        onClick = {
                            navController.navigate(
                                when (destination) {
                                    BottomNavDestination.FAVORITES -> "favorites"
                                    BottomNavDestination.RECENTS -> "recents"
                                    BottomNavDestination.CONTACTS -> "contacts"
                                    BottomNavDestination.KEYPAD -> "keypad"
                                    BottomNavDestination.PROFILE -> "profile"
                                }
                            )
                        },
        enabled = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = ButtonElevation.default
    ) {
        content()
    }
}