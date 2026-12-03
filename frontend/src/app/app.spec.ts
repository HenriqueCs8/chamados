import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { App } from './app';

describe('App (barra superior)', () => {
  afterEach(() => localStorage.clear());

  function montar() {
    TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    return fixture.nativeElement as HTMLElement;
  }

  it('sem sessão, não mostra nome nem botão de sair', () => {
    const tela = montar();

    expect(tela.textContent).toContain('Chamados');
    expect(tela.textContent).not.toContain('Sair');
  });

  it('com sessão salva, mostra o nome e o perfil de quem está logado', () => {
    localStorage.setItem(
      'chamados.sessao',
      JSON.stringify({
        token: 't',
        usuario: { id: 1, nome: 'Carla Lima (TI)', email: 'carla@exemplo.com', perfil: 'ATENDENTE' },
        expiraEm: Date.now() + 60_000,
      }),
    );

    const tela = montar();

    expect(tela.textContent).toContain('Carla Lima (TI)');
    expect(tela.textContent).toContain('Atendente de TI');
    expect(tela.textContent).toContain('Sair');
  });
});
