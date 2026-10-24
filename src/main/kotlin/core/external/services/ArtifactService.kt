package core.external.services

import core.domain.Artifact

interface ArtifactService {
    fun create(artifact: Artifact)

    fun update(artifact: Artifact)

    fun deleteById(artifactId: String)

    fun getById(artifactId: String): Artifact?

    fun getAll(): List<Artifact>

}