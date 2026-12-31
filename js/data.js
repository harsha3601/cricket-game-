/* =====================================================================
   KING CRICKET 3D — Data, Rosters, Stadiums, Auction, Modes & Storage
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
    review: "KeyU",
    pause: "Escape"
  };

  const STADIUMS = [
    {
      id: "royal_crown", name: "Royal Crown Arena", city: "Bengaluru", capacity: "58,000",
      pitchDefault: "flat", turfA: "#166534", turfB: "#1d7e42", standA: "#1e293b", standB: "#0f172a",
      boardColor: "#eab308", boundary: 56, roof: "#334155",
      desc: "High-scoring bowl with electric floodlights and massive sightscreens."
    },
    {
      id: "skyline_oval", name: "Skyline Oval", city: "Mumbai", capacity: "62,000",
      pitchDefault: "seam", turfA: "#14532d", turfB: "#196f3d", standA: "#1d3557", standB: "#0b192c",
      boardColor: "#0ea5e9", boundary: 58, roof: "#1e3a5f",
      desc: "Coastal breeze boosts swing under dramatic glowing twilight arches."
    },
    {
      id: "coastal_breeze", name: "Coastal Breeze Ground", city: "Chennai", capacity: "50,000",
      pitchDefault: "spin", turfA: "#1b5e20", turfB: "#257a2c", standA: "#422006", standB: "#271405",
      boardColor: "#f59e0b", boundary: 55, roof: "#475569",
      desc: "Dry turning track where leg spinners and clever slower balls thrive."
    },
    {
      id: "emerald_dome", name: "Emerald Grand Dome", city: "Mysuru", capacity: "46,000",
      pitchDefault: "flat", turfA: "#065f46", turfB: "#047857", standA: "#1e1b4b", standB: "#0f0d2b",
      boardColor: "#22c55e", boundary: 54, roof: "#312e81",
      desc: "Fast outfield, steep grandstands, and thunderous crowd echoes."
    }
  ];

  const PITCH_TYPES = {
    flat: { label: "Flat (Batting)", color: "#c9ab78", bounce: 1.0,  turn: 0.7,  seam: 0.6 },
    seam: { label: "Green Seam",     color: "#98a96d", bounce: 1.18, turn: 0.85, seam: 1.35 },
    spin: { label: "Dusty Spin",     color: "#b7986c", bounce: 0.92, turn: 1.45, seam: 0.75 }
  };

  const FORMATS = {
    custom1: { label: "1 Over Sprint",       overs: 1,  wickets: 5,  kind: "quick", ball: "white" },
    custom2: { label: "2 Overs Blitz",       overs: 2,  wickets: 6,  kind: "quick", ball: "white" },
    custom5: { label: "5 Overs Clash",       overs: 5,  wickets: 8,  kind: "quick", ball: "white" },
    t20:     { label: "T20 (20 Overs)",      overs: 20, wickets: 10, kind: "t20",   ball: "white" },
    odi:     { label: "ODI (50 Overs)",      overs: 50, wickets: 10, kind: "odi",   ball: "white" },
    test:    { label: "Test Match (Red Ball)",  overs: 90, wickets: 10, kind: "test", ball: "red" },
    test_dn: { label: "Day-Night Test (Pink)",  overs: 90, wickets: 10, kind: "test", ball: "pink" }
  };

  const BALL_TYPES = {
    white: { label: "White Ball", color: "#f8fafc", emissive: "#475569", seam: "#1f2937" },
    red:   { label: "Red Ball",   color: "#b91c1c", emissive: "#450a0a", seam: "#fef3c7" },
    pink:  { label: "Pink Ball",  color: "#ec4899", emissive: "#831843", seam: "#fef9c3" }
  };

  // Batting Styles (Defensive, Balanced, Radical, Brute)
  const BATTING_STYLES = {
    defensive: { label: "Defensive", timingBonus: 0.055, powerMult: 0.72, sixChance: 0.08, edgeRisk: 0.55, desc: "Huge timing window, safe ground control." },
    balanced:  { label: "Balanced",  timingBonus: 0.020, powerMult: 1.00, sixChance: 0.44, edgeRisk: 1.00, desc: "Classic timing, reliable gaps and power." },
    radical:   { label: "Radical",   timingBonus: -0.008, powerMult: 1.18, sixChance: 0.68, edgeRisk: 1.25, desc: "Unorthodox aggressive strokeplay, high reward." },
    brute:     { label: "Brute",     timingBonus: -0.024, powerMult: 1.34, sixChance: 0.84, edgeRisk: 1.48, desc: "Maximum power muscle — massive sixes or edges!" }
  };

  const BOWL_STYLES = {
    fast:     { label: "Express Fast",   baseSpeed: 146, travel: 0.76, swing: 0.9,  spin: 0.1, staminaCost: 9 },
    medium:   { label: "Medium Pace",    baseSpeed: 129, travel: 0.88, swing: 1.6,  spin: 0.2, staminaCost: 6 },
    spin:     { label: "Leg Spin",       baseSpeed: 91,  travel: 1.12, swing: 0.4,  spin: 2.8, staminaCost: 4 },
    inswing:  { label: "Inswing",        baseSpeed: 136, travel: 0.84, swing: 2.5,  spin: 0.1, staminaCost: 7 },
    outswing: { label: "Outswing",       baseSpeed: 136, travel: 0.84, swing: -2.5, spin: 0.1, staminaCost: 7 },
    yorker:   { label: "Toe Yorker",     baseSpeed: 144, travel: 0.78, swing: 0.7,  spin: 0.0, staminaCost: 9, lengthOverride: 0.94 },
    bouncer:  { label: "Sharp Bouncer",  baseSpeed: 142, travel: 0.78, swing: 0.4,  spin: 0.0, staminaCost: 9, lengthOverride: 0.34 },
    fulltoss: { label: "High Full Toss", baseSpeed: 118, travel: 0.90, swing: 0.3,  spin: 0.0, staminaCost: 5, lengthOverride: 1.05 },
    slower:   { label: "Slower Cutter",  baseSpeed: 104, travel: 1.04, swing: 1.1,  spin: 1.6, staminaCost: 6 }
  };

  // Custom Field Placement Presets (6 outfield/inner ring coordinates in 3D space)
  const FIELD_PRESETS = {
    balanced: {
      label: "Balanced",
      coords: [[13, -4], [-14, -6], [21, -24], [-21, -22], [17, 11], [-17, 13]]
    },
    attacking: {
      label: "Attacking Slips",
      coords: [[5.5, 13], [8.5, 11], [-7.5, 9], [14, -2], [-15, -4], [18, -22]]
    },
    defensive: {
      label: "Deep Boundary",
      coords: [[29, -18], [-29, -16], [34, 6], [-34, 4], [18, -36], [-18, -36]]
    },
    death: {
      label: "Death Overs",
      coords: [[12, -40], [-12, -40], [36, -10], [-36, -10], [25, 16], [-25, 16]]
    },
    spin_trap: {
      label: "Spin Trap",
      coords: [[6, 6.5], [-6, 6], [11, 2], [-11, 1], [19, -28], [-19, -28]]
    }
  };

  // Challenge Mode Library
  const CHALLENGES = [
    {
      id: "ch_24", title: "Royal Chase 24", rewardCoins: 25, rewardXp: 95,
      desc: "Smash 24 runs off 1 over with 5 wickets in hand!",
      role: "bat", formatKey: "custom1", targetScore: 24, requiredSixes: 0, light: "night", weather: "clear", pitch: "flat"
    },
    {
      id: "ch_sixes", title: "Six-Hitter Blitz", rewardCoins: 30, rewardXp: 110,
      desc: "Hit at least 3 SIXES in 1 over under stadium floodlights!",
      role: "bat", formatKey: "custom1", targetScore: 0, requiredSixes: 3, light: "dusk", weather: "clear", pitch: "flat"
    },
    {
      id: "ch_pink", title: "Pink-Ball Thriller", rewardCoins: 35, rewardXp: 120,
      desc: "Chase 18 runs in a Day-Night Pink-Ball green seam challenge!",
      role: "bat", formatKey: "test_dn", targetScore: 18, requiredSixes: 0, light: "dusk", weather: "overcast", pitch: "seam"
    },
    {
      id: "ch_defend", title: "Super Over Defence", rewardCoins: 30, rewardXp: 115,
      desc: "Bowl 1 over and defend a tight total of 12 runs!",
      role: "bowl", formatKey: "custom1", targetScore: 13, requiredSixes: 0, light: "night", weather: "rain", pitch: "seam"
    }
  ];

  function makeSquad(prefix, list) {
    return list.map(([name, role, power, timing, bowling, jerseyNo], idx) => ({
      id: `${prefix}_${idx}`,
      name,
      role,
      power,
      timing,
      bowling,
      jerseyNo
    }));
  }

  // Real-Player Squads across IPL (10), ODI (10), T20I (10), and Test (8)
  const TEAMS = [
    // ==================== IPL (10 FRANCHISES) ====================
    {
      id: "ipl_rcb", category: "ipl", name: "Royal Challengers Bengaluru", short: "RCB", city: "Bengaluru",
      primary: "#dc2626", secondary: "#f5c542", helmet: "#111827", badge: "👑",
      roster: makeSquad("rcb", [
        ["Virat Kohli", "BAT", 94, 97, 36, "18"], ["Phil Salt", "WK", 95, 90, 24, "28"],
        ["Rajat Patidar", "BAT", 91, 90, 28, "97"], ["Devdutt Padikkal", "BAT", 86, 88, 22, "37"],
        ["Jitesh Sharma", "WK", 89, 85, 22, "99"], ["Tim David", "BAT", 96, 83, 45, "08"],
        ["Krunal Pandya", "AR", 81, 82, 84, "24"], ["Bhuvneshwar Kumar", "BOWL", 52, 62, 91, "15"],
        ["Josh Hazlewood", "BOWL", 44, 54, 94, "38"], ["Yash Dayal", "BOWL", 42, 50, 86, "13"],
        ["Suyash Sharma", "BOWL", 38, 48, 86, "05"]
      ])
    },
    {
      id: "ipl_mi", category: "ipl", name: "Mumbai Indians", short: "MI", city: "Mumbai",
      primary: "#1d4ed8", secondary: "#f5c542", helmet: "#1e3a8a", badge: "🌊",
      roster: makeSquad("mi", [
        ["Rohit Sharma", "BAT", 95, 94, 34, "45"], ["Ryan Rickelton", "WK", 89, 87, 22, "44"],
        ["Suryakumar Yadav", "BAT", 96, 95, 28, "63"], ["Tilak Varma", "BAT", 90, 91, 44, "09"],
        ["Hardik Pandya", "AR", 94, 88, 87, "33"], ["Naman Dhir", "AR", 86, 83, 62, "19"],
        ["Mitchell Santner", "AR", 76, 80, 89, "74"], ["Deepak Chahar", "BOWL", 62, 68, 87, "90"],
        ["Trent Boult", "BOWL", 48, 56, 93, "18"], ["Jasprit Bumrah", "BOWL", 48, 58, 98, "93"],
        ["Karn Sharma", "BOWL", 50, 58, 84, "34"]
      ])
    },
    {
      id: "ipl_csk", category: "ipl", name: "Chennai Super Kings", short: "CSK", city: "Chennai",
      primary: "#eab308", secondary: "#1e3a8a", helmet: "#1e293b", badge: "🦁",
      roster: makeSquad("csk", [
        ["Ruturaj Gaikwad", "BAT", 90, 93, 25, "31"], ["Devon Conway", "BAT", 87, 92, 22, "88"],
        ["Rachin Ravindra", "AR", 88, 90, 76, "08"], ["Shivam Dube", "AR", 95, 85, 66, "25"],
        ["Ravindra Jadeja", "AR", 88, 87, 92, "08"], ["MS Dhoni", "WK", 93, 91, 20, "07"],
        ["Sam Curran", "AR", 83, 82, 85, "58"], ["Ravichandran Ashwin", "BOWL", 70, 76, 90, "99"],
        ["Noor Ahmad", "BOWL", 44, 52, 91, "15"], ["Matheesha Pathirana", "BOWL", 36, 46, 93, "81"],
        ["Khaleel Ahmed", "BOWL", 42, 50, 87, "71"]
      ])
    },
    {
      id: "ipl_kkr", category: "ipl", name: "Kolkata Knight Riders", short: "KKR", city: "Kolkata",
      primary: "#7c3aed", secondary: "#f5c542", helmet: "#2e1065", badge: "⚔️",
      roster: makeSquad("kkr", [
        ["Ajinkya Rahane", "BAT", 84, 89, 24, "27"], ["Quinton de Kock", "WK", 91, 90, 22, "12"],
        ["Sunil Narine", "AR", 92, 82, 93, "74"], ["Venkatesh Iyer", "AR", 90, 86, 68, "25"],
        ["Rinku Singh", "BAT", 94, 89, 28, "35"], ["Andre Russell", "AR", 98, 86, 86, "12"],
        ["Ramandeep Singh", "AR", 86, 82, 68, "19"], ["Harshit Rana", "BOWL", 52, 60, 89, "22"],
        ["Varun Chakaravarthy", "BOWL", 36, 46, 94, "29"], ["Anrich Nortje", "BOWL", 40, 48, 92, "20"],
        ["Vaibhav Arora", "BOWL", 42, 50, 85, "03"]
      ])
    },
    {
      id: "ipl_srh", category: "ipl", name: "Sunrisers Hyderabad", short: "SRH", city: "Hyderabad",
      primary: "#ea580c", secondary: "#111827", helmet: "#1f2937", badge: "🔥",
      roster: makeSquad("srh", [
        ["Travis Head", "BAT", 97, 92, 48, "62"], ["Abhishek Sharma", "AR", 96, 90, 62, "04"],
        ["Ishan Kishan", "WK", 92, 88, 22, "32"], ["Nitish Kumar Reddy", "AR", 89, 86, 78, "11"],
        ["Heinrich Klaasen", "WK", 98, 93, 22, "45"], ["Aniket Verma", "BAT", 87, 83, 26, "14"],
        ["Pat Cummins", "BOWL", 74, 76, 94, "30"], ["Harshal Patel", "BOWL", 60, 64, 88, "36"],
        ["Mohammed Shami", "BOWL", 48, 56, 94, "11"], ["Zeeshan Ansari", "BOWL", 40, 48, 84, "21"],
        ["Jaydev Unadkat", "BOWL", 50, 56, 85, "91"]
      ])
    },
    {
      id: "ipl_rr", category: "ipl", name: "Rajasthan Royals", short: "RR", city: "Jaipur",
      primary: "#ec4899", secondary: "#1d4ed8", helmet: "#1e3a8a", badge: "🐆",
      roster: makeSquad("rr", [
        ["Yashasvi Jaiswal", "BAT", 94, 93, 35, "64"], ["Vaibhav Suryavanshi", "BAT", 90, 84, 24, "14"],
        ["Sanju Samson", "WK", 93, 92, 22, "11"], ["Riyan Parag", "AR", 90, 87, 68, "05"],
        ["Dhruv Jurel", "WK", 86, 88, 20, "21"], ["Shimron Hetmyer", "BAT", 93, 86, 22, "18"],
        ["Wanindu Hasaranga", "AR", 76, 78, 92, "49"], ["Jofra Archer", "BOWL", 60, 62, 94, "22"],
        ["Maheesh Theekshana", "BOWL", 42, 50, 89, "61"], ["Sandeep Sharma", "BOWL", 46, 54, 87, "27"],
        ["Tushar Deshpande", "BOWL", 44, 52, 85, "24"]
      ])
    },
    {
      id: "ipl_dc", category: "ipl", name: "Delhi Capitals", short: "DC", city: "Delhi",
      primary: "#0284c7", secondary: "#ef4444", helmet: "#0c4a6e", badge: "⚡",
      roster: makeSquad("dc", [
        ["KL Rahul", "WK", 90, 94, 22, "01"], ["Faf du Plessis", "BAT", 91, 90, 28, "13"],
        ["Abishek Porel", "WK", 87, 85, 20, "17"], ["Tristan Stubbs", "BAT", 93, 89, 46, "30"],
        ["Axar Patel", "AR", 85, 86, 91, "20"], ["Ashutosh Sharma", "BAT", 90, 84, 26, "19"],
        ["Vipraj Nigam", "AR", 78, 78, 84, "06"], ["Mitchell Starc", "BOWL", 58, 62, 94, "56"],
        ["Kuldeep Yadav", "BOWL", 52, 60, 94, "23"], ["Mukesh Kumar", "BOWL", 42, 50, 86, "49"],
        ["T Natarajan", "BOWL", 38, 46, 88, "44"]
      ])
    },
    {
      id: "ipl_gt", category: "ipl", name: "Gujarat Titans", short: "GT", city: "Ahmedabad",
      primary: "#0f766e", secondary: "#f5c542", helmet: "#134e4a", badge: "🛡️",
      roster: makeSquad("gt", [
        ["Shubman Gill", "BAT", 92, 95, 28, "77"], ["Sai Sudharsan", "BAT", 89, 92, 24, "23"],
        ["Jos Buttler", "WK", 96, 93, 22, "63"], ["Sherfane Rutherford", "BAT", 91, 84, 48, "50"],
        ["Shahrukh Khan", "AR", 90, 82, 55, "35"], ["Rahul Tewatia", "AR", 89, 84, 72, "09"],
        ["Rashid Khan", "AR", 82, 78, 97, "19"], ["Kagiso Rabada", "BOWL", 54, 60, 94, "25"],
        ["Mohammed Siraj", "BOWL", 46, 54, 92, "73"], ["Prasidh Krishna", "BOWL", 42, 50, 89, "24"],
        ["R Sai Kishore", "BOWL", 52, 60, 87, "05"]
      ])
    },
    {
      id: "ipl_lsg", category: "ipl", name: "Lucknow Super Giants", short: "LSG", city: "Lucknow",
      primary: "#0369a1", secondary: "#f97316", helmet: "#0c4a6e", badge: "🦅",
      roster: makeSquad("lsg", [
        ["Mitchell Marsh", "AR", 95, 88, 78, "08"], ["Aiden Markram", "BAT", 89, 90, 62, "04"],
        ["Nicholas Pooran", "WK", 97, 91, 22, "29"], ["Rishabh Pant", "WK", 94, 91, 20, "17"],
        ["Ayush Badoni", "BAT", 85, 84, 45, "03"], ["David Miller", "BAT", 94, 89, 24, "10"],
        ["Abdul Samad", "BAT", 89, 81, 35, "01"], ["Shardul Thakur", "AR", 72, 74, 85, "54"],
        ["Ravi Bishnoi", "BOWL", 42, 50, 91, "56"], ["Avesh Khan", "BOWL", 44, 52, 87, "06"],
        ["Mayank Yadav", "BOWL", 40, 48, 92, "07"]
      ])
    },
    {
      id: "ipl_pbks", category: "ipl", name: "Punjab Kings", short: "PBKS", city: "Chandigarh",
      primary: "#b91c1c", secondary: "#cbd5e1", helmet: "#7f1d1d", badge: "⚔️",
      roster: makeSquad("pbks", [
        ["Prabhsimran Singh", "WK", 90, 85, 22, "84"], ["Priyansh Arya", "BAT", 90, 84, 24, "18"],
        ["Shreyas Iyer", "BAT", 91, 92, 30, "96"], ["Josh Inglis", "WK", 91, 89, 22, "48"],
        ["Nehal Wadhera", "BAT", 86, 84, 34, "69"], ["Glenn Maxwell", "AR", 96, 88, 82, "32"],
        ["Marcus Stoinis", "AR", 93, 85, 79, "17"], ["Shashank Singh", "BAT", 89, 86, 38, "19"],
        ["Marco Jansen", "AR", 76, 74, 90, "70"], ["Arshdeep Singh", "BOWL", 48, 56, 93, "02"],
        ["Yuzvendra Chahal", "BOWL", 40, 48, 93, "03"]
      ])
    },

    // ==================== ODI INTERNATIONAL (10 NATIONS) ====================
    {
      id: "odi_ind", category: "odi", name: "India (ODI)", short: "IND", city: "New Delhi",
      primary: "#1d4ed8", secondary: "#f97316", helmet: "#1e3a8a", badge: "🇮🇳",
      roster: makeSquad("oind", [
        ["Rohit Sharma", "BAT", 95, 95, 34, "45"], ["Shubman Gill", "BAT", 92, 95, 28, "77"],
        ["Virat Kohli", "BAT", 94, 98, 36, "18"], ["Shreyas Iyer", "BAT", 91, 92, 30, "96"],
        ["KL Rahul", "WK", 90, 94, 22, "01"], ["Hardik Pandya", "AR", 93, 88, 87, "33"],
        ["Ravindra Jadeja", "AR", 86, 88, 92, "08"], ["Axar Patel", "AR", 84, 86, 90, "20"],
        ["Kuldeep Yadav", "BOWL", 52, 60, 94, "23"], ["Mohammed Shami", "BOWL", 48, 56, 95, "11"],
        ["Jasprit Bumrah", "BOWL", 48, 58, 98, "93"]
      ])
    },
    {
      id: "odi_aus", category: "odi", name: "Australia (ODI)", short: "AUS", city: "Melbourne",
      primary: "#eab308", secondary: "#15803d", helmet: "#14532d", badge: "🇦🇺",
      roster: makeSquad("oaus", [
        ["Travis Head", "BAT", 96, 93, 48, "62"], ["Mitchell Marsh", "AR", 94, 89, 76, "08"],
        ["Steve Smith", "BAT", 88, 97, 42, "49"], ["Marnus Labuschagne", "BAT", 84, 93, 56, "33"],
        ["Josh Inglis", "WK", 90, 89, 22, "48"], ["Glenn Maxwell", "AR", 96, 89, 82, "32"],
        ["Alex Carey", "WK", 84, 88, 22, "04"], ["Pat Cummins", "BOWL", 72, 76, 95, "30"],
        ["Mitchell Starc", "BOWL", 60, 64, 95, "56"], ["Josh Hazlewood", "BOWL", 44, 54, 94, "38"],
        ["Adam Zampa", "BOWL", 44, 52, 93, "88"]
      ])
    },
    {
      id: "odi_eng", category: "odi", name: "England (ODI)", short: "ENG", city: "London",
      primary: "#2563eb", secondary: "#dc2626", helmet: "#1e3a8a", badge: "🏴",
      roster: makeSquad("oeng", [
        ["Phil Salt", "WK", 94, 89, 22, "28"], ["Ben Duckett", "BAT", 90, 92, 24, "17"],
        ["Joe Root", "BAT", 87, 97, 60, "66"], ["Harry Brook", "BAT", 93, 93, 38, "88"],
        ["Jos Buttler", "WK", 96, 92, 22, "63"], ["Liam Livingstone", "AR", 95, 84, 76, "23"],
        ["Jacob Bethell", "AR", 86, 85, 72, "82"], ["Brydon Carse", "BOWL", 68, 70, 88, "92"],
        ["Jofra Archer", "BOWL", 60, 62, 94, "22"], ["Mark Wood", "BOWL", 52, 58, 93, "33"],
        ["Adil Rashid", "BOWL", 54, 62, 93, "95"]
      ])
    },
    {
      id: "odi_sa", category: "odi", name: "South Africa (ODI)", short: "SA", city: "Cape Town",
      primary: "#15803d", secondary: "#f5c542", helmet: "#14532d", badge: "🇿🇦",
      roster: makeSquad("osa", [
        ["Temba Bavuma", "BAT", 84, 90, 26, "11"], ["Ryan Rickelton", "WK", 89, 88, 22, "44"],
        ["Rassie van der Dussen", "BAT", 88, 92, 30, "72"], ["Aiden Markram", "BAT", 90, 91, 66, "04"],
        ["Heinrich Klaasen", "WK", 97, 93, 22, "45"], ["David Miller", "BAT", 94, 90, 24, "10"],
        ["Marco Jansen", "AR", 78, 76, 91, "70"], ["Keshav Maharaj", "BOWL", 58, 66, 92, "16"],
        ["Kagiso Rabada", "BOWL", 54, 60, 95, "25"], ["Lungi Ngidi", "BOWL", 44, 52, 89, "22"],
        ["Anrich Nortje", "BOWL", 40, 48, 92, "20"]
      ])
    },
    {
      id: "odi_nz", category: "odi", name: "New Zealand (ODI)", short: "NZ", city: "Auckland",
      primary: "#0f172a", secondary: "#cbd5e1", helmet: "#020617", badge: "🇳🇿",
      roster: makeSquad("onz", [
        ["Will Young", "BAT", 86, 89, 26, "32"], ["Devon Conway", "BAT", 87, 92, 22, "88"],
        ["Kane Williamson", "BAT", 86, 97, 46, "22"], ["Rachin Ravindra", "AR", 90, 92, 78, "08"],
        ["Daryl Mitchell", "BAT", 91, 92, 54, "75"], ["Tom Latham", "WK", 84, 90, 20, "48"],
        ["Glenn Phillips", "AR", 93, 88, 76, "23"], ["Mitchell Santner", "AR", 76, 80, 91, "74"],
        ["Matt Henry", "BOWL", 52, 58, 93, "21"], ["Lockie Ferguson", "BOWL", 44, 52, 91, "69"],
        ["Trent Boult", "BOWL", 48, 56, 93, "18"]
      ])
    },
    {
      id: "odi_pak", category: "odi", name: "Pakistan (ODI)", short: "PAK", city: "Lahore",
      primary: "#166534", secondary: "#f8fafc", helmet: "#14532d", badge: "🇵🇰",
      roster: makeSquad("opak", [
        ["Fakhar Zaman", "BAT", 93, 87, 30, "39"], ["Imam-ul-Haq", "BAT", 82, 89, 22, "26"],
        ["Babar Azam", "BAT", 90, 96, 30, "56"], ["Mohammad Rizwan", "WK", 88, 93, 22, "16"],
        ["Salman Ali Agha", "AR", 85, 88, 72, "67"], ["Saud Shakeel", "BAT", 83, 91, 32, "59"],
        ["Khushdil Shah", "AR", 85, 81, 66, "72"], ["Shaheen Shah Afridi", "BOWL", 62, 66, 95, "10"],
        ["Naseem Shah", "BOWL", 52, 58, 92, "71"], ["Haris Rauf", "BOWL", 48, 54, 92, "97"],
        ["Abrar Ahmed", "BOWL", 40, 48, 90, "40"]
      ])
    },
    {
      id: "odi_sl", category: "odi", name: "Sri Lanka (ODI)", short: "SL", city: "Colombo",
      primary: "#1e40af", secondary: "#facc15", helmet: "#172554", badge: "🇱🇰",
      roster: makeSquad("osl", [
        ["Pathum Nissanka", "BAT", 89, 92, 24, "18"], ["Avishka Fernando", "BAT", 87, 86, 26, "28"],
        ["Kusal Mendis", "WK", 89, 89, 22, "13"], ["Charith Asalanka", "BAT", 89, 89, 64, "72"],
        ["Kamindu Mendis", "AR", 87, 90, 74, "21"], ["Janith Liyanage", "AR", 82, 84, 72, "09"],
        ["Wanindu Hasaranga", "AR", 78, 79, 93, "49"], ["Dunith Wellalage", "AR", 75, 79, 87, "25"],
        ["Maheesh Theekshana", "BOWL", 42, 50, 91, "61"], ["Asitha Fernando", "BOWL", 42, 50, 89, "98"],
        ["Dilshan Madushanka", "BOWL", 40, 48, 89, "75"]
      ])
    },
    {
      id: "odi_wi", category: "odi", name: "West Indies (ODI)", short: "WI", city: "Bridgetown",
      primary: "#7f1d1d", secondary: "#f5c542", helmet: "#450a0a", badge: "🌴",
      roster: makeSquad("owi", [
        ["Brandon King", "BAT", 89, 87, 24, "53"], ["Evin Lewis", "BAT", 93, 86, 24, "17"],
        ["Shai Hope", "WK", 89, 93, 22, "04"], ["Keacy Carty", "BAT", 84, 88, 28, "96"],
        ["Sherfane Rutherford", "BAT", 92, 86, 48, "50"], ["Roston Chase", "AR", 82, 84, 82, "10"],
        ["Romario Shepherd", "AR", 90, 80, 82, "16"], ["Gudakesh Motie", "BOWL", 54, 60, 90, "64"],
        ["Alzarri Joseph", "BOWL", 58, 62, 91, "08"], ["Jayden Seales", "BOWL", 44, 52, 90, "24"],
        ["Matthew Forde", "BOWL", 60, 64, 85, "05"]
      ])
    },
    {
      id: "odi_ban", category: "odi", name: "Bangladesh (ODI)", short: "BAN", city: "Dhaka",
      primary: "#047857", secondary: "#dc2626", helmet: "#064e3b", badge: "🇧🇩",
      roster: makeSquad("oban", [
        ["Tanzid Hasan", "BAT", 86, 84, 24, "31"], ["Soumya Sarkar", "AR", 85, 83, 62, "59"],
        ["Najmul Hossain Shanto", "BAT", 86, 88, 30, "99"], ["Towhid Hridoy", "BAT", 87, 87, 26, "77"],
        ["Mushfiqur Rahim", "WK", 85, 91, 20, "15"], ["Mehidy Hasan Miraz", "AR", 81, 84, 90, "53"],
        ["Mahmudullah", "AR", 84, 85, 68, "30"], ["Rishad Hossain", "BOWL", 68, 70, 87, "22"],
        ["Taskin Ahmed", "BOWL", 48, 56, 91, "03"], ["Mustafizur Rahman", "BOWL", 42, 50, 91, "90"],
        ["Nahid Rana", "BOWL", 38, 46, 88, "12"]
      ])
    },
    {
      id: "odi_afg", category: "odi", name: "Afghanistan (ODI)", short: "AFG", city: "Kabul",
      primary: "#1d4ed8", secondary: "#dc2626", helmet: "#1e3a8a", badge: "🇦🇫",
      roster: makeSquad("oafg", [
        ["Rahmanullah Gurbaz", "WK", 93, 88, 22, "21"], ["Ibrahim Zadran", "BAT", 88, 92, 26, "18"],
        ["Sediqullah Atal", "BAT", 86, 86, 24, "26"], ["Rahmat Shah", "BAT", 83, 89, 38, "08"],
        ["Hashmatullah Shahidi", "BAT", 82, 88, 26, "50"], ["Azmatullah Omarzai", "AR", 88, 86, 86, "09"],
        ["Mohammad Nabi", "AR", 85, 83, 86, "07"], ["Gulbadin Naib", "AR", 83, 80, 78, "14"],
        ["Rashid Khan", "AR", 82, 78, 97, "19"], ["Noor Ahmad", "BOWL", 44, 52, 91, "15"],
        ["Fazalhaq Farooqi", "BOWL", 40, 48, 91, "05"]
      ])
    },

    // ==================== T20I INTERNATIONAL (10 NATIONS) ====================
    {
      id: "t20_ind", category: "t20i", name: "India (T20I)", short: "IND", city: "Mumbai",
      primary: "#2563eb", secondary: "#f59e0b", helmet: "#1d4ed8", badge: "🇮🇳",
      roster: makeSquad("tind", [
        ["Abhishek Sharma", "AR", 96, 90, 62, "04"], ["Sanju Samson", "WK", 94, 92, 22, "11"],
        ["Tilak Varma", "BAT", 92, 92, 44, "09"], ["Suryakumar Yadav", "BAT", 97, 96, 28, "63"],
        ["Hardik Pandya", "AR", 95, 88, 88, "33"], ["Rinku Singh", "BAT", 95, 90, 28, "35"],
        ["Axar Patel", "AR", 86, 86, 92, "20"], ["Washington Sundar", "AR", 80, 84, 87, "05"],
        ["Arshdeep Singh", "BOWL", 48, 56, 94, "02"], ["Varun Chakaravarthy", "BOWL", 36, 46, 95, "29"],
        ["Jasprit Bumrah", "BOWL", 48, 58, 98, "93"]
      ])
    },
    {
      id: "t20_aus", category: "t20i", name: "Australia (T20I)", short: "AUS", city: "Sydney",
      primary: "#facc15", secondary: "#111827", helmet: "#1f2937", badge: "🇦🇺",
      roster: makeSquad("taus", [
        ["Travis Head", "BAT", 97, 92, 48, "62"], ["Mitchell Marsh", "AR", 95, 89, 76, "08"],
        ["Josh Inglis", "WK", 92, 89, 22, "48"], ["Glenn Maxwell", "AR", 97, 89, 82, "32"],
        ["Marcus Stoinis", "AR", 94, 85, 80, "17"], ["Tim David", "BAT", 96, 83, 42, "08"],
        ["Matthew Short", "AR", 90, 86, 72, "05"], ["Pat Cummins", "BOWL", 72, 75, 94, "30"],
        ["Nathan Ellis", "BOWL", 48, 54, 90, "12"], ["Spencer Johnson", "BOWL", 42, 50, 89, "45"],
        ["Adam Zampa", "BOWL", 44, 52, 94, "88"]
      ])
    },
    {
      id: "t20_eng", category: "t20i", name: "England (T20I)", short: "ENG", city: "Manchester",
      primary: "#dc2626", secondary: "#1d4ed8", helmet: "#7f1d1d", badge: "🏴",
      roster: makeSquad("teng", [
        ["Phil Salt", "WK", 96, 90, 22, "28"], ["Ben Duckett", "BAT", 91, 91, 24, "17"],
        ["Jos Buttler", "WK", 97, 93, 22, "63"], ["Harry Brook", "BAT", 94, 92, 36, "88"],
        ["Liam Livingstone", "AR", 96, 84, 78, "23"], ["Jacob Bethell", "AR", 88, 86, 74, "82"],
        ["Sam Curran", "AR", 84, 83, 87, "58"], ["Jofra Archer", "BOWL", 60, 62, 95, "22"],
        ["Gus Atkinson", "BOWL", 58, 62, 89, "37"], ["Mark Wood", "BOWL", 52, 58, 93, "33"],
        ["Adil Rashid", "BOWL", 54, 62, 94, "95"]
      ])
    },
    {
      id: "t20_sa", category: "t20i", name: "South Africa (T20I)", short: "SA", city: "Johannesburg",
      primary: "#16a34a", secondary: "#eab308", helmet: "#14532d", badge: "🇿🇦",
      roster: makeSquad("tsa", [
        ["Reeza Hendricks", "BAT", 88, 89, 26, "17"], ["Ryan Rickelton", "WK", 91, 88, 22, "44"],
        ["Aiden Markram", "BAT", 91, 91, 66, "04"], ["Tristan Stubbs", "BAT", 94, 90, 48, "30"],
        ["Heinrich Klaasen", "WK", 98, 93, 22, "45"], ["David Miller", "BAT", 95, 90, 24, "10"],
        ["Marco Jansen", "AR", 80, 76, 92, "70"], ["Gerald Coetzee", "BOWL", 62, 64, 90, "62"],
        ["Keshav Maharaj", "BOWL", 56, 64, 91, "16"], ["Kagiso Rabada", "BOWL", 54, 60, 94, "25"],
        ["Tabraiz Shamsi", "BOWL", 38, 46, 90, "26"]
      ])
    },
    {
      id: "t20_nz", category: "t20i", name: "New Zealand (T20I)", short: "NZ", city: "Wellington",
      primary: "#1e293b", secondary: "#38bdf8", helmet: "#020617", badge: "🇳🇿",
      roster: makeSquad("tnz", [
        ["Finn Allen", "BAT", 95, 84, 22, "16"], ["Tim Seifert", "WK", 90, 86, 22, "43"],
        ["Rachin Ravindra", "AR", 90, 91, 78, "08"], ["Daryl Mitchell", "BAT", 92, 91, 56, "75"],
        ["Glenn Phillips", "AR", 94, 88, 78, "23"], ["Mark Chapman", "BAT", 89, 86, 40, "80"],
        ["Michael Bracewell", "AR", 86, 84, 84, "04"], ["Mitchell Santner", "AR", 78, 82, 92, "74"],
        ["Jacob Duffy", "BOWL", 44, 52, 88, "27"], ["Matt Henry", "BOWL", 52, 58, 92, "21"],
        ["Lockie Ferguson", "BOWL", 44, 52, 92, "69"]
      ])
    },
    {
      id: "t20_pak", category: "t20i", name: "Pakistan (T20I)", short: "PAK", city: "Karachi",
      primary: "#15803d", secondary: "#facc15", helmet: "#052e16", badge: "🇵🇰",
      roster: makeSquad("tpak", [
        ["Saim Ayub", "BAT", 91, 88, 52, "63"], ["Mohammad Haris", "WK", 90, 84, 20, "29"],
        ["Babar Azam", "BAT", 90, 95, 28, "56"], ["Mohammad Rizwan", "WK", 89, 92, 22, "16"],
        ["Salman Ali Agha", "AR", 86, 87, 72, "67"], ["Fakhar Zaman", "BAT", 94, 86, 28, "39"],
        ["Shadab Khan", "AR", 84, 82, 88, "07"], ["Shaheen Shah Afridi", "BOWL", 64, 66, 95, "10"],
        ["Haris Rauf", "BOWL", 48, 54, 93, "97"], ["Naseem Shah", "BOWL", 52, 58, 92, "71"],
        ["Abbas Afridi", "BOWL", 54, 58, 87, "55"]
      ])
    },
    {
      id: "t20_sl", category: "t20i", name: "Sri Lanka (T20I)", short: "SL", city: "Kandy",
      primary: "#0284c7", secondary: "#facc15", helmet: "#0c4a6e", badge: "🇱🇰",
      roster: makeSquad("tsl", [
        ["Pathum Nissanka", "BAT", 90, 91, 24, "18"], ["Kusal Mendis", "WK", 91, 88, 22, "13"],
        ["Kusal Perera", "BAT", 92, 86, 22, "55"], ["Kamindu Mendis", "AR", 88, 89, 76, "21"],
        ["Charith Asalanka", "BAT", 90, 88, 66, "72"], ["Bhanuka Rajapaksa", "BAT", 90, 82, 22, "54"],
        ["Wanindu Hasaranga", "AR", 80, 80, 94, "49"], ["Maheesh Theekshana", "BOWL", 42, 50, 92, "61"],
        ["Matheesha Pathirana", "BOWL", 36, 46, 94, "81"], ["Nuwan Thushara", "BOWL", 38, 48, 89, "53"],
        ["Binura Fernando", "BOWL", 46, 52, 85, "71"]
      ])
    },
    {
      id: "t20_wi", category: "t20i", name: "West Indies (T20I)", short: "WI", city: "Kingston",
      primary: "#991b1b", secondary: "#f5c542", helmet: "#450a0a", badge: "🌴",
      roster: makeSquad("twi", [
        ["Brandon King", "BAT", 90, 87, 24, "53"], ["Evin Lewis", "BAT", 94, 86, 24, "17"],
        ["Nicholas Pooran", "WK", 97, 92, 22, "29"], ["Rovman Powell", "BAT", 96, 84, 52, "52"],
        ["Shimron Hetmyer", "BAT", 94, 86, 22, "18"], ["Sherfane Rutherford", "BAT", 93, 85, 48, "50"],
        ["Andre Russell", "AR", 98, 86, 86, "12"], ["Romario Shepherd", "AR", 91, 81, 83, "16"],
        ["Akeal Hosein", "BOWL", 58, 64, 92, "07"], ["Alzarri Joseph", "BOWL", 58, 62, 91, "08"],
        ["Gudakesh Motie", "BOWL", 54, 60, 90, "64"]
      ])
    },
    {
      id: "t20_ban", category: "t20i", name: "Bangladesh (T20I)", short: "BAN", city: "Chattogram",
      primary: "#059669", secondary: "#ef4444", helmet: "#064e3b", badge: "🇧🇩",
      roster: makeSquad("tban", [
        ["Tanzid Hasan", "BAT", 88, 84, 24, "31"], ["Parvez Hossain Emon", "BAT", 87, 83, 22, "14"],
        ["Litton Das", "WK", 89, 89, 22, "16"], ["Towhid Hridoy", "BAT", 88, 87, 26, "77"],
        ["Jaker Ali", "WK", 87, 83, 20, "05"], ["Shamim Hossain", "AR", 85, 82, 62, "29"],
        ["Mahedi Hasan", "AR", 76, 78, 87, "55"], ["Rishad Hossain", "BOWL", 70, 70, 89, "22"],
        ["Taskin Ahmed", "BOWL", 48, 56, 92, "03"], ["Mustafizur Rahman", "BOWL", 42, 50, 92, "90"],
        ["Tanzim Hasan Sakib", "BOWL", 54, 58, 86, "41"]
      ])
    },
    {
      id: "t20_afg", category: "t20i", name: "Afghanistan (T20I)", short: "AFG", city: "Kabul",
      primary: "#0284c7", secondary: "#ef4444", helmet: "#0c4a6e", badge: "🇦🇫",
      roster: makeSquad("tafg", [
        ["Rahmanullah Gurbaz", "WK", 94, 88, 22, "21"], ["Ibrahim Zadran", "BAT", 88, 91, 24, "18"],
        ["Gulbadin Naib", "AR", 87, 82, 81, "14"], ["Azmatullah Omarzai", "AR", 89, 86, 86, "09"],
        ["Mohammad Nabi", "AR", 86, 83, 87, "07"], ["Karim Janat", "AR", 82, 80, 82, "11"],
        ["Rashid Khan", "AR", 84, 79, 98, "19"], ["Noor Ahmad", "BOWL", 44, 52, 92, "15"],
        ["Mujeeb Ur Rahman", "BOWL", 50, 56, 91, "88"], ["Naveen-ul-Haq", "BOWL", 44, 50, 90, "78"],
        ["Fazalhaq Farooqi", "BOWL", 40, 48, 92, "05"]
      ])
    },

    // ==================== TEST CRICKET (8 MAJOR NATIONS) ====================
    {
      id: "test_ind", category: "test", name: "India (Test)", short: "IND", city: "Kolkata",
      primary: "#f8fafc", secondary: "#1d4ed8", helmet: "#1e3a8a", badge: "🇮🇳",
      roster: makeSquad("xind", [
        ["Yashasvi Jaiswal", "BAT", 94, 95, 36, "64"], ["KL Rahul", "BAT", 88, 94, 22, "01"],
        ["Shubman Gill", "BAT", 91, 95, 28, "77"], ["Virat Kohli", "BAT", 92, 97, 36, "18"],
        ["Rishabh Pant", "WK", 95, 92, 20, "17"], ["Ravindra Jadeja", "AR", 87, 90, 95, "08"],
        ["Nitish Kumar Reddy", "AR", 88, 87, 79, "11"], ["Washington Sundar", "AR", 80, 86, 89, "05"],
        ["Jasprit Bumrah", "BOWL", 50, 58, 99, "93"], ["Mohammed Siraj", "BOWL", 46, 54, 92, "73"],
        ["Mohammed Shami", "BOWL", 48, 56, 95, "11"]
      ])
    },
    {
      id: "test_aus", category: "test", name: "Australia (Test)", short: "AUS", city: "Melbourne",
      primary: "#fefce8", secondary: "#15803d", helmet: "#14532d", badge: "🇦🇺",
      roster: makeSquad("xaus", [
        ["Usman Khawaja", "BAT", 85, 95, 26, "01"], ["Sam Konstas", "BAT", 86, 85, 24, "19"],
        ["Marnus Labuschagne", "BAT", 84, 94, 58, "33"], ["Steve Smith", "BAT", 88, 98, 44, "49"],
        ["Travis Head", "BAT", 96, 92, 54, "62"], ["Beau Webster", "AR", 84, 86, 82, "20"],
        ["Alex Carey", "WK", 85, 89, 22, "04"], ["Pat Cummins", "BOWL", 74, 78, 96, "30"],
        ["Mitchell Starc", "BOWL", 62, 65, 95, "56"], ["Nathan Lyon", "BOWL", 54, 62, 95, "67"],
        ["Josh Hazlewood", "BOWL", 46, 54, 96, "38"]
      ])
    },
    {
      id: "test_eng", category: "test", name: "England (Test)", short: "ENG", city: "Lord's",
      primary: "#f1f5f9", secondary: "#1e3a8a", helmet: "#1e3a8a", badge: "🏴",
      roster: makeSquad("xeng", [
        ["Zak Crawley", "BAT", 90, 88, 22, "06"], ["Ben Duckett", "BAT", 91, 92, 22, "17"],
        ["Ollie Pope", "BAT", 87, 90, 22, "80"], ["Joe Root", "BAT", 89, 99, 64, "66"],
        ["Harry Brook", "BAT", 95, 95, 42, "88"], ["Ben Stokes", "AR", 94, 91, 88, "55"],
        ["Jamie Smith", "WK", 89, 90, 22, "39"], ["Chris Woakes", "AR", 76, 80, 91, "19"],
        ["Gus Atkinson", "BOWL", 68, 72, 92, "37"], ["Mark Wood", "BOWL", 54, 60, 93, "33"],
        ["Shoaib Bashir", "BOWL", 40, 48, 87, "67"]
      ])
    },
    {
      id: "test_sa", category: "test", name: "South Africa (Test)", short: "SA", city: "Centurion",
      primary: "#f0fdf4", secondary: "#15803d", helmet: "#14532d", badge: "🇿🇦",
      roster: makeSquad("xsa", [
        ["Aiden Markram", "BAT", 90, 91, 66, "04"], ["Ryan Rickelton", "BAT", 90, 90, 22, "44"],
        ["Tristan Stubbs", "BAT", 91, 90, 48, "30"], ["Temba Bavuma", "BAT", 85, 93, 26, "11"],
        ["David Bedingham", "BAT", 87, 89, 26, "03"], ["Kyle Verreynne", "WK", 84, 88, 22, "97"],
        ["Marco Jansen", "AR", 78, 78, 94, "70"], ["Wiaan Mulder", "AR", 78, 81, 86, "24"],
        ["Keshav Maharaj", "BOWL", 60, 68, 93, "16"], ["Kagiso Rabada", "BOWL", 56, 62, 97, "25"],
        ["Dane Paterson", "BOWL", 44, 52, 88, "42"]
      ])
    },
    {
      id: "test_nz", category: "test", name: "New Zealand (Test)", short: "NZ", city: "Wellington",
      primary: "#e2e8f0", secondary: "#0f172a", helmet: "#020617", badge: "🇳🇿",
      roster: makeSquad("xnz", [
        ["Tom Latham", "BAT", 86, 92, 22, "48"], ["Devon Conway", "BAT", 87, 92, 22, "88"],
        ["Kane Williamson", "BAT", 87, 98, 48, "22"], ["Rachin Ravindra", "AR", 90, 93, 76, "08"],
        ["Daryl Mitchell", "BAT", 90, 92, 54, "75"], ["Tom Blundell", "WK", 84, 89, 22, "66"],
        ["Glenn Phillips", "AR", 91, 88, 80, "23"], ["Mitchell Santner", "AR", 76, 82, 91, "74"],
        ["Matt Henry", "BOWL", 56, 62, 94, "21"], ["William O'Rourke", "BOWL", 44, 52, 91, "02"],
        ["Ajaz Patel", "BOWL", 42, 50, 90, "24"]
      ])
    },
    {
      id: "test_pak", category: "test", name: "Pakistan (Test)", short: "PAK", city: "Rawalpindi",
      primary: "#ecfdf5", secondary: "#166534", helmet: "#14532d", badge: "🇵🇰",
      roster: makeSquad("xpak", [
        ["Shan Masood", "BAT", 84, 89, 26, "94"], ["Saim Ayub", "BAT", 89, 88, 52, "63"],
        ["Babar Azam", "BAT", 89, 95, 30, "56"], ["Saud Shakeel", "BAT", 84, 93, 30, "59"],
        ["Mohammad Rizwan", "WK", 87, 93, 22, "16"], ["Salman Ali Agha", "AR", 85, 89, 72, "67"],
        ["Kamran Ghulam", "BAT", 84, 87, 44, "28"], ["Sajid Khan", "BOWL", 58, 62, 92, "68"],
        ["Noman Ali", "BOWL", 60, 66, 92, "61"], ["Shaheen Shah Afridi", "BOWL", 60, 66, 93, "10"],
        ["Naseem Shah", "BOWL", 52, 58, 91, "71"]
      ])
    },
    {
      id: "test_sl", category: "test", name: "Sri Lanka (Test)", short: "SL", city: "Galle",
      primary: "#eff6ff", secondary: "#1e40af", helmet: "#172554", badge: "🇱🇰",
      roster: makeSquad("xsl", [
        ["Pathum Nissanka", "BAT", 88, 92, 24, "18"], ["Dimuth Karunaratne", "BAT", 83, 92, 26, "21"],
        ["Dinesh Chandimal", "BAT", 85, 92, 22, "17"], ["Angelo Mathews", "AR", 85, 90, 68, "69"],
        ["Kamindu Mendis", "AR", 89, 94, 72, "21"], ["Dhananjaya de Silva", "AR", 86, 90, 78, "75"],
        ["Kusal Mendis", "WK", 88, 89, 22, "13"], ["Prabath Jayasuriya", "BOWL", 44, 52, 94, "77"],
        ["Asitha Fernando", "BOWL", 44, 52, 91, "98"], ["Vishwa Fernando", "BOWL", 46, 54, 88, "29"],
        ["Milan Rathnayake", "BOWL", 62, 66, 85, "43"]
      ])
    },
    {
      id: "test_wi", category: "test", name: "West Indies (Test)", short: "WI", city: "Kingston",
      primary: "#fef2f2", secondary: "#7f1d1d", helmet: "#450a0a", badge: "🌴",
      roster: makeSquad("xwi", [
        ["Kraigg Brathwaite", "BAT", 80, 91, 44, "11"], ["Mikyle Louis", "BAT", 84, 85, 22, "26"],
        ["Keacy Carty", "BAT", 83, 88, 28, "96"], ["Kavem Hodge", "BAT", 84, 89, 54, "51"],
        ["Alick Athanaze", "BAT", 86, 88, 42, "28"], ["Joshua Da Silva", "WK", 81, 88, 22, "01"],
        ["Justin Greaves", "AR", 84, 86, 76, "27"], ["Roston Chase", "AR", 82, 85, 84, "10"],
        ["Alzarri Joseph", "BOWL", 58, 62, 91, "08"], ["Jayden Seales", "BOWL", 44, 52, 92, "24"],
        ["Shamar Joseph", "BOWL", 46, 52, 93, "70"]
      ])
    }
  ];

  // Expanded Marquee Real-Player Auction Pool (IPL + ODI + T20I + Test stars)
  const AUCTION_POOL = [
    { id: "auc_kohli",    name: "Virat Kohli",          role: "BAT",  power: 94, timing: 98, bowling: 36, basePts: 200, jerseyNo: "18" },
    { id: "auc_bumrah",   name: "Jasprit Bumrah",       role: "BOWL", power: 48, timing: 58, bowling: 99, basePts: 200, jerseyNo: "93" },
    { id: "auc_rohit",    name: "Rohit Sharma",         role: "BAT",  power: 95, timing: 95, bowling: 34, basePts: 190, jerseyNo: "45" },
    { id: "auc_sky",      name: "Suryakumar Yadav",     role: "BAT",  power: 97, timing: 96, bowling: 28, basePts: 185, jerseyNo: "63" },
    { id: "auc_klaasen",  name: "Heinrich Klaasen",     role: "WK",   power: 98, timing: 93, bowling: 22, basePts: 185, jerseyNo: "45" },
    { id: "auc_rashid",   name: "Rashid Khan",          role: "AR",   power: 84, timing: 79, bowling: 98, basePts: 190, jerseyNo: "19" },
    { id: "auc_head",     name: "Travis Head",          role: "BAT",  power: 97, timing: 92, bowling: 48, basePts: 180, jerseyNo: "62" },
    { id: "auc_hardik",   name: "Hardik Pandya",        role: "AR",   power: 95, timing: 88, bowling: 88, basePts: 180, jerseyNo: "33" },
    { id: "auc_cummins",  name: "Pat Cummins",          role: "BOWL", power: 74, timing: 78, bowling: 96, basePts: 175, jerseyNo: "30" },
    { id: "auc_root",     name: "Joe Root",             role: "BAT",  power: 89, timing: 99, bowling: 64, basePts: 175, jerseyNo: "66" },
    { id: "auc_smith",    name: "Steve Smith",          role: "BAT",  power: 88, timing: 98, bowling: 44, basePts: 170, jerseyNo: "49" },
    { id: "auc_kane",     name: "Kane Williamson",      role: "BAT",  power: 87, timing: 98, bowling: 48, basePts: 170, jerseyNo: "22" },
    { id: "auc_pooran",   name: "Nicholas Pooran",      role: "WK",   power: 97, timing: 92, bowling: 22, basePts: 175, jerseyNo: "29" },
    { id: "auc_buttler",  name: "Jos Buttler",          role: "WK",   power: 97, timing: 93, bowling: 22, basePts: 175, jerseyNo: "63" },
    { id: "auc_russell",  name: "Andre Russell",        role: "AR",   power: 98, timing: 86, bowling: 86, basePts: 170, jerseyNo: "12" },
    { id: "auc_jaiswal",  name: "Yashasvi Jaiswal",     role: "BAT",  power: 94, timing: 95, bowling: 36, basePts: 165, jerseyNo: "64" },
    { id: "auc_pant",     name: "Rishabh Pant",         role: "WK",   power: 95, timing: 92, bowling: 20, basePts: 170, jerseyNo: "17" },
    { id: "auc_rabada",   name: "Kagiso Rabada",        role: "BOWL", power: 56, timing: 62, bowling: 97, basePts: 165, jerseyNo: "25" },
    { id: "auc_starc",    name: "Mitchell Starc",       role: "BOWL", power: 62, timing: 65, bowling: 95, basePts: 160, jerseyNo: "56" },
    { id: "auc_shaheen",  name: "Shaheen Shah Afridi",  role: "BOWL", power: 64, timing: 66, bowling: 95, basePts: 160, jerseyNo: "10" },
    { id: "auc_stokes",   name: "Ben Stokes",           role: "AR",   power: 94, timing: 91, bowling: 88, basePts: 170, jerseyNo: "55" },
    { id: "auc_gill",     name: "Shubman Gill",         role: "BAT",  power: 92, timing: 95, bowling: 28, basePts: 160, jerseyNo: "77" },
    { id: "auc_babar",    name: "Babar Azam",           role: "BAT",  power: 90, timing: 96, bowling: 30, basePts: 160, jerseyNo: "56" },
    { id: "auc_jadeja",   name: "Ravindra Jadeja",      role: "AR",   power: 88, timing: 90, bowling: 95, basePts: 155, jerseyNo: "08" },
    { id: "auc_abhishek", name: "Abhishek Sharma",      role: "AR",   power: 96, timing: 90, bowling: 62, basePts: 150, jerseyNo: "04" },
    { id: "auc_salt",     name: "Phil Salt",            role: "WK",   power: 96, timing: 90, bowling: 22, basePts: 150, jerseyNo: "28" },
    { id: "auc_shami",    name: "Mohammed Shami",       role: "BOWL", power: 48, timing: 56, bowling: 95, basePts: 150, jerseyNo: "11" },
    { id: "auc_maxwell",  name: "Glenn Maxwell",        role: "AR",   power: 97, timing: 89, bowling: 82, basePts: 145, jerseyNo: "32" },
    { id: "auc_kuldeep",  name: "Kuldeep Yadav",        role: "BOWL", power: 52, timing: 60, bowling: 94, basePts: 145, jerseyNo: "23" },
    { id: "auc_boult",    name: "Trent Boult",          role: "BOWL", power: 48, timing: 56, bowling: 93, basePts: 140, jerseyNo: "18" },
    { id: "auc_brook",    name: "Harry Brook",          role: "BAT",  power: 95, timing: 95, bowling: 42, basePts: 155, jerseyNo: "88" },
    { id: "auc_rinku",    name: "Rinku Singh",          role: "BAT",  power: 95, timing: 90, bowling: 28, basePts: 135, jerseyNo: "35" }
  ];

  const COSMETICS = {
    bats: [
      { id: "classic", name: "English Willow",   color: "#e6c184", grip: "#111827", cost: 0 },
      { id: "gold",    name: "Royal Gold Blade", color: "#f5c542", grip: "#7f1d1d", cost: 25 },
      { id: "flame",   name: "Crimson Flame",    color: "#ef4444", grip: "#f8fafc", cost: 40 },
      { id: "ice",     name: "Glacier Carbon",   color: "#38bdf8", grip: "#0f172a", cost: 55 }
    ],
    gloves: [
      { id: "white",   name: "Pro White",     color: "#f8fafc", cost: 0 },
      { id: "gold",    name: "Champion Gold", color: "#f5c542", cost: 15 },
      { id: "cyan",    name: "Electric Cyan", color: "#38bdf8", cost: 20 }
    ],
    pads: [
      { id: "white",   name: "Classic White", color: "#f8fafc", cost: 0 },
      { id: "navy",    name: "Midnight Navy", color: "#1e3a8a", cost: 20 },
      { id: "emerald", name: "Turf Emerald",  color: "#16a34a", cost: 25 }
    ],
    faceStyles: [
      { id: "classic", name: "Clean Classic" },
      { id: "beard",   name: "Full Beard" },
      { id: "shades",  name: "Sport Shades" },
      { id: "band",    name: "Headband Pro" }
    ]
  };

  const DEFAULT_SHOT_PRESETS = [
    { id: "preset_cover",    name: "Cover Drive",     angle: 0.55,  power: "drive",  foot: "front" },
    { id: "preset_pull",     name: "Pull Shot",       angle: -0.78, power: "loft",   foot: "back" },
    { id: "preset_straight", name: "Straight Six",    angle: 0.0,   power: "loft",   foot: "front" },
    { id: "preset_sweep",    name: "Leg Sweep",       angle: -0.92, power: "drive",  foot: "front" },
    { id: "preset_cut",      name: "Square Cut",      angle: 0.90,  power: "drive",  foot: "back" },
    { id: "preset_scoop",    name: "Ramp Scoop",      angle: -0.25, power: "loft",   foot: "back" },
    { id: "preset_glance",   name: "Fine Glance",     angle: -0.62, power: "drive",  foot: "front" },
    { id: "preset_defend",   name: "Solid Block",     angle: 0.0,   power: "defend", foot: "front" }
  ];

  // Expanded English & Kannada Commentary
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
        "Thick edge flies safely! Tight moment — review it with UltraEdge!",
        "Ooh, sharp bounce beats the outside edge! Snickometer might tell a story."
      ],
      review: [
        "Going upstairs to the Third Umpire — checking UltraEdge, Snickometer and Hotspot!"
      ],
      pinkball: [
        "Under the twilight sky, the Pink Ball zips around under lights!"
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
        "ಎಡ್ಜ್ ಆಯಿತು! ಅಲ್ಟ್ರಾ-ಎಡ್ಜ್ ಪರಿಶೀಲನೆ ಮಾಡಬಹುದು!",
        "ಬ್ಯಾಟ್ ಅಂಚಿಗೆ ತಪ್ಪಿ ಹೋದ ತೀಕ್ಷ್ಣ ಎಸೆತ!"
      ],
      review: [
        "ಮೂರನೇ ಅಂಪೈರ್ ಪರಿಶೀಲನೆ — ಅಲ್ಟ್ರಾ-ಎಡ್ಜ್, ಸ್ನಿಕೋಮೀಟರ್ ಮತ್ತು ಹಾಟ್‌ಸ್ಪಾಟ್!"
      ],
      pinkball: [
        "ಸಂಜೆ ಬೆಳಕಿನಲ್ಲಿ ಪಿಂಕ್ ಬಾಲ್ ಅದ್ಭುತ ಸ್ವಿಂಗ್ ನೀಡುತ್ತಿದೆ!"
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
      email: "",
      isGuest,
      salt: "",
      hash: "",
      coins: 60,
      xp: 0,
      level: 1,
      matches: 0,
      wins: 0,
      runs: 0,
      ballsFaced: 0,
      wickets: 0,
      sixes: 0,
      fours: 0,
      fifties: 0,
      hundreds: 0,
      bestScore: 0,
      bestBowlWkts: 0,
      tournamentsWon: 0,
      leaguesWon: 0,
      challengesWon: [],
      attributes: { power: 82, timing: 82, bowling: 76, fielding: 80 },
      careerLog: [],
      savedHighlights: [],
      customTeams: [],
      draftedSquad: [],
      auctionPurse: 1000,
      custom: {
        jerseyName: name || "KING",
        jerseyNo: "18",
        primary: "#dc2626",
        helmet: "#111827",
        skin: "#d69e72",
        jerseyPattern: "solid",
        faceStyle: "classic",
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
        fieldingMode: "auto",
        cloudSyncUrl: ""
      }
    };
  }

  function ensureProfileFields(p) {
    if (!p) return p;
    const def = defaultProfile(p.name, p.isGuest);
    Object.keys(def).forEach((k) => {
      if (p[k] === undefined) p[k] = def[k];
    });
    if (!p.attributes) p.attributes = def.attributes;
    if (!p.custom) p.custom = def.custom;
    Object.keys(def.custom).forEach((k) => { if (p.custom[k] === undefined) p.custom[k] = def.custom[k]; });
    if (!p.settings) p.settings = def.settings;
    Object.keys(def.settings).forEach((k) => { if (p.settings[k] === undefined) p.settings[k] = def.settings[k]; });
    if (!p.keys) p.keys = def.keys;
    Object.keys(def.keys).forEach((k) => { if (p.keys[k] === undefined) p.keys[k] = def.keys[k]; });
    return p;
  }

  function loadStore() {
    try {
      const raw = localStorage.getItem(STORE_KEY);
      if (raw) {
        const parsed = JSON.parse(raw);
        if (parsed && Array.isArray(parsed.users)) {
          parsed.users.forEach(ensureProfileFields);
          return parsed;
        }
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

  function createTournament(userTeamId, mode = "worldcup", extraTeams = []) {
    const wantedCat = mode === "worldcup" ? "odi" : mode === "league" ? "ipl" : "t20i";
    const matching = [...TEAMS, ...extraTeams].filter((t) => t.category === wantedCat || !t.category);
    const ids = matching.map((t) => t.id);
    const pool = [userTeamId, ...ids.filter((id) => id !== userTeamId)].slice(0, 8);
    const groupA = pool.slice(0, 4);
    const groupB = pool.slice(4, 8);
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
    const titles = {
      worldcup: "Road to World Cup (ODI)",
      league: "Road to League Season (IPL)",
      tournament: "Premier T20I Tournament"
    };
    return {
      mode,
      title: titles[mode] || "Championship",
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
    BALL_TYPES,
    BATTING_STYLES,
    BOWL_STYLES,
    FIELD_PRESETS,
    CHALLENGES,
    TEAMS,
    AUCTION_POOL,
    COSMETICS,
    DEFAULT_SHOT_PRESETS,
    pickLine,
    hashPw,
    defaultProfile,
    ensureProfileFields,
    loadStore,
    saveStore,
    xpReq,
    rankFor,
    createTournament
  };
})();
