import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { StudentService } from '../../services/student';
import { StudentDetails, EnrolledCourse } from '../../models/models';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-student',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './student.html',
  styleUrls: ['./student.css']
})
export class Student implements OnInit {
  private studentService = inject(StudentService);
  private authService = inject(AuthService);
  private router = inject(Router);

  studentData = signal<StudentDetails>({
    govId: '', firstName: '', lastName: '', email: '', password: ''
  });
  
  courses = signal<EnrolledCourse[]>([]);
  
  isLoading = signal(false);
  message = signal<{text: string, type: 'success' | 'error'} | null>(null);

  ngOnInit() {
    this.loadData();
  }

  loadData() {
    this.isLoading.set(true);
    
    // 1. Load student details
    this.studentService.getMyDetails().subscribe({
      next: (data) => {
        //reset the password because the server doesn't return it (and that's good)
        this.studentData.set({ ...data, password: '' });
      },
      error: (err) => console.error('Failed to load user', err)
    });

    // 2. Load courses
    this.studentService.getMyCourses().subscribe({
      next: (response) => {
        this.courses.set(response);
        this.isLoading.set(false);
      },
      error: (err) => {
        console.error('Failed to load courses', err);
        this.isLoading.set(false);
      }
    });
  }

  // --- Update details ---
 onUpdateSubmit() {
    this.message.set(null);
    this.isLoading.set(true);

    const updatePayload: any = {
      firstName: this.studentData().firstName,
      lastName: this.studentData().lastName,
      email: this.studentData().email
    };

    //password only if the user actually typed something
    if (this.studentData().password && this.studentData().password?.trim() !== '') {
      updatePayload.password = this.studentData().password;
    }

    this.studentService.updateDetails(updatePayload).subscribe({
      next: () => {
        this.showMessage('הפרטים עודכנו בהצלחה!', 'success');
        this.isLoading.set(false);
      },
      error: (err) => {
        console.error(err); 
        this.showMessage('שגיאה בעדכון הפרטים.', 'error');
        this.isLoading.set(false);
      }
    });
  }

  // --- Cancel course ---
  cancelCourse(course: EnrolledCourse) {
    if (!confirm(`האם אתה בטוח שברצונך לבטל את הרישום לקורס ${course.courseName}?`)) return;

    this.studentService.cancelRegistration(course.courseNumber).subscribe({
      next: () => {
        this.showMessage('ביטול הקורס בוצע בהצלחה', 'success');
        // Refresh the list
        this.loadData(); 
      },
      error: (err) => {
        this.showMessage('לא ניתן לבטל רישום לקורס זה.', 'error');
      }
    });
  }

    logout() {
      this.authService.logout(); 
      this.router.navigate(['/login']); 
    }

  // --- Helper functions ---

  // Check if the course has already started (for the cancel button)
  hasCourseStarted(startDateStr: string): boolean {
    const start = new Date(startDateStr);
    const now = new Date();
    return now >= start; 
  }

  private showMessage(text: string, type: 'success' | 'error') {
    this.message.set({ text, type });
    // Hide the message after 5 seconds
    setTimeout(() => this.message.set(null), 5000);
  }
}