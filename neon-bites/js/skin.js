/* =====================================================================
   SKIN – "sunny beach" look: glossy shaded food, steel kitchen, beach view.
   Loaded after art.js. Everything here is drawn in code; js/sprites.js puts the
   painted pictures on top and uses these drawings until a picture is ready.
   ===================================================================== */
(() => {
  const OUT = '#5a2e12'; // warm brown outline (softer than black)

  /* ---------- helpers ---------- */
  const lin = (ctx, x0, y0, x1, y1, stops) => {
    const g = ctx.createLinearGradient(x0, y0, x1, y1);
    stops.forEach(([o, c]) => g.addColorStop(o, c));
    return g;
  };
  const rad = (ctx, x, y, r, stops, fx = 0, fy = 0) => {
    const g = ctx.createRadialGradient(x + fx, y + fy, r * 0.05, x, y, r);
    stops.forEach(([o, c]) => g.addColorStop(o, c));
    return g;
  };
  const ell = (ctx, x, y, rx, ry, fill, stroke, lw = 2.5) => {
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
  const shine = (ctx, x, y, rx, ry, a = 0.55) => ell(ctx, x, y, rx, ry, `rgba(255,255,255,${a})`);
  Art.lin = lin;
  Art.rad = rad;

  /* ---------- glossy food ---------- */
  const food = {
    patty(ctx, o) {
      const c = o.cook ?? 1;
      const mid = o.burnt ? '#2a1a14' : Art.lerpColor('#f48a92', '#8a4521', c);
      const dark = o.burnt ? '#0d0806' : Art.lerpColor('#c85e68', '#4a200c', c);
      ell(ctx, 0, 4, 40, 25, dark);
      ell(
        ctx,
        0,
        0,
        40,
        24,
        rad(
          ctx,
          0,
          0,
          44,
          [
            [0, mid],
            [1, dark],
          ],
          -10,
          -10,
        ),
        OUT,
      );
      if (c > 0.5 && !o.burnt) {
        ctx.strokeStyle = 'rgba(40,15,5,.75)';
        ctx.lineWidth = 4;
        ctx.lineCap = 'round';
        for (const dx of [-16, 0, 16]) {
          ctx.beginPath();
          ctx.moveTo(dx - 7, -12);
          ctx.lineTo(dx + 7, 12);
          ctx.stroke();
        }
      }
      shine(ctx, -14, -10, 12, 5, o.burnt ? 0.1 : 0.35);
    },
    bun(ctx) {
      ell(
        ctx,
        0,
        12,
        42,
        14,
        lin(ctx, 0, 0, 0, 26, [
          [0, '#ffd08a'],
          [1, '#d98a3a'],
        ]),
        OUT,
      );
      shine(ctx, -14, 7, 14, 4, 0.4);
    },
    burger(ctx, o) {
      // o.tops: undefined = classic burger with everything; an array = only those toppings (Hard mode)
      const full = o.patty !== false,
        tops = o.tops || ['cheese', 'lettuce', 'tomato'];
      ell(
        ctx,
        0,
        24,
        43,
        13,
        lin(ctx, 0, 12, 0, 38, [
          [0, '#ffcf8a'],
          [1, '#c9792e'],
        ]),
        OUT,
      ); // bottom bun
      if (full)
        ell(
          ctx,
          0,
          13,
          45,
          12,
          rad(
            ctx,
            0,
            13,
            46,
            [
              [0, '#8f4a22'],
              [1, '#4a1f0a'],
            ],
            -8,
            -4,
          ),
          OUT,
        ); // patty
      if (tops.includes('cheese')) {
        ctx.fillStyle = lin(ctx, 0, 0, 0, 20, [
          [0, '#ffe066'],
          [1, '#ffb300'],
        ]);
        ctx.beginPath();
        ctx.moveTo(-40, 4);
        ctx.lineTo(40, 4);
        ctx.lineTo(30, 18);
        ctx.lineTo(16, 8);
        ctx.lineTo(2, 20);
        ctx.lineTo(-12, 8);
        ctx.lineTo(-28, 17);
        ctx.closePath();
        ctx.fill();
      }
      if (tops.includes('tomato'))
        for (const dx of [-20, 18])
          ell(
            ctx,
            dx,
            0,
            17,
            6,
            lin(ctx, 0, -6, 0, 6, [
              [0, '#ff6b5a'],
              [1, '#d42a1c'],
            ]),
            OUT,
            1.5,
          );
      if (tops.includes('lettuce')) {
        ctx.fillStyle = '#4ccf3a';
        ctx.beginPath();
        for (let i = 0; i <= 12; i++) {
          const x = -46 + i * 7.66,
            y = -5 + (i % 2 ? 5 : 0);
          i ? ctx.lineTo(x, y) : ctx.moveTo(x, y);
        }
        ctx.lineTo(40, 2);
        ctx.lineTo(-40, 2);
        ctx.closePath();
        ctx.fill();
      }
      if (!full) {
        shine(ctx, -14, 20, 14, 4, 0.4);
        return;
      }
      ctx.beginPath();
      ctx.ellipse(0, -6, 44, 32, 0, Math.PI, 0);
      ctx.closePath(); // top bun
      ctx.fillStyle = rad(ctx, -10, -24, 56, [
        [0, '#ffc36b'],
        [0.6, '#e8902f'],
        [1, '#b8601a'],
      ]);
      ctx.fill();
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = OUT;
      ctx.stroke();
      ctx.fillStyle = '#fff4d6';
      for (const [sx, sy] of [
        [-20, -20],
        [-4, -30],
        [14, -22],
        [-8, -14],
        [26, -12],
        [4, -18],
      ]) {
        ctx.beginPath();
        ctx.ellipse(sx, sy, 3.2, 1.8, 0.5, 0, 7);
        ctx.fill();
      }
      shine(ctx, -18, -26, 13, 6, 0.55);
    },
    fries(ctx, o) {
      const c = o.cook ?? 1;
      const top = o.burnt ? '#3a2416' : Art.lerpColor('#fff5c4', '#ffd23a', c);
      const bot = o.burnt ? '#1c120a' : Art.lerpColor('#f2df9a', '#e8960c', c);
      for (let i = 0; i < 8; i++) {
        ctx.save();
        ctx.translate(-26 + i * 7.5, -6 - (i % 3) * 4);
        ctx.rotate((i - 3.5) * 0.07);
        ctx.fillStyle = lin(ctx, 0, -28, 0, 8, [
          [0, top],
          [1, bot],
        ]);
        ctx.fillRect(-4, -28, 8, 36);
        ctx.strokeStyle = 'rgba(120,60,0,.5)';
        ctx.lineWidth = 1.5;
        ctx.strokeRect(-4, -28, 8, 36);
        ctx.restore();
      }
      if (o.basket) return;
      ctx.beginPath();
      ctx.moveTo(-33, -4);
      ctx.lineTo(33, -4);
      ctx.lineTo(25, 36);
      ctx.lineTo(-25, 36);
      ctx.closePath();
      ctx.save();
      ctx.clip();
      for (let i = -4; i < 5; i++) {
        ctx.fillStyle = i % 2 ? '#ffffff' : '#e8262a';
        ctx.fillRect(i * 9, -10, 9, 50);
      }
      ctx.fillStyle = lin(ctx, -33, 0, 33, 0, [
        [0, 'rgba(0,0,0,.18)'],
        [0.4, 'rgba(255,255,255,.2)'],
        [1, 'rgba(0,0,0,.25)'],
      ]);
      ctx.fillRect(-40, -10, 80, 50);
      ctx.restore();
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = '#7a1010';
      ctx.stroke();
      if (o.crispy) Art.text(ctx, '✦', 28, -34, 20, '#ffd23f', 'center', 8);
    },
    soda(ctx, o) {
      const fill = o.fill ?? 1;
      ctx.beginPath();
      ctx.moveTo(-24, -30);
      ctx.lineTo(24, -30);
      ctx.lineTo(18, 34);
      ctx.lineTo(-18, 34);
      ctx.closePath();
      ctx.save();
      ctx.clip();
      ctx.fillStyle = 'rgba(220,240,255,.5)';
      ctx.fillRect(-30, -32, 60, 70);
      const fl = CONFIG.FLAVORS[o.flavor || 'cola'];
      ctx.fillStyle = lin(ctx, 0, -30, 0, 34, [
        [0, fl.color],
        [1, fl.dark],
      ]);
      ctx.fillRect(-30, 34 - 62 * fill, 60, 62 * fill);
      if (fill > 0.2) ell(ctx, 0, 34 - 62 * fill + 2, 26, 3, 'rgba(255,230,200,.7)');
      ctx.fillStyle = lin(ctx, -24, 0, 24, 0, [
        [0, '#d81e1e'],
        [0.35, '#ff5a4a'],
        [1, '#a00c0c'],
      ]); // red sleeve
      ctx.fillRect(-30, 4, 60, 20);
      ctx.restore();
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = '#6a1a10';
      ctx.stroke();
      ctx.fillStyle = 'rgba(255,255,255,.55)';
      ctx.fillRect(-17, -24, 5, 50);
      if (fill >= 1) {
        Art.rr(ctx, -27, -37, 54, 9, 4);
        ctx.fillStyle = lin(ctx, 0, -37, 0, -28, [
          [0, '#ffffff'],
          [1, '#c9d6e0'],
        ]);
        ctx.fill();
        ctx.stroke();
        ctx.strokeStyle = '#ff4f9a';
        ctx.lineWidth = 5;
        ctx.lineCap = 'round';
        ctx.beginPath();
        ctx.moveTo(6, -37);
        ctx.lineTo(14, -58);
        ctx.stroke();
      }
    },
    ramen(ctx, o = {}) {
      ctx.strokeStyle = '#c98a4a';
      ctx.lineWidth = 5;
      ctx.lineCap = 'round';
      ctx.beginPath();
      ctx.moveTo(10, -10);
      ctx.lineTo(46, -48);
      ctx.moveTo(20, -6);
      ctx.lineTo(54, -40);
      ctx.stroke();
      ell(
        ctx,
        0,
        -4,
        44,
        14,
        rad(
          ctx,
          0,
          -4,
          46,
          [
            [0, '#ffb35a'],
            [1, '#d9731a'],
          ],
          -10,
          -4,
        ),
        OUT,
      );
      Art.noodles(ctx, -6, -4, 26, false);
      const tops = o.tops || ['egg', 'nori'];
      const at = { egg: [16, -8], nori: [-30, -14], pork: [0, -12] };
      for (const tp of ['nori', 'pork', 'egg']) if (tops.includes(tp)) Art.topping(ctx, tp, at[tp][0], at[tp][1], 0.75);
      ell(ctx, -16, -10, 7, 4, '#ff8fb1', OUT, 1); // narutomaki
      ctx.beginPath();
      ctx.moveTo(-45, -4);
      ctx.lineTo(45, -4);
      ctx.quadraticCurveTo(42, 36, 0, 36);
      ctx.quadraticCurveTo(-42, 36, -45, -4);
      ctx.fillStyle = lin(ctx, -45, 0, 45, 0, [
        [0, '#a8101a'],
        [0.35, '#ff4a4a'],
        [1, '#8a0a12'],
      ]);
      ctx.fill();
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = '#5a0a0a';
      ctx.stroke();
      ctx.strokeStyle = '#fff';
      ctx.lineWidth = 2.5;
      ctx.beginPath();
      ctx.moveTo(-34, 12);
      ctx.lineTo(34, 12);
      ctx.stroke();
      shine(ctx, -26, 6, 8, 4, 0.5);
    },
  };

  /* ---------- food for the other shops ---------- */
  Object.assign(food, {
    pizza(ctx, o) {
      const c = o.cook ?? 1;
      ell(ctx, 0, 0, 42, 30, o.burnt ? '#3a2214' : Art.lerpColor('#f6e2b0', '#d98a3a', c), OUT); // crust
      ell(ctx, 0, -1, 35, 24, o.burnt ? '#5a2010' : '#e8402a'); // sauce
      ell(
        ctx,
        0,
        -2,
        31,
        21,
        o.burnt
          ? '#6a4a20'
          : rad(
              ctx,
              0,
              -2,
              32,
              [
                [0, '#fff2a0'],
                [1, Art.lerpColor('#fff6d0', '#ffc94a', c)],
              ],
              -6,
              -4,
            ),
      );
      const tops = o.tops || ['pepperoni'];
      const spots = {
        pepperoni: [
          [-14, -8],
          [10, -10],
          [-2, 6],
          [18, 6],
        ],
        mushroom: [
          [-20, 4],
          [4, -14],
          [20, -4],
        ],
        olive: [
          [-6, -4],
          [12, 10],
          [-14, 12],
          [22, -12],
        ],
      };
      if (!o.burnt) for (const tp of tops) for (const [px, py] of spots[tp] || []) Art.topping(ctx, tp, px, py, 0.5);
      ctx.fillStyle = '#3a9a3a';
      for (const [px, py] of [
        [-6, 12],
        [14, -16],
      ])
        ctx.fillRect(px, py, 4, 3);
      shine(ctx, -18, -14, 10, 4, 0.4);
    },
    taco(ctx, o) {
      const c = o.cook ?? 1;
      ctx.beginPath();
      ctx.arc(0, 14, 40, Math.PI, 0);
      ctx.fillStyle = '#5ac83a';
      ctx.fill(); // lettuce peeking out
      ctx.beginPath();
      ctx.arc(0, 18, 34, Math.PI * 1.05, Math.PI * 1.95);
      ctx.fillStyle = o.burnt ? '#3a1a10' : Art.lerpColor('#c86a6a', '#7a3a1a', c);
      ctx.lineTo(0, 18);
      ctx.fill();
      ell(ctx, 0, -8, 24, 8, '#7a3a1a'); // filling
      const tops = o.tops || ['salsa', 'guac'];
      tops.forEach((tp, k) => Art.topping(ctx, tp, -14 + k * 14, -12 - (k % 2) * 4, 0.6));
      ctx.beginPath();
      ctx.arc(0, 18, 42, Math.PI, 0);
      ctx.arc(0, 18, 30, 0, Math.PI, true);
      ctx.closePath();
      ctx.fillStyle = o.burnt
        ? '#2a1a10'
        : lin(ctx, 0, -24, 0, 18, [
            [0, Art.lerpColor('#fff0b0', '#ffd25a', c)],
            [1, Art.lerpColor('#f0d080', '#d8962a', c)],
          ]);
      ctx.fill();
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = OUT;
      ctx.stroke();
      shine(ctx, -24, -6, 4, 9, 0.45);
    },
    hotdog(ctx, o) {
      const c = o.cook ?? 1,
        tops = o.tops || ['ketchup', 'mustard'];
      ell(
        ctx,
        0,
        8,
        44,
        16,
        lin(ctx, 0, -8, 0, 24, [
          [0, '#ffd08a'],
          [1, '#c9792e'],
        ]),
        OUT,
      ); // bun
      Art.rr(ctx, -42, -8, 84, 18, 9);
      ctx.fillStyle = o.burnt
        ? '#2a1208'
        : lin(ctx, 0, -8, 0, 10, [
            [0, Art.lerpColor('#f4a0a0', '#d8603a', c)],
            [1, Art.lerpColor('#d88080', '#8a2a12', c)],
          ]);
      ctx.fill();
      ctx.lineWidth = 2;
      ctx.strokeStyle = OUT;
      ctx.stroke();
      ell(ctx, -16, -4, 14, 3, 'rgba(255,255,255,.35)');
      if (!o.burnt) {
        ctx.lineCap = 'round';
        ctx.lineWidth = 4;
        if (tops.includes('ketchup')) {
          ctx.strokeStyle = '#d8201a';
          ctx.beginPath();
          for (let i = 0; i <= 8; i++) ctx.lineTo(-34 + i * 8.5, -2 + (i % 2 ? -4 : 2));
          ctx.stroke();
        }
        if (tops.includes('mustard')) {
          ctx.strokeStyle = '#ffd21a';
          ctx.beginPath();
          for (let i = 0; i <= 8; i++) ctx.lineTo(-34 + i * 8.5, 2 + (i % 2 ? 2 : -4));
          ctx.stroke();
        }
        if (tops.includes('onion')) for (let i = 0; i < 6; i++) ell(ctx, -26 + i * 10, -8, 3.5, 2.5, '#fff4e8', '#c8a8d8', 1);
      }
    },
    donut(ctx, o) {
      const c = o.cook ?? 1,
        tops = o.tops || ['pinkglaze', 'sprinkles'];
      ell(
        ctx,
        0,
        0,
        40,
        30,
        o.burnt
          ? '#2a1608'
          : rad(ctx, -8, -8, 44, [
              [0, Art.lerpColor('#fff0c8', '#f0b060', c)],
              [1, Art.lerpColor('#e8c890', '#b8681a', c)],
            ]),
        OUT,
      );
      if (!o.burnt) {
        const glaze = tops.includes('chocolate') ? '#6a3a1a' : tops.includes('pinkglaze') ? '#ff8ac8' : null;
        if (glaze) {
          ctx.beginPath();
          for (let i = 0; i <= 16; i++) {
            const a = (i / 16) * Math.PI * 2,
              rr = 32 + (i % 2 ? 3 : -1);
            ctx.lineTo(Math.cos(a) * rr, Math.sin(a) * rr * 0.72 - 2);
          }
          ctx.fillStyle = glaze;
          ctx.fill();
        }
        if (tops.includes('chocolate') && tops.includes('pinkglaze')) {
          ctx.strokeStyle = '#ff8ac8';
          ctx.lineWidth = 3;
          ctx.beginPath();
          ctx.moveTo(-26, -10);
          ctx.lineTo(-10, 6);
          ctx.moveTo(4, -16);
          ctx.lineTo(24, 4);
          ctx.stroke();
        }
        if (tops.includes('sprinkles')) {
          const cols = ['#ff3b6b', '#22c4ff', '#ffe14d', '#39d97a', '#ffffff'];
          for (let i = 0; i < 16; i++) {
            const a = i * 2.4,
              rr = 18 + (i % 3) * 5;
            ctx.save();
            ctx.translate(Math.cos(a) * rr, Math.sin(a) * rr * 0.7 - 2);
            ctx.rotate(a);
            ctx.fillStyle = cols[i % 5];
            ctx.fillRect(-3, -1, 6, 2.5);
            ctx.restore();
          }
        }
        shine(ctx, -18, -14, 9, 4, 0.5);
      }
      ell(ctx, 0, -1, 11, 8, '#00000000', OUT, 2);
      ell(ctx, 0, -1, 10, 7, 'rgba(90,46,18,.55)'); // hole
    },
    sushi(ctx, o) {
      const tops = o.tops || ['salmon', 'avocado'];
      ell(ctx, 0, 14, 46, 14, '#3a2414'); // wooden board
      for (const dx of [-24, 0, 24]) {
        ell(ctx, dx, 6, 13, 6, '#1f3a2a');
        Art.rr(ctx, dx - 13, -10, 26, 16, 4);
        ctx.fillStyle = '#1f3a2a';
        ctx.fill();
        ell(ctx, dx, -10, 13, 6, '#fbfbf4', '#1f3a2a', 2);
        if (tops.includes('salmon')) ell(ctx, dx - 3, -10, 5, 3, '#ff8a5a');
        if (tops.includes('avocado')) ell(ctx, dx + 4, -9, 3.5, 2.5, '#8ac83a');
        if (tops.includes('roe')) for (let k = 0; k < 4; k++) Art.circle(ctx, dx - 4 + k * 3, -12 + (k % 2) * 2, 1.8, '#ff5a1a');
      }
    },
  });

  Art.food = function (ctx, id, x, y, s = 1, opts = {}) {
    if (!food[id]) return;
    ctx.save();
    ctx.translate(x, y);
    ctx.scale(s, s);
    ctx.lineJoin = 'round';
    food[id](ctx, opts);
    ctx.restore();
  };

  /* Small topping pieces for the topping bins. */
  Art.topping = function (ctx, id, x, y, s = 1) {
    ctx.save();
    ctx.translate(x, y);
    ctx.scale(s, s);
    if (id === 'cheese') {
      ctx.fillStyle = lin(ctx, 0, -12, 0, 12, [
        [0, '#ffe066'],
        [1, '#ffb300'],
      ]);
      ctx.fillRect(-12, -12, 24, 24);
      ctx.strokeStyle = '#c98a00';
      ctx.lineWidth = 2;
      ctx.strokeRect(-12, -12, 24, 24);
      ell(ctx, -4, -3, 3, 3, '#f2a900');
      ell(ctx, 5, 5, 2.5, 2.5, '#f2a900');
    }
    if (id === 'lettuce') {
      ctx.fillStyle = '#4ccf3a';
      ctx.beginPath();
      for (let i = 0; i <= 10; i++) {
        const a = (i / 10) * Math.PI * 2,
          r = 13 + (i % 2 ? 3 : 0);
        ctx.lineTo(Math.cos(a) * r, Math.sin(a) * r * 0.7);
      }
      ctx.fill();
      ctx.strokeStyle = '#2a8a1a';
      ctx.lineWidth = 1.5;
      ctx.stroke();
    }
    if (id === 'pepperoni') {
      ell(
        ctx,
        0,
        0,
        13,
        13,
        rad(ctx, -3, -3, 14, [
          [0, '#e8443a'],
          [1, '#a01818'],
        ]),
        '#6a0a0a',
        2,
      );
      ell(ctx, -4, -3, 2.5, 2, '#ffb0a0');
      ell(ctx, 5, 4, 2, 2, '#ffb0a0');
    }
    if (id === 'mushroom') {
      ctx.beginPath();
      ctx.arc(0, 0, 13, Math.PI, 0);
      ctx.closePath();
      ctx.fillStyle = '#c8a07a';
      ctx.fill();
      ctx.strokeStyle = '#6a4a2a';
      ctx.lineWidth = 2;
      ctx.stroke();
      ctx.fillStyle = '#f0e0c8';
      ctx.fillRect(-4, 0, 8, 11);
      ctx.strokeRect(-4, 0, 8, 11);
    }
    if (id === 'olive') {
      ell(ctx, 0, 0, 12, 10, '#2a2a2a', '#000', 2);
      ell(ctx, 0, 0, 4, 3.5, '#c8402a');
      ell(ctx, -5, -4, 3, 2, 'rgba(255,255,255,.5)');
    }
    if (id === 'salsa') {
      ell(ctx, 0, 0, 13, 11, '#e0301a', '#8a1a0a', 2);
      for (const [a, b] of [
        [-5, -3],
        [4, 2],
        [-1, 5],
      ])
        ell(ctx, a, b, 2.5, 2, '#ffe0a0');
      ctx.fillStyle = '#3a9a3a';
      ctx.fillRect(3, -6, 4, 3);
    }
    if (id === 'guac') {
      ell(
        ctx,
        0,
        0,
        13,
        11,
        rad(ctx, -3, -3, 14, [
          [0, '#b8f070'],
          [1, '#5aa02a'],
        ]),
        '#2a6a1a',
        2,
      );
      ell(ctx, 3, 2, 2, 2, '#2a6a1a');
    }
    if (id === 'sourcream') {
      ctx.beginPath();
      ctx.moveTo(-13, 8);
      ctx.quadraticCurveTo(-12, -6, 0, -13);
      ctx.quadraticCurveTo(12, -6, 13, 8);
      ctx.closePath();
      ctx.fillStyle = '#ffffff';
      ctx.fill();
      ctx.strokeStyle = '#9aa8b6';
      ctx.lineWidth = 2;
      ctx.stroke();
    }
    if (id === 'egg') {
      ell(ctx, 0, 0, 13, 11, '#fffaf0', '#8a7a60', 2);
      ell(
        ctx,
        0,
        0,
        6.5,
        6,
        rad(ctx, 0, 0, 7, [
          [0, '#ffd23a'],
          [1, '#ff8a00'],
        ]),
      );
    }
    if (id === 'nori') {
      ctx.fillStyle = '#1f3a2a';
      ctx.fillRect(-9, -13, 18, 26);
      ctx.strokeStyle = '#0a1a10';
      ctx.lineWidth = 2;
      ctx.strokeRect(-9, -13, 18, 26);
      ctx.strokeStyle = '#3a6a4a';
      ctx.beginPath();
      ctx.moveTo(-5, -8);
      ctx.lineTo(-5, 8);
      ctx.stroke();
    }
    if (id === 'pork') {
      ell(ctx, 0, 0, 13, 11, '#f2c8a0', '#8a4a2a', 2);
      ell(ctx, 0, 0, 8, 6.5, '#e8a080');
      ell(ctx, 0, 0, 3.5, 3, '#f8e0d0');
    }
    if (id === 'ketchup' || id === 'mustard') {
      const col = id === 'ketchup' ? '#d8201a' : '#ffd21a';
      Art.rr(ctx, -8, -12, 16, 24, 5);
      ctx.fillStyle = col;
      ctx.fill();
      ctx.lineWidth = 2;
      ctx.strokeStyle = 'rgba(0,0,0,.4)';
      ctx.stroke();
      ctx.fillStyle = '#fff';
      ctx.fillRect(-3, -18, 6, 7);
    }
    if (id === 'onion') {
      ell(ctx, 0, 0, 12, 10, '#fff4e8', '#a888c8', 2);
      ell(ctx, 0, 0, 7, 6, null, '#a888c8', 1.5);
      ell(ctx, 0, 0, 3, 2.5, null, '#a888c8', 1.2);
    }
    if (id === 'chocolate') {
      Art.rr(ctx, -11, -9, 22, 18, 3);
      ctx.fillStyle = '#6a3a1a';
      ctx.fill();
      ctx.strokeStyle = '#3a1a08';
      ctx.lineWidth = 2;
      ctx.stroke();
      ctx.beginPath();
      ctx.moveTo(0, -9);
      ctx.lineTo(0, 9);
      ctx.moveTo(-11, 0);
      ctx.lineTo(11, 0);
      ctx.stroke();
    }
    if (id === 'pinkglaze') {
      ell(ctx, 0, 2, 13, 9, '#ff8ac8', '#c8408a', 2);
      ell(ctx, -4, -1, 4, 2, 'rgba(255,255,255,.6)');
    }
    if (id === 'sprinkles') {
      const cols = ['#ff3b6b', '#22c4ff', '#ffe14d', '#39d97a'];
      for (let i = 0; i < 8; i++) {
        ctx.save();
        ctx.translate(-8 + (i % 4) * 5.5, -4 + Math.floor(i / 4) * 8);
        ctx.rotate(i);
        ctx.fillStyle = cols[i % 4];
        ctx.fillRect(-4, -1.5, 8, 3);
        ctx.restore();
      }
    }
    if (id === 'salmon') {
      ell(ctx, 0, 0, 13, 8, '#ff8a5a', '#c8502a', 2);
      ctx.strokeStyle = '#ffd0b0';
      ctx.lineWidth = 1.5;
      for (const k of [-5, 0, 5]) {
        ctx.beginPath();
        ctx.moveTo(k - 2, -6);
        ctx.lineTo(k + 2, 6);
        ctx.stroke();
      }
    }
    if (id === 'avocado') {
      ell(ctx, 0, 0, 10, 13, '#c8e87a', '#3a6a1a', 2);
      ell(ctx, 0, 3, 5, 5, '#8a5a2a');
    }
    if (id === 'roe') {
      for (let i = 0; i < 7; i++) Art.circle(ctx, -7 + (i % 4) * 4.5, -3 + Math.floor(i / 4) * 6, 3, '#ff5a1a', '#b8300a', 1);
    }
    if (id === 'tomato') {
      ell(
        ctx,
        0,
        0,
        13,
        13,
        rad(ctx, 0, 0, 14, [
          [0, '#ff7a6a'],
          [1, '#d42a1c'],
        ]),
        '#8a1a10',
        2,
      );
      ell(ctx, -4, 0, 3, 4, '#ffd0c0');
      ell(ctx, 4, 0, 3, 4, '#ffd0c0');
    }
    ctx.restore();
  };

  Art.noodles = function (ctx, x, y, r, soggy) {
    ctx.save();
    ctx.lineWidth = 3.2;
    ctx.lineCap = 'round';
    for (let k = 0; k < 4; k++) {
      ctx.strokeStyle = soggy ? '#d9cfa0' : k % 2 ? '#ffe07a' : '#ffd04a';
      ctx.beginPath();
      for (let i = 0; i <= 12; i++) {
        const px = x - r + (2 * r * i) / 12,
          py = y - 7 + k * 5 + Math.sin(i * 1.4 + k) * 4;
        i ? ctx.lineTo(px, py) : ctx.moveTo(px, py);
      }
      ctx.stroke();
    }
    ctx.restore();
  };

  /* ---------- scenery ---------- */
  const palm = (ctx, x, y, h, lean, t) => {
    ctx.save();
    ctx.translate(x, y);
    ctx.strokeStyle = '#9a6a3a';
    ctx.lineWidth = 9;
    ctx.lineCap = 'round';
    ctx.beginPath();
    ctx.moveTo(0, 0);
    ctx.quadraticCurveTo(lean * 0.4, -h * 0.6, lean, -h);
    ctx.stroke();
    ctx.translate(lean, -h);
    const sway = Math.sin(t * 0.8 + x) * 0.05;
    for (let i = 0; i < 7; i++) {
      const a = -Math.PI / 2 + (i - 3) * 0.5 + sway;
      ctx.save();
      ctx.rotate(a + Math.PI / 2);
      ctx.fillStyle = i % 2 ? '#2f9a3a' : '#3fbf4a';
      ctx.beginPath();
      ctx.moveTo(0, 0);
      ctx.quadraticCurveTo(22, -24, 6, -58);
      ctx.quadraticCurveTo(-10, -26, 0, 0);
      ctx.fill();
      ctx.restore();
    }
    ctx.restore();
  };
  const umbrella = (ctx, x, y, r, c1, c2) => {
    ctx.strokeStyle = '#ddd';
    ctx.lineWidth = 3;
    ctx.beginPath();
    ctx.moveTo(x, y);
    ctx.lineTo(x, y + r * 1.4);
    ctx.stroke();
    for (let i = 0; i < 6; i++) {
      ctx.beginPath();
      ctx.moveTo(x, y);
      ctx.arc(x, y + r * 0.35, r, Math.PI + (i * Math.PI) / 6, Math.PI + ((i + 1) * Math.PI) / 6);
      ctx.closePath();
      ctx.fillStyle = i % 2 ? c1 : c2;
      ctx.fill();
    }
  };
  Art._umbrella = umbrella;
  Art._palm = palm;

  /* The next three are stand-ins for the Android and PC versions, until a picture is ready. On the web, realism.js replaces them. */
  /* ---------- customers (beach-goers) ---------- */
  Art.person = function (ctx, x, y, look, mood, t) {
    ctx.save();
    ctx.translate(x, y);
    ell(ctx, 0, 94, 46, 10, 'rgba(0,0,0,.18)');
    Art.rr(ctx, -42, 26, 84, 72, 28); // body / t-shirt
    ctx.fillStyle = lin(ctx, -42, 0, 42, 0, [
      [0, look.shirt],
      [0.4, Art.lerpColor(look.shirt, '#ffffff', 0.3)],
      [1, Art.lerpColor(look.shirt, '#000000', 0.25)],
    ]);
    ctx.fill();
    ctx.lineWidth = 2.5;
    ctx.strokeStyle = OUT;
    ctx.stroke();
    ctx.beginPath();
    ctx.arc(0, -10, 40, 0, Math.PI * 2); // head
    ctx.fillStyle = rad(
      ctx,
      0,
      -10,
      44,
      [
        [0, Art.lerpColor(look.skin, '#ffffff', 0.25)],
        [1, Art.lerpColor(look.skin, '#000000', 0.18)],
      ],
      -12,
      -14,
    );
    ctx.fill();
    ctx.stroke();
    ctx.fillStyle = look.hair;
    ctx.beginPath();
    ctx.arc(0, -14, 41, Math.PI * 1.05, Math.PI * 1.95);
    ctx.closePath();
    ctx.fill();
    ctx.stroke();
    shine(ctx, -12, -36, 12, 5, 0.25);
    if (look.cap) {
      // sun hat
      ell(
        ctx,
        0,
        -40,
        56,
        12,
        lin(ctx, 0, -52, 0, -28, [
          [0, '#fff3c4'],
          [1, '#e6c070'],
        ]),
        OUT,
      );
      ctx.beginPath();
      ctx.ellipse(0, -44, 30, 24, 0, Math.PI, 0);
      ctx.fillStyle = '#ffe8a0';
      ctx.fill();
      ctx.stroke();
      ctx.fillStyle = look.cap;
      ctx.fillRect(-30, -50, 60, 7);
    }
    const eyeY = -6;
    if (mood === 'happy') {
      ctx.lineWidth = 3.5;
      ctx.strokeStyle = '#2a1408';
      for (const ex of [-14, 14]) {
        ctx.beginPath();
        ctx.arc(ex, eyeY + 3, 6, Math.PI * 1.1, Math.PI * 1.9);
        ctx.stroke();
      }
    } else {
      for (const ex of [-14, 14]) {
        ell(ctx, ex, eyeY, 5.5, 6.5, '#2a1408');
        ell(ctx, ex + 1.5, eyeY - 2, 1.8, 1.8, '#fff');
      }
      if (mood === 'angry') {
        ctx.lineWidth = 3.5;
        ctx.strokeStyle = '#2a1408';
        ctx.beginPath();
        ctx.moveTo(-22, -20);
        ctx.lineTo(-8, -14);
        ctx.moveTo(22, -20);
        ctx.lineTo(8, -14);
        ctx.stroke();
      }
    }
    for (const cx of [-26, 26]) ell(ctx, cx, 6, 7, 4, 'rgba(255,110,110,.35)');
    ctx.lineWidth = 3.5;
    ctx.strokeStyle = '#2a1408';
    ctx.beginPath();
    if (mood === 'happy') {
      ctx.arc(0, 8, 11, 0.15 * Math.PI, 0.85 * Math.PI);
      ctx.fillStyle = '#c0392b';
      ctx.fill();
    } else if (mood === 'ok') ctx.arc(0, 6, 8, 0.25 * Math.PI, 0.75 * Math.PI);
    else ctx.arc(0, 22, 9, 1.2 * Math.PI, 1.8 * Math.PI);
    ctx.stroke();
    if (mood === 'angry' && Math.sin(t * 12) > 0) Art.text(ctx, '💢', 34, -44, 26, '#ff3b3b');
    ctx.restore();
  };

  /* Beach view behind the customers: fills y 0..bottom. */
  Art.beach = function (ctx, t, bottom, fever) {
    const W = CONFIG.W;
    ctx.fillStyle = lin(ctx, 0, 0, 0, bottom * 0.45, [
      [0, fever ? '#ff8ac8' : '#3fb6ff'],
      [1, fever ? '#ffd0e8' : '#bfeaff'],
    ]);
    ctx.fillRect(0, 0, W, bottom * 0.45);
    for (const [cx, cy, s] of [
      [90, 120, 1],
      [400, 90, 0.8],
      [260, 150, 0.6],
    ]) {
      // clouds
      const dx = ((cx + t * 6 * s) % (W + 160)) - 80;
      for (const [ox, oy, r] of [
        [-30, 0, 22],
        [0, -12, 28],
        [30, 0, 22],
      ])
        ell(ctx, dx + ox * s, cy + oy * s, r * s, r * s * 0.85, 'rgba(255,255,255,.95)');
    }
    // distant green hills + sea
    ctx.fillStyle = '#5fbf6a';
    ctx.beginPath();
    ctx.moveTo(0, bottom * 0.45);
    for (let x = 0; x <= W; x += 30) ctx.lineTo(x, bottom * 0.45 - 18 - Math.sin(x * 0.012) * 18);
    ctx.lineTo(W, bottom * 0.45);
    ctx.fill();
    ctx.fillStyle = lin(ctx, 0, bottom * 0.45, 0, bottom * 0.62, [
      [0, '#18b4d8'],
      [1, '#7fe3e8'],
    ]);
    ctx.fillRect(0, bottom * 0.45, W, bottom * 0.17);
    ctx.strokeStyle = 'rgba(255,255,255,.7)';
    ctx.lineWidth = 2;
    for (let i = 0; i < 9; i++) {
      const sx = (i * 67 + t * 12) % W,
        sy = bottom * 0.48 + (i % 3) * 12;
      ctx.beginPath();
      ctx.moveTo(sx, sy);
      ctx.lineTo(sx + 18, sy);
      ctx.stroke();
    }
    ctx.fillStyle = lin(ctx, 0, bottom * 0.62, 0, bottom, [
      [0, '#ffe9b0'],
      [1, '#f2cf86'],
    ]); // sand
    ctx.fillRect(0, bottom * 0.62, W, bottom * 0.38);
    ctx.fillStyle = 'rgba(255,255,255,.55)';
    ctx.beginPath();
    ctx.moveTo(0, bottom * 0.62);
    for (let x = 0; x <= W; x += 20) ctx.lineTo(x, bottom * 0.62 + 4 + Math.sin(x * 0.05 + t * 1.5) * 3);
    ctx.lineTo(W, bottom * 0.62);
    ctx.fill();
    umbrella(ctx, 110, bottom * 0.6, 30, '#ff5a4a', '#ffffff');
    umbrella(ctx, 360, bottom * 0.58, 26, '#2fa8ff', '#ffffff');
    palm(ctx, 22, bottom * 0.98, bottom * 0.62, 30, t);
    palm(ctx, W - 18, bottom * 0.98, bottom * 0.7, -36, t);
    if (W > 700) {
      umbrella(ctx, 620, bottom * 0.6, 28, '#ffd23f', '#ffffff');
      umbrella(ctx, 860, bottom * 0.62, 24, '#3fbf4a', '#ffffff');
    }
  };

  /* White ceramic plate with a blue rim. */
  Art.plate = function (ctx, x, y, highlight) {
    ell(ctx, x, y + 4, 54, 17, 'rgba(0,0,0,.2)');
    ell(
      ctx,
      x,
      y,
      54,
      17,
      lin(ctx, 0, y - 17, 0, y + 17, [
        [0, '#ffffff'],
        [1, '#d6e2ee'],
      ]),
      highlight || '#2f7fd8',
      highlight ? 4 : 3,
    );
    ell(
      ctx,
      x,
      y - 1,
      38,
      11,
      lin(ctx, 0, y - 11, 0, y + 11, [
        [0, '#e8f0f8'],
        [1, '#ffffff'],
      ]),
    );
  };
})();

/* =====================================================================
   3D KITCHEN – each shop has its own materials (steel, stone, tile, wood).
   Stations are drawn as cabinets: a lit top surface, a darker front face,
   bevelled edges and a soft shadow on the floor.
   ===================================================================== */
(() => {
  const lin = Art.lin;
  const THEMES = {
    steel: { top: ['#f6f9fc', '#c2cbd6'], well: ['#7f8b9b', '#c9d1db'], front: ['#8792a2', '#4a5464'], edge: '#3e4756', trim: '#ffffff' },
    stone: { top: ['#f6f0e8', '#d8cfc2'], well: ['#6a5a4e', '#8a7868'], front: ['#b0502e', '#6e2a14'], edge: '#4a1e0e', trim: '#f2d0a0' },
    tile: { top: ['#fff6e0', '#f0d9a8'], well: ['#3a7a8a', '#6ab0c0'], front: ['#1f5aa8', '#123a72'], edge: '#0e2a52', trim: '#ffd23a' },
    wood: { top: ['#d8a46a', '#a8703a'], well: ['#3a2416', '#5a3a22'], front: ['#6a3a1a', '#3a1e0a'], edge: '#2a1408', trim: '#e8c27a' },
  };
  const theme = () => THEMES[CONFIG.THEME] || THEMES.steel;

  Art.tray = function (ctx, x, y, w, h, label, color) {
    const T = theme(),
      fh = 18,
      top = h - fh;
    // soft floor shadow
    ctx.save();
    ctx.fillStyle = 'rgba(0,0,0,.22)';
    ctx.filter = 'blur(6px)';
    ctx.beginPath();
    ctx.ellipse(x + w / 2, y + h + 2, w / 2, 8, 0, 0, 7);
    ctx.fill();
    ctx.restore();
    // front face (darker, with panel lines and handles)
    Art.rr(ctx, x, y + 10, w, h - 10, 16);
    ctx.fillStyle = lin(ctx, 0, y + top, 0, y + h, [
      [0, T.front[0]],
      [1, T.front[1]],
    ]);
    ctx.fill();
    ctx.lineWidth = 2.5;
    ctx.strokeStyle = T.edge;
    ctx.stroke();
    if (CONFIG.THEME === 'tile') {
      // talavera tiles on the front
      for (let tx = x + 8; tx < x + w - 14; tx += 18) {
        Art.rr(ctx, tx, y + top + 3, 15, 12, 2);
        ctx.fillStyle = ((tx / 18) | 0) % 2 ? '#f4f0e6' : '#ffd23a';
        ctx.fill();
        ctx.fillStyle = '#1f5aa8';
        ctx.beginPath();
        ctx.arc(tx + 7.5, y + top + 9, 3, 0, 7);
        ctx.fill();
      }
    } else if (CONFIG.THEME === 'stone') {
      // brick courses
      ctx.strokeStyle = 'rgba(60,20,8,.5)';
      ctx.lineWidth = 1.5;
      for (let bx = x + 6; bx < x + w - 6; bx += 26) {
        ctx.beginPath();
        ctx.moveTo(bx, y + top + 2);
        ctx.lineTo(bx, y + h - 2);
        ctx.stroke();
      }
    } else {
      for (const hx of [x + w * 0.25, x + w * 0.75]) {
        Art.rr(ctx, hx - 18, y + top + 6, 36, 5, 2.5);
        ctx.fillStyle = T.trim;
        ctx.fill();
      }
    }
    // top surface with a bright bevel
    Art.rr(ctx, x, y, w, top, 16);
    ctx.fillStyle = lin(ctx, 0, y, 0, y + top, [
      [0, T.top[0]],
      [1, T.top[1]],
    ]);
    ctx.fill();
    ctx.lineWidth = 2.5;
    ctx.strokeStyle = T.edge;
    ctx.stroke();
    Art.rr(ctx, x + 3, y + 2, w - 6, 6, 3);
    ctx.fillStyle = 'rgba(255,255,255,.55)';
    ctx.fill();
    if (CONFIG.THEME === 'wood') {
      // wood grain
      ctx.strokeStyle = 'rgba(70,30,8,.25)';
      ctx.lineWidth = 1.5;
      for (let i = 1; i < 6; i++) {
        const gy = y + 6 + (i * (top - 10)) / 6;
        ctx.beginPath();
        ctx.moveTo(x + 6, gy);
        ctx.bezierCurveTo(x + w * 0.3, gy + 3, x + w * 0.7, gy - 3, x + w - 6, gy);
        ctx.stroke();
      }
    } else if (CONFIG.THEME === 'stone') {
      // marble veins
      ctx.strokeStyle = 'rgba(120,100,90,.25)';
      ctx.lineWidth = 1.2;
      for (let i = 0; i < 4; i++) {
        ctx.beginPath();
        ctx.moveTo(x + 20 + (i * w) / 4, y + 4);
        ctx.quadraticCurveTo(x + 40 + (i * w) / 4, y + top / 2, x + 10 + (i * w) / 4, y + top - 4);
        ctx.stroke();
      }
    }
    // recessed cooking well (inner shadow = depth)
    Art.rr(ctx, x + 8, y + 26, w - 16, top - 32, 12);
    ctx.fillStyle = lin(ctx, 0, y + 26, 0, y + top - 6, [
      [0, T.well[0]],
      [1, T.well[1]],
    ]);
    ctx.fill();
    ctx.save();
    Art.rr(ctx, x + 8, y + 26, w - 16, top - 32, 12);
    ctx.clip();
    ctx.fillStyle = 'rgba(0,0,0,.28)';
    ctx.fillRect(x, y + 26, w, 7);
    ctx.restore();
    // name tag
    ctx.font = '800 13px "Trebuchet MS", system-ui, sans-serif';
    const tw = ctx.measureText(label).width + 18;
    Art.rr(ctx, x + 10, y + 5, tw, 18, 9);
    ctx.fillStyle = color;
    ctx.fill();
    ctx.lineWidth = 1.5;
    ctx.strokeStyle = 'rgba(0,0,0,.35)';
    ctx.stroke();
    Art.text(ctx, label, x + 10 + tw / 2, y + 14.5, 13, '#ffffff');
  };

  /* Serving counter in front of the customers, per theme. */
  Art.counter = function (ctx, y, h) {
    const W = CONFIG.W,
      th = CONFIG.THEME;
    const c = { steel: ['#d8925a', '#a8602e'], stone: ['#f4eee6', '#cfc4b6'], tile: ['#f8e2b0', '#e0b870'], wood: ['#9a5a2a', '#5a2e12'] }[
      th
    ] || ['#d8925a', '#a8602e'];
    ctx.fillStyle = lin(ctx, 0, y, 0, y + h, [
      [0, c[0]],
      [1, c[1]],
    ]);
    ctx.fillRect(0, y, W, h);
    ctx.strokeStyle = th === 'stone' ? 'rgba(130,110,100,.22)' : 'rgba(60,25,5,.25)';
    ctx.lineWidth = 2;
    for (let i = 1; i < 5; i++) {
      ctx.beginPath();
      ctx.moveTo(0, y + (i * h) / 5);
      ctx.bezierCurveTo(W * 0.3, y + (i * h) / 5 + 6, W * 0.6, y + (i * h) / 5 - 6, W, y + (i * h) / 5);
      ctx.stroke();
    }
    if (th === 'tile')
      for (let x = 0; x < W; x += 40) {
        ctx.fillStyle = (x / 40) % 2 ? '#1f5aa8' : '#e8402a';
        ctx.fillRect(x, y + h - 10, 40, 10);
      }
    const lip = {
      steel: ['#ffffff', '#9aa6b4'],
      stone: ['#ffffff', '#b8ab9a'],
      tile: ['#ffd23a', '#c8901a'],
      wood: ['#e8c27a', '#8a5a2a'],
    }[th] || ['#ffffff', '#9aa6b4'];
    ctx.fillStyle = lin(ctx, 0, y - 10, 0, y + 6, [
      [0, lip[0]],
      [1, lip[1]],
    ]);
    ctx.fillRect(0, y - 8, W, 12);
    ctx.fillStyle = 'rgba(0,0,0,.18)';
    ctx.fillRect(0, y + 4, W, 5); // lip shadow = depth
  };

  /* Kitchen floor, per theme. */
  Art.floor = function (ctx, y) {
    const W = CONFIG.W,
      H = CONFIG.H,
      th = CONFIG.THEME;
    if (th === 'wood') {
      ctx.fillStyle = lin(ctx, 0, y, 0, H, [
        [0, '#7a4a26'],
        [1, '#4a2a14'],
      ]);
      ctx.fillRect(0, y, W, H - y);
      ctx.strokeStyle = 'rgba(0,0,0,.3)';
      ctx.lineWidth = 2;
      for (let yy = y; yy < H; yy += 22) {
        ctx.beginPath();
        ctx.moveTo(0, yy);
        ctx.lineTo(W, yy);
        ctx.stroke();
        for (let xx = ((yy / 22) % 2) * 60; xx < W; xx += 120) {
          ctx.beginPath();
          ctx.moveTo(xx, yy);
          ctx.lineTo(xx, yy + 22);
          ctx.stroke();
        }
      }
    } else if (th === 'stone') {
      for (let yy = y, r = 0; yy < H; yy += 40, r++)
        for (let xx = -(r % 2) * 40; xx < W; xx += 80) {
          ctx.fillStyle = (xx / 80 + r) % 2 ? '#c87a52' : '#b0623e';
          ctx.fillRect(xx, yy, 80, 40);
          ctx.strokeStyle = '#7a3a1e';
          ctx.lineWidth = 2;
          ctx.strokeRect(xx, yy, 80, 40);
        }
    } else if (th === 'tile') {
      for (let yy = y, r = 0; yy < H; yy += 36, r++)
        for (let xx = 0, c = 0; xx < W; xx += 36, c++) {
          ctx.fillStyle = (r + c) % 2 ? '#f4f0e6' : '#3a7ac8';
          ctx.fillRect(xx, yy, 36, 36);
          ctx.fillStyle = (r + c) % 2 ? '#e8402a' : '#ffd23a';
          ctx.beginPath();
          ctx.arc(xx + 18, yy + 18, 5, 0, 7);
          ctx.fill();
        }
    } else {
      ctx.fillStyle = lin(ctx, 0, y, 0, H, [
        [0, '#cfe6f0'],
        [1, '#9cc4d4'],
      ]);
      ctx.fillRect(0, y, W, H - y);
      ctx.strokeStyle = 'rgba(255,255,255,.6)';
      ctx.lineWidth = 2;
      for (let yy = y; yy < H; yy += 32) {
        ctx.beginPath();
        ctx.moveTo(0, yy);
        ctx.lineTo(W, yy);
        ctx.stroke();
      }
      for (let x = 0; x < W; x += 32) {
        ctx.beginPath();
        ctx.moveTo(x, y);
        ctx.lineTo(x, H);
        ctx.stroke();
      }
    }
    ctx.fillStyle = lin(ctx, 0, y, 0, y + 30, [
      [0, 'rgba(0,0,0,.35)'],
      [1, 'rgba(0,0,0,0)'],
    ]);
    ctx.fillRect(0, y, W, 30); // shadow under the counter
  };
})();

/* =====================================================================
   FOOD & TOPPINGS for the 10 extra shops. Each food draws its base, then
   its toppings (o.tops, or the usual ones when undefined) on top.
   ===================================================================== */
(() => {
  const lin = Art.lin,
    rad = Art.rad,
    OUT = '#5a2e12';
  const ell = (ctx, x, y, rx, ry, fill, stroke, lw = 2.5) => {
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
  const shine = (ctx, x, y, rx, ry, a = 0.5) => ell(ctx, x, y, rx, ry, `rgba(255,255,255,${a})`);
  const DEFAULT = {
    crepe: ['strawberry', 'chocsauce'],
    waffle: ['berries', 'cream'],
    kebab: ['onion', 'tomato'],
    dumpling: ['soy', 'scallion'],
    pho: ['basil', 'lime'],
    curry: ['naan', 'coriander'],
    fishchips: ['lemon', 'peas'],
    bbq: ['bbqsauce', 'pickle'],
    paella: ['shrimp', 'lemon'],
    icecream: ['cherry', 'sprinkles'],
  };
  const garnish = (ctx, o, id, spots, s = 0.55) => {
    if (o.burnt) return;
    (o.tops || DEFAULT[id]).forEach((tp, k) => {
      const [x, y] = spots[k % spots.length];
      Art.topping(ctx, tp, x, y, s);
    });
  };
  const cookCol = (o, raw, done) => (o.burnt ? '#2a1a10' : Art.lerpColor(raw, done, o.cook ?? 1));
  const bowl = (ctx, c1, c2, c3) => {
    // glossy bowl front used by soups/rice dishes
    ctx.beginPath();
    ctx.moveTo(-45, -4);
    ctx.lineTo(45, -4);
    ctx.quadraticCurveTo(42, 34, 0, 34);
    ctx.quadraticCurveTo(-42, 34, -45, -4);
    ctx.fillStyle = lin(ctx, -45, 0, 45, 0, [
      [0, c1],
      [0.35, c2],
      [1, c3],
    ]);
    ctx.fill();
    ctx.lineWidth = 2.5;
    ctx.strokeStyle = 'rgba(0,0,0,.45)';
    ctx.stroke();
    shine(ctx, -26, 6, 8, 4);
  };
  const F = {
    crepe(ctx, o) {
      ctx.beginPath();
      ctx.moveTo(-40, 20);
      ctx.quadraticCurveTo(-30, -26, 0, -30);
      ctx.quadraticCurveTo(30, -26, 40, 20);
      ctx.closePath();
      ctx.fillStyle = cookCol(o, '#fff2cc', '#e8b060');
      ctx.fill();
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = OUT;
      ctx.stroke();
      ctx.fillStyle = 'rgba(160,90,20,.35)';
      for (const [x, y] of [
        [-18, 4],
        [10, -10],
        [20, 10],
        [-4, -18],
      ]) {
        ctx.beginPath();
        ctx.arc(x, y, 3, 0, 7);
        ctx.fill();
      }
      garnish(ctx, o, 'crepe', [
        [-12, -6],
        [12, -4],
        [0, 8],
      ]);
    },
    waffle(ctx, o) {
      Art.rr(ctx, -38, -30, 76, 60, 10);
      ctx.fillStyle = cookCol(o, '#fff0b0', '#e8a030');
      ctx.fill();
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = OUT;
      ctx.stroke();
      ctx.strokeStyle = 'rgba(120,60,10,.45)';
      ctx.lineWidth = 3;
      for (let i = -2; i <= 2; i++) {
        ctx.beginPath();
        ctx.moveTo(i * 13, -28);
        ctx.lineTo(i * 13, 28);
        ctx.stroke();
        ctx.beginPath();
        ctx.moveTo(-36, i * 11);
        ctx.lineTo(36, i * 11);
        ctx.stroke();
      }
      garnish(
        ctx,
        o,
        'waffle',
        [
          [-14, -8],
          [12, -10],
          [0, 10],
        ],
        0.6,
      );
    },
    kebab(ctx, o) {
      ctx.beginPath();
      ctx.moveTo(-30, -30);
      ctx.lineTo(30, -30);
      ctx.lineTo(10, 34);
      ctx.lineTo(-10, 34);
      ctx.closePath();
      ctx.fillStyle = '#f2dca8';
      ctx.fill();
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = OUT;
      ctx.stroke(); // wrap
      ell(ctx, 0, -22, 26, 10, cookCol(o, '#d88070', '#7a3a1a'), OUT, 2);
      for (const x of [-14, 0, 14]) ell(ctx, x, -24, 6, 4, cookCol(o, '#e8a090', '#9a4a20'));
      garnish(
        ctx,
        o,
        'kebab',
        [
          [-12, -30],
          [12, -30],
          [0, -18],
        ],
        0.5,
      );
    },
    dumpling(ctx, o) {
      ell(ctx, 0, 14, 44, 14, '#c8a060', '#6a4a20'); // bamboo base
      for (const [x, y] of [
        [-20, 0],
        [0, -8],
        [20, 0],
      ]) {
        ctx.beginPath();
        ctx.moveTo(x - 15, y + 8);
        ctx.quadraticCurveTo(x - 15, y - 16, x, y - 16);
        ctx.quadraticCurveTo(x + 15, y - 16, x + 15, y + 8);
        ctx.closePath();
        ctx.fillStyle = o.burnt
          ? '#6a5a4a'
          : lin(ctx, 0, y - 16, 0, y + 8, [
              [0, '#ffffff'],
              [1, '#efe6d6'],
            ]);
        ctx.fill();
        ctx.lineWidth = 2;
        ctx.strokeStyle = '#8a7a60';
        ctx.stroke();
      }
      garnish(
        ctx,
        o,
        'dumpling',
        [
          [-24, 14],
          [24, 14],
          [0, 10],
        ],
        0.5,
      );
    },
    pho(ctx, o) {
      ell(
        ctx,
        0,
        -4,
        44,
        14,
        rad(
          ctx,
          0,
          -4,
          46,
          [
            [0, '#f0c070'],
            [1, '#c08030'],
          ],
          -10,
          -4,
        ),
        OUT,
      );
      ctx.strokeStyle = '#fff6dc';
      ctx.lineWidth = 3;
      for (let i = 0; i < 5; i++) {
        ctx.beginPath();
        ctx.ellipse(-4 + i * 2, -4, 26 - i * 4, 7 - i, 0.2, 0, Math.PI * 1.5);
        ctx.stroke();
      }
      garnish(
        ctx,
        o,
        'pho',
        [
          [-18, -8],
          [16, -8],
          [0, -2],
        ],
        0.6,
      );
      bowl(ctx, '#2a7a3a', '#5ad06a', '#1a5a2a');
    },
    curry(ctx, o) {
      ell(
        ctx,
        0,
        -4,
        44,
        14,
        rad(
          ctx,
          0,
          -4,
          46,
          [
            [0, '#ffb030'],
            [1, '#d86a10'],
          ],
          -10,
          -4,
        ),
        OUT,
      );
      ell(ctx, 18, -6, 16, 7, '#fffaf0'); // rice
      for (const [x, y] of [
        [-20, -6],
        [-6, -2],
        [-14, -10],
      ])
        ell(ctx, x, y, 5, 4, '#a85020');
      garnish(
        ctx,
        o,
        'curry',
        [
          [-30, -14],
          [-4, -8],
          [10, -2],
        ],
        0.55,
      );
      bowl(ctx, '#c8a050', '#f0d080', '#8a6a20');
    },
    fishchips(ctx, o) {
      ctx.beginPath();
      ctx.moveTo(-40, -6);
      ctx.lineTo(40, -6);
      ctx.lineTo(30, 34);
      ctx.lineTo(-30, 34);
      ctx.closePath();
      ctx.fillStyle = '#f4f0e0';
      ctx.fill();
      ctx.lineWidth = 2;
      ctx.strokeStyle = '#8a8a7a';
      ctx.stroke(); // paper
      for (let i = 0; i < 6; i++) {
        ctx.fillStyle = cookCol(o, '#fff5c4', '#f0b030');
        ctx.fillRect(10 + i * 5, -28 + (i % 2) * 4, 5, 26);
      }
      ctx.beginPath();
      ctx.ellipse(-10, -10, 26, 13, -0.2, 0, 7);
      ctx.fillStyle = cookCol(o, '#fff0b0', '#d8902a');
      ctx.fill();
      ctx.lineWidth = 2;
      ctx.strokeStyle = OUT;
      ctx.stroke();
      garnish(
        ctx,
        o,
        'fishchips',
        [
          [-24, -16],
          [-4, -22],
          [20, 8],
        ],
        0.5,
      );
    },
    bbq(ctx, o) {
      Art.rr(ctx, -42, -8, 84, 30, 8);
      ctx.fillStyle = '#c8905a';
      ctx.fill();
      ctx.lineWidth = 2;
      ctx.strokeStyle = OUT;
      ctx.stroke(); // board
      Art.rr(ctx, -34, -24, 68, 26, 12);
      ctx.fillStyle = cookCol(o, '#d88070', '#6a2a10');
      ctx.fill();
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = '#3a1206';
      ctx.stroke();
      ctx.strokeStyle = '#fff4e0';
      ctx.lineWidth = 4;
      for (const x of [-20, -6, 8, 22]) {
        ctx.beginPath();
        ctx.moveTo(x, -26);
        ctx.lineTo(x, -30);
        ctx.stroke();
      }
      garnish(
        ctx,
        o,
        'bbq',
        [
          [-14, -12],
          [24, 8],
          [-26, 8],
        ],
        0.55,
      );
    },
    paella(ctx, o) {
      ell(ctx, 0, 4, 46, 26, '#3a3a3a', '#111'); // pan
      for (const x of [-50, 50]) {
        ctx.fillStyle = '#3a3a3a';
        ctx.fillRect(x - 6, 0, 12, 6);
      }
      ell(
        ctx,
        0,
        2,
        40,
        21,
        o.burnt
          ? '#5a3a10'
          : rad(ctx, 0, 0, 40, [
              [0, '#ffd23a'],
              [1, '#f0a010'],
            ]),
      );
      ctx.fillStyle = '#e8402a';
      for (const [x, y] of [
        [-20, 6],
        [14, -6],
        [24, 10],
        [-8, -10],
      ])
        ctx.fillRect(x, y, 6, 3);
      garnish(
        ctx,
        o,
        'paella',
        [
          [-16, -2],
          [16, 4],
          [0, 12],
        ],
        0.6,
      );
    },
    icecream(ctx, o) {
      ctx.beginPath();
      ctx.moveTo(-36, 0);
      ctx.lineTo(36, 0);
      ctx.lineTo(26, 34);
      ctx.lineTo(-26, 34);
      ctx.closePath();
      ctx.fillStyle = lin(ctx, -36, 0, 36, 0, [
        [0, '#c8e8ff'],
        [0.4, '#ffffff'],
        [1, '#9ac8e8'],
      ]);
      ctx.fill();
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = '#4a7a9a';
      ctx.stroke(); // glass cup
      const c = o.cook ?? 1,
        melt = o.burnt;
      for (const [x, y, col] of [
        [-14, -8, '#ffb0d0'],
        [14, -8, '#fff4dc'],
        [0, -24, '#a8e0ff'],
      ])
        ell(ctx, x, y + (melt ? 10 : 0), 17 * (0.6 + 0.4 * c), (melt ? 8 : 15) * (0.6 + 0.4 * c), col, 'rgba(0,0,0,.25)', 1.5);
      garnish(
        ctx,
        o,
        'icecream',
        [
          [0, -40],
          [-12, -14],
          [12, -18],
        ],
        0.55,
      );
    },
  };
  const oldFood = Art.food;
  Art.food = function (ctx, id, x, y, s = 1, opts = {}) {
    if (!F[id]) return oldFood.call(this, ctx, id, x, y, s, opts);
    ctx.save();
    ctx.translate(x, y);
    ctx.scale(s, s);
    ctx.lineJoin = 'round';
    F[id](ctx, opts);
    ctx.restore();
  };

  /* Topping icons: [shape, main colour, detail colour]. */
  const ICON = {
    strawberry: ['berry', '#e8262a', '#ffe14d'],
    banana: ['slice', '#fff3a0', '#e8c62a'],
    chocsauce: ['drizzle', '#5a2a10', '#3a1a08'],
    berries: ['dots', '#4a3ac8', '#e8262a'],
    cream: ['swirl', '#ffffff', '#d8dee8'],
    syrup: ['drizzle', '#d8901a', '#a8600a'],
    chilli: ['pepper', '#e8201a', '#3a9a3a'],
    soy: ['drop', '#3a1a08', '#1a0a04'],
    chillioil: ['drop', '#e8401a', '#a8200a'],
    scallion: ['rings', '#5ad04a', '#2a8a1a'],
    basil: ['leaf', '#3aa83a', '#1a6a1a'],
    lime: ['slice', '#9ae04a', '#4a9a1a'],
    beef: ['strip', '#a8505a', '#6a2a2a'],
    naan: ['flat', '#f0d090', '#c08a3a'],
    coriander: ['leaf', '#4ac84a', '#2a8a2a'],
    yogurt: ['swirl', '#fffaf0', '#e8e0d0'],
    lemon: ['slice', '#fff07a', '#e8c62a'],
    peas: ['dots', '#6ad04a', '#3a9a2a'],
    tartar: ['swirl', '#f4f0d8', '#c8c0a0'],
    bbqsauce: ['drizzle', '#6a1a0a', '#3a0a04'],
    coleslaw: ['shred', '#f4f0e0', '#e8a050'],
    pickle: ['slice', '#7ab03a', '#4a7a1a'],
    shrimp: ['shrimp', '#ff8a5a', '#d8502a'],
    mussel: ['shell', '#2a2a4a', '#ff9a5a'],
    cherry: ['cherry', '#d8101a', '#3a9a3a'],
  };
  const oldTop = Art.topping;
  Art.topping = function (ctx, id, x, y, s = 1) {
    const ic = ICON[id];
    if (!ic) return oldTop.call(this, ctx, id, x, y, s);
    const [shape, a, b] = ic;
    ctx.save();
    ctx.translate(x, y);
    ctx.scale(s, s);
    ctx.lineJoin = 'round';
    ctx.lineCap = 'round';
    switch (shape) {
      case 'berry':
        ctx.beginPath();
        ctx.moveTo(0, 13);
        ctx.quadraticCurveTo(-14, 0, -9, -8);
        ctx.quadraticCurveTo(0, -12, 9, -8);
        ctx.quadraticCurveTo(14, 0, 0, 13);
        ctx.fillStyle = a;
        ctx.fill();
        ctx.lineWidth = 2;
        ctx.strokeStyle = '#7a0a0a';
        ctx.stroke();
        ctx.fillStyle = b;
        for (const [px, py] of [
          [-4, -2],
          [4, 0],
          [0, 5],
          [-2, -6],
          [5, -6],
        ])
          ctx.fillRect(px, py, 2, 2);
        ctx.fillStyle = '#3a9a3a';
        ctx.fillRect(-5, -13, 10, 4);
        break;
      case 'slice':
        ell(ctx, 0, 0, 12, 12, b, 'rgba(0,0,0,.35)', 2);
        ell(ctx, 0, 0, 9, 9, a);
        ctx.strokeStyle = b;
        ctx.lineWidth = 1.5;
        for (let i = 0; i < 6; i++) {
          ctx.beginPath();
          ctx.moveTo(0, 0);
          ctx.lineTo(Math.cos(i) * 8, Math.sin(i) * 8);
          ctx.stroke();
        }
        break;
      case 'drizzle':
        ctx.strokeStyle = a;
        ctx.lineWidth = 5;
        ctx.beginPath();
        for (let i = 0; i <= 6; i++) ctx.lineTo(-13 + i * 4.3, i % 2 ? -7 : 7);
        ctx.stroke();
        ctx.strokeStyle = 'rgba(255,255,255,.3)';
        ctx.lineWidth = 1.5;
        ctx.stroke();
        break;
      case 'dots':
        for (const [px, py] of [
          [-6, -4],
          [5, -5],
          [0, 4],
          [-7, 6],
          [7, 5],
        ])
          ell(ctx, px, py, 5, 5, a, b, 1.5);
        break;
      case 'swirl':
        ell(ctx, 0, 6, 13, 6, a, b, 2);
        ell(ctx, 0, 0, 10, 5, a, b, 2);
        ell(ctx, 0, -6, 6, 4, a, b, 2);
        break;
      case 'pepper':
        ctx.beginPath();
        ctx.moveTo(-12, -6);
        ctx.quadraticCurveTo(6, -10, 12, 10);
        ctx.quadraticCurveTo(-2, 2, -12, 2);
        ctx.closePath();
        ctx.fillStyle = a;
        ctx.fill();
        ctx.lineWidth = 1.5;
        ctx.strokeStyle = '#7a0a0a';
        ctx.stroke();
        ctx.fillStyle = b;
        ctx.fillRect(-15, -7, 5, 5);
        break;
      case 'drop':
        ctx.beginPath();
        ctx.moveTo(0, -13);
        ctx.quadraticCurveTo(12, 4, 0, 12);
        ctx.quadraticCurveTo(-12, 4, 0, -13);
        ctx.fillStyle = a;
        ctx.fill();
        ctx.lineWidth = 1.5;
        ctx.strokeStyle = b;
        ctx.stroke();
        ell(ctx, -3, 2, 2.5, 4, 'rgba(255,255,255,.4)');
        break;
      case 'rings':
        for (const [px, py] of [
          [-6, -3],
          [6, -3],
          [0, 6],
        ]) {
          ell(ctx, px, py, 6, 5, null, b, 2.5);
          ell(ctx, px, py, 3, 2.5, a);
        }
        break;
      case 'leaf':
        for (const r of [-0.6, 0.6]) {
          ctx.save();
          ctx.rotate(r);
          ctx.beginPath();
          ctx.moveTo(0, 12);
          ctx.quadraticCurveTo(-9, 0, 0, -13);
          ctx.quadraticCurveTo(9, 0, 0, 12);
          ctx.fillStyle = a;
          ctx.fill();
          ctx.strokeStyle = b;
          ctx.lineWidth = 1.5;
          ctx.stroke();
          ctx.restore();
        }
        break;
      case 'strip':
        for (const dy of [-5, 4]) {
          Art.rr(ctx, -12, dy - 3, 24, 7, 3);
          ctx.fillStyle = a;
          ctx.fill();
          ctx.strokeStyle = b;
          ctx.lineWidth = 1.5;
          ctx.stroke();
        }
        break;
      case 'flat':
        ell(ctx, 0, 0, 13, 9, a, b, 2);
        for (const [px, py] of [
          [-5, -2],
          [4, 2],
          [0, -4],
        ])
          ell(ctx, px, py, 2.5, 1.8, b);
        break;
      case 'shred':
        ctx.strokeStyle = a;
        ctx.lineWidth = 3;
        for (let i = 0; i < 6; i++) {
          ctx.beginPath();
          ctx.moveTo(-10 + i * 3, -8);
          ctx.lineTo(-6 + i * 3, 8);
          ctx.stroke();
        }
        ctx.strokeStyle = b;
        ctx.lineWidth = 2;
        ctx.beginPath();
        ctx.moveTo(-8, 4);
        ctx.lineTo(8, -4);
        ctx.stroke();
        break;
      case 'shrimp':
        ctx.strokeStyle = a;
        ctx.lineWidth = 7;
        ctx.beginPath();
        ctx.arc(0, 0, 8, Math.PI * 0.2, Math.PI * 1.6);
        ctx.stroke();
        ctx.strokeStyle = b;
        ctx.lineWidth = 1.5;
        ctx.stroke();
        break;
      case 'shell':
        ell(ctx, 0, 0, 7, 13, a, '#000', 1.5);
        ell(ctx, 2, 0, 3, 8, b);
        break;
      case 'cherry':
        ctx.strokeStyle = b;
        ctx.lineWidth = 2;
        ctx.beginPath();
        ctx.moveTo(0, -2);
        ctx.quadraticCurveTo(2, -10, 8, -13);
        ctx.stroke();
        ell(
          ctx,
          0,
          4,
          9,
          9,
          rad(ctx, -2, 2, 10, [
            [0, '#ff4a4a'],
            [1, a],
          ]),
          '#6a0a0a',
          1.5,
        );
        ell(ctx, -3, 1, 2.5, 2, 'rgba(255,255,255,.7)');
        break;
    }
    ctx.restore();
  };
})();
