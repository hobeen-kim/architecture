export class HttpError extends Error {
  readonly status: number;
  readonly body: unknown;

  constructor(message: string, status: number, body: unknown) {
    super(message);
    this.status = status;
    this.body = body;
  }
}

type Json = Record<string, unknown> | unknown[];

async function parseJsonSafely(res: Response): Promise<unknown> {
  const contentType = res.headers.get('content-type') ?? '';
  if (!contentType.includes('application/json')) return null;
  try {
    return (await res.json()) as Json;
  } catch {
    return null;
  }
}

export async function http<T>(
  url: string,
  opts: {
    method?: 'GET' | 'POST';
    token?: string;
    body?: unknown;
  } = {},
): Promise<T> {
  const headers: Record<string, string> = {
    ...(opts.token ? { authorization: `Bearer ${opts.token}` } : {}),
  };
  if (opts.body !== undefined) {
    headers['content-type'] = 'application/json';
  }

  const res = await fetch(url, {
    method: opts.method ?? 'GET',
    headers,
    body: opts.body ? JSON.stringify(opts.body) : undefined,
  });

  if (!res.ok) {
    const parsed = await parseJsonSafely(res);
    throw new HttpError(`HTTP ${res.status}`, res.status, parsed);
  }

  const text = await res.text();
  if (!text) return null as T;
  return JSON.parse(text) as T;
}
