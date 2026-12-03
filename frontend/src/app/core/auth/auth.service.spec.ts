import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { TokenResponse } from '../api/modelos';
import { AuthService } from './auth.service';

const RESPOSTA_LOGIN: TokenResponse = {
  token: 'token-de-teste',
  tipo: 'Bearer',
  expiraEm: 3600,
  usuario: { id: 7, nome: 'Ana Souza', email: 'ana@exemplo.com', perfil: 'SOLICITANTE' },
};

describe('AuthService', () => {
  let http: HttpTestingController;

  function criar(): AuthService {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    http = TestBed.inject(HttpTestingController);
    return TestBed.inject(AuthService);
  }

  afterEach(() => {
    http.verify();
    localStorage.clear();
  });

  it('começa deslogado quando não há sessão salva', () => {
    const auth = criar();

    expect(auth.logado()).toBe(false);
    expect(auth.token()).toBeNull();
  });

  it('login guarda a sessão e atualiza os signals', () => {
    const auth = criar();
    let nome = '';

    auth.login('ana@exemplo.com', 'senha-forte-123').subscribe((u) => (nome = u.nome));
    const req = http.expectOne('/api/v1/auth/login');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ email: 'ana@exemplo.com', senha: 'senha-forte-123' });
    req.flush(RESPOSTA_LOGIN);

    expect(nome).toBe('Ana Souza');
    expect(auth.logado()).toBe(true);
    expect(auth.token()).toBe('token-de-teste');
    expect(auth.ehAtendente()).toBe(false);
    expect(localStorage.getItem('chamados.sessao')).toContain('token-de-teste');
  });

  it('sair limpa a memória e o localStorage', () => {
    const auth = criar();
    auth.login('ana@exemplo.com', 'x').subscribe();
    http.expectOne('/api/v1/auth/login').flush(RESPOSTA_LOGIN);

    auth.sair();

    expect(auth.logado()).toBe(false);
    expect(localStorage.getItem('chamados.sessao')).toBeNull();
  });

  it('recupera a sessão salva ao recarregar a página', () => {
    localStorage.setItem(
      'chamados.sessao',
      JSON.stringify({ token: 'salvo', usuario: { ...RESPOSTA_LOGIN.usuario, perfil: 'ATENDENTE' }, expiraEm: Date.now() + 60_000 }),
    );

    const auth = criar();

    expect(auth.token()).toBe('salvo');
    expect(auth.ehAtendente()).toBe(true);
  });

  it('ignora sessão vencida ou corrompida', () => {
    localStorage.setItem(
      'chamados.sessao',
      JSON.stringify({ token: 'velho', usuario: RESPOSTA_LOGIN.usuario, expiraEm: Date.now() - 1 }),
    );
    expect(criar().logado()).toBe(false);
    expect(localStorage.getItem('chamados.sessao')).toBeNull();

    TestBed.resetTestingModule();
    localStorage.setItem('chamados.sessao', '{isso não é json');
    expect(criar().logado()).toBe(false);
  });
});
