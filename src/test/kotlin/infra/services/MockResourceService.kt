package infra.services

import neto.francisco.core.domain.Artifact
import neto.francisco.core.external.services.ResourceService
import neto.francisco.core.external.exceptions.ArtifactNotFoundException
import neto.francisco.core.external.exceptions.NullContentException
import kotlin.collections.set

class MockResourceService : ResourceService {
    private val repository = mutableMapOf<String, ByteArray>()

    override fun add(artifact: Artifact): String {
        val body = artifact.content ?: throw NullContentException()
        repository[artifact.getUrl()] = body
        return artifact.getUrl()
    }

    override fun get(bucket: String, url: String): Any =
        repository[url] ?: throw ArtifactNotFoundException()

    override fun exists(bucket: String, url: String): Boolean {
        return repository.containsKey(url)
    }
}