package infra.external.dto

import core.domain.Artifact
import org.springframework.web.multipart.MultipartFile
import java.time.OffsetDateTime

data class ArtifactRequest(
    val id: String,
    val version: String,
    val file: MultipartFile,
    val dateTime: OffsetDateTime
) {
    fun toDomain(): Artifact {
        val originalFilename = file.originalFilename ?: ""
        val extension = if (originalFilename.contains(".")) {
            originalFilename.substringAfterLast(".").lowercase()
        } else {
            ""
        }

        return Artifact(
            id = id,
            artifactDateTime = dateTime.toInstant(),
            version = version,
            extension = extension
        )
    }
}