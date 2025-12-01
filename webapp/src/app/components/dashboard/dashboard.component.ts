import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CourseService } from '../../services/course.service';
import { AgentSessionService } from '../../services/agent-session.service';
import { AuthService } from '../../services/auth.service';
import { Course } from '../../models/course.model';
import { AgentSession } from '../../models/agent-session.model';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss'],
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule
  ]
})
export class DashboardComponent implements OnInit {
  courses: Course[] = [];
  sessions: AgentSession[] = [];
  loading = true;
  error: string | null = null;

  constructor(
    private courseService: CourseService,
    private sessionService: AgentSessionService,
    private authService: AuthService
  ) { }

  ngOnInit(): void {
    this.loadDashboardData();
  }

  loadDashboardData(): void {
    this.loading = true;
    this.courseService.getAllCourses().subscribe({
      next: (courses) => {
        this.courses = courses;
        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading courses:', error);
        this.loading = false;
      }
    });
  }

  requestNewCourse(): void {
    const topic = window.prompt('Enter a topic for the new course:');
    if (!topic) return;

    const user = this.authService.getCurrentUser();
    if (!user) {
      alert('You must be logged in to request a course.');
      return;
    }

    this.loading = true;
    this.courseService.generateCourse(user.id, topic).subscribe({
      next: (response) => {
        console.log('Course generation started:', response);
        this.loading = false;
        alert('Course generation started! It will appear here once ready.');
        this.loadDashboardData();
      },
      error: (err) => {
        console.error('Failed to generate course:', err);
        this.loading = false;
        alert('Failed to start course generation.');
      }
    });
  }
}
