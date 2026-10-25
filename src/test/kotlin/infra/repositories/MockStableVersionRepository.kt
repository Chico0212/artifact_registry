package infra.repositories

import core.domain.StableVersion
import core.external.repositories.StableVersionRepository

class MockStableVersionRepository : StableVersionRepository {
    private val storage = mutableMapOf<String, StableVersion>()

    override fun promote(stableVersion: StableVersion) {
        val id = stableVersion.artifactId
        storage[id] = stableVersion
    }

    override fun findStableVersion(artifactId: String): StableVersion? {
        return storage[artifactId]
    }

    override fun findAll(): List<StableVersion> {
        return storage.values.toList()
    }
}