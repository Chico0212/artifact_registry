package infra.repositories.models

import core.domain.Artifact
import core.domain.Channel
import java.time.OffsetDateTime

internal data class ArtifactModel(
    val artifactId: String,
    val version: String,
    val objectKey: String,
    val artifactTimestamp: OffsetDateTime,
) {
    fun toDomain() = Artifact.build(
        id = artifactId,
        version = version,
//        extension = extension,
        artifactDateTime = artifactTimestamp.toInstant(),
        channel = Channel.STABLE.name,
//        type = "plugin",
        objectKey = objectKey,
    )
}