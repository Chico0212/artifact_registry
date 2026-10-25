package infra.repositories.models

import core.domain.Artifact
import java.time.OffsetDateTime

internal data class ArtifactModel(
    val artifactId: String,
    val version: String,
    val objectKey: String,
    val artifactTimestamp: OffsetDateTime,
    val extension: String? = null,
) {
    fun toDomain() = Artifact(
        id = artifactId,
        version = version,
        extension = extension,
        artifactDateTime = artifactTimestamp.toInstant(),
    )
}