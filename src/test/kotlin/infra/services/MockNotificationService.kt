package infra.services

import core.domain.Artifact
import core.external.services.NotificationService

class MockNotificationService : NotificationService {
    val notifiedArtifacts = mutableListOf<Artifact>()

    override fun notify(artifact: Artifact) {
        notifiedArtifacts.add(artifact)
    }
}