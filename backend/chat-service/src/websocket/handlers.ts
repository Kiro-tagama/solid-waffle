import { WebSocketServer, RawData } from "ws";
import { ExtendedWebSocket } from ".";
import { Message, MessageProps } from "../models/Message";
import { redis } from "../config/redis";
import { bounded } from "../middleware/requestLogger";

function sendWebSocket(ws: ExtendedWebSocket, payload: unknown): void {
    console.log(JSON.stringify({ event: 'api_websocket_out', timestamp: new Date().toISOString(), payload: bounded(payload) }));
    ws.send(JSON.stringify(payload));
}

export async function handleMessage(
    ws: ExtendedWebSocket,
    wss: WebSocketServer,
    data: RawData
) {
    // const SERVER_INSTANCE_PORT_STRING = process.env.PORT || "unknown_port";
    // const clientId = ws.toString().slice(-6);
    // console.log(`\n[Port ${SERVER_INSTANCE_PORT_STRING}, Client ${clientId}] Raw message: ${data}`);

    try {
        const parsed = JSON.parse(data.toString());
        if (typeof parsed !== 'object' || !parsed.type) {
            sendWebSocket(ws, { type: 'error', message: 'Invalid message format' });
            return;
        }


        switch (parsed.type) {
            case 'chat':
                delete parsed.type;
                ws.currentProject = typeof parsed.projectId === 'string' ? parsed.projectId : undefined;
                await saveChat(parsed);
                await broadcastMessage(wss, parsed);
                console.log("broadcasted");
                break;
            case 'request_history':
                const history = await getChatHistory(parsed.projectId);
                ws.currentProject = typeof parsed.projectId === 'string' ? parsed.projectId : undefined;
                sendWebSocket(ws, { type: "room_history", project: parsed.projectId, messages: history });
                break;
            default:
                sendWebSocket(ws, { type: 'error', message: 'Invalid message type', project: parsed.projectId });
        }
    } catch (err) {
        console.error("Error parsing or handling message:", err);
        sendWebSocket(ws, { type: 'error', message: 'Error parsing message' });
    }
}

async function broadcastMessage(wss: WebSocketServer, message: MessageProps) {
    wss.clients.forEach((client) => {
        const ws = client as ExtendedWebSocket;
        if (ws.readyState === ws.OPEN && ws.currentProject === message.projectId) {
            sendWebSocket(ws, { type: "chat", ...message });
        }
    });
}

async function getChatHistory(projectId: string) {
    const key = `chat:${projectId}`;
    const messages = await redis.lRange(key, 0, -1);

    if (messages.length > 0) {
        console.log("pegou hit do REDIS");
        return messages.map(msg => JSON.parse(msg));
    }

    // Se não estiver no Redis, busca no Mongo
    const history = await Message.find({ projectId }).sort({ timestamp: 1 }).lean();
    return history;
}

async function saveChat(message: MessageProps) {
    const key = `chat:${message.projectId}`;
    // 1. Salva no Redis (ex: como lista de mensagens)
    await redis.rPush(key, JSON.stringify(message));
    await redis.expire(key, 60 * 60 * 24); // opcional: 1 dia de validade

    // 2. Salva no MongoDB (persistência real)
    const saved = await Message.create(message);
    return saved;
}

