package infra.services

import br.com.synchro.core.domain.Artifact
import br.com.synchro.core.external.NotificationService

class MockNotificationService: NotificationService {
    override fun notify(artifact: Artifact) {
        return
    }
}