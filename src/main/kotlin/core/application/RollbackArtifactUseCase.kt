package core.application

import core.domain.Artifact
import core.domain.StableVersion
import core.external.exceptions.ArtifactNotFoundException
import core.external.repositories.ArtifactRepository
import core.external.repositories.StableVersionRepository
import core.external.services.NotificationService
import java.time.Instant

class RollbackArtifactUseCase(
    private val stableVersionRepository: StableVersionRepository,
    private val artifactRepository: ArtifactRepository,
    private val notificationService: NotificationService
) {
    fun rollback(artifact: Artifact): Artifact {
        val currentArtifact = artifactRepository.find(artifact.id, artifact.version.toString())
            ?: throw ArtifactNotFoundException("A versão ${artifact.version} do artefato ${artifact.id} não foi encontrada.")

        val currentStableVersion = StableVersion(
            artifactId = artifact.id,
            version = artifact.version,
            lastModified = Instant.now()
        )

        stableVersionRepository.promote(currentStableVersion)

        notificationService.notify(artifact)

        return currentArtifact
    }
}