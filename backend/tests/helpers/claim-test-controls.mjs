import { createHash, timingSafeEqual } from 'node:crypto';

function sameSession(candidate, target) {
  if (typeof candidate !== 'string') return false;
  const digest = value => createHash('sha256').update(value).digest();
  return timingSafeEqual(digest(candidate), digest(target));
}

// Scoped to one bearer session in the disposable emulator backend.
/** @param {import('express').Express} app @param {import('socket.io').Server} io */
export default function installClaimControls(app, io) {
  const namespace = io.of('/dutch');
  const offline = new Set();
  const gates = new Map();
  /** @param {import('socket.io').Socket} socket */
  function tokenOf(socket) {
    const value = socket.handshake.auth?.token;
    if (typeof value === 'string') return value;
    return socket.handshake.headers.authorization?.replace(/^Bearer /, '');
  }
  namespace.use((socket, next) => {
    if (offline.has(tokenOf(socket))) socket.conn.transport.socket.terminate();
    else next();
  });
  app.put('/test/live-claims/:action', (req, res) => {
    const token = req.get('authorization')?.replace(/^Bearer /, '');
    if (!token) { res.sendStatus(400); return; }
    const gate = gates.get(token);
    switch (req.params.action) {
      case 'offline': {
        let dropped = 0;
        offline.add(token);
        const targetSessions = namespace.sockets.values();
        for (const socket of namespace.sockets.values()) {
          if (sameSession(tokenOf(socket), token)) {
            socket.conn.transport.socket.terminate();
            dropped++;
          }
        }
        res.json({ dropped });
        return;
      }
      case 'online': offline.delete(token); break;
      case 'arm': gates.set(token, { status: 0 }); break;
      case 'status': res.json({ pending: Boolean(gate?.release), status: gate?.status }); return;
      case 'release': gate?.release?.(); break;
      case 'clear': gate?.release?.(); gates.delete(token); break;
      default: res.sendStatus(400); return;
    }
    res.json({});
  });
  app.post('/api/split-sessions/:id/claims', (req, res, next) => {
    const gate = gates.get(req.get('authorization')?.replace(/^Bearer /, ''));
    if (!gate || gate.used) { next(); return; }
    gate.used = true;
    res.once('finish', () => { gate.status = res.statusCode; });
    const timer = setTimeout(() => gate.release?.(), 10000);
    gate.release = () => {
      clearTimeout(timer);
      delete gate.release;
      next();
    };
  });
};
