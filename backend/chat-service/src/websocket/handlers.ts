import { WebSocketServer, RawData } from "ws";
import jwt from "jsonwebtoken";
import { ExtendedWebSocket } from ".";
import { Message, MessageProps } from "../models/Message";
import { redis } from "../config/redis";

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
        console.log("parsed", parsed);

        if (typeof parsed !== 'object' || !parsed.type) {
            ws.send(JSON.stringify({ type: 'error', message: 'Invalid message format' }));
            return;
        }


        switch (parsed.type) {
            case 'chat':
                if (!ws.currentUserId || ws.currentProject !== parsed.projectId) {
                    ws.send(JSON.stringify({ type: 'error', message: 'Not authenticated for this project' }));
                    return;
                }
                parsed.senderId = ws.currentUserId;
                delete parsed.type;
                await saveChat(parsed);
                await broadcastMessage(wss, parsed);
                void notifyOfflineMembers(wss, parsed);
                console.log("broadcasted");
                break;
            case 'request_history':
                if (typeof parsed.projectId !== 'string' || !parsed.projectId) {
                    ws.send(JSON.stringify({ type: 'error', message: 'projectId is required' }));
                    return;
                }
                let userId: string | undefined;
                try {
                    const decoded = jwt.verify(
                        String(parsed.token || ''),
                        process.env.JWT_SECRET || 'your-secret-key'
                    ) as { userId?: string; id?: string };
                    userId = decoded.userId || decoded.id;
                } catch {
                    ws.send(JSON.stringify({ type: 'error', message: 'Authentication required' }));
                    return;
                }
                if (!userId) {
                    ws.send(JSON.stringify({ type: 'error', message: 'Authentication required' }));
                    return;
                }
                // Track the authenticated user and room for live delivery and notification filtering.
                ws.currentProject = parsed.projectId;
                ws.currentUserId = userId;
                const history = await getChatHistory(parsed.projectId);
                console.log("history", history);
                ws.send(JSON.stringify({ type: "room_history", project: parsed.projectId, messages: history }));
                break;
            default:
                ws.send(JSON.stringify({ type: 'error', message: 'Invalid message type', project: parsed.projectId }));
        }
    } catch (err) {
        console.error("Error parsing or handling message:", err);
        ws.send(JSON.stringify({ type: 'error', message: 'Error parsing message' }));
    }
}

async function notifyOfflineMembers(wss: WebSocketServer, message: MessageProps) {
    const activeUserIds = [...new Set(Array.from(wss.clients)
        .map((client) => client as ExtendedWebSocket)
        .filter((client) => client.readyState === client.OPEN && client.currentProject === message.projectId)
        .map((client) => client.currentUserId)
        .filter((userId): userId is string => Boolean(userId)))];

    try {
        await fetch(`${process.env.NOTIFICATION_SERVICE_URL || 'http://127.0.0.1:5005'}/events/chat-message`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'x-service-key': process.env.JWT_SECRET || 'your-secret-key'
            },
            body: JSON.stringify({
                projectId: message.projectId,
                senderId: message.senderId,
                activeUserIds
            }),
            signal: AbortSignal.timeout(2500)
        });
    } catch (error) {
        console.warn('Could not deliver chat notifications', error);
    }
}

async function broadcastMessage(wss: WebSocketServer, message: MessageProps) {
    wss.clients.forEach((client) => {
        const ws = client as ExtendedWebSocket;
        if (ws.readyState === ws.OPEN && ws.currentProject === message.projectId) {
            ws.send(JSON.stringify({ type: "chat", ...message }));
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
    const history = await Message.find({ projectId }).sort({ createdAt: 1 }).lean();
    return history;
}

async function saveChat(message: MessageProps) {
    const key = `chat:${message.projectId}`;
    console.log("save this: " + message)

    // 1. Salva no Redis (ex: como lista de mensagens)
    await redis.rPush(key, JSON.stringify(message));
    await redis.expire(key, 60 * 60 * 24); // opcional: 1 dia de validade

    // 2. Salva no MongoDB (persistência real)
    const saved = await Message.create(message).then(msg => console.log("saved", msg));
    return saved;
}

