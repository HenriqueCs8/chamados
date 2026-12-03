import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-estado-vazio',
  imports: [MatIconModule],
  template: `
    <div class="estado" role="status">
      <mat-icon svgIcon="vazio" aria-hidden="true" />
      <p>{{ mensagem() }}</p>
      <ng-content />
    </div>
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class EstadoVazio {
  readonly mensagem = input.required<string>();
}

@Component({
  selector: 'app-estado-erro',
  imports: [MatButtonModule, MatIconModule],
  template: `
    <div class="estado estado-erro" role="alert">
      <mat-icon svgIcon="erro" aria-hidden="true" />
      <p>{{ mensagem() }}</p>
      <button mat-stroked-button type="button" (click)="tentarDeNovo.emit()">Tentar de novo</button>
    </div>
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class EstadoErro {
  readonly mensagem = input('Não foi possível carregar.');
  readonly tentarDeNovo = output<void>();
}
