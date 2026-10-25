package core.external.services

import core.domain.Artifact

interface ResourceService {
    fun put(artifact: Artifact, content: ByteArray)
    fun get(artifact: Artifact): ByteArray
    fun exists(artifact: Artifact): Boolean
    fun delete(artifact: Artifact)
}