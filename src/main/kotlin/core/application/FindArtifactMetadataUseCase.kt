package core.application

import core.domain.Artifact
import core.external.exceptions.ArtifactNotFoundException
import core.external.exceptions.StableVersionNotFoundException
import core.external.repositories.ArtifactRepository
import core.external.repositories.StableVersionRepository

class FindArtifactMetadataUseCase(
    private val stableVersionRepository: StableVersionRepository,
    private val artifactRepository: ArtifactRepository,
) {
    fun listArtifacts(): List<Artifact> {
        val stableVersions = stableVersionRepository.findAll()

        return stableVersions.mapNotNull { version ->
            artifactRepository.find(version.artifactId, version.version.toString())
        }
    }

    fun findArtifactMetadata(artifactId: String): Artifact {
        val stableVersion = stableVersionRepository.findStableVersion(artifactId) ?: throw StableVersionNotFoundException("Nenhuma versão estável para o artefato $artifactId encontrada")
        return artifactRepository.find(artifactId, stableVersion.version.toString()) ?: throw ArtifactNotFoundException("Nenhum artefato $artifactId encontrado para a versão ${stableVersion.version}")
    }

    fun findArtifactVersionsMetadata(artifactId: String): List<Artifact> {
        val versions = artifactRepository.findVersions(artifactId)

        if (versions.isEmpty()) throw ArtifactNotFoundException("Nenhuma versão encontrada para o artefato $artifactId")

        return versions
    }
}