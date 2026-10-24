package br.com.synchro.core.domain

abstract class Artifact(open val id: String, open val content: ByteArray?) {
    abstract fun getUrl(): String
    abstract fun getVersion(): String
    abstract fun getType(): String
}