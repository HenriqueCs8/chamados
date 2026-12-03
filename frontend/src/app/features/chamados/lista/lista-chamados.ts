import { httpResource } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, DestroyRef, computed, inject, input, linkedSignal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { Params, Router, RouterLink } from '@angular/router';

import { TAMANHO_PAGINA, URL_CHAMADOS, paramsDaBusca } from '../../../core/api/chamados-api';
import { mensagemDeErro } from '../../../core/api/erros';
import {
  ChamadoResumo,
  FiltroChamados,
  Ordenacao,
  Pagina,
  Prioridade,
  StatusChamado,
  UsuarioResumo,
} from '../../../core/api/modelos';
import { AuthService } from '../../../core/auth/auth.service';
import { PrioridadeChip, StatusChip } from '../../../shared/chips';
import { EstadoErro, EstadoVazio } from '../../../shared/estados';
import { TempoRelativoPipe } from '../../../shared/tempo-relativo';
import {
  ORDENACOES,
  PRIORIDADES,
  ROTULO_ORDENACAO,
  ROTULO_PRIORIDADE,
  ROTULO_STATUS,
  STATUS,
} from '../../../shared/rotulos';

const ESPERA_DA_BUSCA_MS = 300;

@Component({
  selector: 'app-lista-chamados',
  imports: [
    RouterLink,
    MatButtonModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatPaginatorModule,
    MatProgressBarModule,
    MatSelectModule,
    MatSlideToggleModule,
    StatusChip,
    PrioridadeChip,
    EstadoVazio,
    EstadoErro,
    TempoRelativoPipe,
  ],
  templateUrl: './lista-chamados.html',
  styleUrl: './lista-chamados.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ListaChamados {
  private readonly router = inject(Router);
  protected readonly auth = inject(AuthService);

  // filtros vêm da URL para não se perderem no F5
  readonly busca = input<string>();
  readonly status = input<StatusChamado>();
  readonly prioridade = input<Prioridade>();
  readonly responsavelId = input<string>();
  readonly meus = input<string>();
  readonly ordenacao = input<Ordenacao>();
  readonly page = input<string>();

  protected readonly filtro = computed<FiltroChamados>(() => ({
    busca: this.busca() ?? '',
    status: this.status() ?? null,
    prioridade: this.prioridade() ?? null,
    responsavelId: this.responsavelId() ? Number(this.responsavelId()) : null,
    meus: this.meus() === 'true',
    ordenacao: this.ordenacao() ?? 'PRIORIDADE',
    pagina: Number(this.page() ?? 0) || 0,
  }));

  protected readonly textoBusca = linkedSignal(() => this.busca() ?? '');
  private esperaBusca: ReturnType<typeof setTimeout> | undefined;

  protected readonly resultado = httpResource<Pagina<ChamadoResumo>>(() => ({
    url: URL_CHAMADOS,
    params: paramsDaBusca(this.filtro()),
  }));

  protected readonly atendentes = httpResource<UsuarioResumo[]>(() =>
    this.auth.ehAtendente() ? '/api/v1/usuarios/atendentes' : undefined,
  );

  protected readonly temFiltro = computed(() => {
    const f = this.filtro();
    return !!(f.busca || f.status || f.prioridade || f.responsavelId !== null || f.meus);
  });
  protected readonly mensagemErro = computed(() => mensagemDeErro(this.resultado.error()));
  protected readonly tamanhoPagina = TAMANHO_PAGINA;

  protected readonly statusDisponiveis = STATUS;
  protected readonly prioridadesDisponiveis = PRIORIDADES;
  protected readonly ordenacoesDisponiveis = ORDENACOES;
  protected readonly rotuloStatus = ROTULO_STATUS;
  protected readonly rotuloPrioridade = ROTULO_PRIORIDADE;
  protected readonly rotuloOrdenacao = ROTULO_ORDENACAO;

  constructor() {
    inject(DestroyRef).onDestroy(() => clearTimeout(this.esperaBusca));
  }

  protected digitouBusca(texto: string): void {
    this.textoBusca.set(texto);
    clearTimeout(this.esperaBusca);
    this.esperaBusca = setTimeout(() => this.aplicar({ busca: texto.trim() || null }), ESPERA_DA_BUSCA_MS);
  }

  protected aplicar(mudanca: Params): void {
    this.router.navigate([], { queryParams: { ...mudanca, page: null }, queryParamsHandling: 'merge' });
  }

  protected mudarPagina(evento: PageEvent): void {
    this.router.navigate([], { queryParams: { page: evento.pageIndex || null }, queryParamsHandling: 'merge' });
  }

  protected limparFiltros(): void {
    clearTimeout(this.esperaBusca);
    this.router.navigate([], { queryParams: {} });
  }

  protected contagem(total: number): string {
    return total === 1 ? '1 chamado' : `${total} chamados`;
  }
}
