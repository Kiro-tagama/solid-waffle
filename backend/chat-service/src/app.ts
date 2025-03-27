import express from 'express';
import cors from 'cors';
import bodyParser from 'body-parser';
import dotenv from 'dotenv';

dotenv.config();

const app = express();
const port = process.env.PORT || 3004;

app.use(cors());
app.use(bodyParser.json());

app.get('/', (req, res) => {
  res.send('Chat Service is running');
});

app.listen(port, () => {
  console.log(`Chat service is running on port ${port}`);
});
