package infra.services

import core.domain.Artifact
import core.external.services.ResourceService
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest
import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.model.HeadObjectRequest
import software.amazon.awssdk.services.s3.model.NoSuchKeyException
import software.amazon.awssdk.services.s3.model.PutObjectRequest

@Service
class ResourceServiceImpl(
    private val s3Client: S3Client,
    @Value($$"${app.storage.bucket}") private val bucket: String,
): ResourceService {
    override fun put(artifact: Artifact, content: ByteArray) {
        content.inputStream().use { stream ->
            s3Client.putObject(
                PutObjectRequest.builder()
                    .bucket(bucket)
                    .key(artifact.objectStorageKey())
                    .build(),
                RequestBody.fromInputStream(stream, content.size.toLong())
            )
        }
    }

    override fun get(artifact: Artifact): ByteArray {
        val response = s3Client.getObject(
            GetObjectRequest.builder()
                .bucket(bucket)
                .key(artifact.objectStorageKey())
                .build()
        )

        return response.readAllBytes()
    }

    override fun exists(artifact: Artifact): Boolean {
        return try {
            s3Client.headObject(
                HeadObjectRequest.builder()
                    .bucket(bucket)
                    .key(artifact.objectStorageKey())
                    .build()
            )
            true
        } catch (_: NoSuchKeyException) {
            false
        }
    }

    override fun delete(artifact: Artifact) {
        s3Client.deleteObject(
            DeleteObjectRequest.builder()
                .bucket(bucket)
                .key(artifact.objectStorageKey())
                .build()
        )
    }
}