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

// The four member tabs from the spec. Saved and Profile open their own screens in a later step.
private data class MemberTab(
    val route: String,
    @DrawableRes val icon: Int,
    @StringRes val label: Int
)

private val memberTabs = listOf(
    MemberTab(UnseenDestinations.FEED, R.drawable.ic_home, R.string.tab_home),
    MemberTab(UnseenDestinations.PLACE_CREATE, R.drawable.ic_add_circle, R.string.tab_create),
    MemberTab(UnseenDestinations.SAVED, R.drawable.ic_bookmark, R.string.tab_saved),
    MemberTab(UnseenDestinations.PROFILE, R.drawable.ic_person, R.string.tab_profile)
)

@Composable
fun MemberBottomBar(
    currentRoute: String?,
    onSelectTab: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(modifier = modifier) {
        memberTabs.forEach { tab ->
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

// The bar only belongs on the four tab screens, not on details, gallery or the filter screen.
fun isMemberTab(route: String?): Boolean = memberTabs.any { it.route == route }
