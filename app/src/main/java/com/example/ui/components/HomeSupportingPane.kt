package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CourseData
import com.example.data.UserProgress
import com.example.data.WeeklyLeagueLogic
import com.example.ui.theme.LocalLingoColors

/**
 * Frosted Liquid Glass supporting pane displayed beside the winding stage path
 * on Expanded screens (tablets, unfolded foldables, desktop-class windows >= 840.dp).
 */
@Composable
fun HomeSupportingPane(
    course: CourseData,
    progress: UserProgress,
    onOpenLanguagePicker: () -> Unit,
    onOpenQuests: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lingoColors = LocalLingoColors.current
    val isTurkish = progress.appUiLanguage.equals("tr", ignoreCase = true)
    val dailyGoal = progress.dailyGoalXp.coerceAtLeast(20)
    val goalFrac = (progress.dailyXpToday.toFloat() / dailyGoal).coerceIn(0f, 1f)
    val goalPct = (goalFrac * 100f).toInt()
    val tier = progress.leagueTierEnum
    val tierColor = Color(tier.accentHex)
    val currentWeekId = remember { WeeklyLeagueLogic.currentWeekId() }
    val weeklyXp = if (progress.weeklyEpochKey == currentWeekId) progress.weeklyXp else 0

    LazyColumn(
        modifier = modifier
            .fillMaxHeight()
            .testTag("home_supporting_pane"),
        contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Daily Goal Ring Card
        item(key = "pane_daily_goal") {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF0C1226),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.3.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.42f),
                                lingoColors.emerald.copy(alpha = 0.48f),
                                Color.White.copy(alpha = 0.12f)
                            )
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .clip(RoundedCornerShape(24.dp))
                    .liquidShimmerOverlay(accent = lingoColors.emerald, durationMillis = 5400, peakAlpha = 0.12f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0B1124), Color(0xFF142140))
                            )
                        )
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(76.dp)
                    ) {
                        Canvas(modifier = Modifier.size(76.dp)) {
                            val strokeWidth = 8.dp.toPx()
                            val inset = strokeWidth / 2f
                            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                            drawArc(
                                color = Color.White.copy(alpha = 0.14f),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(lingoColors.emerald, lingoColors.amberGoldSoft, lingoColors.skyCyan)
                                ),
                                startAngle = -90f,
                                sweepAngle = (360f * goalFrac).coerceAtLeast(8f),
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = "$goalPct%",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (isTurkish) "GÜNLÜK HEDEF" else "DAILY GOAL",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = lingoColors.emerald
                        )
                        Text(
                            text = "${progress.dailyXpToday} / $dailyGoal XP",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = if (isTurkish) {
                                "Görevleri tamamlayıp ödül kazan"
                            } else {
                                "Complete quests for bonus rewards"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                }
            }
        }

        // Streak & Weekly League Compact Card
        item(key = "pane_streak_league") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .liquidGlassCard(
                            isDark = lingoColors.isDark,
                            accent = lingoColors.coral,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(lingoColors.coral.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = lingoColors.coral,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "${progress.dailyStreak}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isTurkish) "Günlük Seri" else "Day Streak",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .liquidGlassCard(
                            isDark = lingoColors.isDark,
                            accent = tierColor,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(tierColor.copy(alpha = 0.22f))
                        ) {
                            Text(text = tier.emoji, style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "$weeklyXp XP",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isTurkish) tier.labelTr else tier.labelEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Language Quick-Switch Card
        item(key = "pane_language_switch") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassCard(
                        isDark = lingoColors.isDark,
                        accent = lingoColors.indigo,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = course.flagEmoji, style = MaterialTheme.typography.headlineSmall)
                        Column {
                            Text(
                                text = course.languageName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isTurkish) "Aktif Dil Kursu" else "Active Course",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenLanguagePicker,
                        shape = RoundedCornerShape(12.dp),
                        color = lingoColors.indigo.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, lingoColors.indigo.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("pane_language_switch_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = null,
                                tint = if (lingoColors.isDark) Color.White else lingoColors.indigo,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isTurkish) "Değiştir" else "Switch",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (lingoColors.isDark) Color.White else lingoColors.indigo
                            )
                        }
                    }
                }
            }
        }

        // Home Screen Widget Live Preview Card
        item(key = "pane_widget_preview") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassCard(
                        isDark = lingoColors.isDark,
                        accent = lingoColors.amberGold,
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Widgets,
                            contentDescription = null,
                            tint = lingoColors.amberGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isTurkish) "Ana Ekran Widget Önizlemesi" else "Home Widget Preview",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF0A1024),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${course.flagEmoji} ${course.badgeLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = "${tier.emoji} ${if (isTurkish) tier.labelTr else tier.labelEn}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = lingoColors.amberGoldSoft
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = lingoColors.coral,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${progress.dailyStreak} ${if (isTurkish) "seri" else "streak"}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = lingoColors.amberGoldSoft,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "$weeklyXp XP",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color.White.copy(alpha = 0.16f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(goalFrac.coerceAtLeast(0.05f))
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(lingoColors.coral, lingoColors.amberGold, lingoColors.emerald)
                                            )
                                        )
                                )
                            }
                        }
                    }

                    Text(
                        text = if (isTurkish) {
                            "Ana ekrana basılı tutup Voxly (2×2 veya 4×2) widget'ını ekleyebilirsin."
                        } else {
                            "Long-press your home screen to pin the Voxly 2×2 or 4×2 widget."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
