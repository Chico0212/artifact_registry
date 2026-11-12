package infra.repositories

import core.domain.StableVersion
import core.external.repositories.StableVersionRepository
import infra.repositories.models.StableVersionModel
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Repository
import java.time.OffsetDateTime
import java.time.ZoneOffset

@Repository
class StableVersionRepositoryImpl(
    private val jdbcTemplate: NamedParameterJdbcTemplate,
) : StableVersionRepository {

    private val stableVersionRowMapper = RowMapper { rs, _ ->
        StableVersionModel(
            artifactId = rs.getString("artifact_id"),
            version = rs.getString("version"),
            lastModifiedTimestamp = rs.getObject("last_modified_date", OffsetDateTime::class.java),
        )
    }

    override fun promote(stableVersion: StableVersion) {
        val params = MapSqlParameterSource()
            .addValue("artifact_id", stableVersion.artifactId)
            .addValue("version", stableVersion.version.toString())
            .addValue(
                "last_modified_date",
                OffsetDateTime.ofInstant(stableVersion.lastModified, ZoneOffset.UTC),
            )

        jdbcTemplate.update(
            """
                INSERT INTO stable_version (artifact_id, version, last_modified_date)
                VALUES (:artifact_id, :version, :last_modified_date)
                ON CONFLICT (artifact_id)
                DO UPDATE SET
                    version            = EXCLUDED.version,
                    last_modified_date = EXCLUDED.last_modified_date
                WHERE stable_version.last_modified_date < EXCLUDED.last_modified_date
            """.trimIndent(),
            params,
        )
    }

    override fun findStableVersion(artifactId: String): StableVersion? {
        val params = MapSqlParameterSource()
            .addValue("artifact_id", artifactId)

        return jdbcTemplate.query(
            """
                SELECT artifact_id, version, last_modified_date
                FROM stable_version
                WHERE artifact_id = :artifact_id
            """.trimIndent(),
            params,
            stableVersionRowMapper,
        ).firstOrNull()?.toDomain()
    }

    override fun findAll(): List<StableVersion> =
        jdbcTemplate.query(
            """
                SELECT artifact_id, version, last_modified_date
                FROM stable_version
                ORDER BY artifact_id
            """.trimIndent(),
            stableVersionRowMapper,
        ).map { it.toDomain() }
}