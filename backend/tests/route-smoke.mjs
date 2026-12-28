import assert from 'node:assert/strict';
import { randomUUID } from 'node:crypto';

const base = process.env.API_BASE_URL || 'http://localhost:5000';
const tag = randomUUID().replaceAll('-', '').slice(0, 10);
const passed = [];
let ownerToken;
let memberToken;
let projectId;
let taskId;

async function request(method, path, token, body) {
  const response = await fetch(`${base}${path}`, {
    method,
    headers: {
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...(body ? { 'Content-Type': 'application/json' } : {})
    },
    ...(body ? { body: JSON.stringify(body) } : {})
  });
  const text = await response.text();
  let data = text;
  try { data = text ? JSON.parse(text) : null; } catch {}
  return { status: response.status, data };
}

async function check(method, path, token, body, verify, label) {
  const result = await request(method, path, token, body);
  verify(result);
  passed.push(label);
  return result.data;
}

async function waitForMessage(socket, type) {
  return new Promise((resolve, reject) => {
    const timeout = setTimeout(() => reject(new Error(`WebSocket timed out waiting for ${type}`)), 5000);
    const listener = event => {
      const message = JSON.parse(event.data);
      if (message.type === type) {
        clearTimeout(timeout);
        socket.removeEventListener('message', listener);
        resolve(message);
      }
    };
    socket.addEventListener('message', listener);
  });
}

try {
  await check('GET', '/', null, null, r => assert.match(r.data, /Nginx proxy/), 'GET / Nginx health');
  await check('GET', '/user/', null, null, r => assert.equal(r.data.status, 'ok'), 'GET /user/');
  await check('GET', '/project/health', null, null, r => assert.equal(r.data.service, 'project-service'), 'GET /project/health');
  await check('GET', '/chat/', null, null, r => assert.equal(r.data, 'Chat Service is running'), 'GET /chat/');
  await check('GET', '/chat/site-test', null, null, r => assert.match(r.data, /<html|<!doctype/i), 'GET /chat/site-test');
  await check('GET', '/notification/', null, null, r => assert.equal(r.data, 'Notification Service is running'), 'GET /notification/');
  const socket = new WebSocket(base.replace(/^http/, 'ws') + '/chat/');
  await new Promise((resolve, reject) => {
    socket.addEventListener('open', resolve, { once: true });
    socket.addEventListener('error', reject, { once: true });
  });
  const room = `smoke-${tag}`;
  const historyPromise = waitForMessage(socket, 'room_history');
  socket.send(JSON.stringify({ type: 'request_history', projectId: room }));
  const history = await historyPromise;
  assert.equal(history.project, room);
  passed.push('WebSocket /chat/ request_history');
  const chatPromise = waitForMessage(socket, 'chat');
  socket.send(JSON.stringify({ type: 'chat', sender: `Smoke ${tag}`, content: 'chat route verification', projectId: room }));
  const echoed = await chatPromise;
  assert.equal(echoed.content, 'chat route verification');
  passed.push('WebSocket /chat/ chat and broadcast');
  socket.close();
  await check('GET', '/projects', null, null, r => assert.equal(r.status, 401), 'GET /projects requires auth');

  const owner = await check('POST', '/user/auth/register', null, {
    name: `Smoke ${tag} Owner`, email: `smoke-${tag}-owner@example.test`, password: 'SmokeTest!234'
  }, r => assert.equal(r.status, 201), 'POST /user/auth/register owner');
  ownerToken = owner.token;
  const member = await check('POST', '/user/auth/register', null, {
    name: `Smoke ${tag} Member`, email: `smoke-${tag}-member@example.test`, password: 'SmokeTest!234'
  }, r => assert.equal(r.status, 201), 'POST /user/auth/register member');
  memberToken = member.token;
  await check('POST', '/user/auth/login', null, {
    email: `smoke-${tag}-owner@example.test`, password: 'SmokeTest!234'
  }, r => assert.equal(r.status, 200), 'POST /user/auth/login');
  await check('GET', '/user/auth/profile', ownerToken, null, r => assert.equal(r.data.id, owner.user.id), 'GET /user/auth/profile');
  await check('POST', '/user/auth/users', ownerToken, {}, r => assert.ok(r.data.count >= 2), 'POST /user/auth/users');
  await check('POST', '/user/auth/profiles', ownerToken, {}, r => assert.ok(r.data.count >= 2), 'POST /user/auth/profiles');

  const project = await check('POST', '/projects', ownerToken, {
    name: `Smoke project ${tag}`, description: 'route verification'
  }, r => assert.equal(r.status, 201), 'POST /projects');
  projectId = project.id;
  await check('GET', '/projects', ownerToken, null, r => assert.ok(r.data.some(p => p.id === projectId)), 'GET /projects');
  await check('GET', `/project/${projectId}`, ownerToken, null, r => assert.equal(r.data.id, projectId), 'GET /project/:id alias');
  await check('GET', `/projects/${projectId}`, ownerToken, null, r => assert.equal(r.data.id, projectId), 'GET /projects/:id');
  await check('PUT', `/projects/${projectId}`, ownerToken, { name: `Smoke project updated ${tag}` }, r => assert.equal(r.data.name, `Smoke project updated ${tag}`), 'PUT /projects/:id');
  await check('POST', `/projects/${projectId}/members`, ownerToken, { userId: member.user.id }, r => assert.ok(r.data.members.includes(member.user.id)), 'POST /projects/:id/members');
  await check('GET', `/projects/${projectId}`, memberToken, null, r => assert.equal(r.data.id, projectId), 'GET project as member');
  await check('PUT', `/projects/${projectId}`, memberToken, { name: 'forbidden' }, r => assert.equal(r.status, 403), 'PUT /projects/:id rejects non-owner');

  const task = await check('POST', '/task/api/tasks', ownerToken, {
    title: `Smoke task ${tag}`, description: 'route verification', projectId,
    assignedTo: member.user.id, priority: 'medium'
  }, r => assert.equal(r.status, 201), 'POST /task/api/tasks with Project Service lookup');
  taskId = task._id;
  await check('GET', `/task/api/tasks?projectId=${projectId}`, ownerToken, null, r => assert.ok(r.data.some(t => t._id === taskId)), 'GET /task/api/tasks');
  await check('GET', `/task/api/tasks/${taskId}`, memberToken, null, r => assert.equal(r.data._id, taskId), 'GET /task/api/tasks/:id');
  await check('PUT', `/task/api/tasks/${taskId}`, ownerToken, { title: `Smoke task updated ${tag}`, priority: 'high' }, r => assert.equal(r.data.title, `Smoke task updated ${tag}`), 'PUT /task/api/tasks/:id');
  await check('PATCH', `/task/api/tasks/${taskId}/status`, ownerToken, { status: 'done' }, r => assert.equal(r.data.status, 'done'), 'PATCH /task/api/tasks/:id/status');
  await check('PATCH', `/task/api/tasks/${taskId}/assign`, ownerToken, { assignedTo: owner.user.id }, r => assert.equal(r.data.assignedTo, owner.user.id), 'PATCH /task/api/tasks/:id/assign');
  await check('DELETE', `/projects/${projectId}/members`, ownerToken, { userId: member.user.id }, r => assert.ok(!r.data.members.includes(member.user.id)), 'DELETE /projects/:id/members');
  await check('DELETE', `/task/api/tasks/${taskId}`, ownerToken, null, r => assert.equal(r.status, 204), 'DELETE /task/api/tasks/:id');
  taskId = undefined;
  await check('DELETE', `/projects/${projectId}`, ownerToken, null, r => assert.equal(r.status, 204), 'DELETE /projects/:id');
  projectId = undefined;
  console.log(`PASS ${passed.length} HTTP smoke checks\n${passed.map(item => `- ${item}`).join('\n')}`);
} finally {
  if (taskId && ownerToken) await request('DELETE', `/task/api/tasks/${taskId}`, ownerToken).catch(() => {});
  if (projectId && ownerToken) await request('DELETE', `/projects/${projectId}`, ownerToken).catch(() => {});
  for (const token of [ownerToken, memberToken]) {
    if (token) await request('DELETE', '/user/auth/user', token).catch(() => {});
  }
}
