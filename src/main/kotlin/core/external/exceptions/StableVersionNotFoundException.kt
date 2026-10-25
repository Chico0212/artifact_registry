package core.external.exceptions

class StableVersionNotFoundException(override val message: String? = "Versão estável não encontrada!"): Exception(message)