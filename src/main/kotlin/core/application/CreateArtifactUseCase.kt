package br.com.synchro.core.application

import br.com.synchro.core.domain.Artifact
import br.com.synchro.core.external.ArtifactRepository
import br.com.synchro.core.external.NotificationService
import br.com.synchro.core.external.ResourceService
import br.com.synchro.core.external.exceptions.NullContentException

class CreateArtifactUseCase(
    val notificationService: NotificationService,
    val artifactRepository: ArtifactRepository,
    val resourceService: ResourceService
) {
    fun run(artifact: Artifact): String {
        if (artifact.content == null) {
            throw NullContentException("O conteúdo do artefato é nulo, concelando operação!")
        }

        artifactRepository.create(artifact)

        val url = resourceService.add(artifact)

        notificationService.notify(artifact)

        return url
    }
}