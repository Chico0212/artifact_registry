package infra.repositories

import neto.francisco.core.domain.StableVersion
import neto.francisco.core.external.repositories.StableVersionRepository

class MockStableVersionRepository : StableVersionRepository {
    private val storage = mutableMapOf<String, StableVersion>()

    fun getStorage() = storage

    override fun create(stableVersion: StableVersion) {
        val id = stableVersion.artifactId
        storage[id] = stableVersion
    }

    override fun update(stableVersion: StableVersion) {
        val id = stableVersion.artifactId
        if (storage.containsKey(id)) {
            storage[id] = stableVersion
        }
    }

    fun deleteById(stableVersionId: String) {
        storage.remove(stableVersionId)
    }

    override fun getById(artifactId: String): StableVersion? {
        return storage[artifactId]
    }

    override fun getAll(): List<StableVersion> {
        return storage.values.toList()
    }
}