package com.unseen.app.ui.navigation

// Route names used by the NavHost. Kept in one place so no screen types a route string by hand.
object UnseenDestinations {
    // The app always opens here; it steps aside once the stored session has been read.
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"

    // Reached when a stored session has gone stale; its only way on is back to Login.
    const val SESSION_EXPIRED = "session/expired"

    // The guidelines, privacy policy and terms. It sits outside both areas because Register
    // (signed out) and Settings (signed in) both open it.
    const val LEGAL = "legal"

    // Everyone signs in on the same screen; the stored role decides which area opens.
    const val MEMBER_GRAPH = "member"
    const val ADMIN_GRAPH = "admin"

    // Member screens. The four tabs come first, then the screens opened from them.
    const val FEED = "feed"
    const val PLACE_CREATE = "place/create"
    const val SAVED = "saved"
    const val PROFILE = "profile"

    const val FILTER = "filter"
    const val PLACE_DETAILS = "place/{placeId}"
    const val PHOTO_GALLERY = "gallery/{placeId}"
    const val PLACE_EDIT = "place/edit/{placeId}"
    const val COMMENTS = "comments/{placeId}"
    const val REPORT = "report/{placeId}"
    const val MY_UPLOADS = "uploads"
    const val SETTINGS = "settings"

    // Admin screens. The two tabs come first, then the review screen opened from the queue.
    const val ADMIN_REPORTS = "admin/reports"
    const val ADMIN_USERS = "admin/users"
    const val ADMIN_REPORT_REVIEW = "admin/review/{placeId}"

    // The argument is filled in here so no caller has to build the string itself.
    fun placeDetails(placeId: String) = "place/$placeId"

    fun photoGallery(placeId: String) = "gallery/$placeId"

    fun placeEdit(placeId: String) = "place/edit/$placeId"

    fun comments(placeId: String) = "comments/$placeId"

    fun report(placeId: String) = "report/$placeId"

    fun adminReportReview(placeId: String) = "admin/review/$placeId"
}
