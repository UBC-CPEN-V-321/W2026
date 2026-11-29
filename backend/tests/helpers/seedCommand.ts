import { MongoMemoryServer } from 'mongodb-memory-server';
import * as stores from '../../src/userStore';

const argv = process.argv;
const env = process.env;
const exitCode = process.exitCode;

/**
 * Runs each test against its own in-memory MongoDB with two accounts, "owner" and "guest",
 * and restores the process arguments, environment and exit code afterwards.
 */
export function useSeedCommand(): { uri: string } {
  const database = { uri: '' };
  let mongo: MongoMemoryServer | undefined;
  beforeAll(async () => {
    mongo = await MongoMemoryServer.create();
    database.uri = mongo.getUri('seed-command');
    await stores.connectDatabase(database.uri);
    await stores.mongoUserStore.create({ username: 'owner', displayName: 'Owner' });
    await stores.mongoUserStore.create({ username: 'guest', displayName: 'Guest' });
    await stores.disconnectDatabase();
  }, 120000);
  beforeEach(() => { process.env = { ...env, MONGODB_URI: database.uri }; });
  afterEach(() => {
    process.env = env;
    process.argv = argv;
    process.exitCode = exitCode;
    jest.restoreAllMocks();
  });
  afterAll(async () => { await stores.disconnectDatabase(); await mongo?.stop(); });
  return database;
}

/** Runs the seed:expense-group entry point with [args] and returns the first line it prints. */
export async function runSeed(args: string[], success = false): Promise<string> {
  process.argv = [...argv.slice(0, 2), ...args];
  const output = new Promise<string>(resolve => {
    jest.spyOn(console, 'error').mockImplementationOnce(message => { resolve(String(message)); });
    jest.spyOn(process.stdout, 'write').mockImplementationOnce(message => {
      resolve(String(message).trimEnd());
      return true;
    });
  });
  // On success the message precedes the asynchronous disconnect in finally.
  const disconnected = new Promise<void>(resolve => {
    const disconnect = stores.disconnectDatabase;
    jest.spyOn(stores, 'disconnectDatabase').mockImplementationOnce(async () => {
      await disconnect();
      resolve();
    });
  });
  jest.isolateModules(() => { jest.requireActual<typeof import('../../src/seedExpenseGroup')>('../../src/seedExpenseGroup'); });
  const message = await output;
  if (success) await disconnected;
  jest.restoreAllMocks();
  return message;
}
