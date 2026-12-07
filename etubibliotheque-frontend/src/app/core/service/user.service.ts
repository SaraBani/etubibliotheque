import { Injectable } from '@angular/core';
import { Register } from '../models/Register';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { Login } from '../models/Login';

@Injectable({
  providedIn: 'root'
})
export class UserService {
  private token: string | null = null;

  constructor(private httpClient: HttpClient) { }

  login(credentials: Login): Observable<string> {
    this.token = null;
    return this.httpClient.post('/api/login', credentials, { responseType: 'text' })
      .pipe(tap(token => this.token = token));
  }

  getToken(): string | null {
    return this.token;
  }

  logout(): void {
    this.token = null;
  }

  register(user: Register): Observable<Object> {
    return this.httpClient.post('/api/register', user);
  }
}
