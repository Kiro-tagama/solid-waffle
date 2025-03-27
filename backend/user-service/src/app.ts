import express from 'express';
import cors from 'cors';
import bodyParser from 'body-parser';
import dotenv from 'dotenv';

// Carregar variáveis de ambiente
dotenv.config();

const app = express();
const port = process.env.PORT || 3001;

// Middleware
app.use(cors());
app.use(bodyParser.json());

// Rota de exemplo
app.get('/', (req, res) => {
  res.send('User Service is running');
});

// Inicia o servidor
app.listen(port, () => {
  console.log(`User service is running on port ${port}`);
});
