package mocks.repositories

import core.domain.Artifact
import core.external.repositories.ArtifactRepository

class MockArtifactRepository : ArtifactRepository {
    private val repository = mutableMapOf<String, MutableMap<String, Artifact>>()

    fun getRepositorySize() = repository.size

    fun getArtifactRepositorySize(id: String) = repository[id]?.size ?: 0

    override fun add(artifact: Artifact) {
        val id = artifact.id
        val current = repository[id] ?: mutableMapOf()
        current[artifact.version.toString()] = artifact
        repository[id] = current
    }

    override fun delete(artifactId: String, artifactVersion: String) {
        repository[artifactId]?.let { versions ->
            versions.remove(artifactVersion)
            if (versions.isEmpty()) repository.remove(artifactId)
        }
    }

    override fun findVersions(artifactId: String): List<Artifact> {
        val current = repository[artifactId] ?: emptyMap()
        return current.values.toList()
    }

    override fun find(artifactId: String, artifactVersion: String): Artifact? {
        val current = repository[artifactId] ?: return null

        return current[artifactVersion]
    }

    override fun findAll(): List<Artifact> {
        return repository.values.map { it.values.toList() }.flatten()
    }
}