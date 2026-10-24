package br.com.synchro.core.domain

import java.time.LocalDateTime

data class Plugin(
    override val id: String,
    val build: String,
    val dateTime: LocalDateTime,
    override val content: ByteArray? = null
): Artifact(id, content) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Plugin

        if (id != other.id) return false
        if (build != other.build) return false
        if (dateTime != other.dateTime) return false
        if (!content.contentEquals(other.content)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + build.hashCode()
        result = 31 * result + dateTime.hashCode()
        result = 31 * result + (content.contentHashCode())
        return result
    }

    override fun getUrl(): String {
        return "/$id/$build"
    }

    override fun getVersion(): String {
        return build
    }

    override fun getType(): String {
        return "PLUGIN"
    }
}