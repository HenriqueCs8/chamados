import { Routes } from '@angular/router';

import { authGuard, visitanteGuard } from './core/auth/guards';

export const routes: Routes = [
  {
    path: 'login',
    canActivate: [visitanteGuard],
    title: 'Entrar | Chamados',
    loadComponent: () => import('./features/login/login').then((m) => m.Login),
  },
  {
    path: 'cadastro',
    canActivate: [visitanteGuard],
    title: 'Criar conta | Chamados',
    loadComponent: () => import('./features/cadastro/cadastro').then((m) => m.Cadastro),
  },
  {
    path: 'chamados',
    canActivate: [authGuard],
    children: [
      {
        path: '',
        title: 'Chamados',
        loadComponent: () => import('./features/chamados/lista/lista-chamados').then((m) => m.ListaChamados),
      },
      {
        path: 'novo',
        title: 'Novo chamado | Chamados',
        loadComponent: () => import('./features/chamados/novo/novo-chamado').then((m) => m.NovoChamadoPagina),
      },
      {
        path: ':id',
        title: 'Chamado | Chamados',
        loadComponent: () => import('./features/chamados/detalhe/detalhe-chamado').then((m) => m.DetalheChamado),
      },
    ],
  },
  { path: '', pathMatch: 'full', redirectTo: 'chamados' },
  { path: '**', redirectTo: 'chamados' },
];
