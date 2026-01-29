import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { reservationApi, type Seat } from '../api/reservationApi';
import { waitApi, type WaitStatusResponse } from '../api/waitApi';
import { storage } from '../storage';

export function MyPage() {
  const activeToken = storage.getActiveToken();
  const userToken = storage.getUserToken();
  const [seats, setSeats] = useState<Seat[]>([]);
  const [err, setErr] = useState<string | null>(null);
  const [busy, setBusy] = useState<number | null>(null);
  const [waitStatus, setWaitStatus] = useState<WaitStatusResponse | null>(null);

  async function load() {
    const token = storage.getActiveToken();
    if (!token) return;
    try {
      const s = await reservationApi.mySeats(token);
      setSeats(s);
      setErr(null);
    } catch (e) {
      setErr(e instanceof Error ? e.message : '알 수 없는 오류');
    }
  }

  useEffect(() => {
    let mounted = true;
    async function bootstrap() {
      // If not active yet but we have a user token, check queue status once.
      if (!storage.getActiveToken() && userToken) {
        try {
          const st = await waitApi.status(userToken);
          if (!mounted) return;
          setWaitStatus(st);
          if (st.active && st.activeToken) {
            storage.setActiveToken(st.activeToken);
          }
        } catch (e) {
          if (!mounted) return;
          setErr(e instanceof Error ? e.message : '알 수 없는 오류');
        }
      }

      await load();
    }

    bootstrap();
    return () => {
      mounted = false;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [activeToken, userToken]);

  async function release(seatId: number) {
    const token = storage.getActiveToken();
    if (!token) return;
    try {
      setBusy(seatId);
      await reservationApi.release(token, seatId);
      await load();
    } catch (e) {
      setErr(e instanceof Error ? e.message : '알 수 없는 오류');
    } finally {
      setBusy(null);
    }
  }

  if (!storage.getActiveToken()) {
    return (
      <div className="card">
        <h1 className="h1">나의 예매 확인</h1>
        {userToken ? (
          <>
            <p className="muted">활성 토큰을 확인할 수 없어 대기 상태를 확인합니다.</p>
            {waitStatus ? (
              <p className="note">
                rank: {waitStatus.rank ?? '-'} / total: {waitStatus.total} / active:{' '}
                {waitStatus.active ? 'YES' : 'NO'}
              </p>
            ) : null}
            <div className="row">
              <Link className="btn secondary" to="/">
                홈
              </Link>
            </div>
          </>
        ) : (
          <>
            <p className="muted">세션이 없습니다. 먼저 예매하기를 눌러 대기열에 진입하세요.</p>
            <Link className="btn" to="/">
              홈
            </Link>
          </>
        )}
      </div>
    );
  }

  return (
    <div className="card">
      <h1 className="h1">내가 선택한 좌석</h1>
      <p className="muted">현재 내가 선택(홀드)한 좌석 목록입니다.</p>
      {err ? <p className="error">{err}</p> : null}

      {seats.length === 0 ? (
        <p className="note">선택한 좌석이 없습니다.</p>
      ) : (
        <div className="list">
          {seats.map((s) => (
            <div className="listRow" key={s.seatId}>
              <div>
                <div className="listTitle">좌석 {s.seatNumber}</div>
                <div className="muted">상태: {s.status}</div>
              </div>
              <button
                className="btn secondary"
                onClick={() => release(s.seatId)}
                disabled={busy !== null}
              >
                {busy === s.seatId ? '해제 중…' : '선택 해제'}
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
