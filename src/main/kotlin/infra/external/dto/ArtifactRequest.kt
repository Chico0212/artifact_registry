package infra.external.dto

import core.domain.Artifact
import core.domain.Channel
import core.domain.Version
import org.springframework.web.multipart.MultipartFile
import java.time.OffsetDateTime

data class ArtifactRequest(
    val id: String,
    val version: String,
    val file: MultipartFile,
    val channel: String,
    val dateTime: OffsetDateTime
) {
    fun toDomain(): Artifact {
        val originalFilename = file.originalFilename ?: ""
        val extension = if (originalFilename.contains(".")) {
            originalFilename.substringAfterLast(".").lowercase()
        } else {
            ""
        }

        return Artifact.build(
            id = id,
            artifactDateTime = dateTime.toInstant(),
            version = version,
            extension = extension,
            channel = channel,
            artifactFileName = originalFilename,
            type = "TODO()",
        )
    }
}