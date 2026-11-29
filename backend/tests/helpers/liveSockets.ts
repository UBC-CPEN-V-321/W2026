import { io, type Socket } from 'socket.io-client';
import { harness, type TestAccount, trackClient } from './liveServerFixture';

export interface SubscriptionResult { ok: boolean; groupId?: string; error?: string }

export function clientFor(token?: string): Socket {
  const client = io(`${harness.address}/dutch`, {
    transports: ['websocket'], reconnection: false, forceNew: true, autoConnect: false,
    ...(token ? { auth: { token } } : {}),
  });
  trackClient(client);
  return client;
}

export function nextEvent<T>(client: Socket, event: string): Promise<T> {
  return new Promise<T>((resolve, reject) => {
    const receive = (value: T) => { clearTimeout(timer); resolve(value); };
    const timer = setTimeout(() => {
      client.off(event, receive);
      reject(new Error(`Timed out waiting for ${event}.`));
    }, 3000);
    client.once(event, receive);
  });
}

export function connect(token: string): Promise<Socket> {
  const client = clientFor(token);
  const connected = nextEvent<undefined>(client, 'connect');
  client.connect();
  return connected.then((): Socket => client);
}

export function subscribe(client: Socket, requestedGroup: unknown = harness.groupId): Promise<SubscriptionResult> {
  return new Promise((resolve, reject) => {
    const timer = setTimeout(() => { reject(new Error('Timed out waiting for subscription acknowledgement.')); }, 3000);
    client.emit('subscribe', { groupId: requestedGroup }, (result: SubscriptionResult) => {
      clearTimeout(timer);
      resolve(result);
    });
  });
}

/** Connects a socket for the account and subscribes it to the group; the subscription must succeed. */
export async function subscribed(account: TestAccount, group: string = harness.groupId): Promise<Socket> {
  const connection = connect(account.token);
  const acknowledgement = await subscribe(await connection, group);
  expect(acknowledgement).toEqual({ ok: true, groupId: group });
  return connection;
}

/** Collects every event of this name the socket receives. */
export function collect<T>(client: Socket, event: string): T[] {
  const received: T[] = [];
  client.on(event, (value: T) => received.push(value));
  return received;
}
