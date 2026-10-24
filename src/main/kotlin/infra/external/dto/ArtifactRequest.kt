package infra.external.dto

import core.domain.Artifact
import org.springframework.web.multipart.MultipartFile
import java.time.LocalDateTime

data class ArtifactRequest(
    val id: String,
    val version: String,
    val file: MultipartFile // Recebe o arquivo binário do Multipart
) {
    // O DTO faz a tradução para o Domínio
    fun toDomain(): Artifact {
        val originalFilename = file.originalFilename ?: ""
        // Extrai a extensão de forma segura (ex: "pdf" de "documento.pdf")
        val extension = if (originalFilename.contains(".")) {
            originalFilename.substringAfterLast(".").lowercase()
        } else {
            ""
        }

        return Artifact(
            id = id,
            content = file.bytes, // Converte o MultipartFile em ByteArray aqui na borda
            dateTime = LocalDateTime.now(), // A data/hora do recebimento é gerada aqui
            version = version,
            extension = extension
        )
    }
}