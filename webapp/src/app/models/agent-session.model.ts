/**
 * Agent Session model
 */
export interface AgentSession {
  sessionId: string;
  userId: string;
  stateJson: string;
  createdAt: Date;
  updatedAt: Date;
  status: 'active' | 'completed' | 'failed';
}
