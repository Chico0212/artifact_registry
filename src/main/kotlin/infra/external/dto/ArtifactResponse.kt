package infra.external.dto

import core.domain.Artifact
import org.springframework.web.multipart.MultipartFile
import java.time.LocalDateTime

data class ArtifactResponse(
    val id: String,
    val dateTime: LocalDateTime,
    val downloadUrl: String,
)