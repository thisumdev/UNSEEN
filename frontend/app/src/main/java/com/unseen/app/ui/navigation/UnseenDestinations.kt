package com.unseen.app.ui.navigation

// Route names used by the NavHost. Kept in one place so no screen types a route string by hand.
object UnseenDestinations {
    const val LOGIN = "login"
    const val REGISTER = "register"

    // Everyone signs in on the same screen; the stored role decides which area opens.
    const val MEMBER_GRAPH = "member"
    const val ADMIN_GRAPH = "admin"
}
