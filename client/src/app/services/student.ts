import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { StudentDetails, EnrolledCourse } from '../models/models';

@Injectable({
  providedIn: 'root'
})
export class StudentService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080'; 

  // 1. Get logged in student's details
  getMyDetails() {
    return this.http.get<StudentDetails>(`${this.apiUrl}/users/me`);
  }

  // 2. Update student details
  updateDetails(data: StudentDetails) {
    return this.http.put(`${this.apiUrl}/users/me`, data);
  }

  // 3. Get my courses
  getMyCourses() {
    return this.http.get<EnrolledCourse[]>(
      `${this.apiUrl}/enrollments/my-courses`
    );
  }

  // 4. Cancel course registration
  cancelRegistration(courseNum: number) {
    return this.http.delete(`${this.apiUrl}/enrollments/${courseNum}`);
  }
}