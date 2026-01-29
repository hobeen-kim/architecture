import { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { waitApi, type WaitStatusResponse } from '../api/waitApi';
import { HttpError } from '../api/http';
import { storage } from '../storage';

export function WaitPage() {
  const nav = useNavigate();
  const userToken = storage.getUserToken();
  const [status, setStatus] = useState<WaitStatusResponse | null>(null);
  const [err, setErr] = useState<string | null>(null);
  const [polling, setPolling] = useState(true);

  const title = useMemo(() => {
    if (!status) return '대기 상태';
    if (status.active) return '입장 완료';
    return '대기 중…';
  }, [status]);

  useEffect(() => {
    if (typeof userToken !== 'string') return;
    if (!polling) return;

    let cancelled = false;
    let timer: number | undefined;

    async function tick() {
      try {
        const token = userToken;
        if (typeof token !== 'string') return;
        const res = await waitApi.status(token);
        if (cancelled) return;
        setStatus(res);
        setErr(null);
        if (res.active && res.activeToken) {
          storage.setActiveToken(res.activeToken);
          nav('/reservation', { replace: true });
          return;
        }
      } catch (e) {
        if (cancelled) return;
        if (e instanceof HttpError && e.status === 401) {
          storage.clearAll();
          setErr('세션이 만료되었습니다. 홈에서 다시 예매하기를 눌러주세요.');
          setPolling(false);
          return;
        }
        setErr(e instanceof Error ? e.message : '알 수 없는 오류');
      } finally {
        if (cancelled) return;
        timer = window.setTimeout(tick, 2000);
      }
    }

    tick();
    return () => {
      cancelled = true;
      if (timer) window.clearTimeout(timer);
    };
  }, [nav, polling, userToken]);

  async function leave() {
    const token = userToken;
    if (typeof token !== 'string') return;
    try {
      await waitApi.leave(token);
    } finally {
      storage.clearAll();
      window.location.assign('/');
    }
  }

  if (!userToken) {
    return (
      <div className="card">
        <h1 className="h1">세션이 없습니다</h1>
        <p className="muted">홈에서 예매하기를 눌러 대기열에 진입하세요.</p>
        <button className="btn" onClick={() => nav('/')}>홈</button>
      </div>
    );
  }

  return (
    <div className="grid">
      <section className="card">
        <h1 className="h1">{title}</h1>
        <p className="muted">
          약 2초마다 상태를 확인합니다. 이 페이지가 열려있는 동안 대기열 유지 신호가 전송됩니다.
        </p>

        <div className="stats">
          <div className="stat">
            <div className="statLabel">내 순번</div>
            <div className="statValue">{status?.rank ?? '-'}</div>
          </div>
          <div className="stat">
            <div className="statLabel">대기 인원</div>
            <div className="statValue">{status?.total ?? '-'}</div>
          </div>
          <div className="stat">
            <div className="statLabel">입장 가능</div>
            <div className="statValue">{status?.active ? '가능' : '대기'}</div>
          </div>
        </div>

        {err ? <p className="error">{err}</p> : null}

        <div className="row">
          <button className="btn" onClick={() => setPolling((v) => !v)}>
            {polling ? '일시정지' : '재개'}
          </button>
          <button className="btn secondary" onClick={leave}>
            대기열 나가기
          </button>
        </div>
      </section>

      <section className="card">
        <h2 className="h2">다음</h2>
        <p className="muted">입장 가능 상태가 되면 자동으로 좌석 선택 화면으로 이동합니다.</p>
        <div className="row">
          <button className="btn secondary" onClick={() => nav('/me')}>내 예매 확인</button>
          <button className="btn secondary" onClick={() => nav('/')}>홈</button>
        </div>
        <p className="note">상태: {status?.active ? '입장 가능' : '대기 중'}</p>
      </section>
    </div>
  );
}
