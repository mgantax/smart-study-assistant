import { request } from './client';

export type HealthResponse = {
  status: string;
  timestamp: string;
};

export function getHealth(): Promise<HealthResponse> {
  return request<HealthResponse>('/api/health');
}
