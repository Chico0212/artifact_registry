package infra.repositories

import br.com.synchro.core.domain.Artifact
import br.com.synchro.core.external.ArtifactRepository

class MockArtifactRepository : ArtifactRepository {
    private val storage = mutableMapOf<String, Artifact>()

    fun getStorage() = storage

    override fun create(artifact: Artifact) {
        val id = artifact.id
        storage[id] = artifact
    }

    override fun update(artifact: Artifact) {
        val id = artifact.id
        if (storage.containsKey(id)) {
            storage[id] = artifact
        }
    }

    override fun deleteById(artifactId: String) {
        storage.remove(artifactId)
    }

    override fun getById(artifactId: String): Artifact? {
        return storage[artifactId]
    }

    override fun getAll(): List<Artifact> {
        return storage.values.toList()
    }
}