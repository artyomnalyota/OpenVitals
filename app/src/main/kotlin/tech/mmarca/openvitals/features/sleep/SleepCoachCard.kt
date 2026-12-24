package tech.mmarca.openvitals.features.sleep

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Locale
import kotlin.math.roundToInt
import tech.mmarca.openvitals.R
import tech.mmarca.openvitals.domain.insights.Night
import tech.mmarca.openvitals.domain.insights.SleepCoach
import tech.mmarca.openvitals.domain.insights.SleepTip
import tech.mmarca.openvitals.ui.theme.Spacing

@Composable
internal fun SleepCoachCard(state: SleepUiState) {
    val zone = ZoneId.systemDefault()
    val nights = (state.sessions + state.previousSessions + state.baselineSessions)
        .distinctBy { it.id }
        .map { Night(LocalDateTime.ofInstant(it.startTime, zone), LocalDateTime.ofInstant(it.endTime, zone)) }
    val plan = SleepCoach.plan(nights, LocalDateTime.now(), (state.dailyGoalHours * 60).roundToInt())
    Card(Modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.sm)) {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text(stringResource(R.string.sleep_coach_title), style = MaterialTheme.typography.titleMedium)
            if (plan == null) {
                Text(stringResource(R.string.sleep_coach_need_data))
            } else {
                Text(stringResource(R.string.sleep_coach_schedule, clock(plan.bedtimeMinute), clock(plan.wakeMinute)))
                plan.tips.forEach { tip ->
                    Text(
                        stringResource(
                            when (tip) {
                                SleepTip.SLEEP_LONGER -> R.string.sleep_coach_tip_longer
                                SleepTip.STEADY_BEDTIME -> R.string.sleep_coach_tip_bedtime
                                SleepTip.STEADY_WAKE -> R.string.sleep_coach_tip_wake
                                SleepTip.KEEP_IT_UP -> R.string.sleep_coach_tip_keep
                            },
                        ),
                    )
                }
            }
        }
    }
}

private fun clock(minute: Int) = String.format(Locale.ROOT, "%02d:%02d", minute / 60, minute % 60)
