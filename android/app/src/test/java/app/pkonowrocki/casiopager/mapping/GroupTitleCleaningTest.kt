package app.pkonowrocki.casiopager.mapping

import app.pkonowrocki.casiopager.engine.AlertEngine
import app.pkonowrocki.casiopager.model.Decision
import app.pkonowrocki.casiopager.model.GroupRule
import app.pkonowrocki.casiopager.model.IncomingEvent
import app.pkonowrocki.casiopager.model.Settings
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GroupTitleCleaningTest {
    @Test fun stripsWhatsAppUnreadCountSuffixesAcrossLanguages() {
        assertEquals("Rodzina", NotificationMapper.cleanGroupTitle("Rodzina (2 wiadomości)"))
        assertEquals("Rodzina", NotificationMapper.cleanGroupTitle("Rodzina (14 wiadomości)"))
        assertEquals("Family", NotificationMapper.cleanGroupTitle("Family (5 messages)"))
        assertEquals("Team", NotificationMapper.cleanGroupTitle("Team (12 new messages)"))
        assertEquals("Familie", NotificationMapper.cleanGroupTitle("Familie (3 Nachrichten)"))
    }

    @Test fun preservesLegitimateParentheticals() {
        assertEquals("Grupa (2026)", NotificationMapper.cleanGroupTitle("Grupa (2026)"))
        assertEquals("Dom (Warszawa)", NotificationMapper.cleanGroupTitle("Dom (Warszawa)"))
        assertNull(NotificationMapper.cleanGroupTitle("   "))
        assertNull(NotificationMapper.cleanGroupTitle(null))
    }

    @Test fun alertEngineMatchesGroupEvenIfCountSuffixIsPresent() {
        val e = AlertEngine()
        val s = Settings(groupRules = listOf(GroupRule("whatsapp", "Rodzina")))
        val incoming = IncomingEvent(
            app = "whatsapp", sender = "Anna", conversationKey = "k1", timestampMs = 1L,
            isGroup = true, isCall = false, groupTitle = "Rodzina (14 wiadomości)",
        )
        assertEquals(Decision.Beep, e.decide(incoming, s, LocalDateTime.of(2026, 12, 11, 20, 0), 0))
    }
}
