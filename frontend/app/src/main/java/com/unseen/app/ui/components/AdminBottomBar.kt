package com.unseen.app.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.unseen.app.R
import com.unseen.app.ui.navigation.UnseenDestinations

// The two admin tabs from the spec: the report queue and the member list.
private data class AdminTab(
    val route: String,
    @DrawableRes val icon: Int,
    @StringRes val label: Int
)

private val adminTabs = listOf(
    AdminTab(UnseenDestinations.ADMIN_REPORTS, R.drawable.ic_flag, R.string.tab_reported),
    AdminTab(UnseenDestinations.ADMIN_USERS, R.drawable.ic_people, R.string.tab_users)
)

@Composable
fun AdminBottomBar(
    currentRoute: String?,
    onSelectTab: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(modifier = modifier) {
        adminTabs.forEach { tab ->
            val label = stringResource(tab.label)
            NavigationBarItem(
                selected = currentRoute == tab.route,
                onClick = { onSelectTab(tab.route) },
                icon = { Icon(painterResource(tab.icon), contentDescription = label) },
                label = { Text(label) }
            )
        }
    }
}

// The bar belongs on the two tab screens only, not on Report Review.
fun isAdminTab(route: String?): Boolean = adminTabs.any { it.route == route }
