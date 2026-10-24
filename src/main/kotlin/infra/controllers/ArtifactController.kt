package infra.controllers

import infra.external.dto.ArtifactRequest
import infra.external.dto.ArtifactResponse
import core.application.CreateArtifactUseCase
import core.application.UpdateArtifactUseCase
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDateTime

@RestController
@RequestMapping("/api/artifacts")
class ArtifactController(
    private val createArtifactUseCase: CreateArtifactUseCase,
    private val updateArtifactUseCase: UpdateArtifactUseCase,
    @Value($$"${app.base-url}") private val baseUrl: String
) {

    @PostMapping(consumes = ["multipart/form-data"])
    fun createArtifact(@ModelAttribute request: ArtifactRequest): ResponseEntity<ArtifactResponse> {
        val artifact = request.toDomain()

        createArtifactUseCase.run(artifact)

        val artifactResponse = ArtifactResponse(
            artifact.id,
            LocalDateTime.now(),
            "$baseUrl/api/download/${artifact.id}",
        )

        return ResponseEntity.status(HttpStatus.CREATED).body(artifactResponse)
    }
}