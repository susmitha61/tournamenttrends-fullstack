package com.project.userprofileservice;

import com.google.gson.Gson;
import com.project.userprofileservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.kafka.core.KafkaTemplate;

@SpringBootTest(
        classes = UserprofileserviceApplication.class,
        properties = {
                "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration"
        }
)
class UserprofileserviceApplicationTests {

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private KafkaTemplate<String, String> kafkaTemplate; 

    @MockBean
    private Gson gson; 

    @Test
    void contextLoads() {
    }
}