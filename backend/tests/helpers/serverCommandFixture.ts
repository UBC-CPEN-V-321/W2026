import { setImmediate } from 'node:timers/promises';

jest.mock('dotenv/config', () => ({}));
jest.mock('../../src/userStore', () => ({
  connectDatabase: jest.fn(), disconnectDatabase: jest.fn(), mongoUserStore: {}, mongoSessionStore: {},
}));
jest.mock('../../src/app', () => ({ createApp: jest.fn() }));
jest.mock('socket.io', () => ({ Server: jest.fn() }));
jest.mock('../../src/splitSessionLive', () => ({ attachSplitSessionLive: jest.fn() }));

export function useServerCommandEnvironment() {
  const originalEnv = process.env;
  const originalExitCode = process.exitCode;
  beforeEach(() => {
    process.env = { ...originalEnv, MONGODB_URI: 'mongodb://localhost/test' };
    delete process.env.PORT;
    delete process.env.HOST;
  });
  afterEach(() => {
    process.env = originalEnv;
    process.exitCode = originalExitCode;
    jest.restoreAllMocks();
    jest.clearAllMocks();
  });
}

export async function runServerCommand() {
  jest.isolateModules(() => { jest.requireActual<typeof import('../../src/index')>('../../src/index'); });
  await setImmediate();
}
