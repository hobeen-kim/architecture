import { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { reservationApi, type Car, type Seat, type Train } from '../api/reservationApi';
import { HttpError } from '../api/http';
import { storage } from '../storage';
import './reservation.css';

type SeatLetter = 'A' | 'B' | 'C' | 'D';

function parseSeatNo(seatNo: string): { row: number; col: SeatLetter } | null {
  const m = /^(\d+)([A-D])$/.exec(seatNo);
  if (!m) return null;
  return { row: Number(m[1]), col: m[2] as SeatLetter };
}

function seatSortKey(seat: Seat): number {
  const parsed = parseSeatNo(seat.seatNumber);
  if (!parsed) return Number.MAX_SAFE_INTEGER;
  const colOrder: Record<SeatLetter, number> = { A: 1, B: 2, C: 3, D: 4 };
  return parsed.row * 10 + colOrder[parsed.col];
}

export function ReservationPage() {
  const nav = useNavigate();
  const activeToken = storage.getActiveToken();
  const userId = storage.getUserId();

  const [trains, setTrains] = useState<Train[]>([]);
  const [cars, setCars] = useState<Car[]>([]);
  const [seats, setSeats] = useState<Seat[]>([]);

  const [trainId, setTrainId] = useState<number | null>(null);
  const [carId, setCarId] = useState<number | null>(null);

  const [err, setErr] = useState<string | null>(null);
  const [selectedSeatIds, setSelectedSeatIds] = useState<number[]>([]);
  const [submitting, setSubmitting] = useState(false);

  const locked = useMemo(() => !activeToken, [activeToken]);

  useEffect(() => {
    const token = activeToken;
    if (typeof token !== 'string') return;
    const tokenStr = token;
    let mounted = true;
    async function load() {
      try {
        const trainsRes = await reservationApi.trains(tokenStr);
        if (!mounted) return;
        setTrains(trainsRes);
        setTrainId(trainsRes[0]?.trainId ?? null);
      } catch (e) {
        if (!mounted) return;
        setErr(e instanceof Error ? e.message : '알 수 없는 오류');
      }
    }
    load();
    return () => {
      mounted = false;
    };
  }, [activeToken]);

  useEffect(() => {
    const token = activeToken;
    if (typeof token !== 'string') return;
    const tokenStr = token;
    const trainIdNum = trainId;
    if (trainIdNum == null) return;
    const trainIdVal = trainIdNum;
    let mounted = true;

    async function load() {
      try {
        const carsRes = await reservationApi.cars(tokenStr, trainIdVal);
        if (!mounted) return;
        setCars(carsRes);
        setCarId(carsRes[0]?.carId ?? null);
      } catch (e) {
        if (!mounted) return;
        setErr(e instanceof Error ? e.message : '알 수 없는 오류');
      }
    }

    load();
    return () => {
      mounted = false;
    };
  }, [activeToken, trainId]);

  async function refreshSeats(nextCarId: number) {
    const token = activeToken;
    if (typeof token !== 'string') return;
    try {
      const s = await reservationApi.seats(token, nextCarId);
      setSeats(s);
      setSelectedSeatIds([]);
      setErr(null);
    } catch (e) {
      setErr(e instanceof Error ? e.message : '알 수 없는 오류');
    }
  }

  useEffect(() => {
    if (!activeToken) return;
    if (!carId) return;
    refreshSeats(carId);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [activeToken, carId]);

  function toggleSelect(seat: Seat) {
    if (seat.status === 'HELD') return;
    setSelectedSeatIds((prev) => {
      if (prev.includes(seat.seatId)) return prev.filter((id) => id !== seat.seatId);
      return [...prev, seat.seatId];
    });
  }

  async function confirmReservation() {
    const token = activeToken;
    if (typeof token !== 'string') return;
    if (!carId) return;
    if (selectedSeatIds.length === 0) return;

    setSubmitting(true);
    try {
      setErr(null);

      // Hold selected seats.
      const seatIds = [...selectedSeatIds];
      for (const seatId of seatIds) {
        await reservationApi.hold(token, seatId);
      }

      await refreshSeats(carId);
      window.alert('예매가 완료되었습니다. 10분 내로 결제해주세요.');
      nav('/me', { replace: true });
    } catch (e) {
      if (e instanceof HttpError && e.status === 409) {
        setErr('이미 다른 사용자가 선택한 좌석이 포함되어 있습니다. 새로고침 후 다시 선택해주세요.');
      } else if (e instanceof HttpError && e.status === 403) {
        setErr('입장 권한이 만료되었습니다. 홈에서 다시 예매하기를 눌러주세요.');
      } else {
        setErr(e instanceof Error ? e.message : '알 수 없는 오류');
      }
      await refreshSeats(carId);
    } finally {
      setSubmitting(false);
    }
  }

  if (!activeToken) {
    return (
      <div className="card">
        <h1 className="h1">입장 권한이 없습니다</h1>
        <p className="muted">홈에서 예매하기를 눌러 대기열 진입부터 다시 시작하세요.</p>
        <button className="btn" onClick={() => nav('/')}>홈</button>
      </div>
    );
  }

  const selectedSeats = useMemo(() => {
    const byId = new Map(seats.map((s) => [s.seatId, s] as const));
    return selectedSeatIds
      .map((id) => byId.get(id))
      .filter((s): s is Seat => Boolean(s))
      .sort((a, b) => seatSortKey(a) - seatSortKey(b));
  }, [selectedSeatIds, seats]);

  const rows = useMemo(() => {
    const map = new Map<number, Partial<Record<SeatLetter, Seat>>>();
    for (const seat of seats) {
      const parsed = parseSeatNo(seat.seatNumber);
      if (!parsed) continue;
      const row = map.get(parsed.row) ?? {};
      row[parsed.col] = seat;
      map.set(parsed.row, row);
    }
    return [...map.entries()].sort((a, b) => a[0] - b[0]);
  }, [seats]);

  return (
    <div className="grid">
      <section className="card">
        <h1 className="h1">좌석 선택</h1>
        <p className="muted">좌석을 선택한 후, 예매하기 버튼을 누르면 선점(홀드)됩니다.</p>

        <div className="row">
          <label className="field">
            <div className="fieldLabel">기차</div>
            <select
              disabled={locked}
              value={trainId ?? ''}
              onChange={(e) => setTrainId(Number(e.target.value))}
            >
              {trains.map((t) => (
                <option key={t.trainId} value={t.trainId}>
                  {t.name}
                </option>
              ))}
            </select>
          </label>
          <label className="field">
            <div className="fieldLabel">호차</div>
            <select
              disabled={locked}
              value={carId ?? ''}
              onChange={(e) => setCarId(Number(e.target.value))}
            >
              {cars.map((c) => (
                <option key={c.carId} value={c.carId}>
                  {c.carNumber}호차
                </option>
              ))}
            </select>
          </label>
          <button className="btn secondary" disabled={!carId} onClick={() => carId && refreshSeats(carId)}>
            새로고침
          </button>
        </div>

        {err ? <p className="error">{err}</p> : null}
      </section>

      <section className="card">
        <h2 className="h2">좌석</h2>

        <div className="trainShell" aria-label="열차 좌석 배치">
          <div className="trainInner">
            {rows.map(([rowNo, row]) => {
              const a = row.A;
              const b = row.B;
              const c = row.C;
              const d = row.D;

              const cells: Array<{ seat?: Seat; key: string; side?: 'L' | 'R' }> = [
                { seat: a, key: `${rowNo}-A`, side: 'L' },
                { seat: b, key: `${rowNo}-B`, side: 'L' },
                { key: `${rowNo}-aisle` },
                { seat: c, key: `${rowNo}-C`, side: 'R' },
                { seat: d, key: `${rowNo}-D`, side: 'R' },
              ];

              return (
                <div className="trainRow" key={rowNo}>
                  <div className="rowNo">{rowNo}</div>
                  <div className="rowSeats">
                    {cells.map((cell) => {
                      if (!cell.seat) {
                        return <div className="aisle" key={cell.key} />;
                      }

                      const s = cell.seat;
                      const heldByMe = userId && s.holdBy === userId;
                      const isHeld = s.status === 'HELD';
                      const isSelected = selectedSeatIds.includes(s.seatId);
                      const disabled = submitting || (isHeld && !heldByMe);
                      const cls = [
                        'seat',
                        isHeld ? (heldByMe ? 'heldByMe' : 'held') : 'available',
                        isSelected ? 'selected' : '',
                      ]
                        .filter(Boolean)
                        .join(' ');

                      return (
                        <button
                          key={cell.key}
                          className={cls}
                          disabled={disabled}
                          onClick={() => (heldByMe ? null : toggleSelect(s))}
                          title={
                            isHeld
                              ? heldByMe
                                ? '내가 선택한 좌석'
                                : '예매됨'
                              : isSelected
                                ? '선택 해제'
                                : '선택'
                          }
                        >
                          <div className="seatNo">{s.seatNumber}</div>
                          <div className="seatMeta">
                            {isHeld ? (heldByMe ? '내 예매' : '예매됨') : isSelected ? '선택됨' : '선택 가능'}
                          </div>
                        </button>
                      );
                    })}
                  </div>
                </div>
              );
            })}
          </div>
        </div>

        <div className="confirmBar">
          <div>
            <div className="confirmTitle">선택한 좌석</div>
            <div className="confirmValue">
              {selectedSeats.length === 0 ? '없음' : selectedSeats.map((s) => s.seatNumber).join(', ')}
            </div>
          </div>
          <button
            className={`btn ${selectedSeatIds.length === 0 || submitting ? 'disabled' : ''}`}
            onClick={confirmReservation}
          >
            {submitting ? '예매 처리 중…' : '예매하기'}
          </button>
        </div>
      </section>
    </div>
  );
}
