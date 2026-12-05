package com.wenubey.oddech.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.wenubey.oddech.MainActivity
import com.wenubey.oddech.R
import com.wenubey.oddech.core.data.StationRepository
import com.wenubey.oddech.core.designsystem.colors
import com.wenubey.oddech.core.model.AirQualityLevel
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** Home-screen widget: the air quality at the user's favourite stations. */
class OddechWidget : GlanceAppWidget(), KoinComponent {

    private val stations: StationRepository by inject()

    override val sizeMode = SizeMode.Responsive(setOf(SMALL, LARGE))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val all = stations.observeStations().first()
        provideContent {
            GlanceTheme {
                val max = if (LocalSize.current.height >= LARGE.height) 3 else 1
                Content(widgetStations(all, max))
            }
        }
    }

    @Composable
    private fun Content(items: List<WidgetStation>) {
        val context = LocalContext.current
        when {
            items.isEmpty() -> Box(
                contentAlignment = Alignment.Center,
                modifier = GlanceModifier.fillMaxSize().background(GlanceTheme.colors.widgetBackground).cornerRadius(20.dp)
                    .padding(12.dp).clickable(actionStartActivity(openApp(context, null))),
            ) {
                Text(context.getString(R.string.widget_empty), style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 13.sp))
            }
            items.size == 1 -> Single(items.single())
            else -> Column(
                modifier = GlanceModifier.fillMaxSize().background(GlanceTheme.colors.widgetBackground).cornerRadius(20.dp).padding(10.dp),
            ) {
                items.forEach { station ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = GlanceModifier.fillMaxWidth().padding(vertical = 4.dp)
                            .clickable(actionStartActivity(openApp(context, station.id))),
                    ) {
                        Box(GlanceModifier.size(14.dp).cornerRadius(7.dp).background(station.level.colors().fill)) {}
                        Spacer(GlanceModifier.width(8.dp))
                        Column(GlanceModifier.defaultWeight()) {
                            Text(station.name, maxLines = 1, style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Medium))
                            Text(context.getString(station.level.labelRes()), style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 12.sp))
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun Single(station: WidgetStation) {
        val context = LocalContext.current
        val colors = station.level.colors()
        Column(
            verticalAlignment = Alignment.CenterVertically,
            modifier = GlanceModifier.fillMaxSize().background(colors.fill).cornerRadius(20.dp).padding(12.dp)
                .clickable(actionStartActivity(openApp(context, station.id))),
        ) {
            Text(context.getString(station.level.labelRes()), style = TextStyle(color = ColorProvider(colors.onFill), fontSize = 18.sp, fontWeight = FontWeight.Bold))
            Spacer(GlanceModifier.height(2.dp))
            Text(station.name, maxLines = 2, style = TextStyle(color = ColorProvider(colors.onFill.copy(alpha = 0.85f)), fontSize = 12.sp))
        }
    }

    private fun openApp(context: Context, stationId: Int?) = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        stationId?.let { putExtra(MainActivity.EXTRA_STATION_ID, it) }
    }

    private companion object {
        val SMALL = DpSize(110.dp, 48.dp)
        val LARGE = DpSize(180.dp, 130.dp)
    }
}

class OddechWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = OddechWidget()
}

private fun AirQualityLevel.labelRes(): Int = when (this) {
    AirQualityLevel.VERY_GOOD -> R.string.level_very_good
    AirQualityLevel.GOOD -> R.string.level_good
    AirQualityLevel.MODERATE -> R.string.level_moderate
    AirQualityLevel.SUFFICIENT -> R.string.level_sufficient
    AirQualityLevel.BAD -> R.string.level_bad
    AirQualityLevel.VERY_BAD -> R.string.level_very_bad
    AirQualityLevel.NO_DATA -> R.string.level_no_data
}

