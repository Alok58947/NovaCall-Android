package com.novacall.app.profile

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.novacall.app.R
import com.novacall.app.core.designsystem.ContactAvatar
import com.novacall.app.core.designsystem.NovaCallTypography
import com.novacall.app.domain.model.Contact
import com.novacall.app.data.repository.ContactsRepository
import com.novacall.app.data.local.NovaCallDatabase
import dagger.hilt.android.AndroidEntryPoint

/**
 * Profile screen - shows user profile and settings
 */
@AndroidEntryPoint
class ProfileActivity : androidx.appcompat.app.AppCompatActivity() {

    private var navController: androidx.navigation.NavController? = null

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState)
        setContent {
            ProfileScreenContent(navController = findNavController(R.id.nav_host_fragment))
        }
    }

    @Composable
    fun ProfileScreenContent(
        navController: androidx.navigation.NavController
    ) {
        this@ProfileActivity.navController = navController

        Scaffold(
            bottomBar = {
                BottomNavigation {
                    NavHostControllerBottomNavItem(
                        navController = navController,
                        destination = com.novacall.app.core.navigation.BottomNavDestination.FAVORITES,
                        selected = navController.currentDestination?.route == "favorites"
                    )
                    NavHostControllerBottomNavItem(
                        navController = navController,
                        destination = com.novacall.app.core.navigation.BottomNavDestination.RECENTS,
                        selected = navController.currentDestination?.route == "recents"
                    )
                    NavHostControllerBottomNavItem(
                        navController = navController,
                        destination = com.novacall.app.core.navigation.BottomNavDestination.CONTACTS,
                        selected = navController.currentDestination?.route == "contacts"
                    )
                    NavHostControllerBottomNavItem(
                        navController = navController,
                        destination = com.novacall.app.core.navigation.BottomNavDestination.KEYPAD,
                        selected = navController.currentDestination?.route == "keypad"
                    )
                    NavHostControllerBottomNavItem(
                        navController = navController,
                        destination = com.novacall.app.core.navigation.BottomNavDestination.PROFILE,
                        selected = navController.currentDestination?.route == "profile"
                    )
                }
            }
        ) {
            NavGraph(navController = navController)
        }
    }
}

/**
 * Preview for Profile screen
 */
@Composable
fun ProfileScreenPreview() {
    ProfileScreenContent(
        navController = androidx.navigation.NavHostController(
            startDestination = "favorites"
        )
    )
}