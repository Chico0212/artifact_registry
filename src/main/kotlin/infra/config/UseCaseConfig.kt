package infra.config

import core.application.UploadArtifactUseCase
import core.external.repositories.ArtifactRepository
import core.external.repositories.StableVersionRepository
import core.external.services.NotificationService
import core.external.services.ResourceService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class UseCaseConfig {

    @Bean
    fun createArtifactUseCase(
        notificationService: NotificationService,
        artifactRepository: ArtifactRepository,
        stableVersionRepository: StableVersionRepository,
        resourceService: ResourceService
    ): UploadArtifactUseCase {
        return UploadArtifactUseCase(
            notificationService,
            artifactRepository,
            stableVersionRepository,
            resourceService
        )
    }
}