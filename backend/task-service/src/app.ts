import express from 'express';
import mongoose from 'mongoose';
import cors from 'cors';
import dotenv from 'dotenv';
import taskRoutes from './routes/taskRoutes';
import { getJwtSecret } from './config/jwt';
import { requestLogger } from './middleware/requestLogger';

dotenv.config();
getJwtSecret();

const app = express();

// Middleware
app.use(cors());
app.use(express.json());
app.use(requestLogger);

// Rotas
app.use('/api/tasks', taskRoutes);

// Tratamento de erros
app.use((err: Error, _req: express.Request, res: express.Response, _next: express.NextFunction) => {
  console.error(err.stack);
  res.status(500).json({ message: 'Erro interno do servidor' });
});

if (process.env.NODE_ENV !== 'test') {
  const PORT = process.env.PORT || 3002;
  mongoose.connect(process.env.TASK_MONGODB_URI || process.env.MONGODB_URI || 'mongodb://localhost:27017/task-service')
    .then(() => {
      app.listen(PORT, () => console.log(`Task Service rodando na porta ${PORT}`));
    })
    .catch((error) => {
      console.error('Erro ao conectar ao MongoDB:', error);
      process.exitCode = 1;
    });
}

export default app;
