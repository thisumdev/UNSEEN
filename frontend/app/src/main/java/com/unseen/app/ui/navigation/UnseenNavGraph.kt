package com.unseen.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.unseen.app.R
import com.unseen.app.core.domain.model.UserRole
import com.unseen.app.feature.auth.LoginRoute
import com.unseen.app.feature.auth.RegisterRoute
import com.unseen.app.ui.theme.Dimens

@Composable
fun UnseenNavGraph(
    startDestination: String,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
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

        composable(UnseenDestinations.MEMBER_GRAPH) {
            PlaceholderScreen(stringResource(R.string.placeholder_member_area))
        }

        composable(UnseenDestinations.ADMIN_GRAPH) {
            PlaceholderScreen(stringResource(R.string.placeholder_admin_area))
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

// Temporary: stands in until the Feed and Reported Posts screens are built.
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
