package core.domain

import java.time.Instant

data class Artifact(
    val id: String,
    val artifactDateTime: Instant,
    val version: String,
    val extension: String? = null,
    val type: String,
    val promote: Boolean = true,
) {

    fun objectStorageKey(): String {
        val ext =if (!extension.isNullOrEmpty()) ".${extension.replace(".", "")}"  else ""
        return "${id.replace("/", "")}/${version}/${id}$ext"
    }
}