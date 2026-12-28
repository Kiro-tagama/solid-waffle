const path = require('node:path');
const userServiceEnvPath = path.join(__dirname, 'user-service', '.env');
const dotenvPath = path.join(__dirname, 'user-service', 'node_modules', 'dotenv');

try {
  require(dotenvPath).config({ path: userServiceEnvPath });
} catch {
  // Service packages may not be installed yet; use the runtime defaults below.
}

const jwtSecret = process.env.JWT_SECRET || 'your-secret-key';

const services = [
  { name: 'user-service', cwd: path.join(__dirname, 'user-service'), port: 5001, mongoUri: 'mongodb://mongo:27017/solid-waffle' },
  { name: 'project-service', cwd: path.join(__dirname, 'project-service'), port: 5002, mongoUri: 'mongodb://mongo:27017/solid-waffle' },
  { name: 'task-service', cwd: path.join(__dirname, 'task-service'), port: 5003, mongoUri: 'mongodb://mongo:27017/solid-waffle' },
  { name: 'chat-service', cwd: path.join(__dirname, 'chat-service'), port: 5004, mongoUri: 'mongodb://mongo:27017/chat', redisUrl: 'redis://redis:6379' },
  { name: 'notification-service', cwd: path.join(__dirname, 'notification-service'), port: 5005, mongoUri: 'mongodb://mongo:27017/solid-waffle' },
];

module.exports = {
  apps: services.map(({ name, cwd, port, mongoUri, redisUrl }) => ({
    name,
    cwd,
    script: path.join(cwd, 'dist', 'app.js'),
    instances: 1,
    exec_mode: 'fork',
    autorestart: true,
    watch: false,
    env: {
      PORT: String(port),
      JWT_SECRET: jwtSecret,
      ...(mongoUri ? { MONGODB_URI: mongoUri, MONGO_URI: mongoUri } : {}),
      ...(redisUrl ? { REDIS_URL: redisUrl } : {}),
    },
  })),
};
