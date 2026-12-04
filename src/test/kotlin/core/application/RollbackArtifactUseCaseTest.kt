package core.application

import core.domain.Artifact
import core.domain.StableVersion
import core.domain.Version
import core.external.exceptions.ArtifactNotFoundException
import core.external.services.NotificationService
import mocks.repositories.MockArtifactRepository
import mocks.repositories.MockStableVersionRepository
import mocks.services.MockNotificationService
import mocks.utils.Utils.buildArtifact
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant

class RollbackArtifactUseCaseTest {

    private lateinit var stableVersionRepository: MockStableVersionRepository
    private lateinit var artifactRepository: MockArtifactRepository
    private lateinit var notificationService: MockNotificationService
    private lateinit var useCase: RollbackArtifactUseCase

    @BeforeEach
    fun setUp() {
        stableVersionRepository = MockStableVersionRepository()
        artifactRepository = MockArtifactRepository()
        notificationService = MockNotificationService()
        useCase = buildUseCase()
    }

    private fun buildUseCase(notification: NotificationService = notificationService) =
        RollbackArtifactUseCase(
            stableVersionRepository,
            artifactRepository,
            notification
        )

//    private fun buildArtifact(id: String = "1", version: String = "1") = Artifact(
//        id = id,
//        version = version,
//        artifactDateTime = Instant.now(),
//        extension = "json"
//    )

    /** Simula o estado após dois uploads: v1 e v2 existem, e a v2 é a estável. */
    private fun seedTwoVersions(id: String = "1"): Pair<Artifact, Artifact> {
        val v1 = buildArtifact(id = id, version = "1")
        val v2 = buildArtifact(id = id, version = "2")

        artifactRepository.add(v1)
        artifactRepository.add(v2)
        stableVersionRepository.promote(
            StableVersion(artifactId = id, version = Version.parse("2"), lastModified = Instant.now())
        )
        return v1 to v2
    }

    // ---------- Sucesso ----------

    @Test
    fun `deve promover a versao informada como estavel`() {
        val (v1, _) = seedTwoVersions()

        useCase.rollback(v1.id, v1.version.toString())

        val stable = stableVersionRepository.findStableVersion(v1.id)
        assertNotNull(stable)
        assertEquals(v1.id, stable!!.artifactId)
        assertEquals("1", stable.version.toString())
    }

    @Test
    fun `deve manter apenas uma versao estavel por artefato apos o rollback`() {
        val (v1, _) = seedTwoVersions()

        useCase.rollback(v1.id, v1.version.toString())

        assertEquals(1, stableVersionRepository.findAll().size)
    }

    @Test
    fun `deve notificar o artefato que sofreu rollback`() {
        val (v1, _) = seedTwoVersions()

        useCase.rollback(v1.id, v1.version.toString())

        assertEquals(listOf(v1), notificationService.notifiedArtifacts)
    }

    @Test
    fun `deve retornar o artefato encontrado no repositorio`() {
        val (v1, _) = seedTwoVersions()

        val returned = useCase.rollback(v1.id, v1.version.toString())

        assertEquals(v1, returned)
    }

    @Test
    fun `nao deve alterar os artefatos armazenados no repositorio`() {
        val (v1, v2) = seedTwoVersions()

        useCase.rollback(v1.id, v1.version.toString())

        assertEquals(2, artifactRepository.getArtifactRepositorySize(v1.id))
        assertEquals(v1, artifactRepository.find(v1.id, v1.version.toString()))
        assertEquals(v2, artifactRepository.find(v2.id, v2.version.toString()))
    }

    @Test
    fun `deve atualizar o lastModified da versao estavel`() {
        val (v1, _) = seedTwoVersions()
        val before = Instant.now()

        useCase.rollback(v1.id, v1.version.toString())

        val stable = stableVersionRepository.findStableVersion(v1.id)!!
        assertFalse(stable.lastModified.isBefore(before))
    }

    @Test
    fun `deve fazer rollback para a versao que ja e a estavel sem erro`() {
        val (_, v2) = seedTwoVersions()

        val returned = useCase.rollback(v2.id, v2.version.toString())

        assertEquals(v2, returned)
        assertEquals("2", stableVersionRepository.findStableVersion(v2.id)!!.version.toString())
        assertEquals(1, stableVersionRepository.findAll().size)
    }

    @Test
    fun `rollback de um artefato nao deve afetar a versao estavel de outro artefato`() {
        val (a1, _) = seedTwoVersions(id = "A")
        seedTwoVersions(id = "B")

        useCase.rollback(a1.id, a1.version.toString())

        assertEquals("1", stableVersionRepository.findStableVersion("A")!!.version.toString())
        assertEquals("2", stableVersionRepository.findStableVersion("B")!!.version.toString())
    }

    // ---------- Falhas ----------

    @Test
    fun `deve lancar ArtifactNotFoundException quando o artefato nao existe`() {
        val missing = buildArtifact(id = "404", version = "9")

        val ex = assertThrows<ArtifactNotFoundException> {
            useCase.rollback(missing.id, missing.version.toString())
        }

        assertTrue(ex.message!!.contains("404"))
        assertTrue(ex.message!!.contains("9"))
    }

    @Test
    fun `deve lancar ArtifactNotFoundException quando o artefato existe mas a versao nao`() {
        seedTwoVersions()
        val wrongVersion = buildArtifact(id = "1", version = "99")

        assertThrows<ArtifactNotFoundException> {
            useCase.rollback(wrongVersion.id, wrongVersion.version.toString())
        }
    }

    @Test
    fun `nao deve promover versao nem notificar quando o artefato nao existe`() {
        seedTwoVersions()
        val missing = buildArtifact(id = "1", version = "99")

        assertThrows<ArtifactNotFoundException> { useCase.rollback(missing.id, missing.version.toString()) }

        // a versão estável anterior permanece intacta
        assertEquals("2", stableVersionRepository.findStableVersion("1")!!.version.toString())
        assertTrue(notificationService.notifiedArtifacts.isEmpty())
    }

    @Test
    fun `nao deve criar versao estavel quando o artefato nao existe e nao havia estavel`() {
        val missing = buildArtifact(id = "404", version = "1")

        assertThrows<ArtifactNotFoundException> { useCase.rollback(missing.id, missing.version.toString()) }

        assertNull(stableVersionRepository.findStableVersion("404"))
        assertTrue(stableVersionRepository.findAll().isEmpty())
    }

    @Test
    fun `deve propagar a excecao quando a notificacao falhar`() {
        val (v1, _) = seedTwoVersions()
        val failingNotification = object : NotificationService {
            override fun notify(artifact: Artifact) =
                throw IllegalStateException("serviço de notificação indisponível")
        }

        assertThrows<IllegalStateException> {
            buildUseCase(failingNotification).rollback(v1.id, v1.version.toString())
        }
    }
}