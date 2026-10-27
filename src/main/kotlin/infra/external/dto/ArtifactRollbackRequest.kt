package infra.external.dto

import core.domain.Artifact
import java.time.OffsetDateTime

data class ArtifactRollbackRequest(
    val id: String,
    val version: String,
    val dateTime: OffsetDateTime
) {
    fun toDomain(): Artifact =
        Artifact(
            id = id,
            version = version,
            artifactDateTime = dateTime.toInstant()
        )
}