package com.unseen.app.core.domain.model

// One card in the admin's Reported Posts queue: the post plus a summary of the reports on it.
data class ReportedPost(
    val placeId: String,
    val title: String,
    val coverPhoto: String?,
    val authorName: String,
    val reportCount: Int,
    val reasons: List<String>,
    val lastReportedAt: String
)

// One report as the Report Review screen lists it.
data class ReportEntry(
    val id: String,
    val reason: String,
    val details: String?,
    val reporterName: String,
    val createdAt: String
)

// Everything the Report Review screen shows: the whole post and every open report on it.
data class ReportedPostDetail(
    val place: Place,
    val reports: List<ReportEntry>
)

// What the admin decides on a reported post. The names are the status the backend stores.
enum class ReportDecision { REMOVED, DISMISSED }
