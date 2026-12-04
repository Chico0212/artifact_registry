package core.application

import core.domain.Artifact
import core.external.exceptions.DuplicateArtifactException
import core.external.exceptions.NullContentException
import core.external.services.NotificationService
import core.external.services.ResourceService
import mocks.repositories.MockArtifactRepository
import mocks.repositories.MockStableVersionRepository
import mocks.services.MockNotificationService
import mocks.services.MockResourceService
import mocks.utils.Utils.buildArtifact
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.Assertions.*
import java.time.Instant

class UploadArtifactUseCaseTest {

    private lateinit var notificationService: MockNotificationService
    private lateinit var artifactRepository: MockArtifactRepository
    private lateinit var resourceService: MockResourceService
    private lateinit var stableVersionRepository: MockStableVersionRepository
    private lateinit var useCase: UploadArtifactUseCase

    @BeforeEach
    fun setUp() {
        notificationService = MockNotificationService()
        artifactRepository = MockArtifactRepository()
        resourceService = MockResourceService()
        stableVersionRepository = MockStableVersionRepository()

        useCase = buildUseCase()
    }

    private fun buildUseCase(
        resource: ResourceService = resourceService,
        notification: NotificationService = notificationService,
    ) = UploadArtifactUseCase(notification, artifactRepository, stableVersionRepository, resource)

    @Test
    fun `deve salvar no repositorio, enviar ao storage, promover versao estavel e notificar`() {
        val artifact = buildArtifact()
        val content = "Esse conteúdo é fake".toByteArray()

        val returned = useCase.upload(artifact, content)

        assertEquals(artifact, returned)

        // repositório
        assertEquals(1, artifactRepository.getRepositorySize())
        assertEquals(artifact, artifactRepository.find(artifact.id, artifact.version.toString()))

        // storage: existe e o conteúdo é o mesmo que foi enviado
        assertTrue(resourceService.exists(artifact))
        assertArrayEquals(content, resourceService.get(artifact))

        // versão estável: id E versão corretos
        val stable = stableVersionRepository.findStableVersion(artifact.id)
        assertNotNull(stable)
        assertEquals(artifact.id, stable!!.artifactId)
        assertEquals(artifact.version, stable.version)

        // notificação
        assertEquals(listOf(artifact), notificationService.notifiedArtifacts)
    }

    @Test
    fun `deve promover a nova versao como estavel ao subir segunda versao do mesmo artefato`() {
        val v1 = buildArtifact(version = "1")
        val v2 = buildArtifact(version = "2")

        useCase.upload(v1, "v1".toByteArray())
        useCase.upload(v2, "v2".toByteArray())

        assertEquals(2, artifactRepository.getArtifactRepositorySize(v1.id))
        assertEquals("2", stableVersionRepository.findStableVersion("1")!!.version.toString())
        assertEquals(1, stableVersionRepository.findAll().size) // continua 1 estável por artefato
        assertEquals(listOf(v1, v2), notificationService.notifiedArtifacts)
    }

    // ---------- Falhas ----------

    @Test
    fun `deve falhar com conteudo vazio e nao gerar nenhum efeito colateral`() {
        val artifact = buildArtifact()

        val ex = assertThrows<NullContentException> {
            useCase.upload(artifact, ByteArray(0))
        }

        assertTrue(ex.message!!.contains(artifact.id))
        assertEquals(0, artifactRepository.getRepositorySize())
        assertTrue(stableVersionRepository.findAll().isEmpty())
        assertFalse(resourceService.exists(artifact))
        assertTrue(notificationService.notifiedArtifacts.isEmpty())
    }

    @Test
    fun `nao deve notificar nem promover versao quando o storage falhar`() {
        val artifact = buildArtifact()
        val failingStorage = object : ResourceService {
            override fun put(artifact: Artifact, content: ByteArray) =
                throw IllegalStateException("storage indisponível")
            override fun get(artifact: Artifact): ByteArray = throw UnsupportedOperationException()
            override fun exists(artifact: Artifact) = false
            override fun delete(artifact: Artifact) {}
        }

        assertThrows<IllegalStateException> {
            buildUseCase(failingStorage).upload(artifact, "conteúdo".toByteArray())
        }

        assertTrue(notificationService.notifiedArtifacts.isEmpty())
        assertNull(stableVersionRepository.findStableVersion(artifact.id))
        assertEquals(0, artifactRepository.getRepositorySize())
    }

    @Test
    fun `garante que uma versão duplicada não destrua uma versão atual após erros`() {
        val artifact = buildArtifact()
        val content = "Esse conteudo é um teste".toByteArray(Charsets.UTF_8)

        useCase.upload(artifact, content)

        val stableBefore = stableVersionRepository.findStableVersion(artifact.id)

        assertEquals(1, artifactRepository.getArtifactRepositorySize(artifact.id))
        assertEquals(listOf(artifact), notificationService.notifiedArtifacts)
        assertTrue(resourceService.exists(artifact))
        assertArrayEquals(content, resourceService.get(artifact))

        assertThrows<DuplicateArtifactException> {
            useCase.upload(artifact, "conteudo".toByteArray())
        }

        assertEquals(1, artifactRepository.getArtifactRepositorySize(artifact.id))
        assertEquals(listOf(artifact), notificationService.notifiedArtifacts)
        assertTrue(resourceService.exists(artifact))
        assertArrayEquals(content, resourceService.get(artifact))
        assertEquals(stableBefore, stableVersionRepository.findStableVersion(artifact.id))
    }

    @Test
    fun `deve concluir o upload mesmo quando a notificacao falhar`() {
        val artifact = buildArtifact()
        val content = "conteúdo".toByteArray()
        val failingNotification = object : NotificationService {
            override fun notify(artifact: Artifact) =
                throw IllegalStateException("kafka indisponível")
        }

        val returned = buildUseCase(notification = failingNotification).upload(artifact, content)

        assertEquals(artifact, returned)
        assertEquals(artifact, artifactRepository.find(artifact.id, artifact.version.toString()))
        assertArrayEquals(content, resourceService.get(artifact))
        assertEquals(artifact.version, stableVersionRepository.findStableVersion(artifact.id)!!.version)
    }
}