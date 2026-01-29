import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { waitApi } from '../api/waitApi';
import { storage } from '../storage';

export function ReserveStartPage() {
  const nav = useNavigate();
  const [err, setErr] = useState<string | null>(null);

  useEffect(() => {
    let mounted = true;
    async function run() {
      try {
        const enter = await waitApi.enter();
        if (!mounted) return;
        storage.setUserId(enter.userId);
        storage.setUserToken(enter.userToken);

        // If the API says we can enter immediately, skip the wait page.
        if (enter.activeToken) {
          storage.setActiveToken(enter.activeToken);
          nav('/reservation', { replace: true });
          return;
        }

        nav('/wait', { replace: true });
      } catch (e) {
        if (!mounted) return;
        setErr(e instanceof Error ? e.message : '알 수 없는 오류');
      }
    }
    run();
    return () => {
      mounted = false;
    };
  }, [nav]);

  return (
    <div className="card">
      <h1 className="h1">예매 시작</h1>
      <p className="muted">입장 가능 여부를 확인 중…</p>
      {err ? <p className="error">{err}</p> : null}
    </div>
  );
}
