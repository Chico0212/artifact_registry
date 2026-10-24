package br.com.synchro.core.external

import br.com.synchro.core.domain.Artifact

interface NotificationService {
    fun notify(artifact: Artifact)
}