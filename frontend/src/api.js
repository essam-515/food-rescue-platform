const API_BASE = '/api';

export async function apiRequest(path, options = {}) {
  const token = localStorage.getItem('token');
  const headers = { ...(options.body instanceof FormData ? {} : { 'Content-Type': 'application/json' }), ...(options.headers || {}) };
  if (token) headers['Authorization'] = `Bearer ${token}`;

  const res = await fetch(`${API_BASE}${path}`, { ...options, headers });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.message || 'Request failed');
  return data;
}

export function subscribeToUpdates(token, onEvent, onConnect) {
  const controller = new AbortController();
  let retry;

  async function connect() {
    try {
      const response = await fetch(`${API_BASE}/stream/events`, {
        headers: { Authorization: `Bearer ${token}`, Accept: 'text/event-stream' },
        signal: controller.signal
      });
      if (response.status === 401 || response.status === 403) return;
      if (!response.ok) throw new Error('Event stream unavailable');
      const reader = response.body.pipeThrough(new TextDecoderStream()).getReader();
      onConnect();
      let buffer = '';
      while (!controller.signal.aborted) {
        const { done, value } = await reader.read();
        if (done) break;
        const frames = (buffer + value).split(/\r?\n\r?\n/);
        buffer = frames.pop();
        for (const frame of frames) {
          const lines = frame.split(/\r?\n/);
          const event = lines.find(line => line.startsWith('event:'));
          const payload = lines.filter(line => line.startsWith('data:'))
            .map(line => line.slice(5)).join('\n');
          if (event && payload) onEvent(event.slice(6).trim(), JSON.parse(payload));
        }
      }
    } catch (error) {
      if (controller.signal.aborted) return;
    }
    if (!controller.signal.aborted) retry = setTimeout(connect, 3000);
  }

  connect();
  return () => {
    controller.abort();
    clearTimeout(retry);
  };
}
