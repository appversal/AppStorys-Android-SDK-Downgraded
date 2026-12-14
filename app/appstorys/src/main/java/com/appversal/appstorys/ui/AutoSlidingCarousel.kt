package com.appversal.appstorys.ui

import com.appversal.appstorys.utils.SdkErrorTracker
import com.appversal.appstorys.utils.GifImageLoader
import android.graphics.drawable.Drawable
import android.util.Log
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.withFrameMillis
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.appversal.appstorys.api.SoundToggle
import com.appversal.appstorys.api.WidgetDetails
import com.appversal.appstorys.ui.common_components.SoundToggleButton
import com.appversal.appstorys.ui.common_components.createSoundToggleButtonConfig
import com.appversal.appstorys.ui.modals.MediaType
import com.appversal.appstorys.ui.modals.VideoPlayerInline
import com.appversal.appstorys.ui.modals.determineMediaType
import com.appversal.appstorys.utils.isGifUrl

const val AUTO_SLIDE_DURATION = 5000L

@Composable
internal fun AutoSlidingCarousel(
    modifier: Modifier = Modifier,
    widgetDetails: WidgetDetails,
    autoSlideDuration: Long = AUTO_SLIDE_DURATION,
    autoScrollEnabled: Boolean = true,
    pagerState: PagerState,
    itemsCount: Int,
    itemContent: @Composable (index: Int) -> Unit,
    width: Dp? = null,
    useDots: Boolean? = true
) {
    val progress = rememberAutoSlideProgress(pagerState, autoSlideDuration, autoScrollEnabled)

    Box(
        modifier = modifier.then(if (width != null) Modifier.width(width) else Modifier.fillMaxWidth()),
        contentAlignment = Alignment.TopCenter
    ) {
        HorizontalPager(
            state = pagerState,
//            pageSpacing = 8.dp,
//            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp),
//            beyondViewportPageCount = 1,
        ) { page ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color.Transparent,
                ),
                modifier = Modifier,
                shape = RoundedCornerShape(
                    topStart = (widgetDetails.styling?.topLeftRadius ?: 0).dp,
                    topEnd = (widgetDetails.styling?.topRightRadius ?: 0).dp,
                    bottomStart = (widgetDetails.styling?.bottomLeftRadius ?: 0).dp,
                    bottomEnd = (widgetDetails.styling?.bottomRightRadius ?: 0).dp,
                ),
            ) {
                itemContent(page % itemsCount)
            }
        }
        if (itemsCount > 1 && useDots == true) {
            WidgetDots(pagerState, itemsCount, progress)
        }
    }
}

// Auto-advances the pager and returns the current slide's fill (0..1) for the dots loader.
// The fill is the timer, so the two can't drift. Frame clock on purpose: a tween finishes
// instantly when the device has animations off, and the slides would race.
@Composable
internal fun rememberAutoSlideProgress(
    pagerState: PagerState,
    durationMillis: Long,
    enabled: Boolean = true
): () -> Float {
    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(pagerState, enabled, isDragged) {
        progress = 0f
        while (enabled && !isDragged && pagerState.pageCount > 1) {
            val start = withFrameMillis { it }
            while (progress < 1f) {
                progress = withFrameMillis { (it - start).toFloat() / durationMillis }.coerceAtMost(1f)
            }
            progress = 0f
            // Callers that loop pass a huge pageCount, so this is always one
            // step forward; finite pagers wrap to 0.
            pagerState.animateScrollToPage((pagerState.currentPage + 1) % pagerState.pageCount)
        }
    }

    return { progress }
}

// The dots pill drawn inside the bottom of a widget's images.
@Composable
internal fun BoxScope.WidgetDots(pagerState: PagerState, itemsCount: Int, progress: () -> Float) {
    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()

    DotsIndicator(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 8.dp)
            .background(Color.Black.copy(alpha = 0.55f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        totalDots = itemsCount,
        selectedIndex = (if (isDragged) pagerState.currentPage else pagerState.targetPage) % itemsCount,
        selectedColor = Color.White,
        unSelectedColor = Color.White.copy(alpha = 0.5f),
        dotSize = 8.dp,
        selectedLength = 22.dp,
        progress = progress
    )
}

@Composable
internal fun DotsIndicator(
    modifier: Modifier = Modifier,
    totalDots: Int,
    selectedIndex: Int,
    selectedColor: Color,
    unSelectedColor: Color,
    dotSize: Dp,
    selectedLength: Dp,
    progress: (() -> Float)? = null
) {
    // A plain Row, not a LazyRow: it takes no touches, so swipes and taps on dots drawn
    // over an image still reach the image.
    Row(
        modifier = modifier
            .wrapContentWidth()
            .wrapContentHeight()
    ) {
        repeat(totalDots) { index ->
            PageIndicatorView(
                isSelected = index == selectedIndex,
                selectedColor = selectedColor,
                defaultColor = unSelectedColor,
                defaultRadius = dotSize,
                selectedLength = selectedLength,
                animationDurationInMillis = 300,
                progress = progress
            )
            if (index != totalDots - 1) {
                Spacer(modifier = Modifier.padding(horizontal = 2.dp))
            }
        }
    }
}

@Composable
internal fun PageIndicatorView(
    isSelected: Boolean,
    selectedColor: Color,
    defaultColor: Color,
    defaultRadius: Dp,
    selectedLength: Dp,
    animationDurationInMillis: Int,
    modifier: Modifier = Modifier,
    progress: (() -> Float)? = null,
) {
    // With a loader, the selected pill is an empty track that selectedColor fills.
    val color: Color by animateColorAsState(
        targetValue = if (isSelected && progress == null) {
            selectedColor
        } else {
            defaultColor
        },
        animationSpec = tween(
            durationMillis = animationDurationInMillis,
        )
    )
    val width: Dp by animateDpAsState(
        targetValue = if (isSelected) {
            selectedLength
        } else {
            defaultRadius
        },
        animationSpec = tween(
            durationMillis = animationDurationInMillis,
        )
    )

    Canvas(
        modifier = modifier
            .size(
                width = width,
                height = defaultRadius,
            ),
    ) {
        drawRoundRect(
            color = color,
            topLeft = Offset.Zero,
            size = Size(
                width = width.toPx(),
                height = defaultRadius.toPx(),
            ),
            cornerRadius = CornerRadius(
                x = defaultRadius.toPx(),
                y = defaultRadius.toPx(),
            ),
        )
        if (isSelected && progress != null) {
            drawRoundRect(
                color = selectedColor,
                size = Size(width = width.toPx() * progress(), height = defaultRadius.toPx()),
                cornerRadius = CornerRadius(defaultRadius.toPx() / 2),
            )
        }
    }
}


@Composable
internal fun CarousalImage(
    modifier: Modifier = Modifier,
    imageUrl: String,
    lottieUrl: String?,
    contentScale: ContentScale = ContentScale.Crop,
    height: Dp?,
    width: Dp? = null,
    placeHolder: Drawable? = null,
    placeholderContent: (@Composable () -> Unit)? = null,
    soundToggle: SoundToggle? = null
) {
    val context = LocalContext.current

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        when {
            !lottieUrl.isNullOrEmpty() -> {
                val composition by rememberLottieComposition(
                    spec = LottieCompositionSpec.Url(lottieUrl)
                )
                LottieAnimation(
                    composition = composition,
                    iterations = LottieConstants.IterateForever,
                    modifier = Modifier
                        .height(height ?: Dp.Unspecified)
                        .width(width ?: Dp.Unspecified)
                )
            }

            // Video slides size to the video's own aspect ratio (not the campaign's
            // width/height), so the creative is never cropped or stretched.
            determineMediaType(imageUrl) == MediaType.VIDEO -> {
                WidgetVideo(videoUrl = imageUrl, soundToggle = soundToggle)
            }

            !imageUrl.isNullOrEmpty() -> {
                if (isGifUrl(imageUrl)) {
                    val imageLoader = GifImageLoader.get(context)

                    val painter = rememberAsyncImagePainter(
                        ImageRequest.Builder(context)
                            .data(data = imageUrl).memoryCacheKey(imageUrl)
                            .diskCacheKey(imageUrl)
                            .diskCachePolicy(CachePolicy.ENABLED)
                            .memoryCachePolicy(CachePolicy.ENABLED)
                            .crossfade(true)
                            .apply(block = { size(coil.size.Size.ORIGINAL) }).build(),
                        imageLoader = imageLoader
                    )

                    Image(
                        painter = painter,
                        contentDescription = null,
                        contentScale = contentScale,
                        modifier = modifier
                            .then(if (height != null) Modifier.height(height) else Modifier)
                            .then(if (width != null) Modifier.width(width) else Modifier)
                    )
                } else {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(imageUrl)
                            .memoryCacheKey(imageUrl)
                            .diskCacheKey(imageUrl)
                            .diskCachePolicy(CachePolicy.ENABLED)
                            .memoryCachePolicy(CachePolicy.ENABLED)
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        onError = { assetError ->
                            SdkErrorTracker.onAssetFailed(
                                campaignId = null,
                                campaignType = "WID",
                                screen = null,
                                assetType = "image",
                                url = assetError.result.request.data.toString(),
                                message = assetError.result.throwable.message
                                    ?: assetError.result.throwable::class.java.simpleName
                            )
                        },
                        contentScale = contentScale,
                        modifier = modifier
                            .then(if (height != null) Modifier.height(height) else Modifier)
                            .then(if (width != null) Modifier.width(width) else Modifier.fillMaxWidth()),
                        loading = {
                            if (placeholderContent != null) {
                                Box(
                                    modifier = Modifier
                                        .then(if (height != null) Modifier.height(height) else Modifier)
                                        .then(if (width != null) Modifier.width(width) else Modifier.fillMaxWidth())
                                ) {
                                    placeholderContent()
                                }
                            } else if (placeHolder != null) {
                                Image(
                                    painter = rememberAsyncImagePainter(placeHolder),
                                    contentDescription = null,
                                    contentScale = contentScale,
                                    modifier = Modifier
                                        .then(if (height != null) Modifier.height(height) else Modifier)
                                        .then(if (width != null) Modifier.width(width) else Modifier.fillMaxWidth())
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

// Widget video slide with the dashboard's mute/unmute button in the top-right corner.
// defaultSound "yes" starts with sound; anything else starts muted.
@Composable
internal fun WidgetVideo(videoUrl: String, soundToggle: SoundToggle?) {
    var isMuted by remember(videoUrl) { mutableStateOf(soundToggle?.defaultSound != "yes") }

    Box(modifier = Modifier.fillMaxWidth()) {
        VideoPlayerInline(
            videoUrl = videoUrl,
            modifier = Modifier.fillMaxWidth(),
            muted = isMuted
        )

        if (soundToggle?.enabled != false) {
            val mute = soundToggle?.mute
            val unmute = soundToggle?.unmute
            val muteColors = mute?.color ?: mute?.colors
            val unmuteColors = unmute?.color ?: unmute?.colors

            SoundToggleButton(
                modifier = Modifier.align(Alignment.TopEnd),
                muteConfig = createSoundToggleButtonConfig(
                    fillColorString = muteColors?.fill,
                    iconColorString = muteColors?.cross,
                    strokeColorString = muteColors?.stroke,
                    marginTop = mute?.margin?.top,
                    marginEnd = mute?.margin?.right,
                    marginBottom = mute?.margin?.bottom,
                    marginStart = mute?.margin?.left,
                    size = mute?.size ?: 30,
                    imageUrl = mute?.image
                ),
                unmuteConfig = createSoundToggleButtonConfig(
                    fillColorString = unmuteColors?.fill,
                    iconColorString = unmuteColors?.cross,
                    strokeColorString = unmuteColors?.stroke,
                    marginTop = unmute?.margin?.top,
                    marginEnd = unmute?.margin?.right,
                    marginBottom = unmute?.margin?.bottom,
                    marginStart = unmute?.margin?.left,
                    size = unmute?.size ?: 30,
                    imageUrl = unmute?.image
                ),
                isMuted = isMuted,
                onToggle = { isMuted = !isMuted }
            )
        }
    }
}
