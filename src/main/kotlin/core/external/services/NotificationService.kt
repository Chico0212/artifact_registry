package br.com.synchro.core.external.services

import br.com.synchro.core.domain.Artifact

interface NotificationService {
    fun notify(artifact: Artifact)
}