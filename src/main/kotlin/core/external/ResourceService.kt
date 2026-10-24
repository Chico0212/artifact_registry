package br.com.synchro.core.external

import br.com.synchro.core.domain.Artifact

interface ResourceService {
    fun add(artifact: Artifact): String
    
    fun get(bucket: String, url: String): Any
}