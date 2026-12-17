package com.unseen.app.ui.screens.splash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.unseen.app.R
import com.unseen.app.ui.theme.LightPrimary

// The opening screen: forest green with the mountain emblem, held for four seconds by the
// nav graph. The colour is the fixed brand green, not the theme's, so it looks the same in
// dark mode and matches the window background behind it.
@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxSize(), color = LightPrimary) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_unseen_logo),
                contentDescription = stringResource(R.string.logo_description),
                tint = Color.White,
                modifier = Modifier.size(132.dp)
            )
            Text(
                text = stringResource(R.string.app_name).uppercase(),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                letterSpacing = 8.sp
            )
        }
    }
}
