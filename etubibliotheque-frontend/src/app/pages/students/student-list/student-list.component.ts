import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Student } from '../../../core/models/Student';
import { StudentService } from '../../../core/service/student.service';

@Component({ selector: 'app-student-list', standalone: true, imports: [RouterLink], templateUrl: './student-list.component.html', styleUrl: './student-list.component.css' })
export class StudentListComponent implements OnInit {
  private readonly service = inject(StudentService);
  students: Student[] = [];
  loading = true;
  errorMessage = '';

  ngOnInit(): void { this.loadStudents(); }
  loadStudents(): void {
    this.loading = true;
    this.service.getAll().subscribe({
      next: students => { this.students = students; this.loading = false; },
      error: () => { this.errorMessage = 'Impossible de charger les étudiants.'; this.loading = false; }
    });
  }
  deleteStudent(student: Student): void {
    if (!confirm(`Supprimer ${student.firstName} ${student.lastName} ?`)) return;
    this.service.delete(student.id).subscribe({ next: () => this.loadStudents(), error: () => this.errorMessage = 'Suppression impossible.' });
  }
}
