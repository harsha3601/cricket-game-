/* =====================================================================
   KING CRICKET 3D — Web Audio SFX & English/Kannada Speech Commentary
   ===================================================================== */
window.KC_AUDIO = (() => {
  "use strict";

  let ctx = null;
  let enabled = true;
  let lang = "en";
  let rainNode = null;
  let rainGain = null;

  function ensure() {
    if (!enabled) return null;
    if (!ctx) {
      const AC = window.AudioContext || window.webkitAudioContext;
      if (!AC) return null;
      ctx = new AC();
    }
    if (ctx.state === "suspended") ctx.resume().catch(() => {});
    return ctx;
  }

  function tone(freq, dur, type = "sine", vol = 0.1, slideTo = null) {
    const c = ensure();
    if (!c) return;
    const osc = c.createOscillator();
    const g = c.createGain();
    osc.type = type;
    osc.frequency.setValueAtTime(freq, c.currentTime);
    if (slideTo) osc.frequency.exponentialRampToValueAtTime(slideTo, c.currentTime + dur);
    g.gain.setValueAtTime(vol, c.currentTime);
    g.gain.exponentialRampToValueAtTime(0.001, c.currentTime + dur);
    osc.connect(g);
    g.connect(c.destination);
    osc.start();
    osc.stop(c.currentTime + dur);
  }

  function noiseBurst(dur, freq, q, vol) {
    const c = ensure();
    if (!c) return;
    const len = Math.floor(c.sampleRate * dur);
    const buf = c.createBuffer(1, len, c.sampleRate);
    const d = buf.getChannelData(0);
    for (let i = 0; i < len; i++) d[i] = (Math.random() * 2 - 1) * 0.65;
    const src = c.createBufferSource();
    src.buffer = buf;
    const flt = c.createBiquadFilter();
    flt.type = "bandpass";
    flt.frequency.value = freq;
    flt.Q.value = q;
    const g = c.createGain();
    g.gain.setValueAtTime(0.001, c.currentTime);
    g.gain.linearRampToValueAtTime(vol, c.currentTime + 0.08);
    g.gain.exponentialRampToValueAtTime(0.001, c.currentTime + dur);
    src.connect(flt);
    flt.connect(g);
    g.connect(c.destination);
    src.start();
  }

  function setRainAmbience(active) {
    if (!active) {
      if (rainGain && ctx) {
        try { rainGain.gain.linearRampToValueAtTime(0.0001, ctx.currentTime + 0.25); } catch {}
      }
      return;
    }
    const c = ensure();
    if (!c) return;
    if (!rainNode) {
      const len = c.sampleRate * 2;
      const buf = c.createBuffer(1, len, c.sampleRate);
      const d = buf.getChannelData(0);
      for (let i = 0; i < len; i++) d[i] = (Math.random() * 2 - 1) * 0.35;
      rainNode = c.createBufferSource();
      rainNode.buffer = buf;
      rainNode.loop = true;
      const hp = c.createBiquadFilter();
      hp.type = "highpass";
      hp.frequency.value = 1100;
      rainGain = c.createGain();
      rainGain.gain.value = 0.001;
      rainNode.connect(hp);
      hp.connect(rainGain);
      rainGain.connect(c.destination);
      rainNode.start();
    }
    try { rainGain.gain.linearRampToValueAtTime(0.028, c.currentTime + 0.3); } catch {}
  }

  function speak(text) {
    if (!enabled || lang === "off" || !text || !window.speechSynthesis) return;
    try {
      window.speechSynthesis.cancel();
      const u = new SpeechSynthesisUtterance(text);
      u.lang = lang === "kn" ? "kn-IN" : "en-IN";
      u.rate = 1.04;
      u.pitch = 1.0;
      u.volume = 0.85;
      window.speechSynthesis.speak(u);
    } catch {}
  }

  return {
    configure(nextEnabled, nextLang) {
      enabled = !!nextEnabled;
      lang = nextLang || "en";
      if (!enabled) setRainAmbience(false);
    },
    unlock: ensure,
    click() { tone(540, 0.05, "sine", 0.05, 680); },
    toss() {
      [700, 920, 1140, 820, 1020].forEach((f, i) => setTimeout(() => tone(f, 0.06, "triangle", 0.09), i * 80));
    },
    bounce() { tone(110, 0.06, "sine", 0.09, 52); },
    bat(runs) {
      tone(runs >= 4 ? 265 : 200, 0.085, "triangle", 0.25, 92);
      if (runs >= 6) {
        noiseBurst(1.4, 700, 0.85, 0.14);
        [523, 659, 784, 1046].forEach((f, i) => setTimeout(() => tone(f, 0.24, "triangle", 0.1), i * 80));
      } else if (runs >= 4) {
        noiseBurst(1.0, 660, 0.9, 0.1);
        setTimeout(() => tone(587, 0.16, "sine", 0.09, 784), 65);
      }
    },
    edge() { tone(920, 0.04, "triangle", 0.09, 520); },
    wicket() {
      tone(190, 0.11, "sawtooth", 0.16, 62);
      setTimeout(() => tone(135, 0.19, "square", 0.11, 48), 75);
      noiseBurst(0.9, 640, 1.0, 0.09);
    },
    dive() { noiseBurst(0.28, 360, 1.2, 0.08); },
    snick() { tone(1920, 0.028, "triangle", 0.16, 820); noiseBurst(0.035, 2400, 3.0, 0.08); },
    auctionHammer() { tone(320, 0.09, "square", 0.14, 140); setTimeout(() => tone(640, 0.16, "triangle", 0.1), 85); },
    levelUp() {
      [523, 659, 784, 987, 1046].forEach((f, i) => setTimeout(() => tone(f, 0.24, "triangle", 0.12), i * 85));
    },
    cheer() { noiseBurst(1.1, 680, 0.85, 0.11); },
    crowdRoar() { noiseBurst(1.8, 560, 0.75, 0.15); },
    setRainAmbience,
    speak
  };
})();
