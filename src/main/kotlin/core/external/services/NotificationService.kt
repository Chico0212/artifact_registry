package core.external.services

import core.domain.Artifact

interface NotificationService {
    fun notify(artifact: Artifact)
}