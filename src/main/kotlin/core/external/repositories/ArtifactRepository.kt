package neto.francisco.core.external.repositories

import neto.francisco.core.domain.Artifact

interface ArtifactRepository {
    fun create(artifact: Artifact)

    fun update(artifact: Artifact)

    fun deleteById(artifactId: String)

    fun getById(artifactId: String): Artifact?

    fun getAll(): List<Artifact>
}