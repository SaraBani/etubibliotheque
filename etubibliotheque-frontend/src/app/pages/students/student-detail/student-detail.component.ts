import { Component, OnInit, inject } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Student } from '../../../core/models/Student';
import { StudentService } from '../../../core/service/student.service';

@Component({ selector:'app-student-detail', standalone:true, imports:[RouterLink], templateUrl:'./student-detail.component.html', styleUrl:'./student-detail.component.css' })
export class StudentDetailComponent implements OnInit {
  private readonly service=inject(StudentService); private readonly route=inject(ActivatedRoute); private readonly router=inject(Router);
  student: Student | null=null; errorMessage='';
  ngOnInit(): void { const id=Number(this.route.snapshot.paramMap.get('id')); this.service.getById(id).subscribe({next:s=>this.student=s,error:()=>this.errorMessage='Étudiant introuvable.'}); }
  deleteStudent(): void { if(!this.student || !confirm('Supprimer cet étudiant ?')) return; this.service.delete(this.student.id).subscribe({next:()=>void this.router.navigate(['/students']),error:()=>this.errorMessage='Suppression impossible.'}); }
}
