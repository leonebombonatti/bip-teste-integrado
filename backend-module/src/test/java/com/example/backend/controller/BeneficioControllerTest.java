package com.example.backend.controller;

import com.example.backend.entity.Beneficio;
import com.example.backend.service.BeneficioService;
import com.example.backend.testdata.TestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BeneficioControllerTest {

    @Mock
    private EntityManager em;

    @Mock
    private BeneficioService beneficioService;

    @InjectMocks
    private BeneficioController beneficioController;

    private Beneficio beneficioA;
    private Beneficio beneficioB;

    @BeforeEach
    void setUp() {
        beneficioA = TestData.createBeneficioA();
        beneficioB = TestData.createBeneficioB();
    }

    @Test
    void testListarBeneficios() {
        List<Beneficio> beneficios = Arrays.asList(beneficioA, beneficioB);
        TypedQuery<Beneficio> query = mock(TypedQuery.class);
        
        when(em.createQuery(anyString(), eq(Beneficio.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(beneficios);

        List<Beneficio> resultado = beneficioController.list();

        assertEquals(2, resultado.size());
        assertEquals("Beneficio A", resultado.get(0).getNome());
        assertEquals("Beneficio B", resultado.get(1).getNome());
    }

    @Test
    void testBuscarBeneficioPorId_Encontrado() {
        when(em.find(Beneficio.class, 1L)).thenReturn(beneficioA);

        ResponseEntity<Beneficio> response = beneficioController.getById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Beneficio A", response.getBody().getNome());
    }

    @Test
    void testBuscarBeneficioPorId_NaoEncontrado() {
        when(em.find(Beneficio.class, 99L)).thenReturn(null);

        ResponseEntity<Beneficio> response = beneficioController.getById(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testTransferir_Sucesso() {
        doNothing().when(beneficioService).transferirBeneficio(1L, 2L, new BigDecimal("100.00"));

        ResponseEntity<String> response = beneficioController.transferir(1L, 2L, new BigDecimal("100.00"));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Transferência realizada com sucesso", response.getBody());
    }

    @Test
    void testTransferir_Erro() {
        doThrow(new RuntimeException("Saldo insuficiente"))
            .when(beneficioService).transferirBeneficio(1L, 2L, new BigDecimal("1500.00"));

        ResponseEntity<String> response = beneficioController.transferir(1L, 2L, new BigDecimal("1500.00"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().contains("Saldo insuficiente"));
    }
}
