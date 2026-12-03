import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, input } from '@angular/core';

import { ItemHistorico } from '../../../core/api/modelos';
import { ROTULO_PRIORIDADE, ROTULO_STATUS } from '../../../shared/rotulos';
import { TempoRelativoPipe } from '../../../shared/tempo-relativo';

export function descrever(item: ItemHistorico): string {
  switch (item.campo) {
    case 'STATUS':
      return `moveu para ${ROTULO_STATUS[item.valorNovo as keyof typeof ROTULO_STATUS] ?? item.valorNovo}`;
    case 'PRIORIDADE': {
      const de = ROTULO_PRIORIDADE[item.valorAnterior as keyof typeof ROTULO_PRIORIDADE] ?? item.valorAnterior;
      const para = ROTULO_PRIORIDADE[item.valorNovo as keyof typeof ROTULO_PRIORIDADE] ?? item.valorNovo;
      return `mudou a prioridade de ${de} para ${para}`;
    }
    case 'RESPONSAVEL':
      if (item.valorNovo === null) {
        return 'deixou o chamado sem responsável';
      }
      return item.valorNovo === item.autor.nome ? 'assumiu o atendimento' : `passou para ${item.valorNovo}`;
  }
}

@Component({
  selector: 'app-historico',
  imports: [DatePipe, TempoRelativoPipe],
  template: `
    @if (itens().length === 0) {
      <p class="nenhum">Nada mudou desde a abertura.</p>
    } @else {
      <ol class="lista">
        @for (h of itens(); track h.id) {
          <li>
            <span><strong>{{ h.autor.nome }}</strong> {{ descrever(h) }}</span>
            <time [attr.datetime]="h.criadoEm" [title]="h.criadoEm | date: 'dd/MM/yyyy HH:mm'">
              {{ h.criadoEm | tempoRelativo }}
            </time>
          </li>
        }
      </ol>
    }
  `,
  styles: `
    .lista {
      list-style: none;
      margin: 0;
      padding: 0;
      font-size: 14px;
    }
    li {
      display: flex;
      flex-direction: column;
      padding: 8px 0;
    }
    li + li {
      border-top: 1px solid var(--linha);
    }
    strong {
      font-weight: 500;
    }
    time,
    .nenhum {
      font-size: 13px;
      color: var(--tinta-suave);
    }
    .nenhum {
      margin: 0;
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Historico {
  readonly itens = input.required<ItemHistorico[]>();
  protected readonly descrever = descrever;
}
