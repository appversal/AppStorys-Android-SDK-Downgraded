package com.appversal.appstorys

import android.app.Activity
import android.app.Application
// import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.Base64
import android.util.Log
import android.util.Patterns
import android.view.View
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
// import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import com.appversal.appstorys.api.ApiRepository
import com.appversal.appstorys.api.ApiResult
import com.appversal.appstorys.api.BannerDetails
import com.appversal.appstorys.api.BottomSheetDetails
import com.appversal.appstorys.api.CSATDetails
import com.appversal.appstorys.api.Campaign
import com.appversal.appstorys.api.CampaignVariant
import com.appversal.appstorys.api.CsatFeedbackPostRequest
// import com.appversal.appstorys.api.FcmSubscriptionRequest
import com.appversal.appstorys.api.FloaterDetails
import com.appversal.appstorys.api.MilestoneDetails
import com.appversal.appstorys.api.ModalDetails
import com.appversal.appstorys.api.ModalRedirection
import com.appversal.appstorys.api.PipDetails
import com.appversal.appstorys.api.ReconcileUserRequest
import com.appversal.appstorys.api.ReelStatusRequest
import com.appversal.appstorys.api.ReelsDetails
import com.appversal.appstorys.api.RetrofitClient
import com.appversal.appstorys.api.ScratchCardDetails
import com.appversal.appstorys.api.SpinTheWheelDetails
import com.appversal.appstorys.api.StoriesDetails
import com.appversal.appstorys.api.SurveyDetails
import com.appversal.appstorys.api.Tooltip
import com.appversal.appstorys.api.TooltipsDetails
import com.appversal.appstorys.api.TriggerEvent
import com.appversal.appstorys.api.UpdateUserPropertiesRequest
import com.appversal.appstorys.api.WidgetDetails
import com.appversal.appstorys.api.WidgetSlotFrame
import com.appversal.appstorys.api.WidgetImage
import com.appversal.appstorys.api.safeApiCall
import com.appversal.appstorys.ui.AutoSlidingCarousel
import com.appversal.appstorys.ui.BottomSheetComponent
import com.appversal.appstorys.ui.scratchcard.CardScratch
import com.appversal.appstorys.ui.scratchcard.prefetchScratchCardCover
import com.appversal.appstorys.ui.scratchcard.ScratchCardConfig
import com.appversal.appstorys.ui.CarousalImage
import com.appversal.appstorys.ui.CsatDialog
import com.appversal.appstorys.ui.DoubleWidgets
import com.appversal.appstorys.ui.reels.FullScreenVideoScreen
import com.appversal.appstorys.ui.ImageCard
import com.appversal.appstorys.ui.MilestoneBanner
import com.appversal.appstorys.ui.MilestoneModal
import com.appversal.appstorys.ui.MilestoneWidgets
import com.appversal.appstorys.ui.OverlayContainer
import com.appversal.appstorys.ui.floater.OverlayFloater
import com.appversal.appstorys.ui.pipvideo.PipVideo
import com.appversal.appstorys.ui.modals.PopupModal
import com.appversal.appstorys.ui.reels.ReelsRow
import com.appversal.appstorys.ui.stories.StoryAppMain
import com.appversal.appstorys.ui.SurveyBottomSheet
import com.appversal.appstorys.ui.common_components.createCrossButtonConfig
import com.appversal.appstorys.ui.reels.getLikedReels
import com.appversal.appstorys.ui.scratchcard.getScratchedCampaigns
import com.appversal.appstorys.ui.common_components.createExpandButtonConfig
import com.appversal.appstorys.ui.common_components.createSoundToggleButtonConfig
import com.appversal.appstorys.ui.reels.saveLikedReels
import com.appversal.appstorys.ui.scratchcard.saveScratchedCampaigns
import com.appversal.appstorys.ui.spinwheel.SpinRun
import com.appversal.appstorys.ui.spinwheel.getSpinCount
import com.appversal.appstorys.ui.spinwheel.saveSpinCount
import com.appversal.appstorys.utils.AppStorysSdkState
import com.appversal.appstorys.utils.SdkErrorBoundary
import com.appversal.appstorys.utils.SdkErrorTracker
import com.appversal.appstorys.utils.SdkFailureClass
import com.appversal.appstorys.utils.TriggerEventMatcher
import com.appversal.appstorys.utils.ViewTreeAnalyzer
import kotlin.math.roundToInt
import com.appversal.appstorys.utils.getDeviceInfo
import com.appversal.appstorys.utils.toJsonElementMap
import com.appversal.appstorys.utils.toMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import androidx.core.content.edit
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import com.appversal.appstorys.utils.TriggerEventMatcher.TrackedEventData
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import kotlin.collections.plus
import kotlin.toString
// import com.appversal.appstorys.notifications.OutreachEventTracker
// import kotlinx.coroutines.CompletableDeferred
// import kotlinx.coroutines.withTimeoutOrNull
// import kotlin.time.Duration.Companion.milliseconds

object AppStorys {
    private lateinit var context: Application

    // v2 only — v3 authenticates with the dashboard API key instead.
    // private lateinit var appId: String

    // Set from the validate-account token (v3), no longer passed in by the host app.
    private lateinit var accountId: String

    private var userId: String = ""

    private var isAnonymousUser: Boolean = true

    private const val PREFS_USER_ID = "appstorys_user_id"
    private const val PREFS_IS_ANONYMOUS = "appstorys_is_anonymous"

    // A reconcile that failed in setUserId(), retried on the next initialize().
    private const val PREFS_PENDING_RECONCILE_ANON = "appstorys_pending_reconcile_anonymous"
    private const val PREFS_PENDING_RECONCILE_IDENTIFIED = "appstorys_pending_reconcile_identified"

    private var navigateToScreen: ((route: String, params: Map<String, Any?>?) -> Unit)? = null

    private val apiService = RetrofitClient.apiService

    private val webSocketService = RetrofitClient.webSocketApiService

    internal lateinit var repository: ApiRepository

    private val campaigns = MutableStateFlow<List<Campaign>>(emptyList())

    private val disabledCampaigns = MutableStateFlow<List<String>>(emptyList())

    private val impressions = MutableStateFlow<List<String>>(emptyList())

    private val viewsCoordinates = MutableStateFlow<Map<String, LayoutCoordinates>>(emptyMap())

    val tooltipTargetView = MutableStateFlow<Tooltip?>(null)

    private val tooltipViewed = MutableStateFlow<List<String>>(emptyList())

    private val showcaseVisible = MutableStateFlow(false)
    private val selectedReelIndex = MutableStateFlow(0)

    private val reelFullScreenVisible = MutableStateFlow(false)

    private val scratchedCampaigns = MutableStateFlow<List<String>>(emptyList())

    // In-memory spin count per campaign — keyed by campaign ID, value = remaining spins
    /** In-flight or landed spins, kept here so a rotation cannot cancel one. */
    private val _spinRunByCampaign = MutableStateFlow<Map<String, SpinRun>>(emptyMap())

    /**
     * Spin wheels the user has closed this session. Lives here, beside the spin run
     * and spin count, for the same reason they do: a rotation recreates the
     * Activity and throws away composable state, and a wheel the user had just
     * closed was coming straight back — an accidental rotation handing out another
     * look at the spins. Process-scoped on purpose; a fresh launch is governed by
     * the campaign's own frequency rules, not by this.
     */
    private val _dismissedSpinWheels = MutableStateFlow<Set<String>>(emptySet())

    private val _spinCountByCampaign = MutableStateFlow<Map<String, Int>>(emptyMap())

    private var accessToken = ""

    private var currentScreen = ""

    private val _isScreenCaptureEnabled = MutableStateFlow(false)

    private val _showCsat = MutableStateFlow(false)

    private val _showModal = MutableStateFlow(true)

    private val _showBottomSheet = MutableStateFlow(true)

    private val _showSurvey = MutableStateFlow(true)

    private val backPressConsumed = MutableStateFlow(false)

    internal var sdkState = AppStorysSdkState.Uninitialized
        private set

    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var campaignsJob: Job? = null

    private val _trackedEventNames = MutableStateFlow<Set<TrackedEventData>>(emptySet())
    private val trackedEventNames = _trackedEventNames.asStateFlow()

    private var widgetPositionList = listOf<String>()

    // position -> last laid-out slot frame; written by the capture-mode probe in Widget and Stories
    // (main thread only)
    private val widgetSlotFrames = mutableMapOf<String, WidgetSlotFrame>()

    // Bumped when the frames are cleared, so slots already on screen measure themselves again.
    private var slotFramesVersion by mutableStateOf(0)

    // Stories() takes no position; its slot is always reported to the dashboard under this key.
    private const val STORIES_SLOT = "stories"

    private val viewedTooltips = MutableStateFlow<Set<String>>(emptySet())

    private val campaignVariants = MutableStateFlow<List<CampaignVariant>>(emptyList())

    private var personalizationData: Map<String, String>? = null

    /**
     * Tells the SDK whether the sdk components are visible to the user,
     * this is very important for features like pip where the sdk needs to know
     * whether the user can see the pip or not to pause/resume the pip video
     */
    internal val _isVisible = MutableStateFlow(true)

    /**
     * PIP campaign whose fullscreen player is open. Leaving the app (a CTA to the
     * browser, Home) rebuilds the PIP on return; this is how it reopens expanded.
     * Cleared on minimise, close and screen change (a new screen visit starts small).
     */
    @Volatile
    internal var expandedPipId: String? = null

    private val currentMilestoneIndex = MutableStateFlow(0)
    private val _showMilestone = MutableStateFlow(true)

    // private const val KEY_NOTIF_REACHABILITY = "notif_reachability_enabled"
    // private const val OUTREACH_CHANNEL_ID = "appstorys_outreach"

    // private val subscribeSyncDeferred = CompletableDeferred<Unit>()

    private fun generateAnonymousUserId(): String = java.util.UUID.randomUUID().toString()

    /**
     * Gets the stored user ID from SharedPreferences or generates a new one
     */
    private fun getOrCreateUserId(): String {
        val prefs = context.getSharedPreferences("AppStory", Context.MODE_PRIVATE)

        // Check if we have a saved user ID
        val savedUserId = prefs.getString(PREFS_USER_ID, null)
        val savedIsAnonymous = prefs.getBoolean(PREFS_IS_ANONYMOUS, true)

        return if (!savedUserId.isNullOrEmpty()) {
            // Use saved user ID
            isAnonymousUser = savedIsAnonymous
            savedUserId
        } else {
            // Generate new anonymous user ID
            val anonymousId = generateAnonymousUserId()
            isAnonymousUser = true

            // Save to SharedPreferences
            prefs.edit().apply {
                putString(PREFS_USER_ID, anonymousId)
                putBoolean(PREFS_IS_ANONYMOUS, true)
                apply()
            }

            anonymousId
        }
    }

    /**
     * Saves user ID to SharedPreferences
     */
    private fun saveUserId(userId: String, isAnonymous: Boolean) {
        val prefs = context.getSharedPreferences("AppStory", Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString(PREFS_USER_ID, userId)
            putBoolean(PREFS_IS_ANONYMOUS, isAnonymous)
            apply()
        }
    }

    private fun isBackPressCampaignReady(): Boolean {
        if (backPressConsumed.value) return false
        val disabled = disabledCampaigns.value
        val currentEvents = _trackedEventNames.value

        return campaigns.value.any { campaign ->
            !disabled.contains(campaign.id) &&
                    when (val trigger = campaign.triggerEvent) {
                        is TriggerEvent.ObjectTrigger -> {
                            val isBackPress = trigger.eventConfig.any { it.backPress == true }
                            if (!isBackPress) return@any false

                            val realConditions = trigger.eventConfig.filter { it.backPress == null }

                            if (realConditions.isEmpty()) {
                                // No conditions → always ready on back press
                                true
                            } else {
                                // Conditions exist → must already be satisfied by tracked events
                                val matchingEvents =
                                    currentEvents.filter { it.eventName == trigger.event }
                                matchingEvents.any { tracked ->
                                    TriggerEventMatcher.matchesAllConditions(
                                        realConditions,
                                        tracked.metadata
                                    )
                                }
                            }
                        }

                        else -> false
                    }
        }
    }

    // v2 signature — v3 takes the API key issued from the dashboard instead of appId/accountId.
//    fun initialize(
//        context: Application,
//        appId: String,
//        accountId: String,
//        userId: String = "",
//        navigateToScreen: (String) -> Unit
//    ) {
    /**
     * @param navigateToScreen receives every in-app link a campaign opens, like the Flutter SDK's
     * onNavigate: a key-value redirect as (key, params), a page name or deep link as (link, null).
     */
    fun initialize(
        context: Application,
        apiKey: String,
        userId: String = "",
        navigateToScreen: ((route: String, params: Map<String, Any?>?) -> Unit)? = null
    ) {
        if (::context.isInitialized) {
            Log.w("AppStorys", "SDK is already initialized")
            return
        }

        this.context = context
//        this.appId = appId
//        this.accountId = accountId
        this.navigateToScreen = navigateToScreen

        if (userId.isNotEmpty()) {
            // User provided an ID
            this.userId = userId
            this.isAnonymousUser = false
            saveUserId(userId, false)
        } else {
            // Generate or retrieve anonymous user ID
            this.userId = getOrCreateUserId()
        }

        this.repository = ApiRepository(context, apiService, webSocketService) {
            currentScreen
        }

        // Error tracking is purely observational: it never touches campaign state or control flow.
        SdkErrorTracker.initialize(
            context = context,
            userIdProvider = { this@AppStorys.userId },
            tokenProvider = { this@AppStorys.accessToken }
        )
        SdkErrorTracker.reconcile()
        SdkErrorTracker.installCrashReporter()

        if (sdkState == AppStorysSdkState.Initialized || sdkState == AppStorysSdkState.Initializing) {
            return
        }

        sdkState = AppStorysSdkState.Initializing

        ProcessLifecycleOwner.get().lifecycle.addObserver(
            object : DefaultLifecycleObserver {
                override fun onResume(owner: LifecycleOwner) {
                    super.onResume(owner)
                    SdkErrorTracker.onSessionForeground()
                    if (sdkState == AppStorysSdkState.Paused && currentScreen.isNotBlank()) {
                        sdkState = AppStorysSdkState.Initialized
                        getScreenCampaigns(currentScreen, emptyList())
                    }
                    // syncNotificationReachability()
                }

                override fun onStop(owner: LifecycleOwner) {
                    sdkState = AppStorysSdkState.Paused
                    campaigns.update { emptyList() }
//                    tooltipViewed.update { emptyList() }
                    _showModal.update { true }
                    _showCsat.update { false }
                    _showBottomSheet.update { true }
                    _showSurvey.update { true }
                    // Closed/tapped banners, widgets and floaters come back on return, like Flutter's resume
                    disabledCampaigns.update { emptyList() }
                    backPressConsumed.value = false
                    _trackedEventNames.update { emptySet() }
                    campaignsJob?.cancel()
                    campaignsJob = null
                }
            }
        )
        coroutineScope.launch {
            try {
//                val accessToken = repository.getAccessToken(
//                    appId,
//                    accountId,
//                    this@AppStorys.userId,
//                    AppStorys.context
//                )
                val accessToken = repository.getAccessToken(
                    apiKey,
                    this@AppStorys.userId,
                    AppStorys.context
                )
                val tokenAccountId = accessToken?.let(::accountIdFromToken)
                if (!accessToken.isNullOrBlank() && tokenAccountId == null) {
                    Log.e("AppStorys", "validate-account token has no account id (user_id claim)")
                    sdkState = AppStorysSdkState.Error
                }
                if (!accessToken.isNullOrBlank() && tokenAccountId != null) {
                    this@AppStorys.accountId = tokenAccountId
                    this@AppStorys.accessToken = accessToken
                    sdkState = AppStorysSdkState.Initialized

                    // Token is available now — drain anything the error tracker buffered offline.
                    SdkErrorTracker.flushPending()

                    // try {
                        // OutreachEventTracker.saveUserId(context, this@AppStorys.userId)
                        // OutreachEventTracker.saveSdkAccessToken(context, accessToken)
                        // OutreachEventTracker.drainPendingQueue(context)
                    // } catch (e: Exception) {
                        // Log.e("AppStorys", "Outreach tracker setup failed: ${e.message}", e)
                        // SdkErrorTracker.onLogicError(
                            // step = "outreach-setup",
                            // message = e.message ?: e::class.java.simpleName,
                            // throwable = e,
                            // failureClass = SdkFailureClass.P3
                        // )
                    // }

                    // syncNotificationReachability()
                    retryPendingReconcile()

                    val savedScratchedCampaigns = getScratchedCampaigns(
                        context.getSharedPreferences("AppStory", Context.MODE_PRIVATE)
                    )
                    scratchedCampaigns.emit(savedScratchedCampaigns)

                    // Restore persisted spin counts into in-memory map
                    val spinPrefs =
                        context.getSharedPreferences("appstorys_spin_counts", Context.MODE_PRIVATE)
                    val restoredCounts = spinPrefs.all
                        .filterValues { it is Int }
                        .mapValues { it.value as Int }
                    _spinCountByCampaign.update { restoredCounts }

                    // Removed: a hardcoded "Home Screen" fetch raced the app's own first getScreenCampaigns()
                    // and got cancelled. Apps always name their screen; an early call already waits for init.
//                    if (campaignsJob?.isActive != true) {
//                        getScreenCampaigns("Home Screen", emptyList())
//                    }
                }
            } catch (exception: Exception) {
                Log.e("AppStorys", exception.message ?: "Error Fetch Data")
                sdkState = AppStorysSdkState.Error
            }
            showCaseInformation()
        }
    }

    /**
     * The account id rides in the access token's `user_id` claim (that claim is the ACCOUNT,
     * not the end user). Only the payload is read — signature checking is the backend's job,
     * which it does on every call that sends this token.
     */
    private fun accountIdFromToken(token: String): String? = runCatching {
        val payload = Base64.decode(token.split(".")[1], Base64.URL_SAFE or Base64.NO_WRAP)
        JSONObject(String(payload, Charsets.UTF_8)).optString("user_id").ifBlank { null }
    }.getOrNull()

    fun getScreenCampaigns(
        screenName: String,
        positionList: List<String> = emptyList()
    ) {
        campaignsJob?.cancel()
        campaignsJob = coroutineScope.launch {
            if (!checkIfInitialized()) {
                return@launch
            }
            ensureActive()
            try {
                if (currentScreen != screenName) {
                    currentScreen = screenName
                    withContext(Dispatchers.Main) {   // ← add this
                        OverlayContainer.clearAll()
                        widgetSlotFrames.clear()
                        slotFramesVersion++
                    }
                    disabledCampaigns.emit(emptyList())
                    // A closed wheel comes back on the next screen entry, like every
                    // other campaign; only a rotation (same screen) keeps it closed.
                    _dismissedSpinWheels.update { emptySet() }
                    expandedPipId = null
                    impressions.emit(emptyList())
                    campaigns.emit(emptyList())
                    _trackedEventNames.emit(emptySet())
                    backPressConsumed.value = false
                    _showBottomSheet.update { true }
                    _showSurvey.update { true }
                    _showCsat.update { false }
                    _showModal.update { true }
                    tooltipViewed.update { emptyList() }
                    // A step left set (on screen, under the bottom sheet, or waiting for its target)
                    // made the queue wait forever on return, and viewedTooltips stopped every later
                    // visit's "viewed". A new screen starts the tour and its events fresh, like Flutter.
                    tooltipTargetView.emit(null)
                    showcaseVisible.emit(false)
                    viewedTooltips.update { emptySet() }
                    delay(100)
                }

                ensureActive()

                widgetPositionList = positionList

                ensureActive()

                SdkErrorTracker.onFetchStarted(currentScreen)

                val (campaignsList, variants, personalizationResponse, isTestUser, isScreenCaptureEnabled) = repository.getScreenCampaignsData(
                    accessToken = accessToken,
                    accountId = accountId,
                    screenName = currentScreen,
                    userId = userId
                )

                _isScreenCaptureEnabled.update { isScreenCaptureEnabled ?: false }

                personalizationData = personalizationResponse

                ensureActive()

                campaignsList?.let { list ->
                    // Like Flutter's processTooltips: a re-track of this screen replays a FINISHED
                    // tour (backend frequency decides whether it is in the list); a running one
                    // keeps going. A new screen already cleared tooltipViewed above.
                    val tourTargets = list.firstOrNull { it.campaignType == "TTP" }
                        ?.let { (it.details as? TooltipsDetails)?.tooltips?.mapNotNull { t -> t.target } }
                        .orEmpty()
                    if (tourTargets.isNotEmpty() && tooltipTargetView.value == null &&
                        tooltipViewed.value.containsAll(tourTargets)
                    ) {
                        tooltipViewed.update { emptyList() }
                    }
                    campaigns.emit(list.sortedBy { it.priority })
                    prefetchScratchCardCovers(list)
                }

                // S3 -> S4 (campaigns available) or S3 -> S10 (idle, a normal terminal state).
                SdkErrorTracker.onFetchCompleted(currentScreen, campaignsList?.size ?: 0)
                // S4 -> S6 for every triggered campaign: the listener is armed and may never fire,
                // which the spec treats as an acceptable terminal state.
                campaignsList?.forEach { campaign ->
                    SdkErrorTracker.registerCampaign(
                        campaignType = campaign.campaignType,
                        campaignId = campaign.id,
                        screen = currentScreen
                    )
                    if (campaign.triggerEvent != null) {
                        SdkErrorTracker.onTriggerArmed(campaign.id, currentScreen)
                    }
                }

                campaignVariants.emit(variants ?: emptyList())
                Log.e("AppStorys", "Campaign: ${campaigns.value}")
            } catch (exception: Exception) {
                // Screen switches cancel this job on purpose — that is not a failure.
                // Rethrow so the coroutine finishes cancelling instead of logging it as an error.
                if (exception is kotlin.coroutines.cancellation.CancellationException) throw exception
                Log.e("AppStorys", "Error getting campaigns for $screenName", exception)
                SdkErrorTracker.onFetchFailed(
                    screen = screenName,
                    step = "track-user-res",
                    actual = "exception",
                    message = exception.message ?: exception::class.java.simpleName,
                    retryable = false
                )
            }
        }
    }

    /**
     * Warms scratch-card covers into Coil's cache as soon as the campaigns for a
     * screen are known. The cover is typically a multi-megabyte image, and without
     * this the fetch only starts when the card is about to render, so the card is
     * held back for the whole download.
     *
     * Sizes come from [ScratchCardConfig.from] — the same pure parse the UI uses —
     * so the prefetched entry has the cache key the card will look up.
     */
    private fun prefetchScratchCardCovers(list: List<Campaign>) {
        val screenWidthDp = context.resources.configuration.screenWidthDp.dp
        val screenHeightDp = context.resources.configuration.screenHeightDp.dp
        val density = context.resources.displayMetrics.density
        list.asSequence()
            .filter { it.campaignType == "SCRT" }
            .mapNotNull { it.details as? ScratchCardDetails }
            .forEach { details ->
                runCatching {
                    val cfg = ScratchCardConfig.from(details, screenWidthDp)
                    prefetchScratchCardCover(
                        context = context,
                        url = cfg.overlayImage,
                        widthPx = (cfg.cardWidth.value * density).roundToInt(),
                        // Must match the decode box in CardScratch (screen height x
                        // the same 0.75 cap) or this warms a key the card never reads.
                        heightPx = (screenHeightDp.value * 0.75f * density).roundToInt()
                    )
                }.onFailure { Log.w("AppStorys", "SCRT cover prefetch skipped: ${it.message}") }
            }
    }

    fun getPersonalizationData(): Map<String, String> {
        return personalizationData ?: emptyMap()
    }

    /**
     * Events that are pure analytics. Everything else a campaign emits is also written
     * into [_trackedEventNames], the trigger registry — so an event named here can never
     * accidentally launch another campaign that is waiting on that name.
     */
    private val analyticsOnlyEvents = setOf(
        "viewed",
        "clicked",
        "csat captured",
        "survey captured",
        "shared",
        "SurveySubmitted",
        "SurveyDismissed",
        "dismissed",
        "ThankYouCTAClicked",
        "spin_completed"
    )

    fun trackEvents(
        campaign_id: String? = null,
        event: String,
        metadata: Map<String, Any>? = null
    ) {
        coroutineScope.launch {
            if (accessToken.isNotEmpty()) {
                if (event !in analyticsOnlyEvents) {
                    _trackedEventNames.update { it + TrackedEventData(event, metadata) }
                }
                try {
                    val variantId = campaign_id?.let { campId ->
                        campaignVariants.value.find { it.id == campId }?.v_id
                    }

                    val updatedMetadata = if (variantId != null) {
                        (metadata ?: emptyMap()) + mapOf("variant_id" to variantId)
                    } else {
                        metadata ?: emptyMap()
                    }

                    val deviceInfo = getDeviceInfo(context)

                    val mergedMetadata =
                        if (event !in analyticsOnlyEvents) {
                            updatedMetadata + deviceInfo
                        } else {
                            updatedMetadata
                        }
                    val requestBody = JSONObject().apply {
                        put("user_id", userId)
                        campaign_id?.let { put("campaign_id", it) }
                        put("event", event)
                        if (mergedMetadata.isNotEmpty()) {
                            put("metadata", JSONObject(mergedMetadata))
                        }
                    }
                    val client = OkHttpClient()
                    val request = Request.Builder()
                        .url("https://tracking.appstorys.com/capture-event")
                        .post(
                            requestBody.toString()
                                .toRequestBody("application/json".toMediaTypeOrNull())
                        )
                        .addHeader("Authorization", "Bearer $accessToken")
                        .build()

                    // S7 -> S8: engagement in flight.
                    if (event == "viewed") {
                        SdkErrorTracker.onRendered(campaign_id, null, currentScreen)
                    }
                    SdkErrorTracker.onEngageStarted(campaign_id)
                    val engageStartedAt = System.currentTimeMillis()

                    val response = client.newCall(request).execute()

                    Log.i("Event Captured", response.toString())
                    Log.i("Event Captured", requestBody.toString())

                    if (response.isSuccessful) {
                        SdkErrorTracker.onEngageAcked(campaign_id)
                    } else {
                        SdkErrorTracker.onEngageFailed(
                            campaignId = campaign_id,
                            step = "capture-event",
                            actual = "http_${response.code}",
                            message = "capture-event returned ${response.code}",
                            httpStatus = response.code,
                            latencyMs = System.currentTimeMillis() - engageStartedAt,
                            screen = currentScreen
                        )
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    SdkErrorTracker.onEngageFailed(
                        campaignId = campaign_id,
                        step = "capture-event",
                        actual = "exception",
                        message = e.message ?: e::class.java.simpleName,
                        screen = currentScreen
                    )
                }
            }
        }
    }

    fun viaAppStorys(
        event: String,
    ) {
        coroutineScope.launch {
            _trackedEventNames.update { currentSet ->
                currentSet + TrackedEventData(eventName = event, metadata = null)
            }
        }
    }

    fun setUserProperties(attributes: Map<String, Any>) {
        coroutineScope.launch {
            if (userId.isBlank() || !checkIfInitialized()) {
                Log.e(
                    "AppStorys",
                    "Cannot set user properties: SDK not initialized or user ID not available"
                )
                return@launch
            }

            Log.d("AppStorys", "Setting user properties: ${attributes.keys.joinToString(", ")}")

            val deviceInfo = getDeviceInfo(context)

            val mergedMetadata = attributes + deviceInfo

            val result = safeApiCall {
                webSocketService.updateUserProperties(
                    token = "Bearer $accessToken",
                    request = UpdateUserPropertiesRequest(
                        user_id = userId,
                        attributes = mergedMetadata.toJsonElementMap()
                    )
                )
            }
            when (result) {
                is ApiResult.Success -> {
                    Log.i(
                        "AppStorys",
                        "User properties updated successfully: ${attributes.keys.joinToString(", ")}"
                    )
                }

                is ApiResult.Error -> {
                    Log.e("AppStorys", "Error updating user properties: ${result.message}")
                    SdkErrorTracker.onApiFailed(
                        step = "update-user-atr",
                        failureClass = SdkFailureClass.P3,
                        message = result.message,
                        httpStatus = result.code,
                        screen = currentScreen
                    )
                }
            }
        }
    }

    // NOTIFICATIONS DISABLED: push notification support is commented out. Uncomment to re-enable.
    // fun setFirebaseToken(fcmToken: String) {
        // try {
            // if (fcmToken.isBlank()) {
                // Log.w("AppStorys", "setFirebaseToken: empty token, ignoring")
                // return
            // }
            // Log.d("AppStorys", "setFirebaseToken: updating device_push_token")

            // // Cache locally right away — no gating, no network. This is what lets
            // // subscribeNotificationsInternal() find a token to put in subscribe-fcm's
            // // body, even on a fresh install where this is the very first call ever.
            // if (::context.isInitialized) {
                // OutreachEventTracker.cacheDeviceTokenLocally(context, userId, fcmToken)
            // }

            // coroutineScope.launch {
                // try {
                    // if (!::context.isInitialized) {
                        // Log.w("AppStores", "setFirebaseToken: context not ready, skipping")
                        // return@launch
                    // }
                    // // Only the network registration waits for subscribe-fcm's first pass.
                    // withTimeoutOrNull(5_000.milliseconds) { subscribeSyncDeferred.await() }
                    // OutreachEventTracker.ensureAccessToken(context, userId, fcmToken)
                // } catch (e: Exception) {
                    // Log.e("AppStorys", "Outreach ensureAccessToken failed: ${e.message}", e)
                    // SdkErrorTracker.onLogicError(
                        // step = "outreach-ensure-access-token",
                        // message = e.message ?: e::class.java.simpleName,
                        // throwable = e,
                        // failureClass = SdkFailureClass.P3
                    // )
                // }
            // }
        // } catch (e: Exception) {
            // Log.e("AppStorys", "setFirebaseToken failed: ${e.message}", e)
            // SdkErrorTracker.onLogicError(
                // step = "set-firebase-token",
                // message = e.message ?: e::class.java.simpleName,
                // throwable = e,
                // failureClass = SdkFailureClass.P3
            // )
        // }
    // }

    /** Serialises setUserId() calls so a quick second login can't interleave with the first. */
    private val userSwitchMutex = Mutex()

    /**
     * Switches the SDK to [newUserId], typically right after the user logs in.
     *
     * Coming from an anonymous ID, the backend is first told both IDs are the same person
     * (reconcile-anonymous-user) so the pre-login history is kept; a failed reconcile is saved
     * and retried on the next launch.
     *
     * Deliberately no new login and no campaign reload: the access token is tied to the account,
     * not the end user, so it stays valid; and reloading the screen would re-send `viewed` for
     * campaigns the user already saw while anonymous. The next screen change or app resume
     * fetches campaigns with the new ID.
     */
    fun setUserId(newUserId: String) {
        if (newUserId.isEmpty()) {
            Log.w("AppStorys", "Cannot set empty user ID")
            return
        }

        coroutineScope.launch {
            if (!::context.isInitialized) {
                Log.e("AppStorys", "SDK not initialized. Call initialize() first")
                return@launch
            }
            userSwitchMutex.withLock {
                // Reconcile needs the session token, so wait for init to finish.
                if (!checkIfInitialized()) {
                    Log.e("AppStorys", "setUserId: SDK failed to initialize, user ID not changed")
                    return@withLock
                }

                val previousUserId = userId
                val wasAnonymous = isAnonymousUser

                // If already using this identified user ID, no need to reconcile
                if (!wasAnonymous && previousUserId == newUserId) {
                    Log.d("AppStorys", "User ID already set to: $newUserId")
                    return@withLock
                }

                try {
                    // 1. Only call reconcile when going from anonymous to identified.
                    if (wasAnonymous) {
                        Log.d(
                            "AppStorys",
                            "Reconciling anonymous user $previousUserId with identified user $newUserId"
                        )
                        if (reconcile(previousUserId, newUserId)) {
                            Log.i("AppStorys", "Reconcile accepted by backend")
                        } else {
                            savePendingReconcile(previousUserId, newUserId)
                            Log.w("AppStorys", "Reconcile failed — will retry on next app launch")
                        }
                    }

                    // 2. Update user ID
                    userId = newUserId
                    isAnonymousUser = false
                    saveUserId(newUserId, false)

                    // try {
                        // OutreachEventTracker.saveUserId(context, newUserId)
                    // } catch (e: Exception) {
                        // Log.e("AppStorys", "Outreach saveUserId failed: ${e.message}", e)
                        // SdkErrorTracker.onLogicError(
                            // step = "outreach-save-user-id",
                            // message = e.message ?: e::class.java.simpleName,
                            // throwable = e,
                            // failureClass = SdkFailureClass.P3
                        // )
                    // }

                    Log.i("AppStorys", "User ID updated to: $newUserId")

                } catch (e: Exception) {
                    Log.e("AppStorys", "Error setting user ID: ${e.message}", e)
                    SdkErrorTracker.onLogicError(
                        step = "set-user-id",
                        message = e.message ?: e::class.java.simpleName,
                        throwable = e,
                        failureClass = SdkFailureClass.P3
                    )
                }
            }
        }
    }

    /** True only when the backend accepted the merge (any 2xx; it answers 202). */
    private suspend fun reconcile(anonymousUserId: String, identifiedUserId: String): Boolean =
        try {
            val response = webSocketService.reconcileAnonymousUser(
                token = "Bearer $accessToken",
                request = ReconcileUserRequest(
                    anonymous_user_id = anonymousUserId,
                    identified_user_id = identifiedUserId
                )
            )
            if (!response.isSuccessful) {
                Log.e("AppStorys", "Reconcile rejected: ${response.code()} ${response.errorBody()?.string()}")
                SdkErrorTracker.onLogicError(
                    step = "reconcile-anonymous-user",
                    message = "HTTP ${response.code()}",
                    failureClass = SdkFailureClass.P3
                )
            }
            response.isSuccessful
        } catch (e: Exception) {
            Log.e("AppStorys", "Reconcile request failed: ${e.message}", e)
            SdkErrorTracker.onLogicError(
                step = "reconcile-anonymous-user",
                message = e.message ?: e::class.java.simpleName,
                throwable = e,
                failureClass = SdkFailureClass.P3
            )
            false
        }

    private fun savePendingReconcile(anonymousUserId: String, identifiedUserId: String) {
        context.getSharedPreferences("AppStory", Context.MODE_PRIVATE).edit {
            putString(PREFS_PENDING_RECONCILE_ANON, anonymousUserId)
            putString(PREFS_PENDING_RECONCILE_IDENTIFIED, identifiedUserId)
        }
    }

    /** Retries a reconcile that failed in setUserId() on an earlier launch. */
    private suspend fun retryPendingReconcile() {
        val prefs = context.getSharedPreferences("AppStory", Context.MODE_PRIVATE)
        val anonymousUserId = prefs.getString(PREFS_PENDING_RECONCILE_ANON, null) ?: return
        val identifiedUserId = prefs.getString(PREFS_PENDING_RECONCILE_IDENTIFIED, null) ?: return
        if (reconcile(anonymousUserId, identifiedUserId)) {
            prefs.edit {
                remove(PREFS_PENDING_RECONCILE_ANON)
                remove(PREFS_PENDING_RECONCILE_IDENTIFIED)
            }
            Log.i("AppStorys", "Pending reconcile retried successfully")
        }
    }

    fun handleBackPress(onNavigate: () -> Unit) {
        if (isBackPressCampaignReady()) {
            backPressConsumed.value = true
            coroutineScope.launch {
                _trackedEventNames.update { it + TrackedEventData(TriggerEventMatcher.BACK_PRESS_SENTINEL) }
            }
            // Don't call onNavigate — stay on screen, campaign will show
        } else {
            onNavigate()
        }
    }

    // NOTIFICATIONS DISABLED: push notification support is commented out. Uncomment to re-enable.
    // fun subscribeNotifications() {
        // coroutineScope.launch { subscribeNotificationsInternal() }
    // }

    // private suspend fun subscribeNotificationsInternal(): Boolean {
        // if (userId.isBlank() || !checkIfInitialized()) {
            // Log.e(
                // "AppStorys",
                // "Cannot subscribe to notifications: SDK not initialized or user ID not available"
            // )
            // return false
        // }

        // val currentFcmToken = OutreachEventTracker.getCachedDeviceToken(context)

        // val result = safeApiCall {
            // webSocketService.subscribeFcm(
                // token = "Bearer $accessToken",
                // request = FcmSubscriptionRequest(
                    // user_id = userId,
                    // device_push_token = currentFcmToken?.takeIf { it.isNotBlank() }
                // )
            // )
        // }

        // return when (result) {
            // is ApiResult.Success -> {
                // Log.i("AppStorys", "Subscribed to notifications successfully for user: $userId")
                // true
            // }

            // is ApiResult.Error -> {
                // Log.e("AppStorys", "Error subscribing to notifications: ${result.message}")
                // SdkErrorTracker.onApiFailed(
                    // step = "subscribe-fcm",
                    // failureClass = SdkFailureClass.P3,
                    // message = result.message,
                    // httpStatus = result.code,
                    // screen = currentScreen
                // )
                // false
            // }
        // }
    // }

    // fun unsubscribeNotifications() {
        // coroutineScope.launch { unsubscribeNotificationsInternal() }
    // }

    // private suspend fun unsubscribeNotificationsInternal(): Boolean {
        // if (userId.isBlank() || !checkIfInitialized()) {
            // Log.e(
                // "AppStorys",
                // "Cannot unsubscribe from notifications: SDK not initialized or user ID not available"
            // )
            // return false
        // }

        // val result = safeApiCall {
            // webSocketService.unsubscribeFcm(
                // token = "Bearer $accessToken",
                // request = FcmSubscriptionRequest(user_id = userId)
            // )
        // }

        // return when (result) {
            // is ApiResult.Success -> {
                // Log.i("AppStorys", "Unsubscribed from notifications successfully for user: $userId")
                // true
            // }

            // is ApiResult.Error -> {
                // Log.e("AppStorys", "Error unsubscribing from notifications: ${result.message}")
                // SdkErrorTracker.onApiFailed(
                    // step = "unsubscribe-fcm",
                    // failureClass = SdkFailureClass.P3,
                    // message = result.message,
                    // httpStatus = result.code,
                    // screen = currentScreen
                // )
                // false
            // }
        // }
    // }

    // private fun currentNotificationsEnabled(): Boolean {
        // val nm = NotificationManagerCompat.from(context)
        // if (!nm.areNotificationsEnabled()) return false
        // if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // val channel = nm.getNotificationChannel(OUTREACH_CHANNEL_ID)
            // if (channel != null && channel.importance == NotificationManager.IMPORTANCE_NONE) {
                // return false
            // }
        // }
        // return true
    // }

    // private fun syncNotificationReachability() {
        // coroutineScope.launch {
            // if (!::context.isInitialized) return@launch
            // if (userId.isBlank() ||
                // sdkState != AppStorysSdkState.Initialized ||
                // accessToken.isBlank()
            // ) return@launch   // not ready yet — deferred stays open, waiters keep waiting

            // try {
                // val enabled = currentNotificationsEnabled()
                // val prefs = context.getSharedPreferences("AppStory", Context.MODE_PRIVATE)
                // val last: Boolean? =
                    // if (prefs.contains(KEY_NOTIF_REACHABILITY))
                        // prefs.getBoolean(KEY_NOTIF_REACHABILITY, false)
                    // else null

                // if (last != enabled) {
                    // if (enabled) {
                        // val subscribed = subscribeNotificationsInternal()
                        // val currentFcmToken = OutreachEventTracker.getCachedDeviceToken(context)
                        // if (!currentFcmToken.isNullOrBlank()) {
                            // if (subscribed) {
                                // OutreachEventTracker.forceResyncDeviceToken(
                                    // context,
                                    // userId,
                                    // currentFcmToken
                                // )  // ← was ensureAccessToken
                            // } else {
                                // Log.w(
                                    // "AppStorys",
                                    // "subscribe-fcm failed — skipping device token resync"
                                // )
                            // }
                        // } else {
                            // Log.w(
                                // "AppStorys",
                                // "No cached fcm token on device — cannot resync after subscribe"
                            // )
                        // }
                    // } else {
                        // val unsubscribed = unsubscribeNotificationsInternal()
                        // if (unsubscribed) {
                            // OutreachEventTracker.invalidateOutreachToken(context)
                        // }
                    // }
                    // prefs.edit().putBoolean(KEY_NOTIF_REACHABILITY, enabled).apply()
                    // Log.i(
                        // "AppStorys",
                        // "Notification reachability changed → enabled=$enabled (was ${last ?: "unset"}); synced to backend"
                    // )
                // }
            // } catch (e: Exception) {
                // Log.e("AppStorys", "syncNotificationReachability failed: ${e.message}", e)
                // SdkErrorTracker.onLogicError(
                    // step = "sync-notification-reachability",
                    // message = e.message ?: e::class.java.simpleName,
                    // throwable = e,
                    // failureClass = SdkFailureClass.P3
                // )
            // } finally {
                // // First real pass this session is done (whatever the outcome) — release any setFirebaseToken() waiters.
                // subscribeSyncDeferred.complete(Unit)
            // }
        // }
    // }

    // fun onNotificationPermissionResult() {
        // syncNotificationReachability()
    // }

    @Composable
    fun overlayElements(
        bottomPadding: Dp = 0.dp,
        topPadding: Dp = 0.dp,
        activity: Activity? = null,
        bannerBottomPadding: Dp = 0.dp,
        floaterBottomPadding: Dp = 0.dp,
        pipTopPadding: Dp = 0.dp,
        pipBottomPadding: Dp = 0.dp,
        csatBottomPadding: Dp = 0.dp,
        insideBottomSheet: Boolean = false,
    ) {
        SdkErrorBoundary(campaignType = "overlay", screen = currentScreen) {
            if (insideBottomSheet) {
                // Tooltip Popups created here get the BottomSheet's window token → appear ABOVE it.
                // TestUserButton FAB also uses Popup → zero layout impact.
                // No Banner/Floater/CSAT — those stay at Activity level only.
                TestUserButton(activity = activity)
                OverlayContainer.TooltipsOnly()
                return
            }

            // Enabled only while a back-press campaign is ready. An always-on handler that
            // forwarded Back to onBackPressedDispatcher received it again itself (it was still
            // the top enabled callback) and recursed into a StackOverflowError. Disabled, Back
            // goes straight to the app's own handlers or finishes the Activity.
            val campaignList by campaigns.collectAsStateWithLifecycle()
            val disabled by disabledCampaigns.collectAsStateWithLifecycle()
            val tracked by _trackedEventNames.collectAsStateWithLifecycle()
            val consumed by backPressConsumed.collectAsStateWithLifecycle()
            val backPressReady = remember(campaignList, disabled, tracked, consumed) {
                isBackPressCampaignReady()
            }

            BackHandler(enabled = backPressReady) {
                backPressConsumed.value = true
                // Inject sentinel — unlocks back_press campaigns in TriggerEventMatcher.
                // Conditions are evaluated against metadata already stored from
                // the client's prior trackEvents() calls. Nothing else needed.
                _trackedEventNames.update { it + TrackedEventData(TriggerEventMatcher.BACK_PRESS_SENTINEL) }
            }

            OverlayContainer.Content(
                bottomPadding = bottomPadding,
                topPadding = topPadding,
                activity = activity,
                bannerBottomPadding = bannerBottomPadding,
                floaterBottomPadding = floaterBottomPadding,
                pipTopPadding = pipTopPadding,
                pipBottomPadding = pipBottomPadding,
                csatBottomPadding = csatBottomPadding
            )
        }
    }

    suspend fun analyzeViewRoot(
        root: View, screenName: String, activity: Activity
    ) = runCatching {
        val TAG = "AnalyzeViewRoot"
        Log.i(TAG, "Calling ViewTreeAnalyzer.analyzeViewRoot()")

        ViewTreeAnalyzer.analyzeViewRoot(
            root = root,
            screenName = screenName,
            user_id = userId,
            accessToken = accessToken,
            activity = activity,
            context = context
        ).also {
            Log.i(TAG, "ViewTreeAnalyzer.analyzeViewRoot() completed successfully")
        }
    }.onFailure { error ->
        Log.i("AnalyzeViewRoot", "Error analyzing view root", error)
        SdkErrorTracker.onLogicError(
            step = "identify-elements",
            message = error.message ?: error::class.java.simpleName,
            throwable = error,
            screen = screenName
        )
    }.onSuccess {
        Log.i("AnalyzeViewRoot", "analyzeViewRoot() finished with success result: $it")
    }

    @kotlin.OptIn(ExperimentalLayoutApi::class)
    @Composable
    fun CSAT(
        bottomPadding: Dp = 0.dp
    ) {
        SdkErrorBoundary(campaignType = "CSAT", screen = currentScreen) {
            val showCsat by _showCsat.collectAsStateWithLifecycle()
            if (!showCsat) {
                val campaignsData = campaigns.collectAsStateWithLifecycle()

                val campaign = campaignsData.value.firstOrNull { it.campaignType == "CSAT" }
                val csatDetails = when (val details = campaign?.details) {
                    is CSATDetails -> details
                    else -> null
                }

                val trackedEventsData = trackedEventNames.collectAsStateWithLifecycle()

                val shouldShowCSAT = remember(campaign, trackedEventsData.value.size) {
                    TriggerEventMatcher.shouldShowCampaign(
                        triggerEvent = campaign?.triggerEvent,
                        campaignId = campaign?.id,
                        trackedEvents = trackedEventsData.value
                    )
                }

                if (csatDetails != null && shouldShowCSAT) {
                    val style = csatDetails.styling
                    var isVisibleState by remember { mutableStateOf(false) }
                    val delaySeconds = remember(style) {
                        style?.appearance?.displayDelay?.let { element ->
                            if (element is kotlinx.serialization.json.JsonPrimitive) {
                                element.content.toIntOrNull() ?: 0
                            } else {
                                0
                            }
                        } ?: 0
                    }

                    LaunchedEffect(Unit) {
                        delay(delaySeconds * 1000L)
                        isVisibleState = true
                        // After the delay, so a user who leaves before the CSAT appears is not counted
                        campaign?.id?.let {
                            trackEvents(it, "viewed")
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = bottomPadding)
                            // The keyboard covers bottomPadding: use the larger one, not the sum.
                            .consumeWindowInsets(PaddingValues(bottom = bottomPadding))
                            .imePadding(),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        AnimatedVisibility(
                            modifier = Modifier,
                            visible = isVisibleState,
                            enter = slideInVertically() { it },
                            exit = slideOutVertically { it }
                        ) {
                            CsatDialog(
                                onDismiss = {
                                    isVisibleState = false
                                    val screenAtDismiss = currentScreen
                                    coroutineScope.launch {
                                        delay(500L)
                                        if (currentScreen == screenAtDismiss) {
                                            _showCsat.update { true }
                                        }
                                    }
                                },
                                onSubmitFeedback = { feedback ->
                                    coroutineScope.launch {
                                        repository.captureCSATResponse(
                                            accessToken,
                                            CsatFeedbackPostRequest(
                                                user_id = userId,
                                                csat = csatDetails.id,
                                                rating = feedback.rating,
                                                additional_comments = feedback.additionalComments,
                                                feedback_option = feedback.feedbackOption
                                            )
                                        )
                                        trackEvents(
                                            campaign_id = campaign?.id,
                                            event = "csat captured",
                                            metadata = mapOf(
                                                "starCount" to feedback.rating,
                                                "selectedOption" to (feedback.feedbackOption
                                                    ?: "") as Any,
                                                "additionalComments" to feedback.additionalComments
                                            )
                                        )
                                    }
                                },
                                csatDetails = csatDetails
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun Floater(
        modifier: Modifier = Modifier,
        bottomPadding: Dp = 0.dp
    ) {
        SdkErrorBoundary(campaignType = "FLT", screen = currentScreen) {
            val campaignsData = campaigns.collectAsStateWithLifecycle()

            val campaign =
                campaignsData.value.firstOrNull { it.campaignType == "FLT" && it.details is FloaterDetails }

            val floaterDetails = when (val details = campaign?.details) {
                is FloaterDetails -> details
                else -> null
            }

            val trackedEventsData = trackedEventNames.collectAsStateWithLifecycle()

            val shouldShowFloater = remember(campaign, trackedEventsData.value.size) {
                TriggerEventMatcher.shouldShowCampaign(
                    triggerEvent = campaign?.triggerEvent,
                    campaignId = campaign?.id,
                    trackedEvents = trackedEventsData.value
                )
            }

            // A Close CTA hides the floater through disabledCampaigns (it has no ✕ of its own).
            val disabled by disabledCampaigns.collectAsStateWithLifecycle()

            if (floaterDetails != null && (!floaterDetails.image.isNullOrEmpty() || !floaterDetails.lottie_data.isNullOrEmpty()) && shouldShowFloater && campaign?.id !in disabled) {
                LaunchedEffect(Unit) {
                    campaign?.id?.let {
                        trackEvents(it, "viewed")
                    }
                }

                val styling = floaterDetails.styling

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            bottom = (styling?.marginBottom?.toFloatOrNull()?.dp?.plus(bottomPadding))
                                ?: bottomPadding,
                            start = styling?.marginLeft?.toFloatOrNull()?.dp ?: 0.dp,
                            end = styling?.marginRight?.toFloatOrNull()?.dp ?: 0.dp,
                        ),
                    content = {
                        OverlayFloater(
                            modifier = modifier.align(
                                when (floaterDetails.position) {
                                    "right" -> Alignment.BottomEnd
                                    "left" -> Alignment.BottomStart
                                    else -> Alignment.BottomStart
                                }
                            ),
                            onClick = {
                                if (campaign?.id != null && !floaterDetails.link.isNullOrEmpty()) {
                                    handleNavigation(link = floaterDetails.link, campaignId = campaign.id)
                                    trackEvents(campaign.id, "clicked")
                                }
                            },
                            image = floaterDetails.image ?: "",
                            lottieUrl = floaterDetails.lottie_data ?: "",
                            height = floaterDetails.height?.dp ?: 60.dp,
                            width = floaterDetails.width?.dp ?: 60.dp,
                            borderRadiusValues = RoundedCornerShape(
                                topStart = (styling?.topLeftRadius?.toFloatOrNull() ?: 0f).dp,
                                topEnd = (styling?.topRightRadius?.toFloatOrNull() ?: 0f).dp,
                                bottomStart = (styling?.bottomLeftRadius?.toFloatOrNull() ?: 0f).dp,
                                bottomEnd = (styling?.bottomRightRadius?.toFloatOrNull() ?: 0f).dp
                            )
                        )
                    }
                )
            }
        }
    }


    @Composable
    fun Pip(
        modifier: Modifier = Modifier,
        bottomPadding: Dp = 0.dp,
        topPadding: Dp = 0.dp,
    ) {
        SdkErrorBoundary(campaignType = "PIP", screen = currentScreen) {
            val campaignsData = campaigns.collectAsStateWithLifecycle()

            val campaign =
                campaignsData.value.firstOrNull { it.campaignType == "PIP" && it.details is PipDetails }

            val pipDetails = when (val details = campaign?.details) {
                is PipDetails -> details
                else -> null
            }

            val trackedEventsData = trackedEventNames.collectAsStateWithLifecycle()

            val shouldShowPip = remember(campaign, trackedEventsData.value.size) {
                TriggerEventMatcher.shouldShowCampaign(
                    triggerEvent = campaign?.triggerEvent,
                    campaignId = campaign?.id,
                    trackedEvents = trackedEventsData.value
                )
            }

            if (pipDetails != null && !pipDetails.small_video.isNullOrEmpty() && shouldShowPip) {
                key(
                    campaign?.id, campaign?.triggerEvent
                ) {

                    var showPip by remember { mutableStateOf(true) }
                    // One "viewed" per form (small, fullscreen) per visit: expanding and
                    // minimising again counts nothing new. Leaving the screen or the app
                    // (a CTA to the browser) empties `campaigns`, which drops this state, so
                    // the next visit counts once again.
                    val viewedForms = remember { mutableSetOf<Boolean>() }
                    val trackViewedOnce: (Boolean) -> Unit = { isSmallVideo ->
                        val id = campaign?.id
                        if (id != null && viewedForms.add(isSmallVideo)) {
                            trackEvents(id, "viewed", mapOf("is_small_video" to isSmallVideo))
                        }
                    }
                    // Back in the app while this PIP was expanded: it reopens expanded and that
                    // is the visit's only view; minimise / expand after it count nothing.
                    val reopenExpanded = remember {
                        val expandedId = expandedPipId
                        expandedId != null && campaign?.id == expandedId &&
                            !pipDetails.large_video.isNullOrEmpty()
                    }
                    LaunchedEffect(Unit) {
                        if (reopenExpanded) {
                            trackViewedOnce(false)
                            viewedForms.add(true)
                        } else {
                            trackViewedOnce(true)
                        }
                    }

                    Box(modifier = modifier?.fillMaxWidth() ?: Modifier.fillMaxWidth()) {
                        if (showPip) {
                            // Use appearance dimensions if available, otherwise fall back to root-level dimensions
                            val pipHeight =
                                pipDetails.styling?.appearance?.pipHeight?.toIntOrNull()?.dp
                                    ?: pipDetails.height?.dp ?: 200.dp
                            val pipWidth =
                                pipDetails.styling?.appearance?.pipWidth?.toIntOrNull()?.dp
                                    ?: pipDetails.width?.dp ?: 113.dp

                            val hidePip: () -> Unit = {
                                showPip = false
                                expandedPipId = null
                                campaign?.triggerEvent?.let { trigger ->
                                    val eventName = when (trigger) {
                                        is TriggerEvent.StringTrigger -> trigger.event
                                        is TriggerEvent.ObjectTrigger -> trigger.event
                                    }
                                    _trackedEventNames.update { currentSet ->
                                        currentSet.filterNot {
                                            it.eventName == eventName
                                        }.toSet()
                                    }
                                }
                            }

                            PipVideo(
                                videoUri = pipDetails.small_video,
                                fullScreenVideoUri = if (!pipDetails.large_video.isNullOrEmpty()) {
                                    pipDetails.large_video
                                } else {
                                    null
                                },
                                // ✕ on the small or large PIP
                                onClose = { isSmallVideo ->
                                    trackDismissed(campaign?.id, mapOf("is_small_video" to isSmallVideo))
                                    hidePip()
                                },
                                // CTA whose redirect is Close: its "clicked" is sent by onButtonClick / onSmallVideoClick
                                onCloseCta = hidePip,
                                startExpanded = reopenExpanded,
                                onFullScreenChange = { open ->
                                    expandedPipId = if (open) campaign?.id else null
                                },
                                height = pipHeight,
                                width = pipWidth,
                                button_text = pipDetails.button_text.toString(),
                                link = pipDetails.link.toString(),
                                position = pipDetails.position.toString(),
                                bottomPadding = bottomPadding,
                                topPadding = topPadding,
                                isMovable = pipDetails.styling?.isMovable ?: false,
                                pipStyling = pipDetails.styling,

                                crossButtonConfig = run {
                                    // Support new backend format with "color" (singular) instead of "colors"
                                    val pipCrossButton = pipDetails.styling?.crossButton
                                    val pipCrossColors =
                                        pipCrossButton?.color ?: pipCrossButton?.colors
                                    val pipCrossImageUrl = pipCrossButton?.image
                                    val pipCrossMargin = pipCrossButton?.margin

                                    createCrossButtonConfig(
                                        fillColorString = pipCrossColors?.fill,
                                        crossColorString = pipCrossColors?.cross,
                                        strokeColorString = pipCrossColors?.stroke,
                                        marginTop = pipCrossButton?.margin?.top,
                                        marginEnd = pipCrossButton?.margin?.right,
                                        size = pipCrossButton?.size,
                                        imageUrl = pipCrossImageUrl
                                    )
                                },

                                maximiseButtonConfig = run {
                                    val expandControls = pipDetails.styling?.expandControls
                                    val maximise = expandControls?.maximise
                                    // Check color (singular) first, then fall back to colors (plural) for legacy support
                                    val maximiseColors = maximise?.color ?: maximise?.colors
                                    val maximiseMargin = maximise?.margin

                                    createExpandButtonConfig(
                                        fillColorString = maximiseColors?.fill,
                                        iconColorString = maximiseColors?.cross,
                                        strokeColorString = maximiseColors?.stroke,
                                        marginTop = maximiseMargin?.top,
                                        marginEnd = maximiseMargin?.right,
                                        marginBottom = maximiseMargin?.bottom,
                                        marginStart = maximiseMargin?.left,
                                        size = maximise?.size,
                                        imageUrl = maximise?.image ?: pipDetails.maximiseImage
                                    )
                                },

                                minimiseButtonConfig = run {
                                    val expandControls = pipDetails.styling?.expandControls
                                    val minimise = expandControls?.minimise
                                    // Check color (singular) first, then fall back to colors (plural) for legacy support
                                    val minimiseColors = minimise?.color ?: minimise?.colors
                                    val minimiseMargin = minimise?.margin

                                    createExpandButtonConfig(
                                        fillColorString = minimiseColors?.fill,
                                        iconColorString = minimiseColors?.cross,
                                        strokeColorString = minimiseColors?.stroke,
                                        marginTop = minimiseMargin?.top,
                                        marginEnd = minimiseMargin?.right,
                                        marginBottom = minimiseMargin?.bottom,
                                        marginStart = minimiseMargin?.left,
                                        size = minimise?.size,
                                        imageUrl = minimise?.image ?: pipDetails.minimiseImage
                                    )
                                },

                                muteButtonConfig = run {
                                    val soundToggle = pipDetails.styling?.soundToggle
                                    val mute = soundToggle?.mute
                                    // Check color (singular) first, then fall back to colors (plural) for legacy support
                                    val muteColors = mute?.color ?: mute?.colors
                                    val muteMargin = mute?.margin

                                    createSoundToggleButtonConfig(
                                        fillColorString = muteColors?.fill,
                                        iconColorString = muteColors?.cross,
                                        strokeColorString = muteColors?.stroke,
                                        marginTop = muteMargin?.top,
                                        marginEnd = muteMargin?.right,
                                        marginBottom = muteMargin?.bottom,
                                        marginStart = muteMargin?.left,
                                        size = mute?.size,
                                        imageUrl = mute?.image ?: pipDetails.muteImage
                                    )
                                },

                                unmuteButtonConfig = run {
                                    val soundToggle = pipDetails.styling?.soundToggle
                                    val unmute = soundToggle?.unmute
                                    // Check color (singular) first, then fall back to colors (plural) for legacy support
                                    val unmuteColors = unmute?.color ?: unmute?.colors
                                    val unmuteMargin = unmute?.margin

                                    createSoundToggleButtonConfig(
                                        fillColorString = unmuteColors?.fill,
                                        iconColorString = unmuteColors?.cross,
                                        strokeColorString = unmuteColors?.stroke,
                                        marginTop = unmuteMargin?.top,
                                        marginEnd = unmuteMargin?.right,
                                        marginBottom = unmuteMargin?.bottom,
                                        marginStart = unmuteMargin?.left,
                                        size = unmute?.size,
                                        imageUrl = unmute?.image ?: pipDetails.unmuteImage
                                    )
                                },
                                // Every click counts; only views are once per visit.
                                onSmallVideoClick = {
                                    campaign?.id?.let {
                                        trackEvents(it, "clicked", mapOf("is_small_video" to true))
                                    }
                                },
                                onButtonClick = { isSmallVideo ->
                                    campaign?.id?.let {
                                        trackEvents(it, "clicked", mapOf("is_small_video" to isSmallVideo))
                                    }
                                },
                                onExpandClick = { trackViewedOnce(false) }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun showCaseInformation() {
        coroutineScope.launch {
            combine(
                campaigns,
                viewsCoordinates,
                // Re-runs the queue when a finished tour is reset: a refetch returning the
                // same list does not re-emit `campaigns`.
                tooltipViewed.map { it.isEmpty() }.distinctUntilChanged()
            ) { campaignList, coordinates, _ -> campaignList to coordinates }.collectLatest { (campaignList, coordinates) ->
                val campaign =
                    campaignList.firstOrNull { it.campaignType == "TTP" && it.details is TooltipsDetails }
                val tooltipsDetails = campaign?.details as? TooltipsDetails
                if (tooltipsDetails != null) {
                    for (tooltip in tooltipsDetails.tooltips?.sortedBy { it.order }
                        ?: emptyList()) {
                        if (tooltip.target != null && !tooltipViewed.value.contains(tooltip.target)) {
                            while (tooltipTargetView.value != null) {
                                delay(500L)
                            }
                            // combine can hand us the old list after the screen has already changed
                            // (the reset clears tooltipViewed right after emptying `campaigns`): a step
                            // emitted then showed on the way out and sent an orphan "viewed".
                            if (campaigns.value.none { it.id == campaign?.id }) return@collectLatest
                            tooltipTargetView.emit(tooltip)
                            showcaseVisible.emit(true)
                            tooltipViewed.update {
                                it + tooltip.target
                            }
                        }
                    }
                }
            }
        }
    }

    @OptIn(UnstableApi::class)
    @Composable
    fun Stories() {
        SdkErrorBoundary(campaignType = "STR", screen = currentScreen) {
            val campaignsData = campaigns.collectAsStateWithLifecycle()
            val campaign = campaignsData.value.firstOrNull { it.campaignType == "STR" }
            val storiesDetails = campaign?.details as? StoriesDetails

            val isScreenCaptureEnabled by _isScreenCaptureEnabled.collectAsStateWithLifecycle()
            if (isScreenCaptureEnabled) {
                WidgetSlotProbe(STORIES_SLOT)
            }

            val trackedEventsData = trackedEventNames.collectAsStateWithLifecycle()

            val shouldShowStories = remember(campaign, trackedEventsData.value.size) {
                TriggerEventMatcher.shouldShowCampaign(
                    triggerEvent = campaign?.triggerEvent,
                    campaignId = campaign?.id,
                    trackedEvents = trackedEventsData.value
                )
            }

            if (storiesDetails != null && !storiesDetails.groups.isNullOrEmpty() && shouldShowStories) {
                StoryAppMain(
                    apiStoriesDetails = storiesDetails,
                    sendEvent = {
                        coroutineScope.launch {
                            trackEvents(
                                campaign.id,
                                "viewed",
                                mapOf("story_slide" to it.first.id!!)
                            )
                        }
                    },
                    sendClickEvent = {
                        trackEvents(campaign.id, it.second, mapOf("story_slide" to it.first.id!!))
                    },
                    campaignId = campaign.id ?: ""
                )
            }
        }
    }

    @Composable
    fun Reels(modifier: Modifier = Modifier) {
        SdkErrorBoundary(campaignType = "REL", screen = currentScreen) {
            val campaignsData = campaigns.collectAsStateWithLifecycle()
            val campaign =
                campaignsData.value.firstOrNull { it.campaignType == "REL" && it.details is ReelsDetails }
            val reelsDetails = campaign?.details as? ReelsDetails
            val selectedReelIndex by selectedReelIndex.collectAsStateWithLifecycle()
            val visibility by reelFullScreenVisible.collectAsStateWithLifecycle()

            val trackedEventsData = trackedEventNames.collectAsStateWithLifecycle()

            val shouldShowReels = remember(campaign, trackedEventsData.value.size) {
                TriggerEventMatcher.shouldShowCampaign(
                    triggerEvent = campaign?.triggerEvent,
                    campaignId = campaign?.id,
                    trackedEvents = trackedEventsData.value
                )
            }

            if (reelsDetails?.reels != null && reelsDetails.reels.isNotEmpty() && shouldShowReels) {
                Box(modifier = Modifier.fillMaxSize()) {

                    ReelsRow(
                        modifier = modifier,
                        reels = reelsDetails.reels,
                        onReelClick = { index ->
                            coroutineScope.launch {
                                this@AppStorys.selectedReelIndex.emit(index)
                                reelFullScreenVisible.emit(true)
                            }
                        },
                        height = reelsDetails.styling?.thumbnailHeight?.toIntOrNull()?.dp ?: 180.dp,
                        width = reelsDetails.styling?.thumbnailWidth?.toIntOrNull()?.dp ?: 120.dp,
                        cornerRadius = reelsDetails.styling?.cornerRadius?.toIntOrNull()?.dp
                            ?: 12.dp
                    )

                    if (visibility) {
                        ReelFullScreen(
                            campaignId = campaign.id,
                            reelsDetails = reelsDetails,
                            selectedReelIndex = selectedReelIndex
                        ) {
                            coroutineScope.launch {
                                this@AppStorys.selectedReelIndex.emit(0)
                                reelFullScreenVisible.emit(false)
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun ReelFullScreen(
        campaignId: String?,
        reelsDetails: ReelsDetails,
        selectedReelIndex: Int,
        onDismiss: () -> Unit
    ) {
        SdkErrorBoundary(campaignType = "REL", screen = currentScreen) {
            if (!reelsDetails.reels.isNullOrEmpty()) {

                var likedReels by remember {
                    mutableStateOf(
                        getLikedReels(
                            context.getSharedPreferences(
                                "AppStory",
                                Context.MODE_PRIVATE
                            )
                        )
                    )
                }

                Dialog(
                    onDismissRequest = onDismiss,
                    properties = DialogProperties(
                        dismissOnBackPress = true,
                        dismissOnClickOutside = false,
                        usePlatformDefaultWidth = false
                    )
                ) {

                    BackHandler {
                        coroutineScope.launch {
                            this@AppStorys.selectedReelIndex.emit(0)
                            reelFullScreenVisible.emit(false)
                        }
                    }

                    FullScreenVideoScreen(
                        reelsDetails = reelsDetails,
                        reels = reelsDetails.reels,
                        likedReels = likedReels,
                        startIndex = selectedReelIndex,
                        sendLikesStatus = {
                            coroutineScope.launch {
                                if (it.second == "like") {
                                    val list = ArrayList(likedReels)
                                    list.add(it.first.id)
                                    likedReels = list.distinct()
                                    saveLikedReels(
                                        idList = list.distinct(),
                                        sharedPreferences = context.getSharedPreferences(
                                            "AppStory",
                                            Context.MODE_PRIVATE
                                        )
                                    )
                                } else {
                                    val list = ArrayList(likedReels)
                                    list.remove(it.first.id)
                                    likedReels = list.distinct()
                                    saveLikedReels(
                                        idList = list.distinct(),
                                        sharedPreferences = context.getSharedPreferences(
                                            "AppStory",
                                            Context.MODE_PRIVATE
                                        )
                                    )
                                }

                                repository.sendReelLikeStatus(
                                    accessToken = accessToken,
                                    actions = ReelStatusRequest(
                                        user_id = userId,
                                        action = it.second,
                                        reel = it.first.id
                                    )
                                )
                            }
                        },
                        sendEvents = {
                            if (it.second == "IMP") {
                                if (!impressions.value.contains(it.first.id)) {
                                    coroutineScope.launch {
                                        val impressions = ArrayList(impressions.value)
                                        impressions.add(it.first.id)
                                        this@AppStorys.impressions.emit(impressions)
                                        trackEvents(
                                            campaignId,
                                            "viewed",
                                            mapOf("reel_id" to it.first.id!!)
                                        )
                                    }
                                }
                            } else if (it.second == "DIS") {
                                trackDismissed(campaignId, mapOf("reel_id" to (it.first.id ?: "")))
                            } else {
                                coroutineScope.launch {
                                    trackEvents(
                                        campaignId,
                                        "clicked",
                                        mapOf("reel_id" to it.first.id!!)
                                    )
                                }
                            }

                        },
                        onBack = {
                            coroutineScope.launch {
                                this@AppStorys.selectedReelIndex.emit(0)
                                reelFullScreenVisible.emit(false)
                            }
                        }
                    )
                }
            }
        }
    }

    @Composable
    fun getBannerHeight(): Dp {
        val campaignsData = campaigns.collectAsStateWithLifecycle()
        val defaultHeight = 100.dp

        val campaign =
            campaignsData.value.firstOrNull { it.campaignType == "BAN" && it.details is BannerDetails }
        val bannerDetails = campaign?.details as? BannerDetails

        return bannerDetails?.height?.dp ?: defaultHeight
    }

    @Composable
    fun getUserId(): String {
        return userId
    }

    @Composable
    fun PinnedBanner(
        modifier: Modifier = Modifier,
        placeholder: Drawable? = null,
        placeholderContent: (@Composable () -> Unit)? = null,
        bottomPadding: Dp = 0.dp,
    ) {
        SdkErrorBoundary(campaignType = "BAN", screen = currentScreen) {
            val campaignsData = campaigns.collectAsStateWithLifecycle()
            val disabledCampaigns = disabledCampaigns.collectAsStateWithLifecycle()

            val configuration = LocalConfiguration.current
            val screenWidth = configuration.screenWidthDp.dp

            val campaign = campaignsData.value.firstOrNull {
                it.campaignType == "BAN" && it.details is BannerDetails
            }

            val trackedEventsData = trackedEventNames.collectAsStateWithLifecycle()

            val shouldShowBanner = remember(campaign, trackedEventsData.value.size) {
                TriggerEventMatcher.shouldShowCampaign(
                    triggerEvent = campaign?.triggerEvent,
                    campaignId = campaign?.id,
                    trackedEvents = trackedEventsData.value
                )
            }

            val bannerDetails = campaign?.details as? BannerDetails

            if (bannerDetails != null && !disabledCampaigns.value.contains(campaign.id) && shouldShowBanner) {
                val style = bannerDetails.styling
                val bannerUrl = bannerDetails.image

                val aspectRatio: Float? = remember(bannerDetails) {
                    val w = bannerDetails.width
                    val h = bannerDetails.height
                    if (w != null && h != null && w > 0 && h > 0) {
                        h.toFloat() / w.toFloat()
                    } else null
                }

                val forcedHeight: Dp? = remember(bannerDetails) {
                    if (bannerDetails.width == null && bannerDetails.height != null) {
                        bannerDetails.height.dp   // 👈 explicit stretch intent
                    } else null
                }

//
//            val calculatedHeight =
//                if (bannerDetails.width != null && bannerDetails.height != null) {
//                    val aspectRatio = bannerDetails.height.toFloat() / bannerDetails.width.toFloat()
//
//                    val marginLeft = style?.marginLeft?.dp ?: 0.dp
//                    val marginRight = style?.marginRight?.dp ?: 0.dp
//
//                    val actualWidth = screenWidth - marginLeft - marginRight
//
//                    (actualWidth.value * aspectRatio).dp
//                } else {
//                    bannerDetails.height?.dp
//                }

                LaunchedEffect(Unit) {
                    campaign.id?.let {
                        trackEvents(it, "viewed")
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = bottomPadding)
                ) {
                    com.appversal.appstorys.ui.PinnedBanner(
                        modifier = modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth(),
                        imageUrl = bannerUrl ?: "",
                        lottieUrl = bannerDetails.lottie_data,
                        //width = bannerDetails.width?.dp ?: screenWidth,
                        exitIcon = (style?.crossButton?.enabled
                            ?: style?.enableCloseButton) != false,
                        exitUnit = {
                            campaign.id?.let { closeCampaign(it) }
                        },
                        shape = RoundedCornerShape(
                            topStart = style?.topLeftRadius?.toIntOrNull()?.dp ?: 0.dp,
                            topEnd = style?.topRightRadius?.toIntOrNull()?.dp ?: 0.dp,
                            bottomEnd = style?.bottomRightRadius?.toIntOrNull()?.dp ?: 0.dp,
                            bottomStart = style?.bottomLeftRadius?.toIntOrNull()?.dp ?: 0.dp
                        ),
                        bottomMargin = style?.marginBottom?.dp ?: 0.dp,
                        leftMargin = style?.marginLeft?.dp ?: 0.dp,
                        rightMargin = style?.marginRight?.dp ?: 0.dp,
                        contentScale = ContentScale.FillWidth,
                        //height = null,
                        aspectRatio = aspectRatio,
                        forcedHeight = forcedHeight,
                        placeHolder = placeholder,
                        placeholderContent = placeholderContent,
                        crossButtonConfig = run {
                            // Support new backend format with "color" (singular) instead of "colors"
                            val crossColors =
                                style?.crossButton?.color ?: style?.crossButton?.colors
                            val crossImageUrl =
                                style?.crossButton?.image ?: bannerDetails.crossButtonImage
                            createCrossButtonConfig(
                                fillColorString = crossColors?.fill,
                                crossColorString = crossColors?.cross,
                                strokeColorString = crossColors?.stroke,
                                marginTop = style?.crossButton?.margin?.top,
                                marginEnd = style?.crossButton?.margin?.right,
                                size = style?.crossButton?.size,
                                imageUrl = crossImageUrl
                            )
                        },
                        onClick = {
                            if (bannerDetails.link.linkText().isNotEmpty()) {
                                campaign.id?.let {
                                    handleNavigation(link = bannerDetails.link.linkText(), campaignId = it)
                                    trackEvents(it, "clicked")
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    @Composable
    fun Widget(
        modifier: Modifier = Modifier,
        placeholder: Drawable? = null,
        position: String? = null
    ) {
        SdkErrorBoundary(campaignType = "WID", screen = currentScreen) {
            val campaignsData = campaigns.collectAsStateWithLifecycle()
            val campaign =
                campaignsData.value.filter { it.campaignType == "WID" && it.details is WidgetDetails }
                    .firstOrNull {
                        if (position == null) {
                            it.position == null
                        } else {
                            it.position == position
                        }
                    }
            val widgetDetails = campaign?.details as? WidgetDetails

            val isScreenCaptureEnabled by _isScreenCaptureEnabled.collectAsStateWithLifecycle()
            if (isScreenCaptureEnabled && position != null) {
                WidgetSlotProbe(position)
            }

            val trackedEventsData = trackedEventNames.collectAsStateWithLifecycle()

            val shouldShowWidget = remember(campaign, trackedEventsData.value.size) {
                TriggerEventMatcher.shouldShowCampaign(
                    triggerEvent = campaign?.triggerEvent,
                    campaignId = campaign?.id,
                    trackedEvents = trackedEventsData.value
                )
            }

            if (widgetDetails != null && shouldShowWidget) {

                if (widgetDetails.type == "full") {

                    FullWidget(
                        modifier = modifier,
                        staticWidth = LocalConfiguration.current.screenWidthDp.dp,
                        placeHolder = placeholder,
                        contentScale = ContentScale.Crop,
                        position = position,
                    )

                } else if (widgetDetails.type == "half") {
                    DoubleWidget(
                        modifier = modifier,
                        staticWidth = LocalConfiguration.current.screenWidthDp.dp,
                        position = position,
                        placeHolder = placeholder,
                    )
                }
            }
        }
    }


    /**
     * Zero-height, full-width marker at the top of the slot, so the dashboard learns where a
     * widget position sits even when no campaign fills it yet: it cuts the screenshot at `y` and
     * inserts the widget there. Composed only for test users with screen capture on, so real
     * users' layouts are untouched. `y` is window px, matching the identify-elements screenshot.
     */
    @Composable
    private fun WidgetSlotProbe(position: String) {
        val context = LocalContext.current
        val view = LocalView.current
        val screenSize = remember(context) { ViewTreeAnalyzer.getScreenSize(context) }
        key(position, slotFramesVersion) {
            // Every screen's Stories shares one key, so a screen that is leaving must not remove
            // the frame the next screen has already written.
            val ownFrame = remember { arrayOfNulls<WidgetSlotFrame>(1) }
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coordinates ->
                        val frame = WidgetSlotFrame(
                            y = coordinates.positionInWindow().y.roundToInt(),
                            screenWidth = screenSize.first,
                            screenHeight = screenSize.second,
                            nav_bar_height = ViewTreeAnalyzer.getNavBarHeight(view)
                        )
                        ownFrame[0] = frame
                        widgetSlotFrames[position] = frame
                    }
            )
            DisposableEffect(Unit) {
                onDispose {
                    if (widgetSlotFrames[position] === ownFrame[0]) widgetSlotFrames.remove(position)
                }
            }
        }
    }

    @Composable
    private fun FullWidget(
        modifier: Modifier = Modifier,
        contentScale: ContentScale = ContentScale.FillWidth,
        staticWidth: Dp? = null,
        placeHolder: Drawable?,
        placeholderContent: (@Composable () -> Unit)? = null,
        position: String?
    ) {
        SdkErrorBoundary(campaignType = "WID", screen = currentScreen) {
            val campaignsData = campaigns.collectAsStateWithLifecycle()
            val disabledCampaigns = disabledCampaigns.collectAsStateWithLifecycle()
            val campaign = campaignsData.value
                .filter { it.campaignType == "WID" && it.details is WidgetDetails && it.position == position }
                .firstOrNull { (it.details as WidgetDetails).type == "full" }

            val widgetDetails = (campaign?.details as? WidgetDetails)

            var isVisible by remember { mutableStateOf(false) }
            val configuration = LocalConfiguration.current
            val screenWidth = configuration.screenWidthDp.dp


            if (widgetDetails?.widgetImages != null && widgetDetails.widgetImages.isNotEmpty() && campaign.id != null && !disabledCampaigns.value.contains(
                    campaign.id
                ) && widgetDetails.type == "full"
            ) {
                val sortedWidgetImages = widgetDetails.widgetImages.sortedBy { it.order }
                // Endless pager: start on image 1 and keep stepping forward,
                // so the last image slides into the first. Index with % n.
                val n = sortedWidgetImages.size
                val pagerState = rememberPagerState(
                    initialPage = if (n > 1) (Int.MAX_VALUE / 2).let { it - it % n } else 0,
                    pageCount = { if (n > 1) Int.MAX_VALUE else n }
                )
                val widthInDp: Dp? = widgetDetails.width?.dp

                val calculatedHeight =
                    if (widgetDetails.width != null && widgetDetails.height != null) {
                        val aspectRatio =
                            widgetDetails.height.toFloat() / widgetDetails.width.toFloat()

                        val marginLeft = (widgetDetails.styling?.leftMargin ?: 0).dp
                        val marginRight = (widgetDetails.styling?.rightMargin ?: 0).dp

                        val actualWidth = (staticWidth ?: screenWidth) - marginLeft - marginRight
                        (actualWidth.value.minus(
                            0
//                        32
                            // for the new widget
//                            +26
                        ) * aspectRatio).dp
                    } else {
                        widgetDetails.height?.dp
                    }

                LaunchedEffect(pagerState.currentPage, isVisible) {
                    if (isVisible) {
                        campaign?.id?.let {
                            val currentWidgetId = sortedWidgetImages[pagerState.currentPage % n].id

                            if (currentWidgetId != null && !impressions.value.contains(
                                    currentWidgetId
                                )
                            ) {
                                val impressions = ArrayList(impressions.value)
                                impressions.add(currentWidgetId)
                                this@AppStorys.impressions.emit(impressions)
                                trackEvents(
                                    it,
                                    "viewed",
                                    mapOf("widget_image" to currentWidgetId)
                                )
                            }
                        }
                    }
                }

                AutoSlidingCarousel(
                    modifier = modifier
                        .padding(
                            top = (widgetDetails.styling?.topMargin ?: 0).dp,
                            bottom = (widgetDetails.styling?.bottomMargin ?: 0).dp,
                            start = (widgetDetails.styling?.leftMargin ?: 0).dp,
                            end = (widgetDetails.styling?.rightMargin ?: 0).dp,
                        )
                        .onGloballyPositioned { layoutCoordinates ->
                            val visibilityRect = layoutCoordinates.boundsInWindow()
                            val parentHeight =
                                layoutCoordinates.parentLayoutCoordinates?.size?.height ?: 0
                            val widgetHeight = layoutCoordinates.size.height
                            val isAtLeastHalfVisible = visibilityRect.top < parentHeight &&
                                    visibilityRect.bottom > 0 &&
                                    (visibilityRect.height >= widgetHeight * 0.5f)

                            isVisible = isAtLeastHalfVisible
                        },
                    widgetDetails = widgetDetails,
                    pagerState = pagerState,
                    itemsCount = sortedWidgetImages.count(),
                    width = staticWidth,
                    itemContent = { index ->

                        sortedWidgetImages[index].takeIf {
                            it.image != null || it.lottie_data != null
                        }?.let {

                            CarousalImage(
                                // Not the app's modifier: the carousel above already applied it
                                modifier = Modifier.clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                ) {
                                    if (sortedWidgetImages[index].link.linkText().isNotEmpty()) {
                                        handleNavigation(
                                            link = sortedWidgetImages[index].link.linkText(),
                                            campaignId = campaign.id
                                        )

                                        trackEvents(
                                            campaign.id,
                                            "clicked",
                                            mapOf("widget_image" to sortedWidgetImages[index].id!!)
                                        )
                                    }
                                },
                                contentScale = contentScale,
                                imageUrl = sortedWidgetImages[index].image ?: "",
                                lottieUrl = sortedWidgetImages[index].lottie_data ?: "",
                                placeHolder = placeHolder,
                                height = calculatedHeight,
                                width = widthInDp ?: staticWidth,
                                placeholderContent = placeholderContent,
                                soundToggle = widgetDetails.styling?.soundToggle
                            )
                        }
                    }
                )

            }
        }
    }


    @Composable
    private fun DoubleWidget(
        modifier: Modifier = Modifier,
        staticWidth: Dp? = null,
        position: String?,
        placeHolder: Drawable?,
        placeholderContent: (@Composable () -> Unit)? = null,
    ) {
        SdkErrorBoundary(campaignType = "WID", screen = currentScreen) {
            val campaignsData = campaigns.collectAsStateWithLifecycle()
            val disabledCampaigns = disabledCampaigns.collectAsStateWithLifecycle()

            val campaign = campaignsData.value
                .filter { it.campaignType == "WID" && it.details is WidgetDetails && it.position == position }
                .firstOrNull { (it.details as WidgetDetails).type == "half" }

            val widgetDetails = (campaign?.details as? WidgetDetails)

            var isVisible by remember { mutableStateOf(false) }
            val configuration = LocalConfiguration.current
            val screenWidth = configuration.screenWidthDp.dp

            if (widgetDetails != null && campaign.id != null &&
                !disabledCampaigns.value.contains(campaign.id) && widgetDetails.type == "half" &&
                // turnToPair() drops a lone image, so < 2 images = 0 pages (and a % 0 crash)
                widgetDetails.widgetImages != null && widgetDetails.widgetImages.size >= 2
            ) {
                val calculatedHeight =
                    if (widgetDetails.width != null && widgetDetails.height != null) {
                        val aspectRatio =
                            widgetDetails.height.toFloat() / widgetDetails.width.toFloat()

                        val marginLeft = (widgetDetails.styling?.leftMargin ?: 0).dp
                        val marginRight = (widgetDetails.styling?.rightMargin ?: 0).dp

                        val horizontalMargin = marginLeft + marginRight

                        val actualWidth = (staticWidth ?: screenWidth) - horizontalMargin
                        ((actualWidth.value.minus(12) * aspectRatio).div(2)).dp
                    } else {
                        (widgetDetails.height?.minus(12))?.div(2)?.dp
                    }

                val widgetImagesPairs = widgetDetails.widgetImages.turnToPair()
                // Endless pager, same as the full widget: index with % n.
                val n = widgetImagesPairs.size
                val pagerState = rememberPagerState(
                    initialPage = if (n > 1) (Int.MAX_VALUE / 2).let { it - it % n } else 0,
                    pageCount = { if (n > 1) Int.MAX_VALUE else n }
                )

                LaunchedEffect(pagerState.currentPage, isVisible) {
                    if (isVisible) {
                        campaign?.id?.let {
                            val page = pagerState.currentPage % n

                            if (widgetImagesPairs[page].first.id != null && !impressions.value.contains(
                                    widgetImagesPairs[page].first.id
                                )
                            ) {
                                val impressions = ArrayList(impressions.value)
                                impressions.add(widgetImagesPairs[page].first.id)
                                this@AppStorys.impressions.emit(impressions)
                                trackEvents(
                                    it,
                                    "viewed",
                                    mapOf("widget_image" to widgetImagesPairs[page].first.id!!)
                                )

                            }

                            if (widgetImagesPairs[page].second.id != null && !impressions.value.contains(
                                    widgetImagesPairs[page].second.id
                                )
                            ) {
                                val impressions = ArrayList(impressions.value)
                                impressions.add(widgetImagesPairs[page].second.id)
                                this@AppStorys.impressions.emit(impressions)
                                trackEvents(
                                    it,
                                    "viewed",
                                    mapOf("widget_image" to widgetImagesPairs[page].second.id!!)
                                )

                            }
                        }
                    }
                }

                DoubleWidgets(
                    modifier = modifier
                        .padding(
                            top = (widgetDetails.styling?.topMargin ?: 0).dp,
                            bottom = (widgetDetails.styling?.bottomMargin ?: 0).dp,
                            start = (widgetDetails.styling?.leftMargin ?: 0).dp,
                            end = (widgetDetails.styling?.rightMargin ?: 0).dp,
                        )
                        .onGloballyPositioned { layoutCoordinates ->
                            val visibilityRect = layoutCoordinates.boundsInWindow()
                            val parentHeight =
                                layoutCoordinates.parentLayoutCoordinates?.size?.height ?: 0
                            val widgetHeight = layoutCoordinates.size.height
                            val isAtLeastHalfVisible = visibilityRect.top < parentHeight &&
                                    visibilityRect.bottom > 0 &&
                                    (visibilityRect.height >= widgetHeight * 0.5f)

                            isVisible = isAtLeastHalfVisible
                        },
                    pagerState = pagerState,
                    itemsCount = widgetImagesPairs.count(),
                    itemContent = { index ->
                        val (leftImage, rightImage) = widgetImagesPairs[index]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (leftImage.image != null || leftImage.lottie_data != null) {
                                ImageCard(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                        ) {
                                            if (leftImage.link.linkText().isNotEmpty()) {
                                                handleNavigation(
                                                    link = leftImage.link.linkText(),
                                                    campaignId = campaign.id
                                                )

                                                trackEvents(
                                                    campaign.id,
                                                    "clicked",
                                                    mapOf("widget_image" to leftImage.id!!)
                                                )
                                            }

                                        },
                                    imageUrl = leftImage.image ?: "",
                                    lottieUrl = leftImage.lottie_data ?: "",
                                    widgetDetails = widgetDetails,
                                    height = calculatedHeight,
                                    placeHolder = placeHolder,
                                    placeholderContent = placeholderContent
                                )
                            }
                            if (rightImage.image != null || rightImage.lottie_data != null) {
                                ImageCard(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                        ) {
                                            if (rightImage.link.linkText().isNotEmpty()) {
                                                handleNavigation(
                                                    link = rightImage.link.linkText(),
                                                    campaignId = campaign.id
                                                )

                                                trackEvents(
                                                    campaign.id,
                                                    "clicked",
                                                    mapOf("widget_image" to rightImage.id!!)
                                                )
                                            }
                                        },
                                    imageUrl = rightImage.image ?: "",
                                    lottieUrl = rightImage.lottie_data ?: "",
                                    widgetDetails = widgetDetails,
                                    height = calculatedHeight,
                                    placeHolder = placeHolder,
                                    placeholderContent = placeholderContent
                                )
                            }
                        }
                    }
                )
            }
        }
    }

    @Composable
    fun BottomSheet() {
        SdkErrorBoundary(campaignType = "BTS", screen = currentScreen) {

            val campaignsData = campaigns.collectAsStateWithLifecycle()

            val campaign =
                campaignsData.value.firstOrNull { it.campaignType == "BTS" && it.details is BottomSheetDetails }

            val bottomSheetDetails = when (val details = campaign?.details) {
                is BottomSheetDetails -> details
                else -> null
            }

            val trackedEventsData = trackedEventNames.collectAsStateWithLifecycle()

            val shouldShowBottomSheet = remember(campaign, trackedEventsData.value.size) {
                TriggerEventMatcher.shouldShowCampaign(
                    triggerEvent = campaign?.triggerEvent,
                    campaignId = campaign?.id,
                    trackedEvents = trackedEventsData.value
                )
            }

            val showBottomSheet by _showBottomSheet.collectAsStateWithLifecycle()

            if (bottomSheetDetails != null && showBottomSheet && shouldShowBottomSheet) {

                val hideBottomSheet: () -> Unit = {
                    _showBottomSheet.update { false }
                    campaign?.triggerEvent?.let { trigger ->
                        val eventName = when (trigger) {
                            is TriggerEvent.StringTrigger -> trigger.event
                            is TriggerEvent.ObjectTrigger -> trigger.event
                        }
                        _trackedEventNames.update { currentSet ->
                            currentSet.filterNot {
                                it.eventName == eventName
                            }.toSet()
                        }
                    }
                }

                BottomSheetComponent(
                    // ✕, swipe-down or scrim tap
                    onDismissRequest = {
                        trackDismissed(campaign?.id)
                        hideBottomSheet()
                    },
                    // Only once the sheet opens, not while its image is still loading
                    onShown = {
                        campaign?.id?.let { trackEvents(it, "viewed") }
                    },
                    bottomSheetDetails = bottomSheetDetails,
                    onClick = { ctaLink ->
                        if (!ctaLink.isNullOrEmpty()) {
                            campaign?.id?.let { campaignId ->
                                handleNavigation(link = ctaLink, campaignId = campaignId, onClose = hideBottomSheet)
                                trackEvents(campaignId, "clicked")
                            }
                        }
                    },
                )
            }
        }
    }

    @Composable
    fun Survey() {
        SdkErrorBoundary(campaignType = "SUR", screen = currentScreen) {
            val showSurvey by _showSurvey.collectAsStateWithLifecycle()

            val campaignsData = campaigns.collectAsStateWithLifecycle()

            val campaign =
                campaignsData.value.firstOrNull { it.campaignType == "SUR" && it.details is SurveyDetails }

            val surveyDetails = when (val details = campaign?.details) {
                is SurveyDetails -> details
                else -> null
            }

            val trackedEventsData = trackedEventNames.collectAsStateWithLifecycle()

            val shouldShowSurvey = remember(campaign, trackedEventsData.value.size) {
                TriggerEventMatcher.shouldShowCampaign(
                    triggerEvent = campaign?.triggerEvent,
                    campaignId = campaign?.id,
                    trackedEvents = trackedEventsData.value
                )
            }

            if (surveyDetails != null && showSurvey && shouldShowSurvey) {
                SurveyBottomSheet(
                    onDismissRequest = {
                        _showSurvey.update { false }
                    },
                    surveyDetails = surveyDetails,
                    campaignId = campaign?.id,
                    onTrackEvent = { campId, event, metadata ->
                        trackEvents(
                            campaign_id = campId,
                            event = event,
                            metadata = metadata
                        )
                    }
                )
            }
        }
    }

    @Composable
    fun Modals() {
        SdkErrorBoundary(campaignType = "MOD", screen = currentScreen) {
            val campaignsData = campaigns.collectAsStateWithLifecycle()

            val campaign =
                campaignsData.value.firstOrNull { it.campaignType == "MOD" && it.details is ModalDetails }

            val modalDetails = when (val details = campaign?.details) {
                is ModalDetails -> details
                else -> null
            }

            val trackedEventsData = trackedEventNames.collectAsStateWithLifecycle()

            val shouldShowModals = remember(campaign, trackedEventsData.value.size) {
                TriggerEventMatcher.shouldShowCampaign(
                    triggerEvent = campaign?.triggerEvent,
                    campaignId = campaign?.id,
                    trackedEvents = trackedEventsData.value
                )
            }

            val showModal by _showModal.collectAsStateWithLifecycle()

            if (modalDetails != null && showModal && shouldShowModals) {

                LaunchedEffect(Unit) {
                    campaign?.id?.let {
                        trackEvents(it, "viewed")
                    }
                }

                val hideModal: () -> Unit = { _showModal.update { false } }

                PopupModal(
                    // ✕, backdrop tap or back press
                    onCloseClick = {
                        trackDismissed(campaign?.id)
                        hideModal()
                    },
                    modalDetails = modalDetails,
                    onModalClick = {
                        val modal = modalDetails.modals?.getOrNull(0)

                        val link = buildRedirectLink(modal?.content?.primaryCtaRedirection)
                            ?: buildRedirectLink(modal?.redirection)

                        campaign?.id?.let { campaignId ->
                            trackEvents(campaignId, "clicked")
                            handleNavigation(link = link, campaignId = campaignId, onClose = hideModal)
                        }
                    },


                    onPrimaryCta = { link ->
                        // primary CTA receives resolved URL string
                        campaign?.id?.let { campaignId ->
                            // No redirect = no click event, same as widgets and stories.
                            if (!link.isNullOrBlank()) trackEvents(campaignId, "clicked")
                            handleNavigation(link = link, campaignId = campaignId, onClose = hideModal)
                        }
                    },
                    onSecondaryCta = { link ->
                        campaign?.id?.let { campaignId ->
                            if (!link.isNullOrBlank()) trackEvents(campaignId, "clicked")
                            handleNavigation(link = link, campaignId = campaignId, onClose = hideModal)
                            _showModal.update { false }
                        }
                    },
                )
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.M)
    @Composable
    fun ScratchCard() {
        SdkErrorBoundary(campaignType = "SCRT", screen = currentScreen) {

            var confettiTrigger by remember { mutableStateOf(0) }
            val campaignsData = campaigns.collectAsStateWithLifecycle()

            val scratchedCampaignsData = scratchedCampaigns.collectAsStateWithLifecycle()

            val campaign =
                campaignsData.value.firstOrNull { it.campaignType == "SCRT" && it.details is ScratchCardDetails }

            val scratchCardDetails = when (val details = campaign?.details) {
                is ScratchCardDetails -> details
                else -> null
            }

            val trackedEventsData = trackedEventNames.collectAsStateWithLifecycle()

            val shouldShowScratchCard = remember(campaign, trackedEventsData.value.size) {
                TriggerEventMatcher.shouldShowCampaign(
                    triggerEvent = campaign?.triggerEvent,
                    campaignId = campaign?.id,
                    trackedEvents = trackedEventsData.value
                )
            }

            val isAlreadyScratched = campaign?.id?.let {
                scratchedCampaignsData.value.contains(it)
            } ?: false

            var wasFullyScratched by remember(campaign?.id, isAlreadyScratched) {
                mutableStateOf(isAlreadyScratched)
            }

            var isPresented by remember(campaign?.id) { mutableStateOf(true) }

            LaunchedEffect(shouldShowScratchCard) {
                if (shouldShowScratchCard && !isPresented) {
                    isPresented = true
                }
            }

            if (scratchCardDetails != null && shouldShowScratchCard && isPresented) {

                LaunchedEffect(wasFullyScratched) {
                    if (wasFullyScratched && campaign?.id != null && !isAlreadyScratched) {
                        trackEvents(campaign.id, "scratched")

                        val currentScratchedCampaigns = ArrayList(scratchedCampaigns.value)
                        currentScratchedCampaigns.add(campaign.id)
                        scratchedCampaigns.emit(currentScratchedCampaigns.distinct())

                        saveScratchedCampaigns(
                            campaignIds = currentScratchedCampaigns.distinct(),
                            sharedPreferences = context.getSharedPreferences(
                                "AppStory",
                                Context.MODE_PRIVATE
                            )
                        )
                    }
                }

                val ctaUrl = scratchCardDetails.link ?: ""

                val hideScratchCard: () -> Unit = {
                    isPresented = false
                    campaign?.triggerEvent?.let { trigger ->
                        val eventName = when (trigger) {
                            is TriggerEvent.StringTrigger -> trigger.event
                            is TriggerEvent.ObjectTrigger -> trigger.event
                        }
                        _trackedEventNames.update { currentSet ->
                            currentSet.filterNot {
                                it.eventName == eventName
                            }.toSet()
                        }
                    }
                }

                CardScratch(
                    isPresented = isPresented,
                    // ✕
                    onDismiss = {
                        trackDismissed(campaign?.id)
                        hideScratchCard()
                    },
                    onConfettiTrigger = {
                        confettiTrigger++
                    },
                    wasFullyScratched = wasFullyScratched,
                    onWasFullyScratched = { wasFullyScratched = it },

                    scratchCardDetails = scratchCardDetails,
                    onCardShown = {
                        campaign?.id?.let {
                            trackEvents(it, "viewed")
                        }
                    },
                    onCtaClick = {
                        campaign?.id?.let {
                            handleNavigation(link = ctaUrl, campaignId = it, onClose = hideScratchCard)
                            trackEvents(it, "clicked")
                        }
                    }
                )
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.M)
    @Composable
    fun SpinTheWheel() {
        SdkErrorBoundary(campaignType = "STW", screen = currentScreen) {
            val campaignsData = campaigns.collectAsStateWithLifecycle()

            val campaign = campaignsData.value.firstOrNull {
                it.campaignType == "STW" && it.details is SpinTheWheelDetails
            }

            val spinTheWheelDetails = when (val details = campaign?.details) {
                is SpinTheWheelDetails -> details
                else -> null
            }

            val trackedEventsData = trackedEventNames.collectAsStateWithLifecycle()

            val shouldShowSpinWheel = remember(campaign, trackedEventsData.value.size) {
                TriggerEventMatcher.shouldShowCampaign(
                    triggerEvent = campaign?.triggerEvent,
                    campaignId = campaign?.id,
                    trackedEvents = trackedEventsData.value
                )
            }

            val dismissedWheels by _dismissedSpinWheels.collectAsStateWithLifecycle()
            val isPresented = campaign?.id?.let { it !in dismissedWheels } ?: true

            // A trigger event firing AGAIN after a dismissal re-presents the wheel. The
            // first evaluation after an Activity recreation is not that — it is the same
            // trigger being re-read — so only a false→true transition counts. Keyed on
            // a plain remember deliberately: it resets to the current value on
            // recreation, which is exactly what makes the first read a no-op.
            var wasShowing by remember(campaign?.id) { mutableStateOf(shouldShowSpinWheel) }
            LaunchedEffect(shouldShowSpinWheel) {
                if (shouldShowSpinWheel && !wasShowing) {
                    campaign?.id?.let { id -> _dismissedSpinWheels.update { it - id } }
                }
                wasShowing = shouldShowSpinWheel
            }

            // ── Spin count: hoist here so it survives recomposition and screen navigation ──
            val campaignId = campaign?.id
            if (spinTheWheelDetails != null && campaignId != null) {
                val spinCountMap by _spinCountByCampaign.collectAsStateWithLifecycle()
                val initialSpins = spinTheWheelDetails.availableSpins
                    ?: spinTheWheelDetails.content?.userInteraction?.numberSpin
                    ?: 3

                // Seed in-memory map on first encounter (also covers post-restart restore)
                if (!spinCountMap.containsKey(campaignId)) {
                    val persisted = getSpinCount(
                        campaignId = campaignId,
                        sharedPreferences = context.getSharedPreferences(
                            "appstorys_spin_counts",
                            Context.MODE_PRIVATE
                        )
                    )
                    _spinCountByCampaign.update { it + (campaignId to (persisted ?: initialSpins)) }
                }

                val spinsLeft = spinCountMap[campaignId] ?: initialSpins

                if (shouldShowSpinWheel && isPresented) {

                    LaunchedEffect(Unit) {
                        trackEvents(campaignId, "viewed")
                    }

                    val redirectUrl = spinTheWheelDetails.link ?: ""
                    val spinRuns by _spinRunByCampaign.collectAsStateWithLifecycle()

                    val hideSpinWheel: () -> Unit = {
                        _dismissedSpinWheels.update { it + campaignId }
                        campaign?.triggerEvent?.let { trigger ->
                            val eventName = when (trigger) {
                                is TriggerEvent.StringTrigger -> trigger.event
                                is TriggerEvent.ObjectTrigger -> trigger.event
                            }
                            _trackedEventNames.update { currentSet ->
                                currentSet.filterNot {
                                    it.eventName == eventName
                                }.toSet()
                            }
                        }
                    }

                    com.appversal.appstorys.ui.spinwheel.SpinTheWheel(
                        isPresented = isPresented,
                        // ✕, backdrop tap or closing the reward
                        onDismiss = {
                            trackDismissed(campaignId)
                            hideSpinWheel()
                        },
                        spinTheWheelDetails = spinTheWheelDetails,
                        spinsLeft = spinsLeft,
                        spinRun = spinRuns[campaignId],
                        onSpinStarted = { run ->
                            _spinRunByCampaign.update { it + (campaignId to run) }
                        },
                        onSpinResolved = {
                            // Marking it finished is what makes the charge idempotent: a
                            // wheel recreated after this point sees a finished run and does
                            // not pay again.
                            _spinRunByCampaign.update { runs ->
                                runs[campaignId]?.let { runs + (campaignId to it.copy(finished = true)) }
                                    ?: runs
                            }
                        },
                        onRewardDismissed = {
                            _spinRunByCampaign.update { it - campaignId }
                        },
                        onSpinUsed = {
                            val updated = (spinCountMap[campaignId] ?: initialSpins) - 1
                            val clamped = updated.coerceAtLeast(0)
                            _spinCountByCampaign.update { it + (campaignId to clamped) }
                            saveSpinCount(
                                campaignId = campaignId,
                                count = clamped,
                                sharedPreferences = context.getSharedPreferences(
                                    "appstorys_spin_counts",
                                    Context.MODE_PRIVATE
                                )
                            )
                        },
                        onCtaClick = { link ->
                            val targetLink = link?.takeIf { it.isNotEmpty() } ?: redirectUrl
                            if (targetLink.isNotEmpty()) {
                                handleNavigation(link = targetLink, campaignId = campaignId, onClose = hideSpinWheel)
                                trackEvents(campaignId, "clicked")
                            }
                        },
                        onSpinComplete = { prizeLabel, couponCode ->
                            trackEvents(
                                campaignId, "spin_completed", mapOf(
                                    "prize_label" to (prizeLabel ?: ""),
                                    "coupon_code" to (couponCode ?: "")
                                )
                            )
                        }
                    )
                }
            }
        }
    }

    @Composable
    fun Milestone(
        topPadding: Dp = 0.dp,
        bottomPadding: Dp = 0.dp,
        isWidgets: Boolean = true
    ) {
        SdkErrorBoundary(campaignType = "MIL", screen = currentScreen) {
            val campaignsData = campaigns.collectAsStateWithLifecycle()
            val disabledCampaigns = disabledCampaigns.collectAsStateWithLifecycle()

            val campaign = campaignsData.value.firstOrNull {
                it.campaignType == "MIL" && it.details is MilestoneDetails
            }

            val milestoneDetails = campaign?.details as? MilestoneDetails

            val trackedEventsData = trackedEventNames.collectAsStateWithLifecycle()

            val shouldShowMilestone = remember(campaign, trackedEventsData.value.size) {
                TriggerEventMatcher.shouldShowCampaign(
                    triggerEvent = campaign?.triggerEvent,
                    campaignId = campaign?.id,
                    trackedEvents = trackedEventsData.value
                )
            }

            val currentIndex by currentMilestoneIndex.collectAsStateWithLifecycle()
            val showMilestone by _showMilestone.collectAsStateWithLifecycle()

            // Track events and update milestone index
            LaunchedEffect(trackedEventNames.value.size, milestoneDetails) {
                milestoneDetails?.milestoneItems?.let { items ->
                    val sortedItems = items.sortedBy { it.order }

                    for ((index, item) in sortedItems.withIndex()) {
                        item.triggerEvents?.forEach { trigger ->
                            trigger.eventName?.let { eventName ->
                                if (trackedEventsData.value.any { it.eventName == eventName } && index > currentIndex) {
                                    currentMilestoneIndex.emit(index)
                                    return@LaunchedEffect
                                }
                            }
                        }
                    }
                }
            }

            if (milestoneDetails != null &&
                campaign?.id != null &&
                !disabledCampaigns.value.contains(campaign.id) &&
                shouldShowMilestone &&
                showMilestone
            ) {
                val sortedItems = milestoneDetails.milestoneItems?.sortedBy { it.order } ?: return

                if (currentIndex >= sortedItems.size) return

                val currentItem = sortedItems[currentIndex]
                val showAs = milestoneDetails.content?.showStreaksAs ?: "banner"

//            LaunchedEffect(currentIndex) {
//                campaign.id?.let {
//                    trackEvents(it, "viewed", mapOf("milestone_item" to currentItem.id!!))
//                }
//            }

                if ((showAs == "banner" || showAs == "modals") && !isWidgets) {
                    when (showAs) {
                        "banner" -> MilestoneBanner(
                            milestoneItem = currentItem,
                            styling = milestoneDetails.styling,
                            bottomPadding = bottomPadding,
                            onClose = {
                                _showMilestone.update { false }
                                campaign.id?.let { closeCampaign(it) }
                            },
                            onClick = {
//                        campaign.id?.let { campaignId ->
//                            trackEvents(campaignId, "clicked", mapOf("milestone_item" to currentItem.id!!))
//                        }
                            }
                        )

                        "modals" -> MilestoneModal(
                            milestoneItem = currentItem,
                            styling = milestoneDetails.styling,
                            bottomPadding = bottomPadding,
                            onClose = {
                                _showMilestone.update { false }
                                campaign.id?.let { closeCampaign(it) }
                            },
                            onClick = {
//                        campaign.id?.let { campaignId ->
//                            trackEvents(campaignId, "clicked", mapOf("milestone_item" to currentItem.id!!))
//                        }
                            }
                        )
                    }
                } else if (showAs == "widgets" && isWidgets) {
                    // MileStone Widgets
                    MilestoneWidgets(
                        milestoneItem = currentItem,
                        styling = milestoneDetails.styling,
                        onClick = {
//                        campaign.id?.let { campaignId ->
//                            trackEvents(campaignId, "clicked", mapOf("milestone_item" to currentItem.id!!))
//                        }
                        }
                    )
                }
            }
        }
    }

    @Composable
    fun TestUserButton(
        modifier: Modifier = Modifier,
        screenName: String? = null,
        activity: Activity? = null
    ) {
        SdkErrorBoundary(campaignType = "test_user", screen = currentScreen) {
            val TAG = "TestUserButton"

//        val activityRef = activity ?: LocalContext.current as? Activity
            val localContext = LocalContext.current
            val activityRef = activity ?: generateSequence(localContext) {
                (it as? android.content.ContextWrapper)?.baseContext
            }.filterIsInstance<Activity>().firstOrNull()

            val isScreenCaptureEnabled by _isScreenCaptureEnabled.collectAsStateWithLifecycle()

            var shouldAnalyze by remember { mutableStateOf(false) }
            var isCapturing by remember { mutableStateOf(false) }

            val snackbarHostState = remember { SnackbarHostState() }
            val coroutineScope = rememberCoroutineScope()

            LaunchedEffect(shouldAnalyze) {
                Log.i(TAG, "LaunchedEffect triggered. shouldAnalyze = $shouldAnalyze")

                if (shouldAnalyze) {
                    Log.i(TAG, "Starting screen capture flow")
                    isCapturing = true
                    Log.i(TAG, "isCapturing = true")
                    delay(500)
                    val activity = activityRef
                    Log.i(TAG, "Activity reference: $activity")
                    val rootView = activity?.window?.decorView?.rootView
                    Log.i(TAG, "Root view acquired: $rootView")
                    rootView?.let {
                        val screenToAnalyze = screenName ?: currentScreen
                        Log.i(TAG, "Screen to analyze: $screenToAnalyze")

                        Log.i(TAG, "Calling analyzeViewRoot()")
                        analyzeViewRoot(it, screenToAnalyze, activity)
                        Log.i(TAG, "analyzeViewRoot() completed")

                        coroutineScope.launch {
                            Log.i(TAG, "Showing snackbar")
                            snackbarHostState.showSnackbar("Screen captured successfully!")
                        }
                    }
                    shouldAnalyze = false
                    isCapturing = false

                    // Stories reports itself whenever it is on screen; the app never lists it.
                    val slotPositions = (widgetPositionList +
                            listOf(STORIES_SLOT).filter { it in widgetSlotFrames })
                        .filter { it.isNotEmpty() }
                        .distinct()
                    if (slotPositions.isNotEmpty()) {
                        // Snapshot on the main thread; positions never laid out are left out.
                        val identifierData = slotPositions
                            .mapNotNull { p -> widgetSlotFrames[p]?.let { p to it } }
                            .toMap()
                        coroutineScope.launch {
                            Log.i(TAG, "Calling repository.sendWidgetPositions() with $identifierData")
                            repository.sendWidgetPositions(
                                accessToken = accessToken,
                                screenName = currentScreen,
                                positionList = slotPositions,
                                identifierData = identifierData
                            )
                        }
                    }
                }
            }

            if (isScreenCaptureEnabled && !isCapturing) {
                // Popup content sizes its own window, so padding here would make the
                // window (and its touch area) cover the nav bar. Offset the window instead.
                val density = LocalDensity.current
                val fabOffset = remember(density) {
                    with(density) { IntOffset(-16.dp.roundToPx(), -86.dp.roundToPx()) }
                }
                val snackbarOffset = remember(density) {
                    with(density) { IntOffset(0, -80.dp.roundToPx()) }
                }

                Popup(
                    alignment = Alignment.BottomEnd,
                    offset = fabOffset,
                    properties = PopupProperties(
                        focusable = false,
                        dismissOnBackPress = false,
                        dismissOnClickOutside = false
                    )
                ) {
                    FloatingActionButton(
                        onClick = {
                            Log.i(TAG, "Capture button clicked")
                            shouldAnalyze = true
                            Log.i(TAG, "shouldAnalyze = true")
                        },
                        modifier = modifier,
                        containerColor = Color.White
                    ) {
                        Text(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            text = "Capture Screen"
                        )
                    }
                }
                Popup(
                    alignment = Alignment.BottomCenter,
                    offset = snackbarOffset,
                    properties = PopupProperties(
                        focusable = false,
                        dismissOnBackPress = false,
                        dismissOnClickOutside = false
                    )
                ) {
                    SnackbarHost(hostState = snackbarHostState)
                }
            }
        }
    }


    internal fun handleTooltipAction(tooltip: Tooltip, isClick: Boolean = false) {
        coroutineScope.launch {
            val campaign = campaigns.value.firstOrNull { campaign ->
                campaign.campaignType == "TTP" && campaign.details is TooltipsDetails && campaign.details.tooltips?.any { it.id == tooltip.id } == true
            }
            // A step from a screen being left (its campaign is gone): no events, like Flutter's
            // _isCampaignOnCurrentScreen. It used to send "viewed" with no campaign_id.
            if (campaign == null) {
                if (isClick) dismissTooltip()
                return@launch
            }

            val tooltipId = tooltip.id ?: return@launch

            if (!viewedTooltips.value.contains(tooltipId)) {
                trackEvents(
                    campaign?.id,
                    "viewed",
                    mapOf("tooltip_id" to tooltipId)
                )
                viewedTooltips.update { it + tooltipId }
            }

            if (isClick) {
                if (!tooltip.link.isNullOrEmpty()) {
                    trackEvents(
                        campaign?.id,
                        "clicked",
                        mapOf("tooltip_id" to tooltipId)
                    )

                    handleNavigation(tooltip.link, onClose = ::dismissTooltip)
                } else {
                    dismissTooltip()
                }
            }
        }
    }

    /** Tap outside the tooltip or back press closes the step without an event; the next step then shows. */
    internal fun dismissTooltip() {
        coroutineScope.launch {
            tooltipTargetView.emit(null)
            showcaseVisible.emit(false)
        }
    }

    /**
     * The one way every campaign opens its link, like the Flutter SDK's handleNavigation:
     * Close → [onClose]; the id of a viaAppStorys campaign → [onClose], then that campaign
     * opens; a web URL → the browser; anything else → the host's navigateToScreen.
     *
     * [onClose] defaults to hiding [campaignId] via [disabledCampaigns]; campaigns with their
     * own visibility state pass theirs. With [closeBeforeInAppLink] the campaign also closes
     * before an in-app link, so the host screen shows (CSAT, reels, stories). Callers send
     * "clicked" themselves. Returns true when [onClose] ran.
     */
    internal fun handleNavigation(
        link: String?,
        campaignId: String? = null,
        onClose: () -> Unit = { campaignId?.let(::hideCampaign) },
        closeBeforeInAppLink: Boolean = false
    ): Boolean {
        if (link.isNullOrEmpty()) return false
        if (isCloseLink(link)) {
            onClose()
            return true
        }
        if (openCampaignLink(link, onClose)) return true
        if (isValidUrl(link)) {
            openUrl(link)
            return false
        }
        if (closeBeforeInAppLink) onClose()
        handleDeepLink(link)
        return closeBeforeInAppLink
    }

    /**
     * The in-app step of [handleNavigation]: a key-value redirect ("key:{json}") reaches the
     * host as navigateToScreen(key, params), a page name or deep link as navigateToScreen(link, null).
     * The Close sentinel is never a screen name.
     */
    private fun handleDeepLink(link: String) {
        if (link.isEmpty() || isCloseLink(link)) return
        val colon = link.indexOf(':')
        if (colon > 0) {
            val params = runCatching { JSONObject(link.substring(colon + 1).trim()).toMap() }.getOrNull()
            if (params != null) {
                navigateToScreen?.invoke(link.substring(0, colon).trim(), params)
                return
            }
        }
        navigateToScreen?.invoke(link, null)
    }

    /**
     * The link a modal redirect opens, like the Flutter SDK's buildRedirectLink: Close, a key-value
     * pair as "key:{json}", else the url / value / page name. Blank fields count as missing
     * (the dashboard publishes `url: ""` for non-URL redirects).
     */
    internal fun buildRedirectLink(redirection: ModalRedirection?): String? {
        redirection ?: return null
        val type = redirection.type?.lowercase()
        return when {
            type == "close" || redirection.url.equals(CLOSE_LINK, ignoreCase = true) -> CLOSE_LINK
            type == "key-value" || type == "keyvalue" || type == "key_value" ->
                redirection.key?.takeIf { it.isNotBlank() }?.let { key ->
                    val value = redirection.value.orEmpty().trim()
                    if (value.startsWith("{")) "$key:$value"
                    else "$key:${JsonObject(mapOf(key to JsonPrimitive(value)))}"
                }
            else -> redirection.url?.takeIf { it.isNotBlank() }
                ?: redirection.value?.takeIf { it.isNotBlank() }
                ?: redirection.pageName?.takeIf { it.isNotBlank() }
        }
    }

    /** A link stored as raw JSON (banner, widgets): `toString()` would escape its quotes and print a missing link as "null". */
    private fun JsonElement?.linkText(): String = when (this) {
        null, is JsonNull -> ""
        is JsonPrimitive -> content.trim()
        else -> toString()
    }

    private fun List<WidgetImage>.turnToPair(): List<Pair<WidgetImage, WidgetImage>> {
        if (this.isEmpty()) {
            return emptyList()
        }
        val widgetImagePairs: List<Pair<WidgetImage, WidgetImage>> = this
            .sortedBy { it.order }
            .windowed(2, 2, partialWindows = false) { (first, second) ->
                first to second
            }

        return widgetImagePairs
    }

    private suspend fun checkIfInitialized(): Boolean {
        while (sdkState == AppStorysSdkState.Initializing) {
            delay(100)
        }
        return !(sdkState != AppStorysSdkState.Initialized || accessToken.isBlank())
    }

    /** Link the dashboard publishes when a CTA's "Redirect to" is set to Close, for any campaign type. */
    internal const val CLOSE_LINK = "APPSTORYS-CLOSE"

    private fun isCloseLink(link: Any?): Boolean =
        (link as? String)?.trim()?.removeSurrounding("\"")?.equals(CLOSE_LINK, ignoreCase = true) == true

    /**
     * A CTA whose link is the id of a campaign triggered "viaAppStorys" opens that campaign:
     * the tapped campaign is closed by [onClose] first, then the trigger fires. Returns false
     * for any other link, which the caller handles as before.
     */
    private fun openCampaignLink(link: Any?, onClose: () -> Unit): Boolean {
        val id = (link as? String)?.trim()?.removeSurrounding("\"")?.takeIf { it.isNotEmpty() }
            ?: return false
        val isTarget = campaigns.value.any {
            it.id == id && (it.triggerEvent as? TriggerEvent.StringTrigger)?.event == "viaAppStorys"
        }
        if (!isTarget) return false
        onClose()
        viaAppStorys(event = "viaAppStorys$id")
        return true
    }

    /**
     * The user closed a campaign by its ✕ or by tapping outside it. A CTA whose redirect is
     * Close is a click, not a dismiss: it sends "clicked" and only hides the campaign.
     */
    internal fun trackDismissed(campaignId: String?, metadata: Map<String, Any>? = null) {
        campaignId?.let { trackEvents(it, "dismissed", metadata) }
    }

    /** Hides a campaign gated on [disabledCampaigns] (banner, widgets, floater) until the next screen entry. */
    private fun hideCampaign(campaignId: String) {
        disabledCampaigns.update { it + campaignId }
    }

    /** ✕ on a campaign gated on [disabledCampaigns]. */
    private fun closeCampaign(campaignId: String) {
        trackDismissed(campaignId)
        hideCampaign(campaignId)
    }

    private fun isValidUrl(url: String?): Boolean {
        return !url.isNullOrEmpty() && Patterns.WEB_URL.matcher(url).matches()
    }

    private fun openUrl(url: String) {
        try {
            // Patterns.WEB_URL also accepts a bare "www.example.com"; without a scheme no app
            // can handle the VIEW intent (ActivityNotFoundException), so default to https,
            // like the Flutter SDK's isWebLink.
            val target = url.trim().let { if (it.contains("://")) it else "https://$it" }
            val intent = Intent(Intent.ACTION_VIEW, target.toUri())
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.i("Click", "Link has $e")
        }
    }

    @JvmStatic
            /**
             * Turns SDK error/state reporting on or off. Reporting is on by default and is entirely
             * observational — disabling it changes nothing about how campaigns are fetched or rendered.
             */
    fun setErrorReportingEnabled(enabled: Boolean) {
        SdkErrorTracker.setEnabled(enabled)
    }

    /** Version of the AppStorys SDK, also stamped on every error report. */
    fun sdkVersion(): String = SdkErrorTracker.SDK_VERSION

    fun getInstance() = this
}