package neto.francisco.core.domain

import java.time.LocalDateTime

data class StableVersion(
    val version: String,
    val artifactId: String,
    val artifactDateTime: LocalDateTime,
    val lastModified: LocalDateTime,
)
