import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';

import { Login } from './login';

describe('Login', () => {
  let fixture: ComponentFixture<Login>;
  let servidor: HttpTestingController;
  let router: Router;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      imports: [Login],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    servidor = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigateByUrl').mockResolvedValue(true);
    fixture = TestBed.createComponent(Login);
    await fixture.whenStable();
  });

  afterEach(() => {
    servidor.verify();
    localStorage.clear();
  });

  const tela = () => fixture.nativeElement as HTMLElement;
  const botao = (texto: string) =>
    [...tela().querySelectorAll('button')].find((b) => b.textContent?.includes(texto)) as HTMLButtonElement;

  async function terminar(): Promise<void> {
    await fixture.whenStable();
    await new Promise((resolve) => setTimeout(resolve, 0));
    await fixture.whenStable();
  }

  it('"Entrar como atendente" faz login com a conta de demonstração e abre a fila', async () => {
    botao('Entrar como atendente').click();
    await fixture.whenStable();

    const req = servidor.expectOne('/api/v1/auth/login');
    expect(req.request.body).toEqual({ email: 'carla@exemplo.com', senha: 'atendente123' });
    req.flush({
      token: 't',
      tipo: 'Bearer',
      expiraEm: 3600,
      usuario: { id: 1, nome: 'Carla Lima (TI)', email: 'carla@exemplo.com', perfil: 'ATENDENTE' },
    });
    await terminar();

    expect(router.navigateByUrl).toHaveBeenCalledWith('/chamados');
  });

  it('senha errada mostra o aviso e não sai da tela', async () => {
    botao('Entrar como atendente').click();
    await fixture.whenStable();
    servidor.expectOne('/api/v1/auth/login').flush(
      { status: 401, detail: 'E-mail ou senha inválidos' },
      { status: 401, statusText: 'Unauthorized' },
    );
    await terminar();

    expect(tela().querySelector('[role="alert"]')?.textContent).toContain('E-mail ou senha inválidos.');
    expect(router.navigateByUrl).not.toHaveBeenCalled();
  });

  it('ignora um ?voltar= que aponte para outro site', async () => {
    fixture.componentRef.setInput('voltar', '//site-malicioso.com');
    botao('Entrar como atendente').click();
    await fixture.whenStable();
    servidor.expectOne('/api/v1/auth/login').flush({
      token: 't',
      tipo: 'Bearer',
      expiraEm: 3600,
      usuario: { id: 1, nome: 'Carla', email: 'carla@exemplo.com', perfil: 'ATENDENTE' },
    });
    await terminar();

    expect(router.navigateByUrl).toHaveBeenCalledWith('/chamados');
  });
});
