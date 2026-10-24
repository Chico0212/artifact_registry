package infra.services

import neto.francisco.core.domain.Artifact
import neto.francisco.core.external.services.NotificationService

class MockNotificationService : NotificationService {
    // Lista para inspecionar o que foi notificado
    val notifiedArtifacts = mutableListOf<Artifact>()

    override fun notify(artifact: Artifact) {
        notifiedArtifacts.add(artifact)
    }
}