import express from "express";
import cors from "cors";
import bodyParser from "body-parser";
import { createServer } from "http";
import { WebSocketServer } from "ws";
import { startWS } from "./websocket";

import { connectMongo } from "./config/mongo";
import { connectRedis } from "./config/redis";


const port = Number(process.env.PORT || 3004);
const app = express();
app.use(cors());
app.use(bodyParser.json());

app.get("/", (req, res) => {
  res.send("Chat Service is running");
});
app.get('/site-test', (req, res) => {
  res.sendFile(__dirname + '/index.html');
});

export const httpServer = createServer(app);
const wss = new WebSocketServer({ server: httpServer });

wss.on("connection", (wsInstance) => startWS(wsInstance, wss));

(async () => {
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
    process.exit(1); // Encerra o processo se falhar
  }
})();
