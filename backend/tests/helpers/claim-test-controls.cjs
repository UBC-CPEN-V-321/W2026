// Scoped to one bearer session in the disposable emulator backend.
module.exports = function installClaimControls(app, io) {
  const namespace = io.of('/dutch');
  const offline = new Set();
  const gates = new Map();
  const tokenOf = socket => socket.handshake.auth?.token ||
    socket.handshake.headers.authorization?.replace(/^Bearer /, '');
  namespace.use((socket, next) => {
    if (offline.has(tokenOf(socket))) socket.conn.transport.socket.terminate();
    else next();
  });
  app.put('/test/live-claims/:action', (req, res) => {
    const token = req.get('authorization')?.replace(/^Bearer /, '');
    if (!token) return res.sendStatus(400);
    const gate = gates.get(token);
    switch (req.params.action) {
      case 'offline': {
        let dropped = 0;
        offline.add(token);
        for (const socket of namespace.sockets.values()) {
          if (tokenOf(socket) === token) {
            socket.conn.transport.socket.terminate();
            dropped++;
          }
        }
        return res.json({ dropped });
      }
      case 'online': offline.delete(token); break;
      case 'arm': gates.set(token, { status: 0 }); break;
      case 'status': return res.json({ pending: Boolean(gate?.release), status: gate?.status });
      case 'release': gate?.release?.(); break;
      case 'clear': gate?.release?.(); gates.delete(token); break;
      default: return res.sendStatus(400);
    }
    return res.json({});
  });
  app.post('/api/split-sessions/:id/claims', (req, res, next) => {
    const gate = gates.get(req.get('authorization')?.replace(/^Bearer /, ''));
    if (!gate || gate.used) return next();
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
