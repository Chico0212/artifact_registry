package core.domain

import core.domain.exceptions.InvalidArtifactException
import java.time.Instant

data class Artifact(
    val id: String,
    val artifactDateTime: Instant,
    val version: Version,
    val channel: Channel,
    val artifactFileName: String? = null,
    val objectKey: String? = null,
//    val extension: String? = null,
//    val type: String,
) {
    init {
        if (!ID_REGEX.matches(id)) { throw InvalidArtifactException("id inválido, não obedece à regex $ID_REGEX") }
//        extension?.let {
//            if(it.length > MAX_EXTENSION_LENGTH || !EXTENSION_REGEX.matches(it)) {
//                throw InvalidArtifactException("extension inválida, deve ter tamanho menor que $MAX_EXTENSION_LENGTH e obedecer à regex $EXTENSION_REGEX")
//            }
//        }
        artifactFileName?.let {
            if(!FILE_NAME_REGEX.matches(it)) { throw InvalidArtifactException("artifactFileName inválido, não obedece à regex $FILE_NAME_REGEX") }
        }
//        if(type.isBlank() || type.length > MAX_TYPE_LENGTH) { throw InvalidArtifactException("type inválido, não pode ser vazio e deve ter tamanho menor que $MAX_TYPE_LENGTH") }
    }

    fun fileName(): String = when {
        !artifactFileName.isNullOrBlank() -> artifactFileName
//        !extension.isNullOrBlank() -> if (extension.startsWith(".")) "$id$extension" else "$id.$extension"
        else -> id
    }

    fun objectStorageKey(): String = objectKey ?: "$id/$version/${fileName()}"

    companion object {
        private const val MAX_EXTENSION_LENGTH = 20
        private const val MAX_TYPE_LENGTH = 100
        private val ID_REGEX = Regex("""^[A-Za-z0-9][A-Za-z0-9._-]{0,99}$""")
//        private val EXTENSION_REGEX = Regex("""^[A-Za-z0-9]+(\.[A-Za-z0-9]+)*$""")
        // sem '/', sem '\', não começa com '.', evita "..",
        private val FILE_NAME_REGEX = Regex("""^[A-Za-z0-9][A-Za-z0-9._+-]{0,254}$""")

        fun build(
            id: String,
            artifactDateTime: Instant,
            version: String,
            channel: String,
            artifactFileName: String? = null,
//            extension: String? = null,
//            type: String,
            objectKey: String? = null,
        ): Artifact = Artifact(
            id = id,
            artifactDateTime = artifactDateTime,
            version = Version.parse(version),
            channel = Channel.fromEntry(channel),
            artifactFileName = artifactFileName.takeIf { !it.isNullOrBlank() },
//            extension = extension.takeIf { !it.isNullOrBlank() && it != "." }?.trim()?.removePrefix("."),
//            type = type,
            objectKey = objectKey,
        )
    }
}