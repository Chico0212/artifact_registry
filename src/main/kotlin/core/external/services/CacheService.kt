package neto.francisco.core.external.services

interface CacheService {
    fun add(key: String, value: Any): Any

    fun get(key: String): Any?
}