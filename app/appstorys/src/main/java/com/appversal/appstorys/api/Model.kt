package com.appversal.appstorys.api

import androidx.annotation.Keep
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable
sealed class CampaignDetails

@Keep
@Serializable
data class ValidateAccountRequest(
    // v2 only — v3 identifies the account from the X-Api-Key header.
//    val app_id: String?,
//    val account_id: String?,
    val user_id: String?,
    val attributes: Map<String, JsonElement>? = null
)

@Keep
@Serializable
data class ReconcileUserRequest(
    val anonymous_user_id: String,
    val identified_user_id: String
)

@Keep
@Serializable
data class CampaignVariant(
    val id: String,
    val v_id: String
)

// NOTIFICATIONS DISABLED: request body for subscribe-fcm / unsubscribe-fcm, uncomment to re-enable.
// @Keep
// @Serializable
// data class FcmSubscriptionRequest(
//     val user_id: String,
//     val device_push_token: String? = null
// )

@Keep
@Serializable
data class VariantCampaignDetails(
    val variants: JsonObject
) : CampaignDetails()

@Keep
@Serializable
data class EligibleCampaignsResponse(
    val eligibleCampaignList: List<String>?,
    val userId: String,
    val variants: List<CampaignVariant>? = null,
    val personalization_data: Map<String, String>? = null,
    val test_user: Boolean? = null,
    val screen_capture_enabled: Boolean? = null
)

@Keep
@Serializable
data class IdentifyPositionsRequest(
    val screen_name: String?,
    val position_list: List<String>?,
    // position -> where that widget slot sits on the captured screenshot
    val identifier_data: Map<String, WidgetSlotFrame>? = null
)

/** `y` = top of the slot in window px on the identify-elements screenshot; screen size for scaling. */
@Keep
@Serializable
data class WidgetSlotFrame(
    val y: Int,
    val screenWidth: Int,
    val screenHeight: Int,
    val nav_bar_height: Int
)

@Keep
@Serializable
data class ValidateAccountResponse(
    val access_token: String?
)

@Keep
@Serializable
data class WebSocketConnectionResponse(
    val ws: WebSocketConfig,
    val userID: String,
    val screen_capture_enabled: Boolean?,
)

@Keep
@Serializable
data class WebSocketConfig(
    val expires: Int,
    val sessionID: String,
    val token: String,
    val url: String,
)

@Keep
@Serializable
data class TrackUserWebSocketRequest(
    val user_id: String,
    val screenName: String? = null,
    val silentUpdate: Boolean? = null,
)

@Keep
@Serializable
data class UpdateUserPropertiesRequest(
    val user_id: String,
    val attributes: Map<String, JsonElement>
)

@Keep
@Serializable(with = CampaignResponseDeserializer::class)
data class CampaignResponse(
    val userId: String?,
    @SerialName("message_id") val messageId: String?,
    val campaigns: List<Campaign>?
)

@Keep
@Serializable(with = CampaignDeserializer::class)
data class Campaign(
    val id: String?,
    @SerialName("campaign_type") val campaignType: String?,
    val details: CampaignDetails?,
    val position: String?,
    val screen: String?,
    @SerialName("trigger_event") val triggerEvent: TriggerEvent?,
    val priority: Int = Int.MAX_VALUE
)

@Keep
@Serializable
data class ReelStatusRequest(
    val user_id: String?,
    val action: String?,
    val reel: String?
)

@Keep
@Serializable
data class StoriesDetails(
    val groups: List<StoryGroup>?
) : CampaignDetails()

@Keep
@Serializable
data class StoryGroup(
    val id: String?,
    val name: String?,
    val thumbnail: String?,
    val ringColor: String?,
    val nameColor: String?,
    val order: Int?,
    val slides: List<StorySlide>?,
    val styling: StoryGroupStyling?
)

@Keep
@Serializable
data class StoryGroupStyling(
    // Global viewer controls styling
    val cornerRadius: CornerRadius?,
    val crossButton: StoryButtonConfig?,
    val name: StoryNameConfig?,
    val ringWidth: Int?,
    val share: StoryButtonConfig?,
    val size: Int?,
    val slideShowTime: Int?,
    val soundToggle: StorySoundToggleConfig?,

    // Per-state thumbnail styling
    val ringAndImageSpace: Int?,
    val storyGroupNotViewed: StoryGroupState?,
    val storyGroupViewed: StoryGroupState?
)

@Keep
@Serializable
data class StoryGroupState(
    val ringColor: String?,
    val fontColor: String?,
    val fontSize: Int?,
    val fontDecoration: List<String>?
)

@Keep
@Serializable
data class StoryButtonConfig(
    val colors: StoryButtonColors?,    // Legacy field (plural)
    val color: StoryButtonColors?,     // New backend format (singular)
    val margin: StoryButtonMargin?,
    val image: String? = null,         // New backend format for button image
    val enabled: Boolean? = null,      // Whether button is enabled
    val selectedStyle: String? = null, // Style identifier (e.g., "cross4", "share4")
    val size: Int? = null              // Button size
)

@Keep
@Serializable
data class StoryButtonColors(
    val cross: String?,
    val fill: String?,
    val stroke: String?
)

@Keep
@Serializable
data class StoryButtonMargin(
    val right: Int?,
    val top: Int?
)

@Keep
@Serializable
data class StoryNameConfig(
    val font: String?,
    val size: Int?,
    val fontDecoration: List<String>? = null
)

@Keep
@Serializable
data class StorySoundToggleConfig(
    val mute: StoryButtonConfig?,
    val unmute: StoryButtonConfig?,
    val defaultSound: String? = null,  // Default sound state: "yes" or "no"
    val enabled: Boolean? = null       // Whether sound toggle is enabled
)

@Keep
@Serializable
data class StorySlide(
    val id: String?,
    val parent: String?,
    val image: String?,                                 // Background image URL (flat/legacy + studio background)
    val video: String?,                                 // Background video URL (flat/legacy + studio background)
    val link: String?,
    @SerialName("button_text") val buttonText: String?,
    val order: Int?,
    val styling: StorySlideStyling?,

    // ---- Studio editor (new) ----
    val content: StorySlideContent? = null,             // Foreground media/text/ctas/elements arrays
    val interactions: List<StoryInteraction>? = null    // Interactive widgets (poll, quiz, etc.)
)

@Keep
@Serializable
data class StorySlideStyling(
    // Legacy fields (for backward compatibility)
    val borderWidth: Int?,
    val ctaAlignment: String?,
    val ctaBackground: StoryCtaBackground?,
    val ctaHeight: Int?,
    val ctaMargins: StoryCtaMargins?,
    val ctaText: StoryCtaText?,

    // New nested CTA structure from backend (single-CTA flat path)
    val cta: StoryCtaConfig? = null,

    // ---- Studio editor (new) ----
    val editorSource: String? = null,                   // "studio" when slide is built in the new editor
    val background: StorySlideBackground? = null,      // Solid / gradient + background media metadata
    val text: List<StoryTextStyling>? = null,          // Per-text styling (matched by id with content.text[].id)
    val ctas: List<StoryContentCtaStyling>? = null,    // Per-cta styling (matched by id with content.ctas[].id)
    val image: List<StoryContentImageStyling>? = null, // Per-image styling (matched by id with content.image[].id)
    val video: List<StoryContentVideoStyling>? = null, // Per-video styling (matched by id with content.video[].id)
    val lottie: List<StoryContentLottieStyling>? = null, // Per-lottie styling (matched by id with content.lottie[].id)
    val elements: List<StoryContentElementStyling>? = null // Per-element styling (matched by id with content.elements[].id)
)

// =====================================================================
// Slide content (studio editor) — foreground items rendered over the
// background in a 1080x2160 canva-space (mapped to screen via scaling)
// =====================================================================

@Keep
@Serializable
data class StorySlideContent(
    val canva: StoryCanva? = null,
    val image: List<StoryContentImage>? = null,
    val video: List<StoryContentVideo>? = null,
    val lottie: List<StoryContentLottie>? = null,
    val text: List<StoryContentText>? = null,
    val ctas: List<StoryContentCta>? = null,
    val elements: List<StoryContentElement>? = null
)

@Keep
@Serializable
data class StoryCanva(
    val device: String? = null,
    val width: Float? = null,
    val height: Float? = null,
    val x: Float? = null,
    val y: Float? = null
)

@Keep
@Serializable
data class StoryPosition(
    val x: Float? = null,
    val y: Float? = null
)

@Keep
@Serializable
data class StorySize(
    val width: Float? = null,
    val height: Float? = null
)

@Keep
@Serializable
data class StoryAnimation(
    val type: String? = null,
    val direction: String? = null
)

@Keep
@Serializable
data class StoryFlip(
    val horizontal: Boolean? = null,
    val vertical: Boolean? = null
)

// -------- Background (slide-level) --------

@Keep
@Serializable
data class StorySlideBackground(
    val color: StoryBackgroundColor? = null,
    val media: StoryBackgroundMedia? = null
)

@Keep
@Serializable
data class StoryBackgroundColor(
    val type: String? = null,           // "solid" | "gradient"
    val solid: String? = null,
    val opacity: Float? = null,
    val gradient: StoryGradient? = null
)

@Keep
@Serializable
data class StoryGradient(
    val direction: String? = null,      // "top" | "bottom" | "left" | "right" | "tl" | "tr" | "bl" | "br"
    val from: String? = null,
    val to: String? = null,
    val stops: List<StoryGradientStop>? = null
)

@Keep
@Serializable
data class StoryGradientStop(
    val id: String? = null,
    val color: String? = null,
    val offset: Float? = null,
    val opacity: Float? = null
)

@Keep
@Serializable
data class StoryBackgroundMedia(
    val type: String? = null,           // "image" | "video"
    val sizing: String? = null,         // "fill" | "fit"
    val position: String? = null,       // "top-center" | "center" | "bottom-center" | ...
    val duration: Long? = null
)

// -------- Foreground IMAGE --------

@Keep
@Serializable
data class StoryContentImage(
    val id: String? = null,
    val link: String? = null,
    val position: StoryPosition? = null,
    val width: Float? = null,
    val height: Float? = null,
    val z: Int? = null,
    val duration: JsonElement? = null
)

@Keep
@Serializable
data class StoryContentImageStyling(
    val id: String? = null,
    val opacity: Float? = null,
    val rotation: Float? = null,
    val cornerRadius: Float? = null,
    val flip: StoryFlip? = null,
    val animation: StoryAnimation? = null,
    val duration: JsonElement? = null,
    // Studio "how should this media fill its box" key. The editor has shipped it
    // under three different names over time, so all three are accepted:
    //   "fit" / "contain" → letterbox inside the box
    //   anything else (incl. absent) → crop-fill, the historical default
    val objectFit: String? = null,
    val sizing: String? = null,
    val fit: String? = null
)

// -------- Foreground VIDEO --------

@Keep
@Serializable
data class StoryContentVideo(
    val id: String? = null,
    val link: String? = null
)

@Keep
@Serializable
data class StoryContentVideoStyling(
    val id: String? = null,
    val position: StoryPosition? = null,
    val width: Float? = null,
    val height: Float? = null,
    val z: Int? = null,
    val opacity: Float? = null,
    val rotation: Float? = null,
    val cornerRadius: Float? = null,
    val loop: Boolean? = null,
    val muted: Boolean? = null,
    val flip: StoryFlip? = null,
    val animation: StoryAnimation? = null,
    val duration: JsonElement? = null,
    // Studio fit key — same three aliases as StoryContentImageStyling.
    //   "fill" / "cover" → crop-fill
    //   "fit" / "contain" (or absent) → letterbox, the historical default
    val objectFit: String? = null,
    val sizing: String? = null,
    val fit: String? = null
)

// -------- Foreground LOTTIE --------
// Studio emits lottie exactly like video: a `content.lottie[]` array of
// { id, link } paired with a `styling.lottie[]` array matched by id.

@Keep
@Serializable
data class StoryContentLottie(
    val id: String? = null,
    val link: String? = null
)

@Keep
@Serializable
data class StoryContentLottieStyling(
    val id: String? = null,
    val position: StoryPosition? = null,
    val width: Float? = null,
    val height: Float? = null,
    val z: Int? = null,
    val opacity: Float? = null,
    val rotation: Float? = null,
    val cornerRadius: Float? = null,
    val loop: Boolean? = null,
    val flip: StoryFlip? = null,
    val animation: StoryAnimation? = null,
    val duration: JsonElement? = null,
    // Studio fit key — same three aliases as StoryContentImageStyling.
    val objectFit: String? = null,
    val sizing: String? = null,
    val fit: String? = null
)

// -------- Foreground TEXT --------

@Keep
@Serializable
data class StoryContentText(
    val id: String? = null,
    val text: String? = null
)

@Keep
@Serializable
data class StoryContentTextFont(
    val fontFamily: String? = null,
    val fontSize: Float? = null,
    val fontWeight: Int? = null,
    val fontDecoration: List<String>? = null
)

@Keep
@Serializable
data class StoryContentTextAlignment(
    val horizontalAlignment: String? = null,   // "left" | "center" | "right"
    val verticalAlignment: String? = null      // "top" | "middle" | "bottom"
)

@Keep
@Serializable
data class StoryTextStyling(
    val id: String? = null,
    val color: JsonElement? = null,
    val font: StoryContentTextFont? = null,
    val alignment: StoryContentTextAlignment? = null,
    val position: StoryPosition? = null,
    val size: StorySize? = null,
    val rotation: Float? = null,
    val flip: StoryFlip? = null,
    val opacity: Float? = null,
    val letterSpacing: Float? = null,
    val lineHeight: Float? = null,
    val z: Int? = null,
    val animation: StoryAnimation? = null,
    val duration: JsonElement? = null
)

// -------- Foreground CTA (studio array form, distinct from legacy single-cta path) --------

@Keep
@Serializable
data class StoryContentCta(
    val id: String? = null,
    val type: String? = null,                // "swipe_up" | "image" | "pill" | "rectangle" | ...
    val text: String? = null,
    val redirectUrl: String? = null,
    val imageUrl: String? = null,
    val svg: String? = null,
    val url: String? = null
)

@Keep
@Serializable
data class StoryContentCtaStyling(
    val id: String? = null,
    val position: StoryPosition? = null,
    val size: StorySize? = null,
    val width: Float? = null,
    val height: Float? = null,
    val background: JsonElement? = null,   // hex string (legacy) or {color, opacity} object
    val textColor: JsonElement? = null,    // hex string (legacy) or {color, opacity} object
    val borderColor: JsonElement? = null,  // hex string (legacy) or {color, opacity} object
    val borderWidth: Float? = null,
    val borderRadius: Float? = null,
    val pillBorderRadius: Float? = null,
    val fontSize: Float? = null,        // legacy flat field — kept for backward compatibility
    val font: StoryContentTextFont? = null, // new nested font object (fontFamily, fontSize, fontWeight, fontDecoration)
    val opacity: Float? = null,
    val rotation: Float? = null,
    val transparent: Boolean? = null,
    val arrowAnimation: Boolean? = null,
    val arrowColor: JsonElement? = null,   // hex string (legacy) or {color, opacity} object
    val arrowSize: Float? = null,
    val ctaAnimation: String? = null,
    val animation: StoryAnimation? = null,
    val duration: JsonElement? = null,     // { start, end } seconds into the slide, or null
    val pillH: Float? = null,
    val z: Int? = null
)

// -------- Foreground ELEMENTS (shapes, stickers, frames) --------

@Keep
@Serializable
data class StoryContentElement(
    val id: String? = null,
    val type: String? = null,            // "shape" | "sticker" | "frame"
    val url: String? = null,             // SVG url (fallback render)
    val image: String? = null,           // Sticker image url
    val svgPath: String? = null,         // Shape path
    val styleType: String? = null,       // "filled" | "outline"
    val fill: JsonElement? = null,       // hex string (legacy) or {color, opacity} object
    val stroke: JsonElement? = null,     // hex string (legacy) or {color, opacity} object
    val strokeWidth: Float? = null,
    val frameStyle: String? = null,      // "classic" | "rounded" | ...
    val shadowBlur: Float? = null,
    val shadowColor: JsonElement? = null,  // hex string (legacy) or {color, opacity} object
    val shadowOffsetX: Float? = null,
    val shadowOffsetY: Float? = null,
    val shadowOpacity: Float? = null,
    val cornerRadius: Float? = null,
    val label: String? = null,
    val source: String? = null,
    val position: StoryPosition? = null,
    val size: StorySize? = null,
    val rotation: Float? = null
)

@Keep
@Serializable
data class StoryContentElementStyling(
    val id: String? = null,
    val position: StoryPosition? = null,
    val size: StorySize? = null,
    val color: JsonElement? = null,        // hex string (legacy) or {color, opacity} object
    val strokeColor: JsonElement? = null,  // hex string (legacy) or {color, opacity} object
    val strokeWidth: Float? = null,
    val cornerRadius: Float? = null,
    val opacity: Float? = null,
    val rotation: Float? = null,
    val flip: String? = null,
    val animation: StoryAnimation? = null,
    val duration: JsonElement? = null,     // { start, end } seconds into the slide, or null
    val z: Int? = null
)

// =====================================================================
// Interactive widgets — poll, quiz, media-quiz, rating, reaction,
// countdown, promo, input. Config + styling are interaction-specific
// so we use JsonObject for forward compatibility.
// =====================================================================

@Keep
@Serializable
data class StoryInteraction(
    val id: String? = null,
    @SerialName("interaction_type") val interactionType: String? = null,  // "POLL" | "QUIZ" | "MEDIA_QUIZ" | "RATING" | "REACTION" | "COUNTDOWN" | "PROMO" | "INPUT"
    val isActive: Boolean? = null,
    val order: Int? = null,
    val config: JsonObject? = null,
    val styling: JsonObject? = null,
    // Live aggregate results for this sticker, e.g.
    //   { "percentages": { "option1": 60, "option2": 40 }, "total_votes": 5 }
    // Consumed by POLL (bar widths / "60%" labels) and REACTION (bubble counts).
    // Absent/empty → the renderers fall back to a proportional placeholder split.
    val analytics: JsonObject? = null
)

@Keep
@Serializable
data class StoryCtaConfig(
    val container: StoryCtaContainer?,
    val cornerRadius: StoryCtaCornerRadius?,
    val margin: StoryCtaMargins?,
    val text: StoryCtaTextConfig?
)

@Keep
@Serializable
data class StoryCtaContainer(
    val alignment: String?,
    val backgroundColor: String?,
    val borderColor: String?,
    val borderWidth: Int?,
    val ctaFullWidth: Boolean?,
    val ctaWidth: Int?,
    val height: Int?
)

@Keep
@Serializable
data class StoryCtaCornerRadius(
    val topLeft: Int?,
    val topRight: Int?,
    val bottomLeft: Int?,
    val bottomRight: Int?
)

@Keep
@Serializable
data class StoryCtaTextConfig(
    val color: String?,
    val fontDecoration: List<String>?,
    val fontFamily: String?,
    val fontSize: Int?
)

@Keep
@Serializable
data class StoryCtaBackground(
    val backgroundColor: String?,
    val borderColor: String?
)

@Keep
@Serializable
data class StoryCtaMargins(
    val bottom: Int?,
    val left: Int?,
    val right: Int?,
    val top: Int?
)

@Keep
@Serializable
data class StoryCtaText(
    val fontColor: String?,
    val fontSize: Int?
)

@Keep
@Serializable
data class BannerDetails(
    val id: String?,
    val image: String?,
    val width: Int?,
    val height: Int?,
    val link: JsonElement?,
    val styling: BannerStyling?,
    val lottie_data: String?,
    val crossButtonImage: String? // Banner image
) : CampaignDetails()

@Keep
@Serializable
data class BannerStyling(
    val enableCloseButton: Boolean?,
    val marginLeft: Int?,
    val marginRight: Int?,
    val marginBottom: Int?,
    val topLeftRadius: String?,
    val topRightRadius: String?,
    val bottomLeftRadius: String?,
    val bottomRightRadius: String?,
    val crossButton: BannerStyleConfig?,
)

@Keep
@Serializable
data class BannerStyleConfig(
    val colors: BannerColors?,      // Legacy field (plural)
    val color: BannerColors?,       // New backend format (singular)
    val size: Int?,
    val margin: BannerMargin?,
    val enabled: Boolean? = null,
    val image: String? = null,      // New backend format for cross button image
    val option: String? = null,
    val selectedStyle: String? = null
)

@Keep
@Serializable
data class BannerColors(
    val cross: String?,
    val fill: String?,
    val stroke: String?
)

@Keep
@Serializable
data class BannerMargin(
    val top: Int?,
    val right: Int?,
    val bottom: Int?,
    val left: Int?
)

@Keep
@Serializable
data class WidgetDetails(
    val id: String?,
    val type: String?,
    val width: Int?,
    val height: Int?,
    @SerialName("widget_images") val widgetImages: List<WidgetImage>?,
    val campaign: String?,
    val screen: String?,
    val styling: WidgetStyling?
) : CampaignDetails()

@Keep
@Serializable
data class WidgetStyling(
    val topMargin: Int?,
    val leftMargin: Int?,
    val rightMargin: Int?,
    val bottomMargin: Int?,
    val topLeftRadius: Int?,
    val topRightRadius: Int?,
    val bottomLeftRadius: Int?,
    val bottomRightRadius: Int?,
    val soundToggle: SoundToggle? = null,
)

@Keep
@Serializable
data class WidgetImage(
    val id: String?,
    val image: String?,
    val link: JsonElement?,
    val order: Int?,
    val lottie_data: String?,
)

@Keep
@Serializable
data class FloaterDetails(
    val id: String?,
    val image: String?,
    val width: Int?,
    val height: Int?,
    val link: String?,
    val position: String?,
    val campaign: String?,
    val styling: FloaterStyling?,
    val lottie_data: String?,
) : CampaignDetails()

@Keep
@Serializable
data class FloaterStyling(
    val topLeftRadius: String?,
    val topRightRadius: String?,
    val bottomLeftRadius: String?,
    val bottomRightRadius: String?,
    val marginBottom: String?,
    val marginLeft: String?,
    val marginRight: String?
)

@Keep
@Serializable
data class CSATDetails(
    val id: String?,
    val title: String?,
    val height: Int?,
    val width: Int?,
    val styling: CSATStyling?,
    val thankyouImage: String?,
    val thankyouText: String?,
    val thankyouDescription: String?,
    val highStarText: String?,
    val lowStarText: String?,
    @SerialName("description_text") val descriptionText: String?,
    @SerialName("feedback_option") val feedbackOption: FeedbackOption?,
    val campaign: String?,
    val link: String?
) : CampaignDetails()

@Keep
@Serializable
data class FeedbackOption(
    val option1: String?,
    val option2: String?,
    val option3: String?,
    val option4: String?,
    val option5: String?,
    val option6: String?,
    val option7: String?,
    val option8: String?,
    val option9: String?,
    val option10: String?,
) {
    fun toList(): List<String> = listOf(
        option1 ?: "",
        option2 ?: "",
        option3 ?: "",
        option4 ?: "",
        option5 ?: "",
        option6 ?: "",
        option7 ?: "",
        option8 ?: "",
        option9 ?: "",
        option10 ?: "",
    ).filter { it.isNotBlank() }
}

@Keep
@Serializable
data class CSATStyling(

    val fontSize: Int? = null,
    val appearance: CsatAppearance?,
    val csatCrossButton: BannerStyleConfig? = null,
    @SerialName("crossButton")
    val crossButton: BannerStyleConfig? = null,
    val feedbackPage: CsatFeedbackPage?,
    val initialFeedback: CsatInitialFeedback?,
    val rating: CsatRating?,
    val thankyouPage: CsatThankyouPage?
)

@Keep
@Serializable
data class CsatEmojiConfig(
    val selected: CsatEmojiState?,
    val unselected: CsatEmojiState?,
    val values: List<String>?
)

@Keep
@Serializable
data class CsatEmojiState(
    val stylingContainer: CsatStylingContainer?
)

@Keep
@Serializable
data class CsatStylingContainer(
    val border: String?,
    val borderWidth: Int?,
    val fill: String?
)

@Keep
@Serializable
data class CsatNumberConfig(
    val high: CsatNumberState?,
    val low: CsatNumberState?,
    val unselected: CsatNumberState?,
    val stylingNumber: CsatNumberTextStyle?
)

@Keep
@Serializable
data class CsatNumberState(
    val stylingContainer: CsatStylingContainer?,
    val stylingNumber: CsatNumberTextStyle?
)

@Keep
@Serializable
data class CsatNumberTextStyle(
    val text: String?,
    val textSize: Int?
)

@Keep
@Serializable
data class CsatAppearance(
    val backgroundColor: String?,
    val borderRadius: Int?,
    val displayDelay: JsonElement?,
    val margin: Margin?,
    val padding: Margin?
)

@Keep
@Serializable
data class CsatFeedbackPage(
    val additionalComments: CsatAdditionalComments?,
    val options: CsatOptions?,
    val submitButton: CsatButton?
)

@Keep
@Serializable
data class CsatAdditionalComments(
    val borderWidth: Int?,
    val colors: CsatColors?,
    val enabled: Boolean?,
    val placeholder: String? = null,
    val textStyle: CsatTextStyle?
)

@Keep
@Serializable
data class CsatOptions(
    val nonSelectedOptions: CsatOptionStyle?,
    val selectedOptions: CsatOptionStyle?,
    val cornerRadius: CornerRadius? = null,
    val margin: Margin? = null,
    val optionsHeight: Int? = null,
    val optionsSpacing: Int? = null
)

@Keep
@Serializable
data class CsatOptionStyle(
    val borderWidth: Double?,
    val colors: CsatColors?,
    val textStyle: CsatTextStyle?
)

@Keep
@Serializable
data class CsatButton(
    val colors: CsatColors? = null,
    val containerRadius: CornerRadius? = null,
    val containerStyle: CsatContainerStyle? = null,
    val fullWidth: Boolean? = null,
    val margin: Margin? = null,
    val padding: Margin? = null,
    val text: String? = null,
    val textStyle: CsatTextStyle? = null,
    // Nested cta structure from JSON
    val cta: CsatCtaConfig? = null,
    val enabled: Boolean? = null
)

@Keep
@Serializable
data class CsatCtaConfig(
    val container: CsatCtaContainer?,
    val cornerRadius: CornerRadius?,
    val margin: Margin?,
    val text: CsatCtaText?
)

@Keep
@Serializable
data class CsatCtaContainer(
    val alignment: String?,
    val backgroundColor: String?,
    val borderColor: String?,
    val borderWidth: Int?,
    val ctaFullWidth: Boolean?,
    val ctaWidth: Int?,
    val height: Int?
)

@Keep
@Serializable
data class CsatCtaText(
    val color: String?,
    val fontDecoration: List<String>?,
    val fontFamily: String?,
    val fontSize: Int?
)

@Keep
@Serializable
data class CsatContainerStyle(
    val alignment: String?,
    val borderWidth: Int?,
    val height: Int?,
    val width: Int?
)

@Keep
@Serializable
data class CsatInitialFeedback(
    val subtitle: CsatTextElement?,
    val title: CsatTextElement?
)

@Keep
@Serializable
data class CsatTextElement(
    val alignment: String? = null,
    val color: String? = null,
    val margin: Margin? = null,
    val textStyle: CsatTextStyle? = null
)

@Keep
@Serializable
data class CsatRating(
    val displayText: String? = null,
    val high: CsatRatingStyle? = null,
    val spacing: Int?,
    val cornerRadius: CornerRadius?,
    val low: CsatRatingStyle? = null,
    val unselected: CsatRatingStyle? = null,
    // Nested star structure from JSON
    val alignment: String? = null,
    val ratingType: String? = null,
    val star: CsatStarConfig? = null,
    val emoji: CsatEmojiConfig? = null,
    val number: CsatNumberConfig? = null,
    val highRatingSubtitle: String? = null,
    val highRatingTitle: String? = null,
    val lowRatingSubtitle: String? = null,
    val lowRatingTitle: String? = null
)

@Keep
@Serializable
data class CsatStarConfig(
    val high: CsatStarStyle?,
    val low: CsatStarStyle?,
    val unselected: CsatStarStyle?
)

@Keep
@Serializable
data class CsatStarStyle(
    val stylingContainer: CsatStylingStar?,
    val stylingStar: CsatStylingStar?
)

@Keep
@Serializable
data class CsatStylingStar(
    val background: String?,
    val border: String?,
    val borderWidth: Int?
)

@Keep
@Serializable
data class CsatRatingStyle(
    val background: String?,
    val border: String?,
    val borderWidth: Int?,
    val highRatingTitle: String?,
    val lowRatingTitle: String?,
    val highRatingSubtitle: String?,
    val lowRatingSubtitle: String?
)

@Keep
@Serializable
data class CsatThankyouPage(
    val doneButton: CsatButton?,
    val imageStyle: CsatImageStyle?,
    val subtitle: CsatTextElement?,
    val title: CsatTextElement?
)

@Keep
@Serializable
data class CsatImageStyle(
    val width: Int?,
    val height: Int?,
    val margin: Margin?,
    val padding: Margin?
)

@Keep
@Serializable
data class CsatColors(
    val background: String?,
    val border: String?,
    val text: String?
)

@Keep
@Serializable
data class CsatTextStyle(
    val alignment: String? = null,
    val font: String? = null,
    val size: Int? = null,
    // Additional fields from JSON structure
    val color: String? = null,
    val fontFamily: String? = null,
    val fontSize: Int? = null,
    val textAlign: String? = null,
    val fontDecoration: List<String>? = null
)

@Keep
@Serializable
data class Margin(
    val top: Int?,
    val bottom: Int?,
    val left: Int?,
    val right: Int?
)

@Keep
@Serializable
data class Dimensions(
    val height: Int?,
    val width: Int?
)

@Keep
@Serializable
data class CsatFeedbackPostRequest(
    val csat: String?,
    val user_id: String?,
    val rating: Int?,
    val feedback_option: String? = null,
    val additional_comments: String = ""
)

@Keep
@Serializable
data class ReelsDetails(
    val id: String?,
    val reels: List<Reel>?,
    val styling: ReelStyling?
) : CampaignDetails()

@Keep
@Serializable
data class Reel(
    val id: String?,
    @SerialName("button_text") val buttonText: String?,
    val order: Int?,
    @SerialName("description_text") val descriptionText: String?,
    val video: String?,
    val likes: Int?,
    val thumbnail: String?,
    val link: String?
)

@Keep
@Serializable
data class ReelStyling(
    val ctaBoxColor: String?,
    val cornerRadius: String?,
    val ctaTextColor: String?,
    val thumbnailWidth: String?,
    val likeButtonColor: String?,
    val thumbnailHeight: String?,
    val descriptionTextColor: String?
)

@Keep
@Serializable
data class TooltipsDetails(
    @SerialName("_id") val id: String?,
    val campaign: String?,
    val name: String?,
    val tooltips: List<Tooltip>?,
    @SerialName("created_at") val createdAt: String?
) : CampaignDetails()

@Keep
@Serializable
data class Tooltip(
    val type: String?,
    val url: String?,
    val link: String?,
    val enableBackdrop: Boolean?,
    val target: String?,
    val order: Int?,
    @SerialName("_id") val id: String?,
    val titleText: String?,
    val subtitleText: String?,
    val ctaText: String?,
    val styling: TooltipStyling?,
    // Per-step audio uploaded on the dashboard. Defaulted so payloads without it still decode.
    val audioConfig: TooltipAudioConfig? = null
)

@Keep
@Serializable
data class TooltipAudioConfig(
    val link: String? = null
)

@Keep
@Serializable
data class TooltipStyling(
    val appearance: TooltipAppearance?,
    val cta: TooltipCta?,
    val subTitle: TooltipText?,
    val title: TooltipText?
)

@Keep
@Serializable
data class TooltipCta(
    val borderRadius: CornerRadius? = null,
    val cornerRadius: CornerRadius? = null,
    val container: TooltipCtaContainer? = null,
    val margin: TooltipCtaMargin? = null,
    val text: TooltipCtaText? = null
)

@Keep
@Serializable
data class TooltipCtaContainer(
    val alignment: String? = null,
    val backgroundColor: String? = null,
    val borderColor: String? = null,
    @Serializable(with = NullableIntSerializer::class)
    val borderWidth: Int? = null,
    val ctaFullWidth: Boolean? = null,
    @Serializable(with = NullableIntSerializer::class)
    val ctaWidth: Int? = null,
    @Serializable(with = NullableIntSerializer::class)
    val height: Int? = null
)

@Keep
@Serializable
data class TooltipCtaMargin(
    val bottom: Int? = null,
    val left: Int? = null,
    val right: Int? = null,
    val top: Int? = null
)

@Keep
@Serializable
data class TooltipCtaText(
    val color: String? = null,
    val fontSize: Int? = null,
    val fontFamily: String? = null,
    val fontDecoration: List<String>? = null
)

@Keep
@Serializable
data class TooltipText(
    val color: String?,
    val fontSize: Int?,
    val textAlign: String?,
    val margin: Margin?,
    val fontFamily: String?,
    val fontDecoration: List<String>?
)

@Keep
@Serializable
data class TooltipAppearance(
    val arrowStyle: TooltipArrow?,
    val backdropOpacity: Int?,
    val colors: TooltipColors?,
    val cornerRadius: CornerRadius?,
    val highlight: TooltipHighlight?,
    val imageDimensions: TooltipImageDimensions?,
    val padding: Margin?,
    val width: Int?
)

@Keep
@Serializable
data class TooltipArrow(
    val height: Int?,
    val width: Int?
)

@Keep
@Serializable
data class TooltipColors(
    val arrow: String?,
    val backdrop: String?,
    val tooltip: String?
)

@Keep
@Serializable
data class TooltipHighlight(
    val padding: Int?,
    val radius: Int?
)

@Keep
@Serializable
data class TooltipImageDimensions(
    val height: Int?,
    val width: Int?
)

@Keep
@Serializable
data class PipDetails(
    val id: String?,
    val position: String?,
    val small_video: String?,
    val large_video: String?,
    val height: Int?,
    val width: Int?,
    val styling: PipStyling?,
    val link: String?,
    val campaign: String?,
    val button_text: String?,

    val crossButtonImage: String?,
    val muteImage: String?,
    val unmuteImage: String?,
    val maximiseImage: String?,
    val minimiseImage: String?,

    ) : CampaignDetails()

@Keep
@Serializable
data class PipStyling(
    val ctaWidth: String?,
    val fontSize: String?,
    val ctaHeight: String?,
    val isMovable: Boolean?,
    val marginTop: String?,
    val fontFamily: String?,
    val marginLeft: String?,
    val marginRight: String?,
    val cornerRadius: String?,
    val ctaFullWidth: Boolean?,
    val marginBottom: String?,
    val fontDecoration: List<String>?,
    val ctaButtonTextColor: String?,
    val ctaButtonBackgroundColor: String?,
    val pipTopPadding: JsonElement?,  // Can be Int or String
    val pipBottomPadding: JsonElement?,  // Can be Int or String
    val expandablePip: String?,
    val videoSelection: String?,
    val soundToggle: SoundToggle?,
    val crossButton: BannerStyleConfig?,
    val expandControls: ExpandControls?,
    val cta: PipCta?, // structured CTA object (new)
    val appearance: PipAppearance? // appearance object with dimensions and default sound
)

@Keep
@Serializable
data class PipAppearance(
    val defaultSound: String?,
    val pipHeight: String?,
    val pipWidth: String?
)

@Keep
@Serializable
data class PipCta(
    val cornerRadius: CornerRadius? = null,
    val container: PipCtaContainer? = null,
    val margin: PipCtaMargin? = null,
    val text: PipCtaText? = null
)

@Keep
@Serializable
data class PipCtaContainer(
    val alignment: String? = null,
    val backgroundColor: String? = null,
    val borderColor: String? = null,
    val borderWidth: JsonElement? = null,  // Can be Int or String
    val ctaFullWidth: Boolean? = null,
    val ctaWidth: Int? = null,
    val height: JsonElement? = null  // Can be Int or String
)

@Keep
@Serializable
data class PipCtaMargin(
    val bottom: Int? = null,
    val left: Int? = null,
    val right: Int? = null,
    val top: Int? = null
)

@Keep
@Serializable
data class PipCtaText(
    val color: String? = null,
    val fontFamily: String? = null,
    val fontSize: Int? = null,
    val fontWeight: String? = null,
    val fontStyle: String? = null,
    val textDecoration: List<String>? = null,
    val fontDecoration: List<String>? = null  // Alternative field name from backend
)

@Keep
@Serializable
data class BottomSheetDetails(
    @SerialName("_id") val id: String?,
    val campaign: String?,
    val name: String?,
    val type: String?,
    val bottomsheetType: String? = null,  // "basic", "imageOnly", etc.
    val created_at: String?,

    // Backdrop styling (root level)
    val backdropColor: String?,
    val backdropOpacity: JsonElement? = null,  // Can be Int or String from backend

    // Container styling (root level)
    val backgroundColor: String?,

    // Cross button configuration (root level - new backend format)
    val crossButton: BannerStyleConfig?,

    // Elements
    val elements: List<BottomSheetElement>?,
    val cornerRadius: CornerRadius? = null,  // Can be an object with topLeft, topRight, etc.

    // Legacy fields
    val enableCrossButton: String?,
    val styling: BottomSheetStyling?,
    val triggerType: String?,
    val selectedEvent: String?,
) : CampaignDetails()

@Keep
@Serializable
data class BottomSheetStyling(
    val crossButton: BannerStyleConfig?,
    val backgroundColor: String?,
)

@Keep
@Serializable
data class BottomSheetCta(
    val container: BottomSheetCtaContainer?,
    val cornerRadius: CornerRadius?,
    val margin: BottomSheetCtaMargin?,
    val text: BottomSheetCtaText?
)

@Keep
@Serializable
data class BottomSheetCtaContainer(
    val alignment: String?,
    val backgroundColor: String?,
    val borderColor: String?,
    val borderWidth: JsonElement? = null,  // Can be Int or empty string
    val ctaBoxColor: String?,
    val ctaFullWidth: Boolean?,
    val ctaWidth: JsonElement? = null,  // Can be Int or empty string
    val height: Int?
)

@Keep
@Serializable
data class BottomSheetCtaMargin(
    val bottom: Int?,
    val left: Int?,
    val right: Int?,
    val top: Int?
)

@Keep
@Serializable
data class BottomSheetCtaText(
    val color: String?,
    val fontDecoration: List<String>?,
    val fontFamily: String?,
    val fontSize: Int?
)

@Keep
@Serializable
data class BottomSheetElement(
    val type: String?,
    val bottomsheetType: String?, // Backend field for element type (e.g., "imageOnly")
    val alignment: String?,
    val order: Int?,
    val id: String?,

    // Image-specific
    val url: String? = null,
    val imageLink: String? = null,
    val imageBackgroundColor: String? = null,
    val overlayButton: Boolean? = null,
    val cornerRadius: CornerRadius? = null,

    // Body-specific
    val titleText: String? = null,
    val titleFontStyle: FontStyle? = null,
    val titleFontSize: Int? = null,
    val descriptionText: String? = null,
    val descriptionFontStyle: FontStyle? = null,
    val descriptionFontSize: Int? = null,
    val titleLineHeight: Float? = null,
    val descriptionLineHeight: Float? = null,
    val spacingBetweenTitleDesc: Float? = null,
    val bodyBackgroundColor: String? = null,

    // CTA-specific
    val ctaText: String? = null,
    val ctaLink: String? = null,
    val position: String? = null,

    // New nested CTA structure from backend
    val cta: BottomSheetCta? = null,

    // Legacy flat CTA fields (still supported)
    val ctaBorderRadius: CornerRadius?,
    val ctaHeight: JsonElement? = null,
    val ctaWidth: JsonElement? = null,
    val ctaTextColour: String? = null,
    val ctaFontSize: String? = null,
    val ctaFontFamily: String? = null,
    val ctaFontDecoration: List<String>? = emptyList(),
    val ctaBoxColor: String? = null,
    val ctaBackgroundColor: String? = null,
    val ctaFullWidth: Boolean? = null,

    // Shared paddings
    val paddingLeft: Int? = null,
    val paddingRight: Int? = null,
    val paddingTop: Int? = null,
    val paddingBottom: Int? = null,

    // Shared paddings
    val marginLeft: Int? = null,
    val marginRight: Int? = null,
    val marginTop: Int? = null,
    val marginBottom: Int? = null
)

@Keep
@Serializable
data class SurveySlide(
    val id: String?,
    val order: Int?,
    val parent: String?,  // Add this field - it's in your JSON
    val title: String?,
    val subtitle: String?,
    val question: String?,
    val options: Map<String, String>?,
    val image: String?,
    val submitButtonText: String?,
    val logic: List<SurveyLogic>? = null,
    val additionalComment: AdditionalComment?,
    val createdAt: String? = null,
    val updatedAt: String? = null,

    // For backward compatibility with old single-question format
    val surveyQuestion: String? = null,
    val surveyOptions: Map<String, String>? = null,
    val hasOthers: Boolean? = null
)

@Keep
@Serializable
data class SurveyLogic(
    val redirectTo: String?,
    val selectOption: List<String>? = null
)

@Keep
@Serializable
data class AdditionalComment(
    val enabled: Boolean?,
    val placeholder: String?
)

@Keep
@Serializable
data class SurveyDetails(
    val id: String?,
    val name: String?,
    val styling: SurveyStyling?,
    // keep old single-question fields for backward compat:
    val surveyQuestion: String?,
    val surveyOptions: Map<String, String>?,
    val hasOthers: Boolean?,
    val campaign: String?,
    // NEW — multi-slide fields from backend:
    val slides: List<SurveySlide>? = null,   // list of questions
    val totalSlides: Int? = null,             // backend-provided slide count
    // Thank you page fields:
    val thankYouTitle: String? = null,
    val thankYouText: String? = null,
    val thankYouImage: String? = null,
    val thankYouButtonText: String? = null,
    val thankYouButtonConfig: SurveyThankYouButtonConfig? = null
) : CampaignDetails()

@Keep
@Serializable
data class SurveyThankYouButtonConfig(
    val action: String? = null,
    val enabled: Boolean? = null,
    val redirectUrl: String? = null
)

@Keep
@Serializable
data class SurveyCtaContainer(
    val alignment: String? = null,
    val backgroundColor: String? = null,
    val borderColor: String? = null,
    val borderWidth: Int? = null,
    val ctaFullWidth: Boolean? = null,
    val ctaWidth: Int? = null,
    val height: Int? = null
)

@Keep
@Serializable
data class SurveyCtaText(
    val color: String? = null,
    val fontDecoration: List<String>? = null,
    val fontFamily: String? = null,
    val fontSize: Int? = null
)

@Keep
@Serializable
data class SurveyCtaConfig(
    val container: SurveyCtaContainer? = null,
    val cornerRadius: CornerRadius? = null,
    val margin: Margin? = null,
    val text: SurveyCtaText? = null
)

@Keep
@Serializable
data class SurveyThankyouTextStyle(
    val color: String? = null,
    val fontDecoration: List<String>? = null,
    val fontFamily: String? = null,
    val fontSize: Int? = null,
    val margin: Margin? = null,
    val textAlign: String? = null
)

@Keep
@Serializable
data class SurveyThankyouTextElement(
    val textStyle: SurveyThankyouTextStyle? = null
)

@Keep
@Serializable
data class SurveyThankyouPage(
    val cta: SurveyCtaConfig? = null,
    val imageStyle: SurveyImageStyle? = null,
    val subtitle: SurveyThankyouTextElement? = null,
    val title: SurveyThankyouTextElement? = null
)

@Keep
@Serializable
data class SurveyImageStyle(
    val height: Int? = null,
    val width: Int? = null,
    val margin: Margin? = null
)

@Keep
@Serializable
data class SurveyAppearance(
    val backdropColor: String? = null,
    val backgroundColor: String? = null,
    // New field — controls opacity of the backdrop layer
    val backdropOpacity: Int? = null,
    // Legacy field — kept for backward compat until backend fully renames to backdropOpacity
    val backgroundOpacity: Int? = null,
    val cornerRadius: CornerRadius? = null,
    val displayDelay: Int? = null,
    val padding: Margin? = null
)

@Keep
@Serializable
data class SurveyOptionColors(
    val background: String? = null,
    val border: String? = null,
    val text: String? = null
)

@Keep
@Serializable
data class SurveyOptionTextStyle(
    val borderwidth: JsonElement? = null,
    val fontDecoration: List<String>? = null,
    val fontFamily: String? = null,
    val fontSize: Int? = null,
    val textAlign: String? = null
)

@Keep
@Serializable
data class SurveyOptionStyle(
    val colors: SurveyOptionColors? = null,
    val textStyle: SurveyOptionTextStyle? = null
)

@Keep
@Serializable
data class SurveyAdditionalCommentsStyle(
    val colors: SurveyOptionColors? = null,
    val textStyle: SurveyOptionTextStyle? = null
)

@Keep
@Serializable
data class SurveyOptionsConfig(
    val additionalComments: SurveyAdditionalCommentsStyle? = null,
    val bulletSpacing: String? = null,
    val nonSelectedOptions: SurveyOptionStyle? = null,
    val optionListStyle: String? = null,
    val optionsHeight: Int? = null,
    val optionsSpacing: String? = null,
    val selectedOptions: SurveyOptionStyle? = null,
    val cornerRadius: CornerRadius? = null
)

@Keep
@Serializable
data class SurveyStyling(
    val optionColor: String?,
    val displayDelay: String?,
    val backgroundColor: String?,
    val optionTextColor: String?,
    val othersTextColor: String?,
    val surveyTextColor: String?,
    val ctaTextIconColor: String?,
    val ctaBackgroundColor: String?,
    val selectedOptionColor: String?,
    val surveyQuestionColor: String?,
    val othersBackgroundColor: String?,
    val selectedOptionTextColor: String?,
    val crossButton: SurveyCrossButton? = null,
    val thankyouPage: SurveyThankyouPage? = null,
    val appearance: SurveyAppearance? = null,
    val cta: SurveyCtaConfig? = null,
    val title: SurveyThankyouTextElement? = null,
    val subtitle: SurveyThankyouTextElement? = null,
    val options: SurveyOptionsConfig? = null,
    val content: SurveyContentConfig? = null
)

@Keep
@Serializable
data class SurveyContentConfig(
    val isIntroductionPage: Boolean? = null,
    val isThankyouPage: Boolean? = null
)

@Keep
@Serializable
data class SurveyCrossButton(
    val color: BannerColors? = null,
    val enabled: Boolean? = null,
    val image: String? = null,
    val margin: BannerMargin? = null,
    val selectedStyle: String? = null,
    val size: Int? = null
)

@Keep
@Serializable
data class SlideResponse(
    val slideId: String?,
    val responseOptions: List<String>?,
    val comment: String? = ""
)

@Keep
@Serializable
data class SurveyFeedbackPostRequest(
    val user_id: String?,
    val survey: String?,
    // old single-question fields — keep for backward compat:
    val responseOptions: List<String>? = null,
    val comment: String? = "",
    // NEW — multi-slide responses:
    val slideResponses: List<SlideResponse>? = null
)


@Keep
@Serializable
data class FontStyle(
    val fontFamily: String?,
    val fontSize: JsonElement? = null,  // Can be String or Int from backend
    val colour: String?,
    val decoration: List<String>?,
    val alignment: String?  // Text alignment (center, left, right)
)


@Keep
@Serializable
data class ModalDetails(
    val id: String?,
    val modals: List<Modal>?,
    val name: String? = null
) : CampaignDetails()


@Keep
@Serializable
data class Modal(
    @SerialName("id") val id: String?,
    @SerialName("modal_type") val modalType: String? = null,

    // ---------- CONTENT-BASED (CTA / CAROUSEL) ----------
    val content: ModalContent? = null,
    val styling: ModalStyling? = null,
    val screen: Int? = null,
    val name: String? = null,

    // ---------- FLAT MEDIA-ONLY MODAL ----------
    val chooseMediaType: ModalMedia? = null,
    val link: String? = null,
    val url: String? = null,
    val size: String? = null,
    val backgroundOpacity: String? = null,
    val borderRadius: Int? = null,
    val enableBackdrop: Boolean? = null,
    val enableCrossButton: Boolean? = null,
    val crossButtonImage: String? = null,
    val redirection: ModalRedirection? = null
)


@Serializable
data class ModalContent(
    val chooseMediaType: ModalMedia?,
    val titleText: String?,
    val subtitleText: String?,
    val primaryCtaText: String?,
    val primaryCtaRedirection: ModalRedirection?,
    val secondaryCtaText: String?,
    val secondaryCtaRedirection: ModalRedirection?,
    // Support an optional `set` of slides (some backends return `content.set` for carousel modals).
    // The slide objects use the same shape as ModalContent so we reuse the type recursively.
    val set: List<ModalContent>? = null,
    // Per-slide styling/overrides (optional). Some payloads include `styling` inside each slide.
    val styling: ModalStyling? = null,
    // Alternate/backward-compatible CTA keys that some backends use
    @SerialName("primaryCta") val primaryCta: String? = null,
    @SerialName("secondayCta") val secondayCta: String? = null,
    @SerialName("secondaryCta") val secondaryCtaAlt: String? = null,
    // Accept content-level enable flag (some payloads put this under content)
    @SerialName("enableCrossButton") val enableCrossButton: String? = null,
    // N-CTA format: "vertical" stacks the buttons, "horizontal" puts them in one row
    val layout: String? = null,
    @SerialName("cta_config") val ctaConfig: List<ModalCtaItem>? = null
)

@Serializable
data class ModalCtaItem(
    val text: String? = null,
    val order: Int? = null,
    val styling: ModalCta? = null,
    val redirection: ModalRedirection? = null
)

@Serializable
data class ModalMedia(
    val type: String?, // image | gif | lottie
    val url: String?
)

@Serializable
data class ModalRedirection(
    val type: String?, // url | deeplink
    val url: String?,
    val value: String?,
    val key: String? = null,
    val pageName: String? = null
)

@Serializable
data class ModalStyling(
    val appearance: ModalAppearance?,
    val crossButton: ModalCrossButton? = null,
    val primaryCta: ModalCta? = null,
    val secondaryCta: ModalCta? = null,
    val title: ModalTextStyling? = null,
    val subTitle: ModalTextStyling? = null
)

@Serializable
data class ModalCrossButton(
    val default: ModalCrossButtonDefault? = null,
    val enableCrossButton: Boolean? = null,
    val uploadImage: ModalUploadImage? = null,
    // Alternative structure support (for legacy/image-only modals)
    val color: BannerColors? = null,  // Some payloads use "color" directly
    val colors: BannerColors? = null, // Some payloads use "colors"
    val enabled: Boolean? = null,
    val image: String? = null,        // Some payloads use "image" for cross button image
    val margin: ModalMargin? = null,
    val option: String? = null,
    val selectedStyle: String? = null,
    @Serializable(with = NullableIntSerializer::class)
    val size: Int? = null,
)

@Serializable
data class ModalCrossButtonDefault(
    val color: BannerColors? = null,
    val spacing: ModalSpacing? = null,
    val crossButtonImage: String? = null,
    val size: Int? = null
)

@Serializable
data class ModalUploadImage(
    val url: String? = null
)

@Serializable
data class ModalSpacing(
    val margin: ModalMargin? = null,
    val padding: ModalPadding? = null
)

@Serializable
data class ModalMargin(
    @Serializable(with = NullableIntSerializer::class)
    val top: Int? = null,
    @Serializable(with = NullableIntSerializer::class)
    val right: Int? = null,
    @Serializable(with = NullableIntSerializer::class)
    val bottom: Int? = null,
    @Serializable(with = NullableIntSerializer::class)
    val left: Int? = null
)

// Add ModalPadding definition (same shape as ModalMargin) because some payloads use `padding` inside ModalAppearance
@Serializable
data class ModalPadding(
    @Serializable(with = NullableIntSerializer::class)
    val top: Int? = null,
    @Serializable(with = NullableIntSerializer::class)
    val right: Int? = null,
    @Serializable(with = NullableIntSerializer::class)
    val bottom: Int? = null,
    @Serializable(with = NullableIntSerializer::class)
    val left: Int? = null
)

@Serializable
data class ModalCta(
    val backgroundColor: String? = null,
    val borderColor: String? = null,
    val containerStyle: ModalCtaContainer? = null,
    // Alternate field name used by some backends
    val container: ModalCtaContainer? = null,
    val cornerRadius: ModalCtaCornerRadius? = null,
    val occupyFullWidth: String? = null,
    val spacing: ModalSpacing? = null,
    // Alternate: some backends send margin directly instead of spacing.margin
    val margin: ModalMargin? = null,
    val textColor: String? = null,
    val textStyle: ModalTextStyle? = null,
    // Alternate field name used by some backends
    val text: ModalCtaText? = null
)

@Serializable
data class ModalCtaContainer(
    val alignment: String? = null,
    val borderWidth: Int? = null,
    val ctaWidth: Int? = null,
    val height: Int? = null,
    // Additional fields that some backends put inside container
    val backgroundColor: String? = null,
    val borderColor: String? = null,
    val ctaFullWidth: Boolean? = null
)

@Serializable
data class ModalCtaCornerRadius(
    val topLeft: Int? = null,
    val topRight: Int? = null,
    val bottomLeft: Int? = null,
    val bottomRight: Int? = null
)

@Serializable
data class ModalTextStyle(
    val font: String? = null,
    val size: Int? = null
)

// Alternate text styling format used by some backends (inside "text" key)
@Serializable
data class ModalCtaText(
    val color: String? = null,
    val fontSize: Int? = null,
    val fontFamily: String? = null,
    val fontDecoration: List<String>? = null
)

@Serializable
data class ModalTextStyling(
    val alignment: String? = null,
    val textAlign: String? = null,  // Alternate field name
    val color: String? = null,
    val font: String? = null,
    val fontFamily: String? = null,  // Alternate field name
    val fontStyle: String? = null,
    val size: Int? = null,
    val fontSize: Int? = null,  // Alternate field name
    val fontDecoration: List<String>? = null,  // Support bold, italic, underline
    val margin: CommonMargins? = null  // dashboard {top,right,bottom,left}
)

@Serializable
data class ModalAppearance(
    val dimension: ModalDimension? = null,
    val cornerRadius: ModalCornerRadius? = null,
    val backdrop: ModalBackdrop? = null,
    val enableBackdrop: Boolean? = null,
    val padding: ModalPadding? = null,
    val ctaDisplay: String? = null,
    // Background color for modal content area
    val backgroundColor: String? = null,
    // Accept alternate flat keys used by some backends
    val backdropColor: String? = null,
    val backdropOpacity: String? = null,
)

@Serializable
data class ModalBackdrop(
    val color: String? = null,
    // keep as String? to accept numeric or string representations from backend
    val opacity: String? = null
)

@Serializable
data class ModalDimension(
    val height: String? = null,
    val width: Int? = null,
    val borderWidth: String? = null
)

@Serializable
data class ModalCornerRadius(
    @Serializable(with = NullableIntSerializer::class)
    val topLeft: Int? = null,
    @Serializable(with = NullableIntSerializer::class)
    val topRight: Int? = null,
    @Serializable(with = NullableIntSerializer::class)
    val bottomLeft: Int? = null,
    @Serializable(with = NullableIntSerializer::class)
    val bottomRight: Int? = null
)

@Keep
@Serializable
data class ScratchCardDetails(
    val id: String?,
    val bannerImage: String?,
    val coverImage: String?,
    val height: Int?,
    val width: Int?,
    val soundFile: String?,
    val content: JsonObject? = null,
    val styling: JsonObject? = null,
    val button_text: String? = null,
    val link: String? = null,
    val coupon_code: String? = null
) : CampaignDetails()

@Keep
@Serializable
data class MilestoneDetails(
    val id: String?,
    val content: MilestoneContent?,
    @SerialName("milestone_items") val milestoneItems: List<MilestoneItem>?,
    val styling: MilestoneStyling?
) : CampaignDetails()

@Keep
@Serializable
data class MilestoneContent(
    val showStreaksAs: String?, // "banner" or "modals"
    val totalStepCount: Int?
)

@Keep
@Serializable
data class MilestoneItem(
    val id: String?,
    val image: String?,
    val order: Int?,
    val triggerEvents: List<MilestoneTriggerEvent>?
)

@Keep
@Serializable
data class MilestoneTriggerEvent(
    val eventName: String?
)

@Keep
@Serializable
data class MilestoneStyling(
    val banner: MilestoneBannerStyling?
)

@Keep
@Serializable
data class MilestoneBannerStyling(
    val marginTop: String?,
    val marginBottom: String?,
    val marginLeft: String?,
    val marginRight: String?,
    val borderRadiusTopLeft: String?,
    val borderRadiusTopRight: String?,
    val borderRadiusBottomLeft: String?,
    val borderRadiusBottomRight: String?
)

@Keep
@Serializable
data class CornerRadius(
    val bottomLeft: Int?,
    val bottomRight: Int?,
    val topLeft: Int?,
    val topRight: Int?
)

@Keep
@Serializable
data class SoundToggle(
    val defaultSound: String?,
    val enabled: Boolean?,
    val option: String?,
    val mute: MuteButtonConfig?,
    val unmute: UnmuteButtonConfig?
)

@Keep
@Serializable
data class MuteButtonConfig(
    val colors: BannerColors?,
    val color: BannerColors?,
    val size: Int?,
    val margin: MuteUnmuteMargin?,
    val selectedStyle: String?,
    val image: String?
)

@Keep
@Serializable
data class UnmuteButtonConfig(
    val colors: BannerColors?,
    val color: BannerColors?,
    val size: Int?,
    val margin: MuteUnmuteMargin?,
    val selectedStyle: String?,
    val image: String?
)

@Keep
@Serializable
data class MuteUnmuteMargin(
    val top: Int? = null,
    val right: Int? = null,
    val bottom: Int? = null,
    val left: Int? = null
)

@Keep
@Serializable
data class ExpandControls(
    val option: String?,
    val enabled: Boolean?,
    val maximise: MaximiseButtonStyleConfig?,
    val minimise: MinimiseButtonStyleConfig?
)


//Modal files
@Keep
@Serializable
data class MaximiseButtonStyleConfig(
    val colors: BannerColors?,
    val color: BannerColors?,
    val size: Int?,
    val margin: MuteUnmuteMargin?,
    val selectedStyle: String?,
    val image: String?
)

@Keep
@Serializable
data class MinimiseButtonStyleConfig(
    val colors: BannerColors?,
    val color: BannerColors?,
    val size: Int?,
    val margin: MuteUnmuteMargin?,
    val selectedStyle: String?,
    val image: String?
)

// Common Components Start
@Keep
@Serializable
data class TextStyling(
    val color: String?,
    val fontFamily: String?,
    val fontSize: Int?,
    val margin: CommonMargins? = null,
    val textAlign: String? = null,
    val fontDecoration: List<String>? = null
)

@Keep
@Serializable
data class CommonMargins(
    val bottom: Int?,
    val left: Int?,
    val right: Int?,
    val top: Int?
)
// Common Components End

@Serializable
sealed class TriggerEvent {
    @Serializable
    data class StringTrigger(val event: String) : TriggerEvent()

    @Serializable
    data class ObjectTrigger(
        val event: String,
        @SerialName("event_config") val eventConfig: List<TriggerEventConfig> = emptyList()
    ) : TriggerEvent()
}

@Keep
@Serializable
data class TriggerEventConfig(
    val key: String? = null,
    val operator: String? = null,
    val value: String? = null,
    @SerialName("back_press") val backPress: Boolean? = null
)

// Spin the Wheel Models
@Keep
@Serializable
data class SpinTheWheelDetails(
    val id: String? = null,
    // Direct fields from backend
    val popupTitle: String? = null,
    val popupDescription: String? = null,
    val spinButtonText: String? = null,
    val availableSpins: Int? = null,
    val enableBackdrop: Boolean? = null,
    val rewardDisplayMode: String? = null, // "pop-up" or other modes
    val slices: List<WheelSlice>? = null,
    val content: SpinWheelContent? = null,
    val styling: SpinWheelStyling? = null,
    val link: String? = null, // Redirect link for CTA button
    val button_text: String? = null // Alternative button text field
) : CampaignDetails()

@Keep
@Serializable
data class SpinWheelContent(
    val availableSpinsText: String? = null,
    val rewardConfiguration: SpinWheelRewardConfig? = null,
    val userInteraction: SpinWheelUserInteraction? = null,
    val wheelConfiguration: SpinWheelWheelConfig? = null
)

@Keep
@Serializable
data class SpinWheelRewardConfig(
    val rewardEnableBackdrop: Boolean? = null,
    val rewardPopupDescription: String? = null,
    val rewardPopupTitle: String? = null
)

@Keep
@Serializable
data class SpinWheelUserInteraction(
    val hapticFeedback: Boolean? = null,
    val numberSpin: Int? = null
)

@Keep
@Serializable
data class SpinWheelWheelConfig(
    val spinDirection: String? = null, // "clockwise" or "anti-clockwise"
    val totalSliceCount: Int? = null
)

@Keep
@Serializable
data class WheelSlice(
    val id: String? = null,
    val parent: String? = null,
    val coupon: String? = null,
    val noPrize: Boolean? = null,
    val prizeLabel: String? = null,
    @SerialName("subText") val subText: String? = null, // Optional supporting text shown below the prize name
    val sliceMedia: String? = null,
    val weight: Int? = null,
    val styling: WheelSliceStyling? = null,
    val link: String? = null, // Redirect link for this specific prize (Button Redirect To)
    @SerialName("buttonCtaText") val buttonCtaText: String? = null, // Custom text for primary CTA button
    @SerialName("tncCtaText") val tncCtaText: String? = null, // Custom text for Terms & Conditions link
    @SerialName("termsAndConditions") val termsAndConditions: String? = null, // Content displayed when user clicks "Know More to Claim"
    val rewards: List<SliceReward>? = null // Array of reward configurations for this slice
)

// Slice Reward Configuration (per-slice reward display settings)

@Keep
@Serializable
data class SliceReward(
    val id: String? = null,
    val sliceId: String? = null,
    val prizeName: String? = null,
    val couponCode: String? = null,
    val subText: String? = null,
    val buttonCta: String? = null,
    @SerialName("tNcCta") val tNcCta: String? = null,
    @SerialName("termsNConditions") val termsNConditions: String? = null,
    val link: String? = null,
    val sliceRewardMedia: String? = null,
    val styling: SliceRewardStyling? = null
)

@Keep
@Serializable
data class SliceRewardStyling(
    val couponCodeCta: SliceRewardCtaStyling? = null,
    val cta: SliceRewardCtaStyling? = null,
    val priceLabel: SliceRewardTextConfig? = null,
    val subtitleText: SliceRewardTextConfig? = null
)

@Keep
@Serializable
data class SliceRewardCtaStyling(
    val container: SliceRewardCtaContainer? = null,
    val cornerRadius: CornerRadius? = null,
    val margin: WheelMargin? = null,
    val text: SliceRewardCtaText? = null
)

@Keep
@Serializable
data class SliceRewardCtaContainer(
    val alignment: String? = null,
    val backgroundColor: String? = null,
    val borderColor: String? = null,
    val borderWidth: Int? = null,
    val ctaFullWidth: Boolean? = null,
    val ctaWidth: Int? = null,
    val height: Int? = null
)

@Keep
@Serializable
data class SliceRewardCtaText(
    val color: String? = null,
    val fontDecoration: List<String>? = null,
    val fontFamily: String? = null,
    @Serializable(with = NullableIntSerializer::class)
    val fontSize: Int? = null
)

@Keep
@Serializable
data class SliceRewardTextConfig(
    val textStyle: SliceRewardTextStyle? = null
)

@Keep
@Serializable
data class SliceRewardTextStyle(
    val color: String? = null,
    val fontDecoration: List<String>? = null,
    val fontFamily: String? = null,
    @Serializable(with = NullableIntSerializer::class)
    val fontSize: Int? = null,
    val margin: WheelMargin? = null,
    val textAlign: String? = null
)

// Styling Models (from Dashboard Styling Tab)

@Keep
@Serializable
data class SpinWheelStyling(
    val spinTheWheel: SpinTheWheelMainStyling? = null,
    val rewardConfiguration: WheelRewardStyling? = null
)

@Keep
@Serializable
data class SpinTheWheelMainStyling(
    val crossButton: WheelCrossButtonConfig? = null,
    val visualTextCommunication: WheelVisualTextStyling? = null,
    val wheelConfiguration: WheelConfigurationStyling? = null
)

@Keep
@Serializable
data class WheelVisualTextStyling(
    val title: WheelTextStyleConfig? = null,
    val subtitle: WheelTextStyleConfig? = null,
    val availableSpinText: WheelAvailableSpinTextStyle? = null,
    val spinButton: WheelSpinButtonStyle? = null,
    val backdropColor: String? = null,
    val backdropOpacity: Int? = null
)

@Keep
@Serializable
data class WheelAvailableSpinTextStyle(
    val textStyle: WheelTextStyleDetails? = null
)

@Keep
@Serializable
data class WheelSpinButtonStyle(
    val container: WheelButtonContainerStyle? = null,
    val text: WheelButtonTextStyle? = null,
    val margin: WheelMargin? = null
)

@Keep
@Serializable
data class WheelButtonContainerStyle(
    val alignment: String? = null,
    val backgroundColor: String? = null,
    val borderColor: String? = null,
    val borderWidth: Int? = null,
    val cornerRadius: CornerRadius? = null,
    val fullWidth: Boolean? = null,
    val height: Int? = null,
    val width: Int? = null
)

@Keep
@Serializable
data class WheelButtonTextStyle(
    val color: String? = null,
    val fontFamily: String? = null,
    val fontSize: Int? = null,
    val fontWeight: String? = null,
    val fontStyle: String? = null,
    val fontDecoration: List<String>? = null
)

@Keep
@Serializable
data class WheelConfigurationStyling(
    val backgroundColor: String? = null,
    val borderColor: String? = null,
    val borderWidth: Int? = null,
    val backgroundImage: String? = null,
    val backgroundImageOpacity: Float? = null,
    val size: Int? = null  // Wheel diameter in dp — defaults to 300 if not set
)

@Keep
@Serializable
data class WheelRewardStyling(
    val backdropColor: String? = null,
    // Paired with backdropColor, exactly as the wheel's own backdrop does it. Its
    // absence here meant ignoreUnknownKeys dropped the dashboard's opacity slider
    // and the reward backdrop always painted at full strength.
    val backdropOpacity: Int? = null,
    // The dashboard splits the card in two: the band behind the prize artwork and
    // the body under it. cardBackgroundColor is the older single-colour field and
    // is no longer sent; it stays as the body's fallback.
    val cardHeaderColor: String? = null,
    val cardBodyColor: String? = null,
    val cardBackgroundColor: String? = null,
    // ONE CTA for every slice, configured under Reward Configuration. Its container
    // is shaped like the spin button's (fullWidth/width), not like the per-slice
    // block's (ctaFullWidth/ctaWidth), so it reuses those leaf types.
    val cta: WheelRewardCtaStyling? = null,
    // Frame around the prize artwork, shared by every slice's reward. The same
    // block a wheel slice carries as wheelStyling.image, configured from the
    // same kind of control the story circle uses: a four-corner radius.
    val image: WheelSliceImageStyling? = null,
    val confetti: WheelConfettiConfig? = null,
    val crossButton: WheelCrossButtonConfig? = null,
    val title: WheelTextStyleConfig? = null,
    val subtitle: WheelTextStyleConfig? = null
)

@Keep
@Serializable
data class WheelRewardCtaStyling(
    val container: WheelButtonContainerStyle? = null,
    val cornerRadius: CornerRadius? = null,
    val margin: WheelMargin? = null,
    val text: WheelButtonTextStyle? = null
)

@Keep
@Serializable
data class WheelConfettiConfig(
    val selectedStyle: String? = null,
    val color: WheelButtonColors? = null,
    val image: String? = null,
    val margin: WheelMargin? = null,
    val padding: WheelMargin? = null
)

@Keep
@Serializable
data class WheelCrossButtonConfig(
    val enabled: Boolean? = null,
    val selectedStyle: String? = null,
    val size: Int? = null,
    val color: WheelButtonColors? = null,
    val image: String? = null,
    val margin: WheelMargin? = null,
    val alignment: String? = null
)

@Keep
@Serializable
data class WheelButtonColors(
    val cross: String? = null,
    val fill: String? = null,
    val stroke: String? = null
)

@Keep
@Serializable
data class WheelMargin(
    val top: Int? = null,
    val bottom: Int? = null,
    val left: Int? = null,
    val right: Int? = null
)

@Keep
@Serializable
data class WheelTextStyleConfig(
    val textStyle: WheelTextStyleDetails? = null
)

@Keep
@Serializable
data class WheelTextStyleDetails(
    val color: String? = null,
    val fontFamily: String? = null,
    val fontSize: Int? = null,
    val fontWeight: String? = null,
    val fontStyle: String? = null,
    val fontDecoration: List<String>? = null,
    val textAlign: String? = null,
    val margin: WheelMargin? = null
)

@Keep
@Serializable
data class WheelSliceStyling(
    val wheelStyling: WheelSliceWheelStyling? = null
)

@Keep
@Serializable
data class WheelSliceWheelStyling(
    val color: WheelSliceColors? = null,
    val cornerRadius: CornerRadius? = null,
    val strokeWidth: Int? = null,
    val margin: WheelMargin? = null,
    val image: WheelSliceImageStyling? = null,
    val priceLabel: WheelSlicePriceLabelStyling? = null
)

@Keep
@Serializable
data class WheelSliceColors(
    val background: String? = null,
    val stroke: String? = null
)

@Keep
@Serializable
data class WheelSliceImageStyling(
    val cornerRadius: CornerRadius? = null,
    val rotation: Int? = null
)

@Keep
@Serializable
data class WheelSlicePriceLabelStyling(
    val margin: WheelMargin? = null,
    val textStyle: WheelSliceTextStyle? = null
)

@Keep
@Serializable
data class WheelSliceTextStyle(
    val font: String? = null,
    val fontSize: Int? = null,
    val color: String? = null
)