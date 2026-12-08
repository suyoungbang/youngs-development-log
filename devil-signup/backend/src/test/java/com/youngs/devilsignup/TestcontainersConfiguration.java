package com.youngs.devilsignup;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

/** 테스트할 때 Docker로 진짜 MySQL을 띄우고, Spring이 그 DB에 붙게 한다. */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    MySQLContainer mysqlContainer() {
        // compose.yaml과 같은 버전
        return new MySQLContainer(DockerImageName.parse("mysql:8.4"));
    }
}
