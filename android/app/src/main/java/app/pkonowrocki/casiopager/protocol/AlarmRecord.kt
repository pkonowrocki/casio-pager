package app.pkonowrocki.casiopager.protocol

/**
 * Watch alarm 1 record (opcode `0x15`, 5 bytes):
 * `15 40 40 HH MM` when enabled; `15 00 00 00 00` when disabled.
 * Read-modify-write preserves any extra trailing bytes if a watch ever sends more than 5.
 */
class AlarmRecord private constructor(private val bytes: ByteArray) {
    val enabled: Boolean get() = (bytes[1].toInt() and 0xFF) != 0
    val hour: Int get() = bytes[3].toInt() and 0xFF
    val minute: Int get() = bytes[4].toInt() and 0xFF

    fun withAlarm(enabled: Boolean, hour: Int, minute: Int): AlarmRecord {
        require(hour in 0..23 && minute in 0..59) { "invalid alarm time" }
        val copy = bytes.copyOf()
        if (enabled) {
            copy[1] = 0x40
            copy[2] = 0x40
            copy[3] = hour.toByte()
            copy[4] = minute.toByte()
        } else {
            copy[1] = 0x00
            copy[2] = 0x00
            copy[3] = 0x00
            copy[4] = 0x00
        }
        return AlarmRecord(copy)
    }

    fun toPacket(): ByteArray = bytes.copyOf()

    override fun equals(other: Any?): Boolean = other is AlarmRecord && bytes.contentEquals(other.bytes)
    override fun hashCode(): Int = bytes.contentHashCode()

    companion object {
        const val OPCODE = 0x15
        private const val MIN_LENGTH = 5

        fun parse(raw: ByteArray): AlarmRecord? {
            if (raw.size < MIN_LENGTH || (raw[0].toInt() and 0xFF) != OPCODE) return null
            val h = raw[3].toInt() and 0xFF
            val m = raw[4].toInt() and 0xFF
            if (h !in 0..23 || m !in 0..59) return null
            return AlarmRecord(raw.copyOf())
        }
    }
}
