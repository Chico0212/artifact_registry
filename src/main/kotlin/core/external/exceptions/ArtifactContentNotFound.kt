package core.external.exceptions

class ArtifactContentNotFound(override val message: String = "O conteúdo do artefato não foi encontrado") : Exception(message)