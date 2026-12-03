import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, input, output, signal } from '@angular/core';
import { FormField, form, maxLength, required } from '@angular/forms/signals';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';

import { Comentario } from '../../../core/api/modelos';
import { erroDoCampo, mostrarErro, primeiraMensagem } from '../../../shared/erro-de-campo';
import { TempoRelativoPipe } from '../../../shared/tempo-relativo';

@Component({
  selector: 'app-comentarios',
  imports: [DatePipe, FormField, MatButtonModule, MatFormFieldModule, MatInputModule, TempoRelativoPipe],
  template: `
    @if (comentarios().length === 0) {
      <p class="nenhum">Ninguém comentou ainda.</p>
    } @else {
      <ol class="conversa">
        @for (c of comentarios(); track c.id) {
          <li [class.solucao]="c.texto.startsWith('Solução: ')">
            <div class="autor">
              <strong>{{ c.autor.nome }}</strong>
              <time [attr.datetime]="c.criadoEm" [title]="c.criadoEm | date: 'dd/MM/yyyy HH:mm'">
                {{ c.criadoEm | tempoRelativo }}
              </time>
            </div>
            <p class="texto">{{ c.texto }}</p>
          </li>
        }
      </ol>
    }

    @if (podeComentar()) {
      <form class="responder" (submit)="enviar($event)" novalidate>
        <mat-form-field class="campo-inteiro">
          <mat-label>Escreva uma mensagem</mat-label>
          <textarea matInput rows="3" [formField]="formulario.texto"
                    [errorStateMatcher]="erroDoCampo(formulario.texto)"></textarea>
          @if (mostrarErro(formulario.texto)) {
            <mat-error>{{ primeiraMensagem(formulario.texto) }}</mat-error>
          }
        </mat-form-field>
        <div class="acoes">
          <button mat-flat-button type="submit" [disabled]="enviando()">Enviar mensagem</button>
        </div>
      </form>
    }
  `,
  styles: `
    .conversa {
      list-style: none;
      margin: 0 0 20px;
      padding: 0;
      display: flex;
      flex-direction: column;
      gap: 10px;
    }
    li {
      padding: 12px 16px;
      border: 1px solid var(--linha);
      border-radius: var(--raio-painel);
      background: var(--papel);
    }
    li.solucao {
      border-color: var(--resolvido);
      background: var(--resolvido-claro);
    }
    .autor {
      display: flex;
      align-items: baseline;
      justify-content: space-between;
      gap: 12px;
      font-size: 14px;
    }
    time {
      font-size: 13px;
      color: var(--tinta-suave);
    }
    .texto {
      margin: 4px 0 0;
      white-space: pre-wrap;
    }
    .nenhum {
      margin: 0 0 16px;
      color: var(--tinta-suave);
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Comentarios {
  readonly comentarios = input.required<Comentario[]>();
  readonly podeComentar = input(false);
  readonly enviando = input(false);
  readonly comentar = output<string>();

  protected readonly modelo = signal({ texto: '' });
  protected readonly formulario = form(this.modelo, (campo) => {
    required(campo.texto, { message: 'Escreva algo antes de enviar' });
    maxLength(campo.texto, 2000, { message: 'No máximo 2000 caracteres' });
  });

  protected readonly erroDoCampo = erroDoCampo;
  protected readonly mostrarErro = mostrarErro;
  protected readonly primeiraMensagem = primeiraMensagem;

  protected enviar(evento: Event): void {
    evento.preventDefault();
    this.formulario.texto().markAsTouched();
    if (this.formulario().valid()) {
      this.comentar.emit(this.modelo().texto.trim());
    }
  }

  limpar(): void {
    this.formulario().reset({ texto: '' });
  }
}
