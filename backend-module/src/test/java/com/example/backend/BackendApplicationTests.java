package com.example.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class BackendApplicationTests {

    @Test
    void contextLoads() {
        // Testa se o contexto do Spring Boot carrega corretamente
    }

    @Test
    void mainMethodStartsApplication() {
        // Testa se o método main inicia a aplicação sem erros
        BackendApplication.main(new String[] {});
    }
}
