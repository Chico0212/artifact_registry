package mocks.utils

import core.domain.Artifact
import core.domain.Channel
import core.domain.Version
import java.time.Instant

data object Utils {
    fun buildArtifact(
        id: String = "1",
        version: String = "12345",
        channel: Channel = Channel.STABLE,
        extension: String? = "json",
        type: String = "config",
        artifactFileName: String? = null,
    ) = Artifact(
        id = id,
        version = Version.parse(version),
        artifactDateTime = Instant.now(),
        extension = extension,
        type = type,
        channel = channel,
        artifactFileName = artifactFileName,
    )
}
