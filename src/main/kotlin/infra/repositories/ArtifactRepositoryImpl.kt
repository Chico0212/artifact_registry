package infra.repositories

import core.domain.Artifact
import core.external.repositories.ArtifactRepository
import org.springframework.stereotype.Repository

@Repository
class ArtifactRepositoryImpl: ArtifactRepository {
    override fun create(artifact: Artifact) {
        TODO("Not yet implemented")
    }

    override fun update(artifact: Artifact) {
        TODO("Not yet implemented")
    }

    override fun deleteById(artifactId: String) {
        TODO("Not yet implemented")
    }

    override fun getById(artifactId: String): Artifact? {
        TODO("Not yet implemented")
    }

    override fun getAll(): List<Artifact> {
        TODO("Not yet implemented")
    }
}