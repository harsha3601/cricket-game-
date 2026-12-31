/* =====================================================================
   KING CRICKET 3D — Node.js WebSocket Multiplayer & Spectator Server
   Supports: 1v1, 2v2, Co-op rooms, Matchmaking, and Live Spectator Mode
   Run: cd server && npm install && npm start
   ===================================================================== */
const { WebSocketServer } = require("ws");

const PORT = process.env.PORT || 8080;
const wss = new WebSocketServer({ port: PORT });

const rooms = new Map(); // code -> { code, mode, maxPlayers, clients: [], spectators: [], state }
const queues = { "1v1": [], "2v2": [], "coop": [] };

function makeCode() {
  const chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
  let code = "";
  for (let i = 0; i < 6; i++) code += chars[Math.floor(Math.random() * chars.length)];
  return code;
}

function send(ws, payload) {
  if (ws.readyState === 1) ws.send(JSON.stringify(payload));
}

function broadcastAll(room, payload) {
  [...room.clients, ...room.spectators].forEach((c) => send(c, payload));
}

function capacityFor(mode) {
  if (mode === "2v2") return 4;
  return 2; // 1v1 and coop
}

function listRoomsSummary() {
  return Array.from(rooms.values()).map((r) => ({
    code: r.code,
    mode: r.mode,
    players: r.clients.length,
    maxPlayers: r.maxPlayers,
    spectators: r.spectators.length,
    state: r.state
  }));
}

wss.on("connection", (ws) => {
  ws.roomCode = null;
  ws.isSpectator = false;
  ws.playerName = "Player";
  send(ws, { type: "welcome", message: "Connected to KING CRICKET 3D server.", rooms: listRoomsSummary() });

  ws.on("message", (raw) => {
    let msg;
    try { msg = JSON.parse(raw.toString()); } catch { return; }

    if (msg.type === "list_rooms") {
      send(ws, { type: "room_list", rooms: listRoomsSummary() });
    } else if (msg.type === "create") {
      ws.playerName = String(msg.name || "Player").slice(0, 20);
      const mode = ["1v1", "2v2", "coop"].includes(msg.mode) ? msg.mode : "1v1";
      const code = makeCode();
      const room = {
        code, mode, maxPlayers: capacityFor(mode),
        clients: [ws], spectators: [],
        state: { innings: 1, runs: 0, wickets: 0, balls: 0, lastEvent: "Waiting" }
      };
      rooms.set(code, room);
      ws.roomCode = code;
      ws.isSpectator = false;
      send(ws, { type: "room_created", code, mode, maxPlayers: room.maxPlayers });
    } else if (msg.type === "join") {
      ws.playerName = String(msg.name || "Player").slice(0, 20);
      const code = String(msg.code || "").trim().toUpperCase();
      const room = rooms.get(code);
      if (!room || room.clients.length >= room.maxPlayers) {
        send(ws, { type: "error", message: "Room not found or full." });
        return;
      }
      room.clients.push(ws);
      ws.roomCode = code;
      ws.isSpectator = false;
      broadcastAll(room, {
        type: room.clients.length >= room.maxPlayers ? "match_ready" : "player_joined",
        code, mode: room.mode,
        players: room.clients.map((c) => c.playerName),
        spectators: room.spectators.length
      });
    } else if (msg.type === "spectate") {
      ws.playerName = String(msg.name || "Spectator").slice(0, 20);
      const code = String(msg.code || "").trim().toUpperCase();
      const room = rooms.get(code) || Array.from(rooms.values())[0];
      if (!room) {
        send(ws, { type: "error", message: "No live room available to spectate." });
        return;
      }
      room.spectators.push(ws);
      ws.roomCode = room.code;
      ws.isSpectator = true;
      send(ws, {
        type: "spectate_joined",
        code: room.code, mode: room.mode,
        players: room.clients.map((c) => c.playerName),
        state: room.state
      });
      broadcastAll(room, { type: "spectator_count", count: room.spectators.length });
    } else if (msg.type === "matchmake") {
      ws.playerName = String(msg.name || "Player").slice(0, 20);
      const mode = ["1v1", "2v2", "coop"].includes(msg.mode) ? msg.mode : "1v1";
      const q = queues[mode];
      const existing = q.indexOf(ws);
      if (existing >= 0) q.splice(existing, 1);
      q.push(ws);
      const needed = capacityFor(mode);
      const active = q.filter((c) => c.readyState === 1);
      if (active.length >= needed) {
        const picked = active.slice(0, needed);
        picked.forEach((c) => { const i = q.indexOf(c); if (i >= 0) q.splice(i, 1); });
        const code = makeCode();
        const room = {
          code, mode, maxPlayers: needed,
          clients: picked, spectators: [],
          state: { innings: 1, runs: 0, wickets: 0, balls: 0, lastEvent: "Match Started" }
        };
        rooms.set(code, room);
        picked.forEach((c) => { c.roomCode = code; c.isSpectator = false; });
        broadcastAll(room, {
          type: "match_ready", code, mode,
          players: picked.map((c) => c.playerName),
          spectators: 0
        });
      } else {
        send(ws, { type: "queued", mode, message: `Queued for ${mode} (${active.length}/${needed} players)...` });
      }
    } else if (msg.type === "ball_event" && ws.roomCode && !ws.isSpectator) {
      const room = rooms.get(ws.roomCode);
      if (!room) return;
      if (msg.data && typeof msg.data === "object") {
        room.state = Object.assign({}, room.state, msg.data);
      }
      broadcastAll(room, { type: "ball_event", from: ws.playerName, data: msg.data, state: room.state });
    }
  });

  ws.on("close", () => {
    Object.values(queues).forEach((q) => {
      const qIdx = q.indexOf(ws);
      if (qIdx >= 0) q.splice(qIdx, 1);
    });
    if (ws.roomCode && rooms.has(ws.roomCode)) {
      const room = rooms.get(ws.roomCode);
      if (ws.isSpectator) {
        room.spectators = room.spectators.filter((c) => c !== ws);
        broadcastAll(room, { type: "spectator_count", count: room.spectators.length });
      } else {
        room.clients = room.clients.filter((c) => c !== ws);
        broadcastAll(room, { type: "opponent_left", message: `${ws.playerName} left the room.` });
      }
      if (room.clients.length === 0 && room.spectators.length === 0) rooms.delete(ws.roomCode);
    }
  });
});

console.log(`KING CRICKET 3D WebSocket server running on ws://localhost:${PORT}`);
