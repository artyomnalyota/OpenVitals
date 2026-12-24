package tech.mmarca.openvitals.domain.insights

import com.google.common.truth.Truth.assertThat
import java.time.LocalDateTime
import org.junit.Test

class SleepCoachTest {
    private val now = LocalDateTime.of(2026, 12, 24, 12, 0)
    private fun night(day: Int, fromHour: Long, toHour: Long) = LocalDateTime.of(2026, 12, day, 0, 0).let {
        Night(it.plusHours(fromHour), it.plusHours(toHour))
    }

    @Test
    fun `fewer than three nights give no plan`() {
        assertThat(SleepCoach.plan(listOf(night(23, -1, 7), night(22, -1, 7)), now)).isNull()
    }

    @Test
    fun `steady eight hour nights keep the routine`() {
        val plan = SleepCoach.plan((21..23).map { night(it, -1, 7) }, now)!!
        assertThat(plan.bedtimeMinute).isEqualTo(23 * 60)
        assertThat(plan.tips).containsExactly(SleepTip.KEEP_IT_UP)
    }

    @Test
    fun `a night split by waking up counts as one`() {
        val plan = SleepCoach.plan((21..23).flatMap { listOf(night(it, -1, 3), night(it, 4, 8)) }, now)!!
        assertThat(plan.avgSleepMinutes).isEqualTo(480)
    }

    @Test
    fun `the same night from two devices is not counted twice`() {
        val plan = SleepCoach.plan((21..23).flatMap { listOf(night(it, -1, 7), night(it, -1, 7)) }, now)!!
        assertThat(plan.avgSleepMinutes).isEqualTo(480)
    }
}
