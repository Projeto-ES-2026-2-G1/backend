package com.projeto.backend;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mockStatic;

@SpringBootTest
class BackendApplicationTests extends AbstractIntegrationTest {

    @Test
    void contextLoads() {
        BackendApplication application = new BackendApplication();
        assertNotNull(application);
    }

    @Test
    void mainMethodStartsApplication() {
        try (MockedStatic<SpringApplication> mockedSpringApplication = mockStatic(SpringApplication.class)) {
            mockedSpringApplication.when(() -> SpringApplication.run(BackendApplication.class, new String[]{}))
                    .thenReturn(null);

            BackendApplication.main(new String[]{});

            mockedSpringApplication.verify(() -> SpringApplication.run(BackendApplication.class, new String[]{}));
        }
    }
}
