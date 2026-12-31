/* =====================================================================
   KING CRICKET 3D — Three.js Stadium, Players, Weather & Replay Engine
   ===================================================================== */
window.KC_3D = (() => {
  "use strict";

  let renderer, scene, camera;
  let ready = false;
  let containerEl = null;

  let hemiLight, dirLight, ambientLight;
  let floodLights = [];
  let starField, crowdPoints, rainPoints;
  let outfieldMesh, pitchMesh, ledWallMesh, lowerBowlMesh, upperBowlMesh, roofMesh, ropeMesh;
  let aimRingMesh, activeFielderRing;
  let batter, nonStriker, bowler, keeper, umpire, fielders = [];
  let ballMesh, seamMesh, trailMeshes = [];
  let nearStumps = [], nearBails = [], farStumps = [];
  let bailsFlying = false, bailVels = [];

  let currentStadium = null;
  let currentLight = "night";
  let currentWeather = "clear";
  let currentPitch = "flat";
  let currentGraphics = "high";
  let boundaryRadius = 56;
  const PITCH_HALF = 10.2;

  let camTargetPos = null;
  let camTargetLook = null;

  function makeTurfTex(colorA, colorB) {
    const c = document.createElement("canvas");
    c.width = 512; c.height = 512;
    const g = c.getContext("2d");
    for (let i = 0; i < 16; i++) {
      g.fillStyle = i % 2 === 0 ? colorA : colorB;
      g.fillRect(0, i * 32, 512, 32);
    }
    for (let i = 0; i < 320; i++) {
      g.fillStyle = i % 2 === 0 ? "rgba(255,255,255,0.035)" : "rgba(0,0,0,0.05)";
      g.fillRect(Math.random() * 512, Math.random() * 512, 3, 2);
    }
    const tex = new THREE.CanvasTexture(c);
    tex.wrapS = tex.wrapT = THREE.RepeatWrapping;
    tex.repeat.set(6, 6);
    return tex;
  }

  function makePitchTex(baseColor) {
    const c = document.createElement("canvas");
    c.width = 256; c.height = 1024;
    const g = c.getContext("2d");
    g.fillStyle = baseColor;
    g.fillRect(0, 0, 256, 1024);
    for (let i = 0; i < 520; i++) {
      g.fillStyle = i % 2 === 0 ? "rgba(80,55,25,0.12)" : "rgba(255,244,214,0.14)";
      g.fillRect(Math.random() * 256, Math.random() * 1024, 4 + Math.random() * 8, 2);
    }
    g.fillStyle = "#ffffff";
    [110, 914].forEach((y) => {
      g.fillRect(10, y - 4, 236, 7);
      g.fillRect(42, y < 512 ? 0 : y, 6, 110);
      g.fillRect(208, y < 512 ? 0 : y, 6, 110);
    });
    return new THREE.CanvasTexture(c);
  }

  function createStumps(zPos, withBails) {
    const stumps = [], bails = [];
    const wood = new THREE.MeshStandardMaterial({ color: 0xfef3c7, roughness: 0.5 });
    [-0.14, 0, 0.14].forEach((x) => {
      const m = new THREE.Mesh(new THREE.CylinderGeometry(0.026, 0.03, 0.78, 8), wood);
      m.position.set(x, 0.39, zPos);
      m.castShadow = true;
      scene.add(m);
      stumps.push({ mesh: m, home: m.position.clone() });
    });
    [-0.07, 0.07].forEach((x) => {
      const b = new THREE.Mesh(
        new THREE.CylinderGeometry(0.015, 0.015, 0.135, 6),
        new THREE.MeshStandardMaterial({ color: 0xf5c542, roughness: 0.35 })
      );
      b.rotation.z = Math.PI / 2;
      b.position.set(x, 0.80, zPos);
      scene.add(b);
      if (withBails) bails.push({ mesh: b, home: b.position.clone() });
    });
    return { stumps, bails };
  }

  function createPlayerMesh(opts) {
    const g = new THREE.Group();
    const jerseyMat = new THREE.MeshStandardMaterial({ color: opts.jersey || "#dc2626", roughness: 0.55 });
    const pantsMat  = new THREE.MeshStandardMaterial({ color: opts.pants || "#111827", roughness: 0.6 });
    const helmetMat = new THREE.MeshStandardMaterial({ color: opts.helmet || opts.jersey || "#111827", roughness: 0.28, metalness: 0.28 });
    const skinMat   = new THREE.MeshStandardMaterial({ color: opts.skin || "#d69e72", roughness: 0.65 });
    const padMat    = new THREE.MeshStandardMaterial({ color: opts.padColor || "#f8fafc", roughness: 0.48 });
    const gloveMat  = new THREE.MeshStandardMaterial({ color: opts.gloveColor || "#f8fafc", roughness: 0.5 });
    const batBladeMat = new THREE.MeshStandardMaterial({ color: opts.batColor || "#e6c184", roughness: 0.4 });
    const batGripMat  = new THREE.MeshStandardMaterial({ color: opts.gripColor || "#111827", roughness: 0.6 });

    const leftLeg = new THREE.Mesh(new THREE.BoxGeometry(0.18, 0.78, 0.2), opts.hasPads ? padMat : pantsMat);
    leftLeg.position.set(-0.14, 0.39, 0);
    leftLeg.castShadow = true;
    const rightLeg = new THREE.Mesh(new THREE.BoxGeometry(0.18, 0.78, 0.2), opts.hasPads ? padMat : pantsMat);
    rightLeg.position.set(0.14, 0.39, 0);
    rightLeg.castShadow = true;
    g.add(leftLeg, rightLeg);

    const shoeMat = new THREE.MeshStandardMaterial({ color: 0xffffff, roughness: 0.4 });
    [-0.14, 0.14].forEach((x) => {
      const sh = new THREE.Mesh(new THREE.BoxGeometry(0.16, 0.09, 0.3), shoeMat);
      sh.position.set(x, 0.045, -0.05);
      g.add(sh);
    });

    const torso = new THREE.Mesh(new THREE.BoxGeometry(0.52, 0.66, 0.28), jerseyMat);
    torso.position.set(0, 1.12, 0);
    torso.castShadow = true;
    g.add(torso);

    const head = new THREE.Mesh(new THREE.SphereGeometry(0.165, 14, 14), skinMat);
    head.position.set(0, 1.63, 0);
    head.castShadow = true;
    g.add(head);

    if (opts.hasHelmet) {
      const dome = new THREE.Mesh(new THREE.SphereGeometry(0.188, 14, 10, 0, Math.PI * 2, 0, Math.PI * 0.62), helmetMat);
      dome.position.set(0, 1.65, 0);
      const visor = new THREE.Mesh(new THREE.BoxGeometry(0.24, 0.032, 0.14), helmetMat);
      visor.position.set(0, 1.64, -0.17);
      const grille = new THREE.Mesh(new THREE.BoxGeometry(0.22, 0.07, 0.022), new THREE.MeshStandardMaterial({ color: 0xcbd5e1, metalness: 0.72, roughness: 0.2 }));
      grille.position.set(0, 1.56, -0.19);
      g.add(dome, visor, grille);
    } else if (opts.hat) {
      const brim = new THREE.Mesh(new THREE.CylinderGeometry(0.29, 0.29, 0.026, 16), new THREE.MeshStandardMaterial({ color: 0xffffff }));
      brim.position.set(0, 1.76, 0);
      const top = new THREE.Mesh(new THREE.CylinderGeometry(0.14, 0.16, 0.14, 16), new THREE.MeshStandardMaterial({ color: 0xffffff }));
      top.position.set(0, 1.83, 0);
      g.add(brim, top);
    }

    const armPivot = new THREE.Group();
    armPivot.position.set(0.32, 1.38, 0);
    const armR = new THREE.Mesh(new THREE.BoxGeometry(0.15, 0.56, 0.15), jerseyMat);
    armR.position.set(0, -0.24, 0);
    armR.castShadow = true;
    const gloveR = new THREE.Mesh(new THREE.BoxGeometry(0.14, 0.14, 0.14), gloveMat);
    gloveR.position.set(0, -0.52, -0.02);
    armPivot.add(armR, gloveR);
    g.add(armPivot);

    const armL = new THREE.Mesh(new THREE.BoxGeometry(0.15, 0.52, 0.15), jerseyMat);
    armL.position.set(-0.32, 1.15, 0);
    const gloveL = new THREE.Mesh(new THREE.BoxGeometry(0.14, 0.14, 0.14), gloveMat);
    gloveL.position.set(-0.32, 0.87, -0.02);
    g.add(armL, gloveL);

    const stripeMat = new THREE.MeshStandardMaterial({ color: opts.secondary || "#f5c542", roughness: 0.5 });
    const stripe = new THREE.Mesh(new THREE.BoxGeometry(0.54, 0.14, 0.295), stripeMat);
    stripe.position.set(0, 1.18, 0);
    stripe.visible = false;
    g.add(stripe);

    // Original player face details (eyes, beard, shades, headband)
    const eyeMat = new THREE.MeshBasicMaterial({ color: 0x111827 });
    [-0.055, 0.055].forEach((ex) => {
      const eye = new THREE.Mesh(new THREE.SphereGeometry(0.017, 6, 6), eyeMat);
      eye.position.set(ex, 1.655, -0.152);
      g.add(eye);
    });
    const beard = new THREE.Mesh(new THREE.BoxGeometry(0.18, 0.11, 0.09), new THREE.MeshStandardMaterial({ color: 0x1f2937, roughness: 0.9 }));
    beard.position.set(0, 1.54, -0.125);
    beard.visible = false;
    const shades = new THREE.Mesh(new THREE.BoxGeometry(0.22, 0.052, 0.045), new THREE.MeshStandardMaterial({ color: 0x0f172a, metalness: 0.75, roughness: 0.15 }));
    shades.position.set(0, 1.655, -0.156);
    shades.visible = false;
    const headband = new THREE.Mesh(new THREE.TorusGeometry(0.17, 0.022, 6, 18), stripeMat);
    headband.rotation.x = Math.PI / 2;
    headband.position.set(0, 1.71, 0);
    headband.visible = false;
    g.add(beard, shades, headband);

    if (opts.hasBat) {
      const handle = new THREE.Mesh(new THREE.CylinderGeometry(0.022, 0.022, 0.34, 8), batGripMat);
      handle.position.set(0, -0.58, -0.06);
      const blade = new THREE.Mesh(new THREE.BoxGeometry(0.12, 0.72, 0.048), batBladeMat);
      blade.position.set(0, -0.95, -0.06);
      blade.castShadow = true;
      armPivot.add(handle, blade);
    }

    return { group: g, armPivot, leftLeg, rightLeg, jerseyMat, stripeMat, stripe, pantsMat, helmetMat, skinMat, padMat, gloveMat, batBladeMat, batGripMat, beard, shades, headband };
  }

  function init(canvasEl) {
    if (ready) return true;
    if (typeof THREE === "undefined") return false;
    containerEl = canvasEl;

    renderer = new THREE.WebGLRenderer({ canvas: canvasEl, antialias: true, powerPreference: "high-performance" });
    renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2));
    renderer.shadowMap.enabled = true;
    renderer.shadowMap.type = THREE.PCFSoftShadowMap;

    scene = new THREE.Scene();
    camera = new THREE.PerspectiveCamera(50, window.innerWidth / window.innerHeight, 0.2, 460);
    camTargetPos = new THREE.Vector3(0.2, 4.5, 16.8);
    camTargetLook = new THREE.Vector3(0, 1.1, -6);

    ambientLight = new THREE.AmbientLight(0xffffff, 0.42);
    hemiLight = new THREE.HemisphereLight(0x88ccff, 0x154d2b, 0.7);
    dirLight = new THREE.DirectionalLight(0xffffff, 1.0);
    dirLight.position.set(24, 42, 26);
    dirLight.castShadow = true;
    dirLight.shadow.mapSize.set(1024, 1024);
    const sc = 36;
    dirLight.shadow.camera.left = -sc; dirLight.shadow.camera.right = sc;
    dirLight.shadow.camera.top = sc;  dirLight.shadow.camera.bottom = -sc;
    scene.add(ambientLight, hemiLight, dirLight);

    // Outfield
    outfieldMesh = new THREE.Mesh(
      new THREE.CircleGeometry(boundaryRadius + 8, 64),
      new THREE.MeshStandardMaterial({ map: makeTurfTex("#166534", "#1d7e42"), roughness: 0.92 })
    );
    outfieldMesh.rotation.x = -Math.PI / 2;
    outfieldMesh.receiveShadow = true;
    scene.add(outfieldMesh);

    const innerCircle = new THREE.Mesh(
      new THREE.RingGeometry(24.7, 25.0, 64),
      new THREE.MeshBasicMaterial({ color: 0xffffff, transparent: true, opacity: 0.55, side: THREE.DoubleSide })
    );
    innerCircle.rotation.x = -Math.PI / 2;
    innerCircle.position.y = 0.025;
    scene.add(innerCircle);

    ropeMesh = new THREE.Mesh(
      new THREE.TorusGeometry(boundaryRadius, 0.28, 10, 96),
      new THREE.MeshStandardMaterial({ color: 0xf5c542, emissive: 0x805d00, emissiveIntensity: 0.35 })
    );
    ropeMesh.rotation.x = Math.PI / 2;
    ropeMesh.position.y = 0.2;
    scene.add(ropeMesh);

    ledWallMesh = new THREE.Mesh(
      new THREE.CylinderGeometry(boundaryRadius + 2.8, boundaryRadius + 2.8, 1.5, 64, 1, true),
      new THREE.MeshStandardMaterial({ color: 0xeab308, emissive: 0x926b00, emissiveIntensity: 0.5, side: THREE.DoubleSide })
    );
    ledWallMesh.position.y = 0.75;
    scene.add(ledWallMesh);

    lowerBowlMesh = new THREE.Mesh(
      new THREE.CylinderGeometry(boundaryRadius + 14, boundaryRadius + 3.2, 11, 48, 1, true),
      new THREE.MeshStandardMaterial({ color: 0x1e293b, roughness: 0.85, side: THREE.DoubleSide })
    );
    lowerBowlMesh.position.y = 5.5;
    upperBowlMesh = new THREE.Mesh(
      new THREE.CylinderGeometry(boundaryRadius + 22, boundaryRadius + 14, 10, 48, 1, true),
      new THREE.MeshStandardMaterial({ color: 0x0f172a, roughness: 0.9, side: THREE.DoubleSide })
    );
    upperBowlMesh.position.y = 15.5;
    roofMesh = new THREE.Mesh(
      new THREE.RingGeometry(boundaryRadius + 8, boundaryRadius + 24, 48),
      new THREE.MeshStandardMaterial({ color: 0x334155, side: THREE.DoubleSide, roughness: 0.7 })
    );
    roofMesh.rotation.x = Math.PI / 2;
    roofMesh.position.y = 20.6;
    scene.add(lowerBowlMesh, upperBowlMesh, roofMesh);

    const ssMat = new THREE.MeshStandardMaterial({ color: 0xf8fafc, emissive: 0x334155, emissiveIntensity: 0.18 });
    [-boundaryRadius - 1.5, boundaryRadius + 1.5].forEach((z) => {
      const ss = new THREE.Mesh(new THREE.BoxGeometry(10.5, 4.6, 0.4), ssMat);
      ss.position.set(0, 2.3, z);
      scene.add(ss);
    });

    // Spectators
    const crowdCount = 950;
    const cPos = new Float32Array(crowdCount * 3);
    const cCol = new Float32Array(crowdCount * 3);
    const pal = [0xf5c542, 0x38bdf8, 0x22c55e, 0xef4444, 0xf8fafc, 0xec4899];
    for (let i = 0; i < crowdCount; i++) {
      const ang = Math.random() * Math.PI * 2;
      const tier = Math.random() > 0.44 ? 0 : 1;
      const r = boundaryRadius + (tier === 0 ? 5.5 + Math.random() * 7.5 : 15 + Math.random() * 6);
      cPos[i * 3] = Math.cos(ang) * r;
      cPos[i * 3 + 1] = tier === 0 ? 2 + Math.random() * 7.5 : 12 + Math.random() * 7.5;
      cPos[i * 3 + 2] = Math.sin(ang) * r;
      const col = new THREE.Color(pal[i % pal.length]);
      cCol[i * 3] = col.r; cCol[i * 3 + 1] = col.g; cCol[i * 3 + 2] = col.b;
    }
    const cGeo = new THREE.BufferGeometry();
    cGeo.setAttribute("position", new THREE.BufferAttribute(cPos, 3));
    cGeo.setAttribute("color", new THREE.BufferAttribute(cCol, 3));
    crowdPoints = new THREE.Points(cGeo, new THREE.PointsMaterial({ size: 1.05, vertexColors: true }));
    scene.add(crowdPoints);

    // Stars
    const sPos = new Float32Array(260 * 3);
    for (let i = 0; i < 260; i++) {
      const th = Math.random() * Math.PI * 2;
      const r = 115 + Math.random() * 60;
      sPos[i * 3] = Math.cos(th) * r;
      sPos[i * 3 + 1] = 48 + Math.random() * 72;
      sPos[i * 3 + 2] = Math.sin(th) * r;
    }
    const sGeo = new THREE.BufferGeometry();
    sGeo.setAttribute("position", new THREE.BufferAttribute(sPos, 3));
    starField = new THREE.Points(sGeo, new THREE.PointsMaterial({ color: 0xffffff, size: 0.9 }));
    scene.add(starField);

    // Rain particles
    const rCount = 900;
    const rPos = new Float32Array(rCount * 3);
    for (let i = 0; i < rCount; i++) {
      rPos[i * 3] = (Math.random() - 0.5) * 90;
      rPos[i * 3 + 1] = Math.random() * 40;
      rPos[i * 3 + 2] = (Math.random() - 0.5) * 90;
    }
    const rGeo = new THREE.BufferGeometry();
    rGeo.setAttribute("position", new THREE.BufferAttribute(rPos, 3));
    rainPoints = new THREE.Points(rGeo, new THREE.PointsMaterial({ color: 0xbae6fd, size: 0.35, transparent: true, opacity: 0.72 }));
    rainPoints.visible = false;
    scene.add(rainPoints);

    // Floodlight towers
    [[42, -52], [-42, -52], [44, 52], [-44, 52]].forEach(([tx, tz]) => {
      const pole = new THREE.Mesh(
        new THREE.CylinderGeometry(0.45, 0.9, 34, 8),
        new THREE.MeshStandardMaterial({ color: 0x475569, metalness: 0.6, roughness: 0.45 })
      );
      pole.position.set(tx, 17, tz);
      const bank = new THREE.Mesh(new THREE.BoxGeometry(8, 3.8, 1.2), new THREE.MeshBasicMaterial({ color: 0xfffbeb }));
      bank.position.set(tx, 34, tz);
      bank.lookAt(0, 0, 0);
      const pl = new THREE.PointLight(0xfff7d6, 1.2, 115);
      pl.position.set(tx * 0.9, 32, tz * 0.9);
      scene.add(pole, bank, pl);
      floodLights.push({ bank, light: pl });
    });

    // Pitch
    pitchMesh = new THREE.Mesh(
      new THREE.PlaneGeometry(3.3, 22.8),
      new THREE.MeshStandardMaterial({ map: makePitchTex("#c9ab78"), roughness: 0.88 })
    );
    pitchMesh.rotation.x = -Math.PI / 2;
    pitchMesh.position.y = 0.03;
    pitchMesh.receiveShadow = true;
    scene.add(pitchMesh);

    // Bowling Aim Reticle
    aimRingMesh = new THREE.Mesh(
      new THREE.RingGeometry(0.28, 0.44, 24),
      new THREE.MeshBasicMaterial({ color: 0x22c55e, side: THREE.DoubleSide, transparent: true, opacity: 0.9 })
    );
    aimRingMesh.rotation.x = -Math.PI / 2;
    aimRingMesh.position.set(0.0, 0.08, 4.2);
    aimRingMesh.visible = false;
    scene.add(aimRingMesh);

    // Active Fielder highlight ring
    activeFielderRing = new THREE.Mesh(
      new THREE.RingGeometry(0.55, 0.76, 24),
      new THREE.MeshBasicMaterial({ color: 0xf5c542, side: THREE.DoubleSide, transparent: true, opacity: 0.88 })
    );
    activeFielderRing.rotation.x = -Math.PI / 2;
    activeFielderRing.position.y = 0.06;
    activeFielderRing.visible = false;
    scene.add(activeFielderRing);

    // Stumps
    const nSet = createStumps(PITCH_HALF, true);
    nearStumps = nSet.stumps; nearBails = nSet.bails;
    farStumps = createStumps(-PITCH_HALF, false).stumps;

    // Players
    batter = createPlayerMesh({ hasHelmet: true, hasBat: true, hasPads: true });
    batter.group.position.set(-0.62, 0, PITCH_HALF - 1.15);
    batter.group.rotation.y = Math.PI * 0.08;
    scene.add(batter.group);

    nonStriker = createPlayerMesh({ hasHelmet: true, hasBat: true, hasPads: true });
    nonStriker.group.position.set(-1.35, 0, -PITCH_HALF + 0.85);
    nonStriker.group.rotation.y = Math.PI;
    scene.add(nonStriker.group);

    bowler = createPlayerMesh({});
    bowler.group.position.set(0.45, 0, -PITCH_HALF - 5.5);
    bowler.group.rotation.y = Math.PI;
    scene.add(bowler.group);

    keeper = createPlayerMesh({ hasHelmet: true, hasPads: true });
    keeper.group.position.set(0.18, -0.18, PITCH_HALF + 3.1);
    keeper.group.scale.y = 0.86;
    scene.add(keeper.group);

    umpire = createPlayerMesh({ jersey: "#f8fafc", pants: "#111827", hat: true });
    umpire.group.position.set(0, 0, -PITCH_HALF - 1.8);
    umpire.group.rotation.y = Math.PI;
    scene.add(umpire.group);

    const spots = [[13, -4], [-14, -6], [21, -24], [-21, -22], [17, 11], [-17, 13]];
    spots.forEach(([fx, fz]) => {
      const f = createPlayerMesh({});
      f.group.position.set(fx, 0, fz);
      f.homeX = fx; f.homeZ = fz;
      f.group.lookAt(0, 0, 8);
      scene.add(f.group);
      fielders.push(f);
    });

    // Ball + Stitched Seam + Trail
    ballMesh = new THREE.Mesh(
      new THREE.SphereGeometry(0.145, 16, 16),
      new THREE.MeshStandardMaterial({ color: 0xf8fafc, emissive: 0x334155, emissiveIntensity: 0.25, roughness: 0.28 })
    );
    seamMesh = new THREE.Mesh(
      new THREE.TorusGeometry(0.146, 0.013, 6, 20),
      new THREE.MeshBasicMaterial({ color: 0x1f2937 })
    );
    seamMesh.rotation.y = Math.PI * 0.35;
    ballMesh.add(seamMesh);
    ballMesh.castShadow = true;
    ballMesh.visible = false;
    scene.add(ballMesh);

    for (let i = 0; i < 14; i++) {
      const tm = new THREE.Mesh(
        new THREE.SphereGeometry(0.11 * (1 - i / 16), 8, 8),
        new THREE.MeshBasicMaterial({ color: 0xf5c542, transparent: true, opacity: 0.58 * (1 - i / 14) })
      );
      tm.visible = false;
      scene.add(tm);
      trailMeshes.push(tm);
    }

    ready = true;
    resize();
    return true;
  }

  function resize() {
    if (!ready) return;
    const w = window.innerWidth;
    const h = window.innerHeight;
    renderer.setSize(w, h);
    camera.aspect = w / h;
    camera.updateProjectionMatrix();
  }

  function applyEnvironment(stadium, lightMode, weatherMode, pitchMode, graphicsMode) {
    if (!ready) return;
    currentStadium = stadium;
    currentLight = lightMode;
    currentWeather = weatherMode;
    currentPitch = pitchMode;
    currentGraphics = graphicsMode || "high";

    renderer.setPixelRatio(currentGraphics === "low" ? 1 : Math.min(window.devicePixelRatio || 1, currentGraphics === "medium" ? 1.5 : 2));
    renderer.shadowMap.enabled = currentGraphics !== "low";
    crowdPoints.visible = currentGraphics !== "low";

    if (stadium) {
      outfieldMesh.material.map = makeTurfTex(stadium.turfA, stadium.turfB);
      outfieldMesh.material.needsUpdate = true;
      lowerBowlMesh.material.color.set(stadium.standA);
      upperBowlMesh.material.color.set(stadium.standB);
      roofMesh.material.color.set(stadium.roof);
      ledWallMesh.material.color.set(stadium.boardColor);
      ledWallMesh.material.emissive.set(stadium.boardColor);
      ledWallMesh.material.emissiveIntensity = lightMode === "day" ? 0.25 : 0.52;
    }

    const pitchInfo = window.KC_DATA.PITCH_TYPES[pitchMode] || window.KC_DATA.PITCH_TYPES.flat;
    pitchMesh.material.map = makePitchTex(pitchInfo.color);
    pitchMesh.material.needsUpdate = true;

    rainPoints.visible = weatherMode === "rain";
    const overcastDim = weatherMode === "clear" ? 1.0 : weatherMode === "overcast" ? 0.78 : 0.65;

    if (lightMode === "day") {
      const bg = weatherMode === "clear" ? 0x5da9f6 : 0x64748b;
      scene.background = new THREE.Color(bg);
      scene.fog = new THREE.Fog(bg, weatherMode === "rain" ? 55 : 95, 220);
      ambientLight.intensity = 0.55 * overcastDim;
      hemiLight.color.setHex(0xdbeafe); hemiLight.intensity = 0.95 * overcastDim;
      dirLight.intensity = 1.35 * overcastDim; dirLight.color.setHex(0xfff7ed);
      starField.visible = false;
      floodLights.forEach((f) => { f.bank.material.color.setHex(0x94a3b8); f.light.intensity = 0; });
    } else if (lightMode === "evening") {
      const bg = weatherMode === "clear" ? 0x3b2a52 : 0x29253a;
      scene.background = new THREE.Color(bg);
      scene.fog = new THREE.Fog(bg, weatherMode === "rain" ? 55 : 85, 210);
      ambientLight.intensity = 0.45 * overcastDim;
      hemiLight.color.setHex(0xfdba74); hemiLight.intensity = 0.72 * overcastDim;
      dirLight.intensity = 0.95 * overcastDim; dirLight.color.setHex(0xfb923c);
      starField.visible = true;
      floodLights.forEach((f) => { f.bank.material.color.setHex(0xfef08a); f.light.intensity = 0.9; });
    } else if (lightMode === "dusk") {
      const bg = weatherMode === "clear" ? 0x4c1d3d : 0x2e1a2b;
      scene.background = new THREE.Color(bg);
      scene.fog = new THREE.Fog(bg, weatherMode === "rain" ? 52 : 82, 205);
      ambientLight.intensity = 0.40 * overcastDim;
      hemiLight.color.setHex(0xf472b6); hemiLight.intensity = 0.65 * overcastDim;
      dirLight.intensity = 0.85 * overcastDim; dirLight.color.setHex(0xf97316);
      starField.visible = weatherMode === "clear";
      floodLights.forEach((f) => { f.bank.material.color.setHex(0xfde68a); f.light.intensity = 1.35; });
    } else {
      scene.background = new THREE.Color(0x061022);
      scene.fog = new THREE.Fog(0x061022, weatherMode === "rain" ? 52 : 85, 210);
      ambientLight.intensity = 0.38 * overcastDim;
      hemiLight.color.setHex(0x6699ff); hemiLight.intensity = 0.56 * overcastDim;
      dirLight.intensity = 0.65 * overcastDim; dirLight.color.setHex(0xe2e8f0);
      starField.visible = weatherMode === "clear";
      floodLights.forEach((f) => { f.bank.material.color.setHex(0xfffbeb); f.light.intensity = 1.25; });
    }
  }

  function setBallType(ballKey) {
    if (!ready || !ballMesh) return;
    const bt = window.KC_DATA.BALL_TYPES[ballKey] || window.KC_DATA.BALL_TYPES.white;
    ballMesh.material.color.set(bt.color);
    ballMesh.material.emissive.set(bt.emissive);
    ballMesh.material.emissiveIntensity = ballKey === "pink" ? 0.55 : 0.25;
    if (seamMesh) seamMesh.material.color.set(bt.seam);
  }

  function applyKits(batKit, bowlKit) {
    if (!ready) return;
    [batter, nonStriker].forEach((pl) => {
      if (!pl) return;
      pl.jerseyMat.color.set(batKit.primary);
      pl.stripeMat.color.set(batKit.secondary || "#f5c542");
      pl.stripe.visible = batKit.jerseyPattern === "stripes";
      pl.pantsMat.color.set(batKit.pants || batKit.helmet || "#111827");
      pl.helmetMat.color.set(batKit.helmet || "#111827");
      pl.skinMat.color.set(batKit.skin || "#d69e72");
      pl.padMat.color.set(batKit.padColor || "#f8fafc");
      pl.gloveMat.color.set(batKit.gloveColor || "#f8fafc");
      pl.batBladeMat.color.set(batKit.batColor || "#e6c184");
      pl.batGripMat.color.set(batKit.gripColor || "#111827");
    });
    const fs = batKit.faceStyle || "classic";
    batter.beard.visible = fs === "beard";
    batter.shades.visible = fs === "shades";
    batter.headband.visible = fs === "band";

    bowler.jerseyMat.color.set(bowlKit.primary);
    bowler.pantsMat.color.set(bowlKit.secondary || "#1e293b");
    keeper.jerseyMat.color.set(bowlKit.primary);
    keeper.helmetMat.color.set(bowlKit.helmet || "#1e293b");
    fielders.forEach((f) => {
      f.jerseyMat.color.set(bowlKit.primary);
      f.pantsMat.color.set(bowlKit.secondary || "#1e293b");
    });
  }

  function setFieldPositions(coords) {
    if (!ready || !Array.isArray(coords)) return;
    fielders.forEach((f, idx) => {
      const c = coords[idx];
      if (!c) return;
      f.homeX = c[0];
      f.homeZ = c[1];
      f.group.position.set(c[0], 0, c[1]);
      f.group.lookAt(0, 0, 8);
    });
  }

  function resetStumps() {
    if (!ready) return;
    bailsFlying = false;
    nearStumps.forEach((s) => { s.mesh.position.copy(s.home); s.mesh.rotation.set(0, 0, 0); });
    nearBails.forEach((b) => { b.mesh.position.copy(b.home); b.mesh.rotation.set(0, 0, Math.PI / 2); });
  }

  function explodeStumps() {
    if (!ready) return;
    bailsFlying = true;
    bailVels = nearBails.map((_, i) => ({
      v: new THREE.Vector3(i === 0 ? -2.0 : 2.1, 4.4 + Math.random() * 1.4, 4.2 + Math.random() * 2.0),
      r: new THREE.Vector3(8, 12, 10)
    }));
    nearStumps[1].mesh.rotation.x = 0.52;
    nearStumps[1].mesh.position.z += 0.24;
  }

  function resetFielders() {
    fielders.forEach((f) => {
      f.group.position.set(f.homeX, 0, f.homeZ);
      f.group.rotation.z = 0;
      f.group.lookAt(0, 0, 8);
    });
  }

  function stepFX(dt, ts, excitement, rainActive) {
    if (!ready) return;
    if (excitement > 0) {
      crowdPoints.position.y = Math.sin(ts * 0.03) * 0.62 * excitement;
    } else {
      crowdPoints.position.y = Math.sin(ts * 0.004) * 0.08;
    }
    if (rainActive && rainPoints.visible) {
      const attr = rainPoints.geometry.getAttribute("position");
      for (let i = 0; i < attr.count; i++) {
        let y = attr.getY(i) - dt * 36;
        if (y < 0) y = 40;
        attr.setY(i, y);
      }
      attr.needsUpdate = true;
    }
    if (bailsFlying) {
      nearBails.forEach((b, i) => {
        const bv = bailVels[i];
        bv.v.y -= 13.5 * dt;
        b.mesh.position.addScaledVector(bv.v, dt);
        b.mesh.rotation.x += bv.r.x * dt;
        b.mesh.rotation.y += bv.r.y * dt;
        if (b.mesh.position.y < 0.05) { b.mesh.position.y = 0.05; bv.v.multiplyScalar(0.45); }
      });
    }
  }

  function setCameraPreset(mode, ballPos, tracking, role) {
    if (!ready) return;
    if (tracking && ballPos) {
      camTargetPos.set(ballPos.x * 0.28, 5.4 + Math.max(0, ballPos.y * 0.35), Math.max(9.5, ballPos.z + 18));
      camTargetLook.copy(ballPos);
    } else if (role === "bowl" || mode === "bowl") {
      camTargetPos.set(-0.8, 3.8, -16.5);
      camTargetLook.set(0, 1.0, 8.5);
    } else if (mode === "pro") {
      // Batsman's Pro helmet/shoulder perspective!
      camTargetPos.set(-0.42, 1.92, PITCH_HALF - 0.15);
      camTargetLook.set(0.0, 0.95, -PITCH_HALF + 2.0);
    } else if (mode === "zoom") {
      camTargetPos.set(-0.9, 2.7, 14.3);
      camTargetLook.set(0, 1.2, -5);
    } else if (mode === "high") {
      camTargetPos.set(0, 14.8, 22);
      camTargetLook.set(0, 0.5, -2);
    } else {
      camTargetPos.set(0.15, 4.4, 16.8);
      camTargetLook.set(0, 1.1, -6);
    }
  }

  function updateCamera(dt) {
    if (!ready) return;
    camera.position.lerp(camTargetPos, Math.min(1, dt * 4.5));
    camera.lookAt(camTargetLook);
  }

  function render() {
    if (!ready) return;
    renderer.render(scene, camera);
  }

  function setTrail(history, show) {
    trailMeshes.forEach((m, i) => {
      if (show && history[i]) {
        m.position.copy(history[i]);
        m.visible = true;
      } else {
        m.visible = false;
      }
    });
  }

  return {
    PITCH_HALF,
    BOUNDARY_RADIUS: boundaryRadius,
    init,
    resize,
    applyEnvironment,
    setBallType,
    applyKits,
    setFieldPositions,
    resetStumps,
    explodeStumps,
    resetFielders,
    stepFX,
    setCameraPreset,
    updateCamera,
    render,
    setTrail,
    get batter() { return batter; },
    get nonStriker() { return nonStriker; },
    get bowler() { return bowler; },
    get keeper() { return keeper; },
    get umpire() { return umpire; },
    get fielders() { return fielders; },
    get ball() { return ballMesh; },
    get aimRing() { return aimRingMesh; },
    get activeFielderRing() { return activeFielderRing; },
    get camera() { return camera; }
  };
})();
