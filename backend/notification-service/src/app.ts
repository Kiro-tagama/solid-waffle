import express from 'express';
import cors from 'cors';
import bodyParser from 'body-parser';
import dotenv from 'dotenv';
import mongoose from 'mongoose';
import './models';
import notificationRoutes from './routes';

dotenv.config();

const app = express();
const port = process.env.PORT || 3005;

app.use(cors());
app.use(bodyParser.json());

app.get('/', (req, res) => {
  res.send('Notification Service is running');
});
app.use('/', notificationRoutes);

const mongoUri = process.env.MONGODB_URI || 'mongodb://mongo:27017/solid-waffle';
mongoose.connect(mongoUri).then(() => {
  app.listen(port, () => console.log(`Notification service is running on port ${port}`));
}).catch((error) => {
  console.error('Failed to connect to MongoDB:', error);
  process.exit(1);
});
