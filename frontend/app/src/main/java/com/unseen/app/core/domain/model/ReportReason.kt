package com.unseen.app.core.domain.model

// The five reasons from the specification. The text must match the backend list exactly,
// which is why the screen picks from here instead of sending its own label.
enum class ReportReason(val apiName: String) {
    INAPPROPRIATE_PHOTO("Inappropriate photo"),
    RESTRICTED_LOCATION("Restricted location"),
    WRONG_LOCATION("Wrong location"),
    SPAM("Spam"),
    OTHER("Other")
}
