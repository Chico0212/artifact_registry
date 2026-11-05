package core.application

import core.domain.Artifact
import core.domain.DownloadableFile
import core.domain.Version
import core.external.exceptions.ArtifactNotFoundException
import core.external.exceptions.StableVersionNotFoundException
import core.external.repositories.ArtifactRepository
import core.external.repositories.StableVersionRepository
import core.external.services.ResourceService

class DownloadArtifactUseCase(
    private val stableVersionRepository: StableVersionRepository,
    private val resourceService: ResourceService,
    private val artifactRepository: ArtifactRepository,
) {
    private fun resolveVersion(artifactId: String, artifactVersion: Version?): Version {
        return if (artifactVersion != null)
            artifactVersion
        else {
            val stableVersion = stableVersionRepository.findStableVersion(artifactId) ?: throw StableVersionNotFoundException("A versão estável do artefato $artifactId não foi encontrada nem informada.")
            stableVersion.version
        }
    }

    private fun resolveArtifactMetadata(artifactId: String, artifactVersion: Version?): Artifact {
        val version = resolveVersion(artifactId, artifactVersion)

        return artifactRepository.find(artifactId, version.toString()) ?: throw ArtifactNotFoundException("O artefato $artifactId não foi encontrado, versão inválida ou não informada: $version.")
    }

    fun download(artifactId: String, artifactVersion: Version? = null): DownloadableFile {
        val artifact = resolveArtifactMetadata(artifactId, artifactVersion)

        val content = resourceService.get(artifact)

        return DownloadableFile(
            fileName = artifact.fileName(),
            size = content.size.toLong(),
            content = content,
        )
    }
}