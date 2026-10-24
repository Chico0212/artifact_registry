package br.com.synchro.core.external

import br.com.synchro.core.domain.Artifact

interface ArtifactRepository {
    fun create(artifact: Artifact)
    
    fun update(artifact: Artifact)
    
    fun deleteById(artifactId: String)
    
    fun getById(artifactId: String): Artifact?
    
    fun getAll(): List<Artifact>
}