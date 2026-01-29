import { useNavigate } from 'react-router-dom';
import { storage } from '../storage';

export function HomePage() {
  const nav = useNavigate();

  return (
    <div className="card">
      <h1 className="h1">KTX 예매</h1>
      <p className="muted">대기열 → 예매(좌석 선점) 데모</p>

      <div className="row">
        <button
          className="btn"
          onClick={() => {
            // "예매하기"는 항상 새 세션으로 시작.
            storage.clearAll();
            nav('/reserve');
          }}
        >
          예매하기
        </button>

        <button
          className="btn secondary"
          onClick={() => {
            nav('/me');
          }}
        >
          나의 예매 확인
        </button>
      </div>

      <p className="note">예매하기 클릭 시 /wait/enter 호출 후 대기 상태를 확인합니다.</p>
    </div>
  );
}
