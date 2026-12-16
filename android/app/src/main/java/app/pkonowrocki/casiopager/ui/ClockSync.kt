package app.pkonowrocki.casiopager.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.pkonowrocki.casiopager.Pager
import app.pkonowrocki.casiopager.R
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.coroutines.launch

enum class SyncDay { TODAY, YESTERDAY, EARLIER }

/** Which day the sync fell on, relative to [today]. Pure, so it is unit-tested. */
fun syncDay(sync: LocalDate, today: LocalDate): SyncDay = when (sync) {
    today -> SyncDay.TODAY
    today.minusDays(1) -> SyncDay.YESTERDAY
    else -> SyncDay.EARLIER
}

private val TIME = DateTimeFormatter.ofPattern("HH:mm")
private val DATE = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)

/** The app writes the watch's time in every session, including the four automatic windows, so this shows it is still working. */
@Composable
fun ClockSyncLine() {
    val ms by Pager.lastClockSyncMs.collectAsStateWithLifecycle()
    val zone = ZoneId.systemDefault()
    val text = ms?.let {
        val at = Instant.ofEpochMilli(it).atZone(zone)
        val time = TIME.format(at)
        when (syncDay(at.toLocalDate(), LocalDate.now(zone))) {
            SyncDay.TODAY -> stringResource(R.string.clock_sync_today, time)
            SyncDay.YESTERDAY -> stringResource(R.string.clock_sync_yesterday, time)
            SyncDay.EARLIER -> stringResource(R.string.clock_sync_date, DATE.format(at), time)
        }
    } ?: stringResource(R.string.clock_sync_never)
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** Shows the last clock sync and lets the user push the phone's current time to the watch on demand. */
@Composable
fun ClockSyncCard(held: Boolean) {
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(held) { if (!held) note = null }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.clock_sync_title), style = MaterialTheme.typography.titleMedium)
            ClockSyncLine()
            OutlinedButton(enabled = held && !busy, onClick = {
                scope.launch {
                    busy = true
                    val ok = Pager.control?.syncTime() == true
                    note = if (ok) R.string.clock_sync_ok else R.string.clock_sync_fail
                    busy = false
                }
            }) { Text(stringResource(if (busy) R.string.clock_sync_syncing else R.string.clock_sync_action)) }
            Text(
                stringResource(note ?: if (held) R.string.clock_sync_hint else R.string.available_when_linked),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
