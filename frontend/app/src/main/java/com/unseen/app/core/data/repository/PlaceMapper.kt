package com.unseen.app.core.data.repository

import com.unseen.app.core.data.local.entity.PlaceCacheEntity
import com.unseen.app.core.data.remote.dto.PlaceResponseDto
import com.unseen.app.core.domain.model.Place

// The three layers keep their own shapes, so the conversions between them are written out here.

fun PlaceResponseDto.toEntity(): PlaceCacheEntity = PlaceCacheEntity(
    id = id,
    authorId = authorId,
    authorName = authorName,
    title = title,
    province = province,
    exactLocation = exactLocation,
    category = category,
    description = description,
    photoUrls = photoUrls,
    likeCount = likeCount,
    commentCount = commentCount,
    isLiked = isLiked,
    isSaved = isSaved,
    createdAt = createdAt,
    updatedAt = updatedAt
)

// A fresh place from the server has nothing queued, so toEntity leaves the marker at false.
fun PlaceCacheEntity.toPlace(): Place = Place(
    id = id,
    authorId = authorId,
    authorName = authorName,
    title = title,
    province = province,
    exactLocation = exactLocation,
    category = category,
    description = description,
    photoUrls = photoUrls,
    likeCount = likeCount,
    commentCount = commentCount,
    isLiked = isLiked,
    isSaved = isSaved,
    createdAt = createdAt,
    updatedAt = updatedAt,
    hasPendingChange = hasPendingChange
)
