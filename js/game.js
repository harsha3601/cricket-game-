(() => {
  "use strict";

  // =========================================================
  // 1. CHARACTER ROSTER & BOWLER STYLES
  // =========================================================
  const BATTERS = [
    { id: "arjun",  name: "Arjun Verma",  short: "AV", role: "Power Hitter", jersey: "#1d4ed8", pants: "#1e3a8a", helmet: "#1e3a8a", skin: "#d69e72", power: 92, timing: 88, team: "MUMBAI BLUES" },
    { id: "rohan",  name: "Rohan Iyer",   short: "RI", role: "Classic Drive", jersey: "#eab308", pants: "#b45309", helmet: "#1e293b", skin: "#c98f64", power: 86, timing: 94, team: "CHENNAI KINGS" },
    { id: "kabir",  name: "Kabir Singh",  short: "KS", role: "360° Finisher", jersey: "#dc2626", pants: "#111827", helmet: "#111827", skin: "#dca479", power: 95, timing: 84, team: "ROYAL REDS" },
    { id: "dev",    name: "Dev Patel",    short: "DP", role: "Anchor Pro",   jersey: "#7c3aed", pants: "#2e1065", helmet: "#2e1065", skin: "#c6895e", power: 84, timing: 92, team: "KNIGHT PURPLES" },
    { id: "vikram", name: "Vikram Rao",   short: "VR", role: "Opener",       jersey: "#ea580c", pants: "#1f2937", helmet: "#1f2937", skin: "#d49a6f", power: 89, timing: 89, team: "SUNRISE ORANGE" },
    { id: "samir",  name: "Samir Khan",   short: "SK", role: "Loft Specialist", jersey: "#ec4899", pants: "#1e3a8a", helmet: "#1e3a8a", skin: "#e0ad84", power: 93, timing: 86, team: "PINK ROYALS" }
  ];

  const BOWLERS = {
    fast:  { label: "Express Fast", speed: 145, travelSec: 0.78, swing: 0.8,  jersey: "#ef4444", pants: "#1e293b" },
    swing: { label: "Swing Master", speed: 134, travelSec: 0.88, swing: 2.3,  jersey: "#0284c7", pants: "#0f172a" },
    spin:  { label: "Leg Spin",     speed: 92,  travelSec: 1.12, swing: 2.8,  jersey: "#16a34a", pants: "#14532d" }
  };

  // =========================================================
  // 2. PERSISTENT ACCOUNT SYSTEM (LOCALSTORAGE)
  // =========================================================
  const STORE_KEY = "cc27_3d_accounts_v1";

  function simpleHash(str, salt) {
    let h1 = 0xdeadbeef ^ salt.length;
    let h2 = 0x41c6ce57 ^ salt.length;
    const input = salt + ":" + str;
    for (let i = 0; i < input.length; i++) {
      const ch = input.charCodeAt(i);
      h1 = Math.imul(h1 ^ ch, 2654435761);
      h2 = Math.imul(h2 ^ ch, 1597334677);
    }
    h1 = Math.imul(h1 ^ (h1 >>> 16), 2246822507) ^ Math.imul(h2 ^ (h2 >>> 13), 3266489909);
    h2 = Math.imul(h2 ^ (h2 >>> 16), 2246822507) ^ Math.imul(h1 ^ (h1 >>> 13), 3266489909);
    return (h2 >>> 0).toString(16).padStart(8, "0") + (h1 >>> 0).toString(16).padStart(8, "0");
  }

  function loadStore() {
    try {
      const raw = localStorage.getItem(STORE_KEY);
      if (raw) return JSON.parse(raw);
    } catch {}
    return { activeEmail: null, users: [] };
  }

  function saveStore() {
    try { localStorage.setItem(STORE_KEY, JSON.stringify(store)); } catch {}
  }

  const store = loadStore();

  function activeUser() {
    if (!store.activeEmail) return null;
    return store.users.find((u) => u.email === store.activeEmail) || null;
  }

  // =========================================================
  // 3. WEB AUDIO SFX ENGINE
  // =========================================================
  let audioCtx = null;
  let soundEnabled = true;

  function getAudio() {
    if (!soundEnabled) return null;
    if (!audioCtx) {
      const Ctx = window.AudioContext || window.webkitAudioContext;
      if (!Ctx) return null;
      audioCtx = new Ctx();
    }
    if (audioCtx.state === "suspended") audioCtx.resume().catch(() => {});
    return audioCtx;
  }

  function tone(freq, dur, type = "sine", vol = 0.1, slideTo = null) {
    const ctx = getAudio();
    if (!ctx) return;
    const osc = ctx.createOscillator();
    const g = ctx.createGain();
    osc.type = type;
    osc.frequency.setValueAtTime(freq, ctx.currentTime);
    if (slideTo) osc.frequency.exponentialRampToValueAtTime(slideTo, ctx.currentTime + dur);
    g.gain.setValueAtTime(vol, ctx.currentTime);
    g.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + dur);
    osc.connect(g);
    g.connect(ctx.destination);
    osc.start();
    osc.stop(ctx.currentTime + dur);
  }

  function playCrowdRoar(duration = 0.85, strength = 0.08) {
    const ctx = getAudio();
    if (!ctx) return;
    const bufSize = Math.floor(ctx.sampleRate * duration);
    const buf = ctx.createBuffer(1, bufSize, ctx.sampleRate);
    const data = buf.getChannelData(0);
    for (let i = 0; i < bufSize; i++) data[i] = (Math.random() * 2 - 1) * 0.6;
    const src = ctx.createBufferSource();
    src.buffer = buf;
    const filter = ctx.createBiquadFilter();
    filter.type = "bandpass";
    filter.frequency.value = 680;
    filter.Q.value = 0.9;
    const g = ctx.createGain();
    g.gain.setValueAtTime(0.001, ctx.currentTime);
    g.gain.linearRampToValueAtTime(strength, ctx.currentTime + 0.1);
    g.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + duration);
    src.connect(filter);
    filter.connect(g);
    g.connect(ctx.destination);
    src.start();
  }

  const sfx = {
    batHit(runs) {
      tone(runs >= 4 ? 255 : 195, 0.085, "triangle", 0.25, 88);
      if (runs >= 6) {
        playCrowdRoar(1.3, 0.14);
        [523, 659, 784, 1046].forEach((f, i) => setTimeout(() => tone(f, 0.22, "triangle", 0.09), i * 85));
      } else if (runs >= 4) {
        playCrowdRoar(0.95, 0.1);
        setTimeout(() => tone(587, 0.16, "sine", 0.09, 784), 60);
      }
    },
    bounce() { tone(115, 0.055, "sine", 0.09, 55); },
    wicket() {
      tone(190, 0.12, "sawtooth", 0.16, 62);
      setTimeout(() => tone(135, 0.18, "square", 0.11, 50), 75);
      playCrowdRoar(0.75, 0.08);
    },
    click() { tone(520, 0.05, "sine", 0.05, 640); }
  };

  // =========================================================
  // 4. UI REFERENCES & SCREEN ROUTING
  // =========================================================
  const authScreen = document.getElementById("authScreen");
  const menuScreen = document.getElementById("menuScreen");
  const gameScreen = document.getElementById("gameScreen");

  let selectedBatter = BATTERS[0];
  let selectedBowlerKey = "fast";
  let selectedOvers = 1;
  let isNight = true;
  let camMode = "tv"; // tv | zoom | high
  let selectedPower = "drive"; // push | drive | loft

  function showScreen(screen) {
    authScreen.classList.toggle("hidden", screen !== "auth");
    menuScreen.classList.toggle("hidden", screen !== "menu");
    gameScreen.classList.toggle("hidden", screen !== "game");
    if (screen === "menu") refreshMenuStats();
    if (screen === "game") {
      initThreeIfNeeded();
      resizeThree();
      applyLighting();
      rebuildTeamKits();
      resetInnings();
    }
  }

  // ---- Auth Logic ----
  let isSignup = false;
  const tabLogin = document.getElementById("tabLogin");
  const tabSignup = document.getElementById("tabSignup");
  const usernameField = document.getElementById("usernameField");
  const authEmailLabel = document.getElementById("authEmailLabel");
  const authSubmitBtn = document.getElementById("authSubmitBtn");
  const authError = document.getElementById("authError");

  function setAuthMode(signup) {
    isSignup = signup;
    tabLogin.classList.toggle("active", !signup);
    tabSignup.classList.toggle("active", signup);
    usernameField.classList.toggle("hidden", !signup);
    authEmailLabel.textContent = signup ? "Email Address" : "Email or Player Name";
    authSubmitBtn.textContent = signup ? "Create Account & Play" : "Login & Enter Menu";
    authError.textContent = "";
  }

  tabLogin.addEventListener("click", () => setAuthMode(false));
  tabSignup.addEventListener("click", () => setAuthMode(true));

  document.getElementById("authForm").addEventListener("submit", (e) => {
    e.preventDefault();
    authError.textContent = "";
    const username = document.getElementById("authUsername").value.trim();
    const emailRaw = document.getElementById("authEmail").value.trim().toLowerCase();
    const password = document.getElementById("authPassword").value;

    if (isSignup) {
      if (username.length < 2) { authError.textContent = "Enter a player name (at least 2 letters)."; return; }
      if (!emailRaw.includes("@") || emailRaw.length < 5) { authError.textContent = "Enter a valid email address."; return; }
      if (password.length < 4) { authError.textContent = "Password must be at least 4 characters."; return; }
      if (store.users.some((u) => u.email === emailRaw)) { authError.textContent = "An account with this email already exists."; return; }

      const salt = Math.random().toString(36).slice(2) + Date.now().toString(36);
      const user = {
        username,
        email: emailRaw,
        salt,
        hash: simpleHash(password, salt),
        bestScore: 0,
        totalSixes: 0,
        matches: 0
      };
      store.users.push(user);
      store.activeEmail = user.email;
      saveStore();
      sfx.click();
      showScreen("menu");
    } else {
      if (!emailRaw || !password) { authError.textContent = "Enter your email/player name and password."; return; }
      const user = store.users.find((u) => u.email === emailRaw || u.username.toLowerCase() === emailRaw);
      if (!user || simpleHash(password, user.salt) !== user.hash) {
        authError.textContent = "Invalid login details. Try again or create an account.";
        return;
      }
      store.activeEmail = user.email;
      saveStore();
      sfx.click();
      showScreen("menu");
    }
  });

  document.getElementById("logoutBtn").addEventListener("click", () => {
    store.activeEmail = null;
    saveStore();
    document.getElementById("authPassword").value = "";
    showScreen("auth");
  });

  // ---- Main Menu & Character Selection ----
  const batterGrid = document.getElementById("batterGrid");
  function renderBatterCards() {
    batterGrid.innerHTML = "";
    BATTERS.forEach((b) => {
      const card = document.createElement("button");
      card.type = "button";
      card.className = "char-card" + (b.id === selectedBatter.id ? " selected" : "");
      card.innerHTML = `
        <div class="char-top">
          <div class="jersey-swatch" style="background:${b.jersey};">${b.short}</div>
          <div>
            <div class="char-name">${b.name}</div>
            <div class="char-role">${b.role}</div>
          </div>
        </div>
        <div class="mini-bar"><span>PWR</span><div class="mini-track"><div class="mini-fill" style="width:${b.power}%;background:#f5c542;"></div></div></div>
        <div class="mini-bar"><span>TIM</span><div class="mini-track"><div class="mini-fill" style="width:${b.timing}%;"></div></div></div>
      `;
      card.addEventListener("click", () => {
        selectedBatter = b;
        sfx.click();
        renderBatterCards();
        updateStartSummary();
      });
      batterGrid.appendChild(card);
    });
  }

  function updateStartSummary() {
    const bw = BOWLERS[selectedBowlerKey];
    const fmt = selectedOvers === 0 ? "Endless" : `${selectedOvers} Over${selectedOvers > 1 ? "s" : ""}`;
    document.getElementById("startSummary").innerHTML =
      `Batter: <strong>${selectedBatter.name}</strong> • Bowler: <strong>${bw.label}</strong> • <strong>${fmt}</strong> • ${isNight ? "Night" : "Day"}`;
  }

  function refreshMenuStats() {
    const u = activeUser();
    if (!u) return;
    document.getElementById("menuPlayerName").textContent = u.username;
    document.getElementById("menuBestScore").textContent = u.bestScore || 0;
    document.getElementById("menuTotalSixes").textContent = u.totalSixes || 0;
    document.getElementById("menuMatches").textContent = u.matches || 0;
  }

  document.querySelectorAll("#bowlerChips .opt-chip").forEach((btn) => {
    btn.addEventListener("click", () => {
      selectedBowlerKey = btn.dataset.bowler;
      document.querySelectorAll("#bowlerChips .opt-chip").forEach((b) => b.classList.toggle("active", b === btn));
      sfx.click();
      updateStartSummary();
    });
  });

  document.querySelectorAll("#oversChips .opt-chip").forEach((btn) => {
    btn.addEventListener("click", () => {
      selectedOvers = Number(btn.dataset.overs);
      document.querySelectorAll("#oversChips .opt-chip").forEach((b) => b.classList.toggle("active", b === btn));
      sfx.click();
      updateStartSummary();
    });
  });

  document.querySelectorAll("#lightChips .opt-chip").forEach((btn) => {
    btn.addEventListener("click", () => {
      isNight = btn.dataset.light === "night";
      document.querySelectorAll("#lightChips .opt-chip").forEach((b) => b.classList.toggle("active", b === btn));
      sfx.click();
      updateStartSummary();
    });
  });

  document.getElementById("quickStartBtn").addEventListener("click", () => showScreen("game"));
  document.getElementById("startMatchBtn").addEventListener("click", () => showScreen("game"));

  // =========================================================
  // 5. THREE.JS 3D CRICKET STADIUM ENGINE
  // =========================================================
  const threeCanvas = document.getElementById("threeCanvas");
  const swipeCanvas = document.getElementById("swipeCanvas");
  const swipeCtx = swipeCanvas.getContext("2d");

  let renderer, scene, camera;
  let hemiLight, dirLight, ambientLight;
  let floodLights = [];
  let starField, crowdPoints;
  let batterGroup, batPivot, batterJerseyMat, batterHelmetMat, batterPantsMat, batterSkinMat;
  let bowlerGroup, bowlerArmPivot, bowlerJerseyMat, bowlerPantsMat;
  let fielders = [];
  let ballMesh, trailMeshes = [];
  let nearStumps = [], nearBails = [], farStumps = [];
  let bailsFlying = false;
  let bailVels = [];
  let threeReady = false;

  const BOUNDARY_RADIUS = 56;
  const PITCH_HALF = 10.2;

  function makeTurfTexture() {
    const c = document.createElement("canvas");
    c.width = 512;
    c.height = 512;
    const g = c.getContext("2d");
    for (let i = 0; i < 16; i++) {
      g.fillStyle = i % 2 === 0 ? "#186a34" : "#1f7d3e";
      g.fillRect(0, i * 32, 512, 32);
    }
    g.strokeStyle = "rgba(255,255,255,0.03)";
    for (let i = 0; i < 300; i++) {
      g.fillStyle = i % 2 === 0 ? "rgba(255,255,255,0.04)" : "rgba(0,0,0,0.05)";
      g.fillRect(Math.random() * 512, Math.random() * 512, 3, 2);
    }
    const tex = new THREE.CanvasTexture(c);
    tex.wrapS = tex.wrapT = THREE.RepeatWrapping;
    tex.repeat.set(6, 6);
    return tex;
  }

  function makePitchTexture() {
    const c = document.createElement("canvas");
    c.width = 256;
    c.height = 1024;
    const g = c.getContext("2d");
    g.fillStyle = "#c9ab78";
    g.fillRect(0, 0, 256, 1024);
    for (let i = 0; i < 500; i++) {
      g.fillStyle = i % 2 === 0 ? "rgba(92,64,34,0.12)" : "rgba(245,232,199,0.15)";
      g.fillRect(Math.random() * 256, Math.random() * 1024, 4 + Math.random() * 8, 2);
    }
    // Creases
    g.fillStyle = "#ffffff";
    [110, 914].forEach((y) => {
      g.fillRect(10, y - 4, 236, 7);
      g.fillRect(40, y < 512 ? 0 : y, 6, 110);
      g.fillRect(210, y < 512 ? 0 : y, 6, 110);
    });
    return new THREE.CanvasTexture(c);
  }

  function buildStumps(zPos, collectBails) {
    const stumps = [];
    const bails = [];
    const woodMat = new THREE.MeshStandardMaterial({ color: 0xfef3c7, roughness: 0.5 });
    [-0.14, 0, 0.14].forEach((x) => {
      const m = new THREE.Mesh(new THREE.CylinderGeometry(0.025, 0.028, 0.78, 8), woodMat);
      m.position.set(x, 0.39, zPos);
      m.castShadow = true;
      scene.add(m);
      stumps.push({ mesh: m, homePos: m.position.clone(), vel: new THREE.Vector3(), rotVel: new THREE.Vector3() });
    });
    [-0.07, 0.07].forEach((x) => {
      const b = new THREE.Mesh(new THREE.CylinderGeometry(0.015, 0.015, 0.135, 6), new THREE.MeshStandardMaterial({ color: 0xf5c542, roughness: 0.4 }));
      b.rotation.z = Math.PI / 2;
      b.position.set(x, 0.80, zPos);
      scene.add(b);
      if (collectBails) bails.push({ mesh: b, homePos: b.position.clone(), vel: new THREE.Vector3(), rotVel: new THREE.Vector3() });
    });
    return { stumps, bails };
  }

  function buildCharacter(opts) {
    const g = new THREE.Group();
    const jerseyMat = new THREE.MeshStandardMaterial({ color: opts.jersey, roughness: 0.55 });
    const pantsMat = new THREE.MeshStandardMaterial({ color: opts.pants, roughness: 0.6 });
    const skinMat = new THREE.MeshStandardMaterial({ color: opts.skin, roughness: 0.65 });
    const helmetMat = new THREE.MeshStandardMaterial({ color: opts.helmet || opts.jersey, roughness: 0.3, metalness: 0.25 });
    const padMat = new THREE.MeshStandardMaterial({ color: 0xf8fafc, roughness: 0.5 });

    // Legs / Pads
    const leftLeg = new THREE.Mesh(new THREE.BoxGeometry(0.18, 0.78, 0.2), opts.pads ? padMat : pantsMat);
    leftLeg.position.set(-0.14, 0.39, 0);
    leftLeg.castShadow = true;
    const rightLeg = leftLeg.clone();
    rightLeg.position.set(0.14, 0.39, 0);
    g.add(leftLeg, rightLeg);

    // Shoes
    const shoeMat = new THREE.MeshStandardMaterial({ color: 0xffffff, roughness: 0.4 });
    [-0.14, 0.14].forEach((x) => {
      const shoe = new THREE.Mesh(new THREE.BoxGeometry(0.16, 0.09, 0.3), shoeMat);
      shoe.position.set(x, 0.045, -0.05);
      g.add(shoe);
    });

    // Torso
    const torso = new THREE.Mesh(new THREE.BoxGeometry(0.52, 0.66, 0.28), jerseyMat);
    torso.position.set(0, 1.12, 0);
    torso.castShadow = true;
    g.add(torso);

    // Head
    const head = new THREE.Mesh(new THREE.SphereGeometry(0.165, 14, 14), skinMat);
    head.position.set(0, 1.63, 0);
    head.castShadow = true;
    g.add(head);

    if (opts.hasHelmet) {
      const dome = new THREE.Mesh(new THREE.SphereGeometry(0.185, 14, 10, 0, Math.PI * 2, 0, Math.PI * 0.62), helmetMat);
      dome.position.set(0, 1.65, 0);
      g.add(dome);
      const visor = new THREE.Mesh(new THREE.BoxGeometry(0.24, 0.03, 0.14), helmetMat);
      visor.position.set(0, 1.64, -0.17);
      g.add(visor);
      const grille = new THREE.Mesh(new THREE.BoxGeometry(0.22, 0.07, 0.02), new THREE.MeshStandardMaterial({ color: 0xcbd5e1, metalness: 0.7, roughness: 0.2 }));
      grille.position.set(0, 1.56, -0.19);
      g.add(grille);
    } else if (opts.hat) {
      const brim = new THREE.Mesh(new THREE.CylinderGeometry(0.29, 0.29, 0.025, 16), padMat);
      brim.position.set(0, 1.76, 0);
      const top = new THREE.Mesh(new THREE.CylinderGeometry(0.14, 0.16, 0.14, 16), padMat);
      top.position.set(0, 1.83, 0);
      g.add(brim, top);
    }

    // Arms pivot
    const armPivot = new THREE.Group();
    armPivot.position.set(0.32, 1.38, 0);
    const armMesh = new THREE.Mesh(new THREE.BoxGeometry(0.15, 0.56, 0.15), jerseyMat);
    armMesh.position.set(0, -0.24, 0);
    armMesh.castShadow = true;
    armPivot.add(armMesh);
    g.add(armPivot);

    const leftArm = new THREE.Mesh(new THREE.BoxGeometry(0.15, 0.52, 0.15), jerseyMat);
    leftArm.position.set(-0.32, 1.15, 0);
    leftArm.castShadow = true;
    g.add(leftArm);

    let batObj = null;
    if (opts.hasBat) {
      const handle = new THREE.Mesh(new THREE.CylinderGeometry(0.022, 0.022, 0.34, 8), new THREE.MeshStandardMaterial({ color: 0x111827 }));
      handle.position.set(0, -0.58, -0.05);
      const blade = new THREE.Mesh(new THREE.BoxGeometry(0.115, 0.72, 0.045), new THREE.MeshStandardMaterial({ color: 0xe6c184, roughness: 0.45 }));
      blade.position.set(0, -0.95, -0.05);
      blade.castShadow = true;
      armPivot.add(handle, blade);
      batObj = armPivot;
    }

    return { group: g, armPivot, batObj, leftLeg, rightLeg, jerseyMat, pantsMat, helmetMat, skinMat };
  }

  function initThreeIfNeeded() {
    if (threeReady) return;
    if (typeof THREE === "undefined") {
      setComm("Could not load Three.js 3D library. Please check your internet connection and refresh.");
      return;
    }

    renderer = new THREE.WebGLRenderer({ canvas: threeCanvas, antialias: true, powerPreference: "high-performance" });
    renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2));
    renderer.shadowMap.enabled = true;
    renderer.shadowMap.type = THREE.PCFSoftShadowMap;

    scene = new THREE.Scene();
    camera = new THREE.PerspectiveCamera(50, window.innerWidth / window.innerHeight, 0.2, 420);

    // Lights
    ambientLight = new THREE.AmbientLight(0xffffff, 0.4);
    hemiLight = new THREE.HemisphereLight(0x88ccff, 0x154d2b, 0.75);
    dirLight = new THREE.DirectionalLight(0xffffff, 1.0);
    dirLight.position.set(22, 40, 26);
    dirLight.castShadow = true;
    dirLight.shadow.mapSize.width = 1024;
    dirLight.shadow.mapSize.height = 1024;
    dirLight.shadow.camera.near = 5;
    dirLight.shadow.camera.far = 140;
    const sc = 36;
    dirLight.shadow.camera.left = -sc;
    dirLight.shadow.camera.right = sc;
    dirLight.shadow.camera.top = sc;
    dirLight.shadow.camera.bottom = -sc;
    scene.add(ambientLight, hemiLight, dirLight);

    // Outfield Grass
    const outfield = new THREE.Mesh(
      new THREE.CircleGeometry(BOUNDARY_RADIUS + 8, 64),
      new THREE.MeshStandardMaterial({ map: makeTurfTexture(), roughness: 0.92 })
    );
    outfield.rotation.x = -Math.PI / 2;
    outfield.receiveShadow = true;
    scene.add(outfield);

    // 30-yard Inner Circle marking
    const innerRing = new THREE.Mesh(
      new THREE.RingGeometry(24.7, 25.0, 64),
      new THREE.MeshBasicMaterial({ color: 0xffffff, transparent: true, opacity: 0.55, side: THREE.DoubleSide })
    );
    innerRing.rotation.x = -Math.PI / 2;
    innerRing.position.y = 0.02;
    scene.add(innerRing);

    // Boundary Rope
    const rope = new THREE.Mesh(
      new THREE.TorusGeometry(BOUNDARY_RADIUS, 0.26, 10, 96),
      new THREE.MeshStandardMaterial({ color: 0xf5c542, emissive: 0x926b00, emissiveIntensity: 0.35 })
    );
    rope.rotation.x = Math.PI / 2;
    rope.position.y = 0.2;
    scene.add(rope);

    // LED Perimeter Boards
    const ledWall = new THREE.Mesh(
      new THREE.CylinderGeometry(BOUNDARY_RADIUS + 2.8, BOUNDARY_RADIUS + 2.8, 1.5, 64, 1, true),
      new THREE.MeshStandardMaterial({ color: 0x0ea5e9, emissive: 0x0369a1, emissiveIntensity: 0.55, side: THREE.DoubleSide })
    );
    ledWall.position.y = 0.75;
    scene.add(ledWall);

    // Stadium Tiered Stands
    const standMat1 = new THREE.MeshStandardMaterial({ color: 0x1e293b, roughness: 0.85, side: THREE.DoubleSide });
    const standMat2 = new THREE.MeshStandardMaterial({ color: 0x0f172a, roughness: 0.9, side: THREE.DoubleSide });
    const lowerBowl = new THREE.Mesh(new THREE.CylinderGeometry(BOUNDARY_RADIUS + 14, BOUNDARY_RADIUS + 3.2, 11, 48, 1, true), standMat1);
    lowerBowl.position.y = 5.5;
    const upperBowl = new THREE.Mesh(new THREE.CylinderGeometry(BOUNDARY_RADIUS + 22, BOUNDARY_RADIUS + 14, 10, 48, 1, true), standMat2);
    upperBowl.position.y = 15.5;
    const roofRing = new THREE.Mesh(
      new THREE.RingGeometry(BOUNDARY_RADIUS + 8, BOUNDARY_RADIUS + 24, 48),
      new THREE.MeshStandardMaterial({ color: 0x334155, side: THREE.DoubleSide, roughness: 0.7 })
    );
    roofRing.rotation.x = Math.PI / 2;
    roofRing.position.y = 20.6;
    scene.add(lowerBowl, upperBowl, roofRing);

    // Sightscreens
    const ssMat = new THREE.MeshStandardMaterial({ color: 0xf8fafc, emissive: 0x334155, emissiveIntensity: 0.2 });
    [-BOUNDARY_RADIUS - 1.5, BOUNDARY_RADIUS + 1.5].forEach((z) => {
      const ss = new THREE.Mesh(new THREE.BoxGeometry(10, 4.4, 0.4), ssMat);
      ss.position.set(0, 2.2, z);
      scene.add(ss);
    });

    // Animated Spectators Points Cloud
    const crowdCount = 900;
    const crowdPos = new Float32Array(crowdCount * 3);
    const crowdCol = new Float32Array(crowdCount * 3);
    const palette = [0xf5c542, 0x38bdf8, 0x22c55e, 0xef4444, 0xf8fafc, 0xec4899];
    for (let i = 0; i < crowdCount; i++) {
      const ang = Math.random() * Math.PI * 2;
      const tier = Math.random() > 0.45 ? 0 : 1;
      const r = BOUNDARY_RADIUS + (tier === 0 ? 5.5 + Math.random() * 7.5 : 15 + Math.random() * 6);
      crowdPos[i * 3] = Math.cos(ang) * r;
      crowdPos[i * 3 + 1] = tier === 0 ? 2 + Math.random() * 7.5 : 12 + Math.random() * 7.5;
      crowdPos[i * 3 + 2] = Math.sin(ang) * r;
      const c = new THREE.Color(palette[i % palette.length]);
      crowdCol[i * 3] = c.r;
      crowdCol[i * 3 + 1] = c.g;
      crowdCol[i * 3 + 2] = c.b;
    }
    const crowdGeo = new THREE.BufferGeometry();
    crowdGeo.setAttribute("position", new THREE.BufferAttribute(crowdPos, 3));
    crowdGeo.setAttribute("color", new THREE.BufferAttribute(crowdCol, 3));
    crowdPoints = new THREE.Points(crowdGeo, new THREE.PointsMaterial({ size: 1.05, vertexColors: true }));
    scene.add(crowdPoints);

    // Stars (Night Sky)
    const starPos = new Float32Array(260 * 3);
    for (let i = 0; i < 260; i++) {
      const theta = Math.random() * Math.PI * 2;
      const rad = 110 + Math.random() * 60;
      starPos[i * 3] = Math.cos(theta) * rad;
      starPos[i * 3 + 1] = 48 + Math.random() * 70;
      starPos[i * 3 + 2] = Math.sin(theta) * rad;
    }
    const starGeo = new THREE.BufferGeometry();
    starGeo.setAttribute("position", new THREE.BufferAttribute(starPos, 3));
    starField = new THREE.Points(starGeo, new THREE.PointsMaterial({ color: 0xffffff, size: 0.9 }));
    scene.add(starField);

    // 4 Floodlight Towers
    const towerCoords = [[42, -52], [-42, -52], [44, 52], [-44, 52]];
    towerCoords.forEach(([tx, tz]) => {
      const pole = new THREE.Mesh(
        new THREE.CylinderGeometry(0.45, 0.9, 34, 8),
        new THREE.MeshStandardMaterial({ color: 0x475569, metalness: 0.6, roughness: 0.5 })
      );
      pole.position.set(tx, 17, tz);
      const bank = new THREE.Mesh(
        new THREE.BoxGeometry(8, 3.8, 1.2),
        new THREE.MeshBasicMaterial({ color: 0xfffbeb })
      );
      bank.position.set(tx, 34, tz);
      bank.lookAt(0, 0, 0);
      const pl = new THREE.PointLight(0xfff7d6, 1.15, 110);
      pl.position.set(tx * 0.9, 32, tz * 0.9);
      scene.add(pole, bank, pl);
      floodLights.push({ bank, light: pl });
    });

    // Cricket Pitch
    const pitch = new THREE.Mesh(
      new THREE.PlaneGeometry(3.3, 22.8),
      new THREE.MeshStandardMaterial({ map: makePitchTexture(), roughness: 0.88 })
    );
    pitch.rotation.x = -Math.PI / 2;
    pitch.position.y = 0.03;
    pitch.receiveShadow = true;
    scene.add(pitch);

    // Stumps & Bails
    const nearSet = buildStumps(PITCH_HALF, true);
    nearStumps = nearSet.stumps;
    nearBails = nearSet.bails;
    const farSet = buildStumps(-PITCH_HALF, false);
    farStumps = farSet.stumps;

    // Batter (Striker)
    const batterChar = buildCharacter({
      jersey: selectedBatter.jersey,
      pants: selectedBatter.pants,
      helmet: selectedBatter.helmet,
      skin: selectedBatter.skin,
      hasHelmet: true,
      hasBat: true,
      pads: true
    });
    batterGroup = batterChar.group;
    batPivot = batterChar.batObj;
    batterJerseyMat = batterChar.jerseyMat;
    batterPantsMat = batterChar.pantsMat;
    batterHelmetMat = batterChar.helmetMat;
    batterSkinMat = batterChar.skinMat;
    batterGroup.position.set(-0.62, 0, PITCH_HALF - 1.15);
    batterGroup.rotation.y = Math.PI * 0.08;
    batPivot.rotation.x = 0.45;
    scene.add(batterGroup);

    // Bowler
    const bowlerChar = buildCharacter({ jersey: 0xef4444, pants: 0x1e293b, skin: 0xd69e72, hasHelmet: false, hasBat: false, pads: false });
    bowlerGroup = bowlerChar.group;
    bowlerArmPivot = bowlerChar.armPivot;
    bowlerJerseyMat = bowlerChar.jerseyMat;
    bowlerPantsMat = bowlerChar.pantsMat;
    bowlerGroup.position.set(0.5, 0, -PITCH_HALF - 5.5);
    bowlerGroup.rotation.y = Math.PI;
    scene.add(bowlerGroup);

    // Wicketkeeper
    const keeper = buildCharacter({ jersey: 0xef4444, pants: 0x1e293b, helmet: 0x1e293b, skin: 0xd49a6f, hasHelmet: true, pads: true });
    keeper.group.position.set(0.18, -0.18, PITCH_HALF + 3.2);
    keeper.group.scale.y = 0.85;
    scene.add(keeper.group);

    // Umpire
    const umpire = buildCharacter({ jersey: 0xf8fafc, pants: 0x111827, skin: 0xd69e72, hat: true });
    umpire.group.position.set(0.0, 0, -PITCH_HALF - 1.8);
    umpire.group.rotation.y = Math.PI;
    scene.add(umpire.group);

    // Fielders
    const fielderSpots = [
      [14, -4], [-15, -6], [22, -24], [-22, -22], [18, 12], [-18, 14]
    ];
    fielderSpots.forEach(([fx, fz]) => {
      const f = buildCharacter({ jersey: 0xef4444, pants: 0x1e293b, skin: 0xc98f64 });
      f.group.position.set(fx, 0, fz);
      f.group.lookAt(0, 0, 8);
      scene.add(f.group);
      fielders.push(f);
    });

    // Cricket Ball
    ballMesh = new THREE.Mesh(
      new THREE.SphereGeometry(0.145, 16, 16),
      new THREE.MeshStandardMaterial({ color: 0xef4444, emissive: 0x550000, emissiveIntensity: 0.35, roughness: 0.32 })
    );
    ballMesh.castShadow = true;
    ballMesh.visible = false;
    scene.add(ballMesh);

    // Ball Trail Dots
    for (let i = 0; i < 12; i++) {
      const tm = new THREE.Mesh(
        new THREE.SphereGeometry(0.11 * (1 - i / 14), 8, 8),
        new THREE.MeshBasicMaterial({ color: 0xf5c542, transparent: true, opacity: 0.55 * (1 - i / 12) })
      );
      tm.visible = false;
      scene.add(tm);
      trailMeshes.push(tm);
    }

    threeReady = true;
    applyLighting();
    rebuildTeamKits();
    window.addEventListener("resize", resizeThree);
    requestAnimationFrame(loop);
  }

  function resizeThree() {
    if (!threeReady) return;
    const w = window.innerWidth;
    const h = window.innerHeight;
    renderer.setSize(w, h);
    camera.aspect = w / h;
    camera.updateProjectionMatrix();

    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    swipeCanvas.width = Math.floor(w * dpr);
    swipeCanvas.height = Math.floor(h * dpr);
    swipeCtx.setTransform(dpr, 0, 0, dpr, 0, 0);
  }

  function applyLighting() {
    if (!threeReady) return;
    if (isNight) {
      scene.background = new THREE.Color(0x061022);
      scene.fog = new THREE.Fog(0x061022, 85, 220);
      ambientLight.intensity = 0.38;
      hemiLight.color.setHex(0x6699ff);
      hemiLight.intensity = 0.55;
      dirLight.intensity = 0.65;
      dirLight.color.setHex(0xe2e8f0);
      starField.visible = true;
      floodLights.forEach((f) => { f.bank.material.color.setHex(0xfffbeb); f.light.intensity = 1.25; });
    } else {
      scene.background = new THREE.Color(0x5da9f6);
      scene.fog = new THREE.Fog(0x93c5fd, 95, 240);
      ambientLight.intensity = 0.55;
      hemiLight.color.setHex(0xdbeafe);
      hemiLight.intensity = 0.95;
      dirLight.intensity = 1.35;
      dirLight.color.setHex(0xfff7ed);
      starField.visible = false;
      floodLights.forEach((f) => { f.bank.material.color.setHex(0x94a3b8); f.light.intensity = 0.0; });
    }
    const hudLightBtn = document.getElementById("hudLightBtn");
    hudLightBtn.textContent = isNight ? "Night" : "Day";
    hudLightBtn.classList.toggle("active", isNight);
  }

  function rebuildTeamKits() {
    if (!threeReady) return;
    batterJerseyMat.color.set(selectedBatter.jersey);
    batterPantsMat.color.set(selectedBatter.pants);
    batterHelmetMat.color.set(selectedBatter.helmet);
    batterSkinMat.color.set(selectedBatter.skin);
    const bw = BOWLERS[selectedBowlerKey];
    bowlerJerseyMat.color.set(bw.jersey);
    bowlerPantsMat.color.set(bw.pants);
    fielders.forEach((f) => {
      f.jerseyMat.color.set(bw.jersey);
      f.pantsMat.color.set(bw.pants);
    });
    document.getElementById("hudTeamLabel").textContent = selectedBatter.name.toUpperCase();
  }

  // =========================================================
  // 6. GAMEPLAY STATE, PHYSICS & SWIPE CONTROLS
  // =========================================================
  const hudScore = document.getElementById("hudScore");
  const hudOversMeta = document.getElementById("hudOversMeta");
  const hudBalls = document.getElementById("hudBalls");
  const timingNeedle = document.getElementById("timingNeedle");
  const eventBurst = document.getElementById("eventBurst");
  const swipeHint = document.getElementById("swipeHint");
  const gameActionBtn = document.getElementById("gameActionBtn");
  const commText = document.getElementById("commText");

  let runs = 0, wickets = 0, balls = 0, matchSixes = 0, ballLog = [], inningsOver = false;
  let phase = "ready"; // ready | runup | flight | hit | dead
  let runupT = 0;
  let flightT = 0;
  let ballPos = new THREE.Vector3();
  let ballVel = new THREE.Vector3();
  let ballSwing = 0;
  let bounced = false;
  let batAnimT = 0;
  let trailHistory = [];
  let crowdExcitement = 0;
  let burstTimer = 0;
  let shotOutcomeText = "";
  let camPosTarget = new THREE.Vector3(0, 4.2, 16.5);
  let camLookTarget = new THREE.Vector3(0, 1.0, -4);

  function setComm(t) { commText.textContent = t; }

  function showBurst(text, color) {
    eventBurst.textContent = text;
    eventBurst.style.color = color;
    eventBurst.classList.add("show");
    burstTimer = 1.25;
  }

  function updateHud() {
    const u = activeUser();
    const best = u ? u.bestScore || 0 : 0;
    const ovStr = `${Math.floor(balls / 6)}.${balls % 6}`;
    const capStr = selectedOvers === 0 ? "(∞)" : `(${selectedOvers}.0)`;
    const crr = balls > 0 ? ((runs * 6) / balls).toFixed(2) : "0.00";
    hudScore.textContent = `${runs} / ${wickets}`;
    hudOversMeta.textContent = `Overs ${ovStr} ${capStr} • Best: ${Math.max(best, runs)} • CRR ${crr}`;
    hudBalls.innerHTML = "";
    ballLog.slice(-6).forEach((item) => {
      const d = document.createElement("span");
      d.className = "ball-dot" + (item === "6" ? " six" : item === "4" ? " four" : item === "W" ? " wkt" : "");
      d.textContent = item;
      hudBalls.appendChild(d);
    });
  }

  function resetStumps() {
    bailsFlying = false;
    nearStumps.forEach((s) => { s.mesh.position.copy(s.homePos); s.mesh.rotation.set(0, 0, 0); });
    nearBails.forEach((b) => { b.mesh.position.copy(b.homePos); b.mesh.rotation.set(0, 0, Math.PI / 2); });
  }

  function triggerStumpsExplode() {
    bailsFlying = true;
    bailVels = nearBails.map((_, idx) => ({
      v: new THREE.Vector3((idx === 0 ? -1.8 : 1.9), 4.2 + Math.random() * 1.5, 4.5 + Math.random() * 2),
      r: new THREE.Vector3(8, 12, 10)
    }));
    nearStumps[1].mesh.rotation.x = 0.55;
    nearStumps[1].mesh.position.z += 0.25;
  }

  function resetInnings() {
    runs = 0; wickets = 0; balls = 0; matchSixes = 0; ballLog = []; inningsOver = false;
    phase = "ready";
    trailHistory = [];
    trailMeshes.forEach((m) => (m.visible = false));
    if (ballMesh) ballMesh.visible = false;
    resetStumps();
    gameActionBtn.textContent = "BOWL BALL";
    swipeHint.textContent = "Swipe up / left / right on the pitch to bat — or tap BOWL";
    setComm(`${selectedBatter.name} walks out to bat! Tap BOWL BALL or press Space to start.`);
    updateHud();
  }

  function startDelivery() {
    if (inningsOver) {
      resetInnings();
      return;
    }
    resetStumps();
    phase = "runup";
    runupT = 0;
    flightT = 0;
    bounced = false;
    trailHistory = [];
    trailMeshes.forEach((m) => (m.visible = false));
    if (ballMesh) ballMesh.visible = false;
    bowlerGroup.position.set(0.45, 0, -PITCH_HALF - 5.5);
    gameActionBtn.textContent = "SWING!";
    swipeHint.textContent = "SWIPE NOW as the ball hits the green timing zone!";
    setComm(`${BOWLERS[selectedBowlerKey].label} charges in to bowl...`);
  }

  function recordBallOutcome(runsScored, isWkt, label, color, commentary) {
    balls += 1;
    if (isWkt) {
      wickets += 1;
      ballLog.push("W");
      sfx.wicket();
    } else {
      runs += runsScored;
      if (runsScored === 6) matchSixes += 1;
      ballLog.push(runsScored === 0 ? "•" : String(runsScored));
      if (runsScored > 0) sfx.batHit(runsScored);
      else sfx.bounce();
    }

    if (runsScored >= 4) crowdExcitement = 1.6;
    showBurst(label, color);
    setComm(commentary);
    updateHud();

    // Update live best score immediately
    const u = activeUser();
    if (u && runs > (u.bestScore || 0)) {
      u.bestScore = runs;
      saveStore();
    }

    const done = (selectedOvers > 0 && balls >= selectedOvers * 6) || wickets >= 5;
    if (done) {
      inningsOver = true;
      gameActionBtn.textContent = "PLAY AGAIN";
      if (u) {
        u.matches = (u.matches || 0) + 1;
        u.totalSixes = (u.totalSixes || 0) + matchSixes;
        if (runs > (u.bestScore || 0)) u.bestScore = runs;
        saveStore();
      }
      setTimeout(() => {
        document.getElementById("sumRuns").textContent = runs;
        document.getElementById("sumSixes").textContent = matchSixes;
        document.getElementById("sumBest").textContent = u ? u.bestScore : runs;
        document.getElementById("summarySub").textContent = `${selectedBatter.name} finished ${runs}/${wickets} in ${Math.floor(balls / 6)}.${balls % 6} overs.`;
        document.getElementById("summaryModal").classList.add("open");
      }, 950);
    } else {
      gameActionBtn.textContent = "BOWL BALL";
    }
  }

  function swingBat(dirX = 0, powerMode = selectedPower) {
    if (phase !== "flight") return;
    batAnimT = 1.0;

    // Timing score based on distance from sweet spot (0.86)
    const diff = flightT - 0.86;
    const absDiff = Math.abs(diff);
    const skillBonus = (selectedBatter.timing - 82) * 0.0025;
    const powerFactor = selectedBatter.power / 90;

    let shotRuns = 0;
    let isOut = false;
    let label = "DOT";
    let color = "#cbd5e1";
    let line = "Solid defensive push.";
    let launchSpeed = 12;
    let launchElev = 0.25;

    if (powerMode === "loft") {
      if (absDiff < 0.095 + skillBonus) {
        shotRuns = 6; label = "SIX!"; color = "#f5c542";
        launchSpeed = 30.5 * powerFactor; launchElev = 0.54;
        line = "SIX! That's gone all the way over the boundary rope!";
      } else if (absDiff < 0.175 + skillBonus) {
        shotRuns = 4; label = "FOUR!"; color = "#22c55e";
        launchSpeed = 24.5; launchElev = 0.17;
        line = "What a magnificent FOUR screaming across the outfield!";
      } else if (absDiff < 0.25) {
        shotRuns = 2; label = "+2"; color = "#38bdf8";
        launchSpeed = 16; launchElev = 0.28;
        line = "Lofted into the gap for a quick couple!";
      } else {
        isOut = true; label = "CAUGHT!"; color = "#ef4444";
        launchSpeed = 14; launchElev = 0.72;
        line = "OUT! Mistimed the big shot and caught in the deep!";
      }
    } else if (powerMode === "drive") {
      if (absDiff < 0.075 + skillBonus) {
        shotRuns = Math.random() < 0.45 ? 6 : 4;
        label = shotRuns === 6 ? "SIX!" : "FOUR!";
        color = shotRuns === 6 ? "#f5c542" : "#22c55e";
        launchSpeed = shotRuns === 6 ? 29.5 : 24.0;
        launchElev = shotRuns === 6 ? 0.48 : 0.14;
        line = shotRuns === 6 ? "SIX! Textbook lofted drive clears the stadium!" : "What a fantastic shot! Clean cover drive for FOUR!";
      } else if (absDiff < 0.175 + skillBonus) {
        shotRuns = Math.random() < 0.45 ? 2 : 1;
        label = `+${shotRuns}`; color = "#38bdf8";
        launchSpeed = 14.5; launchElev = 0.14;
        line = "Crisp timing through the gap — easy running!";
      } else if (absDiff < 0.27) {
        shotRuns = 0; label = "DOT"; color = "#cbd5e1";
        launchSpeed = 7.5; launchElev = 0.1;
        line = "Straight to the fielder — no run.";
      } else {
        isOut = true; label = "BOWLED!"; color = "#ef4444";
        triggerStumpsExplode();
        line = "OUT! What a brilliant delivery — shattered the stumps!";
      }
    } else {
      // Push (safest)
      if (absDiff < 0.14 + skillBonus) {
        shotRuns = Math.random() < 0.2 ? 4 : (Math.random() < 0.65 ? 1 : 2);
        label = shotRuns === 4 ? "FOUR!" : `+${shotRuns}`;
        color = shotRuns === 4 ? "#22c55e" : "#38bdf8";
        launchSpeed = shotRuns === 4 ? 23.0 : 12.5;
        launchElev = 0.11;
        line = shotRuns === 4 ? "Timed push pierces the infield for FOUR!" : "Soft hands, quick single!";
      } else if (absDiff < 0.30) {
        shotRuns = 0; label = "DOT"; color = "#cbd5e1";
        launchSpeed = 5.5; launchElev = 0.08;
        line = "Watchfully defended back down the pitch.";
      } else {
        isOut = true; label = "BOWLED!"; color = "#ef4444";
        triggerStumpsExplode();
        line = "OUT! Too late on the push — timber!";
      }
    }

    // Apply 3D ball launch velocity directed down the ground (-Z)
    if (!isOut || label === "CAUGHT!") {
      const aimAngle = Math.max(-0.95, Math.min(0.95, dirX * 1.15 + (Math.random() - 0.5) * 0.18));
      ballVel.set(
        Math.sin(aimAngle) * launchSpeed,
        Math.sin(launchElev) * launchSpeed * 0.85 + 2.5,
        -Math.cos(aimAngle) * launchSpeed
      );
      phase = "hit";
    } else {
      ballVel.set((Math.random() - 0.5) * 2.5, 2.2, 4.5);
      phase = "dead";
    }

    shotOutcomeText = label;
    recordBallOutcome(shotRuns, isOut, label, color, line);
  }

  // ---- Touch Swipe & Mouse Drag on 3D Canvas ----
  let swipeStart = null;
  let swipePoints = [];

  function drawSwipeTrail() {
    swipeCtx.clearRect(0, 0, swipeCanvas.width, swipeCanvas.height);
    if (swipePoints.length < 2) return;
    swipeCtx.lineCap = "round";
    swipeCtx.lineJoin = "round";
    for (let i = 1; i < swipePoints.length; i++) {
      const a = swipePoints[i - 1];
      const b = swipePoints[i];
      swipeCtx.strokeStyle = `rgba(245, 197, 66, ${(i / swipePoints.length) * 0.9})`;
      swipeCtx.lineWidth = 3 + (i / swipePoints.length) * 6;
      swipeCtx.beginPath();
      swipeCtx.moveTo(a.x, a.y);
      swipeCtx.lineTo(b.x, b.y);
      swipeCtx.stroke();
    }
  }

  function bindSwipe() {
    const start = (x, y) => {
      swipeStart = { x, y, t: performance.now() };
      swipePoints = [{ x, y }];
    };
    const move = (x, y) => {
      if (!swipeStart) return;
      swipePoints.push({ x, y });
      if (swipePoints.length > 16) swipePoints.shift();
      drawSwipeTrail();
    };
    const end = (x, y) => {
      if (!swipeStart) return;
      const dx = x - swipeStart.x;
      const dy = y - swipeStart.y;
      const dist = Math.hypot(dx, dy);
      if (phase === "flight" && dist > 22) {
        const dirX = Math.max(-1, Math.min(1, dx / 140));
        const power = dist > 135 && dy < -50 ? "loft" : dist < 65 ? "push" : selectedPower;
        swingBat(dirX, power);
      } else if (phase === "ready" && dist < 14) {
        // Gentle tap doesn't accidentally fire from buttons
      }
      swipeStart = null;
      setTimeout(() => { swipePoints = []; drawSwipeTrail(); }, 120);
    };

    threeCanvas.addEventListener("pointerdown", (e) => { getAudio(); start(e.clientX, e.clientY); });
    window.addEventListener("pointermove", (e) => move(e.clientX, e.clientY));
    window.addEventListener("pointerup", (e) => end(e.clientX, e.clientY));
    window.addEventListener("pointercancel", () => { swipeStart = null; swipePoints = []; drawSwipeTrail(); });
  }
  bindSwipe();

  // ---- Buttons & Keyboard ----
  gameActionBtn.addEventListener("click", () => {
    getAudio();
    if (phase === "flight") swingBat((Math.random() - 0.5) * 0.45, selectedPower);
    else startDelivery();
  });

  document.querySelectorAll("[data-power]").forEach((btn) => {
    btn.addEventListener("click", () => {
      selectedPower = btn.dataset.power;
      document.querySelectorAll("[data-power]").forEach((b) => b.classList.toggle("active", b === btn));
      sfx.click();
    });
  });

  document.getElementById("hudCamBtn").addEventListener("click", (e) => {
    camMode = camMode === "tv" ? "zoom" : camMode === "zoom" ? "high" : "tv";
    e.currentTarget.textContent = `Cam: ${camMode.toUpperCase()}`;
    sfx.click();
  });

  document.getElementById("hudLightBtn").addEventListener("click", () => {
    isNight = !isNight;
    applyLighting();
    sfx.click();
  });

  document.getElementById("hudSoundBtn").addEventListener("click", (e) => {
    soundEnabled = !soundEnabled;
    e.currentTarget.textContent = soundEnabled ? "Sound: ON" : "Sound: OFF";
    e.currentTarget.classList.toggle("active", soundEnabled);
  });

  document.getElementById("hudMenuBtn").addEventListener("click", () => {
    document.getElementById("summaryModal").classList.remove("open");
    showScreen("menu");
  });

  document.getElementById("sumMenuBtn").addEventListener("click", () => {
    document.getElementById("summaryModal").classList.remove("open");
    showScreen("menu");
  });

  document.getElementById("sumReplayBtn").addEventListener("click", () => {
    document.getElementById("summaryModal").classList.remove("open");
    resetInnings();
  });

  window.addEventListener("keydown", (e) => {
    if (gameScreen.classList.contains("hidden")) return;
    if (e.code === "Space" || e.code === "Enter") {
      e.preventDefault();
      getAudio();
      if (phase === "flight") swingBat((Math.random() - 0.5) * 0.4, selectedPower);
      else startDelivery();
    } else if (e.code === "ArrowLeft" && phase === "flight") {
      swingBat(-0.75, selectedPower);
    } else if (e.code === "ArrowRight" && phase === "flight") {
      swingBat(0.75, selectedPower);
    } else if (e.key === "1") {
      selectedPower = "push";
    } else if (e.key === "2") {
      selectedPower = "drive";
    } else if (e.key === "3") {
      selectedPower = "loft";
    }
  });

  // =========================================================
  // 7. MAIN 3D ANIMATION LOOP
  // =========================================================
  let lastFrame = performance.now();

  function loop(ts) {
    requestAnimationFrame(loop);
    if (!threeReady || gameScreen.classList.contains("hidden")) return;
    const dt = Math.min(0.05, (ts - lastFrame) / 1000);
    lastFrame = ts;

    // Crowd cheering excitement
    if (crowdExcitement > 0) {
      crowdExcitement = Math.max(0, crowdExcitement - dt);
      crowdPoints.position.y = Math.sin(ts * 0.028) * 0.55 * crowdExcitement;
    } else {
      crowdPoints.position.y = Math.sin(ts * 0.004) * 0.08;
    }

    // Batter bat animation
    if (batAnimT > 0) {
      batAnimT = Math.max(0, batAnimT - dt * 3.4);
      batPivot.rotation.x = 0.45 + Math.sin((1 - batAnimT) * Math.PI) * 1.95;
      batPivot.rotation.z = Math.sin((1 - batAnimT) * Math.PI) * 0.35;
    } else {
      batPivot.rotation.x = 0.45 + Math.sin(ts * 0.005) * 0.05;
      batPivot.rotation.z = 0;
    }

    // Flying bails on BOWLED!
    if (bailsFlying) {
      nearBails.forEach((b, idx) => {
        const bv = bailVels[idx];
        bv.v.y -= 13.5 * dt;
        b.mesh.position.addScaledVector(bv.v, dt);
        b.mesh.rotation.x += bv.r.x * dt;
        b.mesh.rotation.y += bv.r.y * dt;
        if (b.mesh.position.y < 0.05) { b.mesh.position.y = 0.05; bv.v.multiplyScalar(0.45); }
      });
    }

    const bw = BOWLERS[selectedBowlerKey];

    // Phase updates
    if (phase === "runup") {
      runupT += dt * 1.45;
      const z = -PITCH_HALF - 5.5 + runupT * 5.2;
      bowlerGroup.position.z = z;
      bowlerGroup.position.y = Math.abs(Math.sin(runupT * 12)) * 0.16;
      bowlerArmPivot.rotation.x = -runupT * 8;
      if (runupT >= 1.0) {
        phase = "flight";
        flightT = 0;
        ballSwing = (Math.random() - 0.5) * 2 * bw.swing;
        ballPos.set(0.35, 1.95, -PITCH_HALF + 0.3);
        ballMesh.position.copy(ballPos);
        ballMesh.visible = true;
      }
      timingNeedle.style.left = "8%";
    } else if (phase === "flight") {
      flightT += dt / bw.travelSec;
      const p = Math.min(1.08, flightT);
      const z = -PITCH_HALF + 0.3 + p * (PITCH_HALF * 2 - 1.2);
      const bounceFrac = 0.62;
      let y;
      if (p < bounceFrac) {
        const u = p / bounceFrac;
        y = 1.95 * (1 - u * u) + 0.15;
      } else {
        const u = (p - bounceFrac) / (1 - bounceFrac);
        y = 0.15 + Math.sin(u * Math.PI * 0.85) * (selectedBowlerKey === "spin" ? 1.45 : 1.05);
        if (!bounced) { bounced = true; sfx.bounce(); }
      }
      const x = 0.35 * (1 - p) + Math.sin(p * Math.PI) * ballSwing * 0.45;
      ballPos.set(x, y, z);
      ballMesh.position.copy(ballPos);
      ballMesh.rotation.x += dt * 22;

      trailHistory.unshift(ballPos.clone());
      if (trailHistory.length > trailMeshes.length) trailHistory.pop();

      timingNeedle.style.left = `${Math.max(4, Math.min(96, (p / 1.02) * 100))}%`;

      if (flightT >= 1.03) {
        phase = "dead";
        triggerStumpsExplode();
        recordBallOutcome(0, true, "BOWLED!", "#ef4444", "OUT! You missed it completely — clean bowled!");
      }
    } else if (phase === "hit") {
      ballVel.y -= 13.8 * dt;
      ballPos.addScaledVector(ballVel, dt);
      if (ballPos.y < 0.15) {
        ballPos.y = 0.15;
        ballVel.y = Math.abs(ballVel.y) * 0.42;
        ballVel.x *= 0.84;
        ballVel.z *= 0.84;
        sfx.bounce();
      }
      ballMesh.position.copy(ballPos);
      trailHistory.unshift(ballPos.clone());
      if (trailHistory.length > trailMeshes.length) trailHistory.pop();

      // Fielders look at ball
      fielders.forEach((f) => f.group.lookAt(ballPos.x, 0, ballPos.z));
      timingNeedle.style.left = "50%";
    } else {
      timingNeedle.style.left = "50%";
    }

    // Update trail dots
    trailMeshes.forEach((m, i) => {
      if (trailHistory[i] && (phase === "flight" || phase === "hit")) {
        m.position.copy(trailHistory[i]);
        m.visible = true;
      } else {
        m.visible = false;
      }
    });

    // Camera tracking
    if (phase === "hit" && (shotOutcomeText === "SIX!" || shotOutcomeText === "FOUR!")) {
      camPosTarget.set(ballPos.x * 0.25, 5.5 + Math.max(0, ballPos.y * 0.35), Math.max(10, ballPos.z + 18));
      camLookTarget.copy(ballPos);
    } else if (camMode === "zoom") {
      camPosTarget.set(-0.9, 2.7, 14.3);
      camLookTarget.set(0, 1.2, -5);
    } else if (camMode === "high") {
      camPosTarget.set(0, 14.5, 22);
      camLookTarget.set(0, 0.5, -2);
    } else {
      camPosTarget.set(0.15, 4.4, 16.8);
      camLookTarget.set(0, 1.1, -6);
    }

    camera.position.lerp(camPosTarget, Math.min(1, dt * 4.2));
    camera.lookAt(camLookTarget);

    if (burstTimer > 0) {
      burstTimer -= dt;
      if (burstTimer <= 0) eventBurst.classList.remove("show");
    }

    renderer.render(scene, camera);
  }

  // =========================================================
  // 8. BOOTSTRAP
  // =========================================================
  renderBatterCards();
  updateStartSummary();
  if (activeUser()) {
    showScreen("menu");
  } else {
    showScreen("auth");
  }
})();
