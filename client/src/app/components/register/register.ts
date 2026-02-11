import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../services/auth'; // Using Service
import { Router, RouterLink } from '@angular/router';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrls: ['./register.css']
})
export class Register {
  private authService = inject(AuthService); // Injecting the Service
  private router = inject(Router);

  registerData = {
    govId: '', firstName: '', lastName: '', email: '', password: ''
  };

  isLoading = signal(false);
  errorMessage = signal('');
  idError = signal('');


// 1. New function: blocks letters in real time
  onlyNumbers(event: any) {
    const input = event.target;
    input.value = input.value.replace(/[^0-9]/g, '');
    this.registerData.govId = input.value;
    this.validateId();
  }

  

  // Helper function (the mathematical algorithm)
  private isValidIsraeliID(id: string): boolean {
    id = id.trim();
    if (id.length > 9 || isNaN(Number(id))) return false;
    id = id.padStart(9, '0');
    let sum = 0;
    for (let i = 0; i < 9; i++) {
      let num = Number(id[i]) * ((i % 2) + 1);
      if (num > 9) num -= 9;
      sum += num;
    }
    return sum % 10 === 0;
  }

  // ID validation (algorithm)
  validateId() {
    const id = this.registerData.govId;
    this.idError.set('');
    
    // Algorithm check only when there are 9 digits
    if (id && id.length === 9) {
      if (!this.isValidIsraeliID(id)) {
        this.idError.set('מספר תעודת זהות לא תקין');
      }
    }
  }
  
  onSubmit() {
    if (this.idError()) return;

    this.isLoading.set(true);
    this.errorMessage.set('');

    // Organized call to Service
    this.authService.register(this.registerData).subscribe({
      next: () => {
        this.isLoading.set(false);
        alert('ההרשמה בוצעה! מועבר להתחברות...');
        this.router.navigate(['/login']);
      },
      error: (err) => {
        this.isLoading.set(false);
        if (err.error && err.error.message) {
             this.errorMessage.set(err.error.message);
        } else {
             this.errorMessage.set('שגיאה בהרשמה.');
        }
      }
    });
  }
}