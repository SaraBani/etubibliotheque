import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { UserService } from './user.service';

describe('UserService', () => {
  let service: UserService;
  let http: HttpTestingController;
  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(UserService);
    http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => http.verify());

  it('sends credentials and reads the JWT as plain text', () => {
    const credentials = { login: 'agent', password: 'password' };
    let received = '';
    service.login(credentials).subscribe(token => received = token);
    const request = http.expectOne('/api/login');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(credentials);
    expect(request.request.responseType).toBe('text');
    request.flush('test.jwt.token');
    expect(received).toBe('test.jwt.token');
    expect(service.getToken()).toBe(received);
    service.logout();
    expect(service.getToken()).toBeNull();
  });

  it('clears an old token when a new login fails', () => {
    const credentials = { login: 'agent', password: 'password' };
    service.login(credentials).subscribe();
    http.expectOne('/api/login').flush('old.token.value');
    let status = 0;
    service.login(credentials).subscribe({ error: error => status = error.status });
    http.expectOne('/api/login').flush('Invalid credentials', { status: 401, statusText: 'Unauthorized' });
    expect(status).toBe(401);
    expect(service.getToken()).toBeNull();
  });
});
