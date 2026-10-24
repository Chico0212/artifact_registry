package infra.services

import core.domain.Artifact
import core.external.services.NotificationService
import org.springframework.stereotype.Service

@Service
class NotificationServiceImpl: NotificationService {
    override fun notify(artifact: Artifact) {
        TODO("Not yet implemented")
    }
}