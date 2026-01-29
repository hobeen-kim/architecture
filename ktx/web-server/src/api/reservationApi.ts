import { env } from '../env';
import { http } from './http';

export type Train = { trainId: number; name: string };
export type Car = { carId: number; carNumber: number };

export type SeatStatus = 'AVAILABLE' | 'HELD';

export type Seat = {
  seatId: number;
  seatNumber: string;
  status: SeatStatus;
  holdBy: string | null;
  holdUntil: string | null;
};

export const reservationApi = {
  trains(activeToken: string): Promise<Train[]> {
    return http(`${env.reservationApiBase}/reservation/trains`, { token: activeToken });
  },
  cars(activeToken: string, trainId: number): Promise<Car[]> {
    return http(`${env.reservationApiBase}/reservation/trains/${trainId}/cars`, {
      token: activeToken,
    });
  },
  seats(activeToken: string, carId: number): Promise<Seat[]> {
    return http(`${env.reservationApiBase}/reservation/cars/${carId}/seats`, {
      token: activeToken,
    });
  },
  hold(activeToken: string, seatId: number): Promise<Seat> {
    return http(`${env.reservationApiBase}/reservation/seats/${seatId}/hold`, {
      token: activeToken,
      method: 'POST',
    });
  },
  release(activeToken: string, seatId: number): Promise<void> {
    return http(`${env.reservationApiBase}/reservation/seats/${seatId}/release`, {
      token: activeToken,
      method: 'POST',
    });
  },
  mySeats(activeToken: string): Promise<Seat[]> {
    return http(`${env.reservationApiBase}/reservation/me/seats`, { token: activeToken });
  },
};
