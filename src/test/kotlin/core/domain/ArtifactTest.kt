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
        const val VALID_CHANNEL = "STABLE"
        const val VALID_VERSION = "1.4.0"
        val NOW: Instant = Instant.parse("2025-01-01T00:00:00Z")
    }

    private fun artifact(
        id: String = "app",
        version: String = VALID_VERSION,
        channel: String = VALID_CHANNEL,
        artifactFileName: String? = null,
    ) = Artifact.build(
        id = id,
        artifactDateTime = NOW,
        version = version,
        channel = channel,
        artifactFileName = artifactFileName,
//        extension = extension,
//        type = type,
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
        @ValueSource(strings = ["../x", "../../x", "a/b", "/abs", "a\\b", ".hidden", "a b"])
        fun `rejeita nomes de arquivo invalidos (path traversal incluso)`(name: String) {
            assertFailsWith<InvalidArtifactException> { artifact(artifactFileName = name) }
        }

        @Test
        fun `rejeita nome com mais de 255 caracteres`() {
            assertFailsWith<InvalidArtifactException> { artifact(artifactFileName = "a".repeat(256)) }
        }
    }

    // ------------------------------------------------------------------
    // fileName() e objectStorageKey()
    // ------------------------------------------------------------------

    @Nested
    inner class FileName {

        @Test
        fun `usa artifactFileName quando informado, mesmo com extension`() {
            val a = artifact(artifactFileName = "custom.bin")
            assertEquals("custom.bin", a.fileName())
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
            val a = artifact(id = "app", version = "1.4.0")
            assertEquals("app/1.4.0/app", a.objectStorageKey())
        }

        @Test
        fun `preserva ponto interno da extensao`() {
            val a = artifact(id = "app", artifactFileName = "app.tar.gz")
            assertEquals("app/$VALID_VERSION/app.tar.gz", a.objectStorageKey())
        }

        @Test
        fun `preserva metadados de versao`() {
            // exige que Version.parse aceite "+build7"
            val a = artifact(id = "app", version = "1.4.0+build7", artifactFileName = "app.tar.gz")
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
            val key = artifact(id = "app", artifactFileName = "a..b").objectStorageKey()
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
            val a = artifact()
            assertEquals(Version.parse(VALID_VERSION), a.version)
            assertEquals(Channel.fromEntry(VALID_CHANNEL), a.channel)
        }

//        @Test
//        fun `remove ponto inicial da extensao`() {
//            assertEquals("jar", artifact(extension = ".jar").extension)
//        }

//        @Test
//        fun `aplica trim na extensao`() {
//            assertEquals("jar", artifact(extension = "  jar ").extension)
//        }
//
//        @Test
//        fun `preserva pontos internos da extensao`() {
//            assertEquals("tar.gz", artifact(extension = "tar.gz").extension)
//            assertEquals("tar.gz", artifact(extension = ".tar.gz").extension)
//        }

//        @ParameterizedTest
//        @ValueSource(strings = ["", " ", "   ", "."])
//        fun `extensao em branco ou so ponto vira null`(ext: String) {
//            assertNull(artifact(extension = ext).extension)
//        }

        @ParameterizedTest
        @ValueSource(strings = ["", " ", "   "])
        fun `artifactFileName em branco vira null`(name: String) {
            assertNull(artifact(artifactFileName = name).artifactFileName)
        }

        @Test
        fun `artifactFileName nulo continua nulo e nome e calculado por fileName deve ser igual ao id do artefato`() {
            val a = artifact()
            assertNull(a.artifactFileName)
            assertEquals("app", a.fileName())
        }

        @Test
        fun `mantem artifactFileName informado`() {
            assertEquals("custom.bin", artifact(artifactFileName = "custom.bin").artifactFileName)
        }
    }

    @Nested
    inner class BuildValidation {

        @Test
        fun `rejeita id invalido`() {
            assertFailsWith<InvalidArtifactException> { artifact(id = "../x") }
        }

//        @ParameterizedTest
//        @ValueSource(strings = ["..jar", "j/ar", "tar..gz"])
//        fun `rejeita extensao invalida mesmo apos normalizacao`(ext: String) {
//            assertFailsWith<InvalidArtifactException> { artifact() }
//        }

        @Test
        fun `rejeita artifactFileName com path traversal`() {
            assertFailsWith<InvalidArtifactException> { artifact(artifactFileName = "../../x") }
        }

//        @Test
//        fun `rejeita type em branco`() {
//            assertFailsWith<InvalidArtifactException> { artifact(type = " ") }
//        }

        @ParameterizedTest
        @ValueSource(strings = ["", " ", "1.4 0", "../1.0", "1/0"])
        fun `rejeita version invalida`(version: String) {
            // ajuste o tipo da excecao se Version.parse lancar outra
            assertFailsWith<Exception> { artifact(version = version) }
        }

        @Test
        fun `aceita versions com prerelease e build`() {
            artifact(version = "1.4.0-rc1")
            artifact(version = "1.4.0+build7")
        }

        @Test
        fun `rejeita channel invalido`() {
            assertFailsWith<InvalidChannelException> { artifact(channel = "canal-que-nao-existe") }
        }
    }
}