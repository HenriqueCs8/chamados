import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, map, tap } from 'rxjs';

import { TokenResponse, Usuario } from '../api/modelos';

interface Sessao {
  token: string;
  usuario: Usuario;
  expiraEm: number; // epoch em ms
}

const CHAVE = 'chamados.sessao';

function lerSessaoSalva(): Sessao | null {
  try {
    const texto = localStorage.getItem(CHAVE);
    if (!texto) {
      return null;
    }
    const sessao = JSON.parse(texto) as Sessao;
    if (!sessao.token || !sessao.usuario || sessao.expiraEm <= Date.now()) {
      localStorage.removeItem(CHAVE);
      return null;
    }
    return sessao;
  } catch {
    return null;
  }
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly sessao = signal<Sessao | null>(lerSessaoSalva());

  readonly usuario = computed(() => this.sessao()?.usuario ?? null);
  readonly token = computed(() => this.sessao()?.token ?? null);
  readonly logado = computed(() => this.sessao() !== null);
  readonly ehAtendente = computed(() => this.usuario()?.perfil === 'ATENDENTE');

  login(email: string, senha: string): Observable<Usuario> {
    return this.http.post<TokenResponse>('/api/v1/auth/login', { email, senha }).pipe(
      tap((resposta) =>
        this.guardar({
          token: resposta.token,
          usuario: resposta.usuario,
          expiraEm: Date.now() + resposta.expiraEm * 1000,
        }),
      ),
      map((resposta) => resposta.usuario),
    );
  }

  cadastrar(nome: string, email: string, senha: string): Observable<Usuario> {
    return this.http.post<Usuario>('/api/v1/usuarios', { nome, email, senha });
  }

  sair(): void {
    try {
      localStorage.removeItem(CHAVE);
    } catch {
      // navegador sem localStorage
    }
    this.sessao.set(null);
  }

  private guardar(sessao: Sessao): void {
    try {
      localStorage.setItem(CHAVE, JSON.stringify(sessao));
    } catch {
      // navegador sem localStorage, a sessão fica só em memória
    }
    this.sessao.set(sessao);
  }
}
