import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { CourseService } from '../../services/courses';
import { Course, Page } from '../../models/models';

@Component({
  selector: 'app-courses',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './courses.html',
  styleUrls: ['./courses.css']
})
export class Courses implements OnInit {
  private courseService = inject(CourseService);

  coursesPage = signal<Page<Course> | null>(null);
  isLoading = signal(false);
  message = signal<{text: string, type: 'success'|'error'} | null>(null);

  filterCourseNumber: string | undefined;
  filterCourseName: string = '';
  filterStartDate: string = '';

  //pagination and sorting
  currentPage = 0;
  pageSize = 5; 
  sortField = 'startDate';
  sortDir = 'asc';

  ngOnInit() {
    this.loadCourses();
  }

  loadCourses() {
    this.isLoading.set(true);
    
    // Prepare the sort parameter
    const sortParam = `${this.sortField},${this.sortDir}`;
    
    // Prepare the filters
    const filters = {
      courseNumber: this.filterCourseNumber,
      courseName: this.filterCourseName,
      startDateFrom: this.filterStartDate
    };

    this.courseService.searchCourses(this.currentPage, this.pageSize, sortParam, filters)
      .subscribe({
        next: (data) => {
          this.coursesPage.set(data);
          this.isLoading.set(false);
        },
        error: (err) => {
          console.error(err);
          this.showMessage('שגיאה בטעינת הנתונים', 'error');
          this.isLoading.set(false);
        }
      });
  }


  onSearch() {
    this.currentPage = 0; // Always return to first page on new search
    this.loadCourses();
  }

  onClear() {
    this.filterCourseNumber = '';
    this.filterCourseName = '';
    this.filterStartDate = '';
    this.onSearch(); // Reload everything
  }

  changePage(newPage: number) {
    if (newPage >= 0 && newPage < (this.coursesPage()?.totalPages || 1)) {
      this.currentPage = newPage;
      this.loadCourses();
    }
  }

  // Click on table header for sorting
  setSort(field: string) {
    if (this.sortField === field) {
      this.sortDir = this.sortDir === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortField = field;
      this.sortDir = 'asc';
    }
    this.loadCourses();
  }

  register(course: Course) {
    if (!confirm(`האם אתה בטוח שברצונך להירשם לקורס "${course.name}"?`)) return;

    this.isLoading.set(true);
    this.courseService.enrollToCourse(course.courseNumber).subscribe({
      next: () => {
        this.showMessage(`נרשמת בהצלחה לקורס ${course.name}!`, 'success');
        this.isLoading.set(false);
      },
      error: (err) => {
        const errorMsg = err.error?.message || 'שגיאה ברישום לקורס';
        this.showMessage(errorMsg, 'error');
        this.isLoading.set(false);
      }
    });
  }

  private showMessage(text: string, type: 'success' | 'error') {
    this.message.set({ text, type });
    // Hide the message after 5 seconds
    setTimeout(() => this.message.set(null), 5000);
  }
}