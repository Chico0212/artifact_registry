package infra.controllers

import core.application.DownloadArtifactUseCase
import core.application.FindArtifactMetadataUseCase
import core.application.RollbackArtifactUseCase
import infra.external.dto.ArtifactRequest
import infra.external.dto.ArtifactResponse
import core.application.UploadArtifactUseCase
import core.domain.Version
import infra.external.dto.ArtifactRollbackRequest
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
import org.springframework.web.bind.annotation.PutMapping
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
    private val rollbackArtifactUseCase: RollbackArtifactUseCase,
    private val findArtifactMetadataUseCase: FindArtifactMetadataUseCase,
    @Value($$"${app.base-url}") private val baseUrl: String
) {

    @PostMapping(consumes = ["multipart/form-data"])
    fun createArtifact(@ModelAttribute request: ArtifactRequest): ResponseEntity<ArtifactResponse> {
        val artifact = request.toDomain()
        val content = request.file.bytes

        uploadArtifactUseCase.upload(artifact, content)

        val artifactResponse = ArtifactResponse.fromModel(artifact, baseUrl)

        return ResponseEntity.status(HttpStatus.CREATED).body(artifactResponse)
    }

    @GetMapping("/download/{artifactId}", produces = ["multipart/form-data"])
    fun downloadArtifact(
        @PathVariable artifactId: String,
        @RequestParam(required = false) version: String?,
    ): ResponseEntity<InputStreamResource> {
        val file = downloadArtifactUseCase.download(artifactId, version?.let { Version.parse(it) })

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

    @PutMapping("/rollback")
    fun rollbackArtifact(@ModelAttribute request: ArtifactRollbackRequest): ResponseEntity<ArtifactResponse> {
        val artifact = rollbackArtifactUseCase.rollback(request.id, request.version)

        val response = ArtifactResponse(
            id = artifact.id,
            dateTime = LocalDateTime.now(),
            downloadUrl = artifact.objectStorageKey(),
            version = artifact.version.toString()
        )
        return ResponseEntity.ok().body(response)
    }

    @GetMapping
    fun listAllArtifacts(): ResponseEntity<List<ArtifactResponse>> {
        val response = findArtifactMetadataUseCase.listArtifacts().map { artifact ->
            ArtifactResponse.fromModel(artifact, baseUrl)
        }

        return ResponseEntity.ok().body(response)
    }

    @GetMapping("/{artifactId}")
    fun findArtifactMetadata(@PathVariable artifactId: String): ResponseEntity<ArtifactResponse> {
        val artifact = findArtifactMetadataUseCase.findArtifactMetadata(artifactId)
        return ResponseEntity.ok().body(ArtifactResponse.fromModel(artifact, baseUrl))
    }

    @GetMapping("/versions/{artifactId}")
    fun findArtifactVersionsMetadata(@PathVariable artifactId: String): ResponseEntity<List<ArtifactResponse>> {
        val versions = findArtifactMetadataUseCase.findArtifactVersionsMetadata(artifactId)
        return ResponseEntity.ok().body(versions.map { ArtifactResponse.fromModel(it, baseUrl) })
    }
}