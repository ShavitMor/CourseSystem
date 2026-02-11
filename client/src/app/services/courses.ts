import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Course, Page } from '../models/models';

@Injectable({
  providedIn: 'root'
})
export class CourseService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080'; 


  searchCourses(
    page: number, 
    size: number, 
    sort: string, 
    filters: { courseNumber?: string, courseName?: string, startDateFrom?: string }
  ) {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sort', sort);

    if (filters.courseNumber) params = params.set('courseNumber', filters.courseNumber);
    if (filters.courseName) params = params.set('courseName', filters.courseName);
    if (filters.startDateFrom) params = params.set('startDateFrom', filters.startDateFrom);

    return this.http.get<Page<Course>>(`${this.apiUrl}/courses`, { params });
  }

  enrollToCourse(courseNumber: string) {
    return this.http.post(`${this.apiUrl}/enrollments`, { courseNumber });
  }
}