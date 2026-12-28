import express from 'express';
import cors from 'cors';
import bodyParser from 'body-parser';
import dotenv from 'dotenv';
import mongoose from 'mongoose';
import './models/UserReference';
import projectRoutes from './routes/projectRoutes';

dotenv.config();

const app = express();
const port = process.env.PORT || 3002;

app.use(cors());
app.use(bodyParser.json());

app.get('/health', (req, res) => {
  res.json({ service: 'project-service', status: 'ok' });
});

app.use('/', projectRoutes);

const mongoUri = process.env.MONGODB_URI || 'mongodb://mongo:27017/solid-waffle';

mongoose.connect(mongoUri)
  .then(() => {
    app.listen(port, () => {
      console.log(`Project service is running on port ${port}`);
    });
  })
  .catch((error) => {
    console.error('Failed to connect to MongoDB:', error);
    process.exit(1);
  });
