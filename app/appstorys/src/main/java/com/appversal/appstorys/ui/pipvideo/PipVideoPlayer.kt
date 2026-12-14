package com.appversal.appstorys.ui.pipvideo

import android.annotation.SuppressLint
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.view.ViewGroup
import android.view.WindowManager
import androidx.annotation.OptIn
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.offset
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.appversal.appstorys.AppStorys
import com.appversal.appstorys.api.PipStyling
import com.appversal.appstorys.ui.common_components.CrossButton
import com.appversal.appstorys.ui.common_components.CrossButtonConfig
import com.appversal.appstorys.ui.common_components.CTAButton
import com.appversal.appstorys.ui.common_components.createCTAButtonConfig
import com.appversal.appstorys.ui.common_components.ExpandButton
import com.appversal.appstorys.ui.common_components.ExpandButtonConfig
import com.appversal.appstorys.ui.common_components.SoundToggleButton
import com.appversal.appstorys.ui.common_components.SoundToggleButtonConfig
import com.appversal.appstorys.utils.VideoCache
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull
import kotlin.math.roundToInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(UnstableApi::class)
@Composable
internal fun PipVideo(
    height: Dp,
    width: Dp,
    videoUri: String,
    fullScreenVideoUri: String?,
    button_text: String,
    position: String?,
    link: String,
    bottomPadding: Dp = 0.dp,
    topPadding: Dp = 0.dp,
    isMovable: Boolean = true,
    pipStyling: PipStyling?,

    crossButtonConfig: CrossButtonConfig = CrossButtonConfig(),

    maximiseButtonConfig: ExpandButtonConfig? = null,
    minimiseButtonConfig: ExpandButtonConfig? = null,

    muteButtonConfig: SoundToggleButtonConfig = SoundToggleButtonConfig(),
    unmuteButtonConfig: SoundToggleButtonConfig = SoundToggleButtonConfig(),

    //Not in use
    muteButtonImageUrl: String? = null,
    unmuteButtonImageUrl: String? = null,
    maximiseImageUrl: String? = null,
    minimiseImageUrl: String? = null,

    onClose: (isSmallVideo: Boolean) -> Unit,
    onCloseCta: () -> Unit,
    onButtonClick: (isSmallVideo: Boolean) -> Unit,
    onSmallVideoClick: () -> Unit = {},
    onExpandClick: () -> Unit = {},
    // Back in the app after leaving it from the fullscreen player: open fullscreen again.
    startExpanded: Boolean = false,
    onFullScreenChange: (Boolean) -> Unit = {}
) {
    var isFullScreen by remember { mutableStateOf(false) }
    // The small PIP is placed (invisibly) first so the fullscreen player knows where
    // to shrink to, then fullscreen opens; see the isInitialized branch below.
    var pendingExpand by remember {
        mutableStateOf(startExpanded && !fullScreenVideoUri.isNullOrEmpty())
    }
    // Fullscreen sound choice. It lives here, not in the dialog, so a mute
    // survives minimise + re-expand; a new campaign (new video) resets it.
    var isFullScreenMuted by remember(fullScreenVideoUri) { mutableStateOf(false) }
    val isAppVisible by AppStorys._isVisible.collectAsStateWithLifecycle()

    // Small-PIP placement lives out here, not in its branch: the small player leaves
    // composition while fullscreen is open, and this way it comes back where the user
    // left it, and the fullscreen player knows which rect to grow from / shrink into.
    var pipSize by remember { mutableStateOf(IntSize(0, 0)) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var isInitialized by remember { mutableStateOf(false) }
    var overlayOrigin by remember { mutableStateOf(Offset.Zero) }

    // The small player lives as long as the PIP, not its branch: while fullscreen is
    // open (or the PIP is hidden) it is only paused, so it resumes from the same frame
    // instead of being released and reloaded. Its sound choice survives too.
    var isMuted by remember { mutableStateOf(false) }
    val isSmallPipShown =
        !(isFullScreen && !fullScreenVideoUri.isNullOrEmpty()) && isAppVisible && !pendingExpand
    val pipPlayer = player(videoUri, !isMuted, active = isSmallPipShown)
    // Back from fullscreen, the small video restarts from the beginning (fullscreen
    // always opens on a fresh player, so it starts at 0 too).
    LaunchedEffect(isFullScreen) {
        if (!isFullScreen) pipPlayer.seekTo(0)
        if (!pendingExpand) onFullScreenChange(isFullScreen)
    }

    when {
        isFullScreen && !fullScreenVideoUri.isNullOrEmpty() ->
            FullScreenVideoDialog(
                videoUri = fullScreenVideoUri,
                // ponytail: window coords; assumes the host activity window sits at the
                // screen origin like the fullscreen dialog (not so in freeform/split-screen).
                minimizedBounds = Rect(
                    overlayOrigin + Offset(offsetX, offsetY),
                    pipSize.toSize()
                ),
                onDismiss = {
                    isFullScreen = false
                },
                onClose = { onClose(false) },
                onCloseCta = onCloseCta,
                button_text = button_text,
                link = link,
                pipStyling = pipStyling,
                crossButtonConfig = crossButtonConfig,
                maximiseButtonConfig = maximiseButtonConfig,
                minimiseButtonConfig = minimiseButtonConfig,
                muteButtonConfig = muteButtonConfig,
                unmuteButtonConfig = unmuteButtonConfig,
                muteButtonImageUrl = muteButtonImageUrl,
                unmuteButtonImageUrl = unmuteButtonImageUrl,
                maximiseImageUrl = maximiseImageUrl,
                minimiseImageUrl = minimiseImageUrl,
                onButtonClick = onButtonClick,
                initialMuted = isFullScreenMuted,
                onMuteChanged = { isFullScreenMuted = it }
            )

        isAppVisible -> {
            // Left/right gap is fixed; top/bottom come only from the dashboard (pipTopPadding/pipBottomPadding).
            val sideGutterPx = with(LocalDensity.current) { 12.dp.toPx() }

            // Determine initial muted state from backend configuration
            // defaultSound = "yes" means unmuted, "no" or null means muted
            val initialMutedState = when (pipStyling?.appearance?.defaultSound ?: pipStyling?.soundToggle?.defaultSound) {
                "yes" -> false  // unmuted
                "no" -> true    // muted
                else -> false    // default to muted if not specified
            }

            // Helper function to parse JsonElement to Float
            fun parseJsonPadding(jsonElement: kotlinx.serialization.json.JsonElement?): Float? {
                return when {
                    jsonElement == null -> null
                    jsonElement is JsonPrimitive && jsonElement.floatOrNull != null -> jsonElement.floatOrNull
                    jsonElement is JsonPrimitive && jsonElement.intOrNull != null -> jsonElement.intOrNull?.toFloat()
                    jsonElement is JsonPrimitive -> jsonElement.content.toFloatOrNull()
                    else -> null
                }
            }

            val bottomPaddingPx = with(LocalDensity.current) {
                (parseJsonPadding(pipStyling?.pipBottomPadding)?.dp?.plus(bottomPadding) ?: bottomPadding).toPx()
            }
            val topPaddingPx = with(LocalDensity.current) {
                (parseJsonPadding(pipStyling?.pipTopPadding)?.dp?.plus(topPadding) ?: topPadding).toPx()
            }

            // Measure the overlay box we actually draw in (already inset by the system bars),
            // not the screen, so the margins are measured from its real edges.
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { overlayOrigin = it.positionInWindow() },
                content = {
                    val screenWidth = constraints.maxWidth.toFloat()
                    val screenHeight = constraints.maxHeight.toFloat()
                    when {
                        isInitialized && pendingExpand -> LaunchedEffect(Unit) {
                            pendingExpand = false
                            isFullScreen = true
                        }

                        isInitialized -> Card(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        offsetX.roundToInt(),
                                        offsetY.roundToInt()
                                    )
                                }
                                .size(width = width, height = height)
                                .onGloballyPositioned { coordinates ->
                                    pipSize = coordinates.size
                                }
                                .clickable {
                                    if (!fullScreenVideoUri.isNullOrEmpty()) {
                                        onExpandClick(); isFullScreen = true; pipPlayer.pause()
                                    } else if (!link.isNullOrEmpty()) {
                                        onSmallVideoClick()
                                        AppStorys.handleNavigation(link, onClose = onCloseCta)
                                    }
                                }
                                .then(
                                    if (isMovable) {
                                        Modifier.pointerInput("drag_gesture") {
                                            detectDragGestures { change, dragAmount ->
                                                change.consume()
                                                offsetX = (offsetX + dragAmount.x).coerceIn(
                                                    sideGutterPx,
                                                    screenWidth - pipSize.width - sideGutterPx
                                                )
                                                offsetY = (offsetY + dragAmount.y).coerceIn(
                                                    topPaddingPx,
                                                    screenHeight - pipSize.height - bottomPaddingPx
                                                )
                                            }
                                        }
                                    } else {
                                        Modifier
                                    }
                                ),
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                            content = {
                                Box(modifier = Modifier.background(Color.Black)) {
                                    PipPlayerView(
                                        exoPlayer = pipPlayer,
                                        pipStyling = pipStyling,
                                        modifier = Modifier.fillMaxSize()
                                    )

                                    // Only show cross button if enabled (default to true if not specified)
                                    val isCrossButtonEnabled = pipStyling?.crossButton?.enabled ?: true
                                    if (isCrossButtonEnabled) {
                                        CrossButton(
                                            modifier = Modifier.align(Alignment.TopEnd),
                                            config = crossButtonConfig,
                                            onClose = { onClose(true) }
                                        )
                                    }

                                    // Only show mute/unmute button if enabled (default to true if not specified)
                                    val isSoundToggleEnabled = pipStyling?.soundToggle?.enabled ?: true
                                    if (isSoundToggleEnabled) {
                                        SoundToggleButton(
                                            modifier = Modifier.align(Alignment.TopStart),
                                            muteConfig = muteButtonConfig,
                                            unmuteConfig = unmuteButtonConfig,
                                            isMuted = !isMuted,
                                            onToggle = { isMuted = !isMuted }
                                        )
                                    }

                                    // Only show expand button if enabled (default to true if not specified)
                                    val isExpandControlsEnabled = pipStyling?.expandControls?.enabled ?: true
                                    if (!fullScreenVideoUri.isNullOrEmpty() && isExpandControlsEnabled) {

                                        ExpandButton(
                                            modifier = Modifier.align(Alignment.BottomEnd),
                                            maximiseConfig = maximiseButtonConfig
                                                ?: ExpandButtonConfig(),
                                            minimiseConfig = minimiseButtonConfig
                                                ?: ExpandButtonConfig(),
                                            isExpanded = false,
                                            onToggle = {
                                                onExpandClick()
                                                isFullScreen = true
                                                pipPlayer.pause()
                                            }
                                        )
                                    }
                                }
                            }
                        )

                        else -> Box(
                            modifier = Modifier
                                .size(width = width, height = height)
                                .onGloballyPositioned { coordinates ->
                                    pipSize = coordinates.size

                                    offsetX = if (position == "left") {
                                        sideGutterPx
                                    } else {
                                        screenWidth - pipSize.width - sideGutterPx
                                    }
                                    offsetY = screenHeight - pipSize.height - bottomPaddingPx
                                    isInitialized = true
                                }
                                .alpha(0f)
                        )
                    }
                }
            )
        }
    }
}

@SuppressLint("UnusedBoxWithConstraintsScope")
@OptIn(UnstableApi::class)
@Composable
fun PipPlayerView(
    exoPlayer: ExoPlayer,
    pipStyling: PipStyling?,
    modifier: Modifier = Modifier
) {
    var videoAspectRatio by remember { mutableFloatStateOf(16f / 9f) }
    var isBuffering by remember { mutableStateOf(true) }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                // Observational only — playback behaviour is untouched.
                com.appversal.appstorys.utils.SdkErrorTracker.onAssetFailed(
                    campaignId = null,
                    campaignType = "PIP",
                    screen = null,
                    assetType = "video",
                    url = null,
                    message = error.message ?: error.errorCodeName
                )
            }

            override fun onVideoSizeChanged(videoSize: androidx.media3.common.VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    videoAspectRatio = (videoSize.width.toFloat() * videoSize.pixelWidthHeightRatio) /
                            videoSize.height.toFloat()
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
            }

            override fun onIsLoadingChanged(isLoading: Boolean) {
                if (!isLoading && exoPlayer.playbackState == Player.STATE_READY) {
                    isBuffering = false
                }
            }
        }
        exoPlayer.addListener(listener)

        if (exoPlayer.videoSize.width > 0 && exoPlayer.videoSize.height > 0) {
            videoAspectRatio = (exoPlayer.videoSize.width.toFloat() * exoPlayer.videoSize.pixelWidthHeightRatio) /
                    exoPlayer.videoSize.height.toFloat()
        }
        isBuffering = exoPlayer.playbackState == Player.STATE_BUFFERING

        onDispose {
            exoPlayer.removeListener(listener)
        }
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val containerAspectRatio = constraints.maxWidth.toFloat() / constraints.maxHeight.toFloat()

            val videoModifier = if (videoAspectRatio > containerAspectRatio) {
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(videoAspectRatio)
            } else {
                Modifier
                    .fillMaxHeight()
                    .aspectRatio(videoAspectRatio, matchHeightConstraintsFirst = true)
            }

            AndroidView(
                factory = { ctx ->
                    android.widget.FrameLayout(ctx).apply {
                        val textureView = android.view.TextureView(ctx).apply {
                            layoutParams = android.widget.FrameLayout.LayoutParams(
                                android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                                android.widget.FrameLayout.LayoutParams.MATCH_PARENT
                            )
                        }
                        addView(textureView)
                        exoPlayer.setVideoTextureView(textureView)
                    }
                },
                modifier = videoModifier
            )
        }

        if (isBuffering) {
            androidx.compose.material3.CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

@Composable
fun FullScreenVideoDialog(
    videoUri: String,
    /** The small PIP's rect in window px: the player grows out of it and shrinks back into it. */
    minimizedBounds: Rect,
    onDismiss: () -> Unit,
    button_text: String?,
    link: String?,
    pipStyling: PipStyling?,
    crossButtonConfig: CrossButtonConfig = CrossButtonConfig(),
    muteButtonImageUrl: String? = null,
    unmuteButtonImageUrl: String? = null,
    maximiseImageUrl: String? = null,
    minimiseImageUrl: String? = null,

    maximiseButtonConfig: ExpandButtonConfig? = null,
    minimiseButtonConfig: ExpandButtonConfig? = null,

    muteButtonConfig: SoundToggleButtonConfig = SoundToggleButtonConfig(),
    unmuteButtonConfig: SoundToggleButtonConfig = SoundToggleButtonConfig(),

    onClose: () -> Unit,
    onCloseCta: () -> Unit,
    onButtonClick: (isSmallVideo: Boolean) -> Unit,
    initialMuted: Boolean = false,
    onMuteChanged: (Boolean) -> Unit = {}
) {
    // Determine initial muted state from backend configuration
    // defaultSound = "yes" means unmuted, "no" or null means muted
    val initialMutedState = when (pipStyling?.appearance?.defaultSound ?: pipStyling?.soundToggle?.defaultSound) {
        "yes" -> false  // unmuted
        "no" -> true    // muted
        else -> false   // default to unmuted for fullscreen (better UX)
    }
    // First expand opens with sound; later expands keep the user's last choice.
    var isMuted by remember { mutableStateOf(initialMuted) }

    val scope = rememberCoroutineScope()
    val player = player(videoUri, isMuted)

    // 0 = fullscreen, 1 = sitting exactly on the small PIP. Starts at 1 so opening
    // grows the player out of the small PIP. Read only in layout/draw lambdas, so
    // animating it re-lays out the player without recomposing.
    val shrink = remember { Animatable(1f) }
    var minimising by remember { mutableStateOf(false) }
    // Minimise button, drag-down and Back all shrink onto the small PIP, then hand over.
    val minimise: () -> Unit = {
        if (!minimising) {
            minimising = true
            scope.launch {
                shrink.animateTo(1f, tween(250))
                onDismiss()
            }
        }
    }
    LaunchedEffect(Unit) { shrink.animateTo(0f, tween(250)) }

    val density = LocalDensity.current
    // Drag distance that takes the player all the way down: its top edge then tracks
    // the finger onto the small PIP's top edge.
    val travel = maxOf(minimizedBounds.top, with(density) { 200.dp.toPx() })
    val minimiseDragPx = with(density) { 100.dp.toPx() }
    val minimiseVelocity = with(density) { 300.dp.toPx() }
    val dragState = rememberDraggableState { delta ->
        if (!minimising) {
            scope.launch { shrink.snapTo((shrink.value + delta / travel).coerceIn(0f, 1f)) }
        }
    }

    DisposableEffect(Unit) {
        AppStorys._isVisible.value = false

        onDispose {
            AppStorys._isVisible.value = true
        }
    }

    Dialog(
        onDismissRequest = minimise, // Back
        properties = DialogProperties(
            dismissOnClickOutside = false,
            // Same full-screen window setup as SurveyBottomSheet: true here, because
            // false pins the window to the bar-less screen height; it is forced to
            // MATCH_PARENT below instead.
            usePlatformDefaultWidth = true,
            decorFitsSystemWindows = false
        )
    ) {
        val dialogView = LocalView.current
        val dialogWindow = (dialogView.parent as? DialogWindowProvider)?.window
        SideEffect {
            dialogWindow?.let { window ->
                WindowCompat.setDecorFitsSystemWindows(window, false)
                window.setBackgroundDrawable(ColorDrawable(android.graphics.Color.TRANSPARENT))
                window.setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                // The dim is drawn below instead, so it can clear as the player shrinks.
                window.clearFlags(
                    WindowManager.LayoutParams.FLAG_DIM_BEHIND or
                        WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS or
                        WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION
                )
                window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
                window.statusBarColor = android.graphics.Color.TRANSPARENT
                window.navigationBarColor = android.graphics.Color.TRANSPARENT
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
                    window.attributes.layoutInDisplayCutoutMode !=
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                ) {
                    window.attributes = window.attributes.apply {
                        layoutInDisplayCutoutMode =
                            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    }
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                    window.attributes.fitInsetsTypes != 0
                ) {
                    window.attributes = window.attributes.apply { fitInsetsTypes = 0 }
                }
                WindowCompat.getInsetsController(window, dialogView).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }

        // Check enabled flags for each control
        val isExpandControlsEnabled = pipStyling?.expandControls?.enabled ?: true
        val isSoundToggleEnabled = pipStyling?.soundToggle?.enabled ?: true
        val isCrossButtonEnabled = pipStyling?.crossButton?.enabled ?: true
        val barInsets = WindowInsets.statusBars.union(WindowInsets.navigationBars)

        Box(modifier = Modifier.fillMaxSize()) {
            // The host dims behind the player and clears as it shrinks.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind { drawRect(Color.Black, alpha = 0.6f * (1f - shrink.value)) }
            )
            CompositionLocalProvider(LocalContentColor provides Color.White) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    // The player's rect: fullscreen → small PIP as shrink goes 0 → 1.
                    .layout { measurable, constraints ->
                        val full = Rect(
                            0f, 0f,
                            constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat()
                        )
                        val r = lerp(full, minimizedBounds, shrink.value)
                        val placeable = measurable.measure(
                            Constraints.fixed(
                                r.width.roundToInt().coerceAtLeast(0),
                                r.height.roundToInt().coerceAtLeast(0)
                            )
                        )
                        layout(constraints.maxWidth, constraints.maxHeight) {
                            placeable.place(r.left.roundToInt(), r.top.roundToInt())
                        }
                    }
                    .graphicsLayer {
                        clip = true
                        // 12.dp = the small PIP card's corner radius.
                        shape = RoundedCornerShape(12.dp.toPx() * shrink.value)
                    }
                    .background(Color.Black)
                    .draggable(
                        state = dragState,
                        orientation = Orientation.Vertical,
                        onDragStopped = { velocity ->
                            if (!minimising) {
                                if (shrink.value * travel > minimiseDragPx ||
                                    velocity > minimiseVelocity
                                ) {
                                    minimise()
                                } else {
                                    shrink.animateTo(0f, tween(250))
                                }
                            }
                        }
                    )
                    // System-bar padding, shrinking away with the player.
                    .layout { measurable, constraints ->
                        val k = 1f - shrink.value
                        val left = (barInsets.getLeft(this, layoutDirection) * k).roundToInt()
                        val top = (barInsets.getTop(this) * k).roundToInt()
                        val right = (barInsets.getRight(this, layoutDirection) * k).roundToInt()
                        val bottom = (barInsets.getBottom(this) * k).roundToInt()
                        val placeable =
                            measurable.measure(constraints.offset(-(left + right), -(top + bottom)))
                        layout(constraints.maxWidth, constraints.maxHeight) {
                            placeable.place(left, top)
                        }
                    },
                contentAlignment = Alignment.Center,
                content = {
                    PipPlayerView(
                        exoPlayer = player,
                        pipStyling = pipStyling,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    // Controls fade out early in the shrink.
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = (1f - shrink.value * 3f).coerceIn(0f, 1f)
                            }
                    ) {

                    // Minimize button (top-left) - using ExpandButton component
                    // Only show if expand controls are enabled
                    if (isExpandControlsEnabled) {
                        // Override size for fullscreen mode (46.dp) and remove margins
                        val fullscreenMaximiseConfig = maximiseButtonConfig?.copy(
                            size = 46.dp,
                            marginTop = 0.dp,
                            marginEnd = 0.dp,
                            marginBottom = 0.dp,
                            marginStart = 0.dp
                        ) ?: ExpandButtonConfig(size = 46.dp)

                        val fullscreenMinimiseConfig = minimiseButtonConfig?.copy(
                            size = 46.dp,
                            marginTop = 0.dp,
                            marginEnd = 0.dp,
                            marginBottom = 0.dp,
                            marginStart = 0.dp
                        ) ?: ExpandButtonConfig(size = 46.dp)

                        ExpandButton(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(16.dp),
                            maximiseConfig = fullscreenMaximiseConfig,
                            minimiseConfig = fullscreenMinimiseConfig,
                            isExpanded = true,
                            onToggle = {
                                minimise()
                            }
                        )
                    }



                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        content = {
                            // Mute/Unmute button - using SoundToggleButton component
                            // Only show if sound toggle is enabled
                            if (isSoundToggleEnabled) {
                                SoundToggleButton(
                                    modifier = Modifier,
                                    muteConfig = muteButtonConfig.copy(
                                        size = 46.dp,
                                        marginTop = 0.dp,
                                        marginEnd = 0.dp,
                                        marginBottom = 0.dp,
                                        marginStart = 0.dp
                                    ),
                                    unmuteConfig = unmuteButtonConfig.copy(
                                        size = 46.dp,
                                        marginTop = 0.dp,
                                        marginEnd = 0.dp,
                                        marginBottom = 0.dp,
                                        marginStart = 0.dp
                                    ),
                                    isMuted = isMuted,
                                    onToggle = {
                                        isMuted = !isMuted
                                        onMuteChanged(isMuted)
                                    }
                                )

                                Spacer(Modifier.width(12.dp))
                            }

                            // Cross button - using CrossButton component
                            // Only show if cross button is enabled
                            if (isCrossButtonEnabled) {
                                CrossButton(
                                    modifier = Modifier,
                                    config = crossButtonConfig.copy(
                                        size = 46.dp,
                                        marginTop = 0.dp,
                                        marginEnd = 0.dp
                                    ),
                                    onClose = {
                                        onClose()
                                    }
                                )
                            }
                        }
                    )

                    if (!button_text.isNullOrEmpty() && !link.isNullOrEmpty()) {
                        // Extract CTA config from pipStyling
                        val ctaConfig = pipStyling?.cta
                        val container = ctaConfig?.container
                        val cornerRadius = ctaConfig?.cornerRadius
                        val ctaMargin = ctaConfig?.margin
                        val ctaText = ctaConfig?.text

                        // Parse height from container (can be JsonElement)
                        val heightValue = container?.height?.let { h ->
                            when {
                                h is JsonPrimitive && h.intOrNull != null -> h.intOrNull
                                h is JsonPrimitive && h.content.isNotBlank() -> h.content.toIntOrNull()
                                else -> null
                            }
                        } ?: pipStyling?.ctaHeight?.toIntOrNull() ?: 48

                        // Parse borderWidth from container (can be JsonElement)
                        val borderWidthValue = container?.borderWidth?.let { w ->
                            when {
                                w is JsonPrimitive && w.intOrNull != null -> w.intOrNull
                                w is JsonPrimitive && w.content.isNotBlank() -> w.content.toIntOrNull()
                                else -> null
                            }
                        } ?: 0

                        val ctaButtonConfig = createCTAButtonConfig(
                            // Text styling
                            textColor = ctaText?.color ?: pipStyling?.ctaButtonTextColor ?: "#FFFFFF",
                            textSize = ctaText?.fontSize ?: pipStyling?.fontSize?.toIntOrNull() ?: 12,
                            fontFamily = ctaText?.fontFamily ?: pipStyling?.fontFamily,
                            fontDecoration = ctaText?.fontDecoration ?: ctaText?.textDecoration ?: pipStyling?.fontDecoration,

                            // Margins
                            marginTop = ctaMargin?.top ?: pipStyling?.marginTop?.toIntOrNull() ?: 0,
                            marginEnd = ctaMargin?.right ?: pipStyling?.marginRight?.toIntOrNull() ?: 0,
                            marginBottom = ctaMargin?.bottom ?: pipStyling?.marginBottom?.toIntOrNull() ?: 0,
                            marginStart = ctaMargin?.left ?: pipStyling?.marginLeft?.toIntOrNull() ?: 0,

                            // Container
                            height = heightValue,
                            width = container?.ctaWidth ?: pipStyling?.ctaWidth?.toIntOrNull(),
                            borderColorString = container?.borderColor ?: "#FE6B35",
                            borderWidth = borderWidthValue,
                            fullWidth = container?.ctaFullWidth ?: pipStyling?.ctaFullWidth ?: true,
                            backgroundColorString = container?.backgroundColor ?: pipStyling?.ctaButtonBackgroundColor ?: "#F7921C",
                            alignment = container?.alignment ?: "center",

                            // Corner radius
                            borderRadiusTopLeft = cornerRadius?.topLeft ?: pipStyling?.cornerRadius?.toIntOrNull() ?: 0,
                            borderRadiusTopRight = cornerRadius?.topRight ?: pipStyling?.cornerRadius?.toIntOrNull() ?: 0,
                            borderRadiusBottomLeft = cornerRadius?.bottomLeft ?: pipStyling?.cornerRadius?.toIntOrNull() ?: 0,
                            borderRadiusBottomRight = cornerRadius?.bottomRight ?: pipStyling?.cornerRadius?.toIntOrNull() ?: 0
                        )

                        // Use common CTAButton component
                        // CTAButton handles horizontal alignment internally based on config.alignment
                        CTAButton(
                            text = button_text,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .zIndex(10f),
                            config = ctaButtonConfig,
                            onClick = {
                                onButtonClick(false)
                                // Close, or a link to a viaAppStorys campaign, closes the PIP first
                                AppStorys.handleNavigation(link, onClose = onCloseCta)
                            }
                        )
                    }
                    } // controls
                }
            )
            } // CompositionLocalProvider
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun player(videoUri: String, muted: Boolean, active: Boolean = true): ExoPlayer {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    // Inactive = kept but paused (the small PIP behind fullscreen); app resume must not
    // restart it either.
    val isActive by rememberUpdatedState(active)

    val pipPlayer = remember {
        ExoPlayer.Builder(context)
            .setSeekBackIncrementMs(5000)
            .setLoadControl(DefaultLoadControl())
            .setSeekForwardIncrementMs(5000)
            .setMediaSourceFactory(
                DefaultMediaSourceFactory(VideoCache.getFactory(context))
            )
            .build()
            .apply {
                setMediaItem(MediaItem.fromUri(videoUri.toUri()))
                repeatMode = Player.REPEAT_MODE_ALL
                videoScalingMode = C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING
                volume = if (muted) 0f else 1.0f
                prepare()
                play()
            }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> if (isActive) pipPlayer.play()

                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> pipPlayer.pause()

                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            pipPlayer.release()
        }
    }

    LaunchedEffect(muted) {
        pipPlayer.volume = if (muted) 0f else 1.0f
    }

    LaunchedEffect(active) {
        if (active) pipPlayer.play() else pipPlayer.pause()
    }

    return pipPlayer
}