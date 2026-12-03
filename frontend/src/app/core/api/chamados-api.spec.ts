import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { ChamadosApi, paramsDaBusca } from './chamados-api';
import { FiltroChamados } from './modelos';

const SEM_FILTRO: FiltroChamados = {
  busca: '',
  status: null,
  prioridade: null,
  responsavelId: null,
  meus: false,
  ordenacao: 'PRIORIDADE',
  pagina: 0,
};

describe('paramsDaBusca', () => {
  it('sem filtros, manda só paginação e ordenação', () => {
    expect(paramsDaBusca(SEM_FILTRO)).toEqual({ page: '0', size: '20', ordenacao: 'PRIORIDADE' });
  });

  it('inclui só os filtros preenchidos e tira espaços da busca', () => {
    const params = paramsDaBusca({
      ...SEM_FILTRO,
      busca: '  impressora ',
      status: 'ABERTO',
      prioridade: 'ALTA',
      pagina: 2,
    });

    expect(params).toEqual({
      page: '2',
      size: '20',
      ordenacao: 'PRIORIDADE',
      busca: 'impressora',
      status: 'ABERTO',
      prioridade: 'ALTA',
    });
  });

  it('"só os meus" tem precedência sobre o filtro de responsável', () => {
    expect(paramsDaBusca({ ...SEM_FILTRO, meus: true, responsavelId: 5 })).toMatchObject({ meus: 'true' });
    expect(paramsDaBusca({ ...SEM_FILTRO, meus: true, responsavelId: 5 })['responsavelId']).toBeUndefined();
    expect(paramsDaBusca({ ...SEM_FILTRO, responsavelId: 5 })['responsavelId']).toBe('5');
  });
});

describe('ChamadosApi', () => {
  let api: ChamadosApi;
  let servidor: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    api = TestBed.inject(ChamadosApi);
    servidor = TestBed.inject(HttpTestingController);
  });

  afterEach(() => servidor.verify());

  it('cada ação chama o endpoint certo', () => {
    api.assumir(3).subscribe();
    api.resolver(3, 'Troquei o cabo de rede').subscribe();
    api.mudarPrioridade(3, 'ALTA').subscribe();

    expect(servidor.expectOne('/api/v1/chamados/3/assumir').request.method).toBe('POST');
    expect(servidor.expectOne('/api/v1/chamados/3/resolver').request.body).toEqual({ solucao: 'Troquei o cabo de rede' });
    const prioridade = servidor.expectOne('/api/v1/chamados/3/prioridade');
    expect(prioridade.request.method).toBe('PATCH');
    expect(prioridade.request.body).toEqual({ prioridade: 'ALTA' });
  });
});
