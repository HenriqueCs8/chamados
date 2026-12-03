import { DatePipe } from '@angular/common';
import { httpResource } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, computed, inject, input, signal, viewChild } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import { RouterLink } from '@angular/router';
import { Observable, firstValueFrom } from 'rxjs';

import { ChamadosApi, URL_CHAMADOS } from '../../../core/api/chamados-api';
import { mensagemDeErro, statusDe } from '../../../core/api/erros';
import { Acao, ChamadoDetalhe, Comentario, ItemHistorico, Prioridade, StatusChamado } from '../../../core/api/modelos';
import { PrioridadeChip } from '../../../shared/chips';
import { EstadoErro } from '../../../shared/estados';
import { PRIORIDADES, ROTULO_PRIORIDADE, ROTULO_STATUS, STATUS } from '../../../shared/rotulos';
import { Comentarios } from './comentarios';
import { DadosDialogoTexto, DialogoTexto } from './dialogo-texto';
import { Historico } from './historico';

@Component({
  selector: 'app-detalhe-chamado',
  imports: [
    DatePipe,
    RouterLink,
    MatButtonModule,
    MatFormFieldModule,
    MatIconModule,
    MatProgressBarModule,
    MatSelectModule,
    PrioridadeChip,
    EstadoErro,
    Comentarios,
    Historico,
  ],
  templateUrl: './detalhe-chamado.html',
  styleUrl: './detalhe-chamado.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DetalheChamado {
  private readonly api = inject(ChamadosApi);
  private readonly dialogo = inject(MatDialog);
  private readonly aviso = inject(MatSnackBar);

  readonly id = input.required<string>();
  private readonly comentariosRef = viewChild(Comentarios);

  protected readonly chamado = httpResource<ChamadoDetalhe>(() => `${URL_CHAMADOS}/${this.id()}`);
  protected readonly comentarios = httpResource<Comentario[]>(() => `${URL_CHAMADOS}/${this.id()}/comentarios`, {
    defaultValue: [],
  });
  protected readonly historico = httpResource<ItemHistorico[]>(() => `${URL_CHAMADOS}/${this.id()}/historico`, {
    defaultValue: [],
  });

  protected readonly executando = signal(false);
  protected readonly acoes = computed(() => new Set<Acao>(this.chamado.value()?.acoesPermitidas ?? []));
  protected readonly naoEncontrado = computed(() => statusDe(this.chamado.error()) === 404);
  protected readonly mensagemErro = computed(() => mensagemDeErro(this.chamado.error()));

  protected readonly etapas = computed(() => {
    const chamado = this.chamado.value();
    if (!chamado) {
      return [];
    }
    const atual = STATUS.indexOf(chamado.status);
    return STATUS.map((status: StatusChamado, indice) => ({
      status,
      rotulo: ROTULO_STATUS[status],
      situacao: indice < atual ? 'feita' : indice === atual ? 'atual' : 'futura',
    }));
  });

  protected readonly prioridades = PRIORIDADES;
  protected readonly rotuloPrioridade = ROTULO_PRIORIDADE;

  protected pode(acao: Acao): boolean {
    return this.acoes().has(acao);
  }

  protected assumir(): void {
    this.executar((id) => this.api.assumir(id), 'Chamado assumido.');
  }

  protected devolver(): void {
    this.executar((id) => this.api.devolver(id), 'Chamado devolvido para a fila.');
  }

  protected async resolver(): Promise<void> {
    const solucao = await this.pedirTexto({
      titulo: 'Resolver chamado',
      rotulo: 'O que foi feito para resolver?',
      confirmar: 'Resolver chamado',
    });
    if (solucao) {
      this.executar((id) => this.api.resolver(id, solucao), 'Chamado resolvido.');
    }
  }

  protected async reabrir(): Promise<void> {
    const motivo = await this.pedirTexto({
      titulo: 'Reabrir chamado',
      rotulo: 'O que voltou a acontecer?',
      confirmar: 'Reabrir chamado',
    });
    if (motivo) {
      this.executar((id) => this.api.reabrir(id, motivo), 'Chamado reaberto e de volta à fila.');
    }
  }

  protected mudarPrioridade(prioridade: Prioridade): void {
    this.executar((id) => this.api.mudarPrioridade(id, prioridade), 'Prioridade alterada.');
  }

  protected async comentar(texto: string): Promise<void> {
    const id = this.chamado.value()?.id;
    if (id === undefined) {
      return;
    }
    this.executando.set(true);
    try {
      await firstValueFrom(this.api.comentar(id, texto));
      this.comentariosRef()?.limpar();
      this.comentarios.reload();
    } catch (erro) {
      this.avisar(mensagemDeErro(erro, 'Não foi possível enviar a mensagem. Tente de novo.'));
      this.chamado.reload();
    } finally {
      this.executando.set(false);
    }
  }

  protected recarregarTudo(): void {
    this.chamado.reload();
    this.comentarios.reload();
    this.historico.reload();
  }

  private async executar(acao: (id: number) => Observable<ChamadoDetalhe>, sucesso: string): Promise<void> {
    const id = this.chamado.value()?.id;
    if (id === undefined || this.executando()) {
      return;
    }
    this.executando.set(true);
    try {
      const atualizado = await firstValueFrom(acao(id));
      this.chamado.set(atualizado);
      this.comentarios.reload();
      this.historico.reload();
      this.avisar(sucesso);
    } catch (erro) {
      const status = statusDe(erro);
      this.avisar(
        status === 409
          ? 'Outra pessoa alterou este chamado agora há pouco. A tela foi atualizada.'
          : mensagemDeErro(erro),
      );
      if (status === 409 || status === 422) {
        this.recarregarTudo();
      }
    } finally {
      this.executando.set(false);
    }
  }

  private async pedirTexto(dados: DadosDialogoTexto): Promise<string | undefined> {
    const referencia = this.dialogo.open<DialogoTexto, DadosDialogoTexto, string>(DialogoTexto, { data: dados });
    return firstValueFrom(referencia.afterClosed());
  }

  private avisar(mensagem: string): void {
    this.aviso.open(mensagem, 'OK', { duration: 5000 });
  }
}
