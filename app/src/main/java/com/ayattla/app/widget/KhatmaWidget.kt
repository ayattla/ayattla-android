package com.ayattla.app.widget

import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.ayattla.app.MainActivity
import com.ayattla.app.calc.KhatmaPlan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * «ورد الختمة»: today's pages of the khatma plan and the progress so far. Without a plan it
 * invites to start one. A tap opens the khatma screen.
 */
class KhatmaWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val raw = context.getSharedPreferences("ayat", Context.MODE_PRIVATE).getString("khatma", null)
        val plan = KhatmaPlan.decode(raw)
        val day = plan?.dayOn(LocalDate.now())
        val range = if (plan != null && day != null) plan.range(day) else null
        val done = plan?.completedDays?.size ?: 0
        val todayDone = plan != null && day != null && day in plan.completedDays
        val open = Intent(context, MainActivity::class.java).putExtra("open", "route:khatma")

        val surface = ColorProvider(Color.White, Color(0xFF121D16))
        val ink = ColorProvider(Color(0xFF0F1F17), Color(0xFFEAF2EC))
        val muted = ColorProvider(Color(0xFF5A6B61), Color(0xFFA3B5A9))
        val green = ColorProvider(Color(0xFF23753A), Color(0xFF6BD07F))
        val tint = ColorProvider(Color(0xFFE6F2E9), Color(0xFF16271C))

        val title: String
        val line: String
        when {
            plan == null -> { title = "ابدأ خطة ختمة"; line = "حدد المدة ويقسمها التطبيق وردا يوميا" }
            plan.isFinished -> { title = "تمت الختمة"; line = "تقبل الله منك، ابدأ ختمة جديدة" }
            day == null || day < 1 -> { title = "الختمة تبدأ قريبا"; line = "من صفحة ${plan.startPage}" }
            range == null -> { title = "انتهت أيام الخطة"; line = "أكمل ما بقي من الورد" }
            todayDone -> { title = "أتممت ورد اليوم"; line = "صفحات ${range.first} - ${range.last}" }
            else -> { title = "ورد اليوم"; line = "من صفحة ${range.first} إلى ${range.last}" }
        }

        provideContent {
            Column(
                GlanceModifier.fillMaxSize().cornerRadius(24.dp).background(surface).padding(14.dp).clickable(actionStartActivity(open)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(GlanceModifier.cornerRadius(10.dp).background(tint).padding(horizontal = 8.dp, vertical = 3.dp)) {
                        Text("الختمة", style = TextStyle(color = green, fontSize = 11.sp, fontWeight = FontWeight.Medium))
                    }
                    Spacer(GlanceModifier.defaultWeight())
                    if (plan != null) Text("$done من ${plan.days} يوم", style = TextStyle(color = muted, fontSize = 11.sp))
                }
                Spacer(GlanceModifier.height(8.dp))
                Text(title, style = TextStyle(color = ink, fontSize = 18.sp, fontWeight = FontWeight.Bold), maxLines = 1)
                Text(line, style = TextStyle(color = muted, fontSize = 12.sp), maxLines = 1)
                if (plan != null) {
                    Spacer(GlanceModifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = (done.toFloat() / plan.days).coerceIn(0f, 1f),
                        modifier = GlanceModifier.fillMaxWidth().height(6.dp).cornerRadius(3.dp),
                        color = green, backgroundColor = tint,
                    )
                }
            }
        }
    }

    companion object {
        /** Redraws the widget after the plan changes in the app. */
        fun refresh(context: Context) {
            CoroutineScope(Dispatchers.Default).launch { runCatching { KhatmaWidget().updateAll(context.applicationContext) } }
        }
    }
}

class KhatmaWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = KhatmaWidget()
}
