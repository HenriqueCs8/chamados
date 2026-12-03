import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';

import { AuthService } from './auth.service';
import { authInterceptor, sessaoExpiradaInterceptor } from './interceptors';

describe('interceptors', () => {
  let http: HttpClient;
  let servidor: HttpTestingController;
  let router: Router;

  function logar(token: string): void {
    localStorage.setItem(
      'chamados.sessao',
      JSON.stringify({
        token,
        usuario: { id: 1, nome: 'Ana', email: 'ana@exemplo.com', perfil: 'SOLICITANTE' },
        expiraEm: Date.now() + 60_000,
      }),
    );
  }

  function montar(): void {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([authInterceptor, sessaoExpiradaInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpClient);
    servidor = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
  }

  afterEach(() => {
    servidor.verify();
    localStorage.clear();
  });

  it('coloca o token nas chamadas para a API', () => {
    logar('abc');
    montar();

    http.get('/api/v1/chamados').subscribe();

    expect(servidor.expectOne('/api/v1/chamados').request.headers.get('Authorization')).toBe('Bearer abc');
  });

  it('não manda token para endereços fora da API', () => {
    logar('abc');
    montar();

    http.get('/assets/config.json').subscribe();

    expect(servidor.expectOne('/assets/config.json').request.headers.has('Authorization')).toBe(false);
  });

  it('sem sessão, a chamada sai sem o header', () => {
    montar();

    http.get('/api/v1/chamados').subscribe();

    expect(servidor.expectOne('/api/v1/chamados').request.headers.has('Authorization')).toBe(false);
  });

  it('401 com sessão aberta: encerra a sessão e leva ao login avisando que expirou', () => {
    logar('vencido');
    montar();
    const auth = TestBed.inject(AuthService);

    http.get('/api/v1/chamados').subscribe({ error: () => undefined });
    servidor.expectOne('/api/v1/chamados').flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(auth.logado()).toBe(false);
    expect(router.navigate).toHaveBeenCalledWith(['/login'], { queryParams: { expirou: 1 } });
  });

  it('401 do próprio login (senha errada) fica para a tela de login', () => {
    montar();

    http.post('/api/v1/auth/login', {}).subscribe({ error: () => undefined });
    servidor.expectOne('/api/v1/auth/login').flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(router.navigate).not.toHaveBeenCalled();
  });
});
