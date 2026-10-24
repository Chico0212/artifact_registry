package neto.francisco.core.application

import neto.francisco.core.domain.Artifact
import neto.francisco.core.domain.StableVersion
import neto.francisco.core.external.repositories.ArtifactRepository
import neto.francisco.core.external.services.NotificationService
import neto.francisco.core.external.services.ResourceService
import neto.francisco.core.external.exceptions.NullContentException
import neto.francisco.core.external.repositories.StableVersionRepository
import neto.francisco.core.external.services.ArtifactService
import java.time.LocalDateTime

class UpdateArtifactUseCase(
    val notificationService: NotificationService,
    val artifactService: ArtifactService,
    val stableVersionRepository: StableVersionRepository,
    val resourceService: ResourceService
) {
    fun run(artifact: Artifact): Artifact {
        if (artifact.content == null) {
            throw NullContentException("O conteúdo do artefato é nulo, concelando operação!")
        }

        artifactService.update(artifact)

        resourceService.add(artifact)

        stableVersionRepository.update(StableVersion(
            artifact.version,
            artifact.id,
            artifact.dateTime,
            LocalDateTime.now(),
        ))

        notificationService.notify(artifact)

        return artifact
    }
}