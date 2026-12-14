package com.unseen.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.unseen.app.R
import com.unseen.app.core.domain.model.UserRole
import com.unseen.app.feature.auth.LoginRoute
import com.unseen.app.feature.auth.RegisterRoute
import com.unseen.app.feature.comments.CommentsRoute
import com.unseen.app.feature.feed.FeedRoute
import com.unseen.app.feature.feed.FilterRoute
import com.unseen.app.feature.place.CreateEditRoute
import com.unseen.app.feature.place.PhotoGalleryRoute
import com.unseen.app.feature.place.PlaceDetailsRoute
import com.unseen.app.feature.profile.ProfileRoute
import com.unseen.app.feature.report.ReportRoute
import com.unseen.app.feature.saved.SavedRoute
import com.unseen.app.feature.settings.SettingsRoute
import com.unseen.app.feature.uploads.UploadsRoute
import com.unseen.app.ui.components.MemberBottomBar
import com.unseen.app.ui.components.isMemberTab
import com.unseen.app.ui.theme.Dimens

@Composable
fun UnseenNavGraph(
    startDestination: String,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        modifier = modifier,
        bottomBar = {
            // The tab bar belongs to the member tabs only, not to details, gallery or auth.
            if (isMemberTab(currentRoute)) {
                MemberBottomBar(
                    currentRoute = currentRoute,
                    onSelectTab = { route -> navController.openTab(route) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(UnseenDestinations.LOGIN) {
                LoginRoute(
                    onSignedIn = { role -> navController.openAreaFor(role) },
                    onGoToRegister = { navController.navigate(UnseenDestinations.REGISTER) }
                )
            }

            composable(UnseenDestinations.REGISTER) {
                RegisterRoute(
                    onSignedIn = { role -> navController.openAreaFor(role) },
                    onGoToLogin = { navController.popBackStack() }
                )
            }

            memberGraph(navController)

            composable(UnseenDestinations.ADMIN_GRAPH) {
                PlaceholderScreen(stringResource(R.string.placeholder_admin_area))
            }
        }
    }
}

// The member area: the four tabs plus the screens they open.
private fun NavGraphBuilder.memberGraph(navController: NavHostController) {
    navigation(
        route = UnseenDestinations.MEMBER_GRAPH,
        startDestination = UnseenDestinations.FEED
    ) {
        composable(UnseenDestinations.FEED) {
            FeedRoute(
                onOpenPlace = { placeId ->
                    navController.navigate(UnseenDestinations.placeDetails(placeId))
                },
                onOpenFilter = { navController.navigate(UnseenDestinations.FILTER) },
                onCreatePlace = { navController.navigate(UnseenDestinations.PLACE_CREATE) }
            )
        }

        composable(UnseenDestinations.FILTER) {
            FilterRoute(
                onBack = { navController.popBackStack() },
                onOpenPlace = { placeId ->
                    navController.navigate(UnseenDestinations.placeDetails(placeId))
                }
            )
        }

        composable(
            route = UnseenDestinations.PLACE_DETAILS,
            arguments = listOf(navArgument("placeId") { type = NavType.StringType })
        ) {
            PlaceDetailsRoute(
                onBack = { navController.popBackStack() },
                onOpenGallery = { placeId ->
                    navController.navigate(UnseenDestinations.photoGallery(placeId))
                },
                onOpenComments = { placeId ->
                    navController.navigate(UnseenDestinations.comments(placeId))
                },
                onOpenReport = { placeId ->
                    navController.navigate(UnseenDestinations.report(placeId))
                }
            )
        }

        composable(
            route = UnseenDestinations.PHOTO_GALLERY,
            arguments = listOf(navArgument("placeId") { type = NavType.StringType })
        ) {
            PhotoGalleryRoute(onBack = { navController.popBackStack() })
        }

        composable(UnseenDestinations.PLACE_CREATE) {
            CreateEditRoute(
                onBack = { navController.popBackStack() },
                onSaved = { placeId -> navController.openSavedPlace(placeId) }
            )
        }

        composable(
            route = UnseenDestinations.PLACE_EDIT,
            arguments = listOf(navArgument("placeId") { type = NavType.StringType })
        ) {
            CreateEditRoute(
                onBack = { navController.popBackStack() },
                onSaved = { placeId -> navController.openSavedPlace(placeId) }
            )
        }

        composable(
            route = UnseenDestinations.COMMENTS,
            arguments = listOf(navArgument("placeId") { type = NavType.StringType })
        ) {
            CommentsRoute(onBack = { navController.popBackStack() })
        }

        composable(
            route = UnseenDestinations.REPORT,
            arguments = listOf(navArgument("placeId") { type = NavType.StringType })
        ) {
            ReportRoute(onBack = { navController.popBackStack() })
        }

        composable(UnseenDestinations.SAVED) {
            SavedRoute(
                onOpenPlace = { placeId ->
                    navController.navigate(UnseenDestinations.placeDetails(placeId))
                }
            )
        }

        composable(UnseenDestinations.PROFILE) {
            ProfileRoute(
                onOpenMyUploads = { navController.navigate(UnseenDestinations.MY_UPLOADS) },
                onOpenSettings = { navController.navigate(UnseenDestinations.SETTINGS) }
            )
        }

        composable(UnseenDestinations.MY_UPLOADS) {
            UploadsRoute(
                onBack = { navController.popBackStack() },
                onOpenPlace = { placeId ->
                    navController.navigate(UnseenDestinations.placeDetails(placeId))
                },
                onEditPlace = { placeId ->
                    navController.navigate(UnseenDestinations.placeEdit(placeId))
                }
            )
        }

        composable(UnseenDestinations.SETTINGS) {
            SettingsRoute(
                onBack = { navController.popBackStack() },
                // Logging out must leave nothing behind, so the whole back stack goes.
                onLoggedOut = {
                    navController.navigate(UnseenDestinations.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}

// Clears Login and Register off the back stack, so the system back button cannot return to them.
private fun NavHostController.openAreaFor(role: UserRole) {
    val destination = if (role == UserRole.ADMIN) {
        UnseenDestinations.ADMIN_GRAPH
    } else {
        UnseenDestinations.MEMBER_GRAPH
    }
    navigate(destination) {
        popUpTo(0) { inclusive = true }
    }
}

// Tapping a tab keeps one copy of it on the stack and restores where the user left it.
private fun NavHostController.openTab(route: String) {
    navigate(route) {
        popUpTo(UnseenDestinations.FEED) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

// After publishing or saving, the form is replaced by the place it just wrote.
private fun NavHostController.openSavedPlace(placeId: String) {
    navigate(UnseenDestinations.placeDetails(placeId)) {
        popUpTo(UnseenDestinations.FEED)
    }
}

// Temporary: stands in until the Saved, Profile and admin screens are built.
@Composable
private fun PlaceholderScreen(text: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.ScreenPadding),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, style = MaterialTheme.typography.titleMedium)
    }
}
