package infra.config

import core.application.DownloadArtifactUseCase
import core.application.FindArtifactMetadataUseCase
import core.application.RollbackArtifactUseCase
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
    ): UploadArtifactUseCase = UploadArtifactUseCase(
        notificationService = notificationService,
        artifactRepository = artifactRepository,
        stableVersionRepository = stableVersionRepository,
        resourceService = resourceService
    )

    @Bean
    fun downloadArtifactUseCase(
        resourceService: ResourceService,
        stableVersionRepository: StableVersionRepository,
        artifactRepository: ArtifactRepository,
    ): DownloadArtifactUseCase = DownloadArtifactUseCase(
        stableVersionRepository = stableVersionRepository,
        artifactRepository = artifactRepository,
        resourceService = resourceService
    )

    @Bean
    fun rollbackArtifactUseCase(
        stableVersionRepository: StableVersionRepository,
        artifactRepository: ArtifactRepository,
        notificationService: NotificationService,
    ): RollbackArtifactUseCase = RollbackArtifactUseCase(
        stableVersionRepository = stableVersionRepository,
        artifactRepository = artifactRepository,
        notificationService = notificationService
    )

    @Bean
    fun listArtifactsUseCase(
        stableVersionRepository: StableVersionRepository,
        artifactRepository: ArtifactRepository,
    ): FindArtifactMetadataUseCase = FindArtifactMetadataUseCase(
        stableVersionRepository = stableVersionRepository,
        artifactRepository = artifactRepository,
    )
}