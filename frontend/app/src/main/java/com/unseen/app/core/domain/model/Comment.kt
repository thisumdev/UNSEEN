package com.unseen.app.core.domain.model

// One comment on a place. The author's name is stored on the comment itself, so reading a
// thread needs no extra lookups.
data class Comment(
    val id: String,
    val authorId: String,
    val authorName: String,
    val text: String,
    val createdAt: String
)
