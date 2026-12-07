import { Component, DestroyRef, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs';
import { UserService } from '../../core/service/user.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './login.component.html'
})
export class LoginComponent {
  private readonly userService = inject(UserService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly router = inject(Router);
  readonly loginForm = inject(FormBuilder).nonNullable.group({
    login: ['', [Validators.required, Validators.pattern(/\S/)]],
    password: ['', [Validators.required, Validators.pattern(/\S/)]]
  });
  pending = false;
  connected = false;
  errorMessage = '';

  onSubmit(): void {
    if (this.pending) return;
    this.errorMessage = '';
    this.connected = false;
    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }
    this.pending = true;
    this.userService.login(this.loginForm.getRawValue())
      .pipe(takeUntilDestroyed(this.destroyRef), finalize(() => this.pending = false))
      .subscribe({
        next: () => {
          this.connected = true;
          this.loginForm.controls.password.reset();
          void this.router.navigate(['/students']);
        },
        error: (error: HttpErrorResponse) => {
          this.errorMessage = error.status === 401
            ? 'Identifiant ou mot de passe incorrect.'
            : error.status === 400
              ? 'Veuillez renseigner un identifiant et un mot de passe valides.'
              : 'Connexion impossible. Veuillez réessayer plus tard.';
        }
      });
  }
}
