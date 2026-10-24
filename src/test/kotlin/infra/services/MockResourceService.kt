package infra.services

import br.com.synchro.core.domain.Artifact
import br.com.synchro.core.external.services.ResourceService
import br.com.synchro.core.external.exceptions.ArtifactNotFoundException
import br.com.synchro.core.external.exceptions.NullContentException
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