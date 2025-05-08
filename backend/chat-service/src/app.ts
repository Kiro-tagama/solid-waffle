import express from 'express';
import cors from 'cors';
import bodyParser from 'body-parser';
import dotenv from 'dotenv';
import { createServer } from 'http';
import { WebSocketServer } from 'ws';

dotenv.config();

const app = express();
const port = process.env.PORT || 3004;

// Configurações básicas do Express
app.use(cors());
app.use(bodyParser.json());

// Rota de teste
app.get('/', (req, res) => {
  res.send('Chat Service is running');
});

// Servidor HTTP para a API
const httpServer = createServer(app);

// Servidor WebSocket separado
const wss = new WebSocketServer({ server: httpServer });
console.log(`WebSocket server is running on port ${port}`);

// Armazenar mensagens por sala
const chatRooms = new Map<string, string[]>();

wss.on('connection', (ws) => {
  console.log('Client connected');

  ws.on('message', (message) => {
    try {
      const data = JSON.parse(message.toString());
      console.log('Received:', data);

      // Se for uma mensagem de chat
      if (data.type === 'chat' && data.room && data.message) {
        // Inicializa a sala se não existir
        if (!chatRooms.has(data.room)) {
          chatRooms.set(data.room, []);
        }

        // Adiciona a mensagem à sala
        const room = chatRooms.get(data.room)!;
        room.push(data.message);

        // Envia a mensagem para todos os clientes na mesma sala
        wss.clients.forEach((client) => {
          if (client !== ws && client.readyState === WebSocket.OPEN) {
            client.send(JSON.stringify({
              type: 'chat',
              room: data.room,
              message: data.message
            }));
          }
        });

        // Confirma o envio para o remetente
        ws.send(JSON.stringify({
          type: 'chat_sent',
          room: data.room,
          message: data.message
        }));
      }

      // Se for uma requisição para pegar mensagens de uma sala
      if (data.type === 'get_messages' && data.room) {
        const messages = chatRooms.get(data.room) || [];
        ws.send(JSON.stringify({
          type: 'messages',
          room: data.room,
          messages: messages
        }));
      }

    } catch (error) {
      console.error('Error processing message:', error);
      ws.send(JSON.stringify({
        type: 'error',
        message: 'Invalid message format'
      }));
    }
  });

  ws.on('close', () => {
    console.log('Client disconnected');
  });
});

httpServer.listen(port, () => {
  console.log(`Chat service is running on port ${port}`);
});

// Log de erro do servidor
httpServer.on('error', (error) => {
  console.error('Server error:', error);
});
