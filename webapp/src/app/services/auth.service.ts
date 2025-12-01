import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable } from 'rxjs';
import { tap } from 'rxjs/operators';
import { environment } from '../../environments/environment';
import { User } from '../models/user.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = `${environment.apiBaseUrl}/auth`;
  private currentUserSubject = new BehaviorSubject<User | null>(null);
  public currentUser$ = this.currentUserSubject.asObservable();

  constructor(private http: HttpClient) { }

  /**
   * Sign up a new user
   */
  signup(email: string, password: string, fullName: string): Observable<User> {
    // Do not auto-login after signup. Backend will return 201 and no cookie.
    return this.http.post<User>(`${this.apiUrl}/signup`, {
      email,
      password,
      fullName
    }, { withCredentials: true });
  }

  /**
   * Login user
   */
  login(email: string, password: string): Observable<User> {
    return this.http.post<User>(`${this.apiUrl}/login`, {
      email,
      password
    }, { withCredentials: true }).pipe(
      tap(user => {
        console.log('Login successful, setting current user:', user);
        this.setUserData(user);
      })
    );
  }

  /**
   * Logout user
   */
  logout(): void {
    // Tell backend to clear the auth cookie (backend must implement /logout to Set-Cookie with expired token)
    this.http.post(`${this.apiUrl}/logout`, {}, { withCredentials: true }).subscribe({
      next: () => {
        // Backend cleared cookie
      },
      error: (err) => {
        console.warn('Logout request failed', err);
      }
    });

    // Clear front-end user state.
    this.currentUserSubject.next(null);
  }

  /**
   * Get current user
   */
  getCurrentUser(): User | null {
    return this.currentUserSubject.value;
  }

  /**
   * Check if user is authenticated
   */
  isAuthenticated(): boolean {
    // Consider user authenticated if currentUser is present. Token is stored in HttpOnly cookie.
    return !!this.currentUserSubject.value;
  }

  /**
   * Get auth token
   */
  // Token is stored in a secure, HttpOnly cookie set by the backend in production.
  // Frontend cannot (and should not) access HttpOnly cookies via JS. Keep this method
  // for compatibility but return null to discourage reading token from storage.
  getToken(): string | null {
    return null;
  }

  /**
   * Set current user and token
   */
  public setUserData(user: any): void {
    // Extract token and user data from response
    const userData: User = {
      id: user.id,
      username: user.username || user.email?.split('@')[0],
      fullName: user.fullName,
      email: user.email,
      createdAt: new Date(user.createdAt || Date.now()),
      updatedAt: new Date(user.updatedAt || Date.now())
    };
    this.currentUserSubject.next(userData);
  }
}
