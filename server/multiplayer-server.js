/* =====================================================================
   KING CRICKET 3D — Node.js WebSocket Multiplayer Server
   Run: cd server && npm install && npm start
   ===================================================================== */
const { WebSocketServer } = require("ws");

const PORT = process.env.PORT || 8080;
const wss = new WebSocketServer({ port: PORT });

const rooms = new Map(); // code -> { code, clients: [ws, ws], state }
const queue = [];

function makeCode() {
  const chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
  let code = "";
  for (let i = 0; i < 6; i++) code += chars[Math.floor(Math.random() * chars.length)];
  return code;
}

function send(ws, payload) {
  if (ws.readyState === 1) ws.send(JSON.stringify(payload));
}

function broadcast(room, payload) {
  room.clients.forEach((c) => send(c, payload));
}

wss.on("connection", (ws) => {
  ws.roomCode = null;
  ws.playerName = "Player";
  send(ws, { type: "welcome", message: "Connected to KING CRICKET 3D server." });

  ws.on("message", (raw) => {
    let msg;
    try { msg = JSON.parse(raw.toString()); } catch { return; }

    if (msg.type === "create") {
      ws.playerName = String(msg.name || "Player").slice(0, 20);
      const code = makeCode();
      const room = { code, clients: [ws], state: { innings: 1, runs: 0, wickets: 0, balls: 0 } };
      rooms.set(code, room);
      ws.roomCode = code;
      send(ws, { type: "room_created", code });
    } else if (msg.type === "join") {
      ws.playerName = String(msg.name || "Player").slice(0, 20);
      const code = String(msg.code || "").trim().toUpperCase();
      const room = rooms.get(code);
      if (!room || room.clients.length >= 2) {
        send(ws, { type: "error", message: "Room not found or full." });
        return;
      }
      room.clients.push(ws);
      ws.roomCode = code;
      broadcast(room, {
        type: "match_ready",
        code,
        players: room.clients.map((c) => c.playerName)
      });
    } else if (msg.type === "matchmake") {
      ws.playerName = String(msg.name || "Player").slice(0, 20);
      const idx = queue.indexOf(ws);
      if (idx >= 0) queue.splice(idx, 1);
      const opponent = queue.find((c) => c !== ws && c.readyState === 1);
      if (opponent) {
        queue.splice(queue.indexOf(opponent), 1);
        const code = makeCode();
        const room = { code, clients: [opponent, ws], state: { innings: 1, runs: 0, wickets: 0, balls: 0 } };
        rooms.set(code, room);
        opponent.roomCode = code;
        ws.roomCode = code;
        broadcast(room, { type: "match_ready", code, players: [opponent.playerName, ws.playerName] });
      } else {
        queue.push(ws);
        send(ws, { type: "queued", message: "Waiting for an opponent..." });
      }
    } else if (msg.type === "ball_event" && ws.roomCode) {
      const room = rooms.get(ws.roomCode);
      if (!room) return;
      broadcast(room, { type: "ball_event", from: ws.playerName, data: msg.data });
    }
  });

  ws.on("close", () => {
    const qIdx = queue.indexOf(ws);
    if (qIdx >= 0) queue.splice(qIdx, 1);
    if (ws.roomCode && rooms.has(ws.roomCode)) {
      const room = rooms.get(ws.roomCode);
      room.clients = room.clients.filter((c) => c !== ws);
      broadcast(room, { type: "opponent_left", message: `${ws.playerName} left the room.` });
      if (room.clients.length === 0) rooms.delete(ws.roomCode);
    }
  });
});

console.log(`KING CRICKET 3D WebSocket server running on ws://localhost:${PORT}`);
