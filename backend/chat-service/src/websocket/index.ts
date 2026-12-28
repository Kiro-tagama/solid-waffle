import { WebSocketServer, WebSocket } from "ws";
import { handleMessage } from "./handlers";

export interface ExtendedWebSocket extends WebSocket {
    currentProject?: string;
    currentUserId?: string;
}

export const startWS = (wsInstance: ExtendedWebSocket, wss: WebSocketServer) => {
    const ws = wsInstance as ExtendedWebSocket;
    console.log("Client connected");

    ws.on("message", (data) => {
        try {
            handleMessage(ws, wss, data);
        } catch (error) {
            console.error("Error handling message:", error);
            ws.send(JSON.stringify({ error: "Invalid message format." }));
        }
    });

    ws.on("close", () => {
        console.log(`Client disconnected (Project: ${ws.currentProject || "N/A"})`);
    });
}
