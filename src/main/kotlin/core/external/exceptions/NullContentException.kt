package core.external.exceptions

class NullContentException(override val message: String? = "O corpo do artefato não pode ser vazio!"): Exception(message)