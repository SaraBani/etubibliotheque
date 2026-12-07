import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { of, Subject, throwError } from 'rxjs';
import { LoginComponent } from './login.component';
import { UserService } from '../../core/service/user.service';

describe('LoginComponent', () => {
  const service = { login: jest.fn() };
  let component: LoginComponent;
  beforeEach(async () => {
    service.login.mockReset();
    await TestBed.configureTestingModule({
      imports: [LoginComponent],
      providers: [provideRouter([]), { provide: UserService, useValue: service }]
    }).compileComponents();
    const fixture = TestBed.createComponent(LoginComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });
  it('does not send empty or whitespace credentials', () => {
    component.onSubmit();
    component.loginForm.setValue({ login: '   ', password: '   ' });
    component.onSubmit();
    expect(service.login).not.toHaveBeenCalled();
  });
  it('shows success and clears the password', () => {
    service.login.mockReturnValue(of('test.jwt.token'));
    component.loginForm.setValue({ login: 'agent', password: 'password' });
    component.onSubmit();
    expect(service.login).toHaveBeenCalledWith({ login: 'agent', password: 'password' });
    expect(component.connected).toBe(true);
    expect(component.pending).toBe(false);
    expect(component.loginForm.controls.password.value).toBe('');
  });
  it.each([401, 400, 0, 500])('shows a useful message for HTTP %s', status => {
    service.login.mockReturnValue(throwError(() => new HttpErrorResponse({ status })));
    component.loginForm.setValue({ login: 'agent', password: 'wrong' });
    component.onSubmit();
    expect(component.connected).toBe(false);
    expect(component.pending).toBe(false);
    expect(component.errorMessage).toBe(status === 401
      ? 'Identifiant ou mot de passe incorrect.'
      : status === 400 ? 'Veuillez renseigner un identifiant et un mot de passe valides.'
      : 'Connexion impossible. Veuillez réessayer plus tard.');
  });
  it('prevents duplicate submissions while waiting', () => {
    service.login.mockReturnValue(new Subject<string>());
    component.loginForm.setValue({ login: 'agent', password: 'password' });
    component.onSubmit();
    component.onSubmit();
    expect(service.login).toHaveBeenCalledTimes(1);
  });
});
