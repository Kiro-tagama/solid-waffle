import express from 'express';
import cors from 'cors';
import bodyParser from 'body-parser';
import dotenv from 'dotenv';

dotenv.config();

const app = express();
const port = process.env.PORT || 3000;

app.use(cors());
app.use(bodyParser.json());

// Exemplo de rota que redireciona para o serviço de Usuários
app.get('/users', (req, res) => {
  res.send('API Gateway - Redirecting to User Service');
});

// Inicia o servidor
app.listen(port, () => {
  console.log(`API Gateway is running on port ${port}`);
});
