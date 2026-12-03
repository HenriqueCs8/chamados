import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { environment } from '../../../environments/environment';
import { AuthService } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith('/api/')) {
    return next(req);
  }
  const token = inject(AuthService).token();
  return next(
    req.clone({
      url: environment.apiUrl + req.url,
      setHeaders: token ? { Authorization: `Bearer ${token}` } : {},
    }),
  );
};

// 401 com sessão aberta = token vencido (o 401 do login é tratado na tela)
export const sessaoExpiradaInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  return next(req).pipe(
    catchError((erro: unknown) => {
      const ehLogin = req.url.endsWith('/auth/login');
      if (erro instanceof HttpErrorResponse && erro.status === 401 && !ehLogin && auth.logado()) {
        auth.sair();
        router.navigate(['/login'], { queryParams: { expirou: 1 } });
      }
      return throwError(() => erro);
    }),
  );
};
