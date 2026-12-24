package com.unseen.app.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.unseen.app.feature.admin.AdminViewModel
import com.unseen.app.feature.admin.reports.ReportReviewRoute
import com.unseen.app.feature.admin.reports.ReportedPostsRoute
import com.unseen.app.feature.admin.users.UsersRoute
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
import com.unseen.app.ui.components.AdminBottomBar
import com.unseen.app.ui.components.ConfirmDialog
import com.unseen.app.ui.components.MemberBottomBar
import com.unseen.app.ui.components.isAdminTab
import com.unseen.app.ui.components.isMemberTab
import com.unseen.app.ui.screens.auth.SessionExpiredScreen
import com.unseen.app.ui.screens.legal.LegalScreen
import com.unseen.app.ui.screens.splash.SplashScreen
import kotlinx.coroutines.delay

// How long the opening screen stays up before the app moves on.
private const val SPLASH_MILLIS = 4000L

@Composable
fun UnseenNavGraph(
    // Null until the stored session has been read; the splash screen waits for it.
    startDestination: String?,
    // True once a session the app was already using has gone stale while it sat in the background.
    sessionExpired: Boolean = false,
    onSessionExpiryHandled: () -> Unit = {},
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Log out is the same for all three admin screens, so one ViewModel serves the whole area.
    val adminViewModel: AdminViewModel = hiltViewModel()
    val adminState by adminViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(adminState.isLoggedOut) {
        if (adminState.isLoggedOut) {
            navController.navigate(UnseenDestinations.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    // Takes the user off whatever screen they left open and onto the Session Expired screen.
    LaunchedEffect(sessionExpired) {
        if (sessionExpired) {
            navController.navigate(UnseenDestinations.SESSION_EXPIRED) {
                popUpTo(0) { inclusive = true }
            }
            onSessionExpiryHandled()
        }
    }

    Scaffold(
        modifier = modifier,
        // Only the bottom is padded here. The status bar is left to each screen's own top bar,
        // which draws its background behind it instead of leaving a blank strip.
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            // The tab bar belongs to the tab screens only, not to details, review or auth.
            if (isMemberTab(currentRoute)) {
                MemberBottomBar(
                    currentRoute = currentRoute,
                    onSelectTab = { route -> navController.openTab(route) }
                )
            } else if (isAdminTab(currentRoute)) {
                AdminBottomBar(
                    currentRoute = currentRoute,
                    onSelectTab = { route -> navController.openAdminTab(route) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = UnseenDestinations.SPLASH,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(UnseenDestinations.SPLASH) {
                SplashScreen()
                // Wait out the four seconds and the session read, then leave nothing behind.
                LaunchedEffect(startDestination) {
                    delay(SPLASH_MILLIS)
                    if (startDestination != null) {
                        navController.navigate(startDestination) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            }

            composable(UnseenDestinations.LOGIN) {
                LoginRoute(
                    onSignedIn = { role -> navController.openAreaFor(role) },
                    onGoToRegister = { navController.navigate(UnseenDestinations.REGISTER) }
                )
            }

            composable(UnseenDestinations.REGISTER) {
                RegisterRoute(
                    onSignedIn = { role -> navController.openAreaFor(role) },
                    onGoToLogin = { navController.popBackStack() },
                    onOpenLegal = { navController.navigate(UnseenDestinations.LEGAL) }
                )
            }

            composable(UnseenDestinations.LEGAL) {
                LegalScreen(onBack = { navController.popBackStack() })
            }

            composable(UnseenDestinations.SESSION_EXPIRED) {
                SessionExpiredScreen(
                    onGoToLogin = {
                        navController.navigate(UnseenDestinations.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            memberGraph(navController)

            adminGraph(navController, onLogout = adminViewModel::onLogoutClicked)
        }
    }

    // D8: the admin log out, asked once for the whole admin area.
    if (adminState.showLogoutDialog) {
        ConfirmDialog(
            title = stringResource(R.string.dialog_logout_title),
            message = stringResource(R.string.dialog_admin_logout_message),
            confirmText = stringResource(R.string.settings_log_out),
            cancelText = stringResource(R.string.action_cancel),
            onConfirm = adminViewModel::onConfirmLogout,
            onDismiss = adminViewModel::onDismissDialog
        )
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
                // The button opens the Create tab itself, so the tab bar follows along.
                onOpenCreate = { navController.openTab(UnseenDestinations.PLACE_CREATE) }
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
            // Create is one of the four tabs, so it gets no back arrow - only Edit, which is
            // opened on top of My Uploads, has somewhere to go back to.
            CreateEditRoute(
                onBack = null,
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
                onOpenLegal = { navController.navigate(UnseenDestinations.LEGAL) },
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

// The admin area: the two tabs plus the review screen opened from the queue.
private fun NavGraphBuilder.adminGraph(
    navController: NavHostController,
    onLogout: () -> Unit
) {
    navigation(
        route = UnseenDestinations.ADMIN_GRAPH,
        startDestination = UnseenDestinations.ADMIN_REPORTS
    ) {
        composable(UnseenDestinations.ADMIN_REPORTS) {
            ReportedPostsRoute(
                onOpenReview = { placeId ->
                    navController.navigate(UnseenDestinations.adminReportReview(placeId))
                },
                onLogout = onLogout
            )
        }

        composable(
            route = UnseenDestinations.ADMIN_REPORT_REVIEW,
            arguments = listOf(navArgument("placeId") { type = NavType.StringType })
        ) {
            ReportReviewRoute(
                onBack = { navController.popBackStack() },
                onLogout = onLogout
            )
        }

        composable(UnseenDestinations.ADMIN_USERS) {
            UsersRoute(onLogout = onLogout)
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

// The admin tabs behave like the member ones: one copy each, restored where it was left.
private fun NavHostController.openAdminTab(route: String) {
    navigate(route) {
        popUpTo(UnseenDestinations.ADMIN_REPORTS) { saveState = true }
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
