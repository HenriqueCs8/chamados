import { CampoHistorico, Ordenacao, Prioridade, StatusChamado } from '../core/api/modelos';

export const ROTULO_STATUS: Record<StatusChamado, string> = {
  ABERTO: 'Aberto',
  EM_ATENDIMENTO: 'Em atendimento',
  RESOLVIDO: 'Resolvido',
};

export const ROTULO_PRIORIDADE: Record<Prioridade, string> = {
  BAIXA: 'Baixa',
  MEDIA: 'Média',
  ALTA: 'Alta',
};

export const ROTULO_ORDENACAO: Record<Ordenacao, string> = {
  PRIORIDADE: 'Prioridade',
  RECENTES: 'Mais recentes',
  ANTIGOS: 'Mais antigos',
};

export const ROTULO_CAMPO: Record<CampoHistorico, string> = {
  STATUS: 'Status',
  RESPONSAVEL: 'Responsável',
  PRIORIDADE: 'Prioridade',
};

export const STATUS: StatusChamado[] = ['ABERTO', 'EM_ATENDIMENTO', 'RESOLVIDO'];
export const PRIORIDADES: Prioridade[] = ['ALTA', 'MEDIA', 'BAIXA'];
export const ORDENACOES: Ordenacao[] = ['PRIORIDADE', 'RECENTES', 'ANTIGOS'];
