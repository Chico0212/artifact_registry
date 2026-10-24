package infra.repositories

import neto.francisco.core.domain.Artifact
import neto.francisco.core.external.exceptions.ArtifactNotFoundException
import neto.francisco.core.external.repositories.ArtifactRepository

class ArtifactRepository : ArtifactRepository {
    private val storage = mutableMapOf<String, Artifact>()

    fun getStorage() = storage

    override fun create(artifact: Artifact) {
        val id = artifact.id
        storage[id] = artifact
    }

    override fun update(artifact: Artifact) {
        val id = artifact.id
        if (!storage.containsKey(id)) {
            throw ArtifactNotFoundException("Artefato com o id: $id não encontrado")
        }
        storage[id] = artifact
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