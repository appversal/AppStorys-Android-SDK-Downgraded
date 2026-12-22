package com.appversal.appstorys.ui.stories

import android.content.Context
import com.appversal.appstorys.R
import com.appversal.appstorys.utils.GifImageLoader
import android.content.Intent
import android.content.SharedPreferences
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.FrameLayout
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import coil.compose.rememberAsyncImagePainter
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.appversal.appstorys.AppStorys
import com.appversal.appstorys.AppStorys.trackEvents
import com.appversal.appstorys.api.StoriesDetails
import com.appversal.appstorys.api.StoryGroup
import com.appversal.appstorys.api.StoryGroupStyling
import com.appversal.appstorys.api.StorySlide
import com.appversal.appstorys.api.TextStyling
import com.appversal.appstorys.ui.common_components.CommonText
import com.appversal.appstorys.ui.common_components.ShareButton
import com.appversal.appstorys.ui.common_components.createShareButtonConfig
import com.appversal.appstorys.ui.common_components.SoundToggleButton
import com.appversal.appstorys.ui.common_components.createSoundToggleButtonConfig
import com.appversal.appstorys.ui.common_components.CrossButton
import com.appversal.appstorys.ui.common_components.createCrossButtonConfig
import com.appversal.appstorys.ui.common_components.CTAButton
import com.appversal.appstorys.ui.common_components.createCTAButtonConfig
import com.appversal.appstorys.utils.VideoCache
import com.appversal.appstorys.utils.isGifUrl
import com.appversal.appstorys.utils.isLottieUrl
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray

private const val PROGRESS_UPDATE_INTERVAL_MS = 16L // ~60fps
private const val TAP_DURATION_THRESHOLD_MS = 200L
private const val VERTICAL_SWIPE_THRESHOLD = 30
private const val TOP_TAP_EXCLUSION_ZONE = 100

// ExoPlayer buffer configuration for smooth playback
private const val MIN_BUFFER_MS = 2000
private const val MAX_BUFFER_MS = 8000
private const val BUFFER_FOR_PLAYBACK_MS = 1000
private const val BUFFER_FOR_REBUFFER_MS = 2000

@Composable
internal fun StoryCircles(
    storyGroups: List<StoryGroup>,
    onStoryClick: (StoryGroup) -> Unit,
    viewedStories: List<String>
) {
    // Sort groups: unviewed first, then by order
    val sortedStoryGroups = remember(storyGroups, viewedStories) {
        storyGroups.sortedWith(
            compareByDescending<StoryGroup> { it.id !in viewedStories }
                .thenBy { it.order }
        )
    }

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .background(Color.Transparent),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(
            items = sortedStoryGroups,
            key = { storyGroup -> storyGroup.id ?: storyGroup.hashCode() }
        ) { storyGroup ->
            if (!storyGroup.thumbnail.isNullOrEmpty()) {
                StoryItem(
                    isStoryGroupViewed = viewedStories.contains(storyGroup.id),
                    imageUrl = storyGroup.thumbnail,
                    username = storyGroup.name ?: "",
                    ringColor = remember(storyGroup.ringColor) {
                        try {
                            Color(android.graphics.Color.parseColor(storyGroup.ringColor))
                        } catch (_: Exception) {
                            Color.Gray
                        }
                    },
                    nameColor = storyGroup.nameColor ?: "#000000",
                    onClick = { onStoryClick(storyGroup) },
                    groupStyling = storyGroup.styling
                )
            }
        }
    }
}

@Composable
internal fun StoryItem(
    isStoryGroupViewed: Boolean,
    imageUrl: String,
    username: String,
    ringColor: Color,
    nameColor: String,
    onClick: () -> Unit,
    groupStyling: StoryGroupStyling?
) {
    // Get styling values with fallbacks
    val ringAndImageSpace = groupStyling?.ringAndImageSpace ?: 8
    val size = (groupStyling?.size ?: 70).dp
    val ringWidth = (groupStyling?.ringWidth ?: 2).dp

    // Get state-specific styling
    val currentState = if (isStoryGroupViewed) {
        groupStyling?.storyGroupViewed
    } else {
        groupStyling?.storyGroupNotViewed
    }

    // Determine final colors - use hardcoded greys when viewed (matching React Native)
    val finalRingColor = if (isStoryGroupViewed) {
        Color(0xFFCCCCCC) // #CCCCCC
    } else {
        try {
            currentState?.ringColor?.let { Color(android.graphics.Color.parseColor(it)) }
                ?: ringColor
        } catch (_: Exception) {
            ringColor
        }
    }

    // Font decoration
    val fontDecoration = currentState?.fontDecoration
        ?: groupStyling?.name?.fontDecoration
        ?: emptyList()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(4.dp)
            .clickable(
                onClick = onClick,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ),
        content = {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(size + (ringWidth * 2) + 4.dp),
                content = {
                    // Ring/Border with corner radius
                    Box(
                        modifier = Modifier
                            .size(size + (ringWidth * 2))
                            .clip(
                                RoundedCornerShape(
                                    topStart = (groupStyling?.cornerRadius?.topLeft
                                        ?: 0).dp + (ringWidth * 2),
                                    topEnd = (groupStyling?.cornerRadius?.topRight
                                        ?: 0).dp + (ringWidth * 2),
                                    bottomStart = (groupStyling?.cornerRadius?.bottomLeft
                                        ?: 0).dp + (ringWidth * 2),
                                    bottomEnd = (groupStyling?.cornerRadius?.bottomRight
                                        ?: 0).dp + (ringWidth * 2)
                                )
                            )
                            .border(
                                width = ringWidth,
                                color = finalRingColor,
                                shape = RoundedCornerShape(
                                    topStart = (groupStyling?.cornerRadius?.topLeft
                                        ?: 0).dp + (ringWidth * 2),
                                    topEnd = (groupStyling?.cornerRadius?.topRight
                                        ?: 0).dp + (ringWidth * 2),
                                    bottomStart = (groupStyling?.cornerRadius?.bottomLeft
                                        ?: 0).dp + (ringWidth * 2),
                                    bottomEnd = (groupStyling?.cornerRadius?.bottomRight
                                        ?: 0).dp + (ringWidth * 2)
                                )
                            )
                    )

                    // Thumbnail with support for Lottie, GIF, and regular images (JPEG, PNG)
                    val thumbnailModifier = Modifier
                        .size(size - ringAndImageSpace.dp)
                        .clip(
                            RoundedCornerShape(
                                topStart = (groupStyling?.cornerRadius?.topLeft ?: 0).dp,
                                topEnd = (groupStyling?.cornerRadius?.topRight ?: 0).dp,
                                bottomStart = (groupStyling?.cornerRadius?.bottomLeft ?: 0).dp,
                                bottomEnd = (groupStyling?.cornerRadius?.bottomRight ?: 0).dp
                            )
                        )
                        .background(Color.Transparent)

                    val context = LocalContext.current

                    when {
                        // Lottie animation (.json or .lottie files)
                        isLottieUrl(imageUrl) -> {
                            val composition by rememberLottieComposition(
                                spec = LottieCompositionSpec.Url(imageUrl)
                            )
                            Box(
                                modifier = thumbnailModifier,
                                contentAlignment = Alignment.Center
                            ) {
                                LottieAnimation(
                                    composition = composition,
                                    iterations = LottieConstants.IterateForever,
                                    modifier = Modifier.fillMaxSize()
                                )
                                // Apply grey overlay for viewed stories
                                if (isStoryGroupViewed) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.White.copy(alpha = 0.4f))
                                    )
                                }
                            }
                        }

                        // GIF images
                        isGifUrl(imageUrl) -> {
                            val imageLoader = GifImageLoader.get(context)

                            val painter = rememberAsyncImagePainter(
                                ImageRequest.Builder(context)
                                    .data(imageUrl)
                                    .memoryCacheKey(imageUrl)
                                    .diskCacheKey(imageUrl)
                                    .diskCachePolicy(CachePolicy.ENABLED)
                                    .memoryCachePolicy(CachePolicy.ENABLED)
                                    .crossfade(true)
                                    .apply { size(coil.size.Size.ORIGINAL) }
                                    .build(),
                                imageLoader = imageLoader
                            )

                            Image(
                                painter = painter,
                                contentDescription = null,
                                modifier = thumbnailModifier,
                                contentScale = ContentScale.Crop,
                                alpha = if (isStoryGroupViewed) 0.6f else 1f
                            )
                        }

                        // Regular images (JPEG, PNG, etc.)
                        else -> {
                            Image(
                                painter = rememberAsyncImagePainter(imageUrl),
                                contentDescription = null,
                                modifier = thumbnailModifier,
                                contentScale = ContentScale.Crop,
                                alpha = if (isStoryGroupViewed) 0.6f else 1f
                            )
                        }
                    }
                }
            )
            Spacer(modifier = Modifier.height(4.dp))

            CommonText(
                modifier = Modifier
                    .width(60.dp)
                    .align(Alignment.CenterHorizontally),
                text = username,
                maxLines = 2,
                lineHeight = (((currentState?.fontSize ?: groupStyling?.name?.size)
                    ?: 12) * 1.2).toFloat(),
                styling = TextStyling(
                    color = if (isStoryGroupViewed) {
                        "#CCCCCC"
                    } else {
                        currentState?.fontColor ?: nameColor
                    },
                    fontSize = currentState?.fontSize ?: groupStyling?.name?.size,
                    fontFamily = "",
                    fontDecoration = fontDecoration
                )
            )
        }
    )
}

@UnstableApi
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StoryScreenContent(
    storyGroup: StoryGroup,
    slides: List<StorySlide>,
    sheetState: androidx.compose.material3.SheetState,
    onDismiss: () -> Unit,
    onStoryGroupEnd: () -> Unit,
    onStoryGroupBack: () -> Unit,
    sendEvent: (Pair<StorySlide, String>) -> Unit,
    sendClickEvent: (Pair<StorySlide, String>) -> Unit,
    campaignId: String
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Hold the screen while the viewer is up — a story is a full-screen media
    // surface and was letting the device's screen timeout cut videos mid-play.
    // keepScreenOn is the window flag scoped to this view's lifetime: released
    // automatically when the sheet is dismissed, no wake lock or permission.
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    var isHolding by remember { mutableStateOf(false) }
    // The studio's sound toggle carries the initial state: defaultSound == "no"
    // means "start muted". Previously this was ignored and every story opened
    // unmuted regardless of how it was authored.
    var isMuted by rememberSaveable {
        mutableStateOf(storyGroup.styling?.soundToggle?.defaultSound == "no")
    }
    var isDismissing by remember { mutableStateOf(false) }

    // Transition state to prevent flicker when switching slides (especially video -> image)
    var isTransitioning by remember { mutableStateOf(false) }

    // Reset slide index when story group changes - use remember with storyGroup.id as key
    var currentSlideIndex by remember(storyGroup.id) { mutableIntStateOf(0) }
    val currentSlide = remember(currentSlideIndex, slides) {
        slides.getOrNull(currentSlideIndex) ?: slides.first()
    }

    // Reset progress when story group changes
    var progress by remember(storyGroup.id) { mutableFloatStateOf(0f) }

    // Track video ready state to prevent progress bar issues
    // Don't key by storyGroup.id - we reset these in LaunchedEffect when needed
    var isVideoReady by remember { mutableStateOf(false) }
    var videoDuration by remember { mutableStateOf(0L) }
    var isBuffering by remember { mutableStateOf(false) }
    // Natural aspect ratio (width / height) of the currently loaded background video,
    // used so its "position" styling can be honoured the same way it is for images —
    // see the RESIZE_MODE_FIT branch below.
    var videoAspectRatio by remember { mutableStateOf<Float?>(null) }

    val scope = rememberCoroutineScope()

    // Use a set for O(1) lookup instead of list - reset on story group change
    val completedSlides = remember(storyGroup.id) { mutableSetOf<Int>() }

    val isImage = currentSlide.video == null
    // Longest studio-canvas (foreground) video on this slide, reported by its player
    // once ready; 0 until then / when there is none. Reset per slide below.
    var foregroundVideoMs by remember { mutableLongStateOf(0L) }
    // Image slides last slideShowTime (default 5 s) — or longer, if a foreground
    // video on them runs longer, so the video isn't cut off mid-play. Background
    // video slides are timed by the player itself (storyDuration unused there).
    val storyDuration = if (isImage) {
        maxOf((storyGroup.styling?.slideShowTime ?: 5) * 1000L, foregroundVideoMs).toInt()
    } else 0

    // True when the slide carries ANY playable video — the full-screen background
    // video and/or a studio-canvas foreground video. Drives the visibility of the
    // header sound toggle, which controls all of them together. Previously the
    // toggle keyed off the background video alone, so a slide whose only audio
    // came from a studio-canvas video had no way to be muted.
    val slideHasVideo = remember(currentSlide) {
        !isImage || currentSlide.content?.video.orEmpty().any { !it.link.isNullOrEmpty() }
    }

    // The link the share sheet should hand out: the legacy single-CTA link when
    // present, otherwise the first studio-array CTA that has a redirect. The
    // share button is offered whenever the slide has something to share — i.e.
    // any CTA at all (legacy, normal, image or swipe-up) with a link behind it,
    // rather than only the legacy link + buttonText pair.
    val shareLink: String? = remember(currentSlide) {
        currentSlide.link?.takeIf { it.isNotEmpty() }
            ?: currentSlide.content?.ctas.orEmpty()
                .firstNotNullOfOrNull { cta ->
                    (cta.redirectUrl ?: cta.url)?.takeIf { it.isNotEmpty() }
                }
    }

    // INPUT-interaction keyboard focus — when true, pauses the slide timer so
    // the user has time to type. Only set by the INPUT widget; all other
    // interactions leave it false and the slide auto-advances normally.
    var isInputFocused by remember(storyGroup.id, currentSlideIndex) { mutableStateOf(false) }

    // Optimized ExoPlayer with LoadControl for smooth playback
    val loadControl = remember {
        DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                MIN_BUFFER_MS,
                MAX_BUFFER_MS,
                BUFFER_FOR_PLAYBACK_MS,
                BUFFER_FOR_REBUFFER_MS
            )
            .setTargetBufferBytes(C.LENGTH_UNSET)
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()
    }

    // Create a single player instance that persists across story group changes
    // We'll manually reset it when story group changes instead of recreating
    val player = remember(context) {
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(VideoCache.getFactory(context)))
            .setLoadControl(loadControl)
            .build().apply {
                repeatMode = Player.REPEAT_MODE_OFF
                playWhenReady = true
                videoScalingMode = C.VIDEO_SCALING_MODE_SCALE_TO_FIT
            }
    }

    // The player is built with ExoPlayer's default volume (1f) and `isMuted` only
    // ever reached it from the toggle's click handler — so a group authored
    // defaultSound == "no" opened with the icon saying "muted" while the video
    // played out loud, until the first tap brought the two back in line. Drive
    // the volume from the state itself, like the studio-canvas videos already do.
    LaunchedEffect(player, isMuted) {
        player.volume = if (isMuted) 0f else 1f
    }

    // Properly stop and reset player when story group changes
    DisposableEffect(storyGroup.id) {
        onDispose {
            // Stop and clear when switching story groups
            player.stop()
            player.clearMediaItems()
        }
    }

    // Preload next slide images for smoother transitions
    LaunchedEffect(currentSlideIndex, slides) {
        val nextIndex = currentSlideIndex + 1
        if (nextIndex < slides.size) {
            val nextSlide = slides[nextIndex]
            nextSlide.image?.let { imageUrl ->
                val request = ImageRequest.Builder(context)
                    .data(imageUrl)
                    .memoryCacheKey(imageUrl)
                    .diskCacheKey(imageUrl)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .build()
                coil.Coil.imageLoader(context).enqueue(request)
            }
        }
    }

    // Listen for player state changes
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_READY -> {
                        isVideoReady = true
                        isBuffering = false
                        videoDuration = player.duration.coerceAtLeast(1L)
                    }

                    Player.STATE_ENDED -> {
                        // Video ended naturally
                        isBuffering = false
                    }

                    Player.STATE_BUFFERING -> {
                        // Only show buffering if we haven't received first frame yet
                        // Once video is ready, don't show buffering indicator for rebuffering
                        if (!isVideoReady) {
                            isBuffering = true
                        }
                    }

                    Player.STATE_IDLE -> {
                        isVideoReady = false
                        isBuffering = false
                    }
                }
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                // Observational only — playback behaviour is untouched.
                com.appversal.appstorys.utils.SdkErrorTracker.onAssetFailed(
                    campaignId = null,
                    campaignType = "STR",
                    screen = null,
                    assetType = "video",
                    url = null,
                    message = error.message ?: error.errorCodeName
                )
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                videoAspectRatio = if (videoSize.width > 0 && videoSize.height > 0) {
                    (videoSize.width.toFloat() * videoSize.pixelWidthHeightRatio) / videoSize.height.toFloat()
                } else {
                    null
                }
            }
        }
        player.addListener(listener)

        // Check current state immediately in case player is already ready
        when (player.playbackState) {
            Player.STATE_READY -> {
                isVideoReady = true
                isBuffering = false
                videoDuration = player.duration.coerceAtLeast(1L)
            }

            Player.STATE_BUFFERING -> {
                if (!isVideoReady) {
                    isBuffering = true
                }
            }
        }

        onDispose {
            player.removeListener(listener)
            // Release player only when the entire StoryScreenContent is disposed
            player.release()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> player.play()

                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> player.pause()

                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Reset and initialize media when slide or story group changes
    LaunchedEffect(storyGroup.id, currentSlideIndex) {
        progress = 0f
        isVideoReady = false
        isBuffering = false
        videoDuration = 0L
        foregroundVideoMs = 0L
        videoAspectRatio = null
        sendEvent(Pair(currentSlide, "IMP"))

        player.stop()
        player.clearMediaItems()

        if (!isImage && currentSlide.video != null) {
            isBuffering = true  // Set buffering true before prepare
            player.setMediaItem(MediaItem.fromUri(currentSlide.video.toUri()))
            player.prepare()
        }

        // Brief delay to allow content to settle, then hide transition overlay
        delay(50)
        isTransitioning = false
    }

    // Optimized progress tracking with better video duration handling
    LaunchedEffect(
        storyGroup.id,
        currentSlideIndex,
        isHolding,
        isDismissing,
        isVideoReady,
        isInputFocused,
        // A foreground video reporting its length mid-slide lengthens the slide;
        // the loop re-bases its start time from the current progress, so the bar
        // simply slows down rather than jumping.
        storyDuration
    ) {
        if (isHolding || isDismissing || isInputFocused) {
            return@LaunchedEffect
        }

        when {
            isImage -> {
                // Calculate the effective start time based on current progress
                val elapsedDuration = (storyDuration * progress).toLong()
                val startTime = System.currentTimeMillis() - elapsedDuration

                while (progress < 1f) {
                    val elapsedTime = System.currentTimeMillis() - startTime
                    progress = (elapsedTime.toFloat() / storyDuration).coerceIn(0f, 1f)
                    delay(PROGRESS_UPDATE_INTERVAL_MS)
                }
            }

            currentSlide.video != null -> {
                // Wait for video to be ready before tracking progress
                if (!isVideoReady || videoDuration <= 0L) {
                    return@LaunchedEffect
                }

                while (progress < 1f && isVideoReady) {
                    val currentPos = player.currentPosition.coerceAtLeast(0L)
                    val duration = videoDuration.coerceAtLeast(1L)
                    progress = (currentPos.toFloat() / duration).coerceIn(0f, 1f)
                    delay(PROGRESS_UPDATE_INTERVAL_MS)
                }

                // A tap stops the player, which ends this loop early. The tap already changed
                // the slide, so advancing here too would skip one. A failed video still advances.
                if (progress < 1f && player.playerError == null) return@LaunchedEffect
            }
        }

        if (!completedSlides.contains(currentSlideIndex)) {
            completedSlides.add(currentSlideIndex)
        }

        // Stop player and show transition overlay before changing slide to prevent flicker
        player.stop()
        isTransitioning = true

        currentSlideIndex = when {
            currentSlideIndex < slides.lastIndex -> currentSlideIndex + 1
            else -> {
                onStoryGroupEnd()
                completedSlides.clear()
                0
            }
        }
    }

    LaunchedEffect(sheetState.targetValue) {
        isDismissing = sheetState.targetValue == SheetValue.Hidden
    }

    LaunchedEffect(isHolding, isDismissing, isInputFocused) {
        when {
            isDismissing || isHolding || isInputFocused -> player.pause()
            else -> player.play()
        }
    }

    // Material3's sheet wraps its content in imePadding(), so an open keyboard shrinks
    // the sheet and the whole canvas re-fits smaller and higher. Keep measuring at the
    // keyboard-closed height; the part behind the keyboard is simply clipped, and only
    // the focused input interaction moves (see StorySlideForeground).
    val ime = WindowInsets.ime
    val closedHeight = remember(LocalConfiguration.current) { intArrayOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding() // keep canvas and background within the safe area
            // Must stay after navigationBarsPadding: the IME consumes the nav inset, so
            // outside it the canvas would grow by one nav bar while the keyboard is open.
            .layout { measurable, constraints ->
                closedHeight[0] =
                    if (ime.getBottom(this) == 0) constraints.maxHeight
                    else maxOf(closedHeight[0], constraints.maxHeight)
                val placeable = measurable.measure(
                    constraints.copy(minHeight = closedHeight[0], maxHeight = closedHeight[0])
                )
                layout(placeable.width, constraints.constrainHeight(placeable.height)) {
                    placeable.place(0, 0)
                }
            }
            .pointerInput(storyGroup.id, slides.size, currentSlideIndex) {
                var startPosition: Offset? = null
                var startTime = 0L
                var hasMovedVertically = false
                var isCurrentlyHolding = false

                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        val change = event.changes.firstOrNull() ?: continue

                        when {
                            change.changedToDown() -> {
                                startPosition = change.position
                                startTime = System.currentTimeMillis()
                                hasMovedVertically = false
                                isCurrentlyHolding = true
                                isHolding = true
                                change.consume()
                            }

                            change.pressed && startPosition != null -> {
                                val currentPosition = change.position
                                val deltaY = kotlin.math.abs(currentPosition.y - startPosition!!.y)
                                val deltaX = kotlin.math.abs(currentPosition.x - startPosition!!.x)

                                // If there's significant vertical movement, it's likely a dismiss gesture
                                if (deltaY > VERTICAL_SWIPE_THRESHOLD && deltaY > deltaX) {
                                    hasMovedVertically = true
                                }
                            }

                            change.changedToUp() && isCurrentlyHolding -> {
                                isCurrentlyHolding = false
                                isHolding = false

                                val duration = System.currentTimeMillis() - startTime
                                val tapPosition = startPosition ?: change.position

                                // Only navigate if:
                                // 1. Quick tap (< TAP_DURATION_THRESHOLD_MS)
                                // 2. No vertical movement (not a swipe down)
                                // 3. Not in top area (progress bar region)
                                if (duration < TAP_DURATION_THRESHOLD_MS &&
                                    !hasMovedVertically &&
                                    tapPosition.y > TOP_TAP_EXCLUSION_ZONE
                                ) {

                                    val screenWidth = size.width
                                    val isLeftTap = tapPosition.x < screenWidth / 2
                                    val isRightTap = !isLeftTap
                                    val lastSlideIndex = slides.lastIndex

                                    when {
                                        // ⬅️ Left tap → previous slide
                                        isLeftTap && currentSlideIndex > 0 -> {
                                            // Remove BOTH: the slide being left AND the
                                            // destination slide — the destination was marked
                                            // completed when we moved forward past it, which
                                            // kept its progress bar pinned at full instead of
                                            // refilling from zero on the way back.
                                            completedSlides.remove(currentSlideIndex)
                                            completedSlides.remove(currentSlideIndex - 1)
                                            // Stop player and show transition overlay immediately to prevent flicker
                                            player.stop()
                                            isTransitioning = true
                                            progress =
                                                0f  // Reset progress immediately before changing slide
                                            currentSlideIndex--
                                        }

                                        // ⬅️ Left tap on first slide → previous story group
                                        isLeftTap && currentSlideIndex == 0 -> {
                                            onStoryGroupBack()
                                        }

                                        // ➡️ Right tap → next slide
                                        isRightTap && currentSlideIndex < lastSlideIndex -> {
                                            completedSlides.add(currentSlideIndex)
                                            // Stop player and show transition overlay immediately to prevent flicker
                                            player.stop()
                                            isTransitioning = true
                                            progress =
                                                0f  // Reset progress immediately before changing slide
                                            currentSlideIndex++
                                        }

                                        // ➡️ Right tap on last slide → next story group
                                        isRightTap && currentSlideIndex == lastSlideIndex -> {
                                            onStoryGroupEnd()
                                        }
                                    }
                                }

                                startPosition = null
                                change.consume()
                            }
                        }
                    }
                }
            },
        content = {
            // ── Layer 1: Background colour / gradient ────────────────────────────────
            // Always fills the full safe-area screen regardless of canvas aspect ratio.
            StorySlideBackgroundColour(currentSlide.styling?.background)

            // ── Layers 2 & 3: inside BoxWithConstraints so canvas dimensions are ──────
            // computed once and shared between background media and foreground content.
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val designW =
                    currentSlide.content?.canva?.width?.takeIf { it > 0f } ?: STORY_DESIGN_WIDTH
                val designH =
                    currentSlide.content?.canva?.height?.takeIf { it > 0f } ?: STORY_DESIGN_HEIGHT
                val aspect = designH / designW
                val fitByW = maxWidth * aspect <= maxHeight
                val canvasW = if (fitByW) maxWidth else maxHeight / aspect
                val canvasH = if (fitByW) maxWidth * aspect else maxHeight

                // Background media metadata from the slide styling.
                val mediaMeta = currentSlide.styling?.background?.media
                // sizing="fill" → media crop-fills the safe-area screen.
                // sizing="fit"  → media fits inside the canvas box (default).
                val sizingFill = mediaMeta?.sizing == "fill"
                val mediaAlign = backgroundMediaAlignment(mediaMeta?.position)

                // "fill" crop-covers the whole screen. "fit" must live in the SAME box as
                // the foreground canvas below: the studio fits it to the canvas and every
                // element is authored relative to that canvas. Fitting it to the full
                // screen instead made it a few % larger whenever the screen isn't exactly
                // the canvas aspect, so a bottom-anchored image crept up underneath
                // elements that were authored flush against its top edge.
                val mediaBox =
                    if (sizingFill) Modifier.fillMaxSize()
                    else Modifier.size(canvasW, canvasH).align(Alignment.Center)

                // ── Layer 2: Background image ────────────────────────────────────────
                if (currentSlide.image != null) {
                    val imageUrl = currentSlide.image
                    val imgMod = mediaBox

                    when {
                        // Lottie animation (.json or .lottie files)
                        isLottieUrl(imageUrl) -> {
                            val composition by rememberLottieComposition(
                                spec = LottieCompositionSpec.Url(imageUrl)
                            )
                            Box(modifier = imgMod, contentAlignment = mediaAlign) {
                                LottieAnimation(
                                    composition = composition,
                                    iterations = LottieConstants.IterateForever,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = if (sizingFill) ContentScale.Crop else ContentScale.Fit
                                )
                            }
                        }

                        // GIF images
                        isGifUrl(imageUrl) -> {
                            val imageLoader = GifImageLoader.get(context)

                            val painter = rememberAsyncImagePainter(
                                ImageRequest.Builder(context)
                                    .data(imageUrl)
                                    .memoryCacheKey(imageUrl)
                                    .diskCacheKey(imageUrl)
                                    .diskCachePolicy(CachePolicy.ENABLED)
                                    .memoryCachePolicy(CachePolicy.ENABLED)
                                    .crossfade(true)
                                    .apply { size(coil.size.Size.ORIGINAL) }
                                    .build(),
                                imageLoader = imageLoader
                            )

                            Image(
                                painter = painter,
                                contentDescription = null,
                                modifier = imgMod,
                                contentScale = if (sizingFill) ContentScale.Crop else ContentScale.Fit,
                                alignment = mediaAlign
                            )
                        }

                        // Regular images (JPEG, PNG, etc.)
                        else -> {
                            val imageRequest = remember(imageUrl) {
                                ImageRequest.Builder(context)
                                    .data(imageUrl)
                                    .memoryCacheKey(imageUrl)
                                    .diskCacheKey(imageUrl)
                                    .diskCachePolicy(CachePolicy.ENABLED)
                                    .memoryCachePolicy(CachePolicy.ENABLED)
                                    .crossfade(true)
                                    .build()
                            }
                            Image(
                                painter = rememberAsyncImagePainter(imageRequest),
                                contentDescription = null,
                                modifier = imgMod,
                                contentScale = if (sizingFill) ContentScale.Crop else ContentScale.Fit,
                                alignment = mediaAlign
                            )
                        }
                    }
                }

                // ── Layer 2: Background video ────────────────────────────────────────
                if (currentSlide.video != null) {
                    // fit and fill are both resolved against the full screen now (not the
                    // canva-letterboxed box); RESIZE_MODE_FIT/ZOOM below does the fit/crop math.
                    val playerViewFactory: (Context) -> PlayerView = { ctx ->
                        (LayoutInflater.from(ctx).inflate(R.layout.appstorys_player_view, null) as PlayerView).apply {
                            this.player = player
                            layoutParams = FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT)
                            useController = false
                        }
                    }

                    if (sizingFill || videoAspectRatio == null) {
                        // Crop-fill (or aspect ratio not known yet) — fill the screen and let
                        // ExoPlayer's resize mode do the crop/fit math, same as before.
                        AndroidView(
                            factory = playerViewFactory,
                            update = { view ->
                                // RESIZE_MODE_ZOOM (4) = crop-fill; RESIZE_MODE_FIT (0) = letterbox
                                view.resizeMode = if (sizingFill) 4 else 0
                            },
                            // Compose doesn't clip Android views: a zoomed video taller than the
                            // safe area would spill under the status and navigation bars.
                            modifier = mediaBox.clipToBounds()
                        )
                    } else {
                        // "fit" sizing with a known aspect ratio — size the player view to the
                        // video's own aspect ratio (like ContentScale.Fit does for images) and
                        // align it within the canvas box using the same `position` styling the
                        // image path above already honours.
                        Box(modifier = mediaBox, contentAlignment = mediaAlign) {
                            AndroidView(
                                factory = playerViewFactory,
                                update = { view -> view.resizeMode = 0 },
                                modifier = Modifier.aspectRatio(videoAspectRatio!!)
                            )
                        }
                    }

                    // Show loading indicator only while initially buffering
                    if (isBuffering) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.material3.CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    }
                }

                // ── Input-focus dim, OUTSIDE the canvas ──────────────────────────────
                // StorySlideForeground dims everything inside the canvas box; on screens
                // whose aspect differs from the canvas there are bars around it that
                // dim can't reach. Cover just those bars (everything except the canvas
                // rect), so each pixel is dimmed exactly once at the same strength.
                val focusManager = LocalFocusManager.current
                val keyboardController = LocalSoftwareKeyboardController.current
                val barDim = animateFloatAsState(
                    targetValue = if (isInputFocused) 0.4f else 0f,
                    animationSpec = tween(200),
                    label = "inputBarDim"
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            val l = (size.width - canvasW.toPx()) / 2f
                            val t = (size.height - canvasH.toPx()) / 2f
                            clipRect(
                                left = l,
                                top = t,
                                right = size.width - l,
                                bottom = size.height - t,
                                clipOp = ClipOp.Difference
                            ) {
                                drawRect(Color.Black.copy(alpha = barDim.value))
                            }
                        }
                        // Taps on the bars dismiss the keyboard instead of turning the page;
                        // attached only while a field has focus (see StorySlideForeground).
                        .then(
                            if (isInputFocused) Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                keyboardController?.hide()
                                focusManager.clearFocus()
                            } else Modifier
                        )
                )

                // ── Layer 3: Foreground canvas content ───────────────────────────────
                // All studio elements (text, images, shapes, CTAs, interactions) are
                // always positioned as percentages of the canvas, centred on screen.
                Box(
                    modifier = Modifier
                        .size(canvasW, canvasH)
                        .align(Alignment.Center)
                ) {
                    // ---- Studio editor: foreground content (images, videos, text, ctas,
                    // elements, interactions). Layered ABOVE the background image/video
                    // and BELOW the legacy single-CTA button & header overlay.
                    StorySlideForeground(
                        slide = currentSlide,
                        // "clicked" is sent by StorySlideForeground through onTrack, with the CTA's data
                        onCtaClick = { redirect ->
                            // A page name / deep link closes the story first, so the host screen shows
                            AppStorys.handleNavigation(redirect, onClose = onDismiss, closeBeforeInAppLink = true)
                        },
                        muted = isMuted,
                        // Seconds into the slide, from the same progress the bar shows —
                        // this is the clock every element's `duration {start,end}`
                        // window is gated on. It was never passed before, so it sat at
                        // 0.0 and windowed elements either never appeared or never left.
                        currentTime = progress.toDouble() *
                                (if (isImage) storyDuration.toLong() else videoDuration) / 1000.0,
                        onInputFocusChanged = { focused -> isInputFocused = focused },
                        onVideoDuration = { ms -> foregroundVideoMs = maxOf(foregroundVideoMs, ms) },
                        onTrack = { event, metadata ->
                            val withSlide =
                                metadata + mapOf("story_slide" to (currentSlide.id ?: ""))
                            trackEvents(campaignId, event, withSlide)
                        }
                    )

                    // CTA Button (legacy single-CTA path — kept for backward compat)
                    if (currentSlide.link?.isNotEmpty() == true && currentSlide.buttonText?.isNotEmpty() == true) {
                        val styling = currentSlide.styling
                        val ctaConfig = styling?.cta
                        val container = ctaConfig?.container
                        val cornerRadius = ctaConfig?.cornerRadius
                        val ctaMargin = ctaConfig?.margin ?: styling?.ctaMargins
                        val ctaText = ctaConfig?.text

                        val alignmentStr = container?.alignment ?: styling?.ctaAlignment
                        val alignment = when (alignmentStr?.lowercase()) {
                            "left" -> Alignment.BottomStart
                            "right" -> Alignment.BottomEnd
                            else -> Alignment.BottomCenter
                        }

                        val ctaButtonConfig = createCTAButtonConfig(
                            textColor = ctaText?.color ?: styling?.ctaText?.fontColor ?: "#FFFFFF",
                            textSize = ctaText?.fontSize ?: styling?.ctaText?.fontSize ?: 12,
                            fontFamily = ctaText?.fontFamily,
                            fontDecoration = ctaText?.fontDecoration,
                            marginTop = ctaMargin?.top ?: 12,
                            marginEnd = ctaMargin?.right ?: 12,
                            marginBottom = ctaMargin?.bottom ?: 12,
                            marginStart = ctaMargin?.left ?: 12,
                            height = container?.height ?: styling?.ctaHeight ?: 32,
                            width = container?.ctaWidth,
                            borderColorString = container?.borderColor
                                ?: styling?.ctaBackground?.borderColor,
                            borderWidth = container?.borderWidth ?: styling?.borderWidth ?: 2,
                            fullWidth = container?.ctaFullWidth ?: false,
                            backgroundColorString = container?.backgroundColor
                                ?: styling?.ctaBackground?.backgroundColor ?: "#FFFFFF",
                            alignment = alignmentStr ?: "center",
                            borderRadiusTopLeft = cornerRadius?.topLeft ?: 12,
                            borderRadiusTopRight = cornerRadius?.topRight ?: 12,
                            borderRadiusBottomLeft = cornerRadius?.bottomLeft ?: 12,
                            borderRadiusBottomRight = cornerRadius?.bottomRight ?: 12
                        )

                        Box(modifier = Modifier.align(alignment)) {
                            CTAButton(
                                text = currentSlide.buttonText ?: "",
                                config = ctaButtonConfig,
                                onClick = {
                                    sendClickEvent(Pair(currentSlide, "clicked"))
                                    // A page name / deep link closes the story first, so the host screen shows
                                    AppStorys.handleNavigation(currentSlide.link, onClose = onDismiss, closeBeforeInAppLink = true)
                                }
                            )
                        }
                    }

                    // Transition overlay — use the slide's background colour/gradient
                    // instead of black so the canvas area matches the full-screen
                    // background layer (Layer 1) for the duration of the content swap.
                    if (isTransitioning) {
                        StorySlideBackgroundColour(currentSlide.styling?.background)
                    }
                } // end foreground canvas Box
            } // end BoxWithConstraints

            // Header overlay - Fixed at top with Column for proper layout
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart)
            ) {
                // Progress indicator row - Instagram-style with rounded corners
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        //.height(4.dp)
                        .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 0.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    content = {
                        slides.forEachIndexed { index, _ ->
                            LinearProgressIndicator(
                                progress = {
                                    when {
                                        index == currentSlideIndex -> progress
                                        index < currentSlideIndex || completedSlides.contains(index) -> 1f
                                        else -> 0f
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = Color.White,
                                // 0.3-alpha white vanishes on white backgrounds; neutral grey is
                                // visible on both light and dark/coloured story backgrounds.
                                trackColor = Color(0xFFCCCCCC).copy(alpha = 0.7f),
                            )
                        }
                    }
                )

                // Header row with user info and action buttons
                // Use Alignment.Top so button margins don't push the entire row down
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left side: Thumbnail + Name - centered vertically within itself
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        // weight: the buttons are measured first, so a long name can't squash them
                        modifier = Modifier.weight(1f).padding(
                            top = 18.dp,
                            start = 18.dp
                        ), // Small padding to align with default button position
                        content = {
                            // Thumbnail with support for Lottie, GIF, and regular images
                            val thumbnailUrl = storyGroup.thumbnail
                            val thumbnailModifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.Transparent)

                            when {
                                // Lottie animation (.json or .lottie files)
                                thumbnailUrl != null && isLottieUrl(thumbnailUrl) -> {
                                    val composition by rememberLottieComposition(
                                        spec = LottieCompositionSpec.Url(thumbnailUrl)
                                    )
                                    Box(
                                        modifier = thumbnailModifier,
                                        contentAlignment = Alignment.Center
                                    ) {
                                        LottieAnimation(
                                            composition = composition,
                                            iterations = LottieConstants.IterateForever,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }

                                // GIF images
                                thumbnailUrl != null && isGifUrl(thumbnailUrl) -> {
                                    val imageLoader = GifImageLoader.get(context)

                                    val painter = rememberAsyncImagePainter(
                                        ImageRequest.Builder(context)
                                            .data(thumbnailUrl)
                                            .memoryCacheKey(thumbnailUrl)
                                            .diskCacheKey(thumbnailUrl)
                                            .diskCachePolicy(CachePolicy.ENABLED)
                                            .memoryCachePolicy(CachePolicy.ENABLED)
                                            .crossfade(true)
                                            .apply { size(coil.size.Size.ORIGINAL) }
                                            .build(),
                                        imageLoader = imageLoader
                                    )

                                    Image(
                                        painter = painter,
                                        contentDescription = null,
                                        modifier = thumbnailModifier,
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                // Regular images (JPEG, PNG, etc.)
                                else -> {
                                    Image(
                                        painter = rememberAsyncImagePainter(thumbnailUrl),
                                        contentDescription = null,
                                        modifier = thumbnailModifier,
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            storyGroup.name?.let {
                                CommonText(
                                    text = it,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    styling = TextStyling(
                                        // Honour the group's configured name colour;
                                        // white stays the fallback.
                                        color = storyGroup.nameColor?.takeIf { c -> c.isNotBlank() }
                                            ?: "#FFFFFF",
                                        fontSize = storyGroup.styling?.name?.size ?: 15,
                                        // Medium stays the default when no style is chosen.
                                        fontDecoration = storyGroup.styling?.name?.fontDecoration
                                            ?.takeIf { d -> d.isNotEmpty() }
                                            ?: listOf("medium"),
                                        fontFamily = "",
                                    )
                                )
                            }
                        }
                    )

                    // Right side: Action buttons (mute, share, close)
                    // Align to top so each button's marginTop works independently
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(0.dp, Alignment.End),
                        verticalAlignment = Alignment.Top,
                        content = {
                            if (slideHasVideo) {
                                // NEW IMPLEMENTATION: Using common SoundToggleButton component
                                val soundToggle = storyGroup.styling?.soundToggle
                                val isSoundToggleEnabled = soundToggle?.enabled ?: true

                                if (isSoundToggleEnabled) {
                                    val muteSettings = soundToggle?.mute
                                    val unmuteSettings = soundToggle?.unmute

                                    // Support both "color" and "colors" fields
                                    val muteColors = muteSettings?.color ?: muteSettings?.colors
                                    val unmuteColors =
                                        unmuteSettings?.color ?: unmuteSettings?.colors

                                    val muteButtonConfig = createSoundToggleButtonConfig(
                                        fillColorString = muteColors?.fill,
                                        iconColorString = muteColors?.cross,
                                        strokeColorString = muteColors?.stroke,
                                        marginTop = muteSettings?.margin?.top,
                                        marginEnd = muteSettings?.margin?.right,
                                        size = muteSettings?.size ?: 32,
                                        imageUrl = muteSettings?.image
                                    )

                                    val unmuteButtonConfig = createSoundToggleButtonConfig(
                                        fillColorString = unmuteColors?.fill,
                                        iconColorString = unmuteColors?.cross,
                                        strokeColorString = unmuteColors?.stroke,
                                        marginTop = unmuteSettings?.margin?.top,
                                        marginEnd = unmuteSettings?.margin?.right,
                                        size = unmuteSettings?.size ?: 32,
                                        imageUrl = unmuteSettings?.image
                                    )

                                    SoundToggleButton(
                                        muteConfig = muteButtonConfig,
                                        unmuteConfig = unmuteButtonConfig,
                                        isMuted = isMuted,
                                        onToggle = { isMuted = !isMuted }
                                    )
                                }
                            }

                            if (shareLink != null) {
                                // NEW IMPLEMENTATION: Using common ShareButton component
                                // Get share button styling from storyGroup
                                val shareConfig = storyGroup.styling?.share
                                val isShareEnabled = shareConfig?.enabled ?: true

                                if (isShareEnabled) {
                                    // Support both "color" and "colors" fields
                                    val shareColors = shareConfig?.color ?: shareConfig?.colors

                                    val shareButtonConfig = createShareButtonConfig(
                                        fillColorString = shareColors?.fill,
                                        iconColorString = shareColors?.cross,
                                        strokeColorString = shareColors?.stroke,
                                        marginTop = shareConfig?.margin?.top,
                                        marginEnd = shareConfig?.margin?.right,
                                        size = shareConfig?.size ?: 32,
                                        imageUrl = shareConfig?.image
                                    )

                                    ShareButton(
                                        config = shareButtonConfig,
                                        onShare = {
                                            context.startActivity(
                                                Intent.createChooser(
                                                    Intent().apply {
                                                        action = Intent.ACTION_SEND
                                                        putExtra(
                                                            Intent.EXTRA_TEXT,
                                                            "Check out this story: $shareLink"
                                                        )
                                                        type = "text/plain"
                                                    },
                                                    "Share via"
                                                )
                                            )
                                            trackEvents(
                                                campaignId,
                                                "shared",
                                                mapOf("story_slide" to (currentSlide.id ?: ""))
                                            )
                                        }
                                    )
                                }
                            }

                            // NEW IMPLEMENTATION: Using common CrossButton component
                            val closeConfig = storyGroup.styling?.crossButton
                            val isCrossEnabled = closeConfig?.enabled ?: true

                            if (isCrossEnabled) {
                                // Support both "color" and "colors" fields
                                val closeColors = closeConfig?.color ?: closeConfig?.colors

                                val crossButtonConfig = createCrossButtonConfig(
                                    fillColorString = closeColors?.fill,
                                    crossColorString = closeColors?.cross,
                                    strokeColorString = closeColors?.stroke,
                                    marginTop = closeConfig?.margin?.top,
                                    marginEnd = closeConfig?.margin?.right,
                                    size = closeConfig?.size ?: 32,
                                    imageUrl = closeConfig?.image
                                )

                                CrossButton(
                                    config = crossButtonConfig,
                                    onClose = {
                                        scope.launch {
                                            sheetState.hide()
                                            onDismiss()
                                        }
                                    }
                                )
                            }
                        }
                    )
                }
            }
        }
    )
}

@UnstableApi
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StoryScreenWrapper(
    storyGroups: List<StoryGroup>,
    initialStoryGroup: StoryGroup,
    onDismiss: () -> Unit,
    onStoryGroupChange: (StoryGroup?) -> Unit,
    sendEvent: (Pair<StorySlide, String>) -> Unit,
    sendClickEvent: (Pair<StorySlide, String>) -> Unit,
    campaignId: String
) {
    // Track current story group internally for smooth transitions
    var currentStoryGroup by remember { mutableStateOf(initialStoryGroup) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    // Update internal state when external changes (e.g., from StoriesApp)
    LaunchedEffect(initialStoryGroup.id) {
        currentStoryGroup = initialStoryGroup
    }

    DisposableEffect(Unit) {
        AppStorys._isVisible.value = false

        onDispose {
            AppStorys._isVisible.value = true
        }
    }

    ModalBottomSheet(
        modifier = Modifier.fillMaxSize(),
        shape = RectangleShape,
        // Swipe-down or back press. Stories never send "dismissed", however they are closed.
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Black,
        contentColor = Color.White,
        dragHandle = null,
        content = {
            // Use AnimatedContent for smooth transitions between story groups
            AnimatedContent(
                targetState = currentStoryGroup,
                transitionSpec = {
                    fadeIn(animationSpec = tween(150)) togetherWith
                            fadeOut(animationSpec = tween(150))
                },
                label = "StoryGroupTransition"
            ) { storyGroup ->
                if (!storyGroup.slides.isNullOrEmpty()) {
                    StoryScreenContent(
                        storyGroup = storyGroup,
                        slides = storyGroup.slides.sortedBy { it.order ?: 0 },
                        sheetState = sheetState,
                        onDismiss = {
                            scope.launch {
                                sheetState.hide()
                                onDismiss()
                            }
                        },
                        onStoryGroupEnd = {
                            // Use currentStoryGroup instead of storyGroup from AnimatedContent
                            // to avoid stale reference issues during animation
                            val currentIndex =
                                storyGroups.indexOfFirst { it.id == currentStoryGroup.id }
                            Log.d(
                                "StoryScreenWrapper",
                                "onStoryGroupEnd called - currentIndex: $currentIndex, storyGroups.size: ${storyGroups.size}, storyGroups.lastIndex: ${storyGroups.lastIndex}, currentStoryGroup.id: ${currentStoryGroup.id}"
                            )
                            Log.d(
                                "StoryScreenWrapper",
                                "storyGroups IDs: ${storyGroups.map { it.id }}"
                            )
                            if (currentIndex >= 0 && currentIndex < storyGroups.lastIndex) {
                                val nextGroup = storyGroups[currentIndex + 1]
                                Log.d(
                                    "StoryScreenWrapper",
                                    "Navigating to next group: ${nextGroup.id}"
                                )
                                currentStoryGroup = nextGroup
                                onStoryGroupChange(nextGroup)
                            } else {
                                Log.d(
                                    "StoryScreenWrapper",
                                    "No more groups, dismissing. currentIndex: $currentIndex, lastIndex: ${storyGroups.lastIndex}"
                                )
                                scope.launch {
                                    sheetState.hide()
                                    onDismiss()
                                }
                            }
                        },
                        onStoryGroupBack = {
                            // Use currentStoryGroup instead of storyGroup from AnimatedContent
                            val currentIndex =
                                storyGroups.indexOfFirst { it.id == currentStoryGroup.id }
                            if (currentIndex > 0) {
                                val prevGroup = storyGroups[currentIndex - 1]
                                currentStoryGroup = prevGroup
                                onStoryGroupChange(prevGroup)
                            }
                            // If at first story group, do nothing (stay on current story)
                        },
                        sendEvent = sendEvent,
                        sendClickEvent = sendClickEvent,
                        campaignId = campaignId
                    )
                }
            }
        }
    )
}

@UnstableApi
@Composable
internal fun StoriesApp(
    storiesDetails: StoriesDetails,
    sendEvent: (Pair<StorySlide, String>) -> Unit,
    viewedStories: List<String>,
    storyViewed: (String) -> Unit,
    sendClickEvent: (Pair<StorySlide, String>) -> Unit,
    campaignId: String
) {
    var selectedStoryGroup by remember { mutableStateOf<StoryGroup?>(null) }
    val storyGroups = storiesDetails.groups ?: emptyList()

    // Capture the story groups list when opening a story viewer
    // This prevents re-sorting from affecting navigation while viewing
    var activeStoryGroups by remember { mutableStateOf<List<StoryGroup>>(emptyList()) }

    // Track the initial story group that was clicked
    var initialClickedGroup by remember { mutableStateOf<StoryGroup?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        content = {
            StoryCircles(
                viewedStories = viewedStories,
                storyGroups = storyGroups,
                onStoryClick = { storyGroup ->
                    // Capture current order of groups when opening
                    activeStoryGroups = storyGroups.toList()
                    initialClickedGroup = storyGroup
                    selectedStoryGroup = storyGroup
                }
            )

            val storyGroup = selectedStoryGroup
            val capturedGroups = activeStoryGroups
            if (storyGroup != null && !storyGroup.slides.isNullOrEmpty() && capturedGroups.isNotEmpty()) {
                // Use key to ensure StoryScreenWrapper gets the correct list
                key(initialClickedGroup?.id) {
                    StoryScreenWrapper(
                        // Use the captured list for stable navigation
                        storyGroups = capturedGroups,
                        initialStoryGroup = storyGroup,
                        onDismiss = {
                            selectedStoryGroup = null
                            activeStoryGroups = emptyList()
                            initialClickedGroup = null
                        },
                        onStoryGroupChange = { newGroup ->
                            selectedStoryGroup = newGroup
                            // Mark the new story group as viewed
                            newGroup?.id?.let { storyViewed(it) }
                        },
                        sendEvent = sendEvent,
                        sendClickEvent = sendClickEvent,
                        campaignId = campaignId
                    )
                }
            }
        }
    )
}

@UnstableApi
@Composable
internal fun StoryAppMain(
    apiStoriesDetails: StoriesDetails,
    sendEvent: (Pair<StorySlide, String>) -> Unit,
    sendClickEvent: (Pair<StorySlide, String>) -> Unit,
    campaignId: String
) {
    val context = LocalContext.current
    val storyGroups = apiStoriesDetails.groups ?: emptyList()

    // Load viewed slides synchronously to prevent flicker on app reopen
    // Using remember with context ensures it loads immediately on first composition
    var viewedSlides by remember {
        mutableStateOf(
            getViewedSlides(
                context.getSharedPreferences(
                    "AppStory",
                    Context.MODE_PRIVATE
                )
            )
        )
    }


    // Determine which groups are fully viewed (all slides viewed)
    val viewedGroups = remember(viewedSlides, storyGroups) {
        storyGroups.filter { group ->
            val slideIds = group.slides?.mapNotNull { it.id } ?: emptyList()
            slideIds.isNotEmpty() && slideIds.all { it in viewedSlides }
        }.mapNotNull { it.id }
    }

    val sortedGroups = remember(storyGroups, viewedGroups) {
        storyGroups.sortedWith(
            compareByDescending<StoryGroup> { it.id !in viewedGroups }
                .thenBy { it.order }
        )
    }


    // Create a new StoriesDetails with sorted groups
    val sortedStoriesDetails = StoriesDetails(
        groups = sortedGroups
    )

    StoriesApp(
        storiesDetails = sortedStoriesDetails,
        sendEvent = { pair ->
            sendEvent(pair)
            // Mark slide as viewed
            val slideId = pair.first.id
            if (slideId != null && !viewedSlides.contains(slideId)) {
                val updatedSlides = ArrayList(viewedSlides)
                updatedSlides.add(slideId)
                viewedSlides = updatedSlides
                saveViewedSlides(
                    slideIds = updatedSlides,
                    sharedPreferences = context.getSharedPreferences(
                        "AppStory",
                        Context.MODE_PRIVATE
                    )
                )
            }
        },
        viewedStories = viewedGroups,
        storyViewed = { /* No-op, tracking at slide level now */ },
        sendClickEvent = sendClickEvent,
        campaignId = campaignId
    )
}

/**
 * Maps a background media position string from the studio JSON to a Compose
 * [Alignment] used for both ContentScale.Crop cropping bias and Box centring.
 */
private fun backgroundMediaAlignment(position: String?): Alignment = when (position) {
    "top-left" -> Alignment.TopStart
    "top" -> Alignment.TopCenter
    "top-right" -> Alignment.TopEnd
    "left" -> Alignment.CenterStart
    "center" -> Alignment.Center
    "right" -> Alignment.CenterEnd
    "bottom-left" -> Alignment.BottomStart
    "bottom",
    "bottom-center" -> Alignment.BottomCenter

    "bottom-right" -> Alignment.BottomEnd
    else -> Alignment.Center
}

internal fun saveViewedStories(idList: List<String>, sharedPreferences: SharedPreferences) {
    val jsonArray = JSONArray(idList)
    sharedPreferences.edit { putString("VIEWED_STORIES", jsonArray.toString()) }
}

internal fun getViewedStories(sharedPreferences: SharedPreferences): List<String> {
    val jsonString = sharedPreferences.getString("VIEWED_STORIES", "[]") ?: "[]"
    val jsonArray = JSONArray(jsonString)
    return List(jsonArray.length()) { jsonArray.getString(it) }
}

// New functions for slide-level tracking
internal fun saveViewedSlides(slideIds: List<String>, sharedPreferences: SharedPreferences) {
    val jsonArray = JSONArray(slideIds)
    sharedPreferences.edit { putString("VIEWED_STORY_SLIDES", jsonArray.toString()) }
}

internal fun getViewedSlides(sharedPreferences: SharedPreferences): List<String> {
    val jsonString = sharedPreferences.getString("VIEWED_STORY_SLIDES", "[]") ?: "[]"
    val jsonArray = JSONArray(jsonString)
    return List(jsonArray.length()) { jsonArray.getString(it) }
}