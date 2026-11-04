package core.domain

import core.domain.exceptions.InvalidChannelException

enum class Channel {
    NIGHTLY, BETA, STABLE;

    companion object {
        fun fromEntry(entry: String): Channel {
            return entries.firstOrNull { it.name.equals(entry, ignoreCase = true) }
                ?: throw InvalidChannelException("Canal '$entry' desconhecido")
        }
    }
}