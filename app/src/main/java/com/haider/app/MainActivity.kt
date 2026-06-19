package com.haider.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.wrapContentSize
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Content(
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

private val RubikFontFamily: FontFamily = FontFamily(
    Font(R.font.rubik_bold, FontWeight.Bold),
    Font(R.font.rubik_medium, FontWeight.Medium),
    Font(R.font.rubik_regular, FontWeight.Normal),
)

private val LilyScriptOneFontFamily: FontFamily = FontFamily(
    Font(R.font.lily_script_one_regular, FontWeight.Normal),
)

@Immutable
data class Planet(
    val name: String,
    val description: String,
    val imageRes: Int,
    val primaryColorHex: String,
    val estimatedTime: Duration,
    val weight: Weight,
    val temperature: Temperature,
    val funFact: String,
) {
    data class Temperature(val celsius: Int, val note: String? = null)
    data class Weight(val estimatedKg: Long, val actualKg: Long)
}

private val defaultPlanets: List<Planet> = listOf(
    Planet(
        name = "Saturn",
        description = "The Ring Master",
        imageRes = R.drawable.saturn_image,
        primaryColorHex = "#AB4F2080",
        estimatedTime = 10.7.hours,
        weight = Planet.Weight(estimatedKg = 74, actualKg = 70),
        temperature = Planet.Temperature(celsius = -178, note = "Bring a jacket"),
        funFact = "Lighter than water",
    ),
    Planet(
        name = "Mars",
        description = "The next colony",
        imageRes = R.drawable.saturn_image,
        estimatedTime = 24.6.hours,
        primaryColorHex = "#FF844E80",
        weight = Planet.Weight(estimatedKg = 27, actualKg = 70),
        temperature = Planet.Temperature(celsius = -65, note = "Bring a jacket"),
        funFact = "Red Dust Storms",
    ),
    Planet(
        name = "Mercury",
        description = "The Fastest Planet",
        imageRes = R.drawable.saturn_image,
        primaryColorHex = "#095B9180",
        estimatedTime = 1408.hours,
        weight = Planet.Weight(estimatedKg = 26, actualKg = 70),
        temperature = Planet.Temperature(celsius = 167),
        funFact = "Birthday every 88 days",
    ),
    Planet(
        name = "Venus",
        description = "The Toxic Beauty",
        estimatedTime = 243.days,
        imageRes = R.drawable.saturn_image,
        primaryColorHex = "#C69E4A80",
        weight = Planet.Weight(estimatedKg = 65, actualKg = 70),
        temperature = Planet.Temperature(celsius = -465),
        funFact = "Sun rises from West",
    ),
    Planet(
        name = "Jupiter",
        description = "The Heavy Giant",
        imageRes = R.drawable.saturn_image,
        primaryColorHex = "#FF833280",
        estimatedTime = 9.9.hours,
        weight = Planet.Weight(estimatedKg = 177, actualKg = 70),
        temperature = Planet.Temperature(celsius = -110, note = "Bring a jacket"),
        funFact = "Has 95 Moons",
    ),
    Planet(
        name = "Uranus",
        description = "The Lazy Iceberg",
        imageRes = R.drawable.saturn_image,
        primaryColorHex = "#31CFDB80",
        weight = Planet.Weight(estimatedKg = 62, actualKg = 70),
        estimatedTime = 17.hours,
        temperature = Planet.Temperature(celsius = -224, note = "Bring 3 jacket"),
        funFact = "diamond Shower",
    ),
    Planet(
        name = "Neptune",
        description = "The Windy World",
        imageRes = R.drawable.saturn_image,
        primaryColorHex = "#2CA6DB80",
        weight = Planet.Weight(estimatedKg = 79, actualKg = 70),
        estimatedTime = 16.hours,
        temperature = Planet.Temperature(celsius = -214, note = "Bring 3 jacket"),
        funFact = "Wind faster than Sound",
    ),
)

@Stable
private class PlanetsPagerState(
    val pagerState: PagerState,
) {
    val scrollProgress: Float by derivedStateOf {
        pagerState.currentPage + pagerState.currentPageOffsetFraction
    }

    val transitionProgress: Float by derivedStateOf {
        scrollProgress.coerceIn(0f, 1f)
    }

    val firstHeaderExitPhase: Float by derivedStateOf {
        (transitionProgress / 0.5f).coerceIn(0f, 1f)
    }

    val secondHeaderEnterPhase: Float by derivedStateOf {
        ((transitionProgress - 0.5f) / 0.5f).coerceIn(0f, 1f)
    }

    val isOnSecondPage: Boolean by derivedStateOf { transitionProgress >= 0.5f }
}

@Composable
private fun rememberPlanetsPagerState(pageCount: Int): PlanetsPagerState {
    val pagerState = rememberPagerState { pageCount }
    val state = remember(pagerState) { PlanetsPagerState(pagerState) }

    return state
}

@Composable
private fun Content(
    modifier: Modifier = Modifier,
) {
    val state = rememberPlanetsPagerState(pageCount = defaultPlanets.size)
    Box(modifier = modifier.background(Color(0xFF0D0608))) {
        AnimatedGradientBackground(isOnSecondPage = state.isOnSecondPage)

        Box(modifier = Modifier.systemBarsPadding()) {
            EarthLayer(state)
            FirstPageHeaderLayer(state)
            PlanetsVerticalPager(state)
            SwipeUpHintLayer(state)
            SecondPageHeaderLayer(state)
        }
    }
}

@Composable
private fun AnimatedGradientBackground(
    isOnSecondPage: Boolean,
    modifier: Modifier = Modifier,
) {
    val tweenSpec = tween<Color>(durationMillis = 600)

    val topColor by animateColorAsState(
        targetValue = if (isOnSecondPage) Color(0xFF1E1B4B) else Color(0x00000000),
        animationSpec = tweenSpec,
        label = "gradientTopColor",
    )
    val upperMidColor by animateColorAsState(
        targetValue = if (isOnSecondPage) Color(0xFF0F172A) else Color(0xFF060816),
        animationSpec = tweenSpec,
        label = "gradientUpperMidColor",
    )
    val lowerMidColor by animateColorAsState(
        targetValue = if (isOnSecondPage) Color(0xFF030712) else Color(0xFF0F172A),
        animationSpec = tweenSpec,
        label = "gradientLowerMidColor",
    )
    val bottomColor by animateColorAsState(
        targetValue = if (isOnSecondPage) Color.Transparent else Color(0xFF060816),
        animationSpec = tweenSpec,
        label = "gradientBottomColor",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(topColor, upperMidColor, lowerMidColor, bottomColor)
                )
            )
    )
}

@Composable
private fun EarthLayer(state: PlanetsPagerState) {
    val transitionProgress = state.transitionProgress
    Box(
        modifier = Modifier
            .fillMaxSize()
            .wrapContentSize(BiasAlignment(0f, lerp(1f, -1f, transitionProgress)))
    ) {
        EarthImage(
            modifier = Modifier.graphicsLayer {
                val scale = lerp(3f, 1f, state.transitionProgress)
                scaleX = scale
                scaleY = scale
            }
        )
    }
}

@Composable
private fun EarthImage(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.earth_background),
        contentDescription = "Earth",
        modifier = modifier
            .padding(top = 36.dp)
            .dropShadow(
                shape = CircleShape,
                shadow = Shadow(
                    color = Color(0x404197E7),
                    offset = DpOffset(x = 0.dp, y = (-12).dp),
                    radius = 50.dp,
                    blendMode = BlendMode.Overlay,
                )
            )
    )
}

@Composable
private fun BoxScope.FirstPageHeaderLayer(state: PlanetsPagerState) {
    FirstPageHeader(
        modifier = Modifier
            .align(Alignment.TopCenter)
            .graphicsLayer {
                val phase = state.firstHeaderExitPhase
                translationY = lerp(0f, -800f, phase)
            }
    )
}

@Composable
private fun BoxScope.SecondPageHeaderLayer(state: PlanetsPagerState) {
    SecondPageHeader(
        modifier = Modifier
            .align(Alignment.TopCenter)
            .graphicsLayer {
                val phase = state.secondHeaderEnterPhase
                translationY = lerp(-800f, 0f, phase)
            }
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
        modifier = modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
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
            fontWeight = FontWeight.Normal,
            color = Color(0xCCFFFFFF),
        )
    }
}

@Composable
private fun FirstPageHeader(modifier: Modifier = Modifier) {
    PagerHeaderText(
        title = "Earth",
        subtitle = "A tiny blue world drifting\nthrough the endless dark.",
        titleFontSize = 64.sp,
        modifier = modifier.padding(top = 58.dp),
    )
}

@Composable
private fun SecondPageHeader(modifier: Modifier = Modifier) {
    PagerHeaderText(
        title = "Our Solar System",
        subtitle = "Earth is only one small part of a much larger story.",
        titleFontSize = 24.sp,
        modifier = modifier.padding(top = 98.dp),
    )
}

@Composable
private fun BoxScope.SwipeUpHintLayer(state: PlanetsPagerState) {
    SwipeUpHint(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .zIndex(1f)
            .graphicsLayer { translationY = lerp(0f, 800f, state.transitionProgress) }
    )
}

private val ArrowTints = listOf(Color(0xFFFFFFFF), Color(0xC7FFFFFF), Color(0x80FFFFFF))

@Composable
private fun SwipeUpHint(modifier: Modifier = Modifier) {
    val glowShadow = Shadow(
        color = Color(0xFFFFFFFF),
        offset = DpOffset(x = 0.dp, y = 4.dp),
        radius = 16.dp,
        blendMode = BlendMode.Overlay,
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .blur(4.dp)
        )

        ArrowTints.forEach { arrowTint ->
            Icon(
                painter = painterResource(R.drawable.ic_arrow_up),
                tint = arrowTint,
                contentDescription = null,
                modifier = Modifier
                    .size(24.dp)
                    .dropShadow(shape = CircleShape, shadow = glowShadow),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Swipe up to explore",
            fontFamily = RubikFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            color = Color(0x70FFFFFF),
            modifier = Modifier.dropShadow(shape = CircleShape, shadow = glowShadow),
        )
    }
}

@Composable
private fun PlanetsVerticalPager(state: PlanetsPagerState, planets: List<Planet> = defaultPlanets) {
    val pagerState = state.pagerState

    VerticalPager(
        modifier = Modifier.fillMaxSize(),
        state = pagerState,
        pageSpacing = 16.dp,
        beyondViewportPageCount = planets.size,
    ) { page ->
        if (page == 0) return@VerticalPager

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val pageOffset =
                        (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                    if (pageOffset > 0f) {
                        translationY = size.height * pageOffset - 16.dp.toPx()
                    }
                },
            contentAlignment = Alignment.BottomCenter,
        ) {
            PlanetCard(
                planet = planets[page - 1],
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }
}

@Composable
private fun PlanetCard(
    planet: Planet,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .border(width = .5.dp, shape = RoundedCornerShape(20.dp), color = Color(0xFF2F2E2E))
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
                    text = planet.name,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xE0FFFFFF),
                )
                Text(
                    text = planet.description,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Normal,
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
                PlanetInformationCard(
                    modifier = Modifier.weight(1f),
                    title = "You Would Weigh",
                    icon = painterResource(R.drawable.ic_weight_scale),
                    value = "${planet.weight.actualKg}kg → ${planet.weight.estimatedKg}kg",
                )
                VerticalDivider(
                    thickness = .5.dp,
                    color = Color(0x29FFFFFF),
                    modifier = Modifier
                        .height(32.dp)
                        .align(Alignment.CenterVertically),
                )
                PlanetInformationCard(
                    modifier = Modifier.weight(1f),
                    title = "One Day",
                    icon = painterResource(R.drawable.ic_sun),
                    value = "${planet.estimatedTime}",
                )
            }

            HorizontalDivider(
                thickness = .5.dp,
                color = Color(0x29FFFFFF),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PlanetInformationCard(
                    modifier = Modifier.weight(1f),
                    title = "Temperature",
                    icon = painterResource(R.drawable.ic_temperature),
                    value = "${planet.temperature.celsius}°C",
                    valueDescription = planet.temperature.note,
                )
                VerticalDivider(
                    thickness = .5.dp,
                    color = Color(0x29FFFFFF),
                    modifier = Modifier
                        .height(32.dp)
                        .align(Alignment.CenterVertically),
                )
                PlanetInformationCard(
                    modifier = Modifier.weight(1f),
                    title = "Additional info",
                    icon = painterResource(R.drawable.ic_alert),
                    value = planet.funFact,
                )
            }
        }

        Image(
            painter = painterResource(planet.imageRes),
            contentDescription = planet.name,
            modifier = Modifier
                .size(112.dp)
                .align(Alignment.TopStart)
                .offset(x = 16.dp, y = 0.dp),
        )
    }
}

@Composable
private fun PlanetInformationCard(
    title: String,
    icon: Painter,
    value: String,
    modifier: Modifier = Modifier,
    valueDescription: String? = null,
    iconTint: Color = Color(0xA8FFFFFF),
) {
    Row(
        modifier = modifier.padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painter = icon, contentDescription = null, tint = iconTint)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                color = Color(0xA8FFFFFF),
            )
            Row {
                Text(
                    text = value,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = Color(0xE0FFFFFF),
                )
                valueDescription?.let {
                    Text(
                        text = ", ",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = Color(0xE0FFFFFF),
                    )
                    Text(
                        text = it,
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        color = Color(0xA8FFFFFF),
                    )
                }
            }
        }
    }
}