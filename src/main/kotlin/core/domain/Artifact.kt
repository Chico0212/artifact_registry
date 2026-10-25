package core.domain

import java.time.Instant

data class Artifact(
    val id: String,
    val artifactDateTime: Instant,
    val version: String,
    val extension: String? = null,
) {
    fun objectStorageKey(): String {
        val ext =if (!extension.isNullOrEmpty()) ".$extension"  else ""
        return "${id}/${version}/${id}$ext"
    }
}