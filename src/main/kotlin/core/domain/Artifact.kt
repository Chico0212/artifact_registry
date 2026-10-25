package core.domain

import java.time.LocalDateTime

data class Artifact(
    val id: String,
    val content: ByteArray? = null,
    val dateTime: LocalDateTime,
    val version: String,
    val extension: String? = null,
) {
    fun getObjectStorageKey(): String {
        val ext =if (extension.isNullOrEmpty()) ".$extension"  else ""
        return "${id}/${version}/${id}$ext"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Artifact

        if (id != other.id) return false
        if (!content.contentEquals(other.content)) return false
        if (dateTime != other.dateTime) return false
        if (version != other.version) return false
        if (extension != other.extension) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + (content?.contentHashCode() ?: 0)
        result = 31 * result + dateTime.hashCode()
        result = 31 * result + version.hashCode()
        result = 31 * result + extension.hashCode()
        return result
    }
}