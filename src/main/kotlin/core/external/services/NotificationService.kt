package neto.francisco.core.external.services

import neto.francisco.core.domain.Artifact

interface NotificationService {
    fun notify(artifact: Artifact)
}