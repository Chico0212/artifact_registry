package infra.services

import br.com.synchro.core.domain.Artifact
import br.com.synchro.core.external.ResourceService
import br.com.synchro.core.external.exceptions.ArtifactNotFoundException
import br.com.synchro.core.external.exceptions.NullBodyException
import kotlin.collections.set

class MockResourceService: ResourceService {
    private val repository = mutableMapOf<String, ByteArray>()

    override fun add(artifact: Artifact): String {
        val body = artifact.content ?: throw NullBodyException()

        repository[artifact.getUrl()] = body

        return artifact.getUrl()
    }

    override fun get(bucket: String, url: String): Any =
        repository[url] ?: throw ArtifactNotFoundException()

}