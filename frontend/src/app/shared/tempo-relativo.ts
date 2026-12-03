import { Pipe, PipeTransform } from '@angular/core';

const FORMATO = new Intl.RelativeTimeFormat('pt-BR', { numeric: 'auto' });
const PASSOS: [Intl.RelativeTimeFormatUnit, number][] = [
  ['minute', 60],
  ['hour', 24],
  ['day', 30],
  ['month', 12],
];

export function tempoRelativo(iso: string, agora = Date.now()): string {
  let valor = (new Date(iso).getTime() - agora) / 60_000;
  if (Math.abs(valor) < 1) {
    return 'agora';
  }
  for (const [unidade, limite] of PASSOS) {
    if (Math.abs(valor) < limite) {
      return FORMATO.format(Math.round(valor), unidade);
    }
    valor /= limite;
  }
  return FORMATO.format(Math.round(valor), 'year');
}

@Pipe({ name: 'tempoRelativo' })
export class TempoRelativoPipe implements PipeTransform {
  transform(iso: string | null | undefined): string {
    return iso ? tempoRelativo(iso) : '';
  }
}
