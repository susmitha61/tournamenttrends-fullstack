package com.project.recommendationservice;

import com.project.recommendationservice.repository.RecommendationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest(
        classes = RecommendationserviceApplication.class,
        properties = {
                "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration"
        }
)
class RecommendationserviceApplicationTests {

    @MockBean
    private RecommendationRepository repository;

    @Test
    void contextLoads() {
    }

}