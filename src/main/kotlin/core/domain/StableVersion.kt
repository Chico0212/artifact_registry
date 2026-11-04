package core.domain

import java.time.Instant

data class StableVersion(
    val version: Version,
    val artifactId: String,
    val lastModified: Instant,
)
