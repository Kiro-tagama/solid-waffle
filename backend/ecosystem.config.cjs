const path = require('node:path');

const services = [
  { name: 'user-service', cwd: path.join(__dirname, 'user-service'), port: 5001 },
  { name: 'project-service', cwd: path.join(__dirname, 'project-service'), port: 5002 },
  { name: 'task-service', cwd: path.join(__dirname, 'task-service'), port: 5003 },
  { name: 'chat-service', cwd: path.join(__dirname, 'chat-service'), port: 5004 },
  { name: 'notification-service', cwd: path.join(__dirname, 'notification-service'), port: 5005 },
];

module.exports = {
  apps: services.map(({ name, cwd, port }) => ({
    name,
    cwd,
    script: path.join(cwd, 'dist', 'app.js'),
    instances: 1,
    exec_mode: 'fork',
    autorestart: true,
    watch: false,
    env: { PORT: String(port) },
  })),
};
