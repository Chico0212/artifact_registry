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

        return Artifact(
            id = id,
            artifactDateTime = dateTime.toInstant(),
            version = Version.parse(version),
            extension = extension,
            channel = Channel.valueOf(channel),
            artifactFileName = originalFilename,
            type = "TODO()",
        )
    }
}