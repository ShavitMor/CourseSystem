import { Routes } from '@angular/router';
import { Login } from './components/login/login';
import { Register } from './components/register/register'; 
import { Student } from './components/student/student';
import { authGuard } from './guards/auth.guard';
import { guestGuard } from './guards/guest.guard';
import { Courses } from './components/courses/courses';

export const routes: Routes = [
 { 
    path: 'login', 
    component: Login,
    canActivate: [guestGuard] // Only guests can enter 
  },
  { 
    path: 'register', 
    component: Register,
    canActivate: [guestGuard] // Same as above
  },
  { 
    path: 'student', 
    component: Student,
    canActivate: [authGuard] // Only authenticated users can enter (others will be redirected to login)
  },
  { 
    path: 'courses', 
    component: Courses,
    canActivate: [authGuard] // Only authenticated users can enter (others will be redirected to login)
  },

  // Default route (redirects to login)
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  
  // "Catch all" route (in case someone types an illogical address) - optional
  { path: '**', redirectTo: 'login' } 
];