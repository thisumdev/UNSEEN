package com.unseen.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.unseen.app.R
import com.unseen.app.ui.theme.Dimens

// One top bar for every screen in the app. The design gives it two shapes: the tab screens
// show a large green title with no back arrow, the screens opened on top of them show a
// smaller dark title behind a back arrow. Both are 64 dp, page-coloured and end in the
// profile badge, so the parameters below cover the difference.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    @DrawableRes leadingIcon: Int? = null,
    titleStyle: TextStyle? = null,
    titleColor: Color? = null,
    showProfileBadge: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {}
) {
    // A flat 1 dp line was replacing the design's soft shadow, which made every page look
    // like it started with a rule across it.
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.background,
        shadowElevation = 2.dp
    ) {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (leadingIcon != null) {
                        Icon(
                            painter = painterResource(leadingIcon),
                            contentDescription = null,
                            tint = titleColor ?: MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(Dimens.IconSize)
                                .padding(end = Dimens.SpaceExtraSmall)
                        )
                    }
                    Text(
                        text = title,
                        style = titleStyle ?: MaterialTheme.typography.titleMedium,
                        color = titleColor ?: MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
                titleContentColor = MaterialTheme.colorScheme.onBackground,
                navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            navigationIcon = {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                }
            },
            actions = {
                actions()
                if (showProfileBadge) {
                    ProfileBadge()
                }
            }
        )
    }
}

// The small green circle at the end of every bar in the design. It draws the person glyph
// rather than a photo, because no screen other than Profile has the user's picture loaded.
@Composable
private fun ProfileBadge() {
    Box(
        modifier = Modifier
            .padding(end = Dimens.SpaceSmall)
            .size(32.dp)
            .background(MaterialTheme.colorScheme.primary, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_person),
            contentDescription = stringResource(R.string.profile_title),
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(18.dp)
        )
    }
}
