import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth'; 

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrls: ['./login.css']
})
export class Login {
  private authService = inject(AuthService);
  private router = inject(Router);

  loginData = { govId: '', password: '' };
  
  errorMessage = signal('');
  isLoading = signal(false);
  idError = signal('');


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
  

  // 2. Function that runs on every keystroke (like onChange)
  validateId() {
    const id = this.loginData.govId;
    
    this.idError.set('');

    if (id && id.length === 9) {
      if (!this.isValidIsraeliID(id)) {
        this.idError.set('מספר תעודת זהות לא תקין');
      }
    }
  }

   onlyNumbers(event: any) {
    const input = event.target;
    // Replaces any character that is not a number (0-9) with nothing
    input.value = input.value.replace(/[^0-9]/g, '');
    this.loginData.govId = input.value;
  }
  
  onSubmit() {
    if (this.idError()) return;

    this.errorMessage.set('');
    this.isLoading.set(true);

    this.authService.login(this.loginData).subscribe({
      next: () => {
        this.isLoading.set(false);
         this.router.navigate(['/student']);
      },
      error: (err) => {
        this.isLoading.set(false);
        console.error(err);
        if (err.error && err.error.message) {
          this.errorMessage.set(err.error.message);
        } else {
          this.errorMessage.set('שגיאה בהתחברות');
        }
      }
    });
  }
}