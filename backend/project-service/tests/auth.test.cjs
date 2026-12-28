const test = require('node:test');
const assert = require('node:assert/strict');
const jwt = require('jsonwebtoken');
const express = require('express');
const { authMiddleware } = require('../dist/middleware/auth');

function serverFor(tokenSecret = 'project-test-secret') {
  process.env.JWT_SECRET = tokenSecret;
  const app = express();
  app.get('/', authMiddleware, (req, res) => res.json({ id: req.user.id }));
  const server = app.listen(0);
  return { server, url: `http://127.0.0.1:${server.address().port}` };
}

test('auth rejects absent and invalid bearer tokens', async () => {
  const { server, url } = serverFor();
  try {
    const absent = await fetch(url);
    assert.equal(absent.status, 401);
    const invalid = await fetch(url, { headers: { authorization: 'Bearer wrong' } });
    assert.equal(invalid.status, 401);
  } finally { server.close(); }
});

test('auth accepts HS256 userId and legacy id claims', async () => {
  const secret = 'project-test-secret';
  const { server, url } = serverFor(secret);
  try {
    for (const claims of [{ userId: 'user-1' }, { id: 'user-2' }]) {
      const token = jwt.sign(claims, secret, { algorithm: 'HS256' });
      const response = await fetch(url, { headers: { authorization: `Bearer ${token}` } });
      assert.equal(response.status, 200);
      assert.equal((await response.json()).id, claims.userId ?? claims.id);
    }
  } finally { server.close(); }
});
