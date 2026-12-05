package com.mylife.app.feature.splash

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val BackgroundTop = Color(0xFFFFFCFF)
private val BackgroundMiddle = Color(0xFFF7F3FF)
private val BackgroundBottom = Color(0xFFF0ECFF)

private val PrimaryPurple = Color(0xFF7865E8)
private val DeepPurple = Color(0xFF5947C8)
private val TextPrimary = Color(0xFF211B35)
private val TextSecondary = Color(0xFF817B91)

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {

    var visible by remember {
        mutableStateOf(false)
    }

    val infiniteTransition = rememberInfiniteTransition(
        label = "splash_animation"
    )

    val floatingOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -7f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1800,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_float"
    )

    LaunchedEffect(Unit) {
        visible = true
        delay(2400)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        BackgroundTop,
                        BackgroundMiddle,
                        BackgroundBottom
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {

        // Soft decorative background elements
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {

            drawCircle(
                color = PrimaryPurple.copy(alpha = 0.055f),
                radius = 145.dp.toPx(),
                center = Offset(
                    x = size.width * 0.92f,
                    y = size.height * 0.20f
                )
            )

            drawCircle(
                color = PrimaryPurple.copy(alpha = 0.045f),
                radius = 110.dp.toPx(),
                center = Offset(
                    x = size.width * 0.04f,
                    y = size.height * 0.72f
                )
            )

            drawCircle(
                color = Color.White.copy(alpha = 0.7f),
                radius = 75.dp.toPx(),
                center = Offset(
                    x = size.width * 0.90f,
                    y = size.height * 0.83f
                ),
                style = Stroke(width = 2.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = 30.dp,
                    vertical = 28.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            // Top branding
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(
                    animationSpec = tween(700)
                )
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "YOUR LIFE, ORGANIZED",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.1.sp,
                        color = PrimaryPurple
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .size(
                                width = 36.dp,
                                height = 3.dp
                            )
                            .background(
                                PrimaryPurple.copy(alpha = 0.25f),
                                RoundedCornerShape(50)
                            )
                    )
                }
            }

            // Main logo and branding
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(
                        animationSpec = tween(800)
                    ) + scaleIn(
                        initialScale = 0.75f,
                        animationSpec = tween(
                            durationMillis = 800,
                            easing = FastOutSlowInEasing
                        )
                    )
                ) {

                    Box(
                        modifier = Modifier
                            .padding(bottom = 26.dp)
                            .shadow(
                                elevation = 22.dp,
                                shape = RoundedCornerShape(32.dp),
                                ambientColor = PrimaryPurple.copy(alpha = 0.18f),
                                spotColor = PrimaryPurple.copy(alpha = 0.22f)
                            )
                            .size(112.dp)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF9A88FF),
                                        PrimaryPurple,
                                        DeepPurple
                                    )
                                ),
                                shape = RoundedCornerShape(32.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {

                        // Subtle inner highlight
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(1.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.16f),
                                            Color.Transparent
                                        )
                                    ),
                                    RoundedCornerShape(31.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {

                            Text(
                                text = "M",
                                fontSize = 65.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                letterSpacing = (-3).sp
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(
                        animationSpec = tween(900, delayMillis = 200)
                    )
                ) {

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "MyLife",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-1.2).sp,
                            color = TextPrimary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Everything in one place.",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(42.dp))

                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(
                        animationSpec = tween(1000, delayMillis = 350)
                    )
                ) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(25.dp),
                        color = PrimaryPurple,
                        strokeWidth = 2.5.dp,
                        trackColor = PrimaryPurple.copy(alpha = 0.12f)
                    )
                }
            }

            // Developer credit
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(
                    animationSpec = tween(1000, delayMillis = 450)
                )
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "CRAFTED WITH CARE",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.8.sp,
                        color = TextSecondary.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "App Developed by",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "Satinder Singh Sall",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}
