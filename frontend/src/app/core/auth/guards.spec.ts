import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot, UrlTree, provideRouter } from '@angular/router';

import { authGuard, visitanteGuard } from './guards';

describe('guards', () => {
  const rota = {} as ActivatedRouteSnapshot;
  const estado = { url: '/chamados/42' } as RouterStateSnapshot;

  function montar(logado: boolean): void {
    if (logado) {
      localStorage.setItem(
        'chamados.sessao',
        JSON.stringify({
          token: 't',
          usuario: { id: 1, nome: 'Ana', email: 'ana@exemplo.com', perfil: 'SOLICITANTE' },
          expiraEm: Date.now() + 60_000,
        }),
      );
    }
    TestBed.configureTestingModule({ providers: [provideRouter([]), provideHttpClient()] });
  }

  afterEach(() => localStorage.clear());

  it('authGuard deixa passar quem está logado', () => {
    montar(true);

    expect(TestBed.runInInjectionContext(() => authGuard(rota, estado))).toBe(true);
  });

  it('authGuard manda para o login lembrando a tela pedida', () => {
    montar(false);

    const resultado = TestBed.runInInjectionContext(() => authGuard(rota, estado)) as UrlTree;

    expect(TestBed.inject(Router).serializeUrl(resultado)).toBe('/login?voltar=%2Fchamados%2F42');
  });

  it('visitanteGuard tira quem já está logado do login', () => {
    montar(true);

    const resultado = TestBed.runInInjectionContext(() => visitanteGuard(rota, estado)) as UrlTree;

    expect(TestBed.inject(Router).serializeUrl(resultado)).toBe('/chamados');
  });
});
