package infra.external.dto

import core.domain.Artifact
import java.time.LocalDateTime

data class ArtifactResponse(
    val id: String,
    val dateTime: LocalDateTime,
    val downloadUrl: String,
    val version: String
) {
    companion object {
        fun fromModel(artifact: Artifact, baseUrl: String) = ArtifactResponse(
                id = artifact.id,
                dateTime = LocalDateTime.now(),
                downloadUrl = "$baseUrl/api/artifacts/download/${artifact.id}",
                version = artifact.version.toString(),
            )
    }
}