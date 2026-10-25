package core.application

import core.domain.Artifact
import core.domain.StableVersion
import core.external.exceptions.NullContentException
import core.external.services.NotificationService
import core.external.services.ResourceService
import core.external.repositories.ArtifactRepository
import core.external.repositories.StableVersionRepository
import java.time.Instant

class UploadArtifactUseCase(
    val notificationService: NotificationService,
    val artifactRepository: ArtifactRepository,
    val stableVersionRepository: StableVersionRepository,
    val resourceService: ResourceService
) {
    fun run(artifact: Artifact, content: ByteArray): Artifact {
        if (content.isEmpty()) {
            throw NullContentException("O artefato ${artifact.id} tem conteúdo vazio, favor validar!")
        }

        artifactRepository.add(artifact)

        stableVersionRepository.promote(StableVersion(
            artifact.version,
            artifact.id,
            Instant.now()
        ))

        resourceService.put(artifact, content)

        notificationService.notify(artifact)

        return artifact
    }
}