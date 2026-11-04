package core.application

import core.domain.Artifact
import core.domain.StableVersion
import core.external.exceptions.ArtifactContentNotFound
import core.external.exceptions.DuplicateArtifactException
import core.external.exceptions.DuplicateStableVersionExecption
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
    fun upload(artifact: Artifact, content: ByteArray): Artifact {
        if (content.isEmpty()) {
            throw NullContentException("O artefato ${artifact.id} tem conteúdo vazio, favor validar!")
        }

        artifactRepository.find(artifact.id, artifact.version.toString())
            ?.let { throw DuplicateArtifactException("O artefato ${artifact.id} já possui a versão ${artifact.version}, favor informar uma nova versão!") }

        resourceService.put(artifact, content)

        try {
            artifactRepository.add(artifact)
            stableVersionRepository.promote(StableVersion(
                version = artifact.version,
                artifactId = artifact.id,
                lastModified = Instant.now()
            ))
        } catch (e: DuplicateArtifactException) {
            throw e
        }

        notificationService.notify(artifact)

        return artifact
    }
}