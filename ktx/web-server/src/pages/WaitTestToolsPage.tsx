import { useMemo, useState } from 'react';
import { env } from '../env';
import { HttpError } from '../api/http';

type EnqueueResponse = {
  runId: string;
  createdCount: number;
  queueTotal: number;
};

type SummaryResponse = {
  runId: string;
  totalInQueue: number;
  runTotal: number;
  runWaiting: number;
  runActive: number;
  sample: Array<{ userId: string; rank: number | null; active: boolean }>;
};

export function WaitTestToolsPage() {
  const [secret, setSecret] = useState('dev-secret');
  const [count, setCount] = useState(20);
  const [forceWaitSeconds, setForceWaitSeconds] = useState(300);
  const [heartbeatTtlSeconds, setHeartbeatTtlSeconds] = useState(3600);

  const [runId, setRunId] = useState<string>('');
  const [summary, setSummary] = useState<SummaryResponse | null>(null);
  const [err, setErr] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const base = useMemo(() => env.waitApiBase, []);

  async function enqueue() {
    setBusy(true);
    try {
      setErr(null);
      const res = await fetch(`${base}/wait/test/enqueue`, {
        method: 'POST',
        headers: {
          'content-type': 'application/json',
          'X-KTX-TEST-SECRET': secret,
        },
        body: JSON.stringify({ count, forceWaitSeconds, heartbeatTtlSeconds, returnUserTokens: false }),
      });
      if (!res.ok) throw new HttpError(`HTTP ${res.status}`, res.status, await res.text());
      const json = (await res.json()) as EnqueueResponse;
      setRunId(json.runId);
      setSummary(null);
    } catch (e) {
      setErr(renderErr(e));
    } finally {
      setBusy(false);
    }
  }

  async function refresh() {
    if (!runId) return;
    setBusy(true);
    try {
      setErr(null);
      const res = await fetch(`${base}/wait/test/summary?runId=${encodeURIComponent(runId)}&topK=20`, {
        headers: {
          'X-KTX-TEST-SECRET': secret,
        },
      });
      if (!res.ok) throw new HttpError(`HTTP ${res.status}`, res.status, await res.text());
      const json = (await res.json()) as SummaryResponse;
      setSummary(json);
    } catch (e) {
      setErr(renderErr(e));
    } finally {
      setBusy(false);
    }
  }

  async function cleanup() {
    if (!runId) return;
    setBusy(true);
    try {
      setErr(null);
      const res = await fetch(`${base}/wait/test/cleanup`, {
        method: 'POST',
        headers: {
          'content-type': 'application/json',
          'X-KTX-TEST-SECRET': secret,
        },
        body: JSON.stringify({ runId }),
      });
      if (!res.ok) throw new HttpError(`HTTP ${res.status}`, res.status, await res.text());
      setSummary(null);
      setRunId('');
    } catch (e) {
      setErr(renderErr(e));
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="card">
      <h1 className="h1">대기열 테스트 도구</h1>
      <p className="muted">테스트 모드에서만 동작합니다. (VITE_KTX_TEST_MODE=true)</p>

      <div className="row">
        <label className="field">
          <div className="fieldLabel">X-KTX-TEST-SECRET</div>
          <input value={secret} onChange={(e) => setSecret(e.target.value)} />
        </label>
        <label className="field">
          <div className="fieldLabel">대기자 수 (N)</div>
          <input
            type="number"
            value={count}
            onChange={(e) => setCount(Number(e.target.value))}
            min={1}
            max={50000}
          />
        </label>
        <label className="field">
          <div className="fieldLabel">강제 대기 (초)</div>
          <input
            type="number"
            value={forceWaitSeconds}
            onChange={(e) => setForceWaitSeconds(Number(e.target.value))}
            min={1}
            max={86400}
          />
        </label>
        <label className="field">
          <div className="fieldLabel">하트비트 TTL (초)</div>
          <input
            type="number"
            value={heartbeatTtlSeconds}
            onChange={(e) => setHeartbeatTtlSeconds(Number(e.target.value))}
            min={5}
            max={86400}
          />
        </label>
      </div>

      <div className="row">
        <button className={`btn ${busy ? 'disabled' : ''}`} onClick={enqueue}>
          대기자 추가
        </button>
        <button className={`btn secondary ${!runId || busy ? 'disabled' : ''}`} onClick={refresh}>
          상태 조회
        </button>
        <button className={`btn secondary ${!runId || busy ? 'disabled' : ''}`} onClick={cleanup}>
          정리(삭제)
        </button>
      </div>

      <div className="note">runId: {runId || '-'}</div>
      {err ? <p className="error">{err}</p> : null}

      {summary ? (
        <div className="list">
          <div className="listRow">
            <div>
              <div className="listTitle">요약</div>
              <div className="muted">
                전체 대기열: {summary.totalInQueue} / runTotal: {summary.runTotal} / WAITING:{' '}
                {summary.runWaiting} / ACTIVE: {summary.runActive}
              </div>
            </div>
          </div>
          {summary.sample.map((u) => (
            <div className="listRow" key={u.userId}>
              <div>
                <div className="listTitle">{u.userId}</div>
                <div className="muted">rank: {u.rank ?? '-'} / active: {u.active ? 'YES' : 'NO'}</div>
              </div>
            </div>
          ))}
        </div>
      ) : null}
    </div>
  );
}

function renderErr(e: unknown): string {
  if (e instanceof HttpError) {
    return `${e.message} (status=${e.status})`;
  }
  return e instanceof Error ? e.message : '알 수 없는 오류';
}
