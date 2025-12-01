/**
 * Course Topic model
 */
export interface CourseTopic {
  id: string;
  courseId: string;
  title: string;
  description: string;
  order: number;
  createdAt: Date;
  updatedAt: Date;
}
