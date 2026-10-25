package infra.repositories.models

import core.domain.StableVersion
import java.time.OffsetDateTime

internal data class StableVersionModel(
    val artifactId: String,
    val version: String,
    val lastModifiedTimestamp: OffsetDateTime
) {
    fun toDomain() =
        StableVersion(
            artifactId = artifactId,
            version = version,
            lastModified = lastModifiedTimestamp.toInstant()
        )
}
