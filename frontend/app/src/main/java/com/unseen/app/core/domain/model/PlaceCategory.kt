package com.unseen.app.core.domain.model

// The backend accepts any short text as a category, so the app keeps its own fixed list.
// Without it two members would spell the same category differently and the filter would miss posts.
enum class PlaceCategory(val apiName: String) {
    NATURE("Nature"),
    HISTORICAL("Historical"),
    CULTURAL("Cultural"),
    HIDDEN_GEM("Hidden Gem")
}
