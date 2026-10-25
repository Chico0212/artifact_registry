package core.domain

import java.time.Instant

data class StableVersion(
    val version: String,
    val artifactId: String,
    val lastModified: Instant,
)
