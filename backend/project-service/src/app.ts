import express from 'express';
import cors from 'cors';
import dotenv from 'dotenv';
import mongoose from 'mongoose';
import projectRoutes from './routes/projectRoutes';
import { getJwtSecret } from './config/jwt';
import { requestLogger } from './middleware/requestLogger';

dotenv.config();

const app = express();
const port = process.env.PORT || 3002;
const mongoUri = process.env.PROJECT_MONGODB_URI || process.env.MONGODB_URI || 'mongodb://localhost:27017/project-service';

app.use(cors());
app.use(express.json());
app.use(requestLogger);
app.get('/health', (_req, res) => {
  res.json({ status: 'ok', service: 'project-service' });
});
app.use('/', projectRoutes);

export async function startServer(): Promise<void> {
  getJwtSecret();
  await mongoose.connect(mongoUri);
  app.listen(port, () => console.log(`Project service is running on port ${port}`));
}

if (require.main === module) {
  startServer().catch((error: unknown) => {
    console.error('Project service failed to start:', error);
    process.exitCode = 1;
  });
}

export default app;
