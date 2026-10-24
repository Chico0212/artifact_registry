package infra.config

import core.application.CreateArtifactUseCase
import core.application.UpdateArtifactUseCase
import core.external.repositories.StableVersionRepository
import core.external.services.ArtifactService
import core.external.services.NotificationService
import core.external.services.ResourceService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class UseCaseConfig {

    @Bean
    fun createArtifactUseCase(
        notificationService: NotificationService,
        artifactService: ArtifactService,
        stableVersionRepository: StableVersionRepository,
        resourceService: ResourceService
    ): CreateArtifactUseCase {
        return CreateArtifactUseCase(
            notificationService,
            artifactService,
            stableVersionRepository,
            resourceService
        )
    }

    @Bean
    fun updateArtifactUseCase(
        notificationService: NotificationService,
        artifactService: ArtifactService,
        stableVersionRepository: StableVersionRepository,
        resourceService: ResourceService
    ): UpdateArtifactUseCase {
        return UpdateArtifactUseCase(
            notificationService,
            artifactService,
            stableVersionRepository,
            resourceService
        )
    }
}