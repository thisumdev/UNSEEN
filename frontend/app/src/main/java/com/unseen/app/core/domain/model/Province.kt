package com.unseen.app.core.domain.model

// The nine provinces of Sri Lanka. The text must match the backend list exactly, or the API
// rejects the post, so the filter and the form both pick from here instead of free typing.
enum class Province(val apiName: String) {
    WESTERN("Western"),
    CENTRAL("Central"),
    SOUTHERN("Southern"),
    NORTHERN("Northern"),
    EASTERN("Eastern"),
    NORTH_WESTERN("North Western"),
    NORTH_CENTRAL("North Central"),
    UVA("Uva"),
    SABARAGAMUWA("Sabaragamuwa")
}
