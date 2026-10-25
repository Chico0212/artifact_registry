package infra.controllers

import infra.external.dto.ArtifactRequest
import infra.external.dto.ArtifactResponse
import core.application.UploadArtifactUseCase
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDateTime

@RestController
@RequestMapping("/api/artifacts")
class ArtifactController(
    private val uploadArtifactUseCase: UploadArtifactUseCase,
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
    fun downloadArtifact(@ModelAttribute request: ArtifactRequest): ResponseEntity<ArtifactResponse> {
        return ResponseEntity.status(HttpStatus.ACCEPTED).build()
    }
}