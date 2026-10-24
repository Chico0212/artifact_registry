package br.com.synchro.core.external.repositories

import br.com.synchro.core.domain.StableVersion

interface StableVersionRepository {
    fun create(stableVersion: StableVersion)

    fun update(stableVersion: StableVersion)

    fun getById(artifactId: String): StableVersion?

    fun getAll(): List<StableVersion>
}