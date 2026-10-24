package infra.services

import core.domain.Artifact
import core.external.services.ArtifactService
import org.springframework.stereotype.Service

@Service
class ArtifactServiceImpl: ArtifactService {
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