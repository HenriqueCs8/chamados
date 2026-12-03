
export type Perfil = 'SOLICITANTE' | 'ATENDENTE';
export type StatusChamado = 'ABERTO' | 'EM_ATENDIMENTO' | 'RESOLVIDO';
export type Prioridade = 'BAIXA' | 'MEDIA' | 'ALTA';
export type Ordenacao = 'PRIORIDADE' | 'RECENTES' | 'ANTIGOS';
export type Acao = 'ASSUMIR' | 'DEVOLVER' | 'RESOLVER' | 'REABRIR' | 'MUDAR_PRIORIDADE' | 'COMENTAR';
export type CampoHistorico = 'STATUS' | 'RESPONSAVEL' | 'PRIORIDADE';

export interface Usuario {
  id: number;
  nome: string;
  email: string;
  perfil: Perfil;
}

export interface UsuarioResumo {
  id: number;
  nome: string;
}

export interface TokenResponse {
  token: string;
  tipo: string;
  expiraEm: number;
  usuario: Usuario;
}

export interface Pagina<T> {
  conteudo: T[];
  pagina: number;
  tamanho: number;
  totalElementos: number;
  totalPaginas: number;
}

export interface ChamadoResumo {
  id: number;
  titulo: string;
  prioridade: Prioridade;
  status: StatusChamado;
  solicitante: UsuarioResumo;
  responsavel: UsuarioResumo | null;
  criadoEm: string;
  atualizadoEm: string;
}

export interface ChamadoDetalhe extends ChamadoResumo {
  descricao: string;
  resolvidoEm: string | null;
  acoesPermitidas: Acao[];
}

export interface NovoChamado {
  titulo: string;
  descricao: string;
  prioridade: Prioridade;
}

export interface Comentario {
  id: number;
  autor: UsuarioResumo;
  texto: string;
  criadoEm: string;
}

export interface ItemHistorico {
  id: number;
  autor: UsuarioResumo;
  campo: CampoHistorico;
  valorAnterior: string | null;
  valorNovo: string | null;
  criadoEm: string;
}

export interface FiltroChamados {
  busca: string;
  status: StatusChamado | null;
  prioridade: Prioridade | null;
  responsavelId: number | null;
  meus: boolean;
  ordenacao: Ordenacao;
  pagina: number;
}

export interface Problema {
  type?: string;
  title?: string;
  status?: number;
  detail?: string;
  erros?: { campo: string; mensagem: string }[];
}
