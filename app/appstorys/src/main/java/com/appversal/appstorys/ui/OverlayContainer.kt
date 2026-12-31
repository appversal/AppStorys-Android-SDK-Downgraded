package com.appversal.appstorys.ui

import android.app.Activity
import android.content.Context
import android.graphics.Rect
import android.os.Build
import android.util.Log
import android.view.View
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.appversal.appstorys.AppStorys
import com.appversal.appstorys.AppStorys.dismissTooltip
import com.appversal.appstorys.AppStorys.tooltipTargetView
import com.appversal.appstorys.api.Tooltip
import com.appversal.appstorys.utils.AppStorysCoordinates

/**
 * `OverlayContainer` is responsible for managing and rendering overlays such as tooltips
 * and highlights in the application. It maintains constraints and tooltips, and provides
 * utility functions to add constraints and render content.
 */
object OverlayContainer {

    // Stores the mapping of target IDs to their corresponding coordinates.
    private val constraints = mutableStateMapOf<String, AppStorysCoordinates>()

    // Stores the list of active tooltips.
    private val tooltips = mutableStateListOf<Tooltip>()

    /**
     * Adds a constraint for a target using its `LayoutCoordinates`.
     *
     * @param id The unique identifier for the target.
     * @param coordinates The `LayoutCoordinates` of the target.
     */
    fun addConstraint(id: String, coordinates: LayoutCoordinates) {
        // boundsInRoot() is clipped to the scroll viewport, so anything smaller than the
        // laid-out size is partly (or fully) off screen. Drop the constraint until it is 100% visible.
        val bounds = coordinates.boundsInRoot()
        if (bounds.width < coordinates.size.width - 1f || bounds.height < coordinates.size.height - 1f) {
            constraints.remove(id)
            return
        }
//        Log.e(
//            "TooltipDebug",
//            "[Compose] [OverlayContainer] Storing constraint for '$id': boundsInRoot=$bounds w=${coordinates.size.width} h=${coordinates.size.height}"
//        )

        constraints[id] = coordinates.toAppStorysCoordinates()
    }

    /**
     * Adds a constraint for a target using its `View` object.
     *
     * @param id The unique identifier for the target.
     * @param view The `View` object representing the target.
     */

    fun addViewConstraint(id: String, view: View) {
        val coords = view.toAppStorysCoordinates()
        val newBounds = coords.boundsInRoot()
        // Skip update if bounds haven't changed — prevents infinite onLayoutChanges loop
        val existingBounds = constraints[id]?.boundsInRoot?.invoke()
        if (existingBounds == newBounds) {
            return
        }
//        Log.e(
//            "TooltipDebug",
//            "[OverlayContainer] Storing constraint for '$id': bounds=$newBounds w=${view.width} h=${view.height}"
//        )
        constraints[id] = coords
    }
//    fun addViewConstraint(id: String, view: View) {
//        val coords = view.toAppStorysCoordinates()
//        val bounds = coords.boundsInRoot()
//        Log.e(
//            "TooltipDebug",
//            "[OverlayContainer] Storing constraint for '$id': " + "bounds=$bounds w=${view.width} h=${view.height}"
//        )
////        constraints[id] = view.toAppStorysCoordinates()
//        constraints[id] = coords
//    }

    /**
     * Adds a tooltip to the list of active tooltips.
     *
     * @param tooltip The `Tooltip` object to be added.
     */
    fun addTooltip(tooltip: Tooltip) {
        if (tooltips.any { it.id == tooltip.id }) {
            return // Tooltip with this ID already exists
        }
        Log.e("OverlayContainer", "Adding tooltip: ${tooltip.id} with target: ${tooltip.target}")
        tooltips.add(tooltip)
    }

    /**
     * A composable function that renders overlays based on the provided constraints.
     * This function should be placed at the root of your composable hierarchy above any other content.
     *
     * @param modifier The `Modifier` to be applied to the overlay container.
     */
    @RequiresApi(Build.VERSION_CODES.M)
    @Composable
    fun Content(
        modifier: Modifier = Modifier,
        topPadding: Dp,
        bottomPadding: Dp,
        bannerBottomPadding: Dp = 0.dp,
        floaterBottomPadding: Dp = 0.dp,
        pipTopPadding: Dp = 0.dp,
        pipBottomPadding: Dp = 0.dp,
        csatBottomPadding: Dp = 0.dp,
        activity: Activity? = null
    ) {
        // Collects the target view for tooltips and updates the tooltip list.
        LaunchedEffect(Unit) {
            tooltipTargetView.collect { target ->
                when (target) {
                    null -> tooltips.clear()
                    else -> addTooltip(target)
                }
            }
        }

        // Three stacked layers in ONE window: campaigns under the tooltip, the tooltip itself, campaigns
        // over it. The tooltip used to be a Popup (its own window), so it landed on top of any sheet that
        // opened before it no matter where it sat in this list.
        Box(modifier = modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .navigationBarsPadding()
                    .statusBarsPadding()
            ) {
                AppStorys.PinnedBanner(
                    bottomPadding = bottomPadding + bannerBottomPadding,
                )

//                AppStorys.Milestone(
//                    topPadding = topPadding,
//                    bottomPadding = bottomPadding
//                )

                AppStorys.Floater(
                    bottomPadding = bottomPadding + floaterBottomPadding,
                )

                AppStorys.Pip(
                    topPadding = topPadding + pipTopPadding,
                    bottomPadding = bottomPadding + pipBottomPadding,
                )

                AppStorys.CSAT(
                    bottomPadding = bottomPadding + csatBottomPadding,
                )
            }

            TooltipLayer(Modifier.matchParentSize())

            // Survey, bottom sheet, spin wheel and modal are unpadded like the windows they used to
            // be: their backdrops cover the whole screen and they handle the system bars themselves.
            // None of them opens a window any more, so this order is the order on screen.
            AppStorys.Survey()

            AppStorys.BottomSheet()

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .navigationBarsPadding()
                    .statusBarsPadding()
            ) {
                AppStorys.Milestone(
                    topPadding = topPadding,
                    bottomPadding = bottomPadding,
                    isWidgets = false
                )

                AppStorys.ScratchCard()
            }

            AppStorys.SpinTheWheel()

            AppStorys.Modals()

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .navigationBarsPadding()
                    .statusBarsPadding()
            ) {
                AppStorys.TestUserButton(
                    activity = activity
                )
            }
        }
    }

    /**
     * Tooltips drawn in the host's own window (not a Popup), so every campaign drawn after this
     * layer — survey, bottom sheet, modal — covers them, and they stay visible underneath.
     */
    @Composable
    private fun TooltipLayer(modifier: Modifier) {
        // Screen position of this layer; target bounds are moved into its frame.
        var origin by remember { mutableStateOf<Offset?>(null) }

        Box(modifier.onGloballyPositioned { origin = it.localToScreen(Offset.Zero) }) {
            val layerOrigin = origin ?: return@Box
            val visibleTooltips by remember {
                derivedStateOf { tooltips.filter { constraints.containsKey(it.target) } }
            }

            visibleTooltips.forEach { tooltip ->
                val coordinates by rememberUpdatedState(constraints[tooltip.target])
                val settled = rememberSettled(coordinates)
                val coords = coordinates
                if (coords != null && settled) {
                    val local = remember(coords, layerOrigin) {
                        coords.copy(boundsInRoot = { coords.boundsOnScreen().translate(-layerOrigin) })
                    }

                    // Was the Popup's dismissOnBackPress. Composed only while shown, so it is
                    // registered after overlayElements' handler and wins.
                    if (LocalOnBackPressedDispatcherOwner.current != null) {
                        BackHandler(onBack = ::dismissTooltip)
                    }

                    ShowcaseView(
                        visible = true,
                        targetCoordinates = local,
                        highlight = ShowcaseHighlight.Rectangular(
                            cornerRadius = tooltip.styling?.appearance?.highlight?.radius?.dp ?: 8.dp,
                            padding = tooltip.styling?.appearance?.highlight?.padding?.dp ?: 8.dp
                        ),
                        tooltip = tooltip
                    )
                    // Full-size and clickable: a tap anywhere dismisses (the Popup's dismissOnClickOutside).
                    TooltipContent(tooltip = tooltip, coordinates = local)
                }
            }
        }
    }

    /**
     * Renders only the active tooltip Popups. Has zero layout footprint (no fillMaxSize).
     * Call this from inside a ModalBottomSheet so the Popup gets the sheet's window
     * token and appears above it, not behind it.
     */
    @Composable
    fun TooltipsOnly() {
        val localView = LocalView.current

        LaunchedEffect(Unit) {
            tooltipTargetView.collect { target ->
                when (target) {
                    null -> tooltips.clear()
                    else -> addTooltip(target)
                }
            }
        }

        val visibleTooltips by remember {
            derivedStateOf { tooltips.filter { constraints.containsKey(it.target) } }
        }

        visibleTooltips.forEach { tooltip ->
            val coordinates by rememberUpdatedState(constraints[tooltip.target])
            val settled = rememberSettled(coordinates)
            if (coordinates != null && settled) {
                val coords = coordinates!!

                // KEY FIX: swap boundsInRoot → boundsInWindow.
                // boundsInWindow() is always from the Android window's (0,0).
                // The Popup below is positioned at that same window (0,0), so
                // the Canvas coordinate space and the stored coordinates align exactly,
                // regardless of any statusBar / inset offset applied to the AndroidComposeView
                // within the dialog window.
                val windowCoords = remember(coords) {
                    AppStorysCoordinates(
                        x = coords.x,
                        y = coords.y,
                        width = coords.width,
                        height = coords.height,
                        boundsInParent = coords.boundsInParent,
                        boundsInRoot = coords.boundsInWindow,   // ← was coords.boundsInRoot
                        boundsInWindow = coords.boundsInWindow
                    )
                }

                Popup(
                    popupPositionProvider = object : PopupPositionProvider {
                        override fun calculatePosition(
                            anchorBounds: IntRect,
                            windowSize: IntSize,
                            layoutDirection: LayoutDirection,
                            popupContentSize: IntSize
                        ): IntOffset {
                            // Popup screen position = LocalView_on_screen + calculatePosition().
                            // We want the Popup at the Android window's (0,0) on screen, because
                            // boundsInWindow() is measured from that same origin.
                            //
                            // window_on_screen = LocalView_on_screen - LocalView_in_window
                            // ∴ calculatePosition = window_on_screen - LocalView_on_screen
                            //                     = -LocalView_in_window
                            val localViewInWindow = IntArray(2)
                            localView.getLocationInWindow(localViewInWindow)
                            return IntOffset(-localViewInWindow[0], -localViewInWindow[1])
                        }
                    },
                    properties = PopupProperties(
                        focusable = true,
                        dismissOnBackPress = true,
                        dismissOnClickOutside = true
                    ),
                    onDismissRequest = ::dismissTooltip
                ) {
                    ShowcaseView(
                        visible = true,
                        targetCoordinates = windowCoords,
                        highlight = ShowcaseHighlight.Rectangular(
                            cornerRadius = tooltip.styling?.appearance?.highlight?.radius?.dp ?: 8.dp,
                            padding = tooltip.styling?.appearance?.highlight?.padding?.dp ?: 8.dp
                        ),
                        tooltip = tooltip
                    )
                    TooltipContent(tooltip = tooltip, coordinates = windowCoords)
                }
            }
        }
    }

    /**
     * True once the target's bounds have stopped changing for [SETTLE_MS]. Stops the tooltip
     * from popping up on an element that is still scrolling/flinging (and then drifting off it).
     */
    @Composable
    private fun rememberSettled(coordinates: AppStorysCoordinates?): Boolean {
        val bounds = coordinates?.boundsInRoot?.invoke()
        var settled by remember { mutableStateOf(false) }
        LaunchedEffect(bounds) {
            settled = false
            delay(SETTLE_MS)
            settled = true
        }
        return settled
    }

    private const val SETTLE_MS = 250L

    /**
     * Converts `LayoutCoordinates` to `AppStorysCoordinates`.
     *
     * @return The converted `AppStorysCoordinates`.
     */
    fun LayoutCoordinates.toAppStorysCoordinates(): AppStorysCoordinates {
        return AppStorysCoordinates(
            x = positionInRoot().x,
            y = positionInRoot().y,
            width = size.width,
            height = size.height,
            boundsInParent = { boundsInParent() },
            boundsInRoot = { boundsInRoot() },
            boundsInWindow = { boundsInWindow() },
            boundsOnScreen = { boundsInRoot().translate(localToScreen(Offset.Zero) - positionInRoot()) }
        )
    }

    /**
     * Converts a `View` to `AppStorysCoordinates`.
     *
     * This method calculates position values similar to the `positionInRoot()` approach
     * used in Compose's LayoutCoordinates to ensure consistent positioning between
     * XML views and Compose UI elements.
     *
     * @return The converted `AppStorysCoordinates`.
     */
    fun View.toAppStorysCoordinates(): AppStorysCoordinates {
        // Get location in window (similar to Compose's coordinates system)
        val locationInWindow = IntArray(2)
        getLocationInWindow(locationInWindow)

        // Get status bar height to adjust for proper positioning
        val rootRect = Rect()
        getWindowVisibleDisplayFrame(rootRect)

        // Calculate position relative to root, adjusting for status bar
//        val rootX = locationInWindow[0].toFloat()
//        val rootY = (locationInWindow[1] - statusBarHeight).toFloat()

        if (width == 0 || height == 0) {
            Log.e(
                "TooltipDebug",
                "[toAppStorysCoordinates] WARNING: converting view with zero dimensions (w=$width, h=$height). Highlight will be invisible!"
            )
        }

        val loc = IntArray(2)
        getLocationOnScreen(loc)

        val statusBarHeight = androidx.core.view.ViewCompat
            .getRootWindowInsets(this)
            ?.getInsets(androidx.core.view.WindowInsetsCompat.Type.statusBars())
            ?.top ?: 0

        return AppStorysCoordinates(
            x = loc[0].toFloat(),
            y = (loc[1] - statusBarHeight).toFloat(),
//            x = run {
//                val loc = IntArray(2); getLocationInWindow(loc)
//                val rootRect = Rect(); getWindowVisibleDisplayFrame(rootRect)
//                (loc[0] - rootRect.left).toFloat()         // ← no magic -55
//            },
//            y = run {
//                val loc = IntArray(2); getLocationInWindow(loc)
//                val rootRect = Rect(); getWindowVisibleDisplayFrame(rootRect)
//                (loc[1] - rootRect.top).toFloat()          // ← no magic -55
//            },
            width = width,
            height = height,
            boundsInParent = {
                // recomputed fresh every time it's called
                androidx.compose.ui.geometry.Rect(
                    left.toFloat(),
                    top.toFloat(),
                    right.toFloat(),
                    bottom.toFloat()
                )
            },
            boundsInRoot = {
                val locOnScreen = IntArray(2)
                getLocationOnScreen(locOnScreen)
                // Status bar height via WindowInsetsCompat — works on all API levels
                // including edge-to-edge Android 15/16 where getWindowVisibleDisplayFrame returns -100000
                val statusBarHeight = androidx.core.view.ViewCompat
                    .getRootWindowInsets(this)
                    ?.getInsets(androidx.core.view.WindowInsetsCompat.Type.statusBars())
                    ?.top ?: 0
                val rx = locOnScreen[0].toFloat()
                val ry = (locOnScreen[1] - statusBarHeight).toFloat()
//                Log.e(
//                    "TooltipDebug",
//                    "[boundsInRoot] rx=$rx ry=$ry statusBarHeight=$statusBarHeight"
//                )
                androidx.compose.ui.geometry.Rect(rx, ry, rx + width, ry + height)
            },
//            boundsInRoot = {
//                // recomputed fresh every time it's called
//                val loc = IntArray(2); getLocationInWindow(loc)
//                val rootRect = android.graphics.Rect()
//                getWindowVisibleDisplayFrame(rootRect)
//                val rx = (loc[0] - rootRect.left).toFloat()
//                val ry = (loc[1] - rootRect.top).toFloat()
//                Log.e("TooltipDebug", "[boundsInRoot] id=$id rx=$rx ry=$ry w=$width h=$height rootTop=${rootRect.top}")
//                androidx.compose.ui.geometry.Rect(rx, ry, rx + width, ry + height)
//            },
            boundsInWindow = {
                val loc = IntArray(2)
                getLocationOnScreen(loc)
                val sbh = androidx.core.view.ViewCompat
                    .getRootWindowInsets(this)
                    ?.getInsets(androidx.core.view.WindowInsetsCompat.Type.statusBars())
                    ?.top ?: 0
                androidx.compose.ui.geometry.Rect(
                    loc[0].toFloat(),
                    (loc[1] - sbh).toFloat(),
                    (loc[0] + width).toFloat(),
                    (loc[1] - sbh + height).toFloat()
                )
            },
            boundsOnScreen = {
                val loc = IntArray(2)
                getLocationOnScreen(loc)
                androidx.compose.ui.geometry.Rect(
                    loc[0].toFloat(), loc[1].toFloat(),
                    (loc[0] + width).toFloat(), (loc[1] + height).toFloat()
                )
            },
//            boundsInWindow = {
//                val loc = IntArray(2); getLocationOnScreen(loc)
//                androidx.compose.ui.geometry.Rect(
//                    loc[0].toFloat(), loc[1].toFloat(),
//                    (loc[0] + width).toFloat(), (loc[1] + height).toFloat()
//                )
//            }
//            x = rootX - 55,
//            y = rootY - 55,
//            width = width,
//            height = height,
//            boundsInParent = {
//                androidx.compose.ui.geometry.Rect(
//                    left = left.toFloat(),
//                    top = top.toFloat(),
//                    right = right.toFloat(),
//                    bottom = bottom.toFloat()
//                )
//            },
//            boundsInRoot = {
//                androidx.compose.ui.geometry.Rect(
//                    left = rootX,
//                    top = rootY,
//                    right = rootX + width,
//                    bottom = rootY + height
//                )
//            },
//            boundsInWindow = {
//                val locationOnScreen = IntArray(2)
//                getLocationOnScreen(locationOnScreen)
//                androidx.compose.ui.geometry.Rect(
//                    left = locationOnScreen[0].toFloat(),
//                    top = locationOnScreen[1].toFloat(),
//                    right = (locationOnScreen[0] + width).toFloat(),
//                    bottom = (locationOnScreen[1] + height).toFloat()
//                )
//            }
        )
    }

    fun removeConstraint(id: String) {
        constraints.remove(id)
    }
    fun clearAll() {
        tooltips.clear()
    }
}