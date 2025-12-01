import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { TopicContent } from '../models/topic-content.model';

@Injectable({
  providedIn: 'root'
})
export class ContentService {
  private apiUrl = `${environment.apiBaseUrl}/content`;

  constructor(private http: HttpClient) {}

  /**
   * Get all content for a topic
   */
  getTopicContent(topicId: string): Observable<TopicContent[]> {
    return this.http.get<TopicContent[]>(`${this.apiUrl}/topic/${topicId}`);
  }

  /**
   * Get specific content
   */
  getContentById(contentId: string): Observable<TopicContent> {
    return this.http.get<TopicContent>(`${this.apiUrl}/${contentId}`);
  }

  /**
   * Create new content
   */
  createContent(content: Partial<TopicContent>): Observable<TopicContent> {
    return this.http.post<TopicContent>(this.apiUrl, content);
  }

  /**
   * Update content
   */
  updateContent(contentId: string, content: Partial<TopicContent>): Observable<TopicContent> {
    return this.http.put<TopicContent>(`${this.apiUrl}/${contentId}`, content);
  }

  /**
   * Delete content
   */
  deleteContent(contentId: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${contentId}`);
  }
}
