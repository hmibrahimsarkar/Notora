package com.example.ui.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin
import kotlin.random.Random

// Color Palette Definition
val GoldLight = Color(0xFFFFF2B2)
val GoldPrimary = Color(0xFFF4C842)
val GoldDark = Color(0xFFD4A017)
val DarkBackground = Color(0xFF0A0E14)
val DeepNavy = Color(0xFF121824)
val PurpleAccent = Color(0xFFC9B3E8)
val SoftLavender = Color(0xFFEADBFF)

private data class Particle(
    val initialX: Float,
    val initialY: Float,
    val radius: Float,
    val speed: Float,
    val maxAlpha: Float
)

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    // 1. Background Shift Animation
    val infiniteTransition = rememberInfiniteTransition(label = "InfiniteSplash")
    val gradientShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gradientShift"
    )

    // 2. Icon Spring Entrance
    val iconScale = remember { Animatable(0f) }
    val iconAlpha = remember { Animatable(0f) }

    // 3. Heart Line Drawing Animation
    val heartDrawProgress = remember { Animatable(0f) }

    // 4. Staggered Text Animations
    val titleAlpha = remember { Animatable(0f) }
    val titleTranslationY = remember { Animatable(40f) }
    val subtitleAlpha = remember { Animatable(0f) }
    val subtitleTranslationY = remember { Animatable(30f) }

    // 5. Progress Line Fill Animation
    val progressFill = remember { Animatable(0f) }

    // Concentric Ring Rotations & Pulse
    val ringRotation1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing)),
        label = "ring1"
    )
    val ringRotation2 by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(16000, easing = LinearEasing)),
        label = "ring2"
    )
    val ringPulse by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ringPulse"
    )

    // Particle float animation
    val particleTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(20000, easing = LinearEasing)),
        label = "particles"
    )

    // Generate random particles once
    val particles = remember {
        List(35) {
            Particle(
                initialX = Random.nextFloat(),
                initialY = Random.nextFloat(),
                radius = Random.nextFloat() * 3.5f + 1.5f,
                speed = Random.nextFloat() * 0.15f + 0.05f,
                maxAlpha = Random.nextFloat() * 0.6f + 0.2f
            )
        }
    }

    LaunchedEffect(Unit) {
        // Step 1: Animate Icon Spring Entrance (800ms)
        launch {
            iconAlpha.animateTo(1f, tween(300))
        }
        launch {
            iconScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }

        // Step 2: Draw Heart Path (500ms - 1100ms)
        delay(400)
        launch {
            heartDrawProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(700, easing = FastOutSlowInEasing)
            )
        }

        // Step 3: Animate Title (900ms)
        delay(400)
        launch {
            titleAlpha.animateTo(1f, tween(600))
        }
        launch {
            titleTranslationY.animateTo(0f, spring(dampingRatio = 0.8f))
        }

        // Step 4: Animate Subtitle (1400ms)
        delay(400)
        launch {
            subtitleAlpha.animateTo(1f, tween(600))
        }
        launch {
            subtitleTranslationY.animateTo(0f, spring(dampingRatio = 0.8f))
        }

        // Step 5: Fill Progress Line to 100%
        launch {
            progressFill.animateTo(1f, tween(2400, easing = LinearEasing))
        }

        // Finish splash after ~2.8s
        delay(1600)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1F1133).copy(alpha = 0.7f + 0.3f * sin(gradientShift * Math.PI.toFloat())),
                        DeepNavy,
                        DarkBackground
                    ),
                    center = Offset.Unspecified,
                    radius = 1400f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Particle System Overlay Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            particles.forEach { p ->
                val currentY = (p.initialY * height - (particleTime * p.speed * 10)) % height
                val actualY = if (currentY < 0) currentY + height else currentY
                val alphaVal = (sin((actualY / height) * Math.PI).toFloat() * p.maxAlpha).coerceIn(0f, 1f)

                drawCircle(
                    color = PurpleAccent.copy(alpha = alphaVal),
                    radius = p.radius.dp.toPx(),
                    center = Offset(p.initialX * width, actualY)
                )
            }
        }

        // Center Content Container
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            // Icon & Concentric Glowing Rings Container
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(240.dp)
                    .scale(iconScale.value)
                    .alpha(iconAlpha.value)
            ) {
                // Outer Concentric Ring 2 (Dashed rotating)
                Canvas(
                    modifier = Modifier
                        .size(220.dp * ringPulse)
                        .rotate(ringRotation2)
                ) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(
                                GoldPrimary.copy(alpha = 0.4f),
                                PurpleAccent.copy(alpha = 0.6f),
                                Color.Transparent,
                                GoldLight.copy(alpha = 0.5f)
                            )
                        ),
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                                floatArrayOf(24f, 16f)
                            )
                        )
                    )
                }

                // Inner Concentric Ring 1 (Rotating)
                Canvas(
                    modifier = Modifier
                        .size(180.dp * ringPulse)
                        .rotate(ringRotation1)
                ) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(
                                GoldDark.copy(alpha = 0.7f),
                                GoldLight.copy(alpha = 0.8f),
                                PurpleAccent.copy(alpha = 0.5f),
                                GoldPrimary.copy(alpha = 0.7f)
                            )
                        ),
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                }

                // Glowing Background Circle Badge for Icon
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFFFAF7FF), Color(0xFFEADBFF))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.notora_app_icon_1797102576281),
                        contentDescription = "Notora App Icon",
                        modifier = Modifier
                            .size(110.dp)
                            .padding(4.dp)
                    )
                }

                // Heart Stroke Path Drawing Animation Overlay
                Canvas(modifier = Modifier.size(140.dp)) {
                    if (heartDrawProgress.value > 0f) {
                        val path = Path().apply {
                            val w = size.width
                            val h = size.height
                            // Heart path curve starting from bottom left of quill
                            moveTo(w * 0.35f, h * 0.72f)
                            cubicTo(w * 0.25f, h * 0.82f, w * 0.45f, h * 0.92f, w * 0.60f, h * 0.80f)
                            cubicTo(w * 0.75f, h * 0.68f, w * 0.85f, h * 0.75f, w * 0.72f, h * 0.86f)
                            cubicTo(w * 0.60f, h * 0.95f, w * 0.45f, h * 0.75f, w * 0.55f, h * 0.68f)
                        }

                        val pathMeasure = PathMeasure()
                        pathMeasure.setPath(path, false)
                        val length = pathMeasure.length
                        val animatedPath = Path()
                        pathMeasure.getSegment(0f, length * heartDrawProgress.value, animatedPath, true)

                        drawPath(
                            path = animatedPath,
                            brush = Brush.linearGradient(listOf(GoldLight, GoldPrimary, GoldDark)),
                            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // App Title: "Notora"
            Box(
                modifier = Modifier
                    .offset(y = titleTranslationY.value.dp)
                    .alpha(titleAlpha.value)
            ) {
                Text(
                    text = "Notora",
                    style = TextStyle(
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        brush = Brush.linearGradient(
                            colors = listOf(GoldLight, GoldPrimary, GoldDark)
                        ),
                        textAlign = TextAlign.Center
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Subtitle: "যেখানে শব্দগুলো অনুভূতি হয়ে ওঠে..."
            Box(
                modifier = Modifier
                    .offset(y = subtitleTranslationY.value.dp)
                    .alpha(subtitleAlpha.value)
            ) {
                Text(
                    text = "যেখানে শব্দগুলো অনুভূতি হয়ে ওঠে...",
                    style = TextStyle(
                        fontSize = 15.sp,
                        fontStyle = FontStyle.Italic,
                        color = PurpleAccent.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                )
            }
        }

        // Bottom Progress Line & Pulsing Dots
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 54.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 3 Staggered Loading Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { index ->
                    val dotPulse by infiniteTransition.animateFloat(
                        initialValue = 0.6f,
                        targetValue = 1.3f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(600, delayMillis = index * 180, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "dotPulse_$index"
                    )

                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .scale(dotPulse)
                            .clip(CircleShape)
                            .background(
                                if (dotPulse > 1.0f) GoldPrimary else PurpleAccent.copy(alpha = 0.5f)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Progress Bar Track & Fill Line
            Box(
                modifier = Modifier
                    .width(160.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White.copy(alpha = 0.12f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progressFill.value)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(PurpleAccent, GoldPrimary, GoldLight)
                            )
                        )
                )
            }
        }
    }
}
