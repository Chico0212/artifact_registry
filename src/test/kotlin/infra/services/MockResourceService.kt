package infra.services

import core.domain.Artifact
import core.external.exceptions.ArtifactContentNotFound
import core.external.services.ResourceService
import core.external.exceptions.ArtifactNotFoundException
import core.external.exceptions.NullContentException
import kotlin.collections.set

class MockResourceService : ResourceService {
    private val storage = mutableMapOf<String, ByteArray>()

    override fun put(artifact: Artifact, content: ByteArray) {
        storage[artifact.objectStorageKey()] = content
    }

    override fun get(artifact: Artifact): ByteArray {
        return storage[artifact.objectStorageKey()] ?: throw ArtifactContentNotFound()
    }

    override fun exists(artifact: Artifact): Boolean {
        return storage.containsKey(artifact.objectStorageKey())
    }

    override fun delete(artifact: Artifact) {
        storage.remove(artifact.objectStorageKey())
    }
}