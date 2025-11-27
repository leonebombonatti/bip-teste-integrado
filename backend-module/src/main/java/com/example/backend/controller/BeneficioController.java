package com.example.backend.controller;

import com.example.backend.entity.Beneficio;
import com.example.backend.service.BeneficioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/beneficios")
@CrossOrigin(origins = "http://localhost:4200")
@Tag(name = "Benefícios", description = "API para gerenciamento de benefícios e transferências")
public class BeneficioController {

    @PersistenceContext
    private EntityManager em;
    
    private final BeneficioService beneficioService;
    
    public BeneficioController(BeneficioService beneficioService) {
        this.beneficioService = beneficioService;
    }

    @Operation(summary = "Listar benefícios ativos", description = "Retorna todos os benefícios ativos ordenados por ID")
    @ApiResponse(responseCode = "200", description = "Lista de benefícios recuperada com sucesso")
    @GetMapping
    public List<Beneficio> list() {
        return em.createQuery("SELECT b FROM Beneficio b WHERE b.ativo = true ORDER BY b.id", Beneficio.class)
                .getResultList();
    }
    
    @Operation(summary = "Buscar benefício por ID", description = "Retorna um benefício específico pelo seu ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Benefício encontrado"),
        @ApiResponse(responseCode = "404", description = "Benefício não encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Beneficio> getById(
            @Parameter(description = "ID do benefício", example = "1") 
            @PathVariable Long id) {
        Beneficio beneficio = em.find(Beneficio.class, id);
        return beneficio != null ? ResponseEntity.ok(beneficio) : ResponseEntity.notFound().build();
    }
    
    @Operation(summary = "Criar novo benefício", description = "Cria um novo benefício com os dados fornecidos")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Benefício criado com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos fornecidos")
    })
    @PostMapping
    @Transactional
    public ResponseEntity<Beneficio> create(
            @Parameter(description = "Dados do novo benefício") 
            @RequestBody Beneficio beneficio) {
        if (beneficio.getNome() == null || beneficio.getNome().trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        if (beneficio.getValor() == null || beneficio.getValor().compareTo(BigDecimal.ZERO) < 0) {
            return ResponseEntity.badRequest().build();
        }
        
        beneficio.setAtivo(true);
        em.persist(beneficio);
        return ResponseEntity.ok(beneficio);
    }
    
    @Operation(summary = "Atualizar benefício", description = "Atualiza um benefício existente com os novos dados")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Benefício atualizado com sucesso"),
        @ApiResponse(responseCode = "404", description = "Benefício não encontrado")
    })
    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<Beneficio> update(
            @Parameter(description = "ID do benefício a ser atualizado", example = "1") 
            @PathVariable Long id,
            @Parameter(description = "Novos dados do benefício") 
            @RequestBody Beneficio beneficioAtualizado) {
        Beneficio beneficio = em.find(Beneficio.class, id);
        if (beneficio == null) {
            return ResponseEntity.notFound().build();
        }
        
        beneficio.setNome(beneficioAtualizado.getNome());
        beneficio.setDescricao(beneficioAtualizado.getDescricao());
        beneficio.setValor(beneficioAtualizado.getValor());
        beneficio.setAtivo(beneficioAtualizado.getAtivo());
        
        em.merge(beneficio);
        return ResponseEntity.ok(beneficio);
    }
    
    @Operation(summary = "Desativar benefício", description = "Desativa um benefício (soft delete)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Benefício desativado com sucesso"),
        @ApiResponse(responseCode = "404", description = "Benefício não encontrado")
    })
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID do benefício a ser desativado", example = "1") 
            @PathVariable Long id) {
        Beneficio beneficio = em.find(Beneficio.class, id);
        if (beneficio == null) {
            return ResponseEntity.notFound().build();
        }
        
        beneficio.setAtivo(false);
        em.merge(beneficio);
        return ResponseEntity.noContent().build();
    }
    
    @Operation(
        summary = "Transferir valor entre benefícios", 
        description = "Realiza transferência segura de valor entre dois benefícios."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Transferência realizada com sucesso"),
        @ApiResponse(responseCode = "400", description = "Erro na transferência (saldo insuficiente, benefício inativo, etc.)")
    })
    @PostMapping("/transferir")
    public ResponseEntity<String> transferir(
            @Parameter(description = "ID do benefício de origem", example = "1") 
            @RequestParam Long deId,
            @Parameter(description = "ID do benefício de destino", example = "2") 
            @RequestParam Long paraId,
            @Parameter(description = "Valor a ser transferido (deve ser positivo)", example = "100.00") 
            @RequestParam BigDecimal valor) {
        try {
            beneficioService.transferirBeneficio(deId, paraId, valor);
            return ResponseEntity.ok("Transferência realizada com sucesso");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro na transferência: " + e.getMessage());
        }
    }
}
