import { runServerCommand, useServerCommandEnvironment } from '../helpers/serverCommandFixture';
import { required } from '../helpers/required';
import { setImmediate } from 'node:timers/promises';
import { createApp } from '../../src/app';
import { connectDatabase, disconnectDatabase } from '../../src/userStore';
import { Server } from 'socket.io';
import { attachSplitSessionLive } from '../../src/splitSessionLive';

useServerCommandEnvironment();

describe('Mocked: server shutdown', () => {
  // Input: start with valid configuration and signal the running server.
  // Expected status code: unchanged on success or 1 when cleanup fails.
  // Expected behavior: connect, listen, then close live updates, sockets and MongoDB in order.
  // Expected output: listening port and successful exit.
  test.each(['SIGTERM', 'SIGINT'] as const)('shuts down once on %s and reports cleanup errors', async signal => {
    const originalExitCode = process.exitCode;
    const cleanup: string[] = [];
    const listener = {};
    const listen = jest.fn((_port, _host, ready) => { ready(); return listener; });
    jest.mocked(createApp).mockReturnValue({ listen } as unknown as ReturnType<typeof createApp>);
    const close = jest.fn(() => { cleanup.push('sockets'); return Promise.resolve(); });
    jest.mocked(Server).mockReturnValue({ close } as unknown as Server);
    jest.mocked(attachSplitSessionLive).mockReturnValue({ deliverGroupChange: jest.fn(), close: () => { cleanup.push('live'); } });
    const failure = new Error('database disconnect failed');
    jest.mocked(disconnectDatabase).mockImplementationOnce(() => {
      cleanup.push('database');
      return signal === 'SIGINT' ? Promise.reject(failure) : Promise.resolve();
    });
    const errors = jest.spyOn(console, 'error').mockImplementation(() => undefined);
    const log = jest.spyOn(process.stdout, 'write').mockReturnValue(true);
    const handlers = jest.spyOn(process, 'once').mockReturnValue(process);
    await runServerCommand();
    expect(connectDatabase).toHaveBeenCalledWith('mongodb://localhost/test');
    expect(listen).toHaveBeenCalledWith(3000, '0.0.0.0', expect.any(Function));
    expect(log).toHaveBeenCalledWith('Server listening on port 3000\n');
    expect(Server).toHaveBeenCalledWith(listener, { transports: ['websocket'], serveClient: false });
    const handler = required(handlers.mock.calls.find(([event]) => event === signal))[1];
    handler();
    required(handlers.mock.calls.find(([event]) => event === (signal === 'SIGINT' ? 'SIGTERM' : 'SIGINT')))[1]();
    await setImmediate();
    expect(cleanup).toEqual(['live', 'sockets', 'database']);
    if (signal === 'SIGINT') {
      expect(errors).toHaveBeenCalledWith('Failed to shut down server:', failure);
      expect(process.exitCode).toBe(1);
    } else expect(process.exitCode).toBe(originalExitCode);
  });
});
