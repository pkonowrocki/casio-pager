package app.pkonowrocki.casiopager.storage

import app.pkonowrocki.casiopager.model.*
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsCodecExtensionsTest {
    @Test fun newFieldsRoundTripAndOldJsonLoadsWithDefaults() {
        val s = Settings(
            rules = listOf(Rule("whatsapp", "Anna", alwaysBeep = true, beeps = 3)),
            appRules = listOf(AppRule("telegram", AppMode.EVERYONE, alwaysBeep = false, beeps = 2)),
            skipWhenScreenOn = true,
            notifyOnDisconnect = true,
            watchButtonAction = WatchButtonAction.MEDIA_PLAY_PAUSE,
            onboarded = true,
        )
        val decoded = SettingsCodec.decode(SettingsCodec.encode(s))
        assertEquals(s, decoded)

        val old = SettingsCodec.decode("""{"rules":[{"app":"sms","sender":"Bob"}]}""")
        assertEquals(false, old.skipWhenScreenOn)
        assertEquals(false, old.notifyOnDisconnect)
        assertEquals(WatchButtonAction.FIND_PHONE, old.watchButtonAction)
        assertEquals(1, old.rules.single().beeps)
    }
}
