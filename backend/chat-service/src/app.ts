import express from 'express';
import cors from 'cors';
import bodyParser from 'body-parser';
import dotenv from 'dotenv';
import { createServer } from 'http';
import { WebSocketServer, WebSocket } from 'ws';

dotenv.config();

const app = express();
const port: number = Number(process.env.PORT || 3004);

// Configurações básicas do Express
app.use(cors());
app.use(bodyParser.json());

// Rota de teste
app.get('/', (req, res) => {
  res.send('Chat Service is running');
});
app.get('/site-test', (req, res) => {
  res.sendFile(__dirname + '/index.html');
});

// Servidor HTTP para a API
const httpServer = createServer(app);

// Augment WebSocket type to include currentProject for instances
interface ExtendedWebSocket extends WebSocket {
  currentProject?: string;
}

// Servidor WebSocket separado - No generic type needed here for wss itself
const wss = new WebSocketServer({ server: httpServer });
console.log(`WebSocket server is running on port ${port}`);

// Armazenar mensagens por sala
const chatRoomMessages = new Map<string, Message[]>();

type Message = {
  type: string;
  sender: string;
  content: string;
  project: string;
  createdAt: string;
}

wss.on('connection', (wsInstance) => {
  const ws = wsInstance as ExtendedWebSocket; // Assert type for this specific instance

  ws.on('message', (incomingMessageData) => {
    const SERVER_INSTANCE_PORT_STRING = process.env.PORT || "unknown_port";
    console.log(`\n[Port ${SERVER_INSTANCE_PORT_STRING}, Client ${wsInstance.toString().slice(-6)}] Raw message received: ${incomingMessageData}`);

    try {
      const messageString = incomingMessageData.toString();
      const parsedMessage: Message = JSON.parse(messageString);
      console.log(`[Port ${SERVER_INSTANCE_PORT_STRING}, Client ${wsInstance.toString().slice(-6)}] Parsed message:`, parsedMessage);

      if (parsedMessage.type === "chat" && parsedMessage.project && parsedMessage.sender && parsedMessage.content) {
        const previousProject = ws.currentProject;
        ws.currentProject = parsedMessage.project;

        // Store the new message
        if (!chatRoomMessages.has(ws.currentProject)) {
          chatRoomMessages.set(ws.currentProject, []);
        }
        // Avoid duplicating the message in history if it's already being added.
        // This check is more relevant if history could be sent multiple times for the same message.
        const roomMessages = chatRoomMessages.get(ws.currentProject)!;
        if (!roomMessages.find(msg => msg.createdAt === parsedMessage.createdAt && msg.sender === parsedMessage.sender && msg.content === parsedMessage.content)) {
          roomMessages.push(parsedMessage);
        }
        console.log(`[Port ${SERVER_INSTANCE_PORT_STRING}, Project '${ws.currentProject}'] Message from '${parsedMessage.sender}' stored. Room size: ${chatRoomMessages.get(ws.currentProject)!.length}`);

        // REMOVED: Automatic history sending on project change is now handled by client 'request_history'
        // if (previousProject !== ws.currentProject) { ... }

        if (previousProject !== ws.currentProject) {
          console.log(`[Port ${SERVER_INSTANCE_PORT_STRING}, Client ${wsInstance.toString().slice(-6)}] Client project SET/UPDATED to: '${ws.currentProject}' (was: '${previousProject || 'N/A'}').`);
        } else {
          console.log(`[Port ${SERVER_INSTANCE_PORT_STRING}, Client ${wsInstance.toString().slice(-6)}] Client remains in project: '${ws.currentProject}'`);
        }

        console.log(`[Port ${SERVER_INSTANCE_PORT_STRING}, Project '${ws.currentProject}'] Attempting to broadcast NEW message from '${parsedMessage.sender}'`);
        const messageToBroadcast = JSON.stringify(parsedMessage);

        let broadcastCount = 0;
        wss.clients.forEach((clientInstance) => {
          const client = clientInstance as ExtendedWebSocket;
          // console.log(`[Port ${SERVER_INSTANCE_PORT_STRING}, Project '${ws.currentProject}'] Checking client ${clientInstance.toString().slice(-6)} (Project: '${client.currentProject || 'N/A'}') for broadcast.`);
          if (client !== ws && client.readyState === WebSocket.OPEN && client.currentProject === parsedMessage.project) {
            console.log(`[Port ${SERVER_INSTANCE_PORT_STRING}, Project '${ws.currentProject}'] SENDING to client ${clientInstance.toString().slice(-6)} (Project: '${client.currentProject}')`);
            client.send(messageToBroadcast);
            broadcastCount++;
          } else if (client === ws) {
            // console.log(`[Port ${SERVER_INSTANCE_PORT_STRING}, Project '${ws.currentProject}'] NOT sending to self (Client ${clientInstance.toString().slice(-6)})`);
          } else if (client.readyState !== WebSocket.OPEN) {
            // console.log(`[Port ${SERVER_INSTANCE_PORT_STRING}, Project '${ws.currentProject}'] NOT sending to client ${clientInstance.toString().slice(-6)} (Project: '${client.currentProject || 'N/A'}') - Connection not open.`);
          } else if (client.currentProject !== parsedMessage.project) {
            // console.log(`[Port ${SERVER_INSTANCE_PORT_STRING}, Project '${ws.currentProject}'] NOT sending to client ${clientInstance.toString().slice(-6)} (Project: '${client.currentProject || 'N/A'}') - Mismatched project.`);
          }
        });
        console.log(`[Port ${SERVER_INSTANCE_PORT_STRING}, Project '${ws.currentProject}'] Broadcast complete. Message sent to ${broadcastCount} other clients in this project.`);

      } else if (parsedMessage.type === "request_history" && parsedMessage.project) {
        // Handle request for room history
        console.log(`[Port ${SERVER_INSTANCE_PORT_STRING}, Client ${wsInstance.toString().slice(-6)}] Received history request for project: '${parsedMessage.project}'`);
        const history = chatRoomMessages.get(parsedMessage.project) || [];
        if (history.length > 0) {
          ws.send(JSON.stringify({
            type: "room_history",
            project: parsedMessage.project,
            messages: history
          }));
          console.log(`[Port ${SERVER_INSTANCE_PORT_STRING}, Project '${parsedMessage.project}'] Sent ${history.length} historical messages to client ${wsInstance.toString().slice(-6)}.`);
        } else {
          console.log(`[Port ${SERVER_INSTANCE_PORT_STRING}, Project '${parsedMessage.project}'] No history found to send to client ${wsInstance.toString().slice(-6)}.`);
          // Optionally send an empty history acknowledgement
          ws.send(JSON.stringify({
            type: "room_history",
            project: parsedMessage.project,
            messages: []
          }));
        }
      } else {
        console.warn(`[Port ${SERVER_INSTANCE_PORT_STRING}, Client ${wsInstance.toString().slice(-6)}] Received non-chat/malformed message or unknown type:`, parsedMessage);
        ws.send(JSON.stringify({
          type: 'error',
          message: 'Server received non-chat or malformed message.',
          project: ws.currentProject || parsedMessage.project || "unknown"
        }));
      }

    } catch (error) {
      const errorProjectContext = ws.currentProject || "unknown_project_at_error_time";
      console.error(`[Port ${SERVER_INSTANCE_PORT_STRING}, Project ${errorProjectContext}, Client ${wsInstance.toString().slice(-6)}] Error processing message:`, error);
      ws.send(JSON.stringify({
        type: 'error',
        message: 'Server error: Could not process your message.',
        project: errorProjectContext
      }));
    }
  });

  ws.on('close', () => {
    console.log(`[Port ${port}] Client ${wsInstance.toString().slice(-6)} disconnected (was in project: ${ws.currentProject || 'N/A'})`);
  });
});

httpServer.listen(port, '0.0.0.0', () => {
  console.log(`Chat service is running on port ${port}`);
});

httpServer.on('error', (error) => {
  console.error('Server error:', error);
});
