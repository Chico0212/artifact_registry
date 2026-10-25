package core.external.repositories

import core.domain.Artifact

interface ArtifactRepository {
    fun add(artifact: Artifact)

    fun delete(artifactId: String, artifactVersion: String)

    fun findVersions(artifactId: String): List<Artifact>

    fun find(artifactId: String, artifactVersion: String): Artifact?

    fun findAll(): List<Artifact>
}