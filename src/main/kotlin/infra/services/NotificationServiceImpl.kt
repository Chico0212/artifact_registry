package infra.services

import core.domain.Artifact
import core.external.services.NotificationService
import org.springframework.beans.factory.annotation.Value
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Service

@Service
class NotificationServiceImpl(
    private val kafkaTemplate: KafkaTemplate<String, String>,
    @Value($$"${app.kafka.topics.artifact-updated}") private val topic: String,
): NotificationService {
    override fun notify(artifact: Artifact) {
        kafkaTemplate.send(topic, artifact.id, artifact.id)
    }
}