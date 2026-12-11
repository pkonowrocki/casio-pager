package app.pkonowrocki.casiopager.protocol

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AlarmRecordTest {
    @Test fun parsesEnabledAndDisabledAlarm() {
        val on = AlarmRecord.parse(byteArrayOf(0x15, 0x40, 0x40, 7, 30))!!
        assertTrue(on.enabled)
        assertEquals(7, on.hour)
        assertEquals(30, on.minute)

        val off = AlarmRecord.parse(byteArrayOf(0x15, 0x00, 0x00, 0, 0))!!
        assertFalse(off.enabled)
        assertEquals(0, off.hour)
        assertEquals(0, off.minute)
    }

    @Test fun updatesAlarmBytesCleanly() {
        val base = AlarmRecord.parse(byteArrayOf(0x15, 0x00, 0x00, 0, 0))!!
        val enabled = base.withAlarm(true, 6, 45)
        assertArrayEquals(byteArrayOf(0x15, 0x40, 0x40, 6, 45), enabled.toPacket())
        val disabled = enabled.withAlarm(false, 6, 45)
        assertArrayEquals(byteArrayOf(0x15, 0x00, 0x00, 0, 0), disabled.toPacket())
    }

    @Test fun rejectsMalformedPackets() {
        assertNull(AlarmRecord.parse(byteArrayOf(0x13, 0x40, 0x40, 7, 0)))
        assertNull(AlarmRecord.parse(byteArrayOf(0x15, 0x40, 0x40, 7)))
        assertNull(AlarmRecord.parse(byteArrayOf(0x15, 0x40, 0x40, 24, 0)))
        assertNull(AlarmRecord.parse(byteArrayOf(0x15, 0x40, 0x40, 7, 60)))
    }

    @Test fun findPhoneEventsAreParsed() {
        assertEquals(true, Replies.findPhoneEvent(byteArrayOf(0x0A, 0x02)))
        assertEquals(false, Replies.findPhoneEvent(byteArrayOf(0x0A, 0x00)))
        assertNull(Replies.findPhoneEvent(byteArrayOf(0x0A, 0x01)))
        assertNull(Replies.findPhoneEvent(byteArrayOf(0x10, 0x02)))
    }
}
