package infra.services

import br.com.synchro.core.domain.Artifact
import br.com.synchro.core.external.NotificationService

class MockNotificationService : NotificationService {
    // Lista para inspecionar o que foi notificado
    val notifiedArtifacts = mutableListOf<Artifact>()

    override fun notify(artifact: Artifact) {
        notifiedArtifacts.add(artifact)
    }
}