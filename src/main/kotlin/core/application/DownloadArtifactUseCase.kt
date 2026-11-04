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
    private fun resolveVersion(artifactId: String, artifactVersion: Version?): Artifact {
        var version: Version? = artifactVersion

        if (version == null) {
            val stableVersion = stableVersionRepository.findStableVersion(artifactId) ?: throw StableVersionNotFoundException("A versão estável do artefato ${artifactId} não foi encontrada nem informada.")
            version = stableVersion.version
        }

        return artifactRepository.find(artifactId, version.toString()) ?: throw ArtifactNotFoundException("O artefato $artifactId na versão $artifactVersion não foi encontrado.")
    }

    fun download(artifactId: String, artifactVersion: Version? = null): DownloadableFile {
        val artifact = resolveVersion(artifactId, artifactVersion)

        val content = resourceService.get(artifact)

        return DownloadableFile(
            fileName = "${artifact.id}.${artifact.extension}",
            size = content.size.toLong(),
            content = content,
        )
    }
}