package core.domain.exceptions

class InvalidVersionException(override val message: String = "Versão informada é inválida, favor informar apenas números e letras") : Exception(message)