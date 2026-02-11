import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth';

export const guestGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.isLoggedIn()) {
    // If already logged in and trying to access login -> redirect to student
    router.navigate(['/student']); 
    return false;
  } else {
    return true; // Not logged in? Can access login.
  }
};