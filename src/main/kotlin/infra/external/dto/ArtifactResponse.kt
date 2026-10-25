package infra.external.dto

import java.time.LocalDateTime

data class ArtifactResponse(
    val id: String,
    val dateTime: LocalDateTime,
    val downloadUrl: String,
)