import http from 'k6/http';
import { sleep } from 'k6';

export const options = {
  vus: 10,
  duration: '10s',
};

export default function () {
  http.get('http://localhost:8081/actuator/health');
  http.get('http://localhost:8082/actuator/health');
  sleep(1);
}
