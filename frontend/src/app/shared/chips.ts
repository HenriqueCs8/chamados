import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

import { Prioridade, StatusChamado } from '../core/api/modelos';
import { ROTULO_PRIORIDADE, ROTULO_STATUS } from './rotulos';

@Component({
  selector: 'app-status-chip',
  template: `<span [class]="'status status-' + status().toLowerCase()">{{ rotulo() }}</span>`,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class StatusChip {
  readonly status = input.required<StatusChamado>();
  protected readonly rotulo = computed(() => ROTULO_STATUS[this.status()]);
}

@Component({
  selector: 'app-prioridade-chip',
  template: `<span [class]="'prioridade prioridade-' + prioridade().toLowerCase()">{{ rotulo() }}</span>`,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PrioridadeChip {
  readonly prioridade = input.required<Prioridade>();
  protected readonly rotulo = computed(() => ROTULO_PRIORIDADE[this.prioridade()]);
}
