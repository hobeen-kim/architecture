import { env } from '../env';
import { http } from './http';

export type WaitEnterResponse = {
  userId: string;
  userToken: string;
  activeToken: string | null;
};

export type WaitStatusResponse = {
  rank: number | null;
  total: number;
  active: boolean;
  activeToken: string | null;
};

export const waitApi = {
  enter(): Promise<WaitEnterResponse> {
    return http(`${env.waitApiBase}/wait/enter`, { method: 'POST' });
  },
  status(userToken: string): Promise<WaitStatusResponse> {
    return http(`${env.waitApiBase}/wait/status`, { token: userToken });
  },
  leave(userToken: string): Promise<void> {
    return http(`${env.waitApiBase}/wait/leave`, { method: 'POST', token: userToken });
  },
};
