export interface StudentDetails {
  govId: string;
  firstName: string;
  lastName: string;
  email: string;
  password?: string; 
}

export interface EnrolledCourse {
  courseNumber: number;
  courseName: string;
  grade?: number;
  startDate: string; 
  endDate: string;   
}

export interface Course {
  courseNumber: string;
  name: string;
  academicYear: number;
  startDate: string;
  endDate: string;
}

// This is the generic structure that Spring Page returns
export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number; // Current page (0-based)
  first: boolean;
  last: boolean;
  empty: boolean;
}