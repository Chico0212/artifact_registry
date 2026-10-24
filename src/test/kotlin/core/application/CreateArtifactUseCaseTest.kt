package core.application

import br.com.synchro.core.application.CreateArtifactUseCase
import br.com.synchro.core.external.exceptions.NullContentException
import core.domain.TestArtifact
import infra.repositories.MockArtifactRepository
import infra.services.MockNotificationService
import infra.services.MockResourceService
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CreateArtifactUseCaseTest {
    @Test
    fun `deve criar artefato, salvar no repositorio, enviar para o storage e notificar com sucesso`() {
        val notificationService = MockNotificationService()
        val artifactRepository = MockArtifactRepository()
        val resourceService = MockResourceService()

        val useCase = CreateArtifactUseCase(
            notificationService,
            artifactRepository,
            resourceService
        )

        val artifact = TestArtifact(
            "1",
            "12345",
            "isso é um teste".toByteArray(charset("UTF-8")),
        )

        // Act (Ação)
        val url = useCase.run(artifact)

        // Assert (Verificação de Comportamento e Orquestração)
        // 1. Garante que retornou a URL esperada
        assert(url == artifact.getUrl())

        assert(artifactRepository.getStorage().size == 1)
        assert(artifactRepository.getById(artifact.id) == artifact)

        // 3. Garante que o use case realmente disparou a notificação
        assert(notificationService.notifiedArtifacts.size == 1)
        assert(notificationService.notifiedArtifacts.first() == artifact)
    }

    @Test
    fun `Deve falhar ao criar um artefato com conteudo vazio`() {
        val notificationService = MockNotificationService()
        val artifactRepository = MockArtifactRepository()
        val resourceService = MockResourceService()

        val useCase = CreateArtifactUseCase(
            notificationService,
            artifactRepository,
            resourceService
        )

        val artifact = TestArtifact(
            "1",
            "12345",
            null,
        )

        assertThrows<NullContentException> { useCase.run(artifact) }
    }
}