import { inject } from '@angular/core';
import { MatIconRegistry } from '@angular/material/icon';
import { DomSanitizer } from '@angular/platform-browser';

const TRACO =
  'fill="none" stroke="currentColor" stroke-width="1.75" stroke-linecap="round" stroke-linejoin="round"';

const ICONES: Record<string, string> = {
  marca: `<svg viewBox="0 0 24 24"><rect x="3" y="5" width="18" height="14" rx="3" fill="currentColor"/><path d="M8 10h8M8 14h5" stroke="#fff" stroke-width="1.75" stroke-linecap="round"/></svg>`,
  busca: `<svg viewBox="0 0 24 24" ${TRACO}><circle cx="11" cy="11" r="6"/><path d="m20 20-4.2-4.2"/></svg>`,
  mais: `<svg viewBox="0 0 24 24" ${TRACO}><path d="M12 5v14M5 12h14"/></svg>`,
  voltar: `<svg viewBox="0 0 24 24" ${TRACO}><path d="M19 12H5M11 6l-6 6 6 6"/></svg>`,
  sair: `<svg viewBox="0 0 24 24" ${TRACO}><path d="M14 4h4a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2h-4M10 16l4-4-4-4M14 12H4"/></svg>`,
  vazio: `<svg viewBox="0 0 24 24" ${TRACO}><path d="M3 13h5l1.5 2.5h5L16 13h5"/><path d="M5.5 6.5 3 13v5a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-5l-2.5-6.5A2 2 0 0 0 16.6 5H7.4a2 2 0 0 0-1.9 1.5Z"/></svg>`,
  erro: `<svg viewBox="0 0 24 24" ${TRACO}><circle cx="12" cy="12" r="9"/><path d="M12 7.5v5.5M12 16.5h.01"/></svg>`,
};

export function registrarIcones(): void {
  const registro = inject(MatIconRegistry);
  const sanitizer = inject(DomSanitizer);
  for (const [nome, svg] of Object.entries(ICONES)) {
    // SVG fixo, definido acima
    registro.addSvgIconLiteral(nome, sanitizer.bypassSecurityTrustHtml(svg));
  }
}
