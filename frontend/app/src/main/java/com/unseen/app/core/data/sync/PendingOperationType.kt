package com.unseen.app.core.data.sync

// The writes that can be made offline and replayed later. Creating or editing a place is not
// one of them: the spec says to drop offline photo drafts first, so posts stay online-only.
enum class PendingOperationType { LIKE, SAVE, UNSAVE, REPORT }
