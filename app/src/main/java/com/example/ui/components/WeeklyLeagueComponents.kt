package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LeagueTier
import com.example.data.LeagueZone
import com.example.data.PendingLeagueReward
import com.example.data.UserProgress
import com.example.data.WeeklyLeagueLogic
import com.example.ui.theme.LocalLingoColors

@Composable
fun WeeklyLeagueHeroCard(
    progress: UserProgress,
    isTurkish: Boolean,
    pendingReward: PendingLeagueReward?,
    onClaimReward: (PendingLeagueReward) -> Unit,
    modifier: Modifier = Modifier
) {
    val lingoColors = LocalLingoColors.current
    val tier = progress.leagueTierEnum
    val tierColor = Color(tier.accentHex)
    val tierDark = Color(tier.accentDarkHex)
    val nextTier = tier.nextTier()
    val currentWeekId = remember { WeeklyLeagueLogic.currentWeekId() }
    val weeklyXp = if (progress.weeklyEpochKey == currentWeekId) progress.weeklyXp else 0
    val remainingMillis = remember { WeeklyLeagueLogic.remainingMillisInWeek() }
    val countdownText = WeeklyLeagueLogic.formatCountdown(remainingMillis, isTurkish)
    val progressFrac = WeeklyLeagueLogic.leagueProgressFraction(weeklyXp, tier)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF0A1333),
        shadowElevation = 10.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.4.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.45f),
                        tierColor.copy(alpha = 0.55f),
                        Color.White.copy(alpha = 0.14f)
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .clip(RoundedCornerShape(24.dp))
            .liquidShimmerOverlay(accent = tierColor, durationMillis = 5200, peakAlpha = 0.14f)
            .testTag("weekly_league_hero_card")
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF0A1333),
                            tierDark.copy(alpha = 0.36f),
                            Color(0xFF141F4D)
                        )
                    )
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(tierColor.copy(alpha = 0.45f), tierDark.copy(alpha = 0.25f))
                                )
                            )
                            .border(1.5.dp, tierColor.copy(alpha = 0.78f), CircleShape)
                    ) {
                        Text(
                            text = tier.emoji,
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isTurkish) "HAFTALIK LİG" else "WEEKLY LEAGUE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = tierColor
                        )
                        Text(
                            text = if (isTurkish) tier.labelTr else tier.labelEn,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = lingoColors.amberGoldSoft,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = countdownText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (nextTier != null) {
                            val nextName = if (isTurkish) nextTier.labelTr else nextTier.labelEn
                            if (isTurkish) "$nextName hedefi" else "Goal for $nextName"
                        } else {
                            if (isTurkish) "Zirve Lig Hedefi" else "Apex League Target"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.80f)
                    )
                    Text(
                        text = "$weeklyXp / ${tier.targetWeeklyXp} XP",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = tierColor
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = progressFrac.coerceAtLeast(0.04f)
                                transformOrigin = TransformOrigin(0f, 0.5f)
                            }
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(tierColor, lingoColors.amberGoldSoft, lingoColors.emerald)
                                )
                            )
                    )
                }
            }

            if (pendingReward != null) {
                TactileButton(
                    onClick = { onClaimReward(pendingReward) },
                    fillWidth = true,
                    containerColor = lingoColors.amberGold,
                    shadowColor = lingoColors.amberGoldDark,
                    modifier = Modifier.testTag("claim_league_reward_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = null,
                        tint = Color(0xFF1A1200),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isTurkish) {
                            "LİG SANDIĞINI AÇ (+${pendingReward.xpReward} XP • +${pendingReward.coinsReward} Altın)"
                        } else {
                            "CLAIM CHEST (+${pendingReward.xpReward} XP • +${pendingReward.coinsReward} Gold)"
                        },
                        color = Color(0xFF1A1200),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = lingoColors.coral,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isTurkish) {
                            "İlk %30 yükselir • Haftalık ödül: +${tier.weeklyRewardXp} XP, +${tier.weeklyRewardCoins} Altın"
                        } else {
                            "Top 30% promote • Weekly chest: +${tier.weeklyRewardXp} XP, +${tier.weeklyRewardCoins} Gold"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun LeagueTierLadderCard(
    currentTier: LeagueTier,
    isTurkish: Boolean,
    modifier: Modifier = Modifier
) {
    val lingoColors = LocalLingoColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassCard(
                isDark = lingoColors.isDark,
                accent = Color(currentTier.accentHex),
                shape = RoundedCornerShape(22.dp),
                borderWidth = 1.25.dp
            )
            .padding(14.dp)
            .testTag("league_tier_ladder_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = Color(currentTier.accentHex),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isTurkish) "Lig Basamakları" else "League Ladder",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LeagueTier.entries.forEach { tier ->
                    val isCurrent = tier == currentTier
                    val isUnlocked = tier.order <= currentTier.order
                    val tierColor = Color(tier.accentHex)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isCurrent) {
                                    tierColor.copy(alpha = if (lingoColors.isDark) 0.24f else 0.16f)
                                } else {
                                    Color.Transparent
                                }
                            )
                            .border(
                                width = if (isCurrent) 1.2.dp else 0.dp,
                                color = if (isCurrent) tierColor.copy(alpha = 0.65f) else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = tier.emoji, style = MaterialTheme.typography.titleMedium)
                            Column {
                                Text(
                                    text = if (isTurkish) tier.labelTr else tier.labelEn,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (isUnlocked) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                Text(
                                    text = "${tier.targetWeeklyXp} XP • +${tier.weeklyRewardCoins} ${if (isTurkish) "Altın" else "Gold"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (isCurrent) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = tierColor.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = if (isTurkish) "BURADASIN" else "CURRENT",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (lingoColors.isDark) Color.White else Color(tier.accentDarkHex),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        } else if (isUnlocked) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = lingoColors.emerald,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LeagueZoneDividerHeader(
    zone: LeagueZone,
    isTurkish: Boolean,
    modifier: Modifier = Modifier
) {
    val lingoColors = LocalLingoColors.current
    val (label, color, icon) = when (zone) {
        LeagueZone.PROMOTION -> Triple(
            if (isTurkish) "Yükselme Bölgesi" else "Promotion Zone",
            lingoColors.emerald,
            Icons.Rounded.ArrowUpward
        )
        LeagueZone.SAFE -> Triple(
            if (isTurkish) "Güvenli Bölge" else "Safe Zone",
            lingoColors.royalBlue,
            Icons.Rounded.Shield
        )
        LeagueZone.DEMOTION -> Triple(
            if (isTurkish) "Düşme Riski" else "Demotion Zone",
            lingoColors.coral,
            Icons.Rounded.ArrowDownward
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(color.copy(alpha = 0.45f))
        )
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = color.copy(alpha = if (lingoColors.isDark) 0.22f else 0.14f),
            border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = color,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (lingoColors.isDark) Color.White else color
                )
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(color.copy(alpha = 0.45f))
        )
    }
}
