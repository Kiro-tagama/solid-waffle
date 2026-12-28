import express from "express";
import cors from "cors";
import bodyParser from "body-parser";
import { createServer } from "http";
import path from "path";
import { existsSync } from "fs";
import { WebSocketServer } from "ws";
import { startWS } from "./websocket";

import { connectMongo } from "./config/mongo";
import { connectRedis } from "./config/redis";
import { requestLogger } from "./middleware/requestLogger";


const port = Number(process.env.PORT || 3004);
const app = express();
app.use(cors());
app.use(bodyParser.json());
app.use(requestLogger);

app.get("/", (req, res) => {
  res.send("Chat Service is running");
});
app.get('/site-test', (req, res) => {
  const builtPage = path.join(__dirname, 'index.html');
  const sourcePage = path.join(__dirname, '..', 'src', 'index.html');
  res.sendFile(existsSync(builtPage) ? builtPage : sourcePage);
});

export const httpServer = createServer(app);
const wss = new WebSocketServer({ server: httpServer });

wss.on("connection", (wsInstance) => startWS(wsInstance, wss));

export async function startServer(): Promise<void> {
  try {
    await connectMongo();
    await connectRedis();

    httpServer.listen(port, '0.0.0.0', () => {
      console.log(`Chat WS service is running on port ${port}`);
    });

    httpServer.on('error', (error) => {
      console.error('Server error:', error);
    });
  } catch (error) {
    console.error("Failed to start server:", error);
    process.exitCode = 1;
    throw error;
  }
}

if (require.main === module) {
  startServer().catch(() => undefined);
}

export default app;
