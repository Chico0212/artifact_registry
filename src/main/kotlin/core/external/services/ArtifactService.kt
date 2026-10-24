package neto.francisco.core.external.services

import neto.francisco.core.domain.Artifact

interface ArtifactService {
    fun create(artifact: Artifact)

    fun update(artifact: Artifact)

    fun deleteById(artifactId: String)

    fun getById(artifactId: String): Artifact?

    fun getAll(): List<Artifact>

}