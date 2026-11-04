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
    fun toDomain() = Artifact(
        id = artifactId,
        version = Version.parse(version),
        extension = extension,
        artifactDateTime = artifactTimestamp.toInstant(),
        channel = Channel.STABLE,
        artifactFileName = "TODO()",
        type = "TODO()",
    )
}