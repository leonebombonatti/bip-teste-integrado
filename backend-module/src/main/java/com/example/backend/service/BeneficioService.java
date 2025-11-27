package com.example.backend.service;

import com.example.ejb.BeneficioEjbService;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class BeneficioService {
    
    private final BeneficioEjbService beneficioEjbService;
    
    public BeneficioService(BeneficioEjbService beneficioEjbService) {
        this.beneficioEjbService = beneficioEjbService;
    }
    
    public void transferirBeneficio(Long deId, Long paraId, BigDecimal valor) {
        beneficioEjbService.transfer(deId, paraId, valor);
    }
}
