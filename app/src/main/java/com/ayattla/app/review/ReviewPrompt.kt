package com.ayattla.app.review

import android.app.Activity
import android.content.Context
import com.ayattla.app.data.Stats
import com.google.android.play.core.review.ReviewManagerFactory
import java.time.LocalDate

/**
 * Google Play rating sheet only after real use: on the 7th distinct day the app was opened,
 * then at most once every 120 days. Play itself still decides whether to show it.
 */
object ReviewPrompt {
    fun onResume(activity: Activity) {
        val sp = activity.getSharedPreferences("review", Context.MODE_PRIVATE)
        val today = LocalDate.now().toEpochDay()
        if (sp.getLong("lastDay", -1) != today) sp.edit().putLong("lastDay", today).putInt("days", sp.getInt("days", 0) + 1).apply()
        if (sp.getInt("days", 0) < 7 || today - sp.getLong("askedDay", -1000) < 120) return
        val window = activity.window?.decorView ?: return
        window.postDelayed({
            if (activity.isFinishing || activity.isDestroyed || !activity.hasWindowFocus()) return@postDelayed
            sp.edit().putLong("askedDay", today).apply()
            val m = ReviewManagerFactory.create(activity)
            m.requestReviewFlow().addOnCompleteListener { t ->
                if (t.isSuccessful && !activity.isFinishing) {
                    m.launchReviewFlow(activity, t.result)
                    runCatching { Stats.event(activity, "review_prompt") }
                }
            }
        }, 20_000)
    }
}
