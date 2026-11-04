package infra.repositories

import core.domain.Artifact
import core.external.repositories.ArtifactRepository
import infra.repositories.models.ArtifactModel
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Repository
import java.time.OffsetDateTime
import java.time.ZoneOffset

@Repository
class ArtifactRepositoryImpl(
    private val jdbcTemplate: NamedParameterJdbcTemplate,
) : ArtifactRepository {

    private val artifactRowMapper = RowMapper { rs, _ ->
        ArtifactModel(
            artifactId = rs.getString("id"),
            version = rs.getString("version"),
            extension = rs.getString("extension"),
            objectKey = rs.getString("object_key"),
            artifactTimestamp = rs.getObject("artifact_timestamp", OffsetDateTime::class.java),
        )
    }

    override fun add(artifact: Artifact) {
        val params = MapSqlParameterSource()
            .addValue("id", artifact.id)
            .addValue("version", artifact.version.toString())
            .addValue("extension", artifact.extension)
            .addValue("object_key", artifact.objectStorageKey())
            .addValue(
                "artifact_timestamp",
                OffsetDateTime.ofInstant(artifact.artifactDateTime, ZoneOffset.UTC),
            )

        jdbcTemplate.update(
            """
                INSERT INTO artifact (id, version, extension, object_key, artifact_timestamp)
                VALUES (:id, :version, :extension, :object_key, :artifact_timestamp)
            """.trimIndent(),
            params,
        )
    }

    override fun delete(artifactId: String, artifactVersion: String) {
        val params = MapSqlParameterSource()
            .addValue("id", artifactId)
            .addValue("version", artifactVersion)

        jdbcTemplate.update(
            """
                DELETE FROM artifact
                WHERE id = :id AND version = :version
            """.trimIndent(),
            params,
        )
    }

    override fun findVersions(artifactId: String): List<Artifact> {
        val params = MapSqlParameterSource()
            .addValue("id", artifactId)

        return jdbcTemplate.query(
            """
                SELECT id, version, extension, object_key, artifact_timestamp
                FROM artifact
                WHERE id = :id
                ORDER BY artifact_timestamp DESC
            """.trimIndent(),
            params,
            artifactRowMapper,
        ).map { it.toDomain() }
    }

    override fun find(artifactId: String, artifactVersion: String): Artifact? {
        val params = MapSqlParameterSource()
            .addValue("id", artifactId)
            .addValue("version", artifactVersion)

        return jdbcTemplate.query(
            """
                SELECT id, version, extension, object_key, artifact_timestamp
                FROM artifact
                WHERE id = :id AND version = :version
            """.trimIndent(),
            params,
            artifactRowMapper,
        ).firstOrNull()?.toDomain()
    }

    override fun findAll(): List<Artifact> =
        jdbcTemplate.query(
            """
                SELECT id, version, extension, object_key, artifact_timestamp
                FROM artifact
                ORDER BY id, artifact_timestamp DESC
            """.trimIndent(),
            artifactRowMapper,
        ).map { it.toDomain() }
}