package com.appversal.appstorys.ui

import com.appversal.appstorys.utils.SdkErrorTracker
import com.appversal.appstorys.utils.GifImageLoader
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.appversal.appstorys.utils.isGifUrl
import coil.compose.SubcomposeAsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.appversal.appstorys.api.WidgetDetails
import com.appversal.appstorys.ui.modals.MediaType
import com.appversal.appstorys.ui.modals.determineMediaType

@Composable
internal fun DoubleWidgets(
    modifier: Modifier = Modifier,
    itemContent: @Composable (index: Int) -> Unit,
    pagerState: PagerState,
    itemsCount: Int,
    autoSlideDuration: Long = AUTO_SLIDE_DURATION
) {
    val progress = rememberAutoSlideProgress(pagerState, autoSlideDuration)

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        HorizontalPager(state = pagerState) { page ->
            itemContent(page % itemsCount)

        }
        if (itemsCount > 1) {
            WidgetDots(pagerState, itemsCount, progress)
        }
    }
}

@Composable
internal fun ImageCard(
    modifier: Modifier = Modifier,
    imageUrl: String,
    lottieUrl: String?,
    widgetDetails: WidgetDetails,
    height: Dp?,
    placeHolder: Drawable? = null,
    placeholderContent: (@Composable () -> Unit)? = null,
) {
    val context = LocalContext.current

    Card(
        shape = RoundedCornerShape(
            topStart = (widgetDetails.styling?.topLeftRadius ?: 0).dp,
            topEnd = (widgetDetails.styling?.topRightRadius ?: 0).dp,
            bottomStart = (widgetDetails.styling?.bottomLeftRadius ?: 0).dp,
            bottomEnd = (widgetDetails.styling?.bottomRightRadius ?: 0).dp,
        ),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = modifier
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
                        .then(if (height != null) Modifier.height(height) else Modifier)
                        .fillMaxWidth()
                )
            }

            // Video sizes to its own aspect ratio, so it is never cropped or stretched.
            determineMediaType(imageUrl) == MediaType.VIDEO -> {
                WidgetVideo(videoUrl = imageUrl, soundToggle = widgetDetails.styling?.soundToggle)
            }

            isGifUrl(imageUrl) -> {
                val imageLoader = GifImageLoader.get(context)

                val painter = rememberAsyncImagePainter(
                    ImageRequest.Builder(context)
                        .data(data = imageUrl)
                        .memoryCacheKey(imageUrl)
                        .diskCacheKey(imageUrl)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .memoryCachePolicy(CachePolicy.ENABLED)
                        .crossfade(true)
                        .apply(block = { size(coil.size.Size.ORIGINAL) })
                        .build(),
                    imageLoader = imageLoader
                )

                Image(
                    painter = painter,
                    contentDescription = null,
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .then(if (height != null) Modifier.height(height) else Modifier)
                        .fillMaxWidth()
                )
            } else -> {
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
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .then(if (height != null) Modifier.height(height) else Modifier)
                        .fillMaxWidth(),
                    loading = {
                        if (placeholderContent != null) {
                            Box(
                                modifier = Modifier
                                    .then(if (height != null) Modifier.height(height) else Modifier)
                                    .fillMaxWidth()
                            ) {
                                placeholderContent()
                            }
                        } else if (placeHolder != null) {
                            Image(
                                painter = rememberAsyncImagePainter(placeHolder),
                                contentDescription = null,
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier
                                    .then(if (height != null) Modifier.height(height) else Modifier)
                                    .fillMaxWidth()
                            )
                        }
                    }
                )
            }
        }
    }
}
