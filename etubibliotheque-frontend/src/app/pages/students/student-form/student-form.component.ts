import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { StudentService } from '../../../core/service/student.service';

@Component({ selector: 'app-student-form', standalone: true, imports: [ReactiveFormsModule, RouterLink], templateUrl: './student-form.component.html', styleUrl: './student-form.component.css' })
export class StudentFormComponent implements OnInit {
  private readonly service = inject(StudentService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  readonly form = inject(FormBuilder).nonNullable.group({
    firstName: ['', Validators.required], lastName: ['', Validators.required], email: ['', [Validators.required, Validators.email]]
  });
  id: number | null = null;
  errorMessage = '';
  get editing(): boolean { return this.id !== null; }

  ngOnInit(): void {
    const value = this.route.snapshot.paramMap.get('id');
    if (!value) return;
    this.id = Number(value);
    this.service.getById(this.id).subscribe({ next: s => this.form.setValue({ firstName:s.firstName,lastName:s.lastName,email:s.email }), error: () => this.errorMessage='Étudiant introuvable.' });
  }
  submit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const request = this.form.getRawValue();
    const operation = this.id === null ? this.service.create(request) : this.service.update(this.id, request);
    operation.subscribe({ next: student => void this.router.navigate(['/students', student.id]), error: () => this.errorMessage='Enregistrement impossible.' });
  }
}
