import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = (_rota, estado) => {
  if (inject(AuthService).logado()) {
    return true;
  }
  return inject(Router).createUrlTree(['/login'], { queryParams: { voltar: estado.url } });
};

export const visitanteGuard: CanActivateFn = () => {
  if (!inject(AuthService).logado()) {
    return true;
  }
  return inject(Router).createUrlTree(['/chamados']);
};
