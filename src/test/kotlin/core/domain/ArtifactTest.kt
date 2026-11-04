package core.domain

import core.domain.exceptions.InvalidArtifactException
import core.domain.exceptions.InvalidChannelException
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

class ArtifactTest {

    private companion object {
        // TODO: ajuste para um valor que Channel.fromEntry aceite no seu projeto
        const val VALID_CHANNEL = "stable"
        const val VALID_VERSION = "1.4.0"
        val NOW: Instant = Instant.parse("2025-01-01T00:00:00Z")
    }

    private fun artifact(
        id: String = "app",
        version: String = VALID_VERSION,
        artifactFileName: String? = null,
        extension: String? = null,
        type: String = "application",
    ) = Artifact(
        id = id,
        artifactDateTime = NOW,
        version = Version.parse(version),
        channel = Channel.fromEntry(VALID_CHANNEL),
        artifactFileName = artifactFileName,
        extension = extension,
        type = type,
    )

    private fun build(
        id: String = "app",
        version: String = VALID_VERSION,
        channel: String = VALID_CHANNEL,
        artifactFileName: String? = null,
        extension: String? = null,
        type: String = "application",
    ) = Artifact.build(
        id = id,
        artifactDateTime = NOW,
        version = version,
        channel = channel,
        artifactFileName = artifactFileName,
        extension = extension,
        type = type,
    )

    // ------------------------------------------------------------------
    // init: validação (vale para construtor e copy)
    // ------------------------------------------------------------------

    @Nested
    inner class Id {

        @ParameterizedTest
        @ValueSource(strings = ["a", "A", "app", "my-app_1.2", "0abc", "a.b-c_d"])
        fun `aceita ids validos`(id: String) {
            assertEquals(id, artifact(id = id).id)
        }

        @Test
        fun `aceita id com 100 caracteres`() {
            artifact(id = "a".repeat(100))
        }

        @Test
        fun `rejeita id com 101 caracteres`() {
            assertFailsWith<InvalidArtifactException> { artifact(id = "a".repeat(101)) }
        }

        @ParameterizedTest
        @ValueSource(strings = ["", " ", "a/b", "../x", ".x", "-x", "_x", "a b", "a\\b", "a\nb", "ação"])
        fun `rejeita ids invalidos`(id: String) {
            assertFailsWith<InvalidArtifactException> { artifact(id = id) }
        }

        @Test
        fun `copy com id invalido tambem falha`() {
            val valid = artifact()
            assertFailsWith<InvalidArtifactException> { valid.copy(id = "a/b") }
        }
    }

    @Nested
    inner class Extension {

        @ParameterizedTest
        @ValueSource(strings = ["jar", "tar.gz", "a.b.c", "J4R"])
        fun `aceita extensoes validas`(ext: String) {
            assertEquals(ext, artifact(extension = ext).extension)
        }

        @Test
        fun `aceita extensao nula`() {
            assertNull(artifact(extension = null).extension)
        }

        @Test
        fun `aceita extensao com 20 caracteres`() {
            artifact(extension = "a".repeat(20))
        }

        @Test
        fun `rejeita extensao com 21 caracteres`() {
            assertFailsWith<InvalidArtifactException> { artifact(extension = "a".repeat(21)) }
        }

        @ParameterizedTest
        @ValueSource(strings = ["", " ", "j/ar", ".jar", "jar.", "tar..gz", "ja r", "..", "j\\ar", "../x"])
        fun `rejeita extensoes invalidas`(ext: String) {
            assertFailsWith<InvalidArtifactException> { artifact(extension = ext) }
        }
    }

    @Nested
    inner class ArtifactFileName {

        @ParameterizedTest
        @ValueSource(strings = ["app.jar", "app-1.0.0+build7.tar.gz", "A", "a_b-c.d"])
        fun `aceita nomes de arquivo validos`(name: String) {
            assertEquals(name, artifact(artifactFileName = name).artifactFileName)
        }

        @Test
        fun `aceita nome nulo`() {
            assertNull(artifact(artifactFileName = null).artifactFileName)
        }

        @ParameterizedTest
        @ValueSource(strings = ["", " ", "../x", "../../x", "a/b", "/abs", "a\\b", ".hidden", "a b"])
        fun `rejeita nomes de arquivo invalidos (path traversal incluso)`(name: String) {
            assertFailsWith<InvalidArtifactException> { artifact(artifactFileName = name) }
        }

        @Test
        fun `rejeita nome com mais de 255 caracteres`() {
            assertFailsWith<InvalidArtifactException> { artifact(artifactFileName = "a".repeat(256)) }
        }
    }

    @Nested
    inner class Type {

        @Test
        fun `aceita type com 1 e com 100 caracteres`() {
            artifact(type = "a")
            artifact(type = "a".repeat(100))
        }

        @ParameterizedTest
        @ValueSource(strings = ["", " ", "   ", "\t", "\n"])
        fun `rejeita type em branco`(type: String) {
            assertFailsWith<InvalidArtifactException> { artifact(type = type) }
        }

        @Test
        fun `rejeita type com 101 caracteres`() {
            assertFailsWith<InvalidArtifactException> { artifact(type = "a".repeat(101)) }
        }
    }

    // ------------------------------------------------------------------
    // fileName() e objectStorageKey()
    // ------------------------------------------------------------------

    @Nested
    inner class FileName {

        @Test
        fun `usa artifactFileName quando informado, mesmo com extension`() {
            val a = artifact(artifactFileName = "custom.bin", extension = "jar")
            assertEquals("custom.bin", a.fileName())
        }

        @Test
        fun `usa id mais extension quando nao ha artifactFileName`() {
            assertEquals("app.tar.gz", artifact(extension = "tar.gz").fileName())
        }

        @Test
        fun `usa somente id quando nao ha nome nem extension`() {
            assertEquals("app", artifact().fileName())
        }
    }

    @Nested
    inner class ObjectStorageKey {

        @Test
        fun `monta chave com id, version e nome do arquivo`() {
            val a = artifact(id = "app", version = "1.4.0", extension = "jar")
            assertEquals("app/1.4.0/app.jar", a.objectStorageKey())
        }

        @Test
        fun `preserva ponto interno da extensao`() {
            val a = artifact(id = "app", extension = "tar.gz")
            assertEquals("app/$VALID_VERSION/app.tar.gz", a.objectStorageKey())
        }

        @Test
        fun `preserva metadados de versao`() {
            // exige que Version.parse aceite "+build7"
            val a = artifact(id = "app", version = "1.4.0+build7", extension = "tar.gz")
            assertEquals("app/1.4.0+build7/app.tar.gz", a.objectStorageKey())
        }

        @Test
        fun `usa artifactFileName quando informado`() {
            val a = artifact(id = "app", artifactFileName = "custom.bin")
            assertEquals("app/$VALID_VERSION/custom.bin", a.objectStorageKey())
        }

        @Test
        fun `ids distintos nao colidem no mesmo prefixo`() {
            // "a/b" agora e rejeitado, entao nao existe mais colisao com "ab"
            assertFailsWith<InvalidArtifactException> { artifact(id = "a/b") }
            assertEquals("ab/$VALID_VERSION/ab", artifact(id = "ab").objectStorageKey())
        }

        @Test
        fun `chave nunca contem segmento de path traversal`() {
            val key = artifact(id = "app", extension = "tar.gz", artifactFileName = "a..b").objectStorageKey()
            assertEquals(3, key.split("/").size)
            assertNotEquals("..", key.split("/").first { it.contains("..") }.takeIf { it == ".." })
        }
    }

    // ------------------------------------------------------------------
    // build(): conversão e normalização de entrada crua
    // ------------------------------------------------------------------

    @Nested
    inner class BuildNormalization {

        @Test
        fun `converte version e channel de string para os tipos do dominio`() {
            val a = build()
            assertEquals(Version.parse(VALID_VERSION), a.version)
            assertEquals(Channel.fromEntry(VALID_CHANNEL), a.channel)
        }

        @Test
        fun `remove ponto inicial da extensao`() {
            assertEquals("jar", build(extension = ".jar").extension)
        }

        @Test
        fun `aplica trim na extensao`() {
            assertEquals("jar", build(extension = "  jar ").extension)
        }

        @Test
        fun `preserva pontos internos da extensao`() {
            assertEquals("tar.gz", build(extension = "tar.gz").extension)
            assertEquals("tar.gz", build(extension = ".tar.gz").extension)
        }

        @ParameterizedTest
        @ValueSource(strings = ["", " ", "   ", "."])
        fun `extensao em branco ou so ponto vira null`(ext: String) {
            assertNull(build(extension = ext).extension)
        }

        @ParameterizedTest
        @ValueSource(strings = ["", " ", "   "])
        fun `artifactFileName em branco vira null`(name: String) {
            assertNull(build(artifactFileName = name).artifactFileName)
        }

        @Test
        fun `artifactFileName nulo continua nulo e nome e calculado por fileName`() {
            val a = build(extension = ".jar")
            assertNull(a.artifactFileName)
            assertEquals("app.jar", a.fileName())
        }

        @Test
        fun `mantem artifactFileName informado`() {
            assertEquals("custom.bin", build(artifactFileName = "custom.bin").artifactFileName)
        }
    }

    @Nested
    inner class BuildValidation {

        @Test
        fun `rejeita id invalido`() {
            assertFailsWith<InvalidArtifactException> { build(id = "../x") }
        }

        @ParameterizedTest
        @ValueSource(strings = ["..jar", "j/ar", "tar..gz"])
        fun `rejeita extensao invalida mesmo apos normalizacao`(ext: String) {
            assertFailsWith<InvalidArtifactException> { build(extension = ext) }
        }

        @Test
        fun `rejeita artifactFileName com path traversal`() {
            assertFailsWith<InvalidArtifactException> { build(artifactFileName = "../../x") }
        }

        @Test
        fun `rejeita type em branco`() {
            assertFailsWith<InvalidArtifactException> { build(type = " ") }
        }

        @ParameterizedTest
        @ValueSource(strings = ["", " ", "1.4 0", "../1.0", "1/0"])
        fun `rejeita version invalida`(version: String) {
            // ajuste o tipo da excecao se Version.parse lancar outra
            assertFailsWith<Exception> { build(version = version) }
        }

        @Test
        fun `aceita versions com prerelease e build`() {
            build(version = "1.4.0-rc1")
            build(version = "1.4.0+build7")
        }

        @Test
        fun `rejeita channel invalido`() {
            assertFailsWith<InvalidChannelException> { build(channel = "canal-que-nao-existe") }
        }
    }
}