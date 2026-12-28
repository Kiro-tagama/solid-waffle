const assert = require('node:assert/strict');
const { after, before, test } = require('node:test');
const jwt = require('jsonwebtoken');

process.env.NODE_ENV = 'test';
process.env.JWT_SECRET = 'task-route-test-secret';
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

test('all task CRUD and action routes are mounted behind authentication', async () => {
    const routes = [
        ['GET', '/api/tasks'],
        ['POST', '/api/tasks'],
        ['GET', '/api/tasks/507f1f77bcf86cd799439011'],
        ['PUT', '/api/tasks/507f1f77bcf86cd799439011'],
        ['DELETE', '/api/tasks/507f1f77bcf86cd799439011'],
        ['PATCH', '/api/tasks/507f1f77bcf86cd799439011/status'],
        ['PATCH', '/api/tasks/507f1f77bcf86cd799439011/assign']
    ];

    for (const [method, path] of routes) {
        const response = await fetch(`${baseUrl}${path}`, { method });
        assert.equal(response.status, 401, `${method} ${path} must hit auth middleware`);
    }
});

test('unknown task route remains a 404', async () => {
    const response = await fetch(`${baseUrl}/api/tasks/507f1f77bcf86cd799439011/unknown`, {
        headers: { Authorization: `Bearer ${jwt.sign({ userId: 'user-1' }, process.env.JWT_SECRET)}` }
    });
    assert.equal(response.status, 404);
});

test('request logs redact secrets and include route status and request ID', async () => {
    const entries = [];
    const originalLog = console.log;
    console.log = (entry) => entries.push(String(entry));
    try {
        const response = await fetch(`${baseUrl}/api/tasks`, {
            method: 'POST',
            headers: { 'content-type': 'application/json', 'x-request-id': 'log-test-1' },
            body: JSON.stringify({ title: 'visible', password: 'do-not-log-this', token: 'also-secret' })
        });
        assert.equal(response.status, 401);
    } finally {
        console.log = originalLog;
    }

    const entry = entries.find((line) => line.includes('"event":"api_http"'));
    assert.ok(entry);
    assert.match(entry, /"requestId":"log-test-1"/);
    assert.match(entry, /"status":401/);
    assert.match(entry, /"title":"visible"/);
    assert.match(entry, /\[REDACTED\]/);
    assert.doesNotMatch(entry, /do-not-log-this|also-secret/);
});
