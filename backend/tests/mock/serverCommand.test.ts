import { runServerCommand, useServerCommandEnvironment } from '../helpers/serverCommandFixture';
import { createApp } from '../../src/app';
import { connectDatabase } from '../../src/userStore';

useServerCommandEnvironment();

describe('Mocked: server startup and configuration', () => {
  // Input: the real app factory receives a supported or invalid proxy hop count.
  // Expected status code: startup succeeds or throws a configuration error.
  // Expected behavior: accept exactly the documented proxy configuration.
  // Expected output: trust proxy setting 1 or a diagnostic.
  test('validates proxy hop configuration before serving requests', () => {
    const appModule = jest.requireActual<typeof import('../../src/app')>('../../src/app');
    process.env.TRUST_PROXY_HOPS = '1';
    expect(appModule.createApp().get('trust proxy')).toBe(1);
    process.env.TRUST_PROXY_HOPS = '2';
    expect(() => appModule.createApp()).toThrow('TRUST_PROXY_HOPS');
  });

  // Input: the database rejects the initial connection.
  // Expected status code: process exits with 1.
  // Expected behavior: report the reason before listening.
  // Expected output: startup error and the underlying diagnostic.
  test.each([new Error('unavailable'), 'unavailable'])('reports connection failure %#', async error => {
    jest.mocked(connectDatabase).mockRejectedValueOnce(error);
    const log = jest.spyOn(console, 'error').mockImplementation(() => undefined);
    await runServerCommand();
    expect(log).toHaveBeenCalledWith('Failed to start server:', 'unavailable');
    expect(process.exitCode).toBe(1);
    expect(createApp).not.toHaveBeenCalled();
  });

  // Input: empty or explicit port, trimmed host and database URI.
  // Expected status code: configuration loads.
  // Expected behavior: use documented defaults and normalize whitespace.
  // Expected output: resolved port, host and connection string.
  test.each([['', 3000], ['65535', 65535]])('reads PORT=%p', (port, expected) => {
    process.env.PORT = String(port);
    process.env.HOST = ' 127.0.0.1 ';
    process.env.MONGODB_URI = ' mongodb://localhost/test ';
    jest.isolateModules(() => {
      expect(jest.requireActual<typeof import('../../src/config/env')>('../../src/config/env').env).toEqual({
        port: expected, host: '127.0.0.1', mongodbUri: 'mongodb://localhost/test',
      });
    });
  });

  // Input: invalid port or absent database URI.
  // Expected status code: configuration loading throws.
  // Expected behavior: stop before connecting to a database.
  // Expected output: diagnostic identifying the invalid setting.
  test.each(['text', '0', '65536', undefined])('rejects invalid configuration %#', port => {
    if (port === undefined) delete process.env.MONGODB_URI;
    else process.env.PORT = port;
    expect(() => jest.isolateModules(() => { jest.requireActual<typeof import('../../src/config/env')>('../../src/config/env'); }))
      .toThrow(port === undefined ? 'MONGODB_URI is required' : 'Invalid PORT');
  });
});
