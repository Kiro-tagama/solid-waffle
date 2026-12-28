const path = require('node:path');

const services = [
  { name: 'user-service', cwd: path.join(__dirname, 'user-service') },
  { name: 'project-service', cwd: path.join(__dirname, 'project-service') },
  { name: 'task-service', cwd: path.join(__dirname, 'task-service') },
  { name: 'chat-service', cwd: path.join(__dirname, 'chat-service') },
  { name: 'notification-service', cwd: path.join(__dirname, 'notification-service') },
];

module.exports = {
  apps: services.map(({ name, cwd }) => ({
    name,
    cwd,
    script: path.join(cwd, 'dist', 'app.js'),
    instances: 1,
    exec_mode: 'fork',
    autorestart: true,
    watch: false,
  })),
};