package core.external.services

import core.domain.Artifact

interface ResourceService {
    fun add(artifact: Artifact): String
    
    fun get(bucket: String, url: String): Any

    fun exists(bucket: String, url: String): Boolean
}