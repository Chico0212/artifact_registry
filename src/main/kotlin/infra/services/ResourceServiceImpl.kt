package infra.services

import core.domain.Artifact
import core.external.services.ResourceService
import org.springframework.stereotype.Service

@Service
class ResourceServiceImpl: ResourceService {
    override fun add(artifact: Artifact): String {
        TODO("Not yet implemented")
    }

    override fun get(bucket: String, url: String): Any {
        TODO("Not yet implemented")
    }

    override fun exists(bucket: String, url: String): Boolean {
        TODO("Not yet implemented")
    }
}