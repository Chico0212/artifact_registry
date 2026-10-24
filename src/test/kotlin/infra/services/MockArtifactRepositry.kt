package infra.services

import br.com.synchro.core.domain.Artifact
import br.com.synchro.core.external.ArtifactRepository

class MockArtifactRepositry: ArtifactRepository {
    override fun create(artifact: Artifact) {
        return
    }

    override fun update(artifact: Artifact) {
        return
    }

    override fun deleteById(artifactId: String) {
        return
    }

    override fun getById(artifactId: String): Artifact? {
        return null
    }

    override fun getAll(): List<Artifact> {
        return emptyList()
    }
}