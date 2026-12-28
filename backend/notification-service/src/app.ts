import express from 'express';
import cors from 'cors';
import bodyParser from 'body-parser';
import dotenv from 'dotenv';
import { requestLogger } from './middleware/requestLogger';

dotenv.config();

const app = express();
app.use(cors());
app.use(bodyParser.json());
app.use(requestLogger);

app.get('/', (req, res) => {
  res.send('Notification Service is running');
});

export function startServer(): void {
  const port = process.env.PORT || 3005;
  app.listen(port, () => console.log(`Notification service is running on port ${port}`));
}

if (require.main === module) startServer();

export default app;
