package com.mylife.app.feature.onboarding

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class OnboardingPage(
    val title: String,
    val description: String,
    val eyebrow: String
)

private val onboardingPages = listOf(
    OnboardingPage(
        eyebrow = "YOUR DAY, YOUR WAY",
        title = "Take control\nof your day.",
        description = "Bring your plans, priorities and everyday activities together in one simple space."
    ),
    OnboardingPage(
        eyebrow = "CLARITY IN EVERY CORNER",
        title = "Find your\nbalance.",
        description = "Understand your finances and keep the important things in your life organized."
    ),
    OnboardingPage(
        eyebrow = "SMALL STEPS. BIG CHANGE.",
        title = "Make progress\nevery day.",
        description = "Build better routines, follow your goals and become a little better every day."
    ),
    OnboardingPage(
        eyebrow = "YOUR LIFE, ONE WORKSPACE",
        title = "Everything you\nneed, together.",
        description = "Tasks, reminders, calendar, expenses, goals, habits and notifications — all working together."
    ),
    OnboardingPage(
        eyebrow = "YOUR PERSONAL SPACE",
        title = "Keep what\nmatters close.",
        description = "Capture ideas in Notes, reflect in your Journal and keep important documents organized."
    ),
    OnboardingPage(
        eyebrow = "PRIVACY IS IMPORTANT",
        title = "Your data.\nYour space.",
        description = "Sign in securely and access your personal information through your authenticated MyLife account."
    )
)

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit
) {
    var currentPage by remember { mutableIntStateOf(0) }

    val page = onboardingPages[currentPage]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {

        // Top brand section
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "M",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(Modifier.width(11.dp))

            Column {
                Text(
                    text = "MyLife",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "PERSONAL LIFE MANAGER",
                    fontSize = 9.sp,
                    letterSpacing = 1.1.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.weight(1f))

            TextButton(
                onClick = onFinished,
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Text(
                    "Skip",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Animated onboarding content
        Crossfade(
            targetState = currentPage,
            animationSpec = tween(350),
            label = "onboarding-page",
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(currentPage) {
                    var dragAmount = 0f

                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, amount ->
                            change.consume()
                            dragAmount += amount
                        },
                        onDragEnd = {
                            when {
                                dragAmount < -70f &&
                                        currentPage < onboardingPages.lastIndex -> {
                                    currentPage++
                                }

                                dragAmount > 70f && currentPage > 0 -> {
                                    currentPage--
                                }
                            }

                            dragAmount = 0f
                        }
                    )
                }
        ) { pageIndex ->

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Illustration area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .heightIn(min = 245.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(
                            Brush.linearGradient(
                                colors = when (pageIndex) {
                                    0 -> listOf(
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                                    )
                                    1 -> listOf(
                                        Color(0xFFE4F3EB),
                                        Color(0xFFF1F7F1)
                                    )
                                    2 -> listOf(
                                        Color(0xFFFFF0DD),
                                        Color(0xFFFFF7EA)
                                    )
                                    3 -> listOf(
                                        Color(0xFFECE9FF),
                                        Color(0xFFF5F2FF)
                                    )
                                    4 -> listOf(
                                        Color(0xFFFFEAF0),
                                        Color(0xFFFFF4F6)
                                    )
                                    else -> listOf(
                                        Color(0xFFE8F1FF),
                                        Color(0xFFF3F7FF)
                                    )
                                }
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    // Decorative circles
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(24.dp)
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f))
                    )

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(22.dp)
                            .size(105.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f))
                    )

                    when (pageIndex) {
                        0 -> TaskIllustration()
                        1 -> FinanceIllustration()
                        2 -> GrowthIllustration()
                        3 -> FeaturesIllustration()
                        4 -> PersonalSpaceIllustration()
                        5 -> SecurityIllustration()
                    }
                }

                Spacer(Modifier.height(30.dp))

                // Page description
                Text(
                    text = onboardingPages[pageIndex].eyebrow,
                    fontSize = 10.sp,
                    letterSpacing = 1.8.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = onboardingPages[pageIndex].title,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    lineHeight = 38.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = onboardingPages[pageIndex].description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    lineHeight = 23.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // Page indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            onboardingPages.indices.forEach { index ->
                val selected = index == currentPage

                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(
                            width = if (selected) 27.dp else 7.dp,
                            height = 7.dp
                        )
                        .clip(CircleShape)
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        // Primary action
        Button(
            onClick = {
                if (currentPage < onboardingPages.lastIndex) {
                    currentPage++
                } else {
                    onFinished()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            shape = RoundedCornerShape(19.dp),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 3.dp,
                pressedElevation = 1.dp
            ),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            contentPadding = PaddingValues(horizontal = 22.dp)
        ) {
            Spacer(Modifier.weight(1f))

            Text(
                text = if (currentPage == onboardingPages.lastIndex) {
                    "Get started"
                } else {
                    "Continue"
                },
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.width(10.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(19.dp)
            )

            Spacer(Modifier.weight(1f))
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = "A little more organized. A lot more in control.",
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 5.dp),
            textAlign = TextAlign.Center,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ---------------------------------------------------------
// PAGE 1 — TASKS / DAILY PLANNING
// ---------------------------------------------------------

@Composable
private fun TaskIllustration() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 25.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp)
                .shadow(12.dp, RoundedCornerShape(25.dp)),
            shape = RoundedCornerShape(25.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(19.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "MY DAY",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.3.sp,
                            color = Color(0xFF77748B)
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            "Good morning!",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF252438)
                        )
                    }

                    Spacer(Modifier.weight(1f))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFECE9FF)
                    ) {
                        Text(
                            "TODAY",
                            modifier = Modifier.padding(
                                horizontal = 10.dp,
                                vertical = 7.dp
                            ),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6555D9)
                        )
                    }
                }

                Spacer(Modifier.height(19.dp))

                TaskPreviewRow(
                    title = "Review daily priorities",
                    checked = true
                )

                Spacer(Modifier.height(14.dp))

                TaskPreviewRow(
                    title = "Plan your schedule",
                    checked = true
                )

                Spacer(Modifier.height(14.dp))

                TaskPreviewRow(
                    title = "Finish important work",
                    checked = false
                )

                Spacer(Modifier.height(19.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Your daily progress",
                        fontSize = 10.sp,
                        color = Color(0xFF77748B)
                    )

                    Spacer(Modifier.weight(1f))

                    Text(
                        "67%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6555D9)
                    )
                }

                Spacer(Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFECEAF5))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.67f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(Color(0xFF7563E9))
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskPreviewRow(
    title: String,
    checked: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(19.dp)
                .clip(CircleShape)
                .background(
                    if (checked) Color(0xFF7563E9)
                    else Color.White
                )
                .border(
                    width = 1.4.dp,
                    color = if (checked) Color(0xFF7563E9)
                    else Color(0xFFD6D3E1),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Text(
                    "✓",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.width(11.dp))

        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = if (checked) Color(0xFF9995A7)
            else Color(0xFF302E40)
        )
    }
}

// ---------------------------------------------------------
// PAGE 2 — FINANCE / PERSONAL ORGANIZATION
// ---------------------------------------------------------

@Composable
private fun FinanceIllustration() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 34.dp)
            .shadow(12.dp, RoundedCornerShape(25.dp)),
        shape = RoundedCornerShape(25.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                "YOUR FINANCES",
                fontSize = 9.sp,
                letterSpacing = 1.4.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF819087)
            )

            Spacer(Modifier.height(9.dp))

            Text(
                "₹24,850",
                fontSize = 29.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF243D32)
            )

            Text(
                "A clearer view of your money",
                fontSize = 10.sp,
                color = Color(0xFF89968F)
            )

            Spacer(Modifier.height(22.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(91.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                val barHeights = listOf(
                    38.dp, 57.dp, 44.dp, 72.dp, 52.dp, 83.dp, 64.dp
                )

                barHeights.forEachIndexed { index, height ->
                    Box(
                        modifier = Modifier
                            .width(21.dp)
                            .height(height)
                            .clip(RoundedCornerShape(7.dp))
                            .background(
                                if (index == 5) Color(0xFF4D9A75)
                                else Color(0xFFD9EDE1)
                            )
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            HorizontalDivider(
                color = Color(0xFFE9EFEA)
            )

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FinanceMiniLabel(
                    label = "INCOME",
                    value = "Tracked",
                    color = Color(0xFF36956D)
                )

                FinanceMiniLabel(
                    label = "EXPENSES",
                    value = "Organized",
                    color = Color(0xFFCA8A4B)
                )
            }
        }
    }
}

@Composable
private fun FinanceMiniLabel(
    label: String,
    value: String,
    color: Color
) {
    Column {
        Text(
            label,
            fontSize = 8.sp,
            letterSpacing = 1.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF929A95)
        )

        Spacer(Modifier.height(4.dp))

        Text(
            value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

// ---------------------------------------------------------
// PAGE 3 — HABITS / GOALS
// ---------------------------------------------------------

@Composable
private fun GrowthIllustration() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 34.dp)
            .shadow(12.dp, RoundedCornerShape(25.dp)),
        shape = RoundedCornerShape(25.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(21.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "YOUR PERSONAL GROWTH",
                fontSize = 9.sp,
                letterSpacing = 1.3.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFAA865D)
            )

            Spacer(Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(19.dp),
                color = Color(0xFFFFF1DE)
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = 29.dp,
                        vertical = 14.dp
                    ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "7",
                        fontSize = 43.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFD68A39)
                    )

                    Text(
                        "DAY STREAK",
                        fontSize = 9.sp,
                        letterSpacing = 1.3.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB77B3C)
                    )
                }
            }

            Spacer(Modifier.height(19.dp))

            Text(
                "Keep showing up.",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF37302A)
            )

            Spacer(Modifier.height(15.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("M", "T", "W", "T", "F", "S", "S")
                    .forEachIndexed { index, day ->

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(29.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (index < 5) Color(0xFFE8F2E5)
                                        else Color(0xFFF3F0EC)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    if (index < 5) "✓" else "·",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (index < 5) Color(0xFF628C56)
                                    else Color(0xFFB6AAA0)
                                )
                            }

                            Spacer(Modifier.height(6.dp))

                            Text(
                                day,
                                fontSize = 9.sp,
                                color = Color(0xFF8D847B)
                            )
                        }
                    }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}


// ---------------------------------------------------------
// PAGE 4 — ALL-IN-ONE FEATURES
// ---------------------------------------------------------

@Composable
private fun FeaturesIllustration() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .shadow(12.dp, RoundedCornerShape(25.dp)),
        shape = RoundedCornerShape(25.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                "YOUR LIFE, ORGANIZED",
                fontSize = 9.sp,
                letterSpacing = 1.3.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF77748B)
            )
            Spacer(Modifier.height(7.dp))
            Text(
                "One place for everything.",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF252438)
            )
            Spacer(Modifier.height(17.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FeatureTile("✓", "Tasks", Color(0xFFECE9FF), Color(0xFF6555D9))
                FeatureTile("◷", "Reminders", Color(0xFFFFF0DF), Color(0xFFC27B32))
                FeatureTile("▦", "Calendar", Color(0xFFE4F3EB), Color(0xFF36956D))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FeatureTile("₹", "Expenses", Color(0xFFE4F3EB), Color(0xFF36956D))
                FeatureTile("◎", "Goals", Color(0xFFFFF0DF), Color(0xFFC27B32))
                FeatureTile("↗", "Habits", Color(0xFFECE9FF), Color(0xFF6555D9))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FeatureTile("◉", "Dashboard", Color(0xFFECE9FF), Color(0xFF6555D9))
                FeatureTile("♧", "Alerts", Color(0xFFFFF0DF), Color(0xFFC27B32))
                FeatureTile("＋", "More", Color(0xFFE4F3EB), Color(0xFF36956D))
            }
            Spacer(Modifier.height(16.dp))
            Surface(
                color = Color(0xFFF5F3FF),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("✦", color = Color(0xFF6555D9), fontSize = 17.sp)
                    Spacer(Modifier.width(9.dp))
                    Text(
                        "Everything connected in one personal workspace.",
                        fontSize = 10.sp,
                        color = Color(0xFF625B80),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.FeatureTile(
    symbol: String,
    label: String,
    backgroundColor: Color,
    contentColor: Color
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            symbol,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = contentColor
        )
        Spacer(Modifier.height(5.dp))
        Text(
            label,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF393747),
            textAlign = TextAlign.Center
        )
    }
}

// ---------------------------------------------------------
// PAGE 5 — NOTES, JOURNAL AND DOCUMENTS
// ---------------------------------------------------------

@Composable
private fun PersonalSpaceIllustration() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 27.dp)
            .shadow(12.dp, RoundedCornerShape(25.dp)),
        shape = RoundedCornerShape(25.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(19.dp)) {
            Text(
                "YOUR PERSONAL COLLECTION",
                fontSize = 9.sp,
                letterSpacing = 1.2.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF77748B)
            )
            Spacer(Modifier.height(16.dp))
            PersonalSpaceRow(
                symbol = "✎",
                title = "My Notes",
                subtitle = "Ideas, thoughts and quick notes",
                tint = Color(0xFFECE9FF),
                accent = Color(0xFF6555D9)
            )
            Spacer(Modifier.height(12.dp))
            PersonalSpaceRow(
                symbol = "♡",
                title = "My Journal",
                subtitle = "Your personal reflections",
                tint = Color(0xFFFFEAEF),
                accent = Color(0xFFC66A83)
            )
            Spacer(Modifier.height(12.dp))
            PersonalSpaceRow(
                symbol = "▤",
                title = "My Documents",
                subtitle = "Important files in one place",
                tint = Color(0xFFE4F3EB),
                accent = Color(0xFF36956D)
            )
            Spacer(Modifier.height(17.dp))
            HorizontalDivider(color = Color(0xFFEDEBF2))
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Organized around your life.",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF625B80)
                )
                Spacer(Modifier.weight(1f))
                Text("✦", color = Color(0xFF6555D9))
            }
        }
    }
}

@Composable
private fun PersonalSpaceRow(
    symbol: String,
    title: String,
    subtitle: String,
    tint: Color,
    accent: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(43.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(tint),
            contentAlignment = Alignment.Center
        ) {
            Text(
                symbol,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF302E40)
            )
            Spacer(Modifier.height(3.dp))
            Text(
                subtitle,
                fontSize = 9.sp,
                color = Color(0xFF898596)
            )
        }
        Text(
            "›",
            fontSize = 22.sp,
            color = Color(0xFFAAA5B7)
        )
    }
}

// ---------------------------------------------------------
// PAGE 6 — ACCOUNT AND DATA SECURITY
// ---------------------------------------------------------

@Composable
private fun SecurityIllustration() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 27.dp)
            .shadow(12.dp, RoundedCornerShape(25.dp)),
        shape = RoundedCornerShape(25.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(88.dp),
                shape = RoundedCornerShape(27.dp),
                color = Color(0xFFECE9FF)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        "✓",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6555D9)
                    )
                }
            }
            Spacer(Modifier.height(15.dp))
            Text(
                "Your account. Your information.",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF302E40),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(7.dp))
            Text(
                "Designed around authenticated access and account-specific data.",
                fontSize = 10.sp,
                lineHeight = 16.sp,
                color = Color(0xFF898596),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(19.dp))
            SecurityFeatureRow(
                title = "Email and password sign-in",
                subtitle = "Account authentication",
                symbol = "✓"
            )
            Spacer(Modifier.height(12.dp))
            SecurityFeatureRow(
                title = "Protected API access",
                subtitle = "Authenticated backend requests",
                symbol = "✓"
            )
            Spacer(Modifier.height(12.dp))
            SecurityFeatureRow(
                title = "Cloud database",
                subtitle = "Personal account data storage",
                symbol = "✓"
            )
        }
    }
}

@Composable
private fun SecurityFeatureRow(
    title: String,
    subtitle: String,
    symbol: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(29.dp)
                .clip(CircleShape)
                .background(Color(0xFFE6F3EA)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                symbol,
                color = Color(0xFF36956D),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                title,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF302E40)
            )
            Text(
                subtitle,
                fontSize = 9.sp,
                color = Color(0xFF898596)
            )
        }
    }
}
