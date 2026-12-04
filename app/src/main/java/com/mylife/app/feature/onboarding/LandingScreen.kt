package com.mylife.app.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LandingScreen(
    onGetStarted: () -> Unit,
    onLogin: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        val compact = maxHeight < 700.dp
        val veryCompact = maxHeight < 620.dp

        val heroHeight = (maxHeight * 0.25f)
            .coerceIn(115.dp, 185.dp)

        Box(modifier = Modifier.fillMaxSize()) {

            // Subtle background decoration
            Box(
                modifier = Modifier
                    .size(230.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 100.dp, y = (-100).dp)
                    .clip(CircleShape)
                    .background(
                        colors.primary.copy(alpha = 0.055f)
                    )
            )

            Box(
                modifier = Modifier
                    .size(170.dp)
                    .align(Alignment.BottomStart)
                    .offset(x = (-110).dp, y = 80.dp)
                    .clip(CircleShape)
                    .background(
                        colors.tertiary.copy(alpha = 0.045f)
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        horizontal = 23.dp,
                        vertical = if (veryCompact) 7.dp else 11.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {

                // 1. Brand header
                BrandHeader()

                // 2. Hero illustration
                HeroIllustration(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(heroHeight)
                )

                // 3. Main message
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(
                        if (veryCompact) 3.dp else 6.dp
                    )
                ) {
                    Text(
                        text = "A little more organized.",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onBackground,
                        textAlign = TextAlign.Center,
                        fontSize = if (compact) 23.sp else 26.sp
                    )

                    Text(
                        text = "A lot more you.",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.primary,
                        textAlign = TextAlign.Center,
                        fontSize = if (compact) 29.sp else 33.sp
                    )

                    Spacer(Modifier.height(3.dp))

                    Text(
                        text = "Your tasks, money, goals and everyday plans.\nAll together, in one simple space.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        lineHeight = 21.sp
                    )
                }

                // 4. Feature highlights
                FeatureRow()

                // 5. Actions
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onGetStarted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (compact) 51.dp else 55.dp)
                            .shadow(
                                elevation = 6.dp,
                                shape = RoundedCornerShape(17.dp),
                                spotColor = colors.primary.copy(alpha = 0.25f)
                            ),
                        shape = RoundedCornerShape(17.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary
                        )
                    ) {
                        Text(
                            text = "Get started",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(Modifier.width(9.dp))

                        Icon(
                            imageVector = Icons.Outlined.TrendingUp,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    OutlinedButton(
                        onClick = onLogin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (compact) 47.dp else 51.dp),
                        shape = RoundedCornerShape(17.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            colors.outlineVariant
                        )
                    ) {
                        Text(
                            text = "I already have an account",
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primary
                        )
                    }
                }

                // 6. Footer
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = colors.onSurfaceVariant
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(
                        text = "Your life. Your space. Your pace.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun BrandHeader() {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(43.dp),
            shape = RoundedCornerShape(14.dp),
            color = colors.primary,
            shadowElevation = 4.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "M",
                    color = colors.onPrimary,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Spacer(Modifier.width(11.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = "MyLife",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = colors.onBackground
            )

            Text(
                text = "PERSONAL LIFE MANAGER",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                letterSpacing = 1.sp
            )
        }

        Spacer(Modifier.weight(1f))

        Surface(
            shape = RoundedCornerShape(50.dp),
            color = colors.surface,
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                colors.outlineVariant.copy(alpha = 0.7f)
            )
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = 10.dp,
                    vertical = 7.dp
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(13.dp),
                    tint = colors.primary
                )

                Spacer(Modifier.width(5.dp))

                Text(
                    text = "Private",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun HeroIllustration(
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Soft background glow
        Box(
            modifier = Modifier
                .size(190.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            colors.primary.copy(alpha = 0.15f),
                            colors.primary.copy(alpha = 0.035f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Main dashboard preview
        Card(
            modifier = Modifier
                .width(205.dp)
                .height(143.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(23.dp)
                ),
            shape = RoundedCornerShape(23.dp),
            colors = CardDefaults.cardColors(
                containerColor = colors.surface
            ),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                colors.outlineVariant.copy(alpha = 0.45f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Your overview",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "A clearer view of your day",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = colors.primaryContainer
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EventNote,
                            contentDescription = null,
                            modifier = Modifier
                                .padding(7.dp)
                                .size(18.dp),
                            tint = colors.primary
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    DashboardTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.TaskAlt,
                        background = colors.primaryContainer,
                        tint = colors.onPrimaryContainer
                    )

                    DashboardTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.AccountBalanceWallet,
                        background = colors.secondaryContainer,
                        tint = colors.onSecondaryContainer
                    )

                    DashboardTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.Flag,
                        background = colors.tertiaryContainer,
                        tint = colors.onTertiaryContainer
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(colors.primary)
                    )
                }
            }
        }

        // Floating status chip
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 3.dp, top = 5.dp),
            shape = RoundedCornerShape(13.dp),
            color = colors.surface,
            shadowElevation = 7.dp
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = 10.dp,
                    vertical = 8.dp
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.TrendingUp,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = colors.primary
                )

                Spacer(Modifier.width(5.dp))

                Text(
                    text = "Grow daily",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Floating task chip
        Surface(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 2.dp, bottom = 5.dp),
            shape = RoundedCornerShape(13.dp),
            color = colors.surface,
            shadowElevation = 7.dp
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = 10.dp,
                    vertical = 8.dp
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = colors.primary
                )

                Spacer(Modifier.width(5.dp))

                Text(
                    text = "Stay on track",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun DashboardTile(
    modifier: Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    background: Color,
    tint: Color
) {
    Box(
        modifier = modifier
            .height(39.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = tint
        )
    }
}

@Composable
private fun FeatureRow() {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        FeatureItem(
            modifier = Modifier.weight(1f),
            icon = Icons.Outlined.TaskAlt,
            label = "Tasks"
        )

        FeatureItem(
            modifier = Modifier.weight(1f),
            icon = Icons.Outlined.AccountBalanceWallet,
            label = "Finance"
        )

        FeatureItem(
            modifier = Modifier.weight(1f),
            icon = Icons.Outlined.Flag,
            label = "Goals"
        )
    }
}

@Composable
private fun FeatureItem(
    modifier: Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(15.dp),
        color = colors.surface.copy(alpha = 0.8f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            colors.outlineVariant.copy(alpha = 0.55f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 5.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = colors.primary
            )

            Spacer(Modifier.width(6.dp))

            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface
            )
        }
    }
}
