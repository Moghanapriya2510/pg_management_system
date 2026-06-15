import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';

/**
 * Global HTTP error handling. On a 401 (token missing/expired) — or a 403 caused by
 * an invalid session — log the user out and bounce them to /login with a notice,
 * instead of leaving them stuck on a silently-broken page.
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  return next(req).pipe(
    catchError(err => {
      // Ignore the login/register calls themselves — those surface their own messages.
      const isAuthCall = req.url.includes('/auth/login') || req.url.includes('/auth/register');
      if (err?.status === 401 && !isAuthCall && auth.isLoggedIn()) {
        auth.logout();
        router.navigate(['/login'], { queryParams: { expired: '1' } });
      }
      return throwError(() => err);
    })
  );
};
