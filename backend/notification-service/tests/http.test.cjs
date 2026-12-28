const assert = require('node:assert/strict');
const { after, before, test } = require('node:test');
const app = require('../dist/app').default;

let server;
let baseUrl;

before(async () => {
    server = app.listen(0, '127.0.0.1');
    await new Promise((resolve) => server.once('listening', resolve));
    baseUrl = `http://127.0.0.1:${server.address().port}`;
});

after(async () => {
    if (server) await new Promise((resolve, reject) => server.close((error) => error ? reject(error) : resolve()));
});

test('notification health route responds', async () => {
    const response = await fetch(`${baseUrl}/`);
    assert.equal(response.status, 200);
    assert.equal(await response.text(), 'Notification Service is running');
});

test('undefined notification routes return 404', async () => {
    const response = await fetch(`${baseUrl}/notifications`);
    assert.equal(response.status, 404);
});
