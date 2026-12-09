package com.polka.android.presentation.model

import androidx.compose.ui.graphics.Color
import coil3.request.ImageRequest

data class Game (
    val isUserCreated: Boolean = false,
    val isInUserCollection: Boolean = false,
    val isActiveUserCreation: Boolean = false,

    val status: Set<CollectionItem.Status>?, // TODO: make status public and move it to separate file (maybe merge status from UI and data layers)
    val userRating: Int?, //
    val userRatingColor: Color?, //

    val averageSessionTime: String?, //

    val id: Long,
    val name: String, //
    val bggUrl: String?,

    val shortDescription: String?, //
    val description: String?, //
    val releaseYear: String?, //

    val gameImage: ImageRequest?, //
    val userImages: List<ImageRequest>, //
    val note: String?,

    val playerCount: String?, //
    val bestPlayerCount: String?, //
    val timeRange: String?, //
    val ageRestriction: String?, //
    val weight: String?, //
    val weightColor: Color?, //

    val designers: List<String>,
    val artists: List<String>,
    val publishers: List<String>,
    val type: List<String>,
    val categories: List<String>,
    val mechanics: List<String>,
    val tags: List<String>,

    val bggAverageRating: String?, //
    val bggAverageRatingColor: Color?,
    val polkaAverageRating: String?, //
    val polkaAverageRatingColor: Color?,
    val bggNumberOfRatings: String?, //
    val polkaNumberOfRatings: String?, //
)