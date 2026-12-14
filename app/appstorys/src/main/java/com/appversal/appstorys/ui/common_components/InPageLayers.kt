package com.appversal.appstorys.ui.common_components

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animate
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/*
 * Stand-ins for Compose's Dialog and ModalBottomSheet that draw in the host's own window
 * (OverlayContainer.Content) instead of opening a window of their own.
 *
 * Windows stack by the order they open, not by where they sit in Content, so a bottom sheet that
 * opened after a modal covered it. Drawn here, the campaign z-order in Content decides what covers
 * what, whichever opens first.
 */

/**
 * Full-screen layer that blocks taps on everything under it and closes on Back, like a
 * Dialog(usePlatformDefaultWidth = false). Backdrop and outside-tap handling stay in [content].
 */
@Composable
internal fun InPageDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    dismissOnBackPress: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    if (LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler { if (dismissOnBackPress) onDismissRequest() }
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {},
        content = content,
    )
}

/**
 * Bottom sheet that slides up over a scrim once [show] is true. Scrim tap, Back and a swipe down
 * slide it out and then call [onDismissRequest]. While [show] is false its content is still
 * composed (below the screen), so media can load before it opens.
 */
@Composable
internal fun InPageBottomSheet(
    onDismissRequest: () -> Unit,
    scrimColor: Color,
    modifier: Modifier = Modifier,
    show: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val scope = rememberCoroutineScope()
    // The scroll connection below is remembered once; it must still call the latest callback.
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)
    val scrimInteraction = remember { MutableInteractionSource() }
    val density = LocalDensity.current
    // Same thresholds as material3's ModalBottomSheet.
    val dismissDistance = with(density) { 56.dp.toPx() }
    val dismissVelocity = with(density) { 125.dp.toPx() }

    val open = remember { Animatable(0f) } // 0 = below the screen, 1 = fully up
    var dragPx by remember { mutableFloatStateOf(0f) } // how far the user has pulled it down
    var sheetHeight by remember { mutableIntStateOf(0) }
    var closing by remember { mutableStateOf(false) }
    val active = show && !closing

    LaunchedEffect(show) { if (!closing) open.animateTo(if (show) 1f else 0f) }

    val dismiss: () -> Unit = {
        if (!closing) {
            closing = true
            scope.launch {
                open.animateTo(0f)
                currentOnDismissRequest()
            }
        }
    }
    val settle: (Float) -> Unit = { velocity ->
        if (dragPx > dismissDistance || velocity > dismissVelocity) dismiss()
        else scope.launch { animate(dragPx, 0f) { value, _ -> dragPx = value } }
    }

    // A scrolling body hands the drag to the sheet once it is at its top, like ModalBottomSheet.
    val nestedScroll = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y >= 0 || dragPx <= 0f) return Offset.Zero
                val used = maxOf(available.y, -dragPx)
                dragPx += used
                return Offset(0f, used)
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (available.y <= 0 || source != NestedScrollSource.Drag) return Offset.Zero
                dragPx += available.y
                return Offset(0f, available.y)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (dragPx <= 0f) return Velocity.Zero
                settle(available.y)
                return available
            }
        }
    }

    if (active && LocalOnBackPressedDispatcherOwner.current != null) BackHandler(onBack = dismiss)

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { alpha = open.value }
                .background(scrimColor)
                .then(
                    if (active) Modifier.clickable(
                        indication = null,
                        interactionSource = scrimInteraction,
                        onClick = dismiss
                    ) else Modifier
                )
        )

        Box(
            modifier = modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .onSizeChanged { sheetHeight = it.height }
                .graphicsLayer {
                    // Hidden until measured, then slides between below the screen and dragPx.
                    alpha = if (sheetHeight == 0) 0f else 1f
                    translationY = sheetHeight + (dragPx - sheetHeight) * open.value
                }
                .nestedScroll(nestedScroll)
                .draggable(
                    state = rememberDraggableState { delta ->
                        dragPx = (dragPx + delta).coerceAtLeast(0f)
                    },
                    orientation = Orientation.Vertical,
                    enabled = active,
                    onDragStopped = { velocity -> settle(velocity) }
                ),
            content = content,
        )
    }
}
