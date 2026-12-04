package core.application

import core.domain.Artifact
import core.domain.StableVersion
import core.domain.Version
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
    fun rollback(id: String, version: String): Artifact {
        val currentArtifact = artifactRepository.find(id, version)
            ?: throw ArtifactNotFoundException("A versão $version do artefato $id não foi encontrada.")

        val currentStableVersion = StableVersion(
            artifactId = id,
            version = Version.parse(version),
            lastModified = Instant.now()
        )

        stableVersionRepository.promote(currentStableVersion)

        notificationService.notify(currentArtifact)

        return currentArtifact
    }
}