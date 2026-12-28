import { WebSocketServer, WebSocket } from "ws";
import { handleMessage } from "./handlers";
import { bounded } from "../middleware/requestLogger";

export interface ExtendedWebSocket extends WebSocket {
    currentProject?: string;
}

export const startWS = (wsInstance: ExtendedWebSocket, wss: WebSocketServer) => {
    const ws = wsInstance as ExtendedWebSocket;
    console.log(JSON.stringify({ event: 'api_websocket_open', timestamp: new Date().toISOString(), route: '/chat/' }));

    ws.on("message", (data) => {
        try {
            let payload: unknown;
            try { payload = JSON.parse(data.toString()); } catch { payload = '[invalid-json]'; }
            console.log(JSON.stringify({ event: 'api_websocket_in', timestamp: new Date().toISOString(), payload: bounded(payload) }));
            handleMessage(ws, wss, data);
        } catch (error) {
            console.error("Error handling message:", error);
            ws.send(JSON.stringify({ type: 'error', message: "Invalid message format." }));
        }
    });

    ws.on("close", () => {
        console.log(JSON.stringify({ event: 'api_websocket_close', timestamp: new Date().toISOString(), projectId: ws.currentProject || null }));
    });
}
