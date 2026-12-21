package com.unseen.app.core.domain.model

// One shared place as the screens see it. Room entities and network DTOs are mapped into this.
data class Place(
    val id: String,
    val authorId: String,
    val authorName: String,
    val title: String,
    val province: String,
    val exactLocation: String,
    val category: String,
    val description: String,
    val photoUrls: List<String>,
    val likeCount: Int,
    val commentCount: Int,
    val isLiked: Boolean,
    val isSaved: Boolean,
    val createdAt: String,
    val updatedAt: String,
    // True while a like or bookmark on this place is still waiting in the outbox.
    val hasPendingChange: Boolean = false
) {
    // The backend keeps one short text per place, so up to three categories are stored in it
    // comma separated. An older post with a single category simply splits into one item.
    val categories: List<String>
        get() = category.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

// What the Create / Edit Place form sends. Photos travel separately because they are uploaded files.
data class PlaceForm(
    val title: String,
    val province: String,
    val exactLocation: String,
    val category: String,
    val description: String
)
