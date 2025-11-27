import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { BeneficioListComponent } from './beneficio-list.component';
import { BeneficioService, Beneficio } from '../../services/beneficio.service';

describe('BeneficioListComponent', () => {
  let component: BeneficioListComponent;
  let fixture: ComponentFixture<BeneficioListComponent>;
  let beneficioService: jasmine.SpyObj<BeneficioService>;

  const mockBeneficios: Beneficio[] = [
    { id: 1, nome: 'Beneficio A', descricao: 'Descrição A', valor: 1000.00, ativo: true },
    { id: 2, nome: 'Beneficio B', descricao: 'Descrição B', valor: 500.00, ativo: true }
  ];

  beforeEach(async () => {
    const beneficioServiceSpy = jasmine.createSpyObj('BeneficioService', [
      'getBeneficios', 'updateBeneficio', 'deleteBeneficio'
    ]);

    await TestBed.configureTestingModule({
      declarations: [BeneficioListComponent],
      providers: [
        { provide: BeneficioService, useValue: beneficioServiceSpy }
      ]
    }).compileComponents();

    beneficioService = TestBed.inject(BeneficioService) as jasmine.SpyObj<BeneficioService>;
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(BeneficioListComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load beneficios on init', () => {
    beneficioService.getBeneficios.and.returnValue(of(mockBeneficios));

    fixture.detectChanges();

    expect(component.beneficios.length).toBe(2);
    expect(beneficioService.getBeneficios).toHaveBeenCalled();
  });

  it('should handle error when loading beneficios', () => {
    spyOn(window, 'alert');
    beneficioService.getBeneficios.and.returnValue(throwError(() => new Error('Erro de rede')));

    fixture.detectChanges();

    expect(window.alert).toHaveBeenCalledWith('Erro ao carregar benefícios: Erro de rede');
  });

  it('should reload beneficios', () => {
    beneficioService.getBeneficios.and.returnValue(of(mockBeneficios));

    component.recarregar();

    expect(beneficioService.getBeneficios).toHaveBeenCalledTimes(1);
    expect(component.beneficios).toEqual(mockBeneficios);
  });

  it('should delete beneficio when confirmed', () => {
    spyOn(window, 'confirm').and.returnValue(true);
    beneficioService.deleteBeneficio.and.returnValue(of(void 0));
    beneficioService.getBeneficios.and.returnValue(of(mockBeneficios));

    component.deletar(1);

    expect(beneficioService.deleteBeneficio).toHaveBeenCalledWith(1);
    expect(beneficioService.getBeneficios).toHaveBeenCalled();
  });

  it('should not delete beneficio when not confirmed', () => {
    spyOn(window, 'confirm').and.returnValue(false);

    component.deletar(1);

    expect(beneficioService.deleteBeneficio).not.toHaveBeenCalled();
  });

  it('should edit beneficio when user provides input', () => {
    spyOn(window, 'prompt').and.returnValue('Novo Nome');
    spyOn(window, 'alert');
    beneficioService.updateBeneficio.and.returnValue(of(mockBeneficios[0]));
    beneficioService.getBeneficios.and.returnValue(of(mockBeneficios));

    component.editar(mockBeneficios[0]);

    expect(beneficioService.updateBeneficio).toHaveBeenCalled();
    expect(window.alert).toHaveBeenCalledWith('Benefício atualizado com sucesso!');
  });
});
