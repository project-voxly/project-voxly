package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.CourseRegistry
import com.example.data.LeagueTier
import com.example.data.UserProgress

data class WidgetSnapshot(
    val streak: Int = 1,
    val dailyXp: Int = 0,
    val dailyGoalXp: Int = 50,
    val weeklyXp: Int = 0,
    val totalXp: Int = 0,
    val languageCode: String = "en",
    val languageName: String = "English",
    val flagEmoji: String = "\uD83C\uDDFA\uD83C\uDDF8",
    val leagueTier: String = LeagueTier.BRONZE.name,
    val isTurkishUi: Boolean = true
)

/**
 * Lightweight SharedPreferences bridge keeping both Home Screen Widgets (4x2 & 2x2)
 * updated synchronously whenever DataStore progress changes, with zero extra dependencies.
 */
object WidgetSnapshotBridge {
    private const val PREFS_NAME = "lingohop_widget_snapshot"
    private const val KEY_STREAK = "streak"
    private const val KEY_DAILY_XP = "daily_xp"
    private const val KEY_DAILY_GOAL = "daily_goal"
    private const val KEY_WEEKLY_XP = "weekly_xp"
    private const val KEY_TOTAL_XP = "total_xp"
    private const val KEY_LANG_CODE = "lang_code"
    private const val KEY_LANG_NAME = "lang_name"
    private const val KEY_FLAG = "flag"
    private const val KEY_LEAGUE = "league"
    private const val KEY_IS_TR = "is_tr"

    const val EXTRA_WIDGET_DESTINATION = "extra_widget_destination"
    const val DEST_LEARN = "learn"
    const val DEST_MASCOT = "mascot"
    const val DEST_LEAGUE = "league"

    fun saveFromProgress(context: Context, progress: UserProgress) {
        val meta = CourseRegistry.getMeta(progress.selectedLanguageCode)
        val snapshot = WidgetSnapshot(
            streak = progress.dailyStreak.coerceAtLeast(1),
            dailyXp = progress.dailyXpToday.coerceAtLeast(0),
            dailyGoalXp = progress.dailyGoalXp.coerceAtLeast(20),
            weeklyXp = progress.weeklyXp.coerceAtLeast(0),
            totalXp = progress.totalXp.coerceAtLeast(0),
            languageCode = progress.selectedLanguageCode,
            languageName = meta?.nativeName ?: meta?.languageName ?: "English",
            flagEmoji = meta?.flagEmoji ?: "\uD83C\uDDFA\uD83C\uDDF8",
            leagueTier = progress.leagueTier,
            isTurkishUi = progress.appUiLanguage.equals("tr", ignoreCase = true)
        )
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_STREAK, snapshot.streak)
            .putInt(KEY_DAILY_XP, snapshot.dailyXp)
            .putInt(KEY_DAILY_GOAL, snapshot.dailyGoalXp)
            .putInt(KEY_WEEKLY_XP, snapshot.weeklyXp)
            .putInt(KEY_TOTAL_XP, snapshot.totalXp)
            .putString(KEY_LANG_CODE, snapshot.languageCode)
            .putString(KEY_LANG_NAME, snapshot.languageName)
            .putString(KEY_FLAG, snapshot.flagEmoji)
            .putString(KEY_LEAGUE, snapshot.leagueTier)
            .putBoolean(KEY_IS_TR, snapshot.isTurkishUi)
            .apply()
        refreshAllWidgets(context.applicationContext)
    }

    fun load(context: Context): WidgetSnapshot {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return WidgetSnapshot(
            streak = prefs.getInt(KEY_STREAK, 1).coerceAtLeast(1),
            dailyXp = prefs.getInt(KEY_DAILY_XP, 0).coerceAtLeast(0),
            dailyGoalXp = prefs.getInt(KEY_DAILY_GOAL, 50).coerceAtLeast(20),
            weeklyXp = prefs.getInt(KEY_WEEKLY_XP, 0).coerceAtLeast(0),
            totalXp = prefs.getInt(KEY_TOTAL_XP, 0).coerceAtLeast(0),
            languageCode = prefs.getString(KEY_LANG_CODE, "en").orEmpty().ifBlank { "en" },
            languageName = prefs.getString(KEY_LANG_NAME, "English").orEmpty().ifBlank { "English" },
            flagEmoji = prefs.getString(KEY_FLAG, "\uD83C\uDDFA\uD83C\uDDF8").orEmpty().ifBlank { "\uD83C\uDDFA\uD83C\uDDF8" },
            leagueTier = prefs.getString(KEY_LEAGUE, LeagueTier.BRONZE.name).orEmpty().ifBlank { LeagueTier.BRONZE.name },
            isTurkishUi = prefs.getBoolean(KEY_IS_TR, true)
        )
    }

    fun refreshAllWidgets(context: Context) {
        val appContext = context.applicationContext
        val manager = AppWidgetManager.getInstance(appContext) ?: return
        val wideIds = manager.getAppWidgetIds(ComponentName(appContext, LingoHopWidgetProvider::class.java))
        if (wideIds.isNotEmpty()) {
            wideIds.forEach { id -> LingoHopWidgetProvider.updateWidget(appContext, manager, id) }
        }
        val compactIds = manager.getAppWidgetIds(ComponentName(appContext, LingoHopCompactWidgetProvider::class.java))
        if (compactIds.isNotEmpty()) {
            compactIds.forEach { id -> LingoHopCompactWidgetProvider.updateWidget(appContext, manager, id) }
        }
    }

    fun buildLaunchIntent(context: Context, destination: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_WIDGET_DESTINATION, destination)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

/**
 * Wide 4x2 frosted obsidian-glass LingoHop Home Screen Widget showing streak,
 * weekly XP, league badge, daily goal bar, and one-tap shortcuts to Learn & Hoppy Tutor.
 */
class LingoHopWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { appWidgetId ->
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val snap = WidgetSnapshotBridge.load(context)
            val league = LeagueTier.fromRaw(snap.leagueTier)
            val goalPct = ((snap.dailyXp.toFloat() / snap.dailyGoalXp.coerceAtLeast(1)) * 100f)
                .toInt()
                .coerceIn(0, 100)

            val views = RemoteViews(context.packageName, R.layout.widget_lingohop_wide)
            views.setTextViewText(R.id.widget_lang_badge, "${snap.flagEmoji} ${snap.languageName}")
            views.setTextViewText(
                R.id.widget_league_badge,
                "${league.emoji} ${if (snap.isTurkishUi) league.labelTr else league.labelEn}"
            )
            views.setTextViewText(R.id.widget_streak_value, "${snap.streak}")
            views.setTextViewText(
                R.id.widget_streak_label,
                if (snap.isTurkishUi) "GÜN SERİ" else "DAY STREAK"
            )
            views.setTextViewText(R.id.widget_xp_value, "${snap.weeklyXp}")
            views.setTextViewText(
                R.id.widget_xp_label,
                if (snap.isTurkishUi) "HAFTALIK XP" else "WEEKLY XP"
            )
            views.setTextViewText(
                R.id.widget_goal_text,
                if (snap.isTurkishUi) {
                    "Günlük Hedef: ${snap.dailyXp}/${snap.dailyGoalXp} XP"
                } else {
                    "Daily Goal: ${snap.dailyXp}/${snap.dailyGoalXp} XP"
                }
            )
            views.setProgressBar(R.id.widget_goal_progress, 100, goalPct, false)
            views.setTextViewText(
                R.id.widget_btn_learn,
                if (snap.isTurkishUi) "DEVAM ET" else "CONTINUE"
            )
            views.setTextViewText(
                R.id.widget_btn_tutor,
                if (snap.isTurkishUi) "ÖZEL DERS" else "TUTOR"
            )

            views.setOnClickPendingIntent(
                R.id.widget_root,
                WidgetSnapshotBridge.buildLaunchIntent(context, WidgetSnapshotBridge.DEST_LEARN, 101)
            )
            views.setOnClickPendingIntent(
                R.id.widget_btn_learn,
                WidgetSnapshotBridge.buildLaunchIntent(context, WidgetSnapshotBridge.DEST_LEARN, 102)
            )
            views.setOnClickPendingIntent(
                R.id.widget_btn_tutor,
                WidgetSnapshotBridge.buildLaunchIntent(context, WidgetSnapshotBridge.DEST_MASCOT, 103)
            )
            views.setOnClickPendingIntent(
                R.id.widget_league_badge,
                WidgetSnapshotBridge.buildLaunchIntent(context, WidgetSnapshotBridge.DEST_LEAGUE, 104)
            )

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}

/**
 * Compact 2x2 frosted crystal LingoHop Home Screen Widget for streak & daily progress at a glance.
 */
class LingoHopCompactWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { appWidgetId ->
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val snap = WidgetSnapshotBridge.load(context)
            val league = LeagueTier.fromRaw(snap.leagueTier)
            val goalPct = ((snap.dailyXp.toFloat() / snap.dailyGoalXp.coerceAtLeast(1)) * 100f)
                .toInt()
                .coerceIn(0, 100)

            val views = RemoteViews(context.packageName, R.layout.widget_lingohop_compact)
            views.setTextViewText(R.id.widget_compact_flag, "${snap.flagEmoji} ${league.emoji}")
            views.setTextViewText(R.id.widget_compact_streak, "\uD83D\uDD25 ${snap.streak}")
            views.setTextViewText(
                R.id.widget_compact_label,
                if (snap.isTurkishUi) "Günlük Seri" else "Day Streak"
            )
            views.setTextViewText(
                R.id.widget_compact_xp,
                "${snap.dailyXp}/${snap.dailyGoalXp} XP"
            )
            views.setProgressBar(R.id.widget_compact_progress, 100, goalPct, false)
            views.setOnClickPendingIntent(
                R.id.widget_compact_root,
                WidgetSnapshotBridge.buildLaunchIntent(context, WidgetSnapshotBridge.DEST_LEARN, 201)
            )

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
