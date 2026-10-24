package infra.services

import br.com.synchro.core.domain.Artifact
import br.com.synchro.core.external.services.ArtifactService
import infra.repositories.ArtifactRepository

class ArtifactService(
    val repository: ArtifactRepository
): ArtifactService {
    override fun create(artifact: Artifact) {
        repository.create(artifact)
    }

    override fun update(artifact: Artifact) {
        repository.update(artifact)
    }

    override fun deleteById(artifactId: String) {
        repository.deleteById(artifactId)
    }

    override fun getById(artifactId: String): Artifact? {
        return repository.getById(artifactId)
    }

    override fun getAll(): List<Artifact> {
        return repository.getAll()
    }
}