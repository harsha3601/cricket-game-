/* =====================================================================
   KING CRICKET 3D — Expanded Main Controller
   All 13 Modes, DRS (UltraEdge/Snickometer/Hotspot), Pro Cam,
   Batting Styles, Pink-Ball Test, Field Radar, Auction & Cloud Backup
   ===================================================================== */
(() => {
  "use strict";

  const D = window.KC_DATA;
  const A = window.KC_AUDIO;
  const E = window.KC_3D;

  // ---------------------------------------------------------
  // STATE & PERSISTENCE
  // ---------------------------------------------------------
  const store = D.loadStore();
  let screen = "login";
  let isSignup = false;
  let remappingKey = null;

  const matchCfg = {
    mode: "quick",          // quick | practice | challenge | local2p | tournament | worldcup | league | test | odi | t20 | spectate
    challengeId: null,
    userTeamId: "ipl_rcb",
    oppTeamId: "ipl_mi",
    teamCategory: "ipl",
    teamSearch: "",
    customTeamName: "",
    strikerIdx: 0,
    bowlerIdx: 6,
    captainIdx: 0,
    keeperIdx: 3,
    stadiumId: "royal_crown",
    formatKey: "custom1",
    ballType: "white",      // white | red | pink
    light: "night",         // day | evening | dusk | night
    weather: "clear",
    pitch: "flat",
    fieldingMode: "auto",
    fieldPreset: "balanced",
    customFieldCoords: D.FIELD_PRESETS.balanced.coords.map((c) => [c[0], c[1]]),
    tossWinner: "user",
    userChoice: "bat",
    targetScore: null
  };

  let tournament = null;
  let activeTournFixId = null;

  // Auction draft state
  const aucState = {
    idx: 0,
    bid: 0,
    leader: "Starting Price",
    rivalName: "Mumbai Titans",
    rivals: ["Mumbai Titans", "Chennai Monarchs", "Kolkata Knights", "Royal Panthers", "Delhi Chargers"]
  };

  // Multiplayer UI state
  let ws = null;
  let mpMode = "1v1";
  let spectating = false;

  // Live Match Engine State
  const M = {
    innings: 1,
    role: "bat",
    inningsRuns: [0, 0],
    inningsWkts: [0, 0],
    inningsBalls: [0, 0],
    inningsSixes: [0, 0],
    ballLog: [],
    highlights: [],
    batStats: {},
    bowlStats: {},
    phase: "ready",         // ready | runup | flight | hit | dead
    runupT: 0,
    flightT: 0,
    ballPos: null,
    ballVel: null,
    swing: 0,
    spin: 0,
    bounced: false,
    batAnimT: 0,
    footwork: "front",
    shotPower: "shot",      // defend | shot | loft
    batStyle: "balanced",   // defensive | balanced | radical | brute
    bowlVar: "fast",
    lineVal: 0,
    lengthVal: 65,
    stamina: 100,
    powerHold: false,
    powerLevel: 82,
    powerDir: 1,
    runTapTime: 0,
    crowdExc: 0,
    burstTimer: 0,
    trail: [],
    replayBuf: [],
    replaying: false,
    replayIdx: 0,
    activeFielderIdx: 0,
    radarFielderIdx: 0,
    joyVec: { x: 0, y: 0 },
    paused: false,
    lastShotLabel: "",
    lastDeliveryContact: "clean", // clean | edge | miss | bowled
    lastDeliveryNote: "Clean hit on the middle of the bat.",
    userWon: false,
    over: false,
    keyMove: { x: 0, y: 0 },
    hitTimer: 0
  };

  function esc(str) {
    return String(str ?? "").replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", "\"": "&quot;", "'": "&#39;" }[c]));
  }
  function user() {
    if (!store.activeId) return null;
    return store.users.find((u) => u.id === store.activeId) || null;
  }
  function save() { D.saveStore(store); }

  function allTeams() {
    const u = user();
    return [...D.TEAMS, ...((u && u.customTeams) ? u.customTeams : [])];
  }
  function teamById(id) {
    return allTeams().find((t) => t.id === id) || D.TEAMS[0];
  }
  function activeRoster(teamId) {
    const base = (teamById(teamId).roster || D.TEAMS[0].roster).slice();
    const u = user();
    if (u && teamId === matchCfg.userTeamId && Array.isArray(u.draftedSquad) && u.draftedSquad.length > 0) {
      return [...u.draftedSquad, ...base].slice(0, 15);
    }
    return base;
  }
  function stadiumById(id) { return D.STADIUMS.find((s) => s.id === id) || D.STADIUMS[0]; }
  function formatBalls(b) { return `${Math.floor(b / 6)}.${b % 6}`; }

  function grantRewards(xpGain, coinGain, reason) {
    const u = user();
    if (!u) return;
    u.xp = (u.xp || 0) + xpGain;
    u.coins = (u.coins || 0) + coinGain;
    let leveled = 0;
    while (u.xp >= D.xpReq(u.level)) {
      u.xp -= D.xpReq(u.level);
      u.level += 1;
      leveled += 1;
      u.coins += 10 + Math.min(u.level, 10);
    }
    save();
    renderTopbars();
    if (leveled > 0) {
      A.levelUp();
      document.getElementById("lvlTitle").textContent = `LEVEL UP! LV ${u.level}`;
      document.getElementById("lvlSub").textContent = `New Rank: ${D.rankFor(u.level)} • ${reason} • Bonus coins awarded!`;
      document.getElementById("levelUpModal").classList.add("open");
    }
  }

  // ---------------------------------------------------------
  // NAVIGATION & SHARED TOPBAR
  // ---------------------------------------------------------
  const ALL_SCREENS = [
    "login", "menu", "teams", "players", "stadium", "match-settings",
    "toss", "game", "scorecard", "results", "career", "tournament",
    "multiplayer", "customize", "settings", "challenges", "create-team", "auction"
  ];

  function renderTopbars() {
    const u = user();
    document.querySelectorAll("[data-topbar]").forEach((bar) => {
      if (!u) return;
      bar.innerHTML = `
        <div class="brand-row" data-nav="menu">
          <img src="./assets/icon.png" alt="KING CRICKET 3D" />
          <div>
            <div class="brand-name">KING CRICKET 3D</div>
            <div class="brand-sub">${D.rankFor(u.level)} • LV ${u.level}</div>
          </div>
        </div>
        <div class="top-stats">
          <div class="pill-stat">Player: <strong>${esc(u.name)}</strong></div>
          <div class="pill-stat">🪙 <strong>${u.coins}</strong></div>
          <div class="pill-stat">Best: <strong>${u.bestScore || 0}</strong></div>
          <button type="button" class="btn btn-outline btn-sm" data-nav="menu">Menu</button>
        </div>
      `;
    });
    document.querySelectorAll("[data-topbar] [data-nav]").forEach((el) => {
      el.addEventListener("click", () => go(el.dataset.nav));
    });
  }

  function go(target) {
    A.unlock();
    screen = target;
    ALL_SCREENS.forEach((s) => {
      const el = document.getElementById(`scr-${s}`);
      if (el) el.classList.toggle("hidden", s !== target);
    });
    renderTopbars();
    A.setRainAmbience(target === "game" && matchCfg.weather === "rain");

    if (target === "menu") {
      const u = user();
      document.getElementById("menuWelcome").textContent = `Welcome, ${u ? u.name : "Champion"}!`;
    } else if (target === "teams") renderTeams();
    else if (target === "players") renderPlayersXI();
    else if (target === "stadium") renderStadiums();
    else if (target === "match-settings") renderMatchSettings();
    else if (target === "toss") resetTossUI();
    else if (target === "game") enter3DGame();
    else if (target === "scorecard") renderScorecard();
    else if (target === "career") renderCareer();
    else if (target === "tournament") renderTournament();
    else if (target === "customize") renderCustomisation();
    else if (target === "settings") renderSettings();
    else if (target === "challenges") renderChallenges();
    else if (target === "create-team") renderCreateTeam();
    else if (target === "auction") renderAuction();
  }

  document.addEventListener("click", (e) => {
    const navBtn = e.target.closest("[data-nav]");
    if (navBtn && !navBtn.closest("[data-topbar]")) {
      A.click();
      go(navBtn.dataset.nav);
      return;
    }
    const actBtn = e.target.closest("[data-action]");
    if (actBtn) {
      A.click();
      const act = actBtn.dataset.action;
      spectating = false;
      if (act === "quick-match") {
        matchCfg.mode = "quick"; matchCfg.challengeId = null; matchCfg.targetScore = null;
        matchCfg.formatKey = "custom1"; matchCfg.ballType = "white";
        go("teams");
      } else if (act === "practice") {
        matchCfg.mode = "practice"; matchCfg.challengeId = null; matchCfg.targetScore = null;
        matchCfg.formatKey = "custom5"; matchCfg.ballType = "white"; M.role = "bat";
        go("game");
      } else if (act === "test-cricket") {
        matchCfg.mode = "test"; matchCfg.challengeId = null; matchCfg.targetScore = null;
        matchCfg.formatKey = "test_dn"; matchCfg.ballType = "pink"; matchCfg.light = "dusk";
        matchCfg.teamCategory = "test"; matchCfg.userTeamId = "test_ind"; matchCfg.oppTeamId = "test_aus";
        go("teams");
      } else if (act === "odi-cricket") {
        matchCfg.mode = "odi"; matchCfg.challengeId = null; matchCfg.targetScore = null;
        matchCfg.formatKey = "odi"; matchCfg.ballType = "white"; matchCfg.light = "day";
        matchCfg.teamCategory = "odi"; matchCfg.userTeamId = "odi_ind"; matchCfg.oppTeamId = "odi_aus";
        go("teams");
      } else if (act === "t20-cricket") {
        matchCfg.mode = "t20"; matchCfg.challengeId = null; matchCfg.targetScore = null;
        matchCfg.formatKey = "t20"; matchCfg.ballType = "white"; matchCfg.light = "night";
        matchCfg.teamCategory = "t20i"; matchCfg.userTeamId = "t20_ind"; matchCfg.oppTeamId = "t20_eng";
        go("teams");
      } else if (act === "local-mp") {
        matchCfg.mode = "local2p"; matchCfg.challengeId = null; matchCfg.targetScore = null;
        matchCfg.formatKey = "custom1"; matchCfg.ballType = "white"; matchCfg.userChoice = "bat";
        go("game");
      } else if (act === "spectator") {
        go("multiplayer");
        mpLog("Connect to a WebSocket server and click 'Spectate Live' to watch ongoing matches in 3D.");
      } else if (act === "open-tournament") {
        if (!tournament || tournament.mode !== "tournament") tournament = D.createTournament("t20_ind", "tournament", user()?.customTeams || []);
        go("tournament");
      } else if (act === "open-worldcup") {
        if (!tournament || tournament.mode !== "worldcup") tournament = D.createTournament("odi_ind", "worldcup", user()?.customTeams || []);
        go("tournament");
      } else if (act === "open-league") {
        if (!tournament || tournament.mode !== "league") tournament = D.createTournament("ipl_rcb", "league", user()?.customTeams || []);
        go("tournament");
      }
    }
  });

  // ---------------------------------------------------------
  // 1. LOGIN / SIGNUP / GUEST
  // ---------------------------------------------------------
  const authTabLogin = document.getElementById("authTabLogin");
  const authTabSignup = document.getElementById("authTabSignup");
  const authNameWrap = document.getElementById("authNameWrap");
  const authEmailLbl = document.getElementById("authEmailLbl");
  const authSubmitBtn = document.getElementById("authSubmitBtn");
  const authErr = document.getElementById("authErr");

  function setAuthMode(signup) {
    isSignup = signup;
    authTabLogin.classList.toggle("active", !signup);
    authTabSignup.classList.toggle("active", signup);
    authNameWrap.classList.toggle("hidden", !signup);
    authEmailLbl.textContent = signup ? "Email Address" : "Email or Name";
    authSubmitBtn.textContent = signup ? "Create Account" : "Login & Enter Menu";
    authErr.textContent = "";
  }
  authTabLogin.addEventListener("click", () => setAuthMode(false));
  authTabSignup.addEventListener("click", () => setAuthMode(true));

  document.getElementById("authForm").addEventListener("submit", (e) => {
    e.preventDefault();
    const nm = document.getElementById("authName").value.trim();
    const em = document.getElementById("authEmail").value.trim().toLowerCase();
    const pw = document.getElementById("authPass").value;
    if (isSignup) {
      if (nm.length < 2) { authErr.textContent = "Enter a name (2+ letters)."; return; }
      if (!em.includes("@")) { authErr.textContent = "Enter a valid email."; return; }
      if (pw.length < 4) { authErr.textContent = "Password must be 4+ characters."; return; }
      if (store.users.some((u) => u.email === em)) { authErr.textContent = "Email already registered."; return; }
      const p = D.defaultProfile(nm, false);
      p.email = em;
      p.salt = Math.random().toString(36).slice(2) + Date.now().toString(36);
      p.hash = D.hashPw(pw, p.salt);
      store.users.push(p);
      store.activeId = p.id;
      save();
      A.configure(p.settings.sound, p.settings.commentaryLang);
      go("menu");
    } else {
      const found = store.users.find((u) => u.email === em || u.name.toLowerCase() === em);
      if (!found || D.hashPw(pw, found.salt) !== found.hash) {
        authErr.textContent = "Invalid credentials. Try again or play as Guest.";
        return;
      }
      store.activeId = found.id;
      save();
      A.configure(found.settings.sound, found.settings.commentaryLang);
      go("menu");
    }
  });

  document.getElementById("guestPlayBtn").addEventListener("click", () => {
    let guest = store.users.find((u) => u.isGuest);
    if (!guest) {
      guest = D.defaultProfile("Guest King", true);
      store.users.push(guest);
    }
    store.activeId = guest.id;
    save();
    A.configure(guest.settings.sound, guest.settings.commentaryLang);
    go("menu");
  });

  document.getElementById("logoutBtn").addEventListener("click", () => {
    store.activeId = null;
    save();
    go("login");
  });

  // ---------------------------------------------------------
  // 4, 5, 6, 7. TEAMS, PLAYERS XI, STADIUM, MATCH SETTINGS
  // ---------------------------------------------------------
  function renderTeams() {
    const grid = document.getElementById("teamGrid");
    const oppSel = document.getElementById("oppTeamSelect");
    const searchEl = document.getElementById("teamSearchInput");
    const teams = allTeams();
    const q = (matchCfg.teamSearch || "").trim().toLowerCase();

    document.querySelectorAll("#teamCatChips .chip").forEach((chip) => {
      chip.classList.toggle("active", chip.dataset.tcat === matchCfg.teamCategory);
      chip.onclick = () => {
        matchCfg.teamCategory = chip.dataset.tcat;
        A.click();
        renderTeams();
      };
    });

    const filtered = teams.filter((t) => {
      const cat = t.category || "custom";
      const catMatch = matchCfg.teamCategory === "all" || cat === matchCfg.teamCategory;
      if (!catMatch) return false;
      if (!q) return true;
      const hitTeam = `${t.name} ${t.short} ${t.city}`.toLowerCase().includes(q);
      const hitPlayer = (t.roster || []).some((p) => p.name.toLowerCase().includes(q));
      return hitTeam || hitPlayer;
    });

    const totalPlayers = teams.reduce((sum, t) => sum + (t.roster ? t.roster.length : 0), 0);
    document.getElementById("teamCountLbl").textContent = `${filtered.length} shown • ${teams.length} squads (${totalPlayers} players)`;

    grid.innerHTML = "";
    if (filtered.length === 0) {
      grid.innerHTML = `<div style="color:var(--muted);font-size:0.86rem;grid-column:1/-1;">No matching teams or players found. Try switching league tab or clearing search.</div>`;
    }
    filtered.forEach((t) => {
      const star = (t.roster && t.roster[0]) ? t.roster[0].name : "";
      const c = document.createElement("button");
      c.type = "button";
      c.className = "sel-card" + (t.id === matchCfg.userTeamId ? " active" : "");
      c.innerHTML = `
        <div style="display:flex;align-items:center;gap:10px;">
          <div class="team-badge" style="background:${esc(t.primary)};">${esc(t.badge)}</div>
          <div>
            <strong>${esc(t.name)}</strong>
            <div style="font-size:0.7rem;color:var(--gold);font-weight:800;">${esc((t.category || "CUSTOM").toUpperCase())} • ${esc(t.short)}</div>
            <div style="font-size:0.68rem;color:var(--muted);">★ ${esc(star)}</div>
          </div>
        </div>`;
      c.addEventListener("click", () => {
        matchCfg.userTeamId = t.id;
        matchCfg.strikerIdx = 0;
        matchCfg.bowlerIdx = Math.min(8, (t.roster || []).length - 1);
        if (matchCfg.oppTeamId === t.id) {
          const sameCatOpp = teams.find((x) => x.id !== t.id && (x.category || "custom") === (t.category || "custom"));
          matchCfg.oppTeamId = (sameCatOpp || teams.find((x) => x.id !== t.id)).id;
        }
        A.click();
        renderTeams();
      });
      grid.appendChild(c);
    });

    oppSel.innerHTML = "";
    const oppPool = filtered.length >= 2 ? filtered : teams;
    oppPool.forEach((t) => {
      const opt = document.createElement("option");
      opt.value = t.id;
      opt.textContent = `[${(t.category || "CUSTOM").toUpperCase()}] ${t.badge} ${t.name}`;
      if (t.id === matchCfg.oppTeamId) opt.selected = true;
      oppSel.appendChild(opt);
    });
    oppSel.onchange = () => { matchCfg.oppTeamId = oppSel.value; };

    if (document.activeElement !== searchEl) searchEl.value = matchCfg.teamSearch || "";
    searchEl.oninput = () => { matchCfg.teamSearch = searchEl.value; renderTeams(); };

    const cust = document.getElementById("customTeamName");
    if (document.activeElement !== cust) cust.value = matchCfg.customTeamName;
    cust.oninput = () => { matchCfg.customTeamName = cust.value.trim(); };
  }

  function renderPlayersXI() {
    const t = teamById(matchCfg.userTeamId);
    const roster = activeRoster(matchCfg.userTeamId);
    document.getElementById("xiTeamLabel").textContent = matchCfg.customTeamName || t.name;
    const tbl = document.getElementById("xiTable");
    tbl.innerHTML = `<tr><th>#</th><th>Player</th><th>Role</th><th class="num">PWR</th><th class="num">TIM</th><th class="num">BWL</th><th>Tags</th></tr>`;
    roster.forEach((p, idx) => {
      const tr = document.createElement("tr");
      const isBat = idx === matchCfg.strikerIdx;
      const isBwl = idx === matchCfg.bowlerIdx;
      const isCap = idx === matchCfg.captainIdx;
      const isWk = idx === matchCfg.keeperIdx;
      tr.innerHTML = `
        <td>${esc(p.jerseyNo)}</td>
        <td><strong>${esc(p.name)}</strong>${p.drafted ? ' <span class="badge-test">DRAFT</span>' : ""}</td>
        <td>${esc(p.role)}</td>
        <td class="num">${p.power}</td>
        <td class="num">${p.timing}</td>
        <td class="num">${p.bowling}</td>
        <td style="white-space:nowrap;">
          <button type="button" class="chip ${isBat ? "active" : ""}" data-bat-idx="${idx}" style="min-height:28px;padding:2px 7px;">BAT</button>
          <button type="button" class="chip ${isBwl ? "active" : ""}" data-bwl-idx="${idx}" style="min-height:28px;padding:2px 7px;">BWL</button>
          <button type="button" class="chip ${isCap ? "active" : ""}" data-cap-idx="${idx}" style="min-height:28px;padding:2px 7px;">C</button>
          <button type="button" class="chip ${isWk ? "active" : ""}" data-wk-idx="${idx}" style="min-height:28px;padding:2px 7px;">WK</button>
        </td>`;
      tbl.appendChild(tr);
    });
    tbl.querySelectorAll("[data-bat-idx]").forEach((b) => b.onclick = () => { matchCfg.strikerIdx = Number(b.dataset.batIdx); renderPlayersXI(); });
    tbl.querySelectorAll("[data-bwl-idx]").forEach((b) => b.onclick = () => { matchCfg.bowlerIdx = Number(b.dataset.bwlIdx); renderPlayersXI(); });
    tbl.querySelectorAll("[data-cap-idx]").forEach((b) => b.onclick = () => { matchCfg.captainIdx = Number(b.dataset.capIdx); renderPlayersXI(); });
    tbl.querySelectorAll("[data-wk-idx]").forEach((b) => b.onclick = () => { matchCfg.keeperIdx = Number(b.dataset.wkIdx); renderPlayersXI(); });
  }

  function renderStadiums() {
    const g = document.getElementById("stadiumGrid");
    g.innerHTML = "";
    D.STADIUMS.forEach((s) => {
      const c = document.createElement("button");
      c.type = "button";
      c.className = "sel-card" + (s.id === matchCfg.stadiumId ? " active" : "");
      c.innerHTML = `
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <strong>${s.name}</strong>
          <span style="font-size:0.72rem;color:var(--gold);">${s.capacity}</span>
        </div>
        <div style="font-size:0.74rem;color:var(--cyan);">${s.city} • Boundary ${s.boundary}m • Pitch: ${s.pitchDefault.toUpperCase()}</div>
        <div style="font-size:0.78rem;color:var(--muted);">${s.desc}</div>`;
      c.addEventListener("click", () => {
        matchCfg.stadiumId = s.id;
        matchCfg.pitch = s.pitchDefault;
        A.click();
        renderStadiums();
      });
      g.appendChild(c);
    });
  }

  function renderMatchSettings() {
    const fmt = document.getElementById("fmtChips");
    fmt.innerHTML = "";
    Object.entries(D.FORMATS).forEach(([key, val]) => {
      const b = document.createElement("button");
      b.type = "button";
      b.className = "chip" + (matchCfg.formatKey === key ? " active" : "");
      b.textContent = val.label;
      b.onclick = () => {
        matchCfg.formatKey = key;
        matchCfg.ballType = val.ball || "white";
        if (key === "test_dn") matchCfg.light = "dusk";
        renderMatchSettings();
      };
      fmt.appendChild(b);
    });
    const syncGroup = (sel, attr, prop) => {
      document.querySelectorAll(`${sel} .chip`).forEach((b) => {
        b.classList.toggle("active", b.dataset[attr] === matchCfg[prop]);
        b.onclick = () => { matchCfg[prop] = b.dataset[attr]; renderMatchSettings(); };
      });
    };
    syncGroup("#lightChips", "light", "light");
    syncGroup("#ballTypeChips", "ball", "ballType");
    syncGroup("#weatherChips", "weather", "weather");
    syncGroup("#pitchChips", "pitch", "pitch");
    syncGroup("#fieldModeChips", "fmode", "fieldingMode");
    const u = user();
    document.querySelectorAll("#commChips .chip").forEach((b) => {
      b.classList.toggle("active", b.dataset.lang === (u ? u.settings.commentaryLang : "en"));
      b.onclick = () => {
        if (u) { u.settings.commentaryLang = b.dataset.lang; save(); }
        A.configure(u ? u.settings.sound : true, b.dataset.lang);
        renderMatchSettings();
      };
    });
  }
  document.getElementById("goToTossBtn").addEventListener("click", () => go("toss"));

  // ---------------------------------------------------------
  // 8. INTERACTIVE COIN TOSS
  // ---------------------------------------------------------
  function resetTossUI() {
    document.getElementById("tossHeading").textContent = "Call Heads or Tails";
    document.getElementById("tossResult").textContent = "Winner chooses to Bat or Bowl first in the 3D stadium.";
    document.getElementById("tossCoin").textContent = "KING";
    document.getElementById("tossCoin").classList.remove("spin");
    document.getElementById("tossCallBtns").classList.remove("hidden");
    document.getElementById("tossChoiceBtns").classList.add("hidden");
  }

  document.querySelectorAll("[data-call]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const call = btn.dataset.call;
      const coin = document.getElementById("tossCoin");
      coin.classList.add("spin");
      A.toss();
      document.getElementById("tossCallBtns").classList.add("hidden");
      setTimeout(() => {
        const landed = Math.random() < 0.5 ? "heads" : "tails";
        coin.textContent = landed.toUpperCase();
        const won = landed === call;
        matchCfg.tossWinner = won ? "user" : "opp";
        if (won) {
          document.getElementById("tossHeading").textContent = "YOU WON THE TOSS!";
          document.getElementById("tossResult").textContent = `It landed ${landed.toUpperCase()}. Choose to Bat or Bowl first.`;
          document.getElementById("tossChoiceBtns").classList.remove("hidden");
        } else {
          const oppChoice = Math.random() < 0.5 ? "bat" : "bowl";
          matchCfg.userChoice = oppChoice === "bat" ? "bowl" : "bat";
          document.getElementById("tossHeading").textContent = `OPPONENT WON (${landed.toUpperCase()})`;
          document.getElementById("tossResult").textContent = `They elected to ${oppChoice.toUpperCase()} first. Entering stadium...`;
          setTimeout(() => { M.role = matchCfg.userChoice; go("game"); }, 1250);
        }
      }, 920);
    });
  });

  document.querySelectorAll("[data-choose]").forEach((btn) => {
    btn.addEventListener("click", () => {
      matchCfg.userChoice = btn.dataset.choose;
      M.role = matchCfg.userChoice;
      go("game");
    });
  });

  // ---------------------------------------------------------
  // 9. 3D GAMEPLAY CONTROLLER (PRO CAM, STYLES, PINK BALL, DRS)
  // ---------------------------------------------------------
  const threeCanvas = document.getElementById("threeCanvas");
  const swipeCanvas = document.getElementById("swipeCanvas");
  const swipeCtx = swipeCanvas.getContext("2d");
  const timingNeedle = document.getElementById("timingNeedle");
  const eventBurst = document.getElementById("eventBurst");
  const commText = document.getElementById("commText");

  function enter3DGame() {
    if (!E.init(threeCanvas)) {
      commText.textContent = "Three.js 3D failed to load. Check internet and refresh.";
      return;
    }
    resizeSwipe();
    const u = user();
    const stad = stadiumById(matchCfg.stadiumId);
    E.applyEnvironment(stad, matchCfg.light, matchCfg.weather, matchCfg.pitch, u ? u.settings.graphics : "high");
    E.setBallType(matchCfg.ballType);
    E.setFieldPositions(matchCfg.customFieldCoords);
    A.setRainAmbience(matchCfg.weather === "rain");
    applyLiveKits();
    startNewMatchState();
    syncRoleHud();
    if (!loopStarted) { loopStarted = true; requestAnimationFrame(gameLoop); }
  }

  function resizeSwipe() {
    E.resize();
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    swipeCanvas.width = Math.floor(window.innerWidth * dpr);
    swipeCanvas.height = Math.floor(window.innerHeight * dpr);
    swipeCtx.setTransform(dpr, 0, 0, dpr, 0, 0);
  }
  window.addEventListener("resize", () => { if (screen === "game") resizeSwipe(); });

  function applyLiveKits() {
    const u = user();
    const uTeam = teamById(matchCfg.userTeamId);
    const oTeam = teamById(matchCfg.oppTeamId);
    const batCos = D.COSMETICS.bats.find((b) => b.id === (u?.custom.batId || "classic")) || D.COSMETICS.bats[0];
    const gloveCos = D.COSMETICS.gloves.find((b) => b.id === (u?.custom.gloveId || "white")) || D.COSMETICS.gloves[0];
    const padCos = D.COSMETICS.pads.find((b) => b.id === (u?.custom.padId || "white")) || D.COSMETICS.pads[0];

    const userKit = {
      primary: u?.custom.primary || uTeam.primary,
      secondary: uTeam.secondary,
      helmet: u?.custom.helmet || uTeam.helmet,
      skin: u?.custom.skin || "#d69e72",
      jerseyPattern: u?.custom.jerseyPattern || "solid",
      faceStyle: u?.custom.faceStyle || "classic",
      batColor: batCos.color,
      gripColor: batCos.grip,
      gloveColor: gloveCos.color,
      padColor: padCos.color
    };
    const oppKit = { primary: oTeam.primary, secondary: oTeam.secondary, helmet: oTeam.helmet, skin: "#c98f64" };
    if (M.role === "bat") E.applyKits(userKit, oppKit);
    else E.applyKits(oppKit, userKit);
  }

  function startNewMatchState() {
    M.innings = 1;
    M.inningsRuns = [0, 0];
    M.inningsWkts = [0, 0];
    M.inningsBalls = [0, 0];
    M.inningsSixes = [0, 0];
    M.ballLog = [];
    M.highlights = [];
    M.batStats = {};
    M.bowlStats = {};
    M.stamina = 100;
    M.over = false;
    M.paused = false;
    M.replaying = false;
    M.phase = "ready";
    M.hitTimer = 0;
    M.replayBuf = [];
    M.lastDeliveryContact = "clean";
    M.lastDeliveryNote = "Ready for first delivery.";
    if (matchCfg.mode === "challenge") M.role = matchCfg.userChoice || "bat";
    else M.role = matchCfg.userChoice || "bat";
    E.resetStumps();
    E.resetFielders();
    E.setBallType(matchCfg.ballType);
    applyLiveKits();
    updateHud();
    if (matchCfg.ballType === "pink") postComm("pinkball");
    else postComm("en", `Match begins at ${stadiumById(matchCfg.stadiumId).name}! ${spectating ? "Spectating live feed." : (M.role === "bat" ? "Tap BOWL BALL or press Space." : "Set line & length, then hold POWER / BOWL!")}`, true);
  }

  function postComm(eventKey, fallbackText = null, rawText = false) {
    const u = user();
    const lang = u ? u.settings.commentaryLang : "en";
    const line = rawText ? (fallbackText || "") : (D.pickLine(lang, eventKey) || fallbackText || "");
    if (line) {
      commText.textContent = line;
      if (lang !== "off") A.speak(line);
    }
  }

  function showBurst(txt, color) {
    eventBurst.textContent = txt;
    eventBurst.style.color = color;
    eventBurst.classList.add("show");
    M.burstTimer = 1.25;
  }

  function currentFormat() { return D.FORMATS[matchCfg.formatKey] || D.FORMATS.custom1; }

  function syncRoleHud() {
    document.getElementById("hudRoleBtn").textContent = `Role: ${M.role.toUpperCase()}`;
    document.getElementById("batHud").classList.toggle("hidden", spectating || M.role !== "bat");
    document.getElementById("bowlHud").classList.toggle("hidden", spectating || M.role !== "bowl" || M.phase === "hit");
    document.getElementById("fieldHud").classList.toggle("hidden", spectating || !(M.role === "bowl" && matchCfg.fieldingMode === "manual"));
    document.getElementById("hudSpecBadge").classList.toggle("hidden", !spectating);
    document.getElementById("hudPinkBallBadge").classList.toggle("hidden", matchCfg.ballType !== "pink");
    document.getElementById("hudTestDayBadge").classList.toggle("hidden", currentFormat().kind !== "test");
    if (E.aimRing) E.aimRing.visible = !spectating && M.role === "bowl" && M.phase !== "hit";
    if (E.activeFielderRing) E.activeFielderRing.visible = !spectating && M.role === "bowl" && matchCfg.fieldingMode === "manual";
    applyLiveKits();
  }

  function updateHud() {
    const idx = M.innings - 1;
    const fmt = currentFormat();
    const uTeam = teamById(matchCfg.userTeamId);
    const oTeam = teamById(matchCfg.oppTeamId);
    const batTeamName = M.role === "bat" ? (matchCfg.customTeamName || uTeam.short) : oTeam.short;
    const r = M.inningsRuns[idx], w = M.inningsWkts[idx], b = M.inningsBalls[idx];
    const crr = b > 0 ? ((r * 6) / b).toFixed(2) : "0.00";
    document.getElementById("hudTeamLbl").textContent = `${batTeamName} • INN ${M.innings}`;
    document.getElementById("hudScore").textContent = `${r} / ${w}`;

    if (fmt.kind === "test") {
      const totalOv = Math.floor((M.inningsBalls[0] + M.inningsBalls[1]) / 6);
      const day = Math.min(5, 1 + Math.floor(totalOv / 90));
      const sess = 1 + (Math.floor(totalOv / 30) % 3);
      document.getElementById("hudTestDayBadge").textContent = `DAY ${day} • SESSION ${sess}`;
    }

    let meta = `Ov ${formatBalls(b)} (${matchCfg.mode === "practice" ? "∞" : fmt.overs + ".0"}) • CRR ${crr}`;
    if (matchCfg.mode === "challenge") {
      const ch = D.CHALLENGES.find((x) => x.id === matchCfg.challengeId);
      if (ch && ch.requiredSixes > 0) meta += ` • Sixes ${M.inningsSixes[idx]}/${ch.requiredSixes}`;
      else if (matchCfg.targetScore) meta += ` • Target ${matchCfg.targetScore}`;
    } else if (M.innings === 2) {
      meta += ` • Target ${M.inningsRuns[0] + 1}`;
    }
    document.getElementById("hudMeta").textContent = meta;

    const ballsEl = document.getElementById("hudBalls");
    ballsEl.innerHTML = "";
    M.ballLog.slice(-6).forEach((tok) => {
      const d = document.createElement("span");
      d.className = "b-dot" + (tok === "6" ? " six" : tok === "4" ? " four" : tok === "W" ? " wkt" : "");
      d.textContent = tok;
      ballsEl.appendChild(d);
    });
    document.getElementById("staminaLbl").textContent = `${Math.round(M.stamina)}%`;
    document.getElementById("powerLbl").textContent = `${Math.round(M.powerLevel)}%`;
  }

  function trackStat(batterName, bowlerName, runs, isWkt, isLegal = true) {
    if (!M.batStats[batterName]) M.batStats[batterName] = { runs: 0, balls: 0, fours: 0, sixes: 0, out: false };
    const bs = M.batStats[batterName];
    if (isLegal) bs.balls += 1;
    bs.runs += runs;
    if (runs === 4) bs.fours += 1;
    if (runs === 6) bs.sixes += 1;
    if (isWkt) bs.out = true;

    if (!M.bowlStats[bowlerName]) M.bowlStats[bowlerName] = { balls: 0, runs: 0, wkts: 0 };
    const bw = M.bowlStats[bowlerName];
    if (isLegal) bw.balls += 1;
    bw.runs += runs;
    if (isWkt) bw.wkts += 1;
  }

  function emitMpBall(payload) {
    if (ws && ws.readyState === 1 && !spectating) {
      ws.send(JSON.stringify({ type: "ball_event", data: payload }));
    }
  }

  function startDelivery() {
    if (M.over || M.replaying || spectating) return;
    E.resetStumps();
    E.resetFielders();
    M.phase = "runup";
    M.runupT = 0;
    M.flightT = 0;
    M.hitTimer = 0;
    M.bounced = false;
    M.trail = [];
    M.replayBuf = [];
    E.setTrail([], false);
    if (E.ball) E.ball.visible = false;
    E.bowler.group.position.set(0.45, 0, -E.PITCH_HALF - 5.5);

    const varKey = M.role === "bowl" ? M.bowlVar : Object.keys(D.BOWL_STYLES)[Math.floor(Math.random() * 5)];
    const style = D.BOWL_STYLES[varKey] || D.BOWL_STYLES.fast;
    const pitchInfo = D.PITCH_TYPES[matchCfg.pitch] || D.PITCH_TYPES.flat;
    M.swing = (M.role === "bowl" ? (M.lineVal / 100) * 0.9 : (Math.random() - 0.5) * 1.4) + style.swing * pitchInfo.seam * 0.45;
    M.spin = style.spin * pitchInfo.turn * 0.35;
    M.activeVar = varKey;
    if (M.role === "bowl") M.stamina = Math.max(25, M.stamina - style.staminaCost * 0.4);
    syncRoleHud();
    document.getElementById("batMainBtn").textContent = "SWING!";
  }

  function applyOutcome(runs, isWkt, label, color, commKey) {
    const idx = M.innings - 1;
    const uRoster = activeRoster(matchCfg.userTeamId);
    const oRoster = teamById(matchCfg.oppTeamId).roster;
    const batName = M.role === "bat" ? (uRoster[matchCfg.strikerIdx]?.name || "Striker") : (oRoster[M.inningsWkts[idx] % oRoster.length]?.name || "Opp Bat");
    const bwlName = M.role === "bowl" ? (uRoster[matchCfg.bowlerIdx]?.name || "Bowler") : (oRoster[(6 + (M.inningsBalls[idx] % 4)) % oRoster.length]?.name || "Opp Bowl");

    M.inningsBalls[idx] += 1;
    if (isWkt) {
      M.inningsWkts[idx] += 1;
      M.ballLog.push("W");
      M.highlights.push(`Ov ${formatBalls(M.inningsBalls[idx])}: WICKET! ${batName} dismissed by ${bwlName}.`);
      A.wicket();
      A.crowdRoar();
    } else {
      M.inningsRuns[idx] += runs;
      if (runs === 6) M.inningsSixes[idx] += 1;
      M.ballLog.push(runs === 0 ? "•" : String(runs));
      if (runs >= 4) {
        M.crowdExc = 1.7;
        A.crowdRoar();
        M.highlights.push(`Ov ${formatBalls(M.inningsBalls[idx])}: ${runs === 6 ? "SIX" : "FOUR"}! ${batName} smashes ${bwlName}.`);
      }
      if (runs > 0) A.bat(runs);
      else A.bounce();
    }
    trackStat(batName, bwlName, runs, isWkt);

    const u = user();
    if (u && M.role === "bat") {
      u.runs = (u.runs || 0) + runs;
      u.ballsFaced = (u.ballsFaced || 0) + 1;
      if (runs === 6) u.sixes = (u.sixes || 0) + 1;
      if (runs === 4) u.fours = (u.fours || 0) + 1;
      if (M.inningsRuns[idx] > (u.bestScore || 0)) u.bestScore = M.inningsRuns[idx];
      save();
    } else if (u && M.role === "bowl" && isWkt) {
      u.wickets = (u.wickets || 0) + 1;
      if (M.inningsWkts[idx] > (u.bestBowlWkts || 0)) u.bestBowlWkts = M.inningsWkts[idx];
      save();
    }

    M.lastShotLabel = label;
    showBurst(label, color);
    postComm(commKey);
    updateHud();
    document.getElementById("batMainBtn").textContent = "BOWL BALL";

    emitMpBall({
      innings: M.innings, runs: M.inningsRuns[idx], wickets: M.inningsWkts[idx],
      balls: M.inningsBalls[idx], lastEvent: label
    });

    if (matchCfg.mode !== "practice") checkInningsEnd();
  }

  function resolveBatSwing(dirX = 0, powerMode = M.shotPower) {
    if (M.phase !== "flight") return;
    M.batAnimT = 1.0;

    const u = user();
    const uRoster = activeRoster(matchCfg.userTeamId);
    const p = uRoster[matchCfg.strikerIdx] || { power: 88, timing: 88 };
    const st = D.BATTING_STYLES[M.batStyle] || D.BATTING_STYLES.balanced;
    const attrTim = u ? (u.attributes.timing - 80) * 0.0022 : 0;
    const attrPwr = u ? (u.attributes.power / 82) : 1;

    const diff = M.flightT - 0.86;
    const abs = Math.abs(diff);
    const bonus = (p.timing - 80) * 0.002 + attrTim + st.timingBonus + (M.footwork === "front" && M.lengthVal > 58 ? 0.014 : 0);

    let runs = 0, isOut = false, label = "DOT", color = "#cbd5e1", commKey = "dot";
    let spd = 12, elev = 0.2;
    M.lastDeliveryContact = "clean";
    M.lastDeliveryNote = "Clean sweet-spot contact confirmed on Hotspot!";

    if (powerMode === "defend" || M.batStyle === "defensive") {
      if (abs < 0.28 + bonus) {
        runs = abs < 0.1 ? 1 : 0;
        label = runs ? "+1" : "DEFEND";
        spd = runs ? 10 : 4.5; elev = 0.05;
        commKey = runs ? "run" : "dot";
      } else {
        isOut = abs > 0.35;
        M.lastDeliveryContact = isOut ? "bowled" : "edge";
        M.lastDeliveryNote = isOut ? "Ball beat the outside edge — timber!" : "Thin edge detected on Snickometer & UltraEdge!";
        label = isOut ? "BOWLED!" : "EDGE";
        color = isOut ? "#ef4444" : "#f59e0b";
        commKey = isOut ? "wicket" : "edge";
        if (isOut) E.explodeStumps();
      }
    } else if (powerMode === "loft") {
      if (abs < 0.095 + bonus) {
        runs = 6; label = "SIX!"; color = "#f5c542"; spd = 31 * st.powerMult * attrPwr * (p.power / 90); elev = 0.56; commKey = "six";
      } else if (abs < 0.18 + bonus) {
        runs = 4; label = "FOUR!"; color = "#22c55e"; spd = 25 * st.powerMult; elev = 0.17; commKey = "four";
      } else if (abs < 0.25) {
        runs = 2; label = "+2"; color = "#38bdf8"; spd = 16; elev = 0.28; commKey = "run";
      } else {
        isOut = true; M.lastDeliveryContact = "edge"; M.lastDeliveryNote = "Top edge skied — Hotspot confirms glove/bat contact.";
        label = "CAUGHT!"; color = "#ef4444"; spd = 14; elev = 0.72; commKey = "wicket";
      }
    } else {
      if (abs < 0.078 + bonus) {
        runs = Math.random() < st.sixChance ? 6 : 4;
        label = runs === 6 ? "SIX!" : "FOUR!";
        color = runs === 6 ? "#f5c542" : "#22c55e";
        spd = (runs === 6 ? 30 : 24.5) * st.powerMult * attrPwr;
        elev = runs === 6 ? 0.5 : 0.14;
        commKey = runs === 6 ? "six" : "four";
      } else if (abs < 0.185 + bonus) {
        runs = Math.random() < 0.45 ? 2 : 1; label = `+${runs}`; color = "#38bdf8"; spd = 15; elev = 0.14; commKey = "run";
      } else if (abs < 0.26) {
        runs = 0; label = "DOT"; spd = 7; elev = 0.08; commKey = "dot"; M.lastDeliveryContact = "miss"; M.lastDeliveryNote = "Swing and a miss — flat line on UltraEdge.";
      } else if (abs < 0.315 * st.edgeRisk) {
        runs = 0; label = "EDGE!"; color = "#f59e0b"; spd = 10; elev = 0.25; commKey = "edge"; A.edge();
        M.lastDeliveryContact = "edge"; M.lastDeliveryNote = "Clear outside edge spike on Snickometer & UltraEdge!";
      } else {
        isOut = true; label = "BOWLED!"; color = "#ef4444"; E.explodeStumps(); commKey = "wicket";
        M.lastDeliveryContact = "bowled"; M.lastDeliveryNote = "No bat involved — clear gap between bat and pad.";
      }
    }

    const ang = Math.max(-0.98, Math.min(0.98, dirX * 1.15 + (Math.random() - 0.5) * 0.18));
    M.ballVel = new THREE.Vector3(Math.sin(ang) * spd, Math.sin(elev) * spd * 0.86 + 2.4, -Math.cos(ang) * spd);
    M.phase = isOut && label === "BOWLED!" ? "dead" : "hit";
    applyOutcome(runs, isOut, label, color, commKey);
  }

  function resolveAiBatterAgainstUserBowl() {
    const u = user();
    const bwlBonus = u ? (u.attributes.bowling - 76) * 0.005 : 0;
    const acc = Math.abs(M.lineVal) < 28 ? 1.0 : 0.72;
    const isGoodBall = M.lengthVal >= 58 && M.lengthVal <= 95;
    const roll = Math.random();
    const wktProb = ((isGoodBall ? 0.24 : 0.11) + bwlBonus) * (M.powerLevel / 85) * acc;
    let runs = 0, isOut = false, label = "DOT", color = "#cbd5e1", commKey = "dot", spd = 12, elev = 0.15;

    if (roll < wktProb) {
      isOut = true; label = Math.random() < 0.55 ? "BOWLED!" : "CAUGHT!"; color = "#ef4444"; commKey = "wicket";
      M.lastDeliveryContact = label === "BOWLED!" ? "bowled" : "edge";
      M.lastDeliveryNote = label === "BOWLED!" ? "Clean bowled — stumps shattered!" : "Thin edge caught behind — UltraEdge shows spike!";
      if (label === "BOWLED!") E.explodeStumps();
      spd = 13; elev = 0.7;
    } else if (roll < wktProb + 0.12) { runs = 6; label = "SIX!"; color = "#f5c542"; commKey = "six"; spd = 29; elev = 0.52; M.lastDeliveryContact = "clean"; }
    else if (roll < wktProb + 0.30) { runs = 4; label = "FOUR!"; color = "#22c55e"; commKey = "four"; spd = 24; elev = 0.14; M.lastDeliveryContact = "clean"; }
    else if (roll < wktProb + 0.58) { runs = Math.random() < 0.4 ? 2 : 1; label = `+${runs}`; color = "#38bdf8"; commKey = "run"; spd = 14; elev = 0.12; M.lastDeliveryContact = "clean"; }
    else { M.lastDeliveryContact = "miss"; M.lastDeliveryNote = "Batter beaten outside off — zero spike on Snickometer."; }

    const ang = (Math.random() - 0.5) * 1.4;
    M.ballVel = new THREE.Vector3(Math.sin(ang) * spd, Math.sin(elev) * spd * 0.8 + 2.2, -Math.cos(ang) * spd);
    M.phase = label === "BOWLED!" ? "dead" : "hit";
    applyOutcome(runs, isOut, label, color, commKey);
  }

  function checkInningsEnd() {
    const idx = M.innings - 1;
    const fmt = currentFormat();
    const r = M.inningsRuns[idx], w = M.inningsWkts[idx], b = M.inningsBalls[idx];
    const doneLimit = b >= fmt.overs * 6 || w >= fmt.wickets;

    if (matchCfg.mode === "challenge") {
      const ch = D.CHALLENGES.find((x) => x.id === matchCfg.challengeId);
      if (ch && ch.requiredSixes > 0) {
        if (M.inningsSixes[idx] >= ch.requiredSixes) finishMatch(true, `Challenge Cleared! Hit ${ch.requiredSixes} SIXES!`, ch);
        else if (doneLimit) finishMatch(false, `Needed ${ch.requiredSixes} sixes, hit ${M.inningsSixes[idx]}.`);
      } else if (ch && ch.role === "bowl") {
        if (doneLimit) finishMatch(r < ch.targetScore, r < ch.targetScore ? `Defended successfully! Opp scored ${r}.` : `Opp chased ${ch.targetScore}.`, ch);
      } else {
        if (r >= matchCfg.targetScore) finishMatch(true, `Challenge Complete! Chased ${matchCfg.targetScore}!`, ch);
        else if (doneLimit) finishMatch(false, `Fell short by ${matchCfg.targetScore - r} runs.`);
      }
      return;
    }

    if (M.innings === 1 && doneLimit) {
      M.innings = 2;
      M.role = M.role === "bat" ? "bowl" : "bat";
      M.ballLog = [];
      setTimeout(() => {
        showBurst("INNINGS BREAK", "#38bdf8");
        const whoNext = matchCfg.mode === "local2p" ? "Player 2 now Batting!" : `Now switching to ${M.role.toUpperCase()}!`;
        postComm("en", `Innings over! Target is ${M.inningsRuns[0] + 1}. ${whoNext}`, true);
        syncRoleHud();
        updateHud();
      }, 950);
    } else if (M.innings === 2) {
      const target = M.inningsRuns[0] + 1;
      if (r >= target) {
        const userWon = M.role === "bat";
        finishMatch(userWon, userWon ? "Won chasing the target!" : "Opponent chased down the target.");
      } else if (doneLimit) {
        const userWon = M.role === "bowl" ? r < M.inningsRuns[0] : false;
        finishMatch(userWon, userWon ? "Defended total brilliantly!" : (r === M.inningsRuns[0] ? "Match Tied!" : "Lost the chase."));
      }
    }
  }

  function finishMatch(userWon, msg, chObj = null) {
    M.over = true;
    M.userWon = userWon;
    const u = user();
    const coins = chObj && userWon ? chObj.rewardCoins : (userWon ? 20 : 6);
    const xp = chObj && userWon ? chObj.rewardXp : (userWon ? 90 : 40);
    if (u) {
      u.matches = (u.matches || 0) + 1;
      if (userWon) u.wins = (u.wins || 0) + 1;
      if (chObj && userWon && !u.challengesWon.includes(chObj.id)) u.challengesWon.push(chObj.id);
      const userRuns = M.inningsRuns[0];
      if (userRuns >= 100) u.hundreds = (u.hundreds || 0) + 1;
      else if (userRuns >= 50) u.fifties = (u.fifties || 0) + 1;
      u.careerLog = [{
        date: new Date().toLocaleDateString(),
        vs: teamById(matchCfg.oppTeamId).short,
        score: `${M.inningsRuns[0]}/${M.inningsWkts[0]} vs ${M.inningsRuns[1]}/${M.inningsWkts[1]}`,
        result: userWon ? "WON" : "LOST"
      }, ...(u.careerLog || [])].slice(0, 20);
      if (M.highlights.length > 0) {
        u.savedHighlights = [...M.highlights.slice(0, 5), ...(u.savedHighlights || [])].slice(0, 25);
      }
      save();
      grantRewards(xp, coins, userWon ? "Match Victory!" : "Match Completed");
    }

    if (activeTournFixId && tournament) {
      const fix = tournament.fixtures.find((f) => f.id === activeTournFixId);
      if (fix && !fix.done) {
        fix.done = true;
        fix.winner = userWon ? matchCfg.userTeamId : matchCfg.oppTeamId;
        fix.summary = `${teamById(fix.winner).short} won`;
        advanceTournamentBracket();
      }
      activeTournFixId = null;
    }

    let motm = "—", bestPts = -1;
    Object.entries(M.batStats).forEach(([n, s]) => { if (s.runs > bestPts) { bestPts = s.runs; motm = `${n} (${s.runs}*)`; } });

    setTimeout(() => {
      document.getElementById("resWinner").textContent = userWon ? "VICTORY!" : "MATCH OVER";
      document.getElementById("resSub").textContent = msg;
      document.getElementById("resMotm").textContent = motm;
      document.getElementById("resCoins").textContent = `+${coins}`;
      document.getElementById("resXp").textContent = `+${xp}`;
      document.getElementById("shareMsg").textContent = "";
      const hl = document.getElementById("resHighlights");
      hl.innerHTML = M.highlights.length ? M.highlights.slice(0, 8).map((x) => `<div>• ${esc(x)}</div>`).join("") : "<div>No major highlights recorded.</div>";
      go("results");
    }, 950);
  }

  // ---- Shareable Highlights ----
  document.getElementById("shareHighlightsBtn").onclick = async () => {
    const text = `KING CRICKET 3D Highlights\nScore: ${M.inningsRuns[0]}/${M.inningsWkts[0]} vs ${M.inningsRuns[1]}/${M.inningsWkts[1]}\n` + (M.highlights.slice(0, 5).join("\n") || "Great match!");
    const msgEl = document.getElementById("shareMsg");
    try {
      if (navigator.share) { await navigator.share({ title: "KING CRICKET 3D Highlights", text }); msgEl.textContent = "Shared!"; return; }
    } catch {}
    try { await navigator.clipboard.writeText(text); msgEl.textContent = "Highlights copied to clipboard!"; }
    catch { msgEl.textContent = text.replace(/\n/g, " • "); }
  };

  // ---- DRS Review Modal: UltraEdge, Snickometer, Hotspot ----
  function openDrsReview() {
    document.getElementById("drsModal").classList.add("open");
    postComm("review");
    const contact = M.lastDeliveryContact || "clean";
    const hasSpike = contact === "edge" || contact === "clean";
    const isOut = contact === "bowled" || (contact === "edge" && M.lastShotLabel === "CAUGHT!");

    document.getElementById("drsBallLbl").textContent = `Last Ball: ${M.lastShotLabel || "—"}`;
    const verdictEl = document.getElementById("drsVerdict");
    verdictEl.className = "drs-verdict" + (isOut ? " out" : "");
    verdictEl.textContent = isOut ? `OUT — ${M.lastDeliveryNote}` : `NOT OUT — ${M.lastDeliveryNote}`;

    drawDrsVisuals(contact, hasSpike);
    if (hasSpike) A.snick();
  }

  function drawDrsVisuals(contact, hasSpike) {
    // 1. UltraEdge Waveform
    const uC = document.getElementById("ultraEdgeCanvas");
    const ug = uC.getContext("2d");
    ug.fillStyle = "#02060d"; ug.fillRect(0, 0, uC.width, uC.height);
    ug.strokeStyle = "rgba(56,189,248,0.22)";
    ug.beginPath(); ug.moveTo(0, uC.height / 2); ug.lineTo(uC.width, uC.height / 2); ug.stroke();
    ug.strokeStyle = hasSpike ? "#22c55e" : "#94a3b8";
    ug.lineWidth = 2;
    ug.beginPath();
    for (let x = 0; x < uC.width; x++) {
      const dist = Math.abs(x - uC.width * 0.5);
      let amp = 3;
      if (hasSpike && dist < 18) amp = (1 - dist / 18) * (contact === "clean" ? 44 : 30);
      const y = uC.height / 2 + Math.sin(x * 0.55) * amp * (0.6 + Math.random() * 0.4);
      if (x === 0) ug.moveTo(x, y); else ug.lineTo(x, y);
    }
    ug.stroke();
    ug.fillStyle = "#f5c542"; ug.font = "bold 10px sans-serif";
    ug.fillText(hasSpike ? "SPIKE DETECTED" : "FLAT LINE", 10, 16);

    // 2. Snickometer Acoustic Bars
    const sC = document.getElementById("snickCanvas");
    const sg = sC.getContext("2d");
    sg.fillStyle = "#02060d"; sg.fillRect(0, 0, sC.width, sC.height);
    for (let i = 0; i < 36; i++) {
      const bx = i * (sC.width / 36) + 2;
      const center = Math.abs(i - 18);
      const h = hasSpike && center < 4 ? (4 - center) * 18 + 8 : 5 + Math.random() * 8;
      sg.fillStyle = hasSpike && center < 3 ? "#f5c542" : "#38bdf8";
      sg.fillRect(bx, sC.height / 2 - h / 2, 4, h);
    }
    sg.fillStyle = "#cbd5e1"; sg.font = "bold 10px sans-serif";
    sg.fillText(hasSpike ? "AUDIO EDGE SYNC" : "NO BAT SOUND", 10, 16);

    // 3. Hotspot Infrared Thermal View
    const hC = document.getElementById("hotspotCanvas");
    const hg = hC.getContext("2d");
    hg.fillStyle = "#05070a"; hg.fillRect(0, 0, hC.width, hC.height);
    // Bat silhouette (infrared monochrome)
    hg.fillStyle = "#1e293b";
    hg.fillRect(hC.width * 0.44, 18, 46, 86);
    hg.fillRect(hC.width * 0.468, 2, 14, 22);
    // Thermal ball silhouette
    hg.fillStyle = "#64748b";
    hg.beginPath(); hg.arc(hC.width * 0.56, 60, 11, 0, Math.PI * 2); hg.fill();

    if (hasSpike) {
      const sx = contact === "edge" ? hC.width * 0.515 : hC.width * 0.482;
      const grad = hg.createRadialGradient(sx, 60, 2, sx, 60, 24);
      grad.addColorStop(0, "rgba(255,255,255,1)");
      grad.addColorStop(0.4, "rgba(250,204,21,0.92)");
      grad.addColorStop(0.75, "rgba(239,68,68,0.65)");
      grad.addColorStop(1, "rgba(239,68,68,0)");
      hg.fillStyle = grad;
      hg.beginPath(); hg.arc(sx, 60, 24, 0, Math.PI * 2); hg.fill();
      hg.fillStyle = "#ffffff"; hg.font = "bold 11px sans-serif";
      hg.fillText(contact === "edge" ? "HOTSPOT: OUTSIDE EDGE MARK" : "HOTSPOT: MIDDLE OF BAT", 14, 20);
    } else {
      hg.fillStyle = "#94a3b8"; hg.font = "bold 11px sans-serif";
      hg.fillText("HOTSPOT: NO THERMAL MARK ON BAT", 14, 20);
    }
  }
  document.getElementById("hudDrsBtn").onclick = openDrsReview;
  document.getElementById("drsReplayAudioBtn").onclick = () => A.snick();
  document.getElementById("closeDrsBtn").onclick = () => document.getElementById("drsModal").classList.remove("open");

  // ---- Custom Field Placements Modal & Live Radar ----
  const radarCanvas = document.getElementById("fieldRadarCanvas");
  const radarCtx = radarCanvas.getContext("2d");
  function drawFieldRadar() {
    const w = radarCanvas.width, h = radarCanvas.height, cx = w / 2, cy = h / 2, r = w * 0.46;
    radarCtx.clearRect(0, 0, w, h);
    radarCtx.strokeStyle = "rgba(255,255,255,0.45)"; radarCtx.lineWidth = 1.5;
    radarCtx.beginPath(); radarCtx.arc(cx, cy, r * 0.45, 0, Math.PI * 2); radarCtx.stroke();
    radarCtx.fillStyle = "#c9ab78"; radarCtx.fillRect(cx - 5, cy - 22, 10, 44);
    matchCfg.customFieldCoords.forEach(([fx, fz], i) => {
      const px = cx + (fx / 52) * r;
      const py = cy + (fz / 52) * r;
      radarCtx.fillStyle = i === M.radarFielderIdx ? "#f5c542" : "#38bdf8";
      radarCtx.beginPath(); radarCtx.arc(px, py, 9, 0, Math.PI * 2); radarCtx.fill();
      radarCtx.fillStyle = "#060b16"; radarCtx.font = "bold 10px sans-serif"; radarCtx.textAlign = "center";
      radarCtx.fillText(String(i + 1), px, py + 3.5);
    });
    document.getElementById("fieldNextDotBtn").textContent = `Next Fielder (#${M.radarFielderIdx + 1})`;
  }
  function openFieldModal() {
    const box = document.getElementById("fieldPresetChips");
    box.innerHTML = "";
    Object.entries(D.FIELD_PRESETS).forEach(([k, val]) => {
      const b = document.createElement("button");
      b.type = "button"; b.className = "chip" + (matchCfg.fieldPreset === k ? " active" : "");
      b.textContent = val.label;
      b.onclick = () => {
        matchCfg.fieldPreset = k;
        matchCfg.customFieldCoords = val.coords.map((c) => [c[0], c[1]]);
        E.setFieldPositions(matchCfg.customFieldCoords);
        openFieldModal();
      };
      box.appendChild(b);
    });
    drawFieldRadar();
    document.getElementById("fieldPlaceModal").classList.add("open");
  }
  radarCanvas.addEventListener("pointerdown", (e) => {
    const rect = radarCanvas.getBoundingClientRect();
    const dx = (e.clientX - rect.left) - rect.width / 2;
    const dy = (e.clientY - rect.top) - rect.height / 2;
    const fx = Math.max(-46, Math.min(46, (dx / (rect.width * 0.46)) * 52));
    const fz = Math.max(-46, Math.min(46, (dy / (rect.height * 0.46)) * 52));
    matchCfg.customFieldCoords[M.radarFielderIdx] = [fx, fz];
    E.setFieldPositions(matchCfg.customFieldCoords);
    drawFieldRadar();
  });
  document.getElementById("hudFieldBtn").onclick = openFieldModal;
  document.getElementById("fieldNextDotBtn").onclick = () => { M.radarFielderIdx = (M.radarFielderIdx + 1) % matchCfg.customFieldCoords.length; drawFieldRadar(); };
  document.getElementById("closeFieldBtn").onclick = () => document.getElementById("fieldPlaceModal").classList.remove("open");

  // ---- Swipe & Pointer Bindings on 3D Canvas ----
  let swStart = null, swPts = [];
  function drawSwipe() {
    swipeCtx.clearRect(0, 0, swipeCanvas.width, swipeCanvas.height);
    if (swPts.length < 2) return;
    swipeCtx.lineCap = "round";
    for (let i = 1; i < swPts.length; i++) {
      swipeCtx.strokeStyle = `rgba(245,197,66,${(i / swPts.length) * 0.9})`;
      swipeCtx.lineWidth = 3 + (i / swPts.length) * 6;
      swipeCtx.beginPath();
      swipeCtx.moveTo(swPts[i - 1].x, swPts[i - 1].y);
      swipeCtx.lineTo(swPts[i].x, swPts[i].y);
      swipeCtx.stroke();
    }
  }
  threeCanvas.addEventListener("pointerdown", (e) => {
    A.unlock();
    swStart = { x: e.clientX, y: e.clientY };
    swPts = [{ x: e.clientX, y: e.clientY }];
  });
  window.addEventListener("pointermove", (e) => {
    if (!swStart) return;
    swPts.push({ x: e.clientX, y: e.clientY });
    if (swPts.length > 16) swPts.shift();
    drawSwipe();
  });
  window.addEventListener("pointerup", (e) => {
    if (!swStart) return;
    const dx = e.clientX - swStart.x;
    const dy = e.clientY - swStart.y;
    const dist = Math.hypot(dx, dy);
    if (screen === "game" && !spectating && M.role === "bat" && M.phase === "flight" && dist > 20) {
      let mode = M.shotPower;
      if (dy < -75 && Math.abs(dx) < 90) mode = "loft";
      else if (dy > 70) mode = "defend";
      resolveBatSwing(Math.max(-1, Math.min(1, dx / 130)), mode);
    }
    swStart = null;
    setTimeout(() => { swPts = []; drawSwipe(); }, 100);
  });

  // Batting HUD buttons + 4 Batting Styles
  document.querySelectorAll("#batStyleBtns [data-style]").forEach((b) => {
    b.onclick = () => {
      M.batStyle = b.dataset.style;
      document.querySelectorAll("#batStyleBtns [data-style]").forEach((x) => x.classList.toggle("active", x === b));
      showBurst(D.BATTING_STYLES[M.batStyle].label.toUpperCase(), "#38bdf8");
    };
  });
  document.querySelectorAll("[data-foot]").forEach((b) => {
    b.onclick = () => {
      M.footwork = b.dataset.foot;
      document.querySelectorAll("[data-foot]").forEach((x) => x.classList.toggle("active", x === b));
    };
  });
  function setShotBtn(mode) {
    M.shotPower = mode;
    document.getElementById("btnDefend").classList.toggle("active", mode === "defend");
    document.getElementById("btnShot").classList.toggle("active", mode === "shot");
    document.getElementById("btnLoft").classList.toggle("active", mode === "loft");
  }
  document.getElementById("btnDefend").onclick = () => setShotBtn("defend");
  document.getElementById("btnShot").onclick = () => setShotBtn("shot");
  document.getElementById("btnLoft").onclick = () => setShotBtn("loft");
  document.getElementById("btnRun").onclick = () => {
    const now = performance.now();
    const isDouble = now - M.runTapTime < 450;
    M.runTapTime = now;
    if (M.phase === "hit") {
      M.inningsRuns[M.innings - 1] += isDouble ? 1 : 0;
      showBurst(isDouble ? "2ND RUN!" : "RUNNING", "#38bdf8");
      updateHud();
    }
  };
  document.getElementById("btnStopRun").onclick = () => showBurst("STOP!", "#f59e0b");
  document.getElementById("batMainBtn").onclick = () => {
    if (M.phase === "flight") resolveBatSwing((Math.random() - 0.5) * 0.4, M.shotPower);
    else startDelivery();
  };

  // Bowling HUD buttons
  document.querySelectorAll("#bowlVarBtns [data-var]").forEach((b) => {
    b.onclick = () => {
      M.bowlVar = b.dataset.var;
      const st = D.BOWL_STYLES[M.bowlVar];
      if (st?.lengthOverride) {
        M.lengthVal = Math.round(st.lengthOverride * 100);
        document.getElementById("lengthSlider").value = M.lengthVal;
        if (E.aimRing) E.aimRing.position.z = -3 + (M.lengthVal / 100) * 11.5;
      }
      document.querySelectorAll("#bowlVarBtns [data-var]").forEach((x) => x.classList.toggle("active", x === b));
    };
  });
  document.getElementById("lineSlider").oninput = (e) => {
    M.lineVal = Number(e.target.value);
    if (E.aimRing) E.aimRing.position.x = (M.lineVal / 100) * 1.1;
  };
  document.getElementById("lengthSlider").oninput = (e) => {
    M.lengthVal = Number(e.target.value);
    if (E.aimRing) E.aimRing.position.z = -3 + (M.lengthVal / 100) * 11.5;
  };
  const bowlBtn = document.getElementById("bowlActionBtn");
  bowlBtn.addEventListener("pointerdown", () => { if (M.phase !== "runup" && M.phase !== "flight") M.powerHold = true; });
  bowlBtn.addEventListener("pointerup", () => { if (M.powerHold) { M.powerHold = false; startDelivery(); } });

  // Manual Fielding buttons & Joystick
  const joy = document.getElementById("fieldJoystick");
  const joyKnob = document.getElementById("fieldJoyKnob");
  let joyActive = false;
  joy.addEventListener("pointerdown", (e) => { joyActive = true; updateJoy(e); });
  window.addEventListener("pointermove", (e) => { if (joyActive) updateJoy(e); });
  window.addEventListener("pointerup", () => {
    joyActive = false; M.joyVec = { x: 0, y: 0 };
    joyKnob.style.transform = "translate(-50%, -50%)";
  });
  function updateJoy(e) {
    const r = joy.getBoundingClientRect();
    const dx = Math.max(-30, Math.min(30, e.clientX - (r.left + r.width / 2)));
    const dy = Math.max(-30, Math.min(30, e.clientY - (r.top + r.height / 2)));
    M.joyVec = { x: dx / 30, y: dy / 30 };
    joyKnob.style.transform = `translate(calc(-50% + ${dx}px), calc(-50% + ${dy}px))`;
  }
  document.getElementById("btnFieldRun").onclick = () => showBurst("CHASING", "#38bdf8");
  document.getElementById("btnFieldDive").onclick = () => {
    A.dive();
    const f = E.fielders[M.activeFielderIdx];
    if (f) { f.group.rotation.z = 0.7; setTimeout(() => { f.group.rotation.z = 0; }, 500); }
    showBurst("DIVE!", "#22c55e");
  };
  document.getElementById("btnFieldCatch").onclick = () => showBurst("CATCH ATTEMPT!", "#f5c542");
  document.getElementById("btnFieldThrow").onclick = () => showBurst("THROW!", "#38bdf8");
  document.getElementById("btnFieldDirect").onclick = () => showBurst("DIRECT HIT!", "#ef4444");
  document.getElementById("btnFieldSwitch").onclick = () => { M.activeFielderIdx = (M.activeFielderIdx + 1) % E.fielders.length; };
  document.getElementById("btnKeeper").onclick = () => showBurst("KEEPER!", "#f5c542");

  // Top HUD actions (Pro Camera cycle!)
  document.getElementById("hudCamBtn").onclick = (e) => {
    const u = user();
    const order = ["tv", "pro", "zoom", "high"];
    const cur = u ? u.settings.camera : "tv";
    const next = order[(order.indexOf(cur) + 1) % order.length];
    if (u) { u.settings.camera = next; save(); }
    e.currentTarget.textContent = next.toUpperCase();
    showBurst(`${next.toUpperCase()} CAM`, "#38bdf8");
  };
  document.getElementById("hudRoleBtn").onclick = () => { M.role = M.role === "bat" ? "bowl" : "bat"; syncRoleHud(); };
  document.getElementById("hudReplayBtn").onclick = () => {
    if (M.replayBuf.length < 10) { showBurst("NO REPLAY", "#94a3b8"); return; }
    M.replaying = true; M.replayIdx = 0;
    document.getElementById("replayTag").classList.remove("hidden");
  };
  document.getElementById("hudScorecardBtn").onclick = () => go("scorecard");
  document.getElementById("hudPauseBtn").onclick = () => { M.paused = true; document.getElementById("pauseModal").classList.add("open"); };
  document.getElementById("resumeBtn").onclick = () => { M.paused = false; document.getElementById("pauseModal").classList.remove("open"); };
  document.getElementById("pauseScorecardBtn").onclick = () => { document.getElementById("pauseModal").classList.remove("open"); M.paused = false; go("scorecard"); };
  document.getElementById("pauseSettingsBtn").onclick = () => { document.getElementById("pauseModal").classList.remove("open"); M.paused = false; go("settings"); };
  document.getElementById("quitMatchBtn").onclick = () => { document.getElementById("pauseModal").classList.remove("open"); M.paused = false; spectating = false; go("menu"); };
  document.getElementById("lvlOkBtn").onclick = () => document.getElementById("levelUpModal").classList.remove("open");

  // Shot Map Modal
  document.getElementById("hudShotMapBtn").onclick = () => { renderShotPresets(); document.getElementById("shotMapModal").classList.add("open"); };
  document.getElementById("closeShotMapBtn").onclick = () => document.getElementById("shotMapModal").classList.remove("open");
  function renderShotPresets() {
    const u = user();
    const list = u?.shotPresets || D.DEFAULT_SHOT_PRESETS;
    const g = document.getElementById("shotPresetGrid");
    g.innerHTML = "";
    list.forEach((p) => {
      const b = document.createElement("button");
      b.type = "button"; b.className = "chip";
      b.textContent = `${p.name} (${p.power})`;
      b.onclick = () => {
        M.footwork = p.foot;
        setShotBtn(p.power === "drive" ? "shot" : p.power);
        document.getElementById("shotMapModal").classList.remove("open");
        if (M.phase === "flight") resolveBatSwing(p.angle, M.shotPower);
        else showBurst(p.name.toUpperCase(), "#f5c542");
      };
      g.appendChild(b);
    });
  }
  document.getElementById("savePresetBtn").onclick = () => {
    const u = user();
    const name = document.getElementById("presetName").value.trim() || "Custom Shot";
    const angle = Number(document.getElementById("presetAngle").value) / 100;
    if (u) {
      u.shotPresets.push({ id: "p_" + Date.now(), name, angle, power: M.shotPower === "shot" ? "drive" : M.shotPower, foot: M.footwork });
      save();
      renderShotPresets();
    }
  };

  // Keyboard Controls
  window.addEventListener("keydown", (e) => {
    if (remappingKey) {
      const u = user();
      if (u) { u.keys[remappingKey] = e.code; save(); }
      remappingKey = null;
      renderSettings();
      return;
    }
    if (screen !== "game" || M.paused) return;
    const keys = user()?.keys || D.DEFAULT_KEYS;
    if (e.code === keys.action) {
      e.preventDefault();
      if (M.role === "bat") {
        if (M.phase === "flight") resolveBatSwing(0, M.shotPower);
        else startDelivery();
      } else startDelivery();
    } else if (e.code === keys.aimLeft && M.phase === "flight") resolveBatSwing(-0.75, M.shotPower);
    else if (e.code === keys.aimRight && M.phase === "flight") resolveBatSwing(0.75, M.shotPower);
    else if (e.code === keys.aimUp && M.phase === "flight") resolveBatSwing(0, "loft");
    else if (e.code === keys.aimDown && M.phase === "flight") resolveBatSwing(0, "defend");
    else if (e.code === keys.bowl && M.role === "bowl") startDelivery();
    else if (e.code === keys.camera) document.getElementById("hudCamBtn").click();
    else if (e.code === keys.review) openDrsReview();
    else if (e.code === keys.pause) document.getElementById("hudPauseBtn").click();
    else if (e.code === keys.moveLeft) M.keyMove.x = -1;
    else if (e.code === keys.moveRight) M.keyMove.x = 1;
    else if (e.code === keys.moveUp) M.keyMove.y = -1;
    else if (e.code === keys.moveDown) M.keyMove.y = 1;
  });
  window.addEventListener("keyup", (e) => {
    const keys = user()?.keys || D.DEFAULT_KEYS;
    if (e.code === keys.moveLeft || e.code === keys.moveRight) M.keyMove.x = 0;
    if (e.code === keys.moveUp || e.code === keys.moveDown) M.keyMove.y = 0;
  });

  // Main 3D Loop
  let loopStarted = false;
  let lastTs = performance.now();
  function gameLoop(ts) {
    requestAnimationFrame(gameLoop);
    if (screen !== "game" || M.paused) return;
    const dt = Math.min(0.05, (ts - lastTs) / 1000);
    lastTs = ts;

    if (M.replaying) {
      M.replayIdx += dt * 24;
      const frame = M.replayBuf[Math.floor(M.replayIdx)];
      if (!frame) {
        M.replaying = false;
        document.getElementById("replayTag").classList.add("hidden");
      } else {
        E.ball.visible = frame.bv;
        E.ball.position.set(frame.bx, frame.by, frame.bz);
        E.batter.armPivot.rotation.x = frame.arm;
        E.setCameraPreset("zoom", E.ball.position, true, M.role);
        E.updateCamera(dt * 1.4);
        E.render();
        return;
      }
    }

    if (M.powerHold) {
      M.powerLevel += M.powerDir * dt * 115;
      if (M.powerLevel >= 100) { M.powerLevel = 100; M.powerDir = -1; }
      if (M.powerLevel <= 30) { M.powerLevel = 30; M.powerDir = 1; }
      document.getElementById("powerLbl").textContent = `${Math.round(M.powerLevel)}%`;
    }

    if (M.crowdExc > 0) M.crowdExc = Math.max(0, M.crowdExc - dt);
    E.stepFX(dt, ts, M.crowdExc, matchCfg.weather === "rain");

    if (M.role === "bowl" && matchCfg.fieldingMode === "manual") {
      const f = E.fielders[M.activeFielderIdx];
      if (f) {
        const mx = M.joyVec.x || M.keyMove.x;
        const mz = M.joyVec.y || M.keyMove.y;
        f.group.position.x = Math.max(-48, Math.min(48, f.group.position.x + mx * dt * 11));
        f.group.position.z = Math.max(-48, Math.min(48, f.group.position.z + mz * dt * 11));
        E.activeFielderRing.position.set(f.group.position.x, 0.06, f.group.position.z);
      }
    }

    if (M.batAnimT > 0) {
      M.batAnimT = Math.max(0, M.batAnimT - dt * 3.4);
      E.batter.armPivot.rotation.x = 0.45 + Math.sin((1 - M.batAnimT) * Math.PI) * 1.95;
    } else {
      E.batter.armPivot.rotation.x = 0.45 + Math.sin(ts * 0.005) * 0.05;
    }
    E.batter.group.position.z = M.footwork === "back" ? E.PITCH_HALF - 0.65 : E.PITCH_HALF - 1.25;

    const style = D.BOWL_STYLES[M.activeVar] || D.BOWL_STYLES.fast;
    const pitchInfo = D.PITCH_TYPES[matchCfg.pitch] || D.PITCH_TYPES.flat;

    if (M.phase === "runup") {
      M.runupT += dt * 1.45;
      E.bowler.group.position.z = -E.PITCH_HALF - 5.5 + M.runupT * 5.2;
      E.bowler.group.position.y = Math.abs(Math.sin(M.runupT * 12)) * 0.16;
      E.bowler.armPivot.rotation.x = -M.runupT * 8;
      timingNeedle.style.left = "8%";
      if (M.runupT >= 1.0) {
        M.phase = "flight";
        M.flightT = 0;
        M.ballPos = new THREE.Vector3(0.35, 1.95, -E.PITCH_HALF + 0.3);
        E.ball.position.copy(M.ballPos);
        E.ball.visible = true;
      }
    } else if (M.phase === "flight") {
      M.flightT += dt / style.travel;
      const p = Math.min(1.06, M.flightT);
      const z = -E.PITCH_HALF + 0.3 + p * (E.PITCH_HALF * 2 - 1.15);
      const bFrac = Math.max(0.35, Math.min(0.88, M.lengthVal / 100));
      let y;
      if (p < bFrac) {
        const u = p / bFrac;
        y = 1.95 * (1 - u * u) + 0.15;
      } else {
        const u = (p - bFrac) / (1 - bFrac);
        y = 0.15 + Math.sin(u * Math.PI * 0.85) * 1.15 * pitchInfo.bounce;
        if (!M.bounced) { M.bounced = true; A.bounce(); }
      }
      const x = 0.35 * (1 - p) + Math.sin(p * Math.PI) * M.swing * 0.45 + (p > bFrac ? (p - bFrac) * M.spin * 0.7 : 0);
      M.ballPos.set(x, y, z);
      E.ball.position.copy(M.ballPos);
      M.trail.unshift(M.ballPos.clone());
      if (M.trail.length > 14) M.trail.pop();
      timingNeedle.style.left = `${Math.max(4, Math.min(96, p * 98))}%`;

      if (M.role === "bowl" && M.flightT >= 0.86) {
        resolveAiBatterAgainstUserBowl();
      } else if (M.role === "bat" && M.flightT >= 1.03) {
        M.phase = "dead";
        M.lastDeliveryContact = "bowled";
        M.lastDeliveryNote = "Clean bowled — missed completely!";
        E.explodeStumps();
        applyOutcome(0, true, "BOWLED!", "#ef4444", "wicket");
      }
    } else if (M.phase === "hit" && M.ballPos && M.ballVel) {
      M.hitTimer += dt;
      M.ballVel.y -= 13.8 * dt;
      M.ballPos.addScaledVector(M.ballVel, dt);
      if (M.ballPos.y < 0.15) {
        M.ballPos.y = 0.15;
        M.ballVel.y = Math.abs(M.ballVel.y) * 0.42;
        M.ballVel.x *= 0.85; M.ballVel.z *= 0.85;
        A.bounce();
      }
      E.ball.position.copy(M.ballPos);
      M.trail.unshift(M.ballPos.clone());
      if (M.trail.length > 14) M.trail.pop();
      E.fielders.forEach((f) => f.group.lookAt(M.ballPos.x, 0, M.ballPos.z));
      if (M.hitTimer >= 2.2) {
        M.phase = "ready";
        M.hitTimer = 0;
        syncRoleHud();
      }
    } else {
      timingNeedle.style.left = "50%";
    }

    if ((M.phase === "flight" || M.phase === "hit") && M.replayBuf.length < 180) {
      M.replayBuf.push({ bv: E.ball.visible, bx: E.ball.position.x, by: E.ball.position.y, bz: E.ball.position.z, arm: E.batter.armPivot.rotation.x });
    }

    E.setTrail(M.trail, M.phase === "flight" || M.phase === "hit");
    const camMode = user()?.settings.camera || "tv";
    const track = M.phase === "hit" && (M.lastShotLabel === "SIX!" || M.lastShotLabel === "FOUR!");
    E.setCameraPreset(camMode, M.ballPos, track, M.role);
    E.updateCamera(dt);
    E.render();

    if (M.burstTimer > 0) {
      M.burstTimer -= dt;
      if (M.burstTimer <= 0) eventBurst.classList.remove("show");
    }
  }

  // ---------------------------------------------------------
  // 10. SCORECARD & 11. RESULTS
  // ---------------------------------------------------------
  function renderScorecard() {
    document.getElementById("scSummary").textContent =
      `Inn 1: ${M.inningsRuns[0]}/${M.inningsWkts[0]} (${formatBalls(M.inningsBalls[0])}) • Inn 2: ${M.inningsRuns[1]}/${M.inningsWkts[1]} (${formatBalls(M.inningsBalls[1])})`;
    const bt = document.getElementById("scBatTable");
    bt.innerHTML = `<tr><th>Batter</th><th class="num">R</th><th class="num">B</th><th class="num">4s</th><th class="num">6s</th><th class="num">SR</th></tr>`;
    Object.entries(M.batStats).forEach(([n, s]) => {
      const sr = s.balls > 0 ? ((s.runs * 100) / s.balls).toFixed(1) : "0.0";
      bt.innerHTML += `<tr><td>${esc(n)}${s.out ? " (out)" : "*"}</td><td class="num">${s.runs}</td><td class="num">${s.balls}</td><td class="num">${s.fours}</td><td class="num">${s.sixes}</td><td class="num">${sr}</td></tr>`;
    });
    const bw = document.getElementById("scBowlTable");
    bw.innerHTML = `<tr><th>Bowler</th><th class="num">Ov</th><th class="num">R</th><th class="num">W</th><th class="num">Econ</th></tr>`;
    Object.entries(M.bowlStats).forEach(([n, s]) => {
      const ec = s.balls > 0 ? ((s.runs * 6) / s.balls).toFixed(2) : "0.00";
      bw.innerHTML += `<tr><td>${esc(n)}</td><td class="num">${formatBalls(s.balls)}</td><td class="num">${s.runs}</td><td class="num">${s.wkts}</td><td class="num">${ec}</td></tr>`;
    });
  }
  document.getElementById("scBackGameBtn").onclick = () => go("game");
  document.getElementById("resRematchBtn").onclick = () => go("game");

  // ---------------------------------------------------------
  // 12. CAREER DASHBOARD, UPGRADES, RECORDS & CLOUD SAVE
  // ---------------------------------------------------------
  function renderCareer() {
    const u = user(); if (!u) return;
    const req = D.xpReq(u.level);
    const sr = u.ballsFaced > 0 ? ((u.runs * 100) / u.ballsFaced).toFixed(1) : "0.0";
    const winPct = u.matches > 0 ? Math.round((u.wins * 100) / u.matches) : 0;
    document.getElementById("careerRank").textContent = `LV ${u.level} • ${D.rankFor(u.level)}`;
    document.getElementById("careerXpFill").style.width = `${Math.min(100, Math.round((u.xp / req) * 100))}%`;
    document.getElementById("careerXpText").textContent = `${u.xp} / ${req} XP to Level ${u.level + 1}`;
    document.getElementById("careerStatsGrid").innerHTML = [
      ["Matches", u.matches || 0], ["Win %", `${winPct}%`], ["Total Runs", u.runs || 0],
      ["Strike Rate", sr], ["Best Score", u.bestScore || 0], ["50s / 100s", `${u.fifties || 0} / ${u.hundreds || 0}`],
      ["Sixes / Fours", `${u.sixes || 0} / ${u.fours || 0}`], ["Wickets (Best)", `${u.wickets || 0} (${u.bestBowlWkts || 0})`]
    ].map(([l, v]) => `<div class="card" style="background:var(--surface);padding:12px;"><span style="font-size:0.72rem;color:var(--muted);">${l}</span><strong style="font-size:1.25rem;color:var(--gold);">${v}</strong></div>`).join("");

    const up = document.getElementById("careerUpgradeGrid");
    up.innerHTML = "";
    [["power", "Batting Power"], ["timing", "Timing Window"], ["bowling", "Bowling Skill"], ["fielding", "Fielding Agility"]].forEach(([key, label]) => {
      const val = u.attributes[key] || 80;
      const div = document.createElement("div");
      div.className = "card";
      div.style.cssText = "background:var(--surface);padding:12px;gap:6px;";
      div.innerHTML = `<span style="font-size:0.74rem;color:var(--cyan);">${label}</span><strong style="font-size:1.3rem;">${val} / 99</strong><button type="button" class="btn btn-gold btn-sm" ${val >= 99 ? "disabled" : ""}>+2 (🪙 15)</button>`;
      div.querySelector("button").onclick = () => {
        if (val >= 99 || u.coins < 15) return;
        u.coins -= 15;
        u.attributes[key] = Math.min(99, val + 2);
        save(); A.levelUp(); renderTopbars(); renderCareer();
      };
      up.appendChild(div);
    });

    document.getElementById("cloudSyncUrl").value = u.settings.cloudSyncUrl || "";
    const log = document.getElementById("careerLogList");
    log.innerHTML = (u.careerLog || []).length
      ? u.careerLog.map((m) => `<div class="key-row"><span>${esc(m.date)} • vs ${esc(m.vs)} • ${esc(m.score)}</span><strong style="color:${m.result === "WON" ? "var(--emerald)" : "var(--crimson)"};">${esc(m.result)}</strong></div>`).join("")
      : `<div style="color:var(--muted);">Play a match to build your career history!</div>`;
  }

  document.getElementById("cloudExportBtn").onclick = () => {
    const u = user(); if (!u) return;
    document.getElementById("cloudCodeBox").value = JSON.stringify(u);
    document.getElementById("cloudStatus").textContent = "Backup JSON generated! Save it anywhere or paste it on another browser.";
  };
  document.getElementById("cloudImportBtn").onclick = () => {
    try {
      const parsed = JSON.parse(document.getElementById("cloudCodeBox").value.trim());
      if (!parsed || !parsed.name) throw new Error();
      D.ensureProfileFields(parsed);
      const idx = store.users.findIndex((x) => x.id === parsed.id);
      if (idx >= 0) store.users[idx] = parsed; else store.users.push(parsed);
      store.activeId = parsed.id;
      save(); renderTopbars(); renderCareer();
      document.getElementById("cloudStatus").textContent = "Profile backup restored successfully!";
    } catch {
      document.getElementById("cloudStatus").textContent = "Invalid backup JSON.";
    }
  };
  document.getElementById("cloudPushBtn").onclick = async () => {
    const u = user(); if (!u) return;
    const url = document.getElementById("cloudSyncUrl").value.trim();
    u.settings.cloudSyncUrl = url; save();
    if (!url) { document.getElementById("cloudStatus").textContent = "Sync URL cleared (local storage active)."; return; }
    try {
      const res = await fetch(url, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(u) });
      document.getElementById("cloudStatus").textContent = res.ok ? "Synced profile to cloud endpoint!" : `Endpoint responded with ${res.status}.`;
    } catch {
      document.getElementById("cloudStatus").textContent = "Could not reach remote sync endpoint. Local backup remains safe.";
    }
  };

  // ---------------------------------------------------------
  // 13. TOURNAMENT / WORLD CUP / ROAD TO LEAGUE
  // ---------------------------------------------------------
  function groupStandings(ids) {
    const rows = ids.map((id) => ({ id, p: 0, w: 0, pts: 0 }));
    tournament.fixtures.filter((f) => f.done && ids.includes(f.home) && ids.includes(f.away)).forEach((f) => {
      const h = rows.find((r) => r.id === f.home), a = rows.find((r) => r.id === f.away);
      h.p++; a.p++;
      const w = f.winner === h.id ? h : a;
      w.w++; w.pts += 2;
    });
    return rows.sort((a, b) => b.pts - a.pts);
  }
  function advanceTournamentBracket() {
    if (!tournament) return;
    const grpDone = tournament.fixtures.filter((f) => f.stage.startsWith("Group")).every((f) => f.done);
    if (grpDone && !tournament.semisCreated) {
      const a = groupStandings(tournament.groupA), b = groupStandings(tournament.groupB);
      tournament.fixtures.push(
        { id: "sf1", stage: "Semi-Final 1", home: a[0].id, away: b[1].id, done: false, winner: null, summary: "" },
        { id: "sf2", stage: "Semi-Final 2", home: b[0].id, away: a[1].id, done: false, winner: null, summary: "" }
      );
      tournament.semisCreated = true;
    }
    const sf1 = tournament.fixtures.find((f) => f.id === "sf1");
    const sf2 = tournament.fixtures.find((f) => f.id === "sf2");
    if (sf1?.done && sf2?.done && !tournament.finalCreated) {
      tournament.fixtures.push({ id: "final", stage: "FINAL", home: sf1.winner, away: sf2.winner, done: false, winner: null, summary: "" });
      tournament.finalCreated = true;
    }
    const fin = tournament.fixtures.find((f) => f.id === "final");
    if (fin?.done && !tournament.championId) {
      tournament.championId = fin.winner;
      if (fin.winner === tournament.userTeamId) {
        const u = user();
        if (u) {
          if (tournament.mode === "league") u.leaguesWon = (u.leaguesWon || 0) + 1;
          else u.tournamentsWon = (u.tournamentsWon || 0) + 1;
          save(); grantRewards(250, 50, `${tournament.title} Champion!`);
        }
      }
    }
  }
  function renderTournament() {
    if (!tournament) tournament = D.createTournament(matchCfg.userTeamId, "worldcup", user()?.customTeams || []);
    document.getElementById("tournTitle").textContent = tournament.title;
    document.getElementById("tournChamp").textContent = tournament.championId ? `CHAMPION: ${teamById(tournament.championId).name}` : "Groups → Semi-Finals → Final";
    const fillTbl = (id, ids) => {
      const t = document.getElementById(id);
      t.innerHTML = `<tr><th>Team</th><th class="num">P</th><th class="num">W</th><th class="num">Pts</th></tr>`;
      groupStandings(ids).forEach((r) => {
        t.innerHTML += `<tr><td>${esc(teamById(r.id).badge)} ${esc(teamById(r.id).short)}</td><td class="num">${r.p}</td><td class="num">${r.w}</td><td class="num"><strong>${r.pts}</strong></td></tr>`;
      });
    };
    fillTbl("tournGroupA", tournament.groupA);
    fillTbl("tournGroupB", tournament.groupB);
    document.getElementById("tournFixtures").innerHTML = tournament.fixtures.map((f) => `
      <div class="sel-card ${f.done ? "" : "active"}" style="cursor:default;">
        <div style="font-size:0.68rem;color:var(--gold);font-weight:800;">${esc(f.stage)}</div>
        <strong>${esc(teamById(f.home).short)} vs ${esc(teamById(f.away).short)}</strong>
        <span style="font-size:0.76rem;color:${f.done ? "var(--emerald)" : "var(--muted)"};">${f.done ? esc(f.summary) : "Pending"}</span>
      </div>`).join("");
  }
  document.getElementById("tournSimNextBtn").onclick = () => {
    const f = tournament.fixtures.find((x) => !x.done); if (!f) return;
    f.done = true; f.winner = Math.random() < 0.5 ? f.home : f.away; f.summary = `${teamById(f.winner).short} won (sim)`;
    advanceTournamentBracket(); renderTournament();
  };
  document.getElementById("tournPlayNextBtn").onclick = () => {
    const f = tournament.fixtures.find((x) => !x.done && (x.home === tournament.userTeamId || x.away === tournament.userTeamId));
    if (!f) { document.getElementById("tournSimNextBtn").click(); return; }
    activeTournFixId = f.id;
    matchCfg.mode = tournament.mode;
    matchCfg.userTeamId = tournament.userTeamId;
    matchCfg.oppTeamId = f.home === tournament.userTeamId ? f.away : f.home;
    matchCfg.formatKey = "custom1";
    go("toss");
  };
  document.getElementById("tournResetBtn").onclick = () => { tournament = D.createTournament(matchCfg.userTeamId, tournament.mode, user()?.customTeams || []); renderTournament(); };

  // ---------------------------------------------------------
  // 14. MULTIPLAYER LOBBY (1v1, 2v2, CO-OP & SPECTATOR)
  // ---------------------------------------------------------
  document.querySelectorAll("#mpModeChips .chip").forEach((b) => {
    b.onclick = () => {
      mpMode = b.dataset.mpmode;
      document.querySelectorAll("#mpModeChips .chip").forEach((x) => x.classList.toggle("active", x === b));
    };
  });
  document.getElementById("startLocal2pBtn").onclick = () => {
    spectating = false; matchCfg.mode = "local2p"; matchCfg.formatKey = "custom1"; matchCfg.userChoice = "bat";
    go("game");
  };
  function mpLog(msg) { document.getElementById("mpLog").textContent = msg; }
  function renderRoomList(rooms) {
    const box = document.getElementById("mpRoomList");
    if (!rooms || rooms.length === 0) { box.textContent = "No active rooms yet on server."; return; }
    box.innerHTML = rooms.map((r) => `• <strong>${esc(r.code)}</strong> [${esc(r.mode)}] ${r.players}/${r.maxPlayers} players, ${r.spectators} watching`).join("<br/>");
  }
  document.getElementById("mpConnectBtn").onclick = () => {
    const url = document.getElementById("mpServerUrl").value.trim();
    try {
      if (ws) ws.close();
      ws = new WebSocket(url);
      ws.onopen = () => { document.getElementById("mpStatus").textContent = "Online"; mpLog(`Connected to ${url}`); };
      ws.onmessage = (ev) => {
        const d = JSON.parse(ev.data);
        if (d.rooms) renderRoomList(d.rooms);
        if (d.type === "room_created") mpLog(`Room created (${d.mode})! Code: ${d.code}`);
        else if (d.type === "match_ready") mpLog(`Match ready in ${d.code} [${d.mode}]: ${d.players.join(", ")}`);
        else if (d.type === "spectate_joined") {
          spectating = true; matchCfg.mode = "spectate";
          mpLog(`Spectating live room ${d.code} (${d.players.join(" vs ")})`);
          go("game");
          if (d.state) { M.inningsRuns[0] = d.state.runs || 0; M.inningsWkts[0] = d.state.wickets || 0; M.inningsBalls[0] = d.state.balls || 0; updateHud(); }
        } else if (d.type === "ball_event" && spectating && d.state) {
          M.innings = d.state.innings || 1;
          M.inningsRuns[M.innings - 1] = d.state.runs || 0;
          M.inningsWkts[M.innings - 1] = d.state.wickets || 0;
          M.inningsBalls[M.innings - 1] = d.state.balls || 0;
          showBurst(d.state.lastEvent || "BALL", "#38bdf8");
          updateHud();
        } else if (d.message) mpLog(d.message);
      };
      ws.onerror = () => { document.getElementById("mpStatus").textContent = "Offline"; mpLog("Could not reach WebSocket server. Start `node server/multiplayer-server.js` first."); };
      ws.onclose = () => { document.getElementById("mpStatus").textContent = "Offline"; };
    } catch { mpLog("Invalid WebSocket URL."); }
  };
  document.getElementById("mpCreateBtn").onclick = () => {
    if (!ws || ws.readyState !== 1) return mpLog("Connect to a server first.");
    ws.send(JSON.stringify({ type: "create", mode: mpMode, name: user()?.name || "Player" }));
  };
  document.getElementById("mpJoinBtn").onclick = () => {
    if (!ws || ws.readyState !== 1) return mpLog("Connect to a server first.");
    ws.send(JSON.stringify({ type: "join", code: document.getElementById("mpRoomCode").value, name: user()?.name || "Player" }));
  };
  document.getElementById("mpMatchmakeBtn").onclick = () => {
    if (!ws || ws.readyState !== 1) return mpLog("Connect to a server first.");
    ws.send(JSON.stringify({ type: "matchmake", mode: mpMode, name: user()?.name || "Player" }));
  };
  document.getElementById("mpSpectateBtn").onclick = () => {
    if (!ws || ws.readyState !== 1) return mpLog("Connect to a server first.");
    ws.send(JSON.stringify({ type: "spectate", code: document.getElementById("mpRoomCode").value, name: user()?.name || "Viewer" }));
  };

  // ---------------------------------------------------------
  // 15. PLAYER CUSTOMISATION (FACES, PATTERNS & GEAR)
  // ---------------------------------------------------------
  function renderCustomisation() {
    const u = user(); if (!u) return;
    document.getElementById("custName").value = u.custom.jerseyName;
    document.getElementById("custNo").value = u.custom.jerseyNo;
    document.getElementById("custPrimary").value = u.custom.primary;
    document.getElementById("custHelmet").value = u.custom.helmet;
    document.getElementById("custSkin").value = u.custom.skin;
    document.getElementById("custPattern").value = u.custom.jerseyPattern || "solid";

    const fc = document.getElementById("custFaceChips");
    fc.innerHTML = "";
    D.COSMETICS.faceStyles.forEach((f) => {
      const b = document.createElement("button");
      b.type = "button"; b.className = "chip" + ((u.custom.faceStyle || "classic") === f.id ? " active" : "");
      b.textContent = f.name;
      b.onclick = () => { u.custom.faceStyle = f.id; save(); renderCustomisation(); };
      fc.appendChild(b);
    });

    const fillGear = (elId, list, unlockedArr, activeProp) => {
      const box = document.getElementById(elId); box.innerHTML = "";
      list.forEach((g) => {
        const owned = unlockedArr.includes(g.id);
        const sel = u.custom[activeProp] === g.id;
        const c = document.createElement("button");
        c.type = "button"; c.className = "sel-card" + (sel ? " active" : "");
        c.innerHTML = `<div style="display:flex;align-items:center;gap:8px;"><span style="width:20px;height:20px;border-radius:6px;background:${g.color};border:1px solid #fff;"></span><strong>${g.name}</strong></div><span style="font-size:0.74rem;color:${owned ? "var(--emerald)" : "var(--gold)"};">${owned ? (sel ? "Equipped" : "Owned") : `Unlock: 🪙 ${g.cost}`}</span>`;
        c.onclick = () => {
          if (owned) u.custom[activeProp] = g.id;
          else if (u.coins >= g.cost) { u.coins -= g.cost; unlockedArr.push(g.id); u.custom[activeProp] = g.id; A.levelUp(); }
          save(); renderTopbars(); renderCustomisation();
        };
        box.appendChild(c);
      });
    };
    fillGear("custBatGrid", D.COSMETICS.bats, u.unlockedBats, "batId");
    fillGear("custGloveGrid", D.COSMETICS.gloves, u.unlockedGloves, "gloveId");
    fillGear("custPadGrid", D.COSMETICS.pads, u.unlockedPads, "padId");
  }
  document.getElementById("saveCustomBtn").onclick = () => {
    const u = user(); if (!u) return;
    u.custom.jerseyName = document.getElementById("custName").value.trim() || u.name;
    u.custom.jerseyNo = document.getElementById("custNo").value.trim() || "18";
    u.custom.primary = document.getElementById("custPrimary").value;
    u.custom.helmet = document.getElementById("custHelmet").value;
    u.custom.skin = document.getElementById("custSkin").value;
    u.custom.jerseyPattern = document.getElementById("custPattern").value;
    save(); A.click(); go("menu");
  };

  // ---------------------------------------------------------
  // 16. SETTINGS & KEY REMAPPING
  // ---------------------------------------------------------
  function renderSettings() {
    const u = user(); if (!u) return;
    const sb = document.getElementById("setSoundBtn");
    sb.textContent = u.settings.sound ? "Sound: ON" : "Sound: OFF";
    sb.classList.toggle("active", u.settings.sound);
    sb.onclick = () => { u.settings.sound = !u.settings.sound; A.configure(u.settings.sound, u.settings.commentaryLang); save(); renderSettings(); };
    [["setLangEn", "en"], ["setLangKn", "kn"], ["setLangOff", "off"]].forEach(([id, code]) => {
      const b = document.getElementById(id);
      b.classList.toggle("active", u.settings.commentaryLang === code);
      b.onclick = () => { u.settings.commentaryLang = code; A.configure(u.settings.sound, code); save(); renderSettings(); };
    });
    document.querySelectorAll("#setGfxChips .chip").forEach((b) => {
      b.classList.toggle("active", b.dataset.gfx === u.settings.graphics);
      b.onclick = () => { u.settings.graphics = b.dataset.gfx; save(); renderSettings(); };
    });
    document.querySelectorAll("#setCamChips .chip").forEach((b) => {
      b.classList.toggle("active", b.dataset.cam === u.settings.camera);
      b.onclick = () => { u.settings.camera = b.dataset.cam; save(); renderSettings(); };
    });
    const kl = document.getElementById("keyBindList"); kl.innerHTML = "";
    Object.entries(u.keys).forEach(([act, code]) => {
      const row = document.createElement("div");
      row.className = "key-row";
      row.innerHTML = `<span>${act}</span><button type="button" class="key-cap">${remappingKey === act ? "Press key..." : code}</button>`;
      row.querySelector("button").onclick = () => { remappingKey = act; renderSettings(); };
      kl.appendChild(row);
    });
  }
  document.getElementById("resetKeysBtn").onclick = () => {
    const u = user(); if (!u) return;
    u.keys = Object.assign({}, D.DEFAULT_KEYS);
    save(); renderSettings();
  };

  // ---------------------------------------------------------
  // 17. CHALLENGE MODE PICKER
  // ---------------------------------------------------------
  function renderChallenges() {
    const u = user();
    const g = document.getElementById("challengeGrid");
    g.innerHTML = "";
    D.CHALLENGES.forEach((ch) => {
      const done = u?.challengesWon?.includes(ch.id);
      const c = document.createElement("button");
      c.type = "button";
      c.className = "sel-card" + (done ? " active" : "");
      c.innerHTML = `
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <strong>${ch.title}</strong>
          <span class="badge-test">${done ? "CLEARED" : `🪙 +${ch.rewardCoins}`}</span>
        </div>
        <span style="font-size:0.82rem;color:#cbd5e1;">${ch.desc}</span>
        <span style="font-size:0.72rem;color:var(--cyan);">+${ch.rewardXp} XP • ${ch.light.toUpperCase()} • ${ch.pitch.toUpperCase()}</span>`;
      c.onclick = () => {
        matchCfg.mode = "challenge";
        matchCfg.challengeId = ch.id;
        matchCfg.formatKey = ch.formatKey;
        matchCfg.ballType = ch.formatKey === "test_dn" ? "pink" : "white";
        matchCfg.targetScore = ch.targetScore || null;
        matchCfg.light = ch.light;
        matchCfg.weather = ch.weather;
        matchCfg.pitch = ch.pitch;
        matchCfg.userChoice = ch.role;
        M.role = ch.role;
        go("game");
      };
      g.appendChild(c);
    });
  }

  // ---------------------------------------------------------
  // 18. CUSTOM TEAM CREATOR
  // ---------------------------------------------------------
  function renderCreateTeam() {
    const u = user();
    const box = document.getElementById("ctSavedList");
    const list = u?.customTeams || [];
    box.innerHTML = list.map((t) => `
      <div class="sel-card active" style="cursor:default;">
        <div style="display:flex;align-items:center;gap:8px;">
          <div class="team-badge" style="background:${esc(t.primary)};">${esc(t.badge)}</div>
          <div><strong>${esc(t.name)}</strong><div style="font-size:0.72rem;color:var(--muted);">${esc(t.short)} • ${esc(t.city)}</div></div>
        </div>
      </div>`).join("");
  }
  document.getElementById("saveCustomTeamBtn").onclick = () => {
    const u = user(); if (!u) return;
    const name = document.getElementById("ctName").value.trim() || "Royal Custom XI";
    const short = (document.getElementById("ctShort").value.trim() || "RCX").toUpperCase();
    const city = document.getElementById("ctCity").value.trim() || "Bengaluru";
    const badge = document.getElementById("ctBadge").value.trim() || "🐯";
    const primary = document.getElementById("ctPrimary").value;
    const secondary = document.getElementById("ctSecondary").value;
    const id = "ct_" + Date.now();
    u.customTeams.push({ id, name, short, city, badge, primary, secondary, helmet: "#111827", roster: D.TEAMS[0].roster.slice() });
    matchCfg.userTeamId = id;
    save(); A.levelUp(); renderCreateTeam();
  };

  // ---------------------------------------------------------
  // 19. VIRTUAL POINTS PLAYER AUCTION DRAFT
  // ---------------------------------------------------------
  function renderAuction() {
    const u = user(); if (!u) return;
    document.getElementById("aucPurseLbl").textContent = `${u.auctionPurse} pts`;
    const draftedIds = new Set((u.draftedSquad || []).map((p) => p.id));
    const available = D.AUCTION_POOL.filter((p) => !draftedIds.has(p.id));
    const lot = available[aucState.idx % Math.max(1, available.length)];

    if (!lot) {
      document.getElementById("aucPlayerName").textContent = "All Stars Drafted!";
      document.getElementById("aucRatings").textContent = "Head to Road to League or reset the auction.";
      document.getElementById("aucBidAmt").textContent = "DONE";
      document.getElementById("aucBidder").textContent = "—";
    } else {
      if (aucState.bid < lot.basePts) { aucState.bid = lot.basePts; aucState.leader = "Base Price"; }
      document.getElementById("aucRoleTag").textContent = lot.role;
      document.getElementById("aucPlayerName").textContent = lot.name;
      document.getElementById("aucRatings").textContent = `PWR ${lot.power} • TIM ${lot.timing} • BWL ${lot.bowling} • #${lot.jerseyNo}`;
      document.getElementById("aucBidAmt").textContent = `${aucState.bid} pts`;
      document.getElementById("aucBidder").textContent = `Highest: ${aucState.leader}`;
    }

    document.getElementById("aucSquadList").innerHTML = (u.draftedSquad || []).length
      ? u.draftedSquad.map((p) => `<div class="sel-card active" style="cursor:default;"><strong>${esc(p.name)}</strong><span style="font-size:0.74rem;color:var(--gold);">${esc(p.role)} • Bought: ${p.price || 0} pts</span></div>`).join("")
      : `<div style="color:var(--muted);font-size:0.84rem;">No players drafted yet. Place a bid above!</div>`;
  }
  function currentLot() {
    const u = user();
    const draftedIds = new Set((u?.draftedSquad || []).map((p) => p.id));
    const avail = D.AUCTION_POOL.filter((p) => !draftedIds.has(p.id));
    return avail[aucState.idx % Math.max(1, avail.length)] || null;
  }
  document.getElementById("aucBidBtn").onclick = () => {
    const u = user(); const lot = currentLot(); if (!u || !lot) return;
    const nextBid = aucState.bid + 20;
    if (u.auctionPurse < nextBid) { document.getElementById("aucMsg").textContent = "Not enough virtual points remaining!"; return; }
    aucState.bid = nextBid;
    aucState.leader = "YOU";
    A.click();
    // Occasional rival counter-bid
    if (Math.random() < 0.42 && aucState.bid < lot.basePts + 110) {
      setTimeout(() => {
        if (aucState.leader === "YOU") {
          aucState.bid += 20;
          aucState.leader = aucState.rivals[Math.floor(Math.random() * aucState.rivals.length)];
          document.getElementById("aucMsg").textContent = `${aucState.leader} raised the bid!`;
          renderAuction();
        }
      }, 450);
    } else {
      document.getElementById("aucMsg").textContent = "You lead the bid! Click HAMMER / SIGN to complete.";
    }
    renderAuction();
  };
  document.getElementById("aucBuyNowBtn").onclick = () => {
    const u = user(); const lot = currentLot(); if (!u || !lot) return;
    if (u.auctionPurse < aucState.bid) { document.getElementById("aucMsg").textContent = "Insufficient purse!"; return; }
    u.auctionPurse -= aucState.bid;
    u.draftedSquad.push({ ...lot, drafted: true, price: aucState.bid });
    aucState.bid = 0; aucState.leader = "Base Price"; aucState.idx += 1;
    save(); A.auctionHammer();
    document.getElementById("aucMsg").textContent = `SOLD! ${lot.name} joined your League squad!`;
    renderAuction();
  };
  document.getElementById("aucSkipBtn").onclick = () => {
    aucState.bid = 0; aucState.leader = "Base Price"; aucState.idx += 1;
    document.getElementById("aucMsg").textContent = "Skipped to next lot.";
    renderAuction();
  };
  document.getElementById("aucResetBtn").onclick = () => {
    const u = user(); if (!u) return;
    u.auctionPurse = 1000; u.draftedSquad = [];
    aucState.idx = 0; aucState.bid = 0; aucState.leader = "Base Price";
    save(); renderAuction();
  };

  // Boot!
  if (user()) {
    const u = user();
    A.configure(u.settings.sound, u.settings.commentaryLang);
    go("menu");
  } else {
    go("login");
  }
})();
