package com.haider.app

import android.graphics.BlurMaskFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativePaint
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.time.DurationUnit
import androidx.compose.ui.graphics.lerp as lerpColor


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SolarExplorationScreen(modifier = Modifier.fillMaxSize())
        }
    }
}


// region Screen Content
@Composable
private fun SolarExplorationScreen(modifier: Modifier = Modifier) {
    val dragState = rememberDragScrollState(pageCount = defaultPlanets.size)

    Box(modifier = modifier.background(color = Color(0xFF0D0608))) {
        GradientBackgroundOverlay(scrollFractionProvider = { dragState.scrollFraction })
        StarsBackgroundOverlay()
        BoxWithConstraints(modifier = Modifier.systemBarsPadding()) {
            val density = LocalDensity.current
            val halfHeightPx = with(density) { maxHeight.toPx() } / 2f
            val maxScrollPx = maxHeight.scrollAreaMaxPx(density)
            val earthTopPadding = maxHeight.earthTopPadding()
            var earthIntrinsicHeightPx by remember { mutableFloatStateOf(0f) }
            HeadersContainer(halfHeightPx = halfHeightPx, state = dragState)
            EarthContainer(
                earthMaxScale = maxHeight.earthMaxScale(),
                earthTopPadding = earthTopPadding,
                maxScrollPx = maxScrollPx,
                state = dragState,
                onIntrinsicHeightMeasured = { earthIntrinsicHeightPx = it },
            )
            PlanetsVerticalPager(
                halfHeightPx = halfHeightPx,
                maxScrollPx = maxScrollPx,
                earthTopPaddingPx = with(density) { earthTopPadding.toPx() },
                earthIntrinsicHeightProvider = { earthIntrinsicHeightPx },
                earthMaxScale = maxHeight.earthMaxScale(),
                pagerBottomPadding = maxHeight.pagerBottomPadding(),
                state = dragState,
            )
            SwipeUpHint(halfHeightPx = halfHeightPx, state = dragState)
        }
    }
}
//endregion

// region background
@Composable
private fun GradientBackgroundOverlay(
    scrollFractionProvider: () -> Float,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                val fraction = scrollFractionProvider().coerceIn(0f, 1f)
                fun lerp(start: Color, end: Color) = lerpColor(start, end, fraction)
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            lerp(Color(0x00000000), Color(0xFF1E1B4B)),
                            lerp(Color(0xFF060816), Color(0xFF0F172A)),
                            lerp(Color(0xFF0F172A), Color(0xFF030712)),
                            lerp(Color(0xFF060816), Color.Transparent),
                        )
                    )
                )
            }
    )
}

@Composable
private fun StarsBackgroundOverlay(
    modifier: Modifier = Modifier,
) {
    Image(
        modifier = modifier
            .fillMaxSize(),
        painter = painterResource(R.drawable.stars_image),
        contentDescription = null,
        contentScale = ContentScale.Crop
    )
}
//endregion
// region header

@Composable
private fun BoxScope.HeadersContainer(halfHeightPx: Float, state: DragScrollState) {
    PagerHeaderText(
        title = "Earth",
        subtitle = "A tiny blue world drifting\nthrough the endless dark.",
        titleFontSize = 64.sp,
        modifier = Modifier
            .align(alignment = Alignment.TopCenter)
            .padding(top = 58.dp)
            .graphicsLayer {
                val phaseProgress = phaseProgressUnclamped(
                    state.scrollFraction,
                    AnimationPhases.EXIT_START,
                    AnimationPhases.EXIT_END,
                )
                translationY = lerp(0f, -halfHeightPx, phaseProgress)
            },
    )

    PagerHeaderText(
        title = "Our Solar System",
        subtitle = "Earth is only one small part of a much larger story.",
        titleFontSize = 24.sp,
        modifier = Modifier
            .align(alignment = Alignment.TopCenter)
            .zIndex(zIndex = 10f)
            .padding(top = 124.dp)
            .graphicsLayer {
                val phaseProgress = phaseProgressUnclamped(
                    state.scrollFraction,
                    AnimationPhases.ENTER_START,
                    AnimationPhases.ENTER_END,
                )
                translationY = lerp(-halfHeightPx, 0f, phaseProgress)
            },
    )
}

@Composable
private fun PagerHeaderText(
    title: String,
    subtitle: String,
    titleFontSize: TextUnit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp, alignment = Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            fontSize = titleFontSize,
            fontFamily = RubikFontFamily,
            fontWeight = FontWeight.Bold,
            color = Color(0xE0FFFFFF),
        )
        Text(
            text = subtitle,
            fontSize = 16.sp,
            fontFamily = LilyScriptOneFontFamily,
            color = Color(0xCCFFFFFF),
        )
    }
}

//endregion

// region Earth

@Composable
private fun EarthContainer(
    earthMaxScale: Float,
    earthTopPadding: Dp,
    maxScrollPx: Float,
    state: DragScrollState,
    onIntrinsicHeightMeasured: (Float) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val tracker = remember { VelocityTracker() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalDragToScroll(
                state = state,
                scope = scope,
                tracker = tracker,
                maxScrollPx = maxScrollPx,
            )
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
                layout(width = constraints.maxWidth, height = constraints.maxHeight) {
                    val alignY =
                        (lerp(start = 1f, stop = -1f, fraction = state.scrollFraction) + 1f) / 2f
                    val y = ((constraints.maxHeight - placeable.height) * alignY).toInt()
                    val x = (constraints.maxWidth - placeable.width) / 2
                    placeable.placeRelative(x = x, y = y)
                }
            }
    ) {
        Image(
            painter = painterResource(id = R.drawable.earth_background),
            contentDescription = "Earth Primary Perspective View",
            modifier = Modifier
                .padding(top = earthTopPadding)
                .onSizeChanged { size -> onIntrinsicHeightMeasured(size.height.toFloat()) }
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.ModulateAlpha
                    val scale = earthScale(
                        scrollFraction = state.scrollFraction,
                        earthMaxScale = earthMaxScale
                    )
                    scaleX = scale
                    scaleY = scale
                    alpha = lerp(1f, .5f, state.scrollFraction)
                }
                .dropShadow(
                    color = {
                        lerpColor(
                            Color(0x404197E7),
                            Color.Transparent,
                            state.scrollFraction
                        )
                    },
                    offsetY = (12).dp,
                    blur = 50.dp,
                )
        )
    }
}

private fun earthScale(scrollFraction: Float, earthMaxScale: Float): Float {
    val baseScale = lerp(earthMaxScale, 1f, scrollFraction)
    val dragSqueeze = run {
        val distFromSettled = minOf(scrollFraction, 1f - scrollFraction).coerceIn(0f, 0.5f) / 0.5f
        lerp(1f, 0.92f, distFromSettled)
    }
    return baseScale * dragSqueeze
}

private fun earthVisualBottomPx(
    scrollFraction: Float,
    containerHeightPx: Float,
    earthTopPaddingPx: Float,
    earthIntrinsicHeightPx: Float,
    earthMaxScale: Float,
): Float {
    val placeableHeightPx = earthTopPaddingPx + earthIntrinsicHeightPx
    val alignY = (lerp(start = 1f, stop = -1f, fraction = scrollFraction) + 1f) / 2f
    val containerTop = (containerHeightPx - placeableHeightPx) * alignY
    val scale = earthScale(scrollFraction = scrollFraction, earthMaxScale = earthMaxScale)
    return containerTop + earthTopPaddingPx + earthIntrinsicHeightPx * scale
}

private fun Modifier.verticalDragToScroll(
    state: DragScrollState,
    scope: CoroutineScope,
    tracker: VelocityTracker,
    maxScrollPx: Float,
): Modifier = this.pointerInput(state, maxScrollPx) {
    detectVerticalDragGestures(
        onDragStart = { tracker.resetTracking() },
        onDragEnd = {
            val velocity = tracker.calculateVelocity().y
            scope.launch { state.settleScroll(velocityPx = velocity, maxPx = maxScrollPx) }
        },
        onDragCancel = {
            val velocity = tracker.calculateVelocity().y
            scope.launch { state.settleScroll(velocityPx = velocity, maxPx = maxScrollPx) }
        },
        onVerticalDrag = { change, dragAmount ->
            val canConsume = (dragAmount < 0 && state.scrollFraction < 1f) ||
                    (dragAmount > 0 && state.scrollFraction > 0f)
            if (canConsume) {
                change.consume()
                tracker.addPosition(
                    timeMillis = change.uptimeMillis,
                    position = change.position,
                )
                scope.launch { state.snapScroll(dragAmount = dragAmount, maxPx = maxScrollPx) }
            }
        },
    )
}

// endregion
// region planets pager

@Composable
private fun PlanetsVerticalPager(
    halfHeightPx: Float,
    maxScrollPx: Float,
    earthTopPaddingPx: Float,
    earthIntrinsicHeightProvider: () -> Float,
    earthMaxScale: Float,
    pagerBottomPadding: Dp,
    state: DragScrollState,
) {
    val pagerState = state.pagerState
    val scope = rememberCoroutineScope()
    val gapPx = with(LocalDensity.current) { LayoutConstants.PAGER_EARTH_GAP_DP.dp.toPx() }

    val nestedScrollConnection = rememberPagerHandoffNestedScrollConnection(
        state = state,
        pagerState = pagerState,
        scope = scope,
        maxScrollPx = maxScrollPx,
    )

    VerticalPager(
        state = pagerState,
        beyondViewportPageCount = defaultPlanets.size,
        pageSize = PageSize.Fixed(260.dp),
        contentPadding = PaddingValues(bottom = pagerBottomPadding + 400.dp),
        flingBehavior = PagerDefaults.flingBehavior(
            state = pagerState,
            snapPositionalThreshold = LayoutConstants.PAGER_SNAP_POSITIONAL_THRESHOLD,
            snapAnimationSpec = AnimationConstants.LayoutTweenSpec,
        ),
        modifier = Modifier
            .zIndex(zIndex = 10f)
            .fillMaxSize()
            .layout { measurable, constraints ->
                val earthBottomPx = earthVisualBottomPx(
                    scrollFraction = state.scrollFraction,
                    containerHeightPx = constraints.maxHeight.toFloat(),
                    earthTopPaddingPx = earthTopPaddingPx,
                    earthIntrinsicHeightPx = earthIntrinsicHeightProvider(),
                    earthMaxScale = earthMaxScale,
                )
                val top = (earthBottomPx + gapPx).coerceIn(0f, constraints.maxHeight.toFloat())
                val pagerHeight = (constraints.maxHeight - top).coerceAtLeast(0f)
                val placeable = measurable.measure(
                    constraints.copy(
                        minHeight = pagerHeight.toInt(),
                        maxHeight = pagerHeight.toInt(),
                    )
                )
                layout(width = constraints.maxWidth, height = constraints.maxHeight) {
                    placeable.placeRelative(x = 0, y = top.toInt())
                }
            }
            .nestedScroll(connection = nestedScrollConnection)
            .graphicsLayer {
                val phaseProgress = phaseProgressUnclamped(
                    state.scrollFraction,
                    AnimationPhases.ENTER_START,
                    AnimationPhases.ENTER_END
                )
                translationY = lerp(halfHeightPx, 0f, phaseProgress)
            }
    ) { page ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(zIndex = page.toFloat())
                .graphicsLayer {
                    val isUnrevealed =
                        page > pagerState.currentPage || (page == pagerState.currentPage && pagerState.currentPageOffsetFraction > 0f)
                    val stackOffsetPx = page * LayoutConstants.PAGER_STACK_OFFSET_DP.dp.toPx()
                    translationY = pageTranslationY(
                        pagerState = pagerState,
                        page = page,
                        pageHeightPx = size.height,
                        stackOffsetPx = stackOffsetPx,
                    )

                    if (isUnrevealed) {
                        val overshoot = state.boundedOvershoot
                        scaleY = 1f - overshoot * LayoutConstants.PAGE_BOUNCE_SQUISH_AMOUNT
                    }

                    transformOrigin = TransformOrigin(pivotFractionX = 0.5f, pivotFractionY = 1f)
                },
        ) {
            PlanetCard(
                planet = defaultPlanets[page].toUiState(),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .graphicsLayer {
                        val rawOffset =
                            (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                        val previousPageOffset =
                            if (rawOffset > 0f) rawOffset.coerceIn(0f, 1f) else 0f
                        alpha = lerp(1f, 0.7f, previousPageOffset)
                    }
            )
        }
    }
}

@Composable
private fun rememberPagerHandoffNestedScrollConnection(
    state: DragScrollState,
    pagerState: PagerState,
    scope: CoroutineScope,
    maxScrollPx: Float,
): NestedScrollConnection = remember(state, pagerState, scope, maxScrollPx) {
    object : NestedScrollConnection {
        private var isHandlingHandoff = false

        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            if (isHandlingHandoff) {
                scope.launch { state.snapScroll(dragAmount = available.y, maxPx = maxScrollPx) }
                return Offset(x = 0f, y = available.y)
            }
            return Offset.Zero
        }

        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource,
        ): Offset {
            if (!isHandlingHandoff && available.y > 0f && !pagerState.canScrollBackward) {
                isHandlingHandoff = true
                scope.launch { state.snapScroll(dragAmount = available.y, maxPx = maxScrollPx) }
                return Offset(x = 0f, y = available.y)
            }
            return Offset.Zero
        }

        override suspend fun onPreFling(available: Velocity): Velocity {
            if (isHandlingHandoff) {
                isHandlingHandoff = false
                state.settleScroll(velocityPx = available.y, maxPx = maxScrollPx)
                return Velocity(x = 0f, y = available.y)
            }
            return Velocity.Zero
        }
    }
}

private fun pageTranslationY(
    pagerState: PagerState,
    page: Int,
    pageHeightPx: Float,
    stackOffsetPx: Float,
): Float {
    val pageOffsetFraction = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
    return if (pageOffsetFraction > 0) {
        pageOffsetFraction * pageHeightPx + stackOffsetPx
    } else {
        (pageOffsetFraction * pageHeightPx).coerceAtLeast(stackOffsetPx)
    }
}

// endregion

// region Swipe hint
@Composable
private fun BoxScope.SwipeUpHint(halfHeightPx: Float, state: DragScrollState) {
    val infiniteTransition = rememberInfiniteTransition()

    Column(
        modifier = Modifier
            .padding(bottom = 16.dp)
            .align(Alignment.BottomCenter)
            .zIndex(10f)
            .graphicsLayer {
                val phaseProgress = phaseProgressUnclamped(
                    state.scrollFraction,
                    AnimationPhases.EXIT_START,
                    AnimationPhases.EXIT_END,
                )
                translationY = lerp(0f, halfHeightPx, phaseProgress)
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.dropShadow(blur = 48.dp, color = { Color(0x70FFFFFF) }),
        ) {
            for (index in 0 until 3) {
                val delay = (2 - index) * 200
                val alphaState = infiniteTransition.animateFloat(
                    initialValue = 0.3f,
                    targetValue = 0.3f,
                    animationSpec = infiniteRepeatable(
                        animation = keyframes {
                            durationMillis = 1200
                            0.3f at 0
                            0.3f at delay
                            1.0f at delay + 200
                            0.3f at delay + 400
                            0.3f at 1200
                        },
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "ArrowAlpha_$index"
                )

                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_up),
                    tint = Color.White,
                    contentDescription = null,
                    modifier = Modifier
                        .width(16.dp)
                        .height(20.dp)
                        .graphicsLayer {
                            alpha = alphaState.value
                        },
                )
            }
        }
        Text(
            text = "Swipe up to explore",
            fontFamily = RubikFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            color = Color.White,
        )
    }
}

//endregion
// region planet card
@Composable
private fun PlanetCard(planet: PlanetUiState, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .border(
                    width = 0.5.dp,
                    color = Color(0xFF2F2E2E),
                    shape = RoundedCornerShape(20.dp)
                )
                .background(color = Color(0xCC0B1223), shape = RoundedCornerShape(20.dp)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
                    .padding(start = 132.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = planet.title,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xE0FFFFFF),
                )
                Text(
                    text = planet.subtitle,
                    fontFamily = RubikFontFamily,
                    fontSize = 14.sp,
                    color = Color(0xA8FFFFFF),
                )
            }

            Row(
                modifier = Modifier
                    .padding(top = 24.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MetricEntry(
                    modifier = Modifier.weight(1f),
                    title = "You Would Weigh",
                    icon = painterResource(id = R.drawable.ic_weight_scale),
                    metricValue = planet.weightText,
                )
                MetricDivider()
                MetricEntry(
                    modifier = Modifier.weight(1f),
                    title = "One Day",
                    icon = painterResource(id = R.drawable.ic_sun),
                    metricValue = planet.dayDurationText,
                )
            }

            HorizontalDivider(
                thickness = 0.5.dp,
                color = Color(0x29FFFFFF),
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MetricEntry(
                    modifier = Modifier.weight(1f),
                    title = "Temperature",
                    icon = painterResource(id = R.drawable.ic_temperature),
                    metricValue = planet.temperatureText,
                    metricNote = planet.temperatureNote,
                )
                MetricDivider()
                MetricEntry(
                    modifier = Modifier.weight(1f),
                    title = "Additional info",
                    icon = painterResource(R.drawable.ic_alert),
                    metricValue = planet.funFact,
                )
            }
        }
        Image(
            painter = painterResource(planet.imageRes),
            contentDescription = planet.title,
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(112.dp),
        )
    }
}

@Composable
private fun MetricDivider() = VerticalDivider(
    thickness = 0.5.dp,
    color = Color(0x29FFFFFF),
    modifier = Modifier.height(32.dp),
)

@Composable
private fun MetricEntry(
    modifier: Modifier = Modifier,
    title: String,
    icon: Painter,
    metricValue: String,
    metricNote: String? = null,
) {
    Row(
        modifier = modifier.padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            tint = Color(0xA8FFFFFF),
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                fontFamily = RubikFontFamily,
                fontSize = 12.sp,
                color = Color(0xA8FFFFFF),
            )
            Row {
                Text(
                    text = metricValue,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = Color(0xE0FFFFFF),
                )
                if (metricNote != null) {
                    Text(
                        text = ", ",
                        fontFamily = RubikFontFamily,
                        fontSize = 12.sp,
                        color = Color(0xE0FFFFFF),
                    )
                    Text(
                        text = metricNote,
                        fontFamily = RubikFontFamily,
                        fontSize = 12.sp,
                        color = Color(0xA8FFFFFF),
                    )
                }
            }
        }
    }
}

// endregion

// region drag state
@Stable
class DragScrollState(val pagerState: PagerState) {
    private val _scrollFraction = Animatable(initialValue = 0f)

    val scrollFraction: Float get() = _scrollFraction.value


    val boundedOvershoot: Float
        get() = scrollFraction.overshootPastNearestBound()
            .coerceIn(0f, LayoutConstants.BOUNCE_OVERSHOOT_MAX_FRACTION)
            .let { it / LayoutConstants.BOUNCE_OVERSHOOT_MAX_FRACTION }

    suspend fun snapScroll(dragAmount: Float, maxPx: Float) {
        _scrollFraction.snapTo(
            targetValue = (scrollFraction - dragAmount / maxPx).coerceIn(
                minimumValue = LayoutConstants.SCROLL_FRACTION_MIN,
                maximumValue = LayoutConstants.SCROLL_FRACTION_MAX,
            )
        )
    }

    suspend fun settleScroll(velocityPx: Float, maxPx: Float) {
        val velocityFractionPerSecond = -velocityPx / maxPx

        val target = when {
            velocityFractionPerSecond > LayoutConstants.FLING_VELOCITY_THRESHOLD -> 1f
            velocityFractionPerSecond < -LayoutConstants.FLING_VELOCITY_THRESHOLD -> 0f
            scrollFraction >= LayoutConstants.SCROLL_SETTLE_MIDPOINT -> 1f
            else -> 0f
        }
        _scrollFraction.animateTo(
            targetValue = target,
            animationSpec = AnimationConstants.TransitionSpringSpec,
            initialVelocity = velocityFractionPerSecond,
        )
    }
}

private fun Float.overshootPastNearestBound(): Float = when {
    this > 1f -> this - 1f
    this < 0f -> -this
    else -> 0f
}

@Composable
private fun rememberDragScrollState(pageCount: Int): DragScrollState {
    val pagerState = rememberPagerState(pageCount = { pageCount })
    return remember(pagerState) { DragScrollState(pagerState = pagerState) }
}

// endregion

// region modifiers

private fun Modifier.dropShadow(
    shape: Shape = CircleShape,
    color: () -> Color,
    blur: Dp,
    offsetY: Dp = 4.dp,
    offsetX: Dp = 0.dp,
    spread: Dp = 0.dp,
) = this.drawBehind {
    val shadowSize = Size(
        width = size.width + spread.toPx(),
        height = size.height + spread.toPx(),
    )
    val shadowOutline = shape.createOutline(shadowSize, layoutDirection, this)
    val paint = Paint().also { it.color = color() }

    if (blur.toPx() > 0) {
        paint.nativePaint.maskFilter = BlurMaskFilter(blur.toPx(), BlurMaskFilter.Blur.NORMAL)
    }
    drawIntoCanvas { canvas ->
        canvas.save()
        canvas.translate(offsetX.toPx(), offsetY.toPx())
        canvas.drawOutline(shadowOutline, paint)
        canvas.restore()
    }
}
// endregion

// region animation & constants

private object AnimationPhases {
    const val EXIT_START = 0f
    const val EXIT_END = LayoutConstants.SCROLL_SETTLE_MIDPOINT
    const val ENTER_START = LayoutConstants.SCROLL_SETTLE_MIDPOINT
    const val ENTER_END = 1f
}

private fun phaseProgressUnclamped(scrollFraction: Float, start: Float, end: Float): Float =
    (scrollFraction - start) / (end - start)

private object AnimationConstants {
    const val GLOBAL_DURATION_MS = 600

    val LayoutTweenSpec = tween<Float>(
        durationMillis = GLOBAL_DURATION_MS,
        easing = EaseOut,
    )

    val TransitionSpringSpec = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = 500f,
        visibilityThreshold = 0.0001f,
    )
}

private val RubikFontFamily = FontFamily(
    Font(resId = R.font.rubik_bold, FontWeight.Bold),
    Font(resId = R.font.rubik_medium, FontWeight.Medium),
    Font(resId = R.font.rubik_regular, FontWeight.Normal),
)

private val LilyScriptOneFontFamily = FontFamily(
    Font(resId = R.font.lily_script_one_regular, FontWeight.Normal),
)

private object LayoutConstants {
    const val EARTH_SCALE_HEIGHT_DIVISOR = 300f
    const val EARTH_SCALE_MIN = 1.6f
    const val EARTH_SCALE_MAX = 3f
    const val EARTH_TOP_PADDING_HEIGHT_FRACTION = 0.03f
    const val EARTH_TOP_PADDING_MIN_DP = 16f
    const val EARTH_TOP_PADDING_MAX_DP = 36f
    const val PAGER_EARTH_GAP_DP = 24f
    const val PAGER_BOTTOM_PADDING_HEIGHT_FRACTION = 0.16f
    const val PAGER_BOTTOM_PADDING_MIN_DP = 70f
    const val PAGER_BOTTOM_PADDING_MAX_DP = 160f
    const val PAGER_STACK_OFFSET_DP = 8f
    const val PAGER_SNAP_POSITIONAL_THRESHOLD = 0.4f
    const val PAGE_BOUNCE_SQUISH_AMOUNT = 0.05f
    const val BOUNCE_OVERSHOOT_MAX_FRACTION = 0.01f
    const val SCROLL_FRACTION_MIN = -0.15f
    const val SCROLL_FRACTION_MAX = 1.15f
    const val SCROLL_AREA_HEIGHT_FRACTION = 0.55f
    const val FLING_VELOCITY_THRESHOLD = 0.2f
    const val SCROLL_SETTLE_MIDPOINT = 0.5f
}

// endregion

// region helpers

private fun Dp.scrollAreaMaxPx(density: Density): Float =
    with(density) { toPx() } * LayoutConstants.SCROLL_AREA_HEIGHT_FRACTION

private fun Dp.earthMaxScale(): Float = value.clampedFraction(
    divisor = LayoutConstants.EARTH_SCALE_HEIGHT_DIVISOR,
    min = LayoutConstants.EARTH_SCALE_MIN,
    max = LayoutConstants.EARTH_SCALE_MAX,
)

private fun Dp.earthTopPadding(): Dp = value.clampedDp(
    heightFraction = LayoutConstants.EARTH_TOP_PADDING_HEIGHT_FRACTION,
    minDp = LayoutConstants.EARTH_TOP_PADDING_MIN_DP,
    maxDp = LayoutConstants.EARTH_TOP_PADDING_MAX_DP,
)

private fun Dp.pagerBottomPadding(): Dp = value.clampedDp(
    heightFraction = LayoutConstants.PAGER_BOTTOM_PADDING_HEIGHT_FRACTION,
    minDp = LayoutConstants.PAGER_BOTTOM_PADDING_MIN_DP,
    maxDp = LayoutConstants.PAGER_BOTTOM_PADDING_MAX_DP,
)

private fun Float.clampedDp(heightFraction: Float, minDp: Float, maxDp: Float): Dp =
    (this * heightFraction).coerceIn(minDp, maxDp).dp

private fun Float.clampedFraction(divisor: Float, min: Float, max: Float): Float =
    (this / divisor).coerceIn(min, max)

// endregion
// region data

@Immutable
data class Planet(
    val name: String,
    val description: String,
    val imageRes: Int,
    val primaryColorHex: String,
    val estimatedTime: EstimatedTime,
    val weight: Weight,
    val temperature: Temperature,
    val funFact: String,
) {
    data class EstimatedTime(
        val value: Double,
        val unit: DurationUnit
    )

    @Immutable
    data class Temperature(val celsius: Int, val note: String? = null)

    @Immutable
    data class Weight(val estimatedKg: Long, val actualKg: Long)
}

@Stable
data class PlanetUiState(
    val title: String,
    val subtitle: String,
    val weightText: String,
    val dayDurationText: String,
    val temperatureText: String,
    val temperatureNote: String?,
    val funFact: String,
    val imageRes: Int,
    val colorHex: String,
)

private fun Planet.toUiState() = PlanetUiState(
    title = name,
    subtitle = description,
    weightText = "${weight.actualKg}kg → ${weight.estimatedKg}kg",
    dayDurationText = buildString {
        append(
            if (estimatedTime.value % 1.0 == 0.0) {
                estimatedTime.value.toInt()
            } else {
                estimatedTime.value
            }
        )
        append(" ")
        append(
            when (estimatedTime.unit) {
                DurationUnit.HOURS -> "Hours"
                DurationUnit.DAYS -> "days"
                else -> estimatedTime.unit.name.lowercase()
            }
        )
    },
    temperatureText = "${temperature.celsius}°C",
    temperatureNote = temperature.note,
    funFact = funFact,
    imageRes = imageRes,
    colorHex = primaryColorHex,
)

private val defaultPlanets = listOf(
    Planet(
        name = "Saturn",
        description = "The Ring Master",
        imageRes = R.drawable.saturn_image,
        primaryColorHex = "#AB4F2080",
        estimatedTime = Planet.EstimatedTime(10.7, DurationUnit.HOURS),
        weight = Planet.Weight(estimatedKg = 74, actualKg = 70),
        temperature = Planet.Temperature(celsius = -178, note = "Bring a jacket"),
        funFact = "Lighter than water",
    ),
    Planet(
        name = "Mars",
        description = "The next colony",
        imageRes = R.drawable.mars_image,
        primaryColorHex = "#FF844E80",
        estimatedTime = Planet.EstimatedTime(24.6, DurationUnit.HOURS),
        weight = Planet.Weight(estimatedKg = 27, actualKg = 70),
        temperature = Planet.Temperature(celsius = -65, note = "Bring a jacket"),
        funFact = "Red Dust Storms",
    ),
    Planet(
        name = "Mercury",
        description = "The Fastest Planet",
        imageRes = R.drawable.mercury_image,
        primaryColorHex = "#095B9180",
        estimatedTime = Planet.EstimatedTime(1408.0, DurationUnit.HOURS),
        weight = Planet.Weight(estimatedKg = 26, actualKg = 70),
        temperature = Planet.Temperature(celsius = 167),
        funFact = "Birthday every 88 days",
    ),
    Planet(
        name = "Venus",
        description = "The Toxic Beauty",
        imageRes = R.drawable.venus_image,
        primaryColorHex = "#C69E4A80",
        estimatedTime = Planet.EstimatedTime(243.0, DurationUnit.DAYS),
        weight = Planet.Weight(estimatedKg = 65, actualKg = 70),
        temperature = Planet.Temperature(celsius = -465),
        funFact = "Sun rises from West",
    ),
    Planet(
        name = "Jupiter",
        description = "The Heavy Giant",
        imageRes = R.drawable.jupiter_image,
        primaryColorHex = "#FF833280",
        estimatedTime = Planet.EstimatedTime(9.9, DurationUnit.HOURS),
        weight = Planet.Weight(estimatedKg = 177, actualKg = 70),
        temperature = Planet.Temperature(celsius = -110, note = "Bring a jacket"),
        funFact = "Has 95 Moons",
    ),
    Planet(
        name = "Uranus",
        description = "The Lazy Iceberg",
        imageRes = R.drawable.uranus_image,
        primaryColorHex = "#31CFDB80",
        estimatedTime = Planet.EstimatedTime(17.0, DurationUnit.HOURS),
        weight = Planet.Weight(estimatedKg = 62, actualKg = 70),
        temperature = Planet.Temperature(celsius = -224, note = "Bring 3 jackets"),
        funFact = "Diamond Showers",
    ),
    Planet(
        name = "Neptune",
        description = "The Windy World",
        imageRes = R.drawable.neptune_image,
        primaryColorHex = "#2CA6DB80",
        estimatedTime = Planet.EstimatedTime(16.0, DurationUnit.HOURS),
        weight = Planet.Weight(estimatedKg = 79, actualKg = 70),
        temperature = Planet.Temperature(celsius = -214, note = "Bring 3 jackets"),
        funFact = "Wind faster than Sound",
    ),
)