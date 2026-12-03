import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';

import { NovoChamadoPagina } from './novo-chamado';

describe('NovoChamadoPagina (formulário)', () => {
  let fixture: ComponentFixture<NovoChamadoPagina>;
  let servidor: HttpTestingController;
  let router: Router;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      imports: [NovoChamadoPagina],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    servidor = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    fixture = TestBed.createComponent(NovoChamadoPagina);
    await fixture.whenStable();
  });

  afterEach(() => servidor.verify());

  const tela = () => fixture.nativeElement as HTMLElement;
  const campo = (seletor: string) => tela().querySelector(seletor) as HTMLInputElement;

  async function digitar(seletor: string, texto: string): Promise<void> {
    const elemento = campo(seletor);
    elemento.value = texto;
    elemento.dispatchEvent(new Event('input'));
    elemento.dispatchEvent(new Event('blur'));
    await fixture.whenStable();
  }

  async function terminarEnvio(): Promise<void> {
    await fixture.whenStable();
    await new Promise((resolve) => setTimeout(resolve, 0));
    await fixture.whenStable();
  }

  async function enviar(): Promise<void> {
    tela().querySelector('form')!.dispatchEvent(new Event('submit'));
    await fixture.whenStable();
  }

  it('não envia e mostra as mensagens quando os campos estão vazios', async () => {
    await enviar();

    servidor.expectNone('/api/v1/chamados');
    expect(tela().querySelector('[data-testid="erro-titulo"]')?.textContent).toContain('Dê um título');
    expect(tela().querySelector('[data-testid="erro-descricao"]')?.textContent).toContain('Descreva o problema');
  });

  it('avisa quando o título é curto demais', async () => {
    await digitar('input', 'abc');

    expect(tela().querySelector('[data-testid="erro-titulo"]')?.textContent).toContain('pelo menos 5');
  });

  it('com tudo certo, envia para a API e abre o chamado criado', async () => {
    await digitar('input', 'Impressora parada');
    await digitar('textarea', 'Não imprime nada desde ontem à tarde.');

    await enviar();
    const req = servidor.expectOne('/api/v1/chamados');
    expect(req.request.body).toEqual({
      titulo: 'Impressora parada',
      descricao: 'Não imprime nada desde ontem à tarde.',
      prioridade: 'MEDIA',
    });
    req.flush({ id: 42 });
    await terminarEnvio();

    expect(router.navigate).toHaveBeenCalledWith(['/chamados', 42]);
  });

  it('erro 400 da API aparece no campo certo', async () => {
    await digitar('input', 'Impressora parada');
    await digitar('textarea', 'Não imprime nada desde ontem à tarde.');

    await enviar();
    servidor.expectOne('/api/v1/chamados').flush(
      { type: '/erros/validacao', status: 400, erros: [{ campo: 'titulo', mensagem: 'título já usado hoje' }] },
      { status: 400, statusText: 'Bad Request' },
    );
    await terminarEnvio();

    expect(tela().querySelector('[data-testid="erro-titulo"]')?.textContent).toContain('título já usado hoje');
    expect(router.navigate).not.toHaveBeenCalled();
  });
});
