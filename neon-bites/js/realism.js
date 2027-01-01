/* =====================================================================
   REALISM – a more lifelike art pass, loaded after skin.js:
   • customers with real proportions, arms, eyes with irises, hair styles
   • a detailed beach: sun & glow, shaded clouds, island, deep sea with
     glitter, rolling foam, wet sand, sand grain, shells
   • soft warm lighting + vignette over the whole kitchen
   Big textures are painted once into off-screen canvases (cheap per frame).
   ===================================================================== */
(() => {
  const lin = Art.lin,
    rad = Art.rad;
  const ell = (ctx, x, y, rx, ry, fill, stroke, lw = 2) => {
    ctx.beginPath();
    ctx.ellipse(x, y, rx, ry, 0, 0, Math.PI * 2);
    if (fill) {
      ctx.fillStyle = fill;
      ctx.fill();
    }
    if (stroke) {
      ctx.lineWidth = lw;
      ctx.strokeStyle = stroke;
      ctx.stroke();
    }
  };
  const mix = (a, b, k) => Art.lerpColor(a, b, k);
  const rnd = (
    s => () =>
      (s = (s * 16807) % 2147483647) / 2147483647
  )(1234567);
  const buffer = (w, h, paint) => {
    const c = document.createElement('canvas');
    c.width = w;
    c.height = h;
    paint(c.getContext('2d'), w, h);
    return c;
  };

  /* ---------------- customers ---------------- */
  const hash = s => {
    let h = 0;
    for (const ch of s) h = (h * 31 + ch.charCodeAt(0)) | 0;
    return Math.abs(h);
  };
  Art.person = function (ctx, x, y, look, mood, t) {
    const h = hash(look.skin + look.hair + look.shirt),
      style = h % 4,
      eyeCol = ['#4a2a10', '#2a5a8a', '#3a6a3a', '#5a3a1a'][(h >> 3) % 4];
    const skin = look.skin,
      skinD = mix(skin, '#5a2a10', 0.28),
      skinL = mix(skin, '#ffffff', 0.22);
    const breathe = Math.sin(t * 2 + h) * 1.2;
    ctx.save();
    ctx.translate(x, y);
    ell(ctx, 0, 100, 52, 9, 'rgba(0,0,0,.16)');
    // torso & shoulders
    ctx.beginPath();
    ctx.moveTo(-50, 104);
    ctx.quadraticCurveTo(-52, 46 + breathe, -30, 36 + breathe);
    ctx.lineTo(30, 36 + breathe);
    ctx.quadraticCurveTo(52, 46 + breathe, 50, 104);
    ctx.closePath();
    ctx.fillStyle = lin(ctx, -50, 0, 50, 0, [
      [0, mix(look.shirt, '#000', 0.3)],
      [0.35, mix(look.shirt, '#fff', 0.18)],
      [0.6, look.shirt],
      [1, mix(look.shirt, '#000', 0.38)],
    ]);
    ctx.fill();
    ctx.lineWidth = 2;
    ctx.strokeStyle = 'rgba(0,0,0,.35)';
    ctx.stroke();
    ctx.strokeStyle = 'rgba(0,0,0,.18)';
    ctx.lineWidth = 2; // fabric folds
    for (const fx of [-22, 18]) {
      ctx.beginPath();
      ctx.moveTo(fx, 60);
      ctx.quadraticCurveTo(fx + 4, 80, fx - 2, 100);
      ctx.stroke();
    }
    // neck + collar
    Art.rr(ctx, -11, 20, 22, 22, 8);
    ctx.fillStyle = lin(ctx, 0, 20, 0, 42, [
      [0, skinD],
      [1, skin],
    ]);
    ctx.fill();
    ctx.beginPath();
    ctx.moveTo(-18, 36 + breathe);
    ctx.quadraticCurveTo(0, 50 + breathe, 18, 36 + breathe);
    ctx.lineWidth = 4;
    ctx.strokeStyle = mix(look.shirt, '#000', 0.25);
    ctx.stroke();
    // arms resting forward
    for (const sx of [-1, 1]) {
      ctx.beginPath();
      ctx.moveTo(sx * 44, 56);
      ctx.quadraticCurveTo(sx * 54, 84, sx * 30, 98);
      ctx.lineWidth = 16;
      ctx.lineCap = 'round';
      ctx.strokeStyle = mix(look.shirt, '#000', 0.15);
      ctx.stroke();
      ell(
        ctx,
        sx * 28,
        98,
        10,
        8,
        lin(ctx, 0, 90, 0, 106, [
          [0, skinL],
          [1, skinD],
        ]),
        'rgba(0,0,0,.3)',
        1.5,
      );
    }
    // back hair (long styles)
    if (style === 1 || style === 3) {
      ctx.beginPath();
      ctx.ellipse(0, -2, 42, 52, 0, Math.PI * 0.9, Math.PI * 2.1);
      ctx.fillStyle = mix(look.hair, '#000', 0.2);
      ctx.fill();
    }
    // ears
    for (const sx of [-1, 1])
      ell(
        ctx,
        sx * 35,
        -6,
        7,
        10,
        lin(ctx, 0, -16, 0, 4, [
          [0, skin],
          [1, skinD],
        ]),
        'rgba(0,0,0,.25)',
        1.2,
      );
    // head: slightly oval with soft shading
    ctx.beginPath();
    ctx.ellipse(0, -10, 35, 41, 0, 0, Math.PI * 2);
    ctx.fillStyle = rad(ctx, -10, -22, 52, [
      [0, skinL],
      [0.55, skin],
      [1, skinD],
    ]);
    ctx.fill();
    ctx.lineWidth = 1.5;
    ctx.strokeStyle = 'rgba(0,0,0,.25)';
    ctx.stroke();
    ell(ctx, 0, 24, 20, 6, 'rgba(0,0,0,.08)'); // jaw shadow
    // hair styles: 0 short, 1 long, 2 curly, 3 bun
    ctx.fillStyle = lin(ctx, 0, -56, 0, -10, [
      [0, mix(look.hair, '#fff', 0.15)],
      [1, look.hair],
    ]);
    if (style === 2) {
      for (let i = 0; i < 11; i++) {
        const a = Math.PI * (1.02 + i * 0.096);
        ell(ctx, Math.cos(a) * 34, -14 + Math.sin(a) * 38, 11, 11, look.hair);
      }
    } else {
      ctx.beginPath();
      ctx.ellipse(0, -18, 37, 36, 0, Math.PI * 1.02, Math.PI * 1.98);
      ctx.quadraticCurveTo(18, -30, 0, -34);
      ctx.quadraticCurveTo(-20, -30, -36, -20);
      ctx.fill();
      if (style === 3) ell(ctx, 0, -56, 15, 12, look.hair);
    }
    ctx.strokeStyle = 'rgba(255,255,255,.25)';
    ctx.lineWidth = 2; // hair shine
    ctx.beginPath();
    ctx.arc(-6, -22, 26, Math.PI * 1.2, Math.PI * 1.45);
    ctx.stroke();
    if (look.cap) {
      // straw sun hat with weave + band
      ctx.save();
      ctx.translate(0, -36);
      ell(
        ctx,
        0,
        0,
        60,
        13,
        lin(ctx, 0, -12, 0, 12, [
          [0, '#fbe7a8'],
          [1, '#d8b060'],
        ]),
        '#a8803a',
        1.5,
      );
      ctx.beginPath();
      ctx.ellipse(0, -6, 31, 25, 0, Math.PI, 0);
      ctx.fillStyle = lin(ctx, -30, 0, 30, 0, [
        [0, '#e8c878'],
        [0.4, '#fff0c0'],
        [1, '#c8a050'],
      ]);
      ctx.fill();
      ctx.strokeStyle = '#a8803a';
      ctx.stroke();
      ctx.strokeStyle = 'rgba(150,100,30,.35)';
      ctx.lineWidth = 1;
      for (let i = -24; i <= 24; i += 6) {
        ctx.beginPath();
        ctx.moveTo(i, -2);
        ctx.lineTo(i * 0.7, -28);
        ctx.stroke();
      }
      ctx.fillStyle = look.cap;
      ctx.fillRect(-31, -12, 62, 7);
      ctx.restore();
    }
    // face
    const eyeY = -6,
      look2 = Math.sin(t * 0.7 + h) * 1.5,
      blink = (t + (h % 7)) % 4 < 0.12;
    for (const sx of [-1, 1]) {
      const ex = sx * 13;
      if (mood === 'happy' || blink) {
        ctx.lineWidth = 2.5;
        ctx.strokeStyle = '#2a1408';
        ctx.beginPath();
        ctx.arc(ex, eyeY + (mood === 'happy' ? 3 : 0), 6, Math.PI * 1.15, Math.PI * 1.85);
        ctx.stroke();
      } else {
        ell(ctx, ex, eyeY, 7.5, 5.5, '#ffffff', 'rgba(0,0,0,.35)', 1);
        ell(ctx, ex + look2, eyeY + 0.5, 3.8, 4, eyeCol);
        ell(ctx, ex + look2, eyeY + 0.5, 1.8, 2, '#0a0604');
        ell(ctx, ex + look2 + 1.3, eyeY - 1, 1.1, 1.1, '#fff');
        ctx.beginPath();
        ctx.ellipse(ex, eyeY - 1, 8, 6, 0, Math.PI * 1.05, Math.PI * 1.95);
        ctx.lineWidth = 2;
        ctx.strokeStyle = '#2a1408';
        ctx.stroke(); // upper lid
      }
      // eyebrows react to mood
      const tilt = mood === 'angry' ? 0.35 : mood === 'worried' ? -0.3 : 0;
      ctx.save();
      ctx.translate(ex, eyeY - 12);
      ctx.rotate(sx * tilt);
      ctx.lineWidth = 3;
      ctx.lineCap = 'round';
      ctx.strokeStyle = mix(look.hair, '#000', 0.3);
      ctx.beginPath();
      ctx.moveTo(-7, 1);
      ctx.quadraticCurveTo(0, -2, 7, 1);
      ctx.stroke();
      ctx.restore();
    }
    ctx.beginPath();
    ctx.moveTo(0, -2);
    ctx.quadraticCurveTo(4, 8, -1, 10);
    ctx.lineWidth = 1.8;
    ctx.strokeStyle = 'rgba(80,30,10,.45)';
    ctx.stroke(); // nose
    for (const cx of [-21, 21]) ell(ctx, cx, 8, 7, 4, 'rgba(255,90,90,.18)');
    ctx.lineCap = 'round';
    if (mood === 'happy') {
      ctx.beginPath();
      ctx.moveTo(-11, 16);
      ctx.quadraticCurveTo(0, 30, 11, 16);
      ctx.closePath();
      ctx.fillStyle = '#8a1a1a';
      ctx.fill();
      ctx.fillStyle = '#fff';
      ctx.fillRect(-7, 16, 14, 3);
    } else {
      ctx.beginPath();
      const c = mood === 'ok' ? 20 : mood === 'worried' ? 16 : 13;
      ctx.moveTo(-9, 17);
      ctx.quadraticCurveTo(0, c + (mood === 'ok' ? 3 : 0), 9, 17);
      ctx.lineWidth = 3;
      ctx.strokeStyle = '#a84a4a';
      ctx.stroke();
    }
    if (mood === 'angry') {
      ctx.fillStyle = 'rgba(255,40,40,.15)';
      ctx.beginPath();
      ctx.ellipse(0, -10, 35, 41, 0, 0, 7);
      ctx.fill();
      if (Math.sin(t * 12) > 0) Art.text(ctx, '💢', 34, -44, 26, '#ff3b3b');
    }
    if (mood === 'worried' && Math.sin(t * 3) > 0.3) {
      ctx.beginPath();
      ctx.moveTo(30, -26);
      ctx.quadraticCurveTo(36, -16, 30, -12);
      ctx.quadraticCurveTo(24, -16, 30, -26);
      ctx.fillStyle = 'rgba(120,200,255,.8)';
      ctx.fill();
    } // sweat drop
    ctx.restore();
  };

  /* ---------------- beach ---------------- */
  const sandTex = {};
  const sand = (w, h) =>
    sandTex[h] ||
    (sandTex[h] = buffer(w, h, c => {
      c.fillStyle = lin(c, 0, 0, 0, h, [
        [0, '#f6dfa6'],
        [1, '#e8c47c'],
      ]);
      c.fillRect(0, 0, w, h);
      for (let i = 0; i < (w * h) / 18; i++) {
        c.fillStyle = `rgba(${rnd() < 0.5 ? '120,80,30' : '255,255,240'},${0.05 + rnd() * 0.12})`;
        c.fillRect(rnd() * w, rnd() * h, 1.5, 1.5);
      }
      for (let i = 0; i < 7; i++) {
        const x = rnd() * w,
          y = h * 0.3 + rnd() * h * 0.6;
        c.fillStyle = 'rgba(255,240,230,.9)';
        c.beginPath();
        c.ellipse(x, y, 4, 3, rnd(), 0, 7);
        c.fill();
        c.strokeStyle = 'rgba(200,140,120,.6)';
        c.lineWidth = 1;
        c.stroke();
      } // shells
      c.strokeStyle = 'rgba(160,110,50,.12)';
      c.lineWidth = 2; // wind ripples
      for (let y = 8; y < h; y += 9) {
        c.beginPath();
        for (let x = 0; x <= w; x += 12) c.lineTo(x, y + Math.sin(x * 0.04 + y) * 2);
        c.stroke();
      }
    }));
  Art.beach = function (ctx, t, bottom, fever) {
    const W = CONFIG.W,
      hz = bottom * 0.44,
      shore = bottom * 0.64;
    // sky with sun glow
    ctx.fillStyle = lin(
      ctx,
      0,
      0,
      0,
      hz,
      fever
        ? [
            [0, '#c84ad8'],
            [0.7, '#ff8ac8'],
            [1, '#ffd0b0'],
          ]
        : [
            [0, '#2a8ee8'],
            [0.65, '#8fd4ff'],
            [1, '#e8f6ff'],
          ],
    );
    ctx.fillRect(0, 0, W, hz);
    const sx = W * 0.78,
      sy = hz * 0.35;
    ctx.fillStyle = rad(ctx, sx, sy, 160, [
      [0, 'rgba(255,250,220,.9)'],
      [0.15, 'rgba(255,240,180,.55)'],
      [1, 'rgba(255,240,180,0)'],
    ]);
    ctx.fillRect(0, 0, W, hz);
    ell(ctx, sx, sy, 20, 20, '#fffbe8');
    // shaded clouds drifting
    for (const [cx, cy, s] of [
      [90, 0.3, 1],
      [420, 0.2, 0.75],
      [260, 0.42, 0.55],
      [700, 0.28, 0.9],
    ]) {
      const dx = ((cx + t * 5 * s) % (W + 200)) - 100,
        yy = hz * cy;
      for (const [ox, oy, r] of [
        [-34, 4, 20],
        [-12, -8, 26],
        [14, -12, 30],
        [40, 2, 20],
        [0, 6, 24],
      ])
        ell(
          ctx,
          dx + ox * s,
          yy + oy * s,
          r * s,
          r * s * 0.8,
          rad(ctx, dx + ox * s - 6, yy + oy * s - 8, r * s * 1.3, [
            [0, '#ffffff'],
            [1, '#d6e4f2'],
          ]),
        );
    }
    // distant island with haze
    ctx.fillStyle = 'rgba(70,140,120,.75)';
    ctx.beginPath();
    ctx.moveTo(W * 0.08, hz);
    ctx.quadraticCurveTo(W * 0.16, hz - 30, W * 0.26, hz - 12);
    ctx.quadraticCurveTo(W * 0.32, hz - 22, W * 0.4, hz);
    ctx.fill();
    ctx.fillStyle = 'rgba(90,150,170,.5)';
    ctx.beginPath();
    ctx.moveTo(W * 0.55, hz);
    ctx.quadraticCurveTo(W * 0.62, hz - 14, W * 0.7, hz);
    ctx.fill();
    // sailboat
    const bx = ((W * 0.5 + t * 4) % (W + 80)) - 40;
    ctx.fillStyle = '#fff';
    ctx.beginPath();
    ctx.moveTo(bx, hz - 2);
    ctx.lineTo(bx, hz - 26);
    ctx.lineTo(bx + 14, hz - 4);
    ctx.fill();
    ctx.fillStyle = '#3a4a6a';
    ctx.fillRect(bx - 8, hz - 3, 22, 3);
    // sea: deep to turquoise, sun glitter, swell lines
    ctx.fillStyle = lin(ctx, 0, hz, 0, shore, [
      [0, '#0a6aa8'],
      [0.5, '#1aa8c8'],
      [1, '#6ee0d8'],
    ]);
    ctx.fillRect(0, hz, W, shore - hz);
    for (let i = 0; i < 40; i++) {
      const gx = sx + Math.sin(i * 12.9) * (20 + i * 2.2),
        gy = hz + 4 + ((i * 7.3) % (shore - hz - 8)),
        a = 0.4 + 0.6 * Math.abs(Math.sin(t * 3 + i));
      ctx.fillStyle = `rgba(255,255,230,${a * 0.8})`;
      ctx.fillRect(gx, gy, 6 + (i % 3) * 3, 1.5);
    }
    ctx.strokeStyle = 'rgba(255,255,255,.35)';
    ctx.lineWidth = 1.5;
    for (let r = 0; r < 4; r++) {
      const yy = hz + 8 + (r * (shore - hz)) / 4;
      ctx.beginPath();
      for (let x = 0; x <= W; x += 16) ctx.lineTo(x, yy + Math.sin(x * 0.03 + t * 1.2 + r) * 2);
      ctx.stroke();
    }
    // sand with grain + wet band + rolling foam
    ctx.drawImage(sand(W, Math.ceil(bottom - shore + 2)), 0, shore);
    const surge = Math.sin(t * 0.9) * 6;
    ctx.fillStyle = 'rgba(150,110,60,.25)';
    ctx.fillRect(0, shore, W, 10 + surge);
    ctx.fillStyle = 'rgba(255,255,255,.85)';
    ctx.beginPath();
    ctx.moveTo(0, shore - 2);
    for (let x = 0; x <= W; x += 14) ctx.lineTo(x, shore + 3 + surge * 0.6 + Math.sin(x * 0.06 + t * 2) * 3);
    ctx.lineTo(W, shore - 2);
    ctx.fill();
    // umbrellas, towels and palms (with cast shadows) from the old scene
    const umb = (x, y, r, c) => {
      ell(ctx, x + 14, y + 30, r * 1.1, 6, 'rgba(90,60,20,.2)');
      Art.rr(ctx, x - 22, y + 20, 44, 14, 3);
      ctx.fillStyle = c;
      ctx.globalAlpha = 0.6;
      ctx.fill();
      ctx.globalAlpha = 1;
    };
    for (const [x, c] of [
      [110, '#ff5a4a'],
      [360, '#2fa8ff'],
      [620, '#ffd23f'],
      [860, '#3fbf4a'],
    ])
      umb(x, bottom * 0.6, 28, c);
    Art._umbrella(ctx, 110, bottom * 0.6, 30, '#ff5a4a', '#ffffff');
    Art._umbrella(ctx, 360, bottom * 0.58, 26, '#2fa8ff', '#ffffff');
    Art._umbrella(ctx, 620, bottom * 0.6, 28, '#ffd23f', '#ffffff');
    Art._umbrella(ctx, 860, bottom * 0.62, 24, '#3fbf4a', '#ffffff');
    Art._palm(ctx, 22, bottom * 0.98, bottom * 0.62, 30, t);
    Art._palm(ctx, W - 18, bottom * 0.98, bottom * 0.7, -36, t);
  };

  /* ---------------- plates: glazed ceramic ---------------- */
  Art.plate = function (ctx, x, y, highlight) {
    ell(ctx, x + 3, y + 6, 56, 16, 'rgba(0,0,0,.22)');
    ell(
      ctx,
      x,
      y,
      54,
      17,
      lin(ctx, 0, y - 17, 0, y + 17, [
        [0, '#ffffff'],
        [0.6, '#eef3f8'],
        [1, '#c6d2de'],
      ]),
      highlight || '#9aa8b6',
      highlight ? 4 : 1.5,
    );
    ell(
      ctx,
      x,
      y - 1,
      40,
      12,
      rad(ctx, x - 8, y - 4, 44, [
        [0, '#ffffff'],
        [1, '#dfe8f0'],
      ]),
    );
    ctx.beginPath();
    ctx.ellipse(x, y, 50, 15, 0, Math.PI * 1.1, Math.PI * 1.45);
    ctx.lineWidth = 2;
    ctx.strokeStyle = 'rgba(255,255,255,.9)';
    ctx.stroke();
    if (!highlight) {
      ctx.beginPath();
      ctx.ellipse(x, y, 52, 16, 0, Math.PI * 0.1, Math.PI * 0.9);
      ctx.lineWidth = 2;
      ctx.strokeStyle = '#2f7fd8';
      ctx.stroke();
    } // blue rim stripe
  };

  /* ---------------- counter: real planks ---------------- */
  const planks = {};
  const oldCounter = Art.counter;
  Art.counter = function (ctx, y, h) {
    oldCounter(ctx, y, h);
    const key = CONFIG.THEME + h;
    const tex =
      planks[key] ||
      (planks[key] = buffer(CONFIG.W, h, (c, w) => {
        for (let i = 0; i < 2600; i++) {
          c.fillStyle = `rgba(${rnd() < 0.5 ? '60,30,10' : '255,240,220'},${rnd() * 0.06})`;
          c.fillRect(rnd() * w, rnd() * h, 2 + rnd() * 30, 1);
        }
        c.strokeStyle = 'rgba(40,20,5,.25)';
        c.lineWidth = 1.5;
        for (let py = h / 4; py < h; py += h / 4) {
          c.beginPath();
          c.moveTo(0, py);
          c.lineTo(w, py);
          c.stroke();
        }
        for (let i = 0; i < 6; i++) {
          const kx = rnd() * w,
            ky = rnd() * h;
          c.beginPath();
          c.ellipse(kx, ky, 6, 3, 0, 0, 7);
          c.stroke();
        } // knots
      }));
    if (CONFIG.THEME !== 'stone' && CONFIG.THEME !== 'tile') ctx.drawImage(tex, 0, y);
  };

  /* ---------------- whole-scene lighting ---------------- */
  let vig = null;
  Art.lighting = function (ctx, fever) {
    const W = CONFIG.W,
      H = CONFIG.H;
    vig =
      vig ||
      buffer(W, H, c => {
        c.fillStyle = rad(c, W / 2, H * 0.45, W * 0.75, [
          [0, 'rgba(0,0,0,0)'],
          [0.65, 'rgba(0,0,0,0)'],
          [1, 'rgba(20,10,0,.38)'],
        ]);
        c.fillRect(0, 0, W, H);
      });
    ctx.drawImage(vig, 0, 0);
    ctx.fillStyle = lin(ctx, W, 0, 0, H, [
      [0, fever ? 'rgba(255,80,180,.10)' : 'rgba(255,220,140,.10)'],
      [1, 'rgba(255,255,255,0)'],
    ]);
    ctx.fillRect(0, 0, W, H); // warm sunlight from the top right
  };
})();
