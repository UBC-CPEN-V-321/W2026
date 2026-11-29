import { EventEmitter } from 'node:events';
import https from 'node:https';

/** @param {import('node:test').TestContext} t */
export function mockHttpsRequest(t, onEnd) {
  return t.mock.method(https, 'request', (options, callback) => {
    const request = new EventEmitter();
    request.end = body => {
      queueMicrotask(() => { onEnd(options, callback, body, request); });
    };
    return request;
  });
}
