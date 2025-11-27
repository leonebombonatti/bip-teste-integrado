package com.example.ejb;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BeneficioEjbServiceTest {

    @Mock
    private EntityManager em;

    private BeneficioEjbService beneficioEjbService;

    private Beneficio beneficioA;
    private Beneficio beneficioB;

    @BeforeEach
    void setUp() throws Exception {
        beneficioEjbService = new BeneficioEjbService();
        
        Field emField = BeneficioEjbService.class.getDeclaredField("em");
        emField.setAccessible(true);
        emField.set(beneficioEjbService, em);

        beneficioA = new Beneficio("Beneficio A", "Descrição A", new BigDecimal("1000.00"), true);
        beneficioA.setId(1L);
        
        beneficioB = new Beneficio("Beneficio B", "Descrição B", new BigDecimal("500.00"), true);
        beneficioB.setId(2L);
    }

    @Test
    void transferencia_Sucesso() {
        when(em.find(eq(Beneficio.class), eq(1L), eq(LockModeType.PESSIMISTIC_WRITE))).thenReturn(beneficioA);
        when(em.find(eq(Beneficio.class), eq(2L), eq(LockModeType.PESSIMISTIC_WRITE))).thenReturn(beneficioB);

        assertDoesNotThrow(() -> beneficioEjbService.transfer(1L, 2L, new BigDecimal("300.00")));

        assertEquals(new BigDecimal("700.00"), beneficioA.getValor());
        assertEquals(new BigDecimal("800.00"), beneficioB.getValor());
        verify(em, times(1)).merge(beneficioA);
        verify(em, times(1)).merge(beneficioB);
    }

    @Test
    void transferencia_SaldoInsuficiente_LancaExcecao() {
        when(em.find(eq(Beneficio.class), eq(1L), eq(LockModeType.PESSIMISTIC_WRITE))).thenReturn(beneficioA);
        when(em.find(eq(Beneficio.class), eq(2L), eq(LockModeType.PESSIMISTIC_WRITE))).thenReturn(beneficioB);

        IllegalStateException exception = assertThrows(IllegalStateException.class, 
            () -> beneficioEjbService.transfer(1L, 2L, new BigDecimal("1500.00")));

        assertTrue(exception.getMessage().contains("Saldo insuficiente"));
    }

    @Test
    void transferencia_BeneficioNaoEncontrado_LancaExcecao() {
        when(em.find(eq(Beneficio.class), eq(1L), eq(LockModeType.PESSIMISTIC_WRITE))).thenReturn(null);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.transfer(1L, 2L, new BigDecimal("100.00")));

        assertTrue(exception.getMessage().contains("Benefício não encontrado"));
    }

    @Test
    void transferencia_BeneficioInativo_LancaExcecao() {
        beneficioA.setAtivo(false);
        when(em.find(eq(Beneficio.class), eq(1L), eq(LockModeType.PESSIMISTIC_WRITE))).thenReturn(beneficioA);
        when(em.find(eq(Beneficio.class), eq(2L), eq(LockModeType.PESSIMISTIC_WRITE))).thenReturn(beneficioB);

        IllegalStateException exception = assertThrows(IllegalStateException.class, 
            () -> beneficioEjbService.transfer(1L, 2L, new BigDecimal("100.00")));

        assertTrue(exception.getMessage().contains("inativo"));
    }

    @Test
    void transferencia_ValorZero_LancaExcecao() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.transfer(1L, 2L, BigDecimal.ZERO));

        assertTrue(exception.getMessage().contains("positivo"));
    }

    @Test
    void transferencia_MesmoBeneficio_LancaExcecao() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> beneficioEjbService.transfer(1L, 1L, new BigDecimal("100.00")));

        assertTrue(exception.getMessage().contains("mesmo benefício"));
    }
}
