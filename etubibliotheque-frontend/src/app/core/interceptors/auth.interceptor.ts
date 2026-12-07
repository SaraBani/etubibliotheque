import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { UserService } from '../service/user.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const token = inject(UserService).getToken();
  if (!token || req.url.endsWith('/api/login') || req.url.endsWith('/api/register')) return next(req);
  return next(req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }));
};
