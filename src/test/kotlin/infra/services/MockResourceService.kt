package infra.services

import core.domain.Artifact
import core.external.services.ResourceService
import core.external.exceptions.ArtifactNotFoundException
import core.external.exceptions.NullContentException
import kotlin.collections.set

class MockResourceService : ResourceService {
    private val repository = mutableMapOf<String, ByteArray>()

    override fun add(artifact: Artifact): String {
        val body = artifact.content ?: throw NullContentException()
        repository[artifact.getObjectStorageKey()] = body
        return artifact.getObjectStorageKey()
    }

    override fun get(bucket: String, url: String): Any =
        repository[url] ?: throw ArtifactNotFoundException()

    override fun exists(bucket: String, url: String): Boolean {
        return repository.containsKey(url)
    }
}