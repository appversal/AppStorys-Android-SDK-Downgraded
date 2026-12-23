package com.appversal.appstorys.ui.stories

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.appversal.appstorys.R
import com.appversal.appstorys.ui.common_components.parseColorString

// Sound, share and close buttons in the story viewer's header.
//
// Stories only: the dashboard's `size` and `margin` for these buttons are ignored so the
// three always match. Colours and uploaded icons still come from the dashboard.
// Same values as the Flutter SDK's story header buttons.

/** Diameter of every header button. */
internal val StoryHeaderButtonSize = 38.dp

/** Gap between header buttons. */
internal val StoryHeaderButtonGap = 12.dp

/** Space between the last button and the right edge of the screen. */
internal val StoryHeaderButtonEndMargin = 16.dp

private val BorderWidth = 1.5.dp

/**
 * A bundled 192 px icon, the box its glyph is drawn in (px, measured from the PNG) and the
 * glyph's longest side in dp. The PNGs pad their glyphs unevenly, so the glyph is sized and
 * centred on its drawn pixels rather than on the image box.
 */
internal enum class StoryHeaderIcon(
    @DrawableRes val res: Int,
    left: Int,
    top: Int,
    right: Int,
    bottom: Int,
    extent: Dp,
    val description: String
) {
    // Heavier strokes than share, so it looks as big at a slightly smaller size.
    Close(R.drawable.cross, 56, 56, 136, 136, 17.dp, "Close"),
    Share(R.drawable.share, 48, 32, 155, 144, 19.dp, "Share"),

    // The speakers are wide and short; this makes them about as tall as share.
    Mute(R.drawable.mute, 26, 42, 151, 147, 23.dp, "Mute"),
    Unmute(R.drawable.volume, 43, 43, 162, 138, 23.dp, "Unmute");

    /** Image size that draws the glyph at its extent. Can exceed the button (padding only). */
    val imageSize: Dp = extent * (192f / maxOf(right - left, bottom - top))

    /** Moves the glyph's centre onto the circle's centre. */
    val offsetX: Dp = imageSize * (0.5f - (left + right) / 2f / 192f)
    val offsetY: Dp = imageSize * (0.5f - (top + bottom) / 2f / 192f)
}

@Composable
internal fun StoryHeaderButton(
    icon: StoryHeaderIcon,
    fillColor: String?,
    iconColor: String?,
    strokeColor: String?,
    imageUrl: String?,
    onClick: () -> Unit
) {
    val hasImage = !imageUrl.isNullOrBlank()
    var imageLoaded by remember(imageUrl) { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(StoryHeaderButtonSize)
            // An uploaded icon is drawn as is, without rounding.
            .then(if (hasImage) Modifier else Modifier.clip(CircleShape))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Also shown while an uploaded icon loads and if it fails, so the story can
        // always be closed.
        if (!imageLoaded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(parseColorString(fillColor) ?: Color.Transparent, CircleShape)
                    .border(
                        BorderWidth,
                        parseColorString(strokeColor) ?: Color.Transparent,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(icon.res),
                    contentDescription = icon.description,
                    tint = parseColorString(iconColor) ?: Color.White,
                    modifier = Modifier
                        .offset(icon.offsetX, icon.offsetY)
                        // required: the image may be larger than the circle
                        .requiredSize(icon.imageSize)
                )
            }
        }
        if (hasImage) {
            AsyncImage(
                model = imageUrl,
                contentDescription = if (imageLoaded) icon.description else null,
                contentScale = ContentScale.Fit,
                onSuccess = { imageLoaded = true },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
