import { tempoRelativo } from './tempo-relativo';

describe('tempoRelativo', () => {
  const agora = Date.parse('2027-01-12T15:00:00Z');
  const antes = (minutos: number) => new Date(agora - minutos * 60_000).toISOString();

  it('usa a unidade que faz sentido para a distância', () => {
    expect(tempoRelativo(antes(0.2), agora)).toBe('agora');
    expect(tempoRelativo(antes(5), agora)).toBe('há 5 minutos');
    expect(tempoRelativo(antes(120), agora)).toBe('há 2 horas');
    expect(tempoRelativo(antes(60 * 24), agora)).toBe('ontem');
    expect(tempoRelativo(antes(60 * 24 * 3), agora)).toBe('há 3 dias');
  });
});
