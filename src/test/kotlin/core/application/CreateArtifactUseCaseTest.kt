package core.application

import core.domain.Artifact
import core.external.exceptions.NullContentException
import infra.repositories.MockArtifactRepository
import infra.repositories.MockStableVersionRepository
import infra.services.MockNotificationService
import infra.services.MockResourceService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import org.junit.jupiter.api.assertThrows
import java.time.Instant

class CreateArtifactUseCaseTest {

    private lateinit var notificationService: MockNotificationService
    private lateinit var artifactRepository: MockArtifactRepository
    private lateinit var resourceService: MockResourceService
    private lateinit var stableVersionRepository: MockStableVersionRepository
    private lateinit var useCase: UploadArtifactUseCase

    @BeforeEach
    fun setUp() {
        // Inicializa fakes/mocks e o use case limpos antes de CADA teste
        notificationService = MockNotificationService()
        artifactRepository = MockArtifactRepository()
        resourceService = MockResourceService()
        stableVersionRepository = MockStableVersionRepository()

        useCase = UploadArtifactUseCase(
            notificationService,
            artifactRepository,
            stableVersionRepository,
            resourceService
        )
    }

    @Test
    fun `deve criar artefato, salvar no repositorio, enviar para o storage e notificar com sucesso`() {
        val artifact = Artifact(
            id = "1",
            version = "12345",
            artifactDateTime = Instant.now(),
            extension = "json"
        )

        val content = "Esse conteúdo é fake".toByteArray()

        val artifactReturned = useCase.run(artifact, content)

        assert(artifactReturned.objectStorageKey() == artifact.objectStorageKey())
        assert(artifactRepository.getRepositorySize() == 1)

        artifactRepository.find(artifact.id, artifact.version).let {
            assertNotNull(it)
            assert(it == artifact)
        }

        assert(notificationService.notifiedArtifacts.size == 1)
        assert(notificationService.notifiedArtifacts.first() == artifact)

        stableVersionRepository.findStableVersion(artifact.id).let {
            assertNotNull(it)
            assert(it.artifactId == artifact.id)
        }
    }

    @Test
    fun `Deve falhar ao criar um artefato com conteudo vazio`() {
        val artifact = Artifact(
            id = "1",
            version = "12345",
            artifactDateTime = Instant.now(),
            extension = "json"
        )

        val emptyByteArray = ByteArray(0)

        assertThrows<NullContentException> { useCase.run(artifact, emptyByteArray) }
    }
}