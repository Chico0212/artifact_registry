package core.application

import core.domain.Artifact
import core.domain.StableVersion
import core.external.services.NotificationService
import core.external.services.ResourceService
import core.external.exceptions.NullContentException
import core.external.repositories.StableVersionRepository
import core.external.services.ArtifactService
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