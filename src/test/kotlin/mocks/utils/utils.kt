package mocks.utils

import core.domain.Artifact
import core.domain.Channel
import core.domain.Version
import java.time.Instant

data object Utils {
    fun buildArtifact(
        id: String = "1",
        version: String = "12345",
        channel: String = "STABLE",
        artifactFileName: String? = null,
    ) = Artifact.build(
        id = id,
        version = version,
        artifactDateTime = Instant.now(),
        channel = channel,
        artifactFileName = artifactFileName,
    )
}
