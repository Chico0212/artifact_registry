package infra.config

import org.apache.catalina.authenticator.BasicAuthenticator
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.core.ServiceConfiguration
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.S3Configuration
import java.net.URI

@Configuration
class StorageConfig {

    @Bean
    fun storageClient(
        @Value($$"${app.storage.endpoint}") endpoint: String,
        @Value($$"${app.storage.access-key}") accessKey: String,
        @Value($$"${app.storage.secret-key}") secretKey: String,
        @Value($$"${app.storage.region}") region: String
    ) = S3Client.builder()
        .endpointOverride(URI.create(endpoint))
        .region(Region.of(region))
        .credentialsProvider(
            StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey))
        )
        .serviceConfiguration(
            S3Configuration.builder().pathStyleAccessEnabled(true).build()
        )
        .build()
}