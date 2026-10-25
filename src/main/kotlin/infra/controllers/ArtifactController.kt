package infra.controllers

import core.application.DownloadArtifactUseCase
import infra.external.dto.ArtifactRequest
import infra.external.dto.ArtifactResponse
import core.application.UploadArtifactUseCase
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.InputStreamResource
import org.springframework.http.ContentDisposition
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.MediaTypeFactory
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.nio.charset.StandardCharsets
import java.time.LocalDateTime

@RestController
@RequestMapping("/api/artifacts")
class ArtifactController(
    private val uploadArtifactUseCase: UploadArtifactUseCase,
    private val downloadArtifactUseCase: DownloadArtifactUseCase,
    @Value($$"${app.base-url}") private val baseUrl: String
) {

    @PostMapping(consumes = ["multipart/form-data"])
    fun createArtifact(@ModelAttribute request: ArtifactRequest): ResponseEntity<ArtifactResponse> {
        val artifact = request.toDomain()
        val content = request.file.bytes

        uploadArtifactUseCase.run(artifact, content)

        val artifactResponse = ArtifactResponse(
            artifact.id,
            LocalDateTime.now(),
            "$baseUrl/api/artifacts/download/${artifact.id}",
        )

        return ResponseEntity.status(HttpStatus.CREATED).body(artifactResponse)
    }

    @GetMapping("/download/{artifactId}", produces = ["multipart/form-data"])
    fun downloadArtifact(
        @PathVariable artifactId: String,
        @RequestParam(required = false) version: String?,
    ): ResponseEntity<InputStreamResource> {
        val file = downloadArtifactUseCase.run(artifactId, version)

        val disposition = ContentDisposition.attachment()
            .filename(file.fileName, StandardCharsets.UTF_8)
            .build()

        return file.content.inputStream().use { stream ->
            ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaTypeFactory.getMediaType(file.fileName).orElse(MediaType.APPLICATION_OCTET_STREAM))
                .contentLength(file.size)
                .body(InputStreamResource(stream))
        }
    }
}