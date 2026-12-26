package com.example.data

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

enum class LeagueTier(
    val order: Int,
    val labelTr: String,
    val labelEn: String,
    val emoji: String,
    val accentHex: Long,
    val accentDarkHex: Long,
    val weeklyRewardCoins: Int,
    val weeklyRewardXp: Int,
    val targetWeeklyXp: Int
) {
    BRONZE(0, "Bronz Lig", "Bronze League", "\uD83E\uDD49", 0xFFCD7F32, 0xFF8C4E18, 40, 60, 120),
    SILVER(1, "Gümüş Lig", "Silver League", "\uD83E\uDD48", 0xFFB8C7DC, 0xFF6B7F9A, 70, 90, 240),
    GOLD(2, "Altın Lig", "Gold League", "\uD83E\uDD47", 0xFFF5B942, 0xFFB87A0B, 110, 130, 400),
    EMERALD(3, "Zümrüt Lig", "Emerald League", "\uD83D\uDC8E", 0xFF10B981, 0xFF047857, 160, 180, 650),
    DIAMOND(4, "Elmas Lig", "Diamond League", "\uD83D\uDC51", 0xFF38BDF8, 0xFF0369A1, 240, 260, 950);

    fun nextTier(): LeagueTier? = entries.firstOrNull { it.order == order + 1 }
    fun previousTier(): LeagueTier? = entries.firstOrNull { it.order == order - 1 }

    companion object {
        fun fromRaw(raw: String?): LeagueTier {
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: BRONZE
        }
    }
}

enum class LeagueZone {
    PROMOTION,
    SAFE,
    DEMOTION
}

data class RankedLeagueMember(
    val entry: LeaderboardEntryDoc,
    val rank: Int,
    val effectiveWeeklyXp: Long,
    val zone: LeagueZone,
    val isCurrentUser: Boolean
)

data class PendingLeagueReward(
    val completedWeekId: String,
    val tier: LeagueTier,
    val coinsReward: Int,
    val xpReward: Int,
    val promotedTo: LeagueTier
)

/**
 * Pure Kotlin weekly league calculation engine (UTC ISO-8601 weeks) so rankings,
 * promotion/demotion zones, countdowns, and reward chests stay deterministic and testable.
 */
object WeeklyLeagueLogic {

    private val UTC: TimeZone = TimeZone.getTimeZone("UTC")
    const val MIN_XP_FOR_PROMOTION = 60

    fun currentWeekId(epochMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance(UTC).apply {
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
            timeInMillis = epochMillis
        }
        val year = cal.get(Calendar.YEAR)
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        val month = cal.get(Calendar.MONTH)
        val weekYear = when {
            week == 1 && month == Calendar.DECEMBER -> year + 1
            week >= 52 && month == Calendar.JANUARY -> year - 1
            else -> year
        }
        return String.format(Locale.ROOT, "%04d-W%02d", weekYear, week)
    }

    fun previousWeekId(epochMillis: Long = System.currentTimeMillis()): String {
        return currentWeekId(epochMillis - 7L * 24L * 60L * 60L * 1000L)
    }

    fun remainingMillisInWeek(epochMillis: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance(UTC).apply {
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
            timeInMillis = epochMillis
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, 7)
        }
        return (cal.timeInMillis - epochMillis).coerceAtLeast(0L)
    }

    fun formatCountdown(remainingMillis: Long, isTurkish: Boolean): String {
        val totalMinutes = (remainingMillis / 60_000L).coerceAtLeast(0L)
        val days = totalMinutes / (24L * 60L)
        val hours = (totalMinutes % (24L * 60L)) / 60L
        val minutes = totalMinutes % 60L
        return if (isTurkish) {
            when {
                days > 0 -> "${days}g ${hours}s kaldı"
                hours > 0 -> "${hours}s ${minutes}dk kaldı"
                else -> "${minutes.coerceAtLeast(1L)}dk kaldı"
            }
        } else {
            when {
                days > 0 -> "${days}d ${hours}h left"
                hours > 0 -> "${hours}h ${minutes}m left"
                else -> "${minutes.coerceAtLeast(1L)}m left"
            }
        }
    }

    fun rankEntries(
        entries: List<LeaderboardEntryDoc>,
        currentWeekId: String,
        currentUserId: String
    ): List<RankedLeagueMember> {
        if (entries.isEmpty()) return emptyList()

        val sorted = entries.sortedWith(
            compareByDescending<LeaderboardEntryDoc> { entry ->
                effectiveWeeklyXp(entry, currentWeekId)
            }.thenByDescending { it.totalXp }
                .thenBy { it.nickname.lowercase(Locale.ROOT) }
        )

        val total = sorted.size
        val promotionCut = when {
            total <= 2 -> 1
            else -> ((total * 0.30f).toInt()).coerceAtLeast(1)
        }
        val demotionStartIndex = when {
            total < 5 -> total // No demotion zone in tiny groups
            else -> total - ((total * 0.20f).toInt()).coerceAtLeast(1)
        }

        return sorted.mapIndexed { idx, entry ->
            val weekly = effectiveWeeklyXp(entry, currentWeekId)
            val zone = when {
                idx < promotionCut && weekly > 0L -> LeagueZone.PROMOTION
                idx >= demotionStartIndex -> LeagueZone.DEMOTION
                else -> LeagueZone.SAFE
            }
            RankedLeagueMember(
                entry = entry,
                rank = idx + 1,
                effectiveWeeklyXp = weekly,
                zone = zone,
                isCurrentUser = currentUserId.isNotBlank() && entry.userId == currentUserId
            )
        }
    }

    fun effectiveWeeklyXp(entry: LeaderboardEntryDoc, currentWeekId: String): Long {
        return if (entry.weekId == currentWeekId) {
            entry.weeklyXp.coerceAtLeast(0L)
        } else {
            0L
        }
    }

    fun resolveTierAfterWeek(currentTier: LeagueTier, weeklyXpEarned: Int): LeagueTier {
        return when {
            weeklyXpEarned >= currentTier.targetWeeklyXp -> currentTier.nextTier() ?: currentTier
            weeklyXpEarned >= MIN_XP_FOR_PROMOTION -> currentTier
            else -> currentTier.previousTier() ?: currentTier
        }
    }

    fun buildRewardForPreviousWeek(
        completedWeekId: String,
        lastClaimedWeekId: String,
        earnedTier: LeagueTier,
        lastWeekXp: Int
    ): PendingLeagueReward? {
        if (completedWeekId.isBlank() || completedWeekId == lastClaimedWeekId) return null
        if (lastWeekXp <= 0) return null
        val promotedTo = resolveTierAfterWeek(earnedTier, lastWeekXp)
        return PendingLeagueReward(
            completedWeekId = completedWeekId,
            tier = earnedTier,
            coinsReward = earnedTier.weeklyRewardCoins,
            xpReward = earnedTier.weeklyRewardXp,
            promotedTo = promotedTo
        )
    }

    fun leagueProgressFraction(weeklyXp: Int, currentTier: LeagueTier): Float {
        return (weeklyXp.toFloat() / currentTier.targetWeeklyXp.coerceAtLeast(1)).coerceIn(0f, 1f)
    }
}
