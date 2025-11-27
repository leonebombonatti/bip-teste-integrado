import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Beneficio, BeneficioService } from '../../services/beneficio.service';

@Component({
  selector: 'app-transferencia-form',
  templateUrl: './transferencia-form.component.html',
  styleUrls: ['./transferencia-form.component.css']
})
export class TransferenciaFormComponent implements OnInit {
  transferenciaForm: FormGroup;
  beneficios: Beneficio[] = [];
  beneficiosAtivos: Beneficio[] = [];
  saldoDisponivel: number = 0;
  transferindo: boolean = false;
  mensagem: string = '';
  sucesso: boolean = false;

  constructor(
    private fb: FormBuilder,
    private beneficioService: BeneficioService
  ) {
    this.transferenciaForm = this.fb.group({
      deId: ['', Validators.required],
      paraId: ['', Validators.required],
      valor: ['', [Validators.required, Validators.min(0.01)]]
    });
  }

  ngOnInit(): void {
    this.carregarBeneficios();
  }

  carregarBeneficios(): void {
    this.beneficioService.getBeneficios().subscribe({
      next: (data) => {
        this.beneficios = data;
        this.beneficiosAtivos = data.filter(b => b.ativo);
      },
      error: (error) => {
        console.error('Erro ao carregar benefícios:', error);
        alert('Erro ao carregar benefícios: ' + error.message);
      }
    });
  }

  onBeneficioSelecionado(): void {
    const deId = this.transferenciaForm.get('deId')?.value;
    const beneficio = this.beneficios.find(b => b.id === deId);
    this.saldoDisponivel = beneficio ? beneficio.valor : 0;
    
    const valorControl = this.transferenciaForm.get('valor');
    if (valorControl) {
      valorControl.setValidators([
        Validators.required,
        Validators.min(0.01),
        Validators.max(this.saldoDisponivel)
      ]);
      valorControl.updateValueAndValidity();
    }
  }

  onSubmit(): void {
    if (this.transferenciaForm.valid) {
      this.transferindo = true;
      this.mensagem = '';

      const { deId, paraId, valor } = this.transferenciaForm.value;

      this.beneficioService.transferir(deId, paraId, valor).subscribe({
        next: (response) => {
          this.sucesso = true;
          this.mensagem = response;
          this.transferenciaForm.reset();
          this.saldoDisponivel = 0;
          this.carregarBeneficios();
        },
        error: (error) => {
          this.sucesso = false;
          this.mensagem = error.error || 'Erro na transferência';
        },
        complete: () => this.transferindo = false
      });
    }
  }

  limpar(): void {
    this.transferenciaForm.reset();
    this.mensagem = '';
    this.saldoDisponivel = 0;
  }
}
