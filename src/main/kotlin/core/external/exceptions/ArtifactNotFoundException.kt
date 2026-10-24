package br.com.synchro.core.external.exceptions

class ArtifactNotFoundException(override val message: String? = "Artefato não encontrado!"): Exception(message)