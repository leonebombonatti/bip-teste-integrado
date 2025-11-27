package com.example.backend.service;

import com.example.ejb.BeneficioEjbService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BeneficioServiceTest {

    @Mock
    private BeneficioEjbService beneficioEjbService;

    private BeneficioService beneficioService;

    @BeforeEach
    void setUp() {
        beneficioService = new BeneficioService(beneficioEjbService);
    }

    @Test
    void transferirBeneficio_Sucesso() {
        Long deId = 1L;
        Long paraId = 2L;
        BigDecimal valor = new BigDecimal("300.00");
        
        doNothing().when(beneficioEjbService).transfer(deId, paraId, valor);

        assertDoesNotThrow(() -> 
            beneficioService.transferirBeneficio(deId, paraId, valor)
        );

        verify(beneficioEjbService, times(1)).transfer(deId, paraId, valor);
    }

    @Test
    void transferirBeneficio_PropagaExcecao() {
        Long deId = 1L;
        Long paraId = 2L;
        BigDecimal valor = new BigDecimal("1500.00");
        
        doThrow(new RuntimeException("Erro no EJB"))
            .when(beneficioEjbService).transfer(deId, paraId, valor);

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
            beneficioService.transferirBeneficio(deId, paraId, valor)
        );

        assertEquals("Erro no EJB", exception.getMessage());
        verify(beneficioEjbService, times(1)).transfer(deId, paraId, valor);
    }
}
