import { ItemHistorico } from '../../../core/api/modelos';
import { descrever } from './historico';

describe('descrever (histórico em frases)', () => {
  const base: ItemHistorico = {
    id: 1,
    autor: { id: 10, nome: 'Carla Lima (TI)' },
    campo: 'STATUS',
    valorAnterior: 'ABERTO',
    valorNovo: 'EM_ATENDIMENTO',
    criadoEm: '2027-01-12T13:00:00Z',
  };

  it('escreve cada tipo de mudança em português', () => {
    expect(descrever(base)).toBe('moveu para Em atendimento');
    expect(descrever({ ...base, campo: 'PRIORIDADE', valorAnterior: 'MEDIA', valorNovo: 'ALTA' })).toBe(
      'mudou a prioridade de Média para Alta',
    );
    expect(descrever({ ...base, campo: 'RESPONSAVEL', valorAnterior: null, valorNovo: 'Carla Lima (TI)' })).toBe(
      'assumiu o atendimento',
    );
    expect(descrever({ ...base, campo: 'RESPONSAVEL', valorAnterior: 'Carla Lima (TI)', valorNovo: null })).toBe(
      'deixou o chamado sem responsável',
    );
  });
});
