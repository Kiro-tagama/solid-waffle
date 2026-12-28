const assert = require('node:assert/strict');
const test = require('node:test');
const jwt = require('jsonwebtoken');

process.env.JWT_SECRET = 'test-secret-for-task-authentication';
const { authMiddleware } = require('../dist/middleware/auth');
const { getJwtSecret } = require('../dist/config/jwt');

function invoke(token) {
    const req = { headers: token === undefined ? {} : { authorization: token } };
    const res = {
        statusCode: 200,
        body: undefined,
        status(code) {
            this.statusCode = code;
            return this;
        },
        json(body) {
            this.body = body;
            return this;
        }
    };
    let nextCalled = false;
    return authMiddleware(req, res, () => {
        nextCalled = true;
    }).then(() => ({ req, res, nextCalled }));
}

test('accepts the user service userId claim and exposes it as req.user.id', async () => {
    const token = jwt.sign({ userId: 'user-123' }, process.env.JWT_SECRET, { algorithm: 'HS256' });
    const result = await invoke(`Bearer ${token}`);

    assert.equal(result.nextCalled, true);
    assert.equal(result.req.user.id, 'user-123');
});

test('accepts legacy id claims for tokens already in circulation', async () => {
    const token = jwt.sign({ id: 'legacy-user-456' }, process.env.JWT_SECRET, { algorithm: 'HS256' });
    const result = await invoke(`Bearer ${token}`);

    assert.equal(result.nextCalled, true);
    assert.equal(result.req.user.id, 'legacy-user-456');
});

test('rejects a token without a usable identity claim', async () => {
    const token = jwt.sign({ email: 'user@example.com' }, process.env.JWT_SECRET, { algorithm: 'HS256' });
    const result = await invoke(`Bearer ${token}`);

    assert.equal(result.nextCalled, false);
    assert.equal(result.res.statusCode, 401);
});

test('rejects a token signed with a different secret', async () => {
    const token = jwt.sign({ userId: 'user-123' }, 'wrong-test-secret', { algorithm: 'HS256' });
    const result = await invoke(`Bearer ${token}`);

    assert.equal(result.nextCalled, false);
    assert.equal(result.res.statusCode, 401);
});

test('rejects a missing or malformed Bearer header', async () => {
    const missing = await invoke(undefined);
    const malformed = await invoke('Basic token-value');

    assert.equal(missing.res.statusCode, 401);
    assert.equal(malformed.res.statusCode, 401);
});

test('requires a configured secret and rejects development secrets in production', () => {
    const originalEnvironment = process.env.NODE_ENV;
    const originalSecret = process.env.JWT_SECRET;

    try {
        process.env.NODE_ENV = 'production';
        delete process.env.JWT_SECRET;
        assert.throws(() => getJwtSecret(), /JWT_SECRET must be configured/);

        process.env.JWT_SECRET = 'development-only-secret-with-enough-length-for-tests';
        assert.throws(() => getJwtSecret(), /production secret/);

        process.env.JWT_SECRET = 'this-is-a-random-production-secret-with-64-characters-123456';
        assert.equal(getJwtSecret(), process.env.JWT_SECRET);
    } finally {
        if (originalEnvironment === undefined) delete process.env.NODE_ENV;
        else process.env.NODE_ENV = originalEnvironment;
        if (originalSecret === undefined) delete process.env.JWT_SECRET;
        else process.env.JWT_SECRET = originalSecret;
    }
});
