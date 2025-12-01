import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { AgentSession } from '../models/agent-session.model';

@Injectable({
  providedIn: 'root'
})
export class AgentSessionService {
  private apiUrl = `${environment.apiBaseUrl}/sessions`;

  constructor(private http: HttpClient) {}

  /**
   * Create a new agent session
   */
  createSession(userId: string): Observable<AgentSession> {
    return this.http.post<AgentSession>(this.apiUrl, { userId });
  }

  /**
   * Get session by ID
   */
  getSession(sessionId: string): Observable<AgentSession> {
    return this.http.get<AgentSession>(`${this.apiUrl}/${sessionId}`);
  }

  /**
   * Get all sessions for a user
   */
  getUserSessions(userId: string): Observable<AgentSession[]> {
    return this.http.get<AgentSession[]>(`${this.apiUrl}/user/${userId}`);
  }

  /**
   * Update session state
   */
  updateSessionState(sessionId: string, stateJson: string): Observable<AgentSession> {
    return this.http.put<AgentSession>(`${this.apiUrl}/${sessionId}`, { stateJson });
  }

  /**
   * Delete a session
   */
  deleteSession(sessionId: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${sessionId}`);
  }
}
