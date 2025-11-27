import { Component, OnInit } from '@angular/core';
import { Beneficio, BeneficioService } from '../../services/beneficio.service';

@Component({
  selector: 'app-beneficio-list',
  templateUrl: './beneficio-list.component.html',
  styleUrls: ['./beneficio-list.component.css']
})
export class BeneficioListComponent implements OnInit {
  beneficios: Beneficio[] = [];

  constructor(private beneficioService: BeneficioService) {}

  ngOnInit(): void {
    this.carregarBeneficios();
  }

  carregarBeneficios(): void {
    this.beneficioService.getBeneficios().subscribe({
      next: (data) => this.beneficios = data,
      error: (error) => {
        console.error('Erro ao carregar benefícios:', error);
        alert('Erro ao carregar benefícios: ' + error.message);
      }
    });
  }

  recarregar(): void {
    this.carregarBeneficios();
  }

  editar(beneficio: Beneficio): void {
    const novoNome = prompt('Novo nome:', beneficio.nome);
    const novaDescricao = prompt('Nova descrição:', beneficio.descricao);
    const novoValor = prompt('Novo valor:', beneficio.valor.toString());
    
    if (novoNome && novoValor) {
      const beneficioAtualizado: Beneficio = {
        ...beneficio,
        nome: novoNome,
        descricao: novaDescricao || '',
        valor: parseFloat(novoValor)
      };
      
      this.beneficioService.updateBeneficio(beneficio.id!, beneficioAtualizado).subscribe({
        next: () => {
          alert('Benefício atualizado com sucesso!');
          this.carregarBeneficios();
        },
        error: (error) => alert('Erro ao atualizar benefício: ' + error.error)
      });
    }
  }

  deletar(id: number): void {
    if (confirm('Tem certeza que deseja desativar este benefício?')) {
      this.beneficioService.deleteBeneficio(id).subscribe({
        next: () => {
          alert('Benefício desativado com sucesso!');
          this.carregarBeneficios();
        },
        error: (error) => alert('Erro ao desativar benefício: ' + error.error)
      });
    }
  }
}
