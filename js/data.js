/* =====================================================================
   KING CRICKET 3D — Data, Rosters, Stadiums, Commentary & Storage
   ===================================================================== */
window.KC_DATA = (() => {
  "use strict";

  const STORE_KEY = "king_cricket_3d_store_v1";

  const DEFAULT_KEYS = {
    moveUp: "KeyW",
    moveLeft: "KeyA",
    moveDown: "KeyS",
    moveRight: "KeyD",
    aimLeft: "ArrowLeft",
    aimRight: "ArrowRight",
    aimUp: "ArrowUp",
    aimDown: "ArrowDown",
    action: "Space",
    run: "KeyR",
    stopRun: "KeyT",
    bowl: "KeyB",
    field: "KeyF",
    catchBall: "KeyC",
    throwBall: "KeyX",
    camera: "KeyV",
    pause: "Escape"
  };

  const STADIUMS = [
    {
      id: "royal_crown",
      name: "Royal Crown Arena",
      city: "Bengaluru",
      capacity: "58,000",
      pitchDefault: "flat",
      turfA: "#166534",
      turfB: "#1d7e42",
      standA: "#1e293b",
      standB: "#0f172a",
      boardColor: "#eab308",
      boundary: 56,
      roof: "#334155",
      desc: "High-scoring bowl with electric floodlights and massive sightscreens."
    },
    {
      id: "skyline_oval",
      name: "Skyline Oval",
      city: "Mumbai",
      capacity: "62,000",
      pitchDefault: "seam",
      turfA: "#14532d",
      turfB: "#196f3d",
      standA: "#1d3557",
      standB: "#0b192c",
      boardColor: "#0ea5e9",
      boundary: 58,
      roof: "#1e3a5f",
      desc: "Coastal breeze boosts swing under dramatic glowing twilight arches."
    },
    {
      id: "coastal_breeze",
      name: "Coastal Breeze Ground",
      city: "Chennai",
      capacity: "50,000",
      pitchDefault: "spin",
      turfA: "#1b5e20",
      turfB: "#257a2c",
      standA: "#422006",
      standB: "#271405",
      boardColor: "#f59e0b",
      boundary: 55,
      roof: "#475569",
      desc: "Dry turning track where leg spinners and clever slower balls thrive."
    },
    {
      id: "emerald_dome",
      name: "Emerald Grand Dome",
      city: "Mysuru",
      capacity: "46,000",
      pitchDefault: "flat",
      turfA: "#065f46",
      turfB: "#047857",
      standA: "#1e1b4b",
      standB: "#0f0d2b",
      boardColor: "#22c55e",
      boundary: 54,
      roof: "#312e81",
      desc: "Fast outfield, steep grandstands, and thunderous crowd echoes."
    }
  ];

  const PITCH_TYPES = {
    flat: { label: "Flat (Batting)", color: "#c9ab78", bounce: 1.0, turn: 0.7, seam: 0.6 },
    seam: { label: "Green Seam",     color: "#98a96d", bounce: 1.18, turn: 0.85, seam: 1.35 },
    spin: { label: "Dusty Spin",     color: "#b7986c", bounce: 0.92, turn: 1.45, seam: 0.75 }
  };

  const FORMATS = {
    custom1: { label: "1 Over Sprint", overs: 1, wickets: 5, kind: "quick" },
    custom2: { label: "2 Overs Blitz", overs: 2, wickets: 6, kind: "quick" },
    custom5: { label: "5 Overs Clash", overs: 5, wickets: 8, kind: "quick" },
    t20:     { label: "T20 (20 Overs)", overs: 20, wickets: 10, kind: "t20" },
    odi:     { label: "ODI (50 Overs)", overs: 50, wickets: 10, kind: "odi" },
    test:    { label: "Test Match (90 Ov)", overs: 90, wickets: 10, kind: "test" }
  };

  const BOWL_STYLES = {
    fast:    { label: "Express Fast",   baseSpeed: 146, travel: 0.76, swing: 0.9,  spin: 0.1, staminaCost: 9 },
    medium:  { label: "Medium Pace",    baseSpeed: 129, travel: 0.88, swing: 1.6,  spin: 0.2, staminaCost: 6 },
    spin:    { label: "Leg Spin",       baseSpeed: 91,  travel: 1.12, swing: 0.4,  spin: 2.8, staminaCost: 4 },
    inswing: { label: "Inswing",        baseSpeed: 136, travel: 0.84, swing: 2.5,  spin: 0.1, staminaCost: 7 },
    outswing:{ label: "Outswing",       baseSpeed: 136, travel: 0.84, swing: -2.5, spin: 0.1, staminaCost: 7 },
    yorker:  { label: "Toe Yorker",     baseSpeed: 144, travel: 0.78, swing: 0.7,  spin: 0.0, staminaCost: 9, lengthOverride: 0.94 },
    bouncer: { label: "Sharp Bouncer",  baseSpeed: 142, travel: 0.78, swing: 0.4,  spin: 0.0, staminaCost: 9, lengthOverride: 0.34 },
    fulltoss:{ label: "High Full Toss", baseSpeed: 118, travel: 0.90, swing: 0.3,  spin: 0.0, staminaCost: 5, lengthOverride: 1.05 },
    slower:  { label: "Slower Cutter",  baseSpeed: 104, travel: 1.04, swing: 1.1,  spin: 1.6, staminaCost: 6 }
  };

  const BASE_PLAYERS = [
    ["Arjun Rao",     "BAT", 92, 90, 52, "18"],
    ["Rohan Nair",    "BAT", 88, 93, 45, "45"],
    ["Kabir Mehta",   "AR",  89, 86, 82, "33"],
    ["Vikram Joshi",  "WK",  86, 88, 30, "07"],
    ["Dev Kulkarni",  "BAT", 91, 87, 40, "12"],
    ["Samir Verma",   "AR",  83, 84, 86, "19"],
    ["Nikhil Hegde",  "BOWL",58, 65, 92, "93"],
    ["Pranav Shetty", "BOWL",54, 62, 90, "24"],
    ["Kiran Gowda",   "BOWL",60, 68, 89, "66"],
    ["Siddharth Das", "BOWL",50, 60, 91, "11"],
    ["Aarav Menon",   "BAT", 85, 89, 48, "27"]
  ];

  function makeRoster(prefix, namesOverride) {
    return BASE_PLAYERS.map((p, idx) => ({
      id: `${prefix}_${idx}`,
      name: (namesOverride && namesOverride[idx]) ? namesOverride[idx] : p[0],
      role: p[1],
      power: Math.max(45, Math.min(97, p[2] + ((idx * 3 + prefix.length) % 7) - 3)),
      timing: Math.max(45, Math.min(97, p[3] + ((idx * 5 + prefix.length) % 7) - 3)),
      bowling: Math.max(30, Math.min(97, p[4] + ((idx * 2 + prefix.length) % 7) - 3)),
      jerseyNo: p[5]
    }));
  }

  const TEAMS = [
    {
      id: "krc", name: "King Royals", short: "KRC", city: "Bengaluru",
      primary: "#dc2626", secondary: "#f5c542", helmet: "#111827", badge: "👑",
      roster: makeRoster("krc", ["Viraj King", "Arjun Rao", "Dev Kulkarni", "Rishabh Sen", "Kabir Mehta", "Samir Verma", "Nikhil Hegde", "Pranav Shetty", "Kiran Gowda", "Siddharth Das", "Aarav Menon"])
    },
    {
      id: "mbt", name: "Mumbai Titans", short: "MBT", city: "Mumbai",
      primary: "#1d4ed8", secondary: "#38bdf8", helmet: "#1e3a8a", badge: "🌊",
      roster: makeRoster("mbt", ["Rohan Nair", "Ishaan Patel", "Surya Bhat", "Tilak Roy", "Hardik Joshi", "Tim Cross", "Jasprit Singh", "Trent Cole", "Piyush Kumar", "Akash Gill", "Naman Shah"])
    },
    {
      id: "csk", name: "Chennai Monarchs", short: "CMK", city: "Chennai",
      primary: "#eab308", secondary: "#1e3a8a", helmet: "#1e293b", badge: "🦁",
      roster: makeRoster("csk", ["Rutu Raj", "Devon Finch", "Ajinkya Rao", "Shivam Dube", "Mo Ali", "Mahendra K", "Jadeja R", "Deepak Ch", "Matheesha P", "Tushar D", "Sameer Riz"])
    },
    {
      id: "kkn", name: "Kolkata Knights", short: "KKN", city: "Kolkata",
      primary: "#7c3aed", secondary: "#f5c542", helmet: "#2e1065", badge: "⚔️",
      roster: makeRoster("kkn", ["Shreyas I", "Sunil Nar", "Phil Salt", "Venkat A", "Rinku S", "Andre R", "Nitish R", "Varun C", "Harshit R", "Mitchell S", "Ramandeep"])
    },
    {
      id: "srh", name: "Sunrise Strikers", short: "SRH", city: "Hyderabad",
      primary: "#ea580c", secondary: "#111827", helmet: "#1f2937", badge: "🔥",
      roster: makeRoster("srh", ["Travis H", "Abhishek S", "Aiden M", "Heinrich K", "Nitish K", "Shahbaz A", "Pat Cum", "Bhuvnesh K", "T Natarajan", "Mayank M", "Abdul S"])
    },
    {
      id: "rrp", name: "Royal Panthers", short: "RRP", city: "Jaipur",
      primary: "#ec4899", secondary: "#1d4ed8", helmet: "#1e3a8a", badge: "🐆",
      roster: makeRoster("rrp", ["Sanju S", "Yashasvi J", "Jos Buttler", "Riyan P", "Shimron H", "Dhruv J", "Ravichand A", "Trent B", "Yuzi Ch", "Sandeep S", "Avesh K"])
    },
    {
      id: "dch", name: "Delhi Chargers", short: "DCH", city: "Delhi",
      primary: "#0284c7", secondary: "#ef4444", helmet: "#0c4a6e", badge: "⚡",
      roster: makeRoster("dch", ["David W", "Prithvi S", "Jake Fraser", "Pant R", "Tristan S", "Axar P", "Kuldeep Y", "Anrich N", "Khaleel A", "Mukesh K", "Abhishek P"])
    },
    {
      id: "glw", name: "Gujarat Lions", short: "GLW", city: "Ahmedabad",
      primary: "#0f766e", secondary: "#f5c542", helmet: "#134e4a", badge: "🛡️",
      roster: makeRoster("glw", ["Shubman G", "Sai Sud", "Wriddhi S", "David Mill", "Rahul Tew", "Vijay Sh", "Rashid Kh", "Mohit Sh", "Noor Ah", "Umesh Y", "Spencer J"])
    }
  ];

  const COSMETICS = {
    bats: [
      { id: "classic", name: "English Willow", color: "#e6c184", grip: "#111827", cost: 0 },
      { id: "gold",    name: "Royal Gold Blade", color: "#f5c542", grip: "#7f1d1d", cost: 25 },
      { id: "flame",   name: "Crimson Flame",    color: "#ef4444", grip: "#f8fafc", cost: 40 },
      { id: "ice",     name: "Glacier Carbon",   color: "#38bdf8", grip: "#0f172a", cost: 55 }
    ],
    gloves: [
      { id: "white",   name: "Pro White",  color: "#f8fafc", cost: 0 },
      { id: "gold",    name: "Champion Gold", color: "#f5c542", cost: 15 },
      { id: "cyan",    name: "Electric Cyan", color: "#38bdf8", cost: 20 }
    ],
    pads: [
      { id: "white",   name: "Classic White", color: "#f8fafc", cost: 0 },
      { id: "navy",    name: "Midnight Navy", color: "#1e3a8a", cost: 20 },
      { id: "emerald", name: "Turf Emerald",  color: "#16a34a", cost: 25 }
    ]
  };

  const DEFAULT_SHOT_PRESETS = [
    { id: "preset_cover",   name: "Cover Drive",     angle: 0.55,  power: "drive", foot: "front" },
    { id: "preset_pull",    name: "Pull Shot",       angle: -0.78, power: "loft",  foot: "back" },
    { id: "preset_straight",name: "Straight Six",    angle: 0.0,   power: "loft",  foot: "front" },
    { id: "preset_sweep",   name: "Leg Sweep",       angle: -0.92, power: "drive", foot: "front" },
    { id: "preset_cut",     name: "Square Cut",      angle: 0.90,  power: "drive", foot: "back" },
    { id: "preset_defend",  name: "Solid Block",     angle: 0.0,   power: "defend",foot: "front" }
  ];

  // Original English & Kannada commentary pools
  const COMMENTARY = {
    en: {
      six: [
        "SIX! That's sailed high into the stadium stands!",
        "MONSTROUS HIT! Clean as a whistle for SIX!",
        "The crowd goes wild — what a towering MAXIMUM!"
      ],
      four: [
        "FOUR! Cracked through the covers to the rope!",
        "What a magnificent shot! Racing away for FOUR!",
        "Superb timing — pure boundary class!"
      ],
      wicket: [
        "OUT! What a brilliant delivery — timber!",
        "WICKET! The stumps are shattered, huge roar!",
        "Gone! Mistimed into safe hands!"
      ],
      run: [
        "Quick single taken between the wickets!",
        "Driven into the gap — comfortable running!",
        "Great placement, keeps the scoreboard ticking."
      ],
      dot: [
        "Watchfully defended, no run.",
        "Good line and length from the bowler!",
        "Right into the fielder's hands, dot ball."
      ],
      edge: [
        "Thick edge flies safely! Tight moment!",
        "Ooh, sharp bounce beats the outside edge!"
      ]
    },
    kn: {
      six: [
        "ಸಿಕ್ಸ್! ಚೆಂಡು ಸ್ಟೇಡಿಯಂ ಗ್ಯಾಲರಿಗೆ ಹಾರಿದೆ!",
        "ಅದ್ಭುತ ಶಾಟ್! ಭರ್ಜರಿ ಸಿಕ್ಸರ್!",
        "ಪ್ರೇಕ್ಷಕರ ಘೋಷಣೆ — ಅದ್ಭುತ ಮ್ಯಾಕ್ಸಿಮಮ್!"
      ],
      four: [
        "ಫೋರ್! ಬೌಂಡರಿ ಗೆರೆಯತ್ತ ಚೆಂಡು ವೇಗವಾಗಿ ಓಡಿದೆ!",
        "ಸೂಪರ್ ಟೈಮಿಂಗ್! ಸುಂದರ ಬೌಂಡರಿ!",
        "ಕವರ್ಸ್ ಮೂಲಕ ಅತ್ಯುತ್ತಮ ನಾಲ್ಕು ರನ್!"
      ],
      wicket: [
        "ಔಟ್! ಅದ್ಭುತ ಬೌಲಿಂಗ್ — ಸ್ಟಂಪ್ಸ್ ಉರುಳಿವೆ!",
        "ವಿಕೆಟ್! ಕ್ರೀಡಾಂಗಣದಲ್ಲಿ ಭಾರಿ ಸಂಭ್ರಮ!",
        "ಕ್ಯಾಚ್! ಬ್ಯಾಟರ್ ಪೆವಿಲಿಯನ್‌ಗೆ ಮರಳಿದ್ದಾರೆ!"
      ],
      run: [
        "ವೇಗವಾಗಿ ಒಂದು ರನ್ ಪೂರ್ಣಗೊಳಿಸಿದ್ದಾರೆ!",
        "ಉತ್ತಮ ಪ್ಲೇಸ್‌ಮೆಂಟ್, ಸ್ಕೋರ್‌ಬೋರ್ಡ್ ಚಲಿಸುತ್ತಿದೆ.",
        "ಗ್ಯಾಪ್‌ನಲ್ಲಿ ಆಡಿ ಸುಲಭ ರನ್ ಗಳಿಸಿದ್ದಾರೆ."
      ],
      dot: [
        "ಉತ್ತಮ ರಕ್ಷಣಾತ್ಮಕ ಶಾಟ್, ರನ್ ಇಲ್ಲ.",
        "ಬೌಲರ್‌ನಿಂದ ಕರಾರುವಾಕ್ ಲೈನ್ ಮತ್ತು ಲೆಂತ್!",
        "ಫೀಲ್ಡರ್ ಕೈಗೆ ನೇರವಾಗಿ ಹೋದ ಚೆಂಡು."
      ],
      edge: [
        "ಎಡ್ಜ್ ಆಯಿತು ಆದರೆ ಸುರಕ್ಷಿತವಾಗಿ ಬಿದ್ದಿದೆ!",
        "ಬ್ಯಾಟ್ ಅಂಚಿಗೆ ತಪ್ಪಿ ಹೋದ ತೀಕ್ಷ್ಣ ಎಸೆತ!"
      ]
    }
  };

  function pickLine(lang, event) {
    if (lang === "off") return "";
    const pack = COMMENTARY[lang] || COMMENTARY.en;
    const list = pack[event] || pack.dot;
    return list[Math.floor(Math.random() * list.length)];
  }

  function hashPw(str, salt) {
    let h1 = 0xdeadbeef ^ salt.length;
    let h2 = 0x41c6ce57 ^ salt.length;
    const input = salt + ":" + str;
    for (let i = 0; i < input.length; i++) {
      const ch = input.charCodeAt(i);
      h1 = Math.imul(h1 ^ ch, 2654435761);
      h2 = Math.imul(h2 ^ ch, 1597334677);
    }
    return ((h1 >>> 0).toString(16).padStart(8, "0")) + ((h2 >>> 0).toString(16).padStart(8, "0"));
  }

  function defaultProfile(name, isGuest = false) {
    return {
      id: "kc_" + Date.now() + "_" + Math.floor(Math.random() * 999),
      name: name || "King Striker",
      email: isGuest ? "" : "",
      isGuest,
      salt: "",
      hash: "",
      coins: 50,
      xp: 0,
      level: 1,
      matches: 0,
      wins: 0,
      runs: 0,
      wickets: 0,
      sixes: 0,
      fours: 0,
      bestScore: 0,
      tournamentsWon: 0,
      careerLog: [],
      custom: {
        jerseyName: name || "KING",
        jerseyNo: "18",
        primary: "#dc2626",
        helmet: "#111827",
        skin: "#d69e72",
        batId: "classic",
        gloveId: "white",
        padId: "white"
      },
      unlockedBats: ["classic"],
      unlockedGloves: ["white"],
      unlockedPads: ["white"],
      shotPresets: DEFAULT_SHOT_PRESETS.slice(),
      keys: Object.assign({}, DEFAULT_KEYS),
      settings: {
        sound: true,
        commentaryLang: "en",
        graphics: "high",
        camera: "tv",
        fieldingMode: "auto"
      }
    };
  }

  function loadStore() {
    try {
      const raw = localStorage.getItem(STORE_KEY);
      if (raw) {
        const parsed = JSON.parse(raw);
        if (parsed && Array.isArray(parsed.users)) return parsed;
      }
    } catch {}
    return { activeId: null, users: [] };
  }

  function saveStore(store) {
    try { localStorage.setItem(STORE_KEY, JSON.stringify(store)); } catch {}
  }

  function xpReq(lv) { return 100 + (Math.max(1, lv) - 1) * 75; }
  function rankFor(lv) {
    if (lv >= 20) return "Cricket Legend";
    if (lv >= 15) return "All-Time King";
    if (lv >= 10) return "Captain";
    if (lv >= 7)  return "Pro All-Rounder";
    if (lv >= 5)  return "State Star";
    if (lv >= 3)  return "Club Striker";
    return "Rookie";
  }

  function createTournament(userTeamId, mode = "worldcup") {
    const teamIds = TEAMS.map((t) => t.id);
    const ordered = [userTeamId, ...teamIds.filter((id) => id !== userTeamId)];
    const groupA = ordered.slice(0, 4);
    const groupB = ordered.slice(4, 8);
    const fixtures = [];
    let fIdx = 1;
    function pairGroup(grp, label) {
      for (let i = 0; i < grp.length; i++) {
        for (let j = i + 1; j < grp.length; j++) {
          fixtures.push({
            id: `f_${fIdx++}`, stage: label, home: grp[i], away: grp[j],
            done: false, winner: null, summary: ""
          });
        }
      }
    }
    pairGroup(groupA, "Group A");
    pairGroup(groupB, "Group B");
    return {
      mode,
      title: mode === "worldcup" ? "World Cup Championship" : "King Premier Tournament",
      userTeamId,
      groupA,
      groupB,
      fixtures,
      semisCreated: false,
      finalCreated: false,
      championId: null
    };
  }

  return {
    DEFAULT_KEYS,
    STADIUMS,
    PITCH_TYPES,
    FORMATS,
    BOWL_STYLES,
    TEAMS,
    COSMETICS,
    DEFAULT_SHOT_PRESETS,
    pickLine,
    hashPw,
    defaultProfile,
    loadStore,
    saveStore,
    xpReq,
    rankFor,
    createTournament
  };
})();
