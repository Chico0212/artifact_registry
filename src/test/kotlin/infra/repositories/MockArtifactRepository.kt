package infra.repositories

import core.domain.Artifact
import core.external.exceptions.ArtifactNotFoundException
import core.external.repositories.ArtifactRepository

class MockArtifactRepository : ArtifactRepository {
    private val repository = mutableMapOf<String, Artifact>()

    fun getRepositorySize() = repository.size

    override fun add(artifact: Artifact) {
        val id = artifact.id
        repository[id] = artifact
    }

    override fun delete(artifactId: String, artifactVersion: String) {
        repository.remove(artifactId)
    }

    override fun findVersions(artifactId: String): List<Artifact> {
        return listOf(repository[artifactId] ?: throw ArtifactNotFoundException("Artefato $artifactId não econtrado"))
    }

    override fun find(artifactId: String, artifactVersion: String): Artifact? {
        return repository[artifactId]
    }

    override fun findAll(): List<Artifact> {
        return repository.values.toList()
    }
}