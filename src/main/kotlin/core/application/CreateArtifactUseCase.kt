package br.com.synchro.core.application

import br.com.synchro.core.domain.Artifact
import br.com.synchro.core.domain.StableVersion
import br.com.synchro.core.external.services.NotificationService
import br.com.synchro.core.external.services.ResourceService
import br.com.synchro.core.external.exceptions.NullContentException
import br.com.synchro.core.external.repositories.StableVersionRepository
import br.com.synchro.core.external.services.ArtifactService
import java.time.LocalDateTime

class CreateArtifactUseCase(
    val notificationService: NotificationService,
    val artifactService: ArtifactService,
    val stableVersionRepository: StableVersionRepository,
    val resourceService: ResourceService
) {
    fun run(artifact: Artifact): Artifact {
        if (artifact.content == null) {
            throw NullContentException("O conteúdo do artefato é nulo, concelando operação!")
        }

        artifactService.create(artifact)

        stableVersionRepository.create(StableVersion(
            artifact.version,
            artifact.id,
            artifact.dateTime,
            LocalDateTime.now()
        ))

        resourceService.add(artifact)

        notificationService.notify(artifact)

        return artifact
    }
}