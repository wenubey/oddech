package com.wenubey.oddech.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wenubey.oddech.core.designsystem.generated.resources.Res
import com.wenubey.oddech.core.designsystem.generated.resources.status_offline
import com.wenubey.oddech.core.designsystem.generated.resources.status_retry
import com.wenubey.oddech.core.model.AirQualityLevel
import org.jetbrains.compose.resources.stringResource

/** Compact pill: coloured dot + level name. Used in lists and per-pollutant rows. */
@Composable
fun LevelBadge(level: AirQualityLevel, modifier: Modifier = Modifier) {
    val colors = level.colors()
    Surface(
        shape = CircleShape,
        color = colors.fill,
        contentColor = colors.onFill,
        modifier = modifier,
    ) {
        Text(
            text = level.label(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

/** A round marker with the level number, for places where a pill would be too wide. */
@Composable
fun LevelDot(level: AirQualityLevel, modifier: Modifier = Modifier) {
    val colors = level.colors()
    val text = if (level == AirQualityLevel.NO_DATA) "–" else (level.value + 1).toString()
    val description = level.label()
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(36.dp)
            .background(colors.fill, CircleShape)
            .semantics { contentDescription = description },
    ) {
        Text(
            text,
            color = colors.onFill,
            style = MaterialTheme.typography.titleSmall.tabular(),
            modifier = Modifier.clearAndSetSemantics { },
        )
    }
}

/** The big headline card of a station: level name on its own colour. */
@Composable
fun IndexHero(level: AirQualityLevel, subtitle: String, modifier: Modifier = Modifier) {
    val colors = level.colors()
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = colors.fill,
        contentColor = colors.onFill,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(level.label(), style = MaterialTheme.typography.displayMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

/** Shown when a refresh failed but cached data is still on screen. */
@Composable
fun OfflineBanner(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        ) {
            Text(stringResource(Res.string.status_offline), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            TextButton(onClick = onRetry) { Text(stringResource(Res.string.status_retry)) }
        }
    }
}

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(horizontal = 4.dp, vertical = 8.dp).semantics { heading() },
    )
}
