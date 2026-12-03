import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import {
  ChamadoDetalhe,
  Comentario,
  FiltroChamados,
  NovoChamado,
  Prioridade,
} from './modelos';

export const URL_CHAMADOS = '/api/v1/chamados';
export const TAMANHO_PAGINA = 20;

export function paramsDaBusca(filtro: FiltroChamados): Record<string, string> {
  const params: Record<string, string> = {
    page: String(filtro.pagina),
    size: String(TAMANHO_PAGINA),
    ordenacao: filtro.ordenacao,
  };
  const busca = filtro.busca.trim();
  if (busca) {
    params['busca'] = busca;
  }
  if (filtro.status) {
    params['status'] = filtro.status;
  }
  if (filtro.prioridade) {
    params['prioridade'] = filtro.prioridade;
  }
  if (filtro.meus) {
    params['meus'] = 'true';
  } else if (filtro.responsavelId !== null) {
    params['responsavelId'] = String(filtro.responsavelId);
  }
  return params;
}

@Injectable({ providedIn: 'root' })
export class ChamadosApi {
  private readonly http = inject(HttpClient);

  abrir(chamado: NovoChamado): Observable<ChamadoDetalhe> {
    return this.http.post<ChamadoDetalhe>(URL_CHAMADOS, chamado);
  }

  assumir(id: number): Observable<ChamadoDetalhe> {
    return this.http.post<ChamadoDetalhe>(`${URL_CHAMADOS}/${id}/assumir`, null);
  }

  devolver(id: number): Observable<ChamadoDetalhe> {
    return this.http.post<ChamadoDetalhe>(`${URL_CHAMADOS}/${id}/devolver`, null);
  }

  resolver(id: number, solucao: string): Observable<ChamadoDetalhe> {
    return this.http.post<ChamadoDetalhe>(`${URL_CHAMADOS}/${id}/resolver`, { solucao });
  }

  reabrir(id: number, motivo: string): Observable<ChamadoDetalhe> {
    return this.http.post<ChamadoDetalhe>(`${URL_CHAMADOS}/${id}/reabrir`, { motivo });
  }

  mudarPrioridade(id: number, prioridade: Prioridade): Observable<ChamadoDetalhe> {
    return this.http.patch<ChamadoDetalhe>(`${URL_CHAMADOS}/${id}/prioridade`, { prioridade });
  }

  comentar(id: number, texto: string): Observable<Comentario> {
    return this.http.post<Comentario>(`${URL_CHAMADOS}/${id}/comentarios`, { texto });
  }
}
