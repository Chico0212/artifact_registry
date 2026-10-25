package core.external.repositories

import core.domain.StableVersion

interface StableVersionRepository {
    fun promote(stableVersion: StableVersion)

    fun findStableVersion(artifactId: String): StableVersion?

    fun findAll(): List<StableVersion>
}