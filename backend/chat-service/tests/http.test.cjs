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

test('chat health route responds', async () => {
    const response = await fetch(`${baseUrl}/`);
    assert.equal(response.status, 200);
    assert.equal(await response.text(), 'Chat Service is running');
});

test('chat test page route serves the bundled page', async () => {
    const response = await fetch(`${baseUrl}/site-test`);
    assert.equal(response.status, 200);
    assert.match(await response.text(), /Chat Room/);
});
