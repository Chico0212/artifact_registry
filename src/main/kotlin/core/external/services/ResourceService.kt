package br.com.synchro.core.external.services

import br.com.synchro.core.domain.Artifact

interface ResourceService {
    fun add(artifact: Artifact): String
    
    fun get(bucket: String, url: String): Any

    fun exists(bucket: String, url: String): Boolean
}