import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FieldTree, FormField, form, maxLength, minLength, required, submit } from '@angular/forms/signals';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatRadioModule } from '@angular/material/radio';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { ChamadosApi } from '../../../core/api/chamados-api';
import { mensagemDeErro, problemaDe } from '../../../core/api/erros';
import { NovoChamado, Prioridade } from '../../../core/api/modelos';
import { erroDoCampo, mostrarErro, primeiraMensagem } from '../../../shared/erro-de-campo';

export const LIMITES = { tituloMin: 5, tituloMax: 120, descricaoMin: 10, descricaoMax: 4000 };

@Component({
  selector: 'app-novo-chamado',
  imports: [
    FormField,
    RouterLink,
    MatButtonModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatProgressBarModule,
    MatRadioModule,
  ],
  templateUrl: './novo-chamado.html',
  styleUrl: './novo-chamado.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class NovoChamadoPagina {
  private readonly api = inject(ChamadosApi);
  private readonly router = inject(Router);

  protected readonly modelo = signal<NovoChamado>({ titulo: '', descricao: '', prioridade: 'MEDIA' });
  protected readonly formulario = form(this.modelo, (campo) => {
    required(campo.titulo, { message: 'Dê um título ao chamado' });
    minLength(campo.titulo, LIMITES.tituloMin, { message: `Use pelo menos ${LIMITES.tituloMin} caracteres` });
    maxLength(campo.titulo, LIMITES.tituloMax, { message: `No máximo ${LIMITES.tituloMax} caracteres` });
    required(campo.descricao, { message: 'Descreva o problema' });
    minLength(campo.descricao, LIMITES.descricaoMin, {
      message: `Conte um pouco mais (pelo menos ${LIMITES.descricaoMin} caracteres)`,
    });
    maxLength(campo.descricao, LIMITES.descricaoMax, { message: `No máximo ${LIMITES.descricaoMax} caracteres` });
    required(campo.prioridade, { message: 'Escolha a prioridade' });
  });
  protected readonly erroGeral = signal<string | null>(null);

  protected readonly opcoesPrioridade: { valor: Prioridade; nome: string; explicacao: string }[] = [
    { valor: 'BAIXA', nome: 'Baixa', explicacao: 'Incomoda, mas dá para trabalhar' },
    { valor: 'MEDIA', nome: 'Média', explicacao: 'Atrapalha parte do trabalho' },
    { valor: 'ALTA', nome: 'Alta', explicacao: 'Está parando seu trabalho agora' },
  ];
  protected readonly limites = LIMITES;
  protected readonly erroDoCampo = erroDoCampo;
  protected readonly mostrarErro = mostrarErro;
  protected readonly primeiraMensagem = primeiraMensagem;

  protected async enviar(evento: Event): Promise<void> {
    evento.preventDefault();
    this.erroGeral.set(null);
    await submit(this.formulario, async () => {
      try {
        const criado = await firstValueFrom(this.api.abrir(this.modelo()));
        await this.router.navigate(['/chamados', criado.id]);
        return undefined;
      } catch (erro) {
        const erros = (problemaDe(erro)?.erros ?? [])
          .map(({ campo, mensagem }) => ({ kind: 'servidor', message: mensagem, fieldTree: this.campo(campo) }))
          .filter((e) => e.fieldTree !== undefined);
        if (erros.length > 0) {
          return erros;
        }
        this.erroGeral.set(mensagemDeErro(erro, 'Não foi possível abrir o chamado. Tente de novo.'));
        return undefined;
      }
    });
  }

  private campo(nome: string): FieldTree<unknown> | undefined {
    switch (nome) {
      case 'titulo':
        return this.formulario.titulo;
      case 'descricao':
        return this.formulario.descricao;
      case 'prioridade':
        return this.formulario.prioridade;
      default:
        return undefined;
    }
  }
}
