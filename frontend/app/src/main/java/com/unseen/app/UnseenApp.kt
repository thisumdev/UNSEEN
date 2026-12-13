package com.unseen.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// Hilt needs an Application it owns so it can build the dependency graph for the whole app.
@HiltAndroidApp
class UnseenApp : Application()
