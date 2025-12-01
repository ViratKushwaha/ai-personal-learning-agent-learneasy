/**
 * Topic Content model
 */
export interface TopicContent {
  id: string;
  topicId: string;
  title: string;
  contentUrl: string;
  contentType: 'article' | 'video' | 'code' | 'documentation';
  summary: string;
  score: number;
  createdAt: Date;
  updatedAt: Date;
}
