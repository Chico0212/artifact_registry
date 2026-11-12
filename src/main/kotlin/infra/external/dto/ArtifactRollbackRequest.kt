package infra.external.dto

import core.domain.Artifact
import core.domain.Channel
import core.domain.Version
import java.time.OffsetDateTime

data class ArtifactRollbackRequest(
    val id: String,
    val version: String,
    val dateTime: OffsetDateTime
) {
    fun toDomain(): Artifact =
        Artifact.build(
            id = id,
            version = version,
            artifactDateTime = dateTime.toInstant(),
            channel = "STABLE",
            artifactFileName = null,
            extension = null,
            type = ""
        )
}