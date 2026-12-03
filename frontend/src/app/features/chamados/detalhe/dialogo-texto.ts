import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormField, form, maxLength, minLength, required } from '@angular/forms/signals';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';

import { erroDoCampo, mostrarErro, primeiraMensagem } from '../../../shared/erro-de-campo';

export interface DadosDialogoTexto {
  titulo: string;
  rotulo: string;
  confirmar: string;
}

@Component({
  selector: 'app-dialogo-texto',
  imports: [FormField, MatDialogModule, MatButtonModule, MatFormFieldModule, MatInputModule],
  template: `
    <h2 mat-dialog-title>{{ dados.titulo }}</h2>
    <mat-dialog-content>
      <div class="respiro">
        <mat-form-field class="campo-inteiro">
          <mat-label>{{ dados.rotulo }}</mat-label>
          <textarea
            matInput
            rows="5"
            cdkFocusInitial
            [formField]="formulario.texto"
            [errorStateMatcher]="erroDoCampo(formulario.texto)"
          ></textarea>
          @if (mostrarErro(formulario.texto)) {
            <mat-error>{{ primeiraMensagem(formulario.texto) }}</mat-error>
          }
        </mat-form-field>
      </div>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button type="button" mat-dialog-close>Cancelar</button>
      <button mat-flat-button type="button" (click)="confirmar()">{{ dados.confirmar }}</button>
    </mat-dialog-actions>
  `,
  styles: `
    mat-dialog-content {
      min-width: min(480px, 80vw);
    }
    .respiro {
      padding-top: 8px;
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DialogoTexto {
  protected readonly dados = inject<DadosDialogoTexto>(MAT_DIALOG_DATA);
  private readonly referencia = inject(MatDialogRef<DialogoTexto, string>);

  protected readonly modelo = signal({ texto: '' });
  protected readonly formulario = form(this.modelo, (campo) => {
    required(campo.texto, { message: 'Este campo é obrigatório' });
    minLength(campo.texto, 10, { message: 'Escreva pelo menos 10 caracteres' });
    maxLength(campo.texto, 1990, { message: 'No máximo 1990 caracteres' });
  });

  protected readonly erroDoCampo = erroDoCampo;
  protected readonly mostrarErro = mostrarErro;
  protected readonly primeiraMensagem = primeiraMensagem;

  protected confirmar(): void {
    this.formulario.texto().markAsTouched();
    if (this.formulario().valid()) {
      this.referencia.close(this.modelo().texto.trim());
    }
  }
}
