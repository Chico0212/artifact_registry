package core.application

import br.com.synchro.core.application.CreateArtifactUseCase
import core.domain.TestArtifact
import infra.services.MockArtifactRepositry
import infra.services.MockNotificationService
import infra.services.MockResourceService
import org.junit.jupiter.api.Test

class CreateArtifactUseCaseTest {
    @Test
    fun `Cria artefato com sucesso`(){
        val useCase = CreateArtifactUseCase(
            MockNotificationService(),
            MockArtifactRepositry(),
            MockResourceService()
        )

        val artifact = TestArtifact(
            "1",
            "12345",
            "isso é um teste".toByteArray(charset("UTF-8")),
        )

        val url = useCase.run(artifact)

        assert(url == artifact.getUrl())
    }
}