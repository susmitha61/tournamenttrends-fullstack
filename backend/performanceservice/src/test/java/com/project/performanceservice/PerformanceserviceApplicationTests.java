package com.project.performanceservice;

import com.project.performanceservice.repository.PlayerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest(
        properties = {
                "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration"
        }
)
class PerformanceserviceApplicationTests {

    @MockBean
    private PlayerRepository playerRepository;

    @Test
    void contextLoads() {
    }
}