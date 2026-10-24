package infra.repositories

import core.domain.StableVersion
import core.external.repositories.StableVersionRepository
import org.springframework.stereotype.Repository

@Repository
class StableVersionRepositoryImpl: StableVersionRepository {
    override fun create(stableVersion: StableVersion) {
        TODO("Not yet implemented")
    }

    override fun update(stableVersion: StableVersion) {
        TODO("Not yet implemented")
    }

    override fun getById(artifactId: String): StableVersion? {
        TODO("Not yet implemented")
    }

    override fun getAll(): List<StableVersion> {
        TODO("Not yet implemented")
    }
}