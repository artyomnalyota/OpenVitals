package tech.mmarca.openvitals.domain.insights

import java.time.LocalDateTime
import kotlin.math.abs
import kotlin.math.roundToInt

data class Night(val start: LocalDateTime, val end: LocalDateTime)
enum class SleepTip { SLEEP_LONGER, STEADY_BEDTIME, STEADY_WAKE, KEEP_IT_UP }
data class SleepPlan(val bedtimeMinute: Int, val wakeMinute: Int, val avgSleepMinutes: Int, val tips: List<SleepTip>)

object SleepCoach {
    /** null, если за последние 14 дней меньше 3 ночей. Дневной сон короче 3 часов не учитывается. */
    fun plan(nights: List<Night>, now: LocalDateTime, goalMinutes: Int = 480): SleepPlan? {
        val recent = merge(nights.filter { it.end > now.minusDays(14) && it.end <= now })
            .filter { it.asleep >= 180 }
            .groupBy { it.end.toLocalDate() }.values.map { day -> day.maxBy { it.asleep } }
        if (recent.size < 3) return null
        // время отбоя считаем от полудня, чтобы 23:50 и 00:10 были рядом
        val beds = recent.map { (it.start.hour * 60 + it.start.minute + 720) % 1440 }
        val wakes = recent.map { it.end.hour * 60 + it.end.minute }
        val sleep = recent.map { it.asleep }.average().roundToInt()
        val wake = median(wakes)
        val tips = buildList {
            if (sleep < goalMinutes - 30) add(SleepTip.SLEEP_LONGER)
            if (spread(beds) > 45) add(SleepTip.STEADY_BEDTIME)
            if (spread(wakes) > 45) add(SleepTip.STEADY_WAKE)
        }.take(2).ifEmpty { listOf(SleepTip.KEEP_IT_UP) }
        return SleepPlan(Math.floorMod(wake - goalMinutes, 1440), wake, sleep, tips)
    }
    private class Sleep(val start: LocalDateTime, val end: LocalDateTime, val asleep: Int)

    // куски с перерывом до 2 часов это одна ночь; пересечения (часы и телефон) не считаются дважды
    private fun merge(nights: List<Night>) = nights.sortedBy { it.start }.fold(mutableListOf<Sleep>()) { out, n ->
        val last = out.lastOrNull()
        if (last != null && n.start <= last.end.plusHours(2)) {
            val added = minutes(maxOf(n.start, last.end), n.end).coerceAtLeast(0)
            out[out.lastIndex] = Sleep(last.start, maxOf(last.end, n.end), last.asleep + added)
        } else {
            out.add(Sleep(n.start, n.end, minutes(n.start, n.end)))
        }
        out
    }
    private fun minutes(from: LocalDateTime, to: LocalDateTime) = java.time.Duration.between(from, to).toMinutes().toInt()
    private fun median(v: List<Int>) = v.sorted()[v.size / 2]
    private fun spread(v: List<Int>): Double { val m = median(v); return v.map { abs(it - m) }.average() }
}
