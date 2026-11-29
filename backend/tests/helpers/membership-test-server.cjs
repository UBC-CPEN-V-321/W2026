// Isolated, disposable backend for emulator tests that need the real Node backend:
// GroupMembershipIntegrationTest (default port 3101) and the full-stack E2E tests
// (LEDGER_TEST_PORT=3000, the API_BASE_URL a local debug build uses).
// Run `npm run build` first. Never connects to a development or cloud database.
async function main() {
  const { createServer } = await import('node:http');
  const { randomUUID } = await import('node:crypto');
  const { default: express } = await import('express');
  const { MongoMemoryServer } = await import('mongodb-memory-server');
  const { Server } = await import('socket.io');
  const { createApp } = await import('../../dist/app.js');
  const { connectDatabase, disconnectDatabase, mongoUserStore, mongoSessionStore } = await import('../../dist/userStore.js');
  const { attachSplitSessionLive } = await import('../../dist/splitSessionLive.js');
  const { startSession } = await import('../../dist/session.js');
  const mongo = await MongoMemoryServer.create();
  await connectDatabase(mongo.getUri('membership-device-acceptance'));
  const app = express();
  // Test fixtures exist only in this loopback-only runner with its disposable database.
  // Group acceptance does not exercise registration or require an external inbox.
  app.post('/test/accounts', express.json({ limit: '1kb' }), (req, res, next) => {
    /** @param {unknown} error */
    function forwardError(error) { next(error); }
    createTestAccount(req, res).catch(forwardError);
  });
  async function createTestAccount(req, res) {
    const displayName = req.body?.displayName;
    if (typeof displayName !== 'string' || !['Live owner', 'First joiner', 'Second joiner'].includes(displayName)) {
      res.status(400).end(); return;
    }
    const user = await mongoUserStore.create({ email: `membership-${randomUUID()}@example.com`, displayName });
    res.status(201).json(await startSession(mongoSessionStore, user));
  }
  // Interrupt only the selected group's share writes in the disposable UC-03 test.
  const disconnectedGroups = new Set();
  app.put('/test/share-connection/:groupId/:state', (req, res) => {
    const { groupId, state } = req.params;
    if (!/^[a-f0-9]{24}$/.test(groupId) || !['online', 'offline'].includes(state)) {
      res.status(400).end(); return;
    }
    if (state === 'offline') disconnectedGroups.add(groupId);
    else disconnectedGroups.delete(groupId);
    res.json({});
  });
  app.post('/api/groups/:groupId/shared-entries', (req, _res, next) => {
    if (disconnectedGroups.has(req.params.groupId)) req.socket.destroy();
    else next();
  });
  // UC-05 disconnects just this test session's creation requests before they reach MongoDB.
  const disconnectedCreators = new Set();
  app.put('/test/group-creation/:state', (req, res) => {
    const session = req.get('authorization');
    if (!session || !['online', 'offline'].includes(req.params.state)) {
      res.status(400).end(); return;
    }
    if (req.params.state === 'offline') disconnectedCreators.add(session);
    else disconnectedCreators.delete(session);
    res.json({});
  });
  app.post('/api/groups', (req, _res, next) => {
    if (disconnectedCreators.has(req.get('authorization'))) req.socket.destroy();
    else next();
  });
  // Scope the simulated exchange outage to the uncached quote selected by the device test.
  const testQuotes = new Map();
  app.put('/test/exchange/:from/:to/:date/:state', (req, res) => {
    const { from, to, date, state } = req.params;
    const key = [from, to, date].join('|');
    if (!['offline', 'online', 'clear'].includes(state)) return res.sendStatus(400);
    if (state === 'clear') testQuotes.delete(key);
    else testQuotes.set(key, state);
    res.json({});
  });
  app.get('/api/ledger/exchange', (req, res, next) => {
    const { from, to, date } = req.query;
    const state = testQuotes.get([from, to, date].join('|'));
    if (state === 'offline') return req.socket.destroy();
    if (state === 'online') return res.json({ rate: '1.25', date, source: 'Device test quote' });
    next();
  });
  const server = createServer(app);
  const io = new Server(server, { transports: ['websocket'], serveClient: false });
  const { default: installClaimControls } = await import('./claim-test-controls.mjs');
  installClaimControls(app, io);
  const { OpenAiDocumentExtractor } = await import('../../dist/ledger/providers.js');
  process.env.OPENAI_API_KEY = 'disposable-device-test';
  const { default: receiptRecognition } = await import('./receipt-recognition.cjs');
  const recognition = receiptRecognition(app);
  app.use(createApp({ documentExtractor: new OpenAiDocumentExtractor(recognition) }));
  const live = attachSplitSessionLive(io, mongoUserStore, mongoSessionStore);
  let stopping = false;
  async function stop() {
    if (stopping) return;
    stopping = true;
    live.close();
    await io.close();
    await disconnectDatabase();
    await mongo.stop();
  }
  const requestStop = () => { stop().catch(reportFailure); };
  process.once('SIGINT', requestStop);
  process.once('SIGTERM', requestStop);
  setTimeout(requestStop, 15 * 60 * 1000).unref();
  const port = Number(process.env.LEDGER_TEST_PORT?.trim() ? process.env.LEDGER_TEST_PORT : 3101);
  if (![3000, 3101].includes(port)) throw new Error('LEDGER_TEST_PORT must be 3000 or 3101.');
  server.listen(port, '127.0.0.1', () => { process.stdout.write(`Isolated test backend ready on 127.0.0.1:${port} (in-memory MongoDB).\n`); });
}

/** @param {unknown} error */
function reportFailure(error) {
  console.error(error instanceof Error ? error.message : 'Test server failed.');
  process.exitCode = 1;
}

main().catch(reportFailure);
