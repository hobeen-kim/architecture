export const env = {
  waitApiBase: import.meta.env.VITE_WAIT_API_BASE ?? 'http://localhost:8081',
  reservationApiBase:
    import.meta.env.VITE_RESERVATION_API_BASE ?? 'http://localhost:8082',
};
