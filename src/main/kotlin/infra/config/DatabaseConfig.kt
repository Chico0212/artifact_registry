package infra.config

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import javax.sql.DataSource

@Configuration
class DatabaseConfig(
    @Value($$"${app.database.url}") private val url: String,
    @Value($$"${app.database.username}") private val username: String,
    @Value($$"${app.database.password}") private val password: String,
    @Value($$"${app.database.pool.maximum-size}") private val maximumPoolSize: Int,
    @Value($$"${app.database.pool.minimum-idle}") private val minimumIdle: Int,
    @Value($$"${app.database.pool.connection-timeout-ms}") private val connectionTimeoutMs: Long,
) {

    @Bean
    fun dataSource(): DataSource {
        val config = HikariConfig().apply {
            jdbcUrl = url
            this.username = this@DatabaseConfig.username
            this.password = this@DatabaseConfig.password
            driverClassName = "org.postgresql.Driver"
            poolName = "artifact-registry-pool"
            maximumPoolSize = this@DatabaseConfig.maximumPoolSize
            minimumIdle = this@DatabaseConfig.minimumIdle
            connectionTimeout = connectionTimeoutMs
        }
        return HikariDataSource(config)
    }
}