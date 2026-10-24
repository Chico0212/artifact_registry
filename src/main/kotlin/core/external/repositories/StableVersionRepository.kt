package neto.francisco.core.external.repositories

import neto.francisco.core.domain.StableVersion

interface StableVersionRepository {
    fun create(stableVersion: StableVersion)

    fun update(stableVersion: StableVersion)

    fun getById(artifactId: String): StableVersion?

    fun getAll(): List<StableVersion>
}