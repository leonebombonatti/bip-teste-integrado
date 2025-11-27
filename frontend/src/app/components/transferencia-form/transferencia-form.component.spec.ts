import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { of, throwError } from 'rxjs';
import { TransferenciaFormComponent } from './transferencia-form.component';
import { BeneficioService, Beneficio } from '../../services/beneficio.service';

describe('TransferenciaFormComponent', () => {
  let component: TransferenciaFormComponent;
  let fixture: ComponentFixture<TransferenciaFormComponent>;
  let beneficioService: jasmine.SpyObj<BeneficioService>;

  const mockBeneficios: Beneficio[] = [
    { id: 1, nome: 'Beneficio A', descricao: 'Descrição A', valor: 1000.00, ativo: true },
    { id: 2, nome: 'Beneficio B', descricao: 'Descrição B', valor: 500.00, ativo: true }
  ];

  beforeEach(async () => {
    const beneficioServiceSpy = jasmine.createSpyObj('BeneficioService', [
      'getBeneficios', 'transferir'
    ]);

    await TestBed.configureTestingModule({
      declarations: [TransferenciaFormComponent],
      imports: [ReactiveFormsModule],
      providers: [
        { provide: BeneficioService, useValue: beneficioServiceSpy }
      ]
    }).compileComponents();

    beneficioService = TestBed.inject(BeneficioService) as jasmine.SpyObj<BeneficioService>;
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(TransferenciaFormComponent);
    component = fixture.componentInstance;
    beneficioService.getBeneficios.and.returnValue(of(mockBeneficios));
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load beneficios on init', () => {
    expect(component.beneficios.length).toBe(2);
    expect(component.beneficiosAtivos.length).toBe(2);
    expect(beneficioService.getBeneficios).toHaveBeenCalled();
  });

  it('should update available balance when beneficio is selected', () => {
    component.onBeneficioSelecionado();
    expect(component.saldoDisponivel).toBe(0);

    component.transferenciaForm.patchValue({ deId: 1 });
    component.onBeneficioSelecionado();
    expect(component.saldoDisponivel).toBe(1000.00);
  });

  it('should submit form when valid', () => {
    const response = 'Transferência realizada com sucesso';
    beneficioService.transferir.and.returnValue(of(response));

    component.transferenciaForm.patchValue({
      deId: 1,
      paraId: 2,
      valor: 300.00
    });

    component.onSubmit();

    expect(beneficioService.transferir).toHaveBeenCalledWith(1, 2, 300.00);
    expect(component.sucesso).toBe(true);
    expect(component.mensagem).toBe(response);
  });

  it('should handle transfer error', () => {
    const error = { error: 'Saldo insuficiente' };
    beneficioService.transferir.and.returnValue(throwError(() => error));

    component.transferenciaForm.patchValue({
      deId: 1,
      paraId: 2,
      valor: 1500.00
    });

    component.onSubmit();

    expect(component.sucesso).toBe(false);
    expect(component.mensagem).toBe('Saldo insuficiente');
  });

  it('should clear form', () => {
    component.transferenciaForm.patchValue({
      deId: 1,
      paraId: 2,
      valor: 300.00
    });
    component.mensagem = 'Test message';
    component.saldoDisponivel = 1000;

    component.limpar();

    expect(component.transferenciaForm.value).toEqual({ deId: null, paraId: null, valor: null });
    expect(component.mensagem).toBe('');
    expect(component.saldoDisponivel).toBe(0);
  });
});
