import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { BeneficioService, Beneficio } from './beneficio.service';

describe('BeneficioService', () => {
  let service: BeneficioService;
  let httpMock: HttpTestingController;

  const mockBeneficios: Beneficio[] = [
    { id: 1, nome: 'Beneficio A', descricao: 'Descrição A', valor: 1000.00, ativo: true },
    { id: 2, nome: 'Beneficio B', descricao: 'Descrição B', valor: 500.00, ativo: true }
  ];

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [BeneficioService]
    });
    service = TestBed.inject(BeneficioService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should fetch beneficios', () => {
    service.getBeneficios().subscribe(beneficios => {
      expect(beneficios.length).toBe(2);
      expect(beneficios).toEqual(mockBeneficios);
    });

    const req = httpMock.expectOne('http://localhost:8080/api/v1/beneficios');
    expect(req.request.method).toBe('GET');
    req.flush(mockBeneficios);
  });

  it('should fetch beneficio by id', () => {
    const mockBeneficio: Beneficio = mockBeneficios[0];

    service.getBeneficio(1).subscribe(beneficio => {
      expect(beneficio).toEqual(mockBeneficio);
    });

    const req = httpMock.expectOne('http://localhost:8080/api/v1/beneficios/1');
    expect(req.request.method).toBe('GET');
    req.flush(mockBeneficio);
  });

  it('should create beneficio', () => {
    const novoBeneficio: Beneficio = { 
      nome: 'Novo Beneficio', 
      descricao: 'Nova Descrição', 
      valor: 200.00, 
      ativo: true 
    };

    service.createBeneficio(novoBeneficio).subscribe(beneficio => {
      expect(beneficio).toEqual({ ...novoBeneficio, id: 3 });
    });

    const req = httpMock.expectOne('http://localhost:8080/api/v1/beneficios');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(novoBeneficio);
    req.flush({ ...novoBeneficio, id: 3 });
  });

  it('should transfer amount between beneficios', () => {
    const response = 'Transferência realizada com sucesso';

    service.transferir(1, 2, 300.00).subscribe(res => {
      expect(res).toBe(response);
    });

    const req = httpMock.expectOne(
      'http://localhost:8080/api/v1/beneficios/transferir?deId=1&paraId=2&valor=300'
    );
    expect(req.request.method).toBe('POST');
    req.flush(response);
  });

  it('should delete beneficio', () => {
    service.deleteBeneficio(1).subscribe();

    const req = httpMock.expectOne('http://localhost:8080/api/v1/beneficios/1');
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });
});
