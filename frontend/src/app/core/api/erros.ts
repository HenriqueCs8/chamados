import { HttpErrorResponse } from '@angular/common/http';

import { Problema } from './modelos';

export function problemaDe(erro: unknown): Problema | null {
  if (erro instanceof HttpErrorResponse && erro.error && typeof erro.error === 'object') {
    return erro.error as Problema;
  }
  return null;
}

export function mensagemDeErro(erro: unknown, padrao = 'Não foi possível concluir. Tente de novo.'): string {
  if (erro instanceof HttpErrorResponse && erro.status === 0) {
    return 'Não foi possível falar com o servidor. Confira sua conexão e tente de novo.';
  }
  return problemaDe(erro)?.detail ?? padrao;
}

export function statusDe(erro: unknown): number | null {
  return erro instanceof HttpErrorResponse ? erro.status : null;
}
