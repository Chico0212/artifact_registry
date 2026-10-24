package core.application

import br.com.synchro.core.application.CreateArtifactUseCase
import br.com.synchro.core.application.UpdateArtifactUseCase
import br.com.synchro.core.domain.Artifact
import br.com.synchro.core.external.exceptions.ArtifactNotFoundException
import br.com.synchro.core.external.exceptions.NullContentException
import infra.repositories.ArtifactRepository
import infra.repositories.MockStableVersionRepository
import infra.services.ArtifactService
import infra.services.MockNotificationService
import infra.services.MockResourceService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.LocalDateTime

class UpdateArtifactUseCaseTest {

    private lateinit var notificationService: MockNotificationService
    private lateinit var artifactService: ArtifactService
    private lateinit var resourceService: MockResourceService
    private lateinit var stableVersionRepository: MockStableVersionRepository
    private lateinit var useCase: UpdateArtifactUseCase
    private lateinit var createUseCase: CreateArtifactUseCase


    @BeforeEach
    fun setUp() {
        // Inicializa fakes/mocks e o use case limpos antes de CADA teste
        notificationService = MockNotificationService()
        artifactService = ArtifactService(ArtifactRepository())
        resourceService = MockResourceService()
        stableVersionRepository = MockStableVersionRepository()

        createUseCase = CreateArtifactUseCase(
            notificationService,
            artifactService,
            stableVersionRepository,
            resourceService
        )

        useCase = UpdateArtifactUseCase(
            notificationService,
            artifactService,
            stableVersionRepository,
            resourceService
        )
    }

    @Test
    fun `deve atualizar artefato, salvar no repositorio, enviar para o storage e notificar com sucesso`() {
        val artifact = Artifact(
            id = "1",
            version = "12345",
            content = "isso é um teste".toByteArray(),
            dateTime = LocalDateTime.now(),
            extension = "json"
        )

        createUseCase.run(artifact)

        val updatedArtifact = useCase.run(artifact)

        assert(updatedArtifact == artifact)
        assert(artifactService.repository.getStorage().size == 1)
        assert(artifactService.getById(artifact.id) == artifact)
        assert(notificationService.notifiedArtifacts.size == 2)
        assert(notificationService.notifiedArtifacts.first() == artifact)
    }

    @Test
    fun `Deve falhar ao atualizar um artefato com conteudo vazio`() {
        val artifact = Artifact(
            id = "1",
            version = "12345",
            content = null,
            dateTime = LocalDateTime.now(),
            extension = "json"
        )

        assertThrows<NullContentException> { useCase.run(artifact) }
    }

    @Test
    fun `deve falhar ao atualizar artefato inexistente no banco`() {
        val artifact = Artifact(
            id = "1",
            version = "12345",
            content = "isso é um teste".toByteArray(),
            dateTime = LocalDateTime.now(),
            extension = "json"
        )

        assertThrows<ArtifactNotFoundException> { useCase.run(artifact) }

        assert(artifactService.repository.getStorage().isEmpty())
        assert(artifactService.getById(artifact.id) == null)
        assert(notificationService.notifiedArtifacts.isEmpty())
    }

}