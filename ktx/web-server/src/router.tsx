import { createBrowserRouter } from 'react-router-dom';
import { Layout } from './components/Layout';
import { HomePage } from './pages/HomePage';
import { MyPage } from './pages/MyPage';
import { ReservationPage } from './pages/ReservationPage';
import { ReserveStartPage } from './pages/ReserveStartPage';
import { WaitPage } from './pages/WaitPage';
import { WaitTestToolsPage } from './pages/WaitTestToolsPage';

const testMode = import.meta.env.VITE_KTX_TEST_MODE === 'true';

export const router = createBrowserRouter([
  {
    element: <Layout />,
    children: [
      { path: '/', element: <HomePage /> },
      { path: '/reserve', element: <ReserveStartPage /> },
      { path: '/wait', element: <WaitPage /> },
      { path: '/reservation', element: <ReservationPage /> },
      { path: '/me', element: <MyPage /> },
      ...(testMode ? [{ path: '/__test/wait', element: <WaitTestToolsPage /> }] : []),
    ],
  },
]);
