package junrain.config

import org.springframework.context.annotation.Configuration
import org.testcontainers.containers.MySQLContainer
import org.testcontainers.utility.DockerImageName

@Configuration
class MySqlTestContainersConfig {
    companion object {
        private val mySqlContainer: MySQLContainer<*> =
            MySQLContainer(DockerImageName.parse("mysql:8.0"))
                .apply {
                    withDatabaseName("rain_member_db")
                    withUsername("root")
                    withPassword("1234")
                    withExposedPorts(3306)
                    withInitScript("db/migration/init.sql")
                    withCommand(
                        "--character-set-server=utf8mb4",
                        "--collation-server=utf8mb4_general_ci",
                        "--skip-character-set-client-handshake",
                    )
                    withReuse(true)
                    start()
                }

        init {
            val r2dbcUrl = "r2dbc:mysql://${mySqlContainer.host}:${mySqlContainer.firstMappedPort}/${mySqlContainer.databaseName}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Seoul&characterEncoding=UTF-8"
            System.setProperty("spring.r2dbc.url", r2dbcUrl)
            System.setProperty("spring.r2dbc.username", mySqlContainer.username)
            System.setProperty("spring.r2dbc.password", mySqlContainer.password)
        }
    }
}