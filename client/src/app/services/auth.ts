import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { tap } from 'rxjs';
import { jwtDecode } from 'jwt-decode';

@Injectable({
  providedIn: 'root' // This means the service is available throughout the application
})
export class AuthService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080'; 

  // We'll use this to know anywhere in the application if the user is logged in
  currentUser = signal<any>(null); 

  constructor() {
    if(this.isLoggedIn()) {
      const token = localStorage.getItem('token');
      this.currentUser.set({ token: token }); 
    }
  }

  // 1. Login
  login(credentials: any) {
    return this.http.post(`${this.apiUrl}/auth/login`, credentials).pipe(
      tap((response: any) => {
        if (response.token) {
          localStorage.setItem('token', response.token);
          this.currentUser.set(response); // Update global state
        }
      })
    );
  }

  // 2. Registration
  register(data: any) {
    return this.http.post(`${this.apiUrl}/users/register`, data);
  }

  // 3. Logout
  logout() {
    localStorage.removeItem('token');
    this.currentUser.set(null);
  }

  // 4. Check if logged in (for page protection)
 isLoggedIn(): boolean {
  const token = localStorage.getItem('token');
  if (!token) return false;

  try {
    // 1. Decode the token
    const decoded: any = jwtDecode(token);
    
    const currentTime = Date.now() / 1000;
    
    // 2. Check expiration
    if (decoded.exp < currentTime) {
      // Token expired - log out the user
      this.logout();
      return false;
    }

    return true;
  } catch (error) {
    return false;
  }
}
}