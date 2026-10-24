package core.application

import neto.francisco.core.application.CreateArtifactUseCase
import neto.francisco.core.domain.Artifact
import neto.francisco.core.external.exceptions.NullContentException
import infra.repositories.ArtifactRepository
import infra.repositories.MockStableVersionRepository
import infra.services.ArtifactService
import infra.services.MockNotificationService
import infra.services.MockResourceService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.LocalDateTime

class CreateArtifactUseCaseTest {

    private lateinit var notificationService: MockNotificationService
    private lateinit var artifactService: ArtifactService
    private lateinit var resourceService: MockResourceService
    private lateinit var stableVersionRepository: MockStableVersionRepository
    private lateinit var useCase: CreateArtifactUseCase

    @BeforeEach
    fun setUp() {
        // Inicializa fakes/mocks e o use case limpos antes de CADA teste
        notificationService = MockNotificationService()
        artifactService = ArtifactService(ArtifactRepository())
        resourceService = MockResourceService()
        stableVersionRepository = MockStableVersionRepository()

        useCase = CreateArtifactUseCase(
            notificationService,
            artifactService,
            stableVersionRepository,
            resourceService
        )
    }

    @Test
    fun `deve criar artefato, salvar no repositorio, enviar para o storage e notificar com sucesso`() {
        val artifact = Artifact(
            id = "1",
            version = "12345",
            content = "isso é um teste".toByteArray(),
            dateTime = LocalDateTime.now(),
            extension = "json"
        )

        val artifactReturned = useCase.run(artifact)

        assert(artifactReturned.getUrl() == artifact.getUrl())
        assert(artifactService.repository.getStorage().size == 1)
        assert(artifactService.getById(artifact.id) == artifact)
        assert(notificationService.notifiedArtifacts.size == 1)
        assert(notificationService.notifiedArtifacts.first() == artifact)
    }

    @Test
    fun `Deve falhar ao criar um artefato com conteudo vazio`() {
        val artifact = Artifact(
            id = "1",
            version = "12345",
            content = null,
            dateTime = LocalDateTime.now(),
            extension = "json"
        )

        assertThrows<NullContentException> { useCase.run(artifact) }
    }
}