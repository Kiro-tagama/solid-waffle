const path = require('node:path');

const services = [
  {
    name: 'user-service',
    port: 5001,
    env: { MONGODB_URI: 'mongodb://mongo:27017/user-service' },
  },
  { name: 'project-service', port: 5002 },
  {
    name: 'task-service',
    port: 5003,
    env: { MONGODB_URI: 'mongodb://mongo:27017/task-service' },
  },
  {
    name: 'chat-service',
    port: 5004,
    env: {
      MONGO_URI: 'mongodb://mongo:27017/chat',
      REDIS_URL: 'redis://redis:6379',
    },
  },
  { name: 'notification-service', port: 5005 },
];

module.exports = {
  apps: services.map(({ name, port, env = {} }) => ({
    name,
    cwd: path.join(__dirname, name),
    script: path.join(__dirname, name, 'dist', 'app.js'),
    instances: 1,
    exec_mode: 'fork',
    autorestart: true,
    watch: false,
    env: {
      NODE_ENV: 'production',
      PORT: String(port),
      ...env,
    },
  })),
};
