package core.domain

import br.com.synchro.core.domain.Artifact

class TestArtifact(
    override val id: String,
    val tag: String,
    override val content: ByteArray?
): Artifact(id, content) {
    override fun getUrl(): String {
        return "$id/$tag"
    }

    override fun getVersion(): String {
        return tag
    }

    override fun getType(): String {
        return "test-artifact"
    }
}