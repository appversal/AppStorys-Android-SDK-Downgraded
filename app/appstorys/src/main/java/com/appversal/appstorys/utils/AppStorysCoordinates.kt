package com.appversal.appstorys.utils

import androidx.compose.ui.geometry.Rect

data class AppStorysCoordinates(
    val x: Float,
    val y: Float,
    val width: Int,
    val height: Int,
    val boundsInParent: () -> Rect,
    val boundsInRoot: () -> Rect,
    val boundsInWindow: () -> Rect,
    // Real screen pixels, same frame for Compose and View targets — the in-page tooltip layer
    // subtracts its own screen origin from this.
    val boundsOnScreen: () -> Rect = boundsInWindow
)
