import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Student, StudentRequest } from '../models/Student';

@Injectable({ providedIn: 'root' })
export class StudentService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/students';

  getAll(): Observable<Student[]> { return this.http.get<Student[]>(this.apiUrl); }
  getById(id: number): Observable<Student> { return this.http.get<Student>(`${this.apiUrl}/${id}`); }
  create(student: StudentRequest): Observable<Student> { return this.http.post<Student>(this.apiUrl, student); }
  update(id: number, student: StudentRequest): Observable<Student> { return this.http.put<Student>(`${this.apiUrl}/${id}`, student); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.apiUrl}/${id}`); }
}
