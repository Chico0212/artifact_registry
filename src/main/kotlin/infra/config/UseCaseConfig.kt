package infra.config

import core.application.DownloadArtifactUseCase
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
    fun uploadArtifactUseCase(
        notificationService: NotificationService,
        artifactRepository: ArtifactRepository,
        stableVersionRepository: StableVersionRepository,
        resourceService: ResourceService
    ): UploadArtifactUseCase {
        return UploadArtifactUseCase(
            notificationService = notificationService,
            artifactRepository = artifactRepository,
            stableVersionRepository = stableVersionRepository,
            resourceService = resourceService
        )
    }

    @Bean
    fun downloadArtifactUseCase(
        resourceService: ResourceService,
        stableVersionRepository: StableVersionRepository,
        artifactRepository: ArtifactRepository,
    ): DownloadArtifactUseCase {
        return DownloadArtifactUseCase(
            stableVersionRepository = stableVersionRepository,
            artifactRepository = artifactRepository,
            resourceService = resourceService
        )
    }
}