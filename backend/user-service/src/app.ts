import express from 'express';
import cors from 'cors';
import bodyParser from 'body-parser';
import dotenv from 'dotenv';
import passport from 'passport';
import mongoose from 'mongoose';
import authRoutes from './routes/auth';
import { configurePassport } from './config/passport';
import { getJwtSecret } from './config/jwt';
import { requestLogger } from './middleware/requestLogger';

// Load environment variables
dotenv.config();
getJwtSecret();

const app = express();
const port = process.env.PORT || 3001;

// MongoDB connection
const MONGODB_URI = process.env.NODE_ENV === 'test'
  ? (process.env.MONGODB_TEST_URI || 'mongodb://localhost:27017/user-service-test')
  : (process.env.MONGODB_URI || 'mongodb://localhost:27017/user-service');

mongoose.connect(MONGODB_URI)
  .then(() => {
    console.log('Connected to MongoDB');
  })
  .catch((error) => {
    console.error('MongoDB connection error:', error);
  });

// Middleware
app.use(cors());
app.use(bodyParser.json());
app.use(requestLogger);
app.use(passport.initialize());

// Configure Passport
configurePassport();

// Routes
app.use('/auth', authRoutes);

// Health check route
app.get('/', (req, res) => {
  res.json({ status: 'ok', message: 'User service is running' });
});

// Start server
if (process.env.NODE_ENV !== 'test') {
  app.listen(port, () => {
    console.log(`User service is running on port ${port}`);
  });
}

export default app;
