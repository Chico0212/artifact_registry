package core.application

import core.domain.StableVersion
import core.domain.Version
import core.external.exceptions.ArtifactNotFoundException
import core.external.exceptions.StableVersionNotFoundException
import mocks.repositories.MockArtifactRepository
import mocks.repositories.MockStableVersionRepository
import mocks.services.MockNotificationService
import mocks.services.MockResourceService
import mocks.utils.Utils.buildArtifact
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant

class DownloadArtifactUseCaseTest {

    private lateinit var notificationService: MockNotificationService
    private lateinit var artifactRepository: MockArtifactRepository
    private lateinit var resourceService: MockResourceService
    private lateinit var stableVersionRepository: MockStableVersionRepository

    private lateinit var uploadUseCase: UploadArtifactUseCase
    private lateinit var useCase: DownloadArtifactUseCase

    @BeforeEach
    fun setUp() {
        // Inicializa fakes/mocks e os use cases limpos antes de CADA teste
        notificationService = MockNotificationService()
        artifactRepository = MockArtifactRepository()
        resourceService = MockResourceService()
        stableVersionRepository = MockStableVersionRepository()

        // Usado apenas para popular o estado (repositório, storage e versão estável)
        uploadUseCase = UploadArtifactUseCase(
            notificationService,
            artifactRepository,
            stableVersionRepository,
            resourceService
        )

        useCase = DownloadArtifactUseCase(
            stableVersionRepository,
            resourceService,
            artifactRepository
        )
    }

    @Test
    fun `deve baixar o artefato na versao informada com nome, tamanho e conteudo corretos`() {
        val artifact = buildArtifact()
        val content = "Esse conteúdo é fake".toByteArray()
        uploadUseCase.upload(artifact, content)

        val file = useCase.download(artifact.id, artifact.version)

        assertEquals("${artifact.id}.${artifact.extension}", file.fileName)
        assertEquals(content.size.toLong(), file.size)
        assertTrue(content.contentEquals(file.content))
    }

    @Test
    fun `deve baixar a versao estavel quando nenhuma versao for informada`() {
        val artifact = buildArtifact()
        val content = "Conteúdo da versão estável".toByteArray()
        uploadUseCase.upload(artifact, content)

        val file = useCase.download(artifact.id)

        assertEquals("${artifact.id}.${artifact.extension}", file.fileName)
        assertEquals(content.size.toLong(), file.size)
        assertTrue(content.contentEquals(file.content))
    }

    @Test
    fun `deve baixar a versao especifica quando existem varias versoes do mesmo artefato`() {
        val artifactV1 = buildArtifact(version = "v1")
        val artifactV2 = buildArtifact(version = "v2")
        val contentV1 = "conteúdo v1".toByteArray()
        val contentV2 = "conteúdo da versão 2 maior".toByteArray()
        uploadUseCase.upload(artifactV1, contentV1)
        uploadUseCase.upload(artifactV2, contentV2)

        val fileV1 = useCase.download(artifactV1.id, artifactV1.version)
        val fileV2 = useCase.download(artifactV2.id, artifactV2.version)

        assertTrue(contentV1.contentEquals(fileV1.content))
        assertEquals(contentV1.size.toLong(), fileV1.size)
        assertTrue(contentV2.contentEquals(fileV2.content))
        assertEquals(contentV2.size.toLong(), fileV2.size)
    }

    @Test
    fun `deve lancar StableVersionNotFoundException quando nao informar versao e nao existir versao estavel`() {
        val ex = assertThrows<StableVersionNotFoundException> { useCase.download("artefato-inexistente") }
        assertTrue(ex.message!!.contains("artefato-inexistente"))
    }

    @Test
    fun `deve lancar ArtifactNotFoundException quando a versao informada nao existir`() {
        val artifact = buildArtifact()
        uploadUseCase.upload(artifact, "conteúdo".toByteArray())

        assertThrows<ArtifactNotFoundException> { useCase.download(artifact.id, Version.parse("versao-inexistente")) }
    }

    @Test
    fun `deve lancar ArtifactNotFoundException quando o artefato informado nao existir`() {
        assertThrows<ArtifactNotFoundException> { useCase.download("artefato-inexistente", Version.parse("12345")) }
    }

    @Test
    fun `nao deve consultar a versao estavel quando a versao for informada`() {
        // Não existe nenhum artefato/versão estável: se o use case tentasse resolver a versão
        // estável, lançaria StableVersionNotFoundException. Como a versão foi informada,
        // o esperado é ArtifactNotFoundException.
        assertThrows<ArtifactNotFoundException> { useCase.download("1", Version.parse("12345")) }
    }
    @Test
    fun `deve usar artifactFileName como nome do arquivo quando informado`() {
        val artifact = buildArtifact(artifactFileName = "custom.bin")
        uploadUseCase.upload(artifact, "conteúdo".toByteArray())

        assertEquals("custom.bin", useCase.download(artifact.id).fileName)
    }

    @Test
    fun `deve usar somente o id como nome quando nao ha extensao nem artifactFileName`() {
        val artifact = buildArtifact(extension = null)
        uploadUseCase.upload(artifact, "conteúdo".toByteArray())

        assertEquals(artifact.id, useCase.download(artifact.id).fileName)
    }

    @Test
    fun `deve informar a versao resolvida quando a estavel aponta para versao sem metadado`() {
        stableVersionRepository.promote(
            StableVersion(version = Version.parse("7"), artifactId = "app", lastModified = Instant.now())
        )

        val ex = assertThrows<ArtifactNotFoundException> { useCase.download("app") }

        assertTrue(ex.message!!.contains("7"))
        assertFalse(ex.message!!.contains("null"))
    }

}