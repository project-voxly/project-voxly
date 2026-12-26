package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppUiStrings
import com.example.data.LeaderboardEntryDoc
import com.example.data.LeagueTier
import com.example.data.PendingLeagueReward
import com.example.data.PlanTier
import com.example.data.RankedLeagueMember
import com.example.data.StudyTeamDoc
import com.example.data.UserProgress
import com.example.data.WeeklyLeagueLogic
import com.example.ui.CloudUiState
import com.example.ui.components.LeagueTierLadderCard
import com.example.ui.components.LeagueZoneDividerHeader
import com.example.ui.components.LuxuryAccentHairline
import com.example.ui.components.TactileButton
import com.example.ui.components.UserAvatarBadge
import com.example.ui.components.WeeklyLeagueHeroCard
import com.example.ui.components.animatedLiquidGlassBackdrop
import com.example.ui.components.liquidGlassCard
import com.example.ui.components.luxuryHeaderBackground
import com.example.ui.components.openExternalUrlSafely
import com.example.ui.theme.LocalLingoColors

@Composable
fun LeaderboardScreen(
    currentUserId: String,
    currentTeamId: String,
    appStrings: AppUiStrings,
    clubsMode: Boolean,
    onToggleMode: (Boolean) -> Unit,
    leaderboardState: CloudUiState<List<LeaderboardEntryDoc>>,
    publicTeamsState: CloudUiState<List<StudyTeamDoc>>,
    progress: UserProgress = UserProgress(),
    uiLangCode: String = "tr",
    isGuestMode: Boolean = false,
    localXp: Int = 0,
    localStreak: Int = 0,
    statusMessage: String? = null,
    onClaimLeagueReward: (PendingLeagueReward) -> Unit = {},
    onSignInToUnlock: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val lingoColors = LocalLingoColors.current
    val isTurkish = uiLangCode.equals("tr", ignoreCase = true)
    val pendingReward = remember(
        progress.pendingLeagueRewardWeekKey,
        progress.lastClaimedLeagueWeekKey,
        progress.pendingLeagueRewardTier,
        progress.pendingLeagueRewardXp
    ) {
        WeeklyLeagueLogic.buildRewardForPreviousWeek(
            completedWeekId = progress.pendingLeagueRewardWeekKey,
            lastClaimedWeekId = progress.lastClaimedLeagueWeekKey,
            earnedTier = LeagueTier.fromRaw(progress.pendingLeagueRewardTier),
            lastWeekXp = progress.pendingLeagueRewardXp
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .animatedLiquidGlassBackdrop(
                baseColor = MaterialTheme.colorScheme.background,
                primaryOrb = lingoColors.amberGold,
                secondaryOrb = lingoColors.indigo,
                tertiaryOrb = lingoColors.emerald,
                isDark = lingoColors.isDark
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .luxuryHeaderBackground(accent = lingoColors.amberGold)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(lingoColors.amberGold.copy(alpha = 0.22f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Leaderboard,
                            contentDescription = appStrings.leaderboardTitle,
                            tint = lingoColors.amberGold
                        )
                    }
                    Column {
                        Text(
                            text = appStrings.leaderboardTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = appStrings.leaderboardSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }

                // Segmented Toggle: Learners | Clubs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LeaderboardModePill(
                        label = appStrings.tabLearners,
                        selected = !clubsMode,
                        onClick = { onToggleMode(false) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("leaderboard_tab_learners")
                    )
                    LeaderboardModePill(
                        label = appStrings.tabClubs,
                        selected = clubsMode,
                        onClick = { onToggleMode(true) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("leaderboard_tab_clubs")
                    )
                }

                LuxuryAccentHairline(accent = lingoColors.amberGold)
            }
        }

        if (!statusMessage.isNullOrBlank()) {
            Surface(
                color = lingoColors.emerald.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, lingoColors.emerald.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = lingoColors.emerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val isExpanded = maxWidth >= 840.dp

            if (isExpanded) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .weight(0.92f)
                            .fillMaxHeight(),
                        contentPadding = PaddingValues(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item(key = "side_league_hero") {
                            WeeklyLeagueHeroCard(
                                progress = progress,
                                isTurkish = isTurkish,
                                pendingReward = pendingReward,
                                onClaimReward = onClaimLeagueReward
                            )
                        }
                        item(key = "side_tier_ladder") {
                            LeagueTierLadderCard(
                                currentTier = progress.leagueTierEnum,
                                isTurkish = isTurkish
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1.30f)
                            .fillMaxHeight()
                    ) {
                        if (isGuestMode || currentUserId.isBlank()) {
                            GuestLeaderboardContent(
                                progress = progress,
                                isTurkish = isTurkish,
                                localXp = localXp,
                                localStreak = localStreak,
                                showLeagueCards = false,
                                pendingReward = pendingReward,
                                onClaimLeagueReward = onClaimLeagueReward,
                                onSignInToUnlock = onSignInToUnlock
                            )
                        } else if (clubsMode) {
                            ClubsLeaderboardContent(
                                currentTeamId = currentTeamId,
                                appStrings = appStrings,
                                publicTeamsState = publicTeamsState
                            )
                        } else {
                            LearnersLeaderboardContent(
                                currentUserId = currentUserId,
                                progress = progress,
                                isTurkish = isTurkish,
                                showLeagueCards = false,
                                pendingReward = pendingReward,
                                onClaimLeagueReward = onClaimLeagueReward,
                                leaderboardState = leaderboardState
                            )
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    if (isGuestMode || currentUserId.isBlank()) {
                        GuestLeaderboardContent(
                            progress = progress,
                            isTurkish = isTurkish,
                            localXp = localXp,
                            localStreak = localStreak,
                            showLeagueCards = true,
                            pendingReward = pendingReward,
                            onClaimLeagueReward = onClaimLeagueReward,
                            onSignInToUnlock = onSignInToUnlock
                        )
                    } else if (clubsMode) {
                        ClubsLeaderboardContent(
                            currentTeamId = currentTeamId,
                            appStrings = appStrings,
                            publicTeamsState = publicTeamsState
                        )
                    } else {
                        LearnersLeaderboardContent(
                            currentUserId = currentUserId,
                            progress = progress,
                            isTurkish = isTurkish,
                            showLeagueCards = true,
                            pendingReward = pendingReward,
                            onClaimLeagueReward = onClaimLeagueReward,
                            leaderboardState = leaderboardState
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GuestLeaderboardContent(
    progress: UserProgress,
    isTurkish: Boolean,
    localXp: Int,
    localStreak: Int,
    showLeagueCards: Boolean,
    pendingReward: PendingLeagueReward?,
    onClaimLeagueReward: (PendingLeagueReward) -> Unit,
    onSignInToUnlock: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 620.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (showLeagueCards) {
            item(key = "guest_league_hero") {
                WeeklyLeagueHeroCard(
                    progress = progress,
                    isTurkish = isTurkish,
                    pendingReward = pendingReward,
                    onClaimReward = onClaimLeagueReward
                )
            }
        }

        item(key = "guest_score_card") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassCard(
                        isDark = lingoColors.isDark,
                        accent = lingoColors.amberGold,
                        shape = RoundedCornerShape(20.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isTurkish) "YEREL MİSAFİR SKORUN" else "LOCAL GUEST SCORE",
                            style = MaterialTheme.typography.labelMedium,
                            color = lingoColors.amberGoldDark
                        )
                        Text(
                            text = "$localXp XP",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isTurkish) "$localStreak günlük çalışma serisi" else "$localStreak-day streak",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(lingoColors.amberGold.copy(alpha = 0.22f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = lingoColors.amberGold,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }

        item(key = "guest_cloud_leaderboard_cta") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassCard(
                        isDark = lingoColors.isDark,
                        accent = lingoColors.coral,
                        shape = RoundedCornerShape(20.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isTurkish) "Küresel & Haftalık Lige Katıl" else "Join Global & Weekly League",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isTurkish) {
                            "Şu anda misafir olarak cihazında ilerliyorsun. Giriş yaptığında kazandığın haftalık XP'ler buluta aktarılır ve diğer öğrencilerle lig yarışı yaparsın!"
                        } else {
                            "You are progressing locally as a guest. Sign in to sync your weekly XP and compete in live league tiers!"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TactileButton(
                        onClick = onSignInToUnlock,
                        fillWidth = true,
                        containerColor = lingoColors.coral,
                        shadowColor = lingoColors.coralDark,
                        modifier = Modifier.testTag("leaderboard_guest_signin_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RocketLaunch,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isTurkish) "GİRİŞ YAP VE LİGE KATIL" else "SIGN IN TO COMPETE")
                    }
                }
            }
        }

        if (showLeagueCards) {
            item(key = "guest_tier_ladder") {
                LeagueTierLadderCard(
                    currentTier = progress.leagueTierEnum,
                    isTurkish = isTurkish
                )
            }
        }
    }
}

@Composable
private fun LeaderboardModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lingoColors = LocalLingoColors.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) lingoColors.coral else Color.Transparent)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = if (selected) Color.White else Color.White.copy(alpha = 0.72f)
        )
    }
}

@Composable
private fun LearnersLeaderboardContent(
    currentUserId: String,
    progress: UserProgress,
    isTurkish: Boolean,
    showLeagueCards: Boolean,
    pendingReward: PendingLeagueReward?,
    onClaimLeagueReward: (PendingLeagueReward) -> Unit,
    leaderboardState: CloudUiState<List<LeaderboardEntryDoc>>
) {
    val lingoColors = LocalLingoColors.current
    val currentWeekId = remember { WeeklyLeagueLogic.currentWeekId() }

    when (leaderboardState) {
        CloudUiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        is CloudUiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = leaderboardState.message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = lingoColors.coralDark
                )
            }
        }

        is CloudUiState.Success -> {
            val ranked = remember(leaderboardState.data, currentWeekId, currentUserId) {
                WeeklyLeagueLogic.rankEntries(
                    entries = leaderboardState.data.distinctBy { it.userId },
                    currentWeekId = currentWeekId,
                    currentUserId = currentUserId
                )
            }
            val me = ranked.firstOrNull { it.isCurrentUser }

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (showLeagueCards) {
                    item(key = "weekly_league_hero") {
                        WeeklyLeagueHeroCard(
                            progress = progress,
                            isTurkish = isTurkish,
                            pendingReward = pendingReward,
                            onClaimReward = onClaimLeagueReward
                        )
                    }
                }

                if (me != null) {
                    item(key = "my_rank_summary") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = lingoColors.navyDeep,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = if (isTurkish) "BU HAFTAKİ SIRAN" else "YOUR WEEKLY RANK",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = lingoColors.amberGoldSoft
                                    )
                                    Text(
                                        text = "#${me.rank} • ${me.entry.nickname}",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Color.White
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White.copy(alpha = 0.18f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = lingoColors.amberGoldSoft,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${me.effectiveWeeklyXp} XP",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (ranked.isEmpty()) {
                    item(key = "leaderboard_empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlassCard(
                                    isDark = lingoColors.isDark,
                                    accent = lingoColors.amberGold,
                                    shape = RoundedCornerShape(16.dp)
                                )
                        ) {
                            Text(
                                text = if (isTurkish) {
                                    "İlk aşamayı veya mini oyunu tamamla ve haftalık ligde #1 ol!"
                                } else {
                                    "Complete your first stage or mini-game to take #1 in the weekly league!"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    itemsIndexed(
                        items = ranked,
                        key = { _, item -> item.entry.userId }
                    ) { index, member ->
                        val prevZone = ranked.getOrNull(index - 1)?.zone
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (index == 0 || prevZone != member.zone) {
                                LeagueZoneDividerHeader(
                                    zone = member.zone,
                                    isTurkish = isTurkish
                                )
                            }
                            LeaderboardRow(
                                member = member,
                                isTurkish = isTurkish
                            )
                        }
                    }
                }

                if (showLeagueCards) {
                    item(key = "league_tier_ladder") {
                        Spacer(modifier = Modifier.height(4.dp))
                        LeagueTierLadderCard(
                            currentTier = progress.leagueTierEnum,
                            isTurkish = isTurkish
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClubsLeaderboardContent(
    currentTeamId: String,
    appStrings: AppUiStrings,
    publicTeamsState: CloudUiState<List<StudyTeamDoc>>
) {
    val lingoColors = LocalLingoColors.current
    when (publicTeamsState) {
        CloudUiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        is CloudUiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = publicTeamsState.message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = lingoColors.coralDark
                )
            }
        }

        is CloudUiState.Success -> {
            val clubs = publicTeamsState.data.distinctBy { it.id }.sortedByDescending { it.totalTeamXp }
            val myClubIndex = if (currentTeamId.isBlank()) -1 else clubs.indexOfFirst { it.id == currentTeamId }

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (myClubIndex >= 0) {
                    val myClub = clubs[myClubIndex]
                    item(key = "my_club_standing") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = lingoColors.indigo,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "KULÜBÜNÜN SIRASI",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = lingoColors.amberGoldSoft
                                    )
                                    Text(
                                        text = "#${myClubIndex + 1} • ${myClub.name}",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = "${myClub.totalTeamXp} ${appStrings.clubPointsLabel}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (clubs.isEmpty()) {
                    item(key = "clubs_empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlassCard(
                                    isDark = lingoColors.isDark,
                                    accent = lingoColors.indigo,
                                    shape = RoundedCornerShape(16.dp)
                                )
                        ) {
                            Text(
                                text = "Takım sekmesinden bir Kulüp kur veya katıl, Kulüp Oyunları oynayıp kulübünü burada göster!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    itemsIndexed(
                        items = clubs,
                        key = { _, club -> club.id }
                    ) { index, club ->
                        ClubLeaderboardRow(
                            rank = index + 1,
                            club = club,
                            appStrings = appStrings,
                            isMyClub = club.id == currentTeamId
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClubLeaderboardRow(
    rank: Int,
    club: StudyTeamDoc,
    appStrings: AppUiStrings,
    isMyClub: Boolean
) {
    val lingoColors = LocalLingoColors.current
    val medalColor = when (rank) {
        1 -> lingoColors.amberGold
        2 -> lingoColors.royalBlue
        3 -> lingoColors.teal
        else -> lingoColors.border
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassCard(
                isDark = lingoColors.isDark,
                accent = when {
                    isMyClub -> lingoColors.royalBlue
                    rank == 1 -> lingoColors.amberGold
                    else -> Color.White
                },
                shape = RoundedCornerShape(16.dp),
                borderWidth = if (isMyClub || rank <= 3) 1.6.dp else 1.dp
            )
            .testTag("club_leaderboard_row_${club.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (rank <= 3) medalColor else MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = if (rank <= 3) Icons.Rounded.EmojiEvents else Icons.Rounded.Groups,
                        contentDescription = "Club rank $rank",
                        tint = if (rank <= 3) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isMyClub) "#$rank ${club.name} (Kulübün)" else "#$rank ${club.name}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (club.isProTeam) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = lingoColors.amberGoldSoft
                            ) {
                                Text(
                                    text = "PRO ∞",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = lingoColors.amberGoldDark,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (club.isProTeam) "${club.memberCount} üye" else "${club.memberCount}/3 üye",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = null,
                            tint = lingoColors.emeraldDark,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${club.clubGamesPlayed} oyun",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = lingoColors.amberGoldSoft
            ) {
                Text(
                    text = "${club.totalTeamXp} ${appStrings.clubPointsLabel}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = lingoColors.amberGoldDark,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun LeaderboardRow(
    member: RankedLeagueMember,
    isTurkish: Boolean
) {
    val lingoColors = LocalLingoColors.current
    val entry = member.entry
    val rank = member.rank
    val isCurrentUser = member.isCurrentUser
    val isPro = PlanTier.fromRaw(entry.planTier) == PlanTier.PRO
    val tier = LeagueTier.fromRaw(entry.leagueTier)
    val medalColor = when (rank) {
        1 -> lingoColors.amberGold
        2 -> lingoColors.royalBlue
        3 -> lingoColors.teal
        else -> lingoColors.border
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassCard(
                isDark = lingoColors.isDark,
                accent = when {
                    isCurrentUser -> lingoColors.royalBlue
                    rank == 1 -> lingoColors.amberGold
                    else -> Color(tier.accentHex)
                },
                shape = RoundedCornerShape(16.dp),
                borderWidth = if (isCurrentUser || rank <= 3) 1.6.dp else 1.dp
            )
            .testTag("leaderboard_row_${entry.userId}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                val context = LocalContext.current
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            if (rank <= 3) medalColor else MaterialTheme.colorScheme.surfaceVariant
                        )
                ) {
                    if (rank <= 3) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Rank $rank",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Text(
                            text = "$rank",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                UserAvatarBadge(
                    avatarPresetId = entry.avatarPresetId,
                    size = 38.dp
                )

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isCurrentUser) {
                                "${entry.nickname} (${if (isTurkish) "Sen" else "You"})"
                            } else {
                                entry.nickname
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isPro) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = lingoColors.amberGoldSoft
                            ) {
                                Text(
                                    text = "PRO",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = lingoColors.amberGoldDark,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (entry.youtubeUrl.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFFF0000).copy(alpha = 0.14f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { openExternalUrlSafely(context, entry.youtubeUrl) }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "YouTube",
                                    tint = Color(0xFFD90429),
                                    modifier = Modifier
                                        .padding(4.dp)
                                        .size(12.dp)
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = tier.emoji, style = MaterialTheme.typography.labelSmall)
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = lingoColors.coral,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (isTurkish) "${entry.dailyStreak}g seri" else "${entry.dailyStreak}d",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "• ${entry.totalXp} XP",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = lingoColors.selectedBg
            ) {
                Text(
                    text = "${member.effectiveWeeklyXp} XP",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = lingoColors.royalBlue,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}
