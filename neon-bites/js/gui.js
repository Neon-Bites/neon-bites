/* =====================================================================
   GUI – the building blocks of every menu and the HUD, all in one glossy
   cartoon style: drawn icons, buttons, framed windows with ribbon titles,
   counters and progress bars. ui.js puts them together into screens.
   ===================================================================== */
const GUI = (() => {
  const INK = '#5a2a0a',
    CREAM = '#fff3dc',
    TROUGH = '#6e330a';
  const mix = (a, b, k) => Art.lerpColor(a, b, k);
  const gloss = (ctx, c, y, h) =>
    Art.lin(ctx, 0, y, 0, y + h, [
      [0, mix(c, '#ffffff', 0.4)],
      [0.5, c],
      [0.54, mix(c, '#000000', 0.05)],
      [1, mix(c, '#7a3000', 0.16)],
    ]);

  /* ---------- icons: each is drawn in a box from -20 to 20 ---------- */
  const fs = (c, fill, lw = 3.5, line = INK) => {
    c.lineJoin = c.lineCap = 'round';
    if (fill) {
      c.fillStyle = fill;
    }
    c.lineWidth = lw;
    c.strokeStyle = line;
    c.stroke();
    if (fill) c.fill();
  };
  const poly = (c, pts) => {
    c.beginPath();
    pts.forEach(([x, y], i) => (i ? c.lineTo(x, y) : c.moveTo(x, y)));
    c.closePath();
  };
  const starPath = (c, R = 18, r = 8.6) => {
    c.beginPath();
    for (let i = 0; i < 10; i++) {
      const a = -Math.PI / 2 + (i * Math.PI) / 5,
        q = i % 2 ? r : R;
      c.lineTo(q * Math.cos(a), q * Math.sin(a) + 1);
    }
    c.closePath();
  };
  /* white symbols with a brown outline, used on coloured buttons: thick line first in brown, then in white */
  const line = (c, draw, w = 6) => {
    c.lineJoin = c.lineCap = 'round';
    for (const [lw, col] of [
      [w + 6, INK],
      [w, '#ffffff'],
    ]) {
      c.beginPath();
      draw(c);
      c.lineWidth = lw;
      c.strokeStyle = col;
      c.stroke();
    }
  };
  const solid = (c, draw, fill = '#ffffff') => {
    c.beginPath();
    draw(c);
    fs(c, fill, 6);
  };
  const ICONS = {
    coin(c) {
      // the money: a glossy pink seashell
      const ribs = [-1, -0.5, 0, 0.5, 1];
      poly(c, [
        [-9, 9],
        [9, 9],
        [11, 17],
        [-11, 17],
      ]);
      fs(c, '#ffb06a', 4);
      c.beginPath();
      c.moveTo(-5, 14);
      c.lineTo(-17, 1);
      for (const [x, y, qx, qy] of [
        [-14, -9, -21, -5],
        [-5, -16, -12, -18],
        [5, -16, 0, -22],
        [14, -9, 12, -18],
        [17, 1, 21, -5],
      ])
        c.quadraticCurveTo(qx, qy, x, y);
      c.lineTo(5, 14);
      c.closePath();
      fs(
        c,
        Art.lin(c, 0, -18, 0, 15, [
          [0, '#ffc2dc'],
          [0.5, '#ff7fb2'],
          [1, '#ff9a5c'],
        ]),
        4,
      );
      c.beginPath();
      for (const k of ribs) {
        c.moveTo(k * 3, 11);
        c.lineTo(k * 12, -12 + Math.abs(k) * 9);
      }
      c.lineWidth = 2;
      c.strokeStyle = '#d8437f';
      c.stroke();
      c.beginPath();
      c.ellipse(-8, -8, 4.6, 2.4, -0.8, 0, 7);
      c.fillStyle = 'rgba(255,255,255,.85)';
      c.fill();
    },
    star(c, off) {
      starPath(c);
      fs(
        c,
        off
          ? '#c9b494'
          : Art.lin(c, 0, -18, 0, 18, [
              [0, '#fff27a'],
              [0.55, '#ffc81e'],
              [1, '#ff9d0a'],
            ]),
        5,
        off ? '#9a7f5c' : INK,
      );
      if (!off) {
        c.beginPath();
        c.ellipse(-5, -4, 5, 2.6, -0.8, 0, 7);
        c.fillStyle = 'rgba(255,255,255,.75)';
        c.fill();
      }
    },
    mission(c) {
      Art.rr(c, -14, -15, 28, 33, 4);
      fs(c, '#c9661c', 4);
      Art.rr(c, -10, -10, 20, 24, 2);
      c.fillStyle = '#fff8e8';
      c.fill();
      Art.rr(c, -7, -19, 14, 8, 3);
      fs(c, '#ffc81e', 3);
      for (const y of [-4, 3, 10]) {
        c.beginPath();
        c.moveTo(-7, y);
        c.lineTo(-5, y + 2);
        c.lineTo(-2, y - 3);
        c.lineWidth = 2.5;
        c.strokeStyle = '#2a9a1a';
        c.stroke();
        c.beginPath();
        c.moveTo(2, y);
        c.lineTo(7, y);
        c.strokeStyle = INK;
        c.stroke();
      }
    },
    gift(c) {
      Art.rr(c, -15, -4, 30, 21, 3);
      fs(c, '#ff4f86', 4);
      Art.rr(c, -18, -10, 36, 9, 3);
      fs(c, '#ff7aa8', 4);
      c.fillStyle = '#ffe14d';
      c.fillRect(-3.5, -9, 7, 25);
      for (const s of [-1, 1]) {
        c.beginPath();
        c.ellipse(s * 7, -15, 6.5, 4, s * 0.5, 0, 7);
        fs(c, '#ffc81e', 3);
      }
    },
    trophy(c) {
      for (const s of [-1, 1]) {
        c.beginPath();
        c.ellipse(s * 11, -7, 7, 7, 0, 0, 7);
        c.lineWidth = 7;
        c.strokeStyle = INK;
        c.stroke();
        c.lineWidth = 3;
        c.strokeStyle = '#ffc81e';
        c.stroke();
      }
      Art.rr(c, -10, 13, 20, 6, 2);
      fs(c, '#c9661c', 3.5);
      Art.rr(c, -3, 4, 6, 10, 1);
      fs(c, '#ffb31a', 3);
      c.beginPath();
      c.moveTo(-12, -17);
      c.lineTo(12, -17);
      c.quadraticCurveTo(12, 6, 0, 7);
      c.quadraticCurveTo(-12, 6, -12, -17);
      c.closePath();
      fs(
        c,
        Art.lin(c, 0, -17, 0, 8, [
          [0, '#fff27a'],
          [1, '#ffa814'],
        ]),
        4,
      );
      c.beginPath();
      c.ellipse(-6, -9, 2.2, 5, 0.1, 0, 7);
      c.fillStyle = 'rgba(255,255,255,.8)';
      c.fill();
    },
    clock(c) {
      for (const s of [-1, 1]) {
        c.beginPath();
        c.arc(s * 10, -14, 5.5, 0, 7);
        fs(c, '#ffb81e', 3);
      }
      c.beginPath();
      c.arc(0, 1, 15.5, 0, 7);
      fs(c, '#ff5a4a', 4);
      c.beginPath();
      c.arc(0, 1, 11, 0, 7);
      c.fillStyle = '#ffffff';
      c.fill();
      c.beginPath();
      c.moveTo(0, -6);
      c.lineTo(0, 1);
      c.lineTo(5, 4);
      c.lineWidth = 3.2;
      c.strokeStyle = INK;
      c.stroke();
    },
    flame(c) {
      c.beginPath();
      c.moveTo(1, -19);
      c.bezierCurveTo(4, -9, 16, -6, 14, 6);
      c.bezierCurveTo(13, 15, 6, 18, 0, 18);
      c.bezierCurveTo(-8, 18, -14, 13, -14, 5);
      c.bezierCurveTo(-14, -1, -10, -4, -9, -9);
      c.bezierCurveTo(-5, -7, -4, -5, -4, -2);
      c.bezierCurveTo(0, -7, 1, -12, 1, -19);
      c.closePath();
      fs(
        c,
        Art.lin(c, 0, -18, 0, 18, [
          [0, '#ff4a2a'],
          [1, '#ff9a1a'],
        ]),
        4,
      );
      c.beginPath();
      c.moveTo(1, -3);
      c.bezierCurveTo(3, 3, 8, 4, 7, 10);
      c.bezierCurveTo(6, 16, -6, 16, -7, 10);
      c.bezierCurveTo(-7, 6, -1, 4, 1, -3);
      c.closePath();
      c.fillStyle = '#ffe45a';
      c.fill();
    },
    heart(c) {
      c.beginPath();
      c.moveTo(0, 16);
      c.bezierCurveTo(-24, 0, -18, -17, -8, -15);
      c.bezierCurveTo(-3, -14, 0, -10, 0, -7);
      c.bezierCurveTo(0, -10, 3, -14, 8, -15);
      c.bezierCurveTo(18, -17, 24, 0, 0, 16);
      c.closePath();
      fs(
        c,
        Art.lin(c, 0, -16, 0, 16, [
          [0, '#ff8a9a'],
          [1, '#f0284a'],
        ]),
        4,
      );
      c.beginPath();
      c.ellipse(-8, -8, 4, 2.6, -0.7, 0, 7);
      c.fillStyle = 'rgba(255,255,255,.8)';
      c.fill();
    },
    bolt(c) {
      poly(c, [
        [4, -19],
        [-12, 3],
        [-2, 3],
        [-5, 19],
        [12, -5],
        [2, -5],
      ]);
      fs(
        c,
        Art.lin(c, 0, -18, 0, 18, [
          [0, '#fff27a'],
          [1, '#ffa814'],
        ]),
        4.5,
      );
    },
    plate(c) {
      c.beginPath();
      c.ellipse(0, 3, 19, 12, 0, 0, 7);
      fs(c, '#ffffff', 4);
      c.beginPath();
      c.ellipse(0, 2, 12, 7, 0, 0, 7);
      c.lineWidth = 2.5;
      c.strokeStyle = '#6ab0e0';
      c.stroke();
    },
    pan(c) {
      c.beginPath();
      c.moveTo(8, 8);
      c.lineTo(18, 17);
      c.lineWidth = 9;
      c.strokeStyle = INK;
      c.lineCap = 'round';
      c.stroke();
      c.lineWidth = 4;
      c.strokeStyle = '#e8641c';
      c.stroke();
      c.beginPath();
      c.arc(-3, -3, 14, 0, 7);
      fs(c, '#4a5262', 4);
      c.beginPath();
      c.arc(-3, -3, 9.5, 0, 7);
      c.fillStyle = '#6a7488';
      c.fill();
      c.beginPath();
      c.arc(-3, -3, 7, 3.4, 4.6);
      c.lineWidth = 2.5;
      c.strokeStyle = 'rgba(255,255,255,.7)';
      c.stroke();
    },
    jar(c) {
      Art.rr(c, -13, -9, 26, 27, 7);
      fs(c, '#c8f0ff', 4);
      c.save();
      c.clip();
      for (const [x, y] of [
        [-7, 14],
        [5, 14],
        [-1, 6],
        [9, 7],
        [-10, 5],
      ]) {
        c.beginPath();
        c.arc(x, y, 6, 0, 7);
        c.fillStyle = '#ff8fbc';
        c.fill();
        c.lineWidth = 1.6;
        c.strokeStyle = '#c83a74';
        c.stroke();
      }
      c.restore();
      Art.rr(c, -15, -16, 30, 8, 3);
      fs(c, '#ff6a4a', 3.5);
    },
    trash(c) {
      poly(c, [
        [-12, -7],
        [12, -7],
        [9, 17],
        [-9, 17],
      ]);
      fs(c, '#4cc05a', 4);
      c.beginPath();
      for (const x of [-4, 4]) {
        c.moveTo(x, -2);
        c.lineTo(x * 0.8, 12);
      }
      c.lineWidth = 2.5;
      c.strokeStyle = '#2a7a34';
      c.stroke();
      Art.rr(c, -15, -14, 30, 7, 3);
      fs(c, '#7ae07a', 3.5);
    },
    sad(c) {
      c.beginPath();
      c.arc(0, 0, 17, 0, 7);
      fs(c, '#ffb03a', 4);
      c.fillStyle = INK;
      for (const s of [-1, 1]) {
        c.beginPath();
        c.arc(s * 6, -3, 2.6, 0, 7);
        c.fill();
      }
      c.beginPath();
      c.arc(0, 12, 7, 3.9, 5.5);
      c.lineWidth = 3;
      c.strokeStyle = INK;
      c.stroke();
    },
    happy(c) {
      c.beginPath();
      c.arc(0, 0, 17, 0, 7);
      fs(c, '#ffd23f', 4);
      c.fillStyle = INK;
      for (const s of [-1, 1]) {
        c.beginPath();
        c.arc(s * 6, -4, 2.6, 0, 7);
        c.fill();
      }
      c.beginPath();
      c.arc(0, 1, 9, 0.35, 2.8);
      c.lineWidth = 3;
      c.strokeStyle = INK;
      c.stroke();
    },
    lock(c) {
      c.beginPath();
      c.arc(0, -5, 8, Math.PI, 0);
      c.lineTo(8, 2);
      c.moveTo(-8, -5);
      c.lineTo(-8, 2);
      c.lineCap = 'round';
      c.lineWidth = 9;
      c.strokeStyle = INK;
      c.stroke();
      c.lineWidth = 4;
      c.strokeStyle = '#e6edf4';
      c.stroke();
      Art.rr(c, -13, -2, 26, 19, 5);
      fs(c, '#ffc02a', 4);
      c.beginPath();
      c.arc(0, 6, 3, 0, 7);
      c.fillStyle = INK;
      c.fill();
      c.fillRect(-1.3, 6, 2.6, 6);
    },
    map(c) {
      for (const [i, col] of ['#8ee07a', '#fff3c4', '#7ad0f4'].entries()) {
        const x = -18 + i * 12,
          d = i % 2 ? 4 : 0;
        poly(c, [
          [x, -10 + d],
          [x + 12, -10 + 4 - d],
          [x + 12, 14 + 4 - d],
          [x, 14 + d],
        ]);
        fs(c, col, 3.5);
      }
      c.beginPath();
      c.moveTo(3, 9);
      c.bezierCurveTo(-7, -4, -6, -17, 3, -17);
      c.bezierCurveTo(12, -17, 13, -4, 3, 9);
      c.closePath();
      fs(c, '#ff4a4a', 3.5);
      c.beginPath();
      c.arc(3, -8, 3.2, 0, 7);
      c.fillStyle = '#ffffff';
      c.fill();
    },
    upgrade(c) {
      poly(c, [
        [0, -18],
        [16, -2],
        [7, -2],
        [7, 8],
        [-7, 8],
        [-7, -2],
        [-16, -2],
      ]);
      fs(
        c,
        Art.lin(c, 0, -18, 0, 10, [
          [0, '#b8ff7a'],
          [1, '#4cc832'],
        ]),
        4,
      );
      Art.rr(c, -7, 12, 14, 6, 2);
      fs(c, '#4cc832', 3.5);
    },
    levels(c) {
      c.beginPath();
      c.moveTo(-11, 18);
      c.lineTo(-11, -16);
      c.lineWidth = 8;
      c.strokeStyle = INK;
      c.lineCap = 'round';
      c.stroke();
      c.lineWidth = 3;
      c.strokeStyle = '#ffffff';
      c.stroke();
      c.beginPath();
      c.moveTo(-9, -16);
      c.bezierCurveTo(-2, -20, 6, -10, 17, -15);
      c.lineTo(17, 3);
      c.bezierCurveTo(6, 8, -2, -2, -9, 2);
      c.closePath();
      fs(c, '#ff5a6a', 3.5);
      c.save();
      c.translate(4, -6);
      c.scale(0.36, 0.36);
      starPath(c);
      c.fillStyle = '#ffffff';
      c.fill();
      c.restore();
    },
    play: c =>
      solid(c, c => {
        c.moveTo(14, 0);
        c.lineTo(-9, -14);
        c.lineTo(-9, 14);
        c.closePath();
      }),
    pause: c =>
      line(
        c,
        c => {
          for (const x of [-7, 7]) {
            c.moveTo(x, -10);
            c.lineTo(x, 10);
          }
        },
        7,
      ),
    home: c => {
      solid(c, c => {
        c.moveTo(-11, -1);
        c.lineTo(-11, 14);
        c.lineTo(11, 14);
        c.lineTo(11, -1);
        c.closePath();
      });
      solid(c, c => {
        c.moveTo(0, -16);
        c.lineTo(17, 0);
        c.lineTo(-17, 0);
        c.closePath();
      });
      c.fillStyle = INK;
      Art.rr(c, -4, 4, 8, 10, 2);
      c.fill();
    },
    back: c =>
      line(c, c => {
        c.moveTo(14, 0);
        c.lineTo(-12, 0);
        c.moveTo(-2, -11);
        c.lineTo(-13, 0);
        c.lineTo(-2, 11);
      }),
    next: c =>
      line(
        c,
        c => {
          c.moveTo(-5, -11);
          c.lineTo(6, 0);
          c.lineTo(-5, 11);
        },
        7,
      ),
    prev: c =>
      line(
        c,
        c => {
          c.moveTo(5, -11);
          c.lineTo(-6, 0);
          c.lineTo(5, 11);
        },
        7,
      ),
    retry: c => {
      const d = [
        c => c.arc(0, 1, 12, 0.35, 5.0),
        c => {
          c.moveTo(16, -7);
          c.lineTo(3, -2);
          c.lineTo(4, -18);
          c.closePath();
        },
      ]; // round arrow: all brown first, then all white
      c.lineJoin = c.lineCap = 'round';
      for (const [w, col] of [
        [11, INK],
        [5, '#ffffff'],
      ]) {
        c.beginPath();
        d[0](c);
        c.lineWidth = w;
        c.strokeStyle = col;
        c.stroke();
        c.beginPath();
        d[1](c);
        c.lineWidth = w - 4;
        c.stroke();
        c.fillStyle = col;
        c.fill();
      }
    },
    help: c => {
      line(
        c,
        c => {
          c.arc(0, -6, 7.5, 3.4, 7.2);
          c.quadraticCurveTo(0, 1, 0, 5);
        },
        5.5,
      );
      line(
        c,
        c => {
          c.moveTo(0, 14);
          c.lineTo(0, 14.1);
        },
        7,
      );
    },
    plus: c =>
      line(
        c,
        c => {
          c.moveTo(-12, 0);
          c.lineTo(12, 0);
          c.moveTo(0, -12);
          c.lineTo(0, 12);
        },
        7,
      ),
    minus: c =>
      line(
        c,
        c => {
          c.moveTo(-12, 0);
          c.lineTo(12, 0);
        },
        7,
      ),
    check: c =>
      line(
        c,
        c => {
          c.moveTo(-12, 1);
          c.lineTo(-3, 10);
          c.lineTo(13, -9);
        },
        7,
      ),
    close: c =>
      line(
        c,
        c => {
          c.moveTo(-9, -9);
          c.lineTo(9, 9);
          c.moveTo(9, -9);
          c.lineTo(-9, 9);
        },
        7,
      ),
    sound(c) {
      solid(c, c => {
        c.moveTo(-15, -5);
        c.lineTo(-8, -5);
        c.lineTo(1, -13);
        c.lineTo(1, 13);
        c.lineTo(-8, 5);
        c.lineTo(-15, 5);
        c.closePath();
      });
      line(
        c,
        c => {
          c.arc(2, 0, 7, -0.8, 0.8);
          c.moveTo(2 + 14 * Math.cos(-0.8), 14 * Math.sin(-0.8));
          c.arc(2, 0, 14, -0.8, 0.8);
        },
        3.5,
      );
    },
    gear(c) {
      for (const [d, col] of [
        [3.2, INK],
        [0, '#ffffff'],
      ]) {
        c.fillStyle = col;
        for (let i = 0; i < 8; i++) {
          c.save();
          c.rotate((i * Math.PI) / 4);
          Art.rr(c, -4 - d, -17 - d, 8 + 2 * d, 12 + d, 2);
          c.fill();
          c.restore();
        }
        c.beginPath();
        c.arc(0, 0, 12 + d, 0, 7);
        c.fill();
      }
      c.beginPath();
      c.arc(0, 0, 5.5, 0, 7);
      c.fillStyle = INK;
      c.fill();
    },
    music(c) {
      const d = c => {
          c.moveTo(-6, 11);
          c.lineTo(-6, -11);
          c.lineTo(11, -15);
          c.lineTo(11, 7);
        },
        dots = r => {
          for (const [x, y] of [
            [-10, 11],
            [7, 7],
          ]) {
            c.beginPath();
            c.ellipse(x, y, r, r * 0.8, -0.3, 0, 7);
            c.fill();
          }
        };
      c.fillStyle = INK;
      dots(8.5);
      line(c, d, 5);
      c.fillStyle = '#ffffff';
      dots(5.5);
    },
    nomusic(c) {
      ICONS.music(c);
      line(
        c,
        c => {
          c.moveTo(-14, -13);
          c.lineTo(15, 14);
        },
        4,
      );
    },
    mute(c) {
      solid(c, c => {
        c.moveTo(-15, -5);
        c.lineTo(-8, -5);
        c.lineTo(1, -13);
        c.lineTo(1, 13);
        c.lineTo(-8, 5);
        c.lineTo(-15, 5);
        c.closePath();
      });
      line(
        c,
        c => {
          c.moveTo(7, -5);
          c.lineTo(16, 5);
          c.moveTo(16, -5);
          c.lineTo(7, 5);
        },
        4,
      );
    },
  };
  const icon = (ctx, name, x, y, r = 14, off) => {
    ctx.save();
    ctx.translate(x, y);
    ctx.scale(r / 20, r / 20);
    ICONS[name](ctx, off);
    ctx.restore();
  };

  /* ---------- text helpers ---------- */
  const num = n => {
    let s = `${Math.round(n)}`,
      out = '';
    while (s.length > 3) {
      out = `,${s.slice(-3)}${out}`;
      s = s.slice(0, -3);
    }
    return s + out;
  }; // 12345 -> 12,345
  const width = (ctx, s, size, weight = 900) => {
    ctx.save();
    ctx.font = weight >= 700 ? `${size}px "Lilita One", "Trebuchet MS", sans-serif` : `600 ${size}px "Fredoka", "Trebuchet MS", sans-serif`;
    const bits = `${s}`.split(CONFIG.CURRENCY),
      w = ctx.measureText(bits.join('')).width + (bits.length - 1) * size * 1.2;
    ctx.restore();
    return w;
  };
  /* one line that shrinks to fit */
  const fit = (ctx, s, x, y, size, max, color, align = 'center', glow = 0, weight = 900) => {
    const w = width(ctx, s, size, weight);
    Art.text(ctx, s, x, y, w > max ? (size * max) / w : size, color, align, glow, weight);
  };
  const wrap = (ctx, s, x, y, size, max, lh, color, align = 'left') => {
    const out = [''];
    for (const w of s.split(' ')) {
      const n = out[out.length - 1],
        q = n ? n + ' ' + w : w;
      if (n && width(ctx, q, size, 600) > max) out.push(w);
      else out[out.length - 1] = q;
    }
    out.forEach((l, i) => Art.text(ctx, l, x, y + (i - (out.length - 1) / 2) * lh, size, color, align, 0, 600));
  };

  /* ---------- panels ---------- */
  const shade = (ctx, blur, dy, f) => {
    ctx.save();
    ctx.shadowColor = 'rgba(50,20,0,.45)';
    ctx.shadowBlur = blur;
    ctx.shadowOffsetY = dy;
    f();
    ctx.restore();
  };
  const ribbon = (ctx, x, y, title, color = '#f0423a', size = 32) => {
    const w = Math.max(200, width(ctx, title, size) + 76),
      h = size * 1.62,
      dark = mix(color, '#4a1000', 0.4);
    for (const s of [-1, 1]) {
      // folded tails behind the banner
      ctx.save();
      ctx.translate(x + (s * w) / 2, y);
      ctx.scale(s, 1);
      poly(ctx, [
        [-22, -h / 2 + 12],
        [34, -h / 2 + 12],
        [20, 8],
        [34, h / 2 + 12],
        [-22, h / 2 + 12],
      ]);
      fs(ctx, mix(color, '#7a1000', 0.22), 3.5);
      poly(ctx, [
        [-22, h / 2],
        [0, h / 2],
        [-22, h / 2 + 12],
      ]);
      fs(ctx, dark, 3);
      ctx.restore();
    }
    shade(ctx, 8, 4, () => {
      Art.rr(ctx, x - w / 2, y - h / 2, w, h, 10);
      ctx.fillStyle = color;
      ctx.fill();
    });
    Art.rr(ctx, x - w / 2, y - h / 2, w, h, 10);
    ctx.fillStyle = gloss(ctx, color, y - h / 2, h);
    ctx.fill();
    ctx.lineWidth = 3.5;
    ctx.strokeStyle = INK;
    ctx.stroke();
    Art.rr(ctx, x - w / 2 + 8, y - h / 2 + 5, w - 16, h * 0.24, h * 0.12);
    ctx.fillStyle = 'rgba(255,255,255,.32)';
    ctx.fill();
    Art.text(ctx, title, x, y + 1, size, '#ffffff', 'center', 8, 900);
  };
  const box = (ctx, x, y, w, h, title, color) => {
    // orange frame, cream middle, ribbon on top
    shade(ctx, 22, 9, () => {
      Art.rr(ctx, x, y, w, h, 28);
      ctx.fillStyle = '#c9661c';
      ctx.fill();
    });
    Art.rr(ctx, x, y, w, h, 28);
    ctx.fillStyle = Art.lin(ctx, 0, y, 0, y + h, [
      [0, '#ffc65c'],
      [0.35, '#ffa533'],
      [1, '#e67818'],
    ]);
    ctx.fill();
    ctx.lineWidth = 4;
    ctx.strokeStyle = INK;
    ctx.stroke();
    Art.rr(ctx, x + 5, y + 5, w - 10, h - 10, 24);
    ctx.lineWidth = 2.5;
    ctx.strokeStyle = 'rgba(255,255,255,.5)';
    ctx.stroke();
    Art.rr(ctx, x + 13, y + 13, w - 26, h - 26, 18);
    ctx.fillStyle = Art.lin(ctx, 0, y, 0, y + h, [
      [0, '#fff8e8'],
      [1, '#ffe8c0'],
    ]);
    ctx.fill();
    ctx.lineWidth = 3;
    ctx.strokeStyle = '#c8701a';
    ctx.stroke();
    if (title) ribbon(ctx, x + w / 2, y + 6, title, color);
  };
  const card = (ctx, x, y, w, h, special) => {
    shade(ctx, 5, 2, () => {
      Art.rr(ctx, x, y, w, h, 14);
      ctx.fillStyle = special ? '#ffd45a' : '#ffffff';
      ctx.fill();
    });
    Art.rr(ctx, x, y, w, h, 14);
    if (special) {
      ctx.fillStyle = Art.lin(ctx, 0, y, 0, y + h, [
        [0, '#ffee9a'],
        [1, '#ffc936'],
      ]);
      ctx.fill();
    }
    ctx.lineWidth = 3;
    ctx.strokeStyle = special ? '#e07a10' : '#efc083';
    ctx.stroke();
  };
  /* dark rounded slot with a glossy fill, 0..1 */
  const bar = (ctx, x, y, w, h, k, color) => {
    Art.rr(ctx, x, y, w, h, h / 2);
    ctx.fillStyle = Art.lin(ctx, 0, y, 0, y + h, [
      [0, '#4e2204'],
      [1, '#8a4614'],
    ]);
    ctx.fill();
    const fw = Math.max(0, Math.min(1, k)) * (w - 4);
    if (fw > 1) {
      ctx.save();
      Art.rr(ctx, x + 2, y + 2, w - 4, h - 4, (h - 4) / 2);
      ctx.clip();
      ctx.fillStyle = typeof color === 'string' ? gloss(ctx, color, y, h) : color;
      ctx.fillRect(x + 2, y + 2, fw, h - 4);
      ctx.fillStyle = 'rgba(255,255,255,.35)';
      ctx.fillRect(x + 2, y + 3, fw, h * 0.26);
      ctx.restore();
    }
    Art.rr(ctx, x, y, w, h, h / 2);
    ctx.lineWidth = 2.5;
    ctx.strokeStyle = INK;
    ctx.stroke();
  };
  /* counter: icon sitting on the end of a dark pill */
  const chip = (ctx, x, y, w, name, value, color = '#ffffff') => {
    shade(ctx, 5, 2, () => {
      Art.rr(ctx, x, y, w, 34, 17);
      ctx.fillStyle = TROUGH;
      ctx.fill();
    });
    Art.rr(ctx, x, y, w, 34, 17);
    ctx.fillStyle = Art.lin(ctx, 0, y, 0, y + 34, [
      [0, '#5a2706'],
      [1, '#94501a'],
    ]);
    ctx.fill();
    ctx.lineWidth = 3;
    ctx.strokeStyle = '#ffb84a';
    ctx.stroke();
    icon(ctx, name, x + 16, y + 17, 21);
    fit(ctx, `${value}`, x + 20 + (w - 20) / 2, y + 18, 21, w - 52, color, 'center', 4);
  };
  const tint = (ctx, a = 0.55) => {
    ctx.fillStyle = Art.rad(ctx, CONFIG.W / 2, CONFIG.H / 2, 620, [
      [0, `rgba(80,36,8,${a - 0.12})`],
      [1, `rgba(40,14,0,${a + 0.25})`],
    ]);
    CONFIG.fill(ctx);
  };

  /* ---------- buttons ---------- */
  const SHADES = { '#39ff88': '#4cc832', '#22e4ff': '#2aa8f0', '#ffe14d': '#ffb31a', '#ff2e88': '#ff4f86', '#ffffff': CREAM };
  Art.button = (ctx, x, y, w, h, label, size, color, off, o = {}) => {
    const c = off ? '#b5a999' : SHADES[color] || color,
      r = o.round ? h / 2 : Math.min(20, h * 0.42),
      e = Math.max(3, h * 0.1),
      pale = c === CREAM;
    shade(ctx, 8, 4, () => {
      Art.rr(ctx, x, y, w, h, r);
      ctx.fillStyle = mix(c, '#5a2400', 0.45);
      ctx.fill();
    });
    Art.rr(ctx, x, y, w, h - e, r);
    ctx.fillStyle = gloss(ctx, c, y, h);
    ctx.fill();
    Art.rr(ctx, x + 4, y + 3.5, w - 8, h - e - 7, Math.max(2, r - 4));
    ctx.lineWidth = 2;
    ctx.strokeStyle = 'rgba(255,255,255,.45)';
    ctx.stroke();
    Art.rr(ctx, x + r * 0.5, y + h * 0.08, w - r, h * 0.24, h * 0.12);
    ctx.fillStyle = 'rgba(255,255,255,.36)';
    ctx.fill();
    Art.rr(ctx, x, y, w, h, r);
    ctx.lineWidth = Math.max(2.5, Math.min(3.8, h * 0.065));
    ctx.strokeStyle = INK;
    ctx.stroke();
    const cy = y + (h - e) / 2 + 1,
      col = off ? '#fff8ee' : pale ? '#7a3c10' : '#ffffff',
      g = pale ? 0 : 6;
    if (o.tile) {
      icon(ctx, o.icon, x + w / 2, y + h * 0.36, h * 0.27);
      fit(ctx, label, x + w / 2, y + h * 0.74, size, w - 12, col, 'center', g);
      return;
    }
    if (!o.icon) {
      if (label) fit(ctx, label, x + w / 2, cy, size, w - 16, col, 'center', g);
      return;
    }
    if (!label) {
      icon(ctx, o.icon, x + w / 2, cy, h * 0.33);
      return;
    }
    const ir = o.iconSize || Math.min(h * 0.32, size * 0.8),
      tw = Math.min(width(ctx, label, size), w - ir * 2 - 30),
      x0 = x + (w - tw - ir * 2 - 9) / 2;
    ctx.save();
    if (off) ctx.globalAlpha = 0.75;
    icon(ctx, o.icon, x0 + ir, cy, ir);
    ctx.restore();
    if (o.sub) {
      fit(ctx, label, x0 + ir * 2 + 9 + tw / 2, cy - h * 0.13, size, tw + 2, col, 'center', g);
      Art.text(ctx, o.sub, x0 + ir * 2 + 9 + tw / 2, cy + h * 0.24, size * 0.46, '#f4ffd8', 'center', 4, 900);
    } else fit(ctx, label, x0 + ir * 2 + 9 + tw / 2, cy, size, tw + 2, col, 'center', g);
  };

  /* small red box with a "!": there is something to buy here */
  const alert = (ctx, x, y, t, size = 24) => {
    const q = (size / 24) * (1 + 0.09 * Math.sin(t * 6));
    ctx.save();
    ctx.translate(x, y - Math.abs(Math.sin(t * 3)) * 2);
    ctx.scale(q, q);
    shade(ctx, 4, 2, () => {
      Art.rr(ctx, -12, -12, 24, 24, 7);
      ctx.fillStyle = '#e8281e';
      ctx.fill();
    });
    Art.rr(ctx, -12, -12, 24, 24, 7);
    ctx.fillStyle = gloss(ctx, '#f0302a', -12, 24);
    ctx.fill();
    ctx.lineWidth = 2.5;
    ctx.strokeStyle = '#ffffff';
    ctx.stroke();
    Art.rr(ctx, -13.5, -13.5, 27, 27, 8);
    ctx.lineWidth = 1.5;
    ctx.strokeStyle = INK;
    ctx.stroke();
    ctx.fillStyle = '#ffffff';
    ctx.beginPath();
    ctx.moveTo(-3, -8);
    ctx.lineTo(3, -8);
    ctx.lineTo(1.8, 2.5);
    ctx.lineTo(-1.8, 2.5);
    ctx.closePath();
    ctx.fill();
    ctx.beginPath();
    ctx.arc(0, 6.5, 2.5, 0, 7);
    ctx.fill();
    ctx.restore();
  };

  /* NEON BITES sign: brown edge, white band, coloured letters with a shine */
  const logo = (ctx, x, y, t) => {
    ctx.save();
    ctx.translate(x, y);
    ctx.rotate(-0.055);
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.lineJoin = 'round';
    const rows = [
      ['NEON', 0, 104, '#ff8ac0', '#ff2e88', '#d0126a'],
      ['BITES', 92, 104, '#8af4ff', '#1ec8f0', '#0a86d0'],
    ];
    for (const [lw, col, dy] of [
      [34, INK, 7],
      [34, INK, 0],
      [22, '#ffffff', 0],
      [9, INK, 3],
    ])
      for (const [s, ry, size] of rows) {
        ctx.font = `${size}px "Lilita One", "Trebuchet MS", sans-serif`;
        ctx.lineWidth = lw;
        ctx.strokeStyle = col;
        ctx.strokeText(s, 0, ry + dy);
      }
    for (const [s, ry, size, a, b, c] of rows) {
      ctx.font = `${size}px "Lilita One", "Trebuchet MS", sans-serif`;
      ctx.fillStyle = Art.lin(ctx, 0, ry - 40, 0, ry + 40, [
        [0, a],
        [0.48, b],
        [0.52, mix(b, '#000000', 0.06)],
        [1, c],
      ]);
      ctx.fillText(s, 0, ry);
      const k = (t * 0.35 + ry * 0.002) % 1.6; // a shine that sweeps across now and then
      if (k < 1) {
        const sx = -170 + k * 340;
        ctx.fillStyle = Art.lin(ctx, sx - 30, 0, sx + 30, 12, [
          [0, 'rgba(255,255,255,0)'],
          [0.5, 'rgba(255,255,255,.75)'],
          [1, 'rgba(255,255,255,0)'],
        ]);
        ctx.fillText(s, 0, ry);
      }
    }
    ctx.restore();
  };
  return { num, INK, alert, icon, width, fit, wrap, ribbon, box, card, bar, chip, tint, logo, shade, gloss };
})();
