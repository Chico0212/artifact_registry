package neto.francisco.core.external.services

import neto.francisco.core.domain.Artifact

interface ResourceService {
    fun add(artifact: Artifact): String
    
    fun get(bucket: String, url: String): Any

    fun exists(bucket: String, url: String): Boolean
}