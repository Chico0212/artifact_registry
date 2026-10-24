package br.com.synchro.core.external.exceptions

class NullBodyException(override val message: String? = "O corpo do artefato não pode ser vazio!"): Exception(message)