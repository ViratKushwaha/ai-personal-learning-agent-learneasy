import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AgentSessionService } from '../../services/agent-session.service';
import { AgentSession } from '../../models/agent-session.model';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTooltipModule } from '@angular/material/tooltip';

@Component({
  selector: 'app-sessions',
  templateUrl: './sessions.component.html',
  styleUrls: ['./sessions.component.scss'],
  standalone: true,
  imports: [
    CommonModule,
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatTooltipModule
  ]
})
export class SessionsComponent implements OnInit {
  sessions: AgentSession[] = [];
  displayedColumns: string[] = ['sessionId', 'userId', 'status', 'createdAt', 'actions'];
  loading = true;
  error: string | null = null;

  constructor(private sessionService: AgentSessionService) {}

  ngOnInit(): void {
    this.loadSessions();
  }

  loadSessions(): void {
    this.loading = true;
    // Load sessions for current user - implementation depends on auth service
    // this.sessionService.getUserSessions(userId).subscribe({...});
    this.loading = false;
  }

  viewSession(session: AgentSession): void {
    console.log('Viewing session:', session);
  }

  deleteSession(sessionId: string): void {
    if (confirm('Are you sure you want to delete this session?')) {
      this.sessionService.deleteSession(sessionId).subscribe({
        next: () => {
          this.loadSessions();
        },
        error: (error) => {
          console.error('Error deleting session:', error);
        }
      });
    }
  }
}
