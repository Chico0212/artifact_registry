package infra.repositories.models

import core.domain.Artifact
import core.domain.Channel
import core.domain.Version
import java.time.OffsetDateTime

internal data class ArtifactModel(
    val artifactId: String,
    val version: String,
    val objectKey: String,
    val artifactTimestamp: OffsetDateTime,
    val extension: String? = null,
) {
    fun toDomain() = Artifact.build(
        id = artifactId,
        version = version,
        extension = extension,
        artifactDateTime = artifactTimestamp.toInstant(),
        channel = Channel.STABLE.name,
        type = "plugin",
    )
}