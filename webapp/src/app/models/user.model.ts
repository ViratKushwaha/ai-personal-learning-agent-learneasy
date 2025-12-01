/**
 * User model representing a user in the system
 */
export interface User {
  id: string;
  email: string;
  fullName?: string;
  username?: string; // Optional, might not be sent by backend
  createdAt: Date;
  updatedAt: Date;
}
