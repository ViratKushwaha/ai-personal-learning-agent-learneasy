import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { CourseTopic } from '../models/course-topic.model';

@Injectable({
  providedIn: 'root'
})
export class TopicService {
  private apiUrl = `${environment.apiBaseUrl}/topics`;

  constructor(private http: HttpClient) {}

  /**
   * Get all topics for a course
   */
  getCourseTopics(courseId: string): Observable<CourseTopic[]> {
    return this.http.get<CourseTopic[]>(`${this.apiUrl}/course/${courseId}`);
  }

  /**
   * Get a specific topic
   */
  getTopicById(topicId: string): Observable<CourseTopic> {
    return this.http.get<CourseTopic>(`${this.apiUrl}/${topicId}`);
  }

  /**
   * Create a new topic
   */
  createTopic(topic: Partial<CourseTopic>): Observable<CourseTopic> {
    return this.http.post<CourseTopic>(this.apiUrl, topic);
  }

  /**
   * Update a topic
   */
  updateTopic(topicId: string, topic: Partial<CourseTopic>): Observable<CourseTopic> {
    return this.http.put<CourseTopic>(`${this.apiUrl}/${topicId}`, topic);
  }

  /**
   * Delete a topic
   */
  deleteTopic(topicId: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${topicId}`);
  }
}
