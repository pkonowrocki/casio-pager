package app.pkonowrocki.casiopager.engine

import app.pkonowrocki.casiopager.model.*
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

private val DAY = LocalDateTime.of(2026, 12, 11, 14, 0)

class AlertEngineExtensionsTest {
    private fun msg(sender: String = "Anna", app: String = "whatsapp", ts: Long = 1) =
        IncomingEvent(app, sender, "k1", ts, isGroup = false, isCall = false)

    private fun call(sender: String = "Anna") =
        IncomingEvent("call", sender, "c1", 0, isGroup = false, isCall = true)

    @Test fun screenUnlockedSkipsRegularMessageWhenEnabled() {
        val e = AlertEngine()
        val s = Settings(rules = listOf(Rule("whatsapp", "Anna")), skipWhenScreenOn = true)
        assertEquals(Decision.Ignore, e.decide(msg(ts = 1), s, DAY, 0, screenUnlocked = true))
        assertEquals("screen-on", e.lastIgnoreReason)
        assertEquals(Decision.Beep, e.decide(msg(ts = 2), s, DAY, 1_000, screenUnlocked = false))
    }

    @Test fun vipAlwaysBeepAndCallsBypassScreenOnAndSnooze() {
        val e = AlertEngine()
        val s = Settings(
            rules = listOf(Rule("whatsapp", "Anna", alwaysBeep = true), Rule("call", "Anna")),
            skipWhenScreenOn = true,
        )
        assertEquals(Decision.Beep, e.decide(msg(ts = 1), s, DAY, 0, screenUnlocked = true, snoozed = true))
        assertEquals(Decision.Beep, e.decide(call(), s, DAY, 100_000, screenUnlocked = true, snoozed = true))
    }

    @Test fun snoozeSuppressesRegularAlerts() {
        val e = AlertEngine()
        val s = Settings(rules = listOf(Rule("whatsapp", "Anna")))
        assertEquals(Decision.Ignore, e.decide(msg(ts = 1), s, DAY, 0, snoozed = true))
        assertEquals("snoozed", e.lastIgnoreReason)
    }

    @Test fun beepPatternCountComesFromRuleAndClamps() {
        val e = AlertEngine()
        val s = Settings(rules = listOf(Rule("whatsapp", "Anna", beeps = 3)))
        assertEquals(Decision.Beep, e.decide(msg(ts = 1), s, DAY, 0))
        assertEquals(3, e.lastBeepCount)
    }
}
