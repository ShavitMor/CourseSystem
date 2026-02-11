import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';  
import { catchError, throwError } from 'rxjs'; 

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  
  const router = inject(Router); 
  const token = localStorage.getItem('token');

  //clone the request to add the token if it exists
  let requestToSend = req;

  if (token) {
    requestToSend = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });
  }

  //2: Listening for errors in the response 
  return next(requestToSend).pipe(
    catchError((error: HttpErrorResponse) => {
      
      if (error.status === 401 || error.status === 403) {
        console.warn('Unauthorized request - redirecting to login.');
        
        localStorage.removeItem('token');
        
        router.navigate(['/login']);
      }

      return throwError(() => error);
    })
  );
};