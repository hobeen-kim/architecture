import { Link, Outlet, useLocation } from 'react-router-dom';
import { storage } from '../storage';
import './layout.css';

export function Layout() {
  const location = useLocation();

  return (
    <div className="shell">
      <header className="topbar">
        <div className="brand">
          <div className="brandMark">KTX</div>
          <div className="brandText">
            <div className="brandTitle">예매</div>
            <div className="brandSub">대기 → 좌석 선택</div>
          </div>
        </div>

        <nav className="nav">
          <Link className={location.pathname === '/' ? 'active' : ''} to="/">
            홈
          </Link>
          <Link className={location.pathname.startsWith('/me') ? 'active' : ''} to="/me">
            내 예매
          </Link>
          <Link className={location.pathname.startsWith('/__test') ? 'active' : ''} to="/__test/wait">
            테스트
          </Link>
        </nav>

        <div className="topbarRight">
          <div className="chip">user: {storage.getUserId()?.slice(0, 8) ?? '-'}</div>
        </div>
      </header>

      <main className="content">
        <Outlet />
      </main>

      <footer className="footer">README 4 구현 데모 (결제/MQ 비즈니스 로직 제외)</footer>
    </div>
  );
}
