package com.example.backend.testdata;

import com.example.backend.entity.Beneficio;
import java.math.BigDecimal;

public class TestData {

    public static Beneficio createBeneficioA() {
        Beneficio beneficio = new Beneficio();
        beneficio.setId(1L);
        beneficio.setNome("Beneficio A");
        beneficio.setDescricao("Descrição A");
        beneficio.setValor(new BigDecimal("1000.00"));
        beneficio.setAtivo(true);
        beneficio.setVersion(0L);
        return beneficio;
    }

    public static Beneficio createBeneficioB() {
        Beneficio beneficio = new Beneficio();
        beneficio.setId(2L);
        beneficio.setNome("Beneficio B");
        beneficio.setDescricao("Descrição B");
        beneficio.setValor(new BigDecimal("500.00"));
        beneficio.setAtivo(true);
        beneficio.setVersion(0L);
        return beneficio;
    }

    public static Beneficio createInactiveBeneficio() {
        Beneficio beneficio = new Beneficio();
        beneficio.setId(3L);
        beneficio.setNome("Beneficio Inativo");
        beneficio.setDescricao("Descrição Inativo");
        beneficio.setValor(new BigDecimal("200.00"));
        beneficio.setAtivo(false);
        beneficio.setVersion(0L);
        return beneficio;
    }
}
