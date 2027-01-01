/* =====================================================================
   NEON – the sun goes down during every shift. For the last 30 seconds the
   beach lights up: Neon Rush, when everything sells for more.
   Also the seagull that swoops in to steal food.
   ===================================================================== */
CONFIG.RUSH = { time: 30, pay: 1.5 };
CONFIG.GULL = { fromLevel: 2, first: [16, 30], every: [24, 40], flight: 4, reward: 5 };

const Neon = (() => {
  const P = '#ff3fa8',
    B = '#35e6ff',
    Y = '#ffe14d',
    G = '#5dff8a';
  /* a glowing tube along a path: wide faint strokes, then a white core */
  const tube = (c, path, col, w = 3) => {
    c.lineCap = c.lineJoin = 'round';
    for (const [k, a] of [
      [6, 0.1],
      [4, 0.16],
      [2.4, 0.35],
      [1.3, 1],
    ]) {
      c.beginPath();
      path(c);
      c.globalAlpha = a;
      c.lineWidth = w * k;
      c.strokeStyle = col;
      c.stroke();
    }
    c.beginPath();
    path(c);
    c.globalAlpha = 0.9;
    c.lineWidth = w * 0.45;
    c.strokeStyle = '#ffffff';
    c.stroke();
    c.globalAlpha = 1;
  };
  const text = (c, s, x, y, size, col) => {
    c.font = `${size}px "Lilita One", "Trebuchet MS", sans-serif`;
    c.textAlign = 'center';
    c.textBaseline = 'middle';
    c.lineJoin = 'round';
    for (const [w, a] of [
      [14, 0.12],
      [9, 0.2],
      [5, 0.45],
    ]) {
      c.globalAlpha = a;
      c.lineWidth = w;
      c.strokeStyle = col;
      c.strokeText(s, x, y);
    }
    c.globalAlpha = 1;
    c.lineWidth = 2.5;
    c.strokeStyle = col;
    c.strokeText(s, x, y);
    c.fillStyle = '#ffffff';
    c.fillText(s, x, y);
  };
  /* The still parts are painted once and reused, so the night costs next to nothing on a phone. */
  const S = 1.5,
    sheet = (h, f) => {
      const cv = document.createElement('canvas');
      cv.width = CONFIG.W * S;
      cv.height = h * S;
      const c = cv.getContext('2d');
      c.scale(S, S);
      f(c);
      return cv;
    };
  let nightSky = null,
    tubes = null;
  const paintSky = im =>
    sheet(258, c => {
      c.drawImage(im, 0, 0, CONFIG.W, 258);
      c.globalCompositeOperation = 'multiply';
      c.fillStyle = Art.lin(c, 0, 0, 0, 258, [
        [0, '#2a1a7a'],
        [0.45, '#6a3ac0'],
        [1, '#8a5ad0'],
      ]);
      c.fillRect(0, 0, CONFIG.W, 258);
      c.globalCompositeOperation = 'source-over';
      Art.circle(c, 716, 82, 15, '#fff6cf');
      Art.circle(c, 722, 78, 12, '#3a2496');
      for (const [x, m, col] of [
        [52, 1, G],
        [908, -1, P],
      ]) {
        // palm trees
        c.save();
        c.translate(x, 232);
        c.scale(m, 1);
        tube(
          c,
          c => {
            c.moveTo(0, 0);
            c.quadraticCurveTo(16, -50, 2, -104);
          },
          Y,
        );
        for (const [dx, dy, bx, by] of [
          [-40, -88, -24, -124],
          [-34, -122, -16, -136],
          [40, -88, 26, -126],
          [36, -124, 20, -138],
        ])
          tube(
            c,
            c => {
              c.moveTo(2, -104);
              c.quadraticCurveTo(bx, by, dx, dy);
            },
            col,
          );
        c.restore();
      }
    });
  const paintTubes = () =>
    sheet(60, c => {
      tube(
        c,
        c => {
          c.moveTo(0, 15);
          c.lineTo(CONFIG.W, 15);
        },
        P,
        3.5,
      );
      tube(
        c,
        c => {
          c.moveTo(0, 45);
          c.lineTo(CONFIG.W, 45);
        },
        B,
        3,
      );
    });
  const strip = (ctx, k, f) => {
    ctx.save();
    ctx.globalAlpha = k;
    f();
    ctx.restore();
  };
  return {
    P,
    B,
    Y,
    G,
    tube,
    text,
    /* dusk, night: 0..1 */
    sky(ctx, t, dusk, night) {
      CONFIG.cover(ctx, 150, () => this.paintedSky(ctx, t, dusk, night));
    },
    paintedSky(ctx, t, dusk, night) {
      const W = CONFIG.W,
        H = 258;
      if (dusk > 0)
        strip(ctx, dusk * (1 - night), () => {
          ctx.globalCompositeOperation = 'multiply';
          ctx.fillStyle = Art.lin(ctx, 0, 0, 0, H, [
            [0, '#ff9a86'],
            [0.45, '#ffb45e'],
            [1, '#ffcf9a'],
          ]);
          ctx.fillRect(0, 0, W, H);
        });
      if (night <= 0) return;
      const im = Art.img('beach');
      if (!nightSky && im) nightSky = paintSky(im);
      strip(ctx, night, () => {
        if (nightSky) ctx.drawImage(nightSky, 0, 0, W, H);
        else {
          ctx.fillStyle = 'rgba(50,30,130,.7)';
          ctx.fillRect(0, 0, W, H);
        }
      });
      strip(ctx, night, () => {
        ctx.fillStyle = '#ffffff';
        for (let i = 0; i < 40; i++) {
          ctx.globalAlpha = night * (0.4 + 0.6 * Math.abs(Math.sin(t * 1.5 + i * 2.1)));
          ctx.fillRect((i * 137.5) % W, 50 + ((i * 23) % 52), 2, 2);
        }
        [P, B, Y, G].forEach((col, i) => {
          for (let j = 0; j < 5; j++) {
            ctx.globalAlpha = night * 0.4 * (0.6 + 0.4 * Math.sin(t * 3 + i + j));
            ctx.fillStyle = col;
            const w = 46 - j * 6;
            ctx.fillRect(210 + i * 180 - w / 2 + Math.sin(t * 2 + j) * 5, 118 + j * 9, w, 3);
          }
        }); // neon on the water
      });
    },
    /* the kitchen gets its light from the sky: golden when the sun is low */
    sunset(ctx, k) {
      if (k > 0)
        strip(ctx, k * 0.6, () => {
          const V = CONFIG.VIEW;
          ctx.globalCompositeOperation = 'multiply';
          ctx.fillStyle = Art.lin(ctx, 0, 252, 0, CONFIG.H, [
            [0, '#ffb878'],
            [1, '#ffd2a0'],
          ]);
          ctx.fillRect(-V.x, 252, CONFIG.W + 2 * V.x, CONFIG.H - 252 + V.y);
        });
    },
    /* over the kitchen: cooler light, glowing tubes, a string of bulbs and the sign */
    glow(ctx, t, night) {
      if (night <= 0) return;
      if (!tubes) tubes = paintTubes();
      const W = CONFIG.W,
        V = CONFIG.VIEW,
        FW = W + 2 * V.x;
      strip(ctx, night, () => {
        ctx.fillStyle = 'rgba(58,28,140,.24)';
        ctx.fillRect(-V.x, 252, FW, CONFIG.H - 252 + V.y);
      });
      strip(ctx, night * (0.92 + 0.08 * Math.sin(t * 9)), () => {
        ctx.drawImage(tubes, 0, 0, W * S, 30 * S, -V.x, 236, FW, 30);
        ctx.drawImage(tubes, 0, 30 * S, W * S, 30 * S, -V.x, 363, FW, 30);
      });
    },
    bulbs(ctx, t, night) {
      if (night <= 0) return;
      const W = CONFIG.W,
        out = Math.ceil(CONFIG.VIEW.x / 40);
      strip(ctx, night, () => {
        const y = x => 53 + 8 * Math.abs(Math.sin((x / W) * Math.PI * 4));
        ctx.beginPath();
        for (let x = -out * 40; x <= W + out * 40; x += 20) ctx.lineTo(x, y(x));
        ctx.lineWidth = 2;
        ctx.strokeStyle = '#2a1650';
        ctx.stroke();
        for (let i = -out; i < 24 + out; i++) {
          const x = 20 + i * 40;
          if (Math.abs(x - W / 2) < 112) continue;
          const col = [P, B, Y, G][(i + 40) % 4],
            on = 0.65 + 0.35 * Math.sin(t * 5 + i * 1.6);
          ctx.globalAlpha = night * on * 0.35;
          Art.circle(ctx, x, y(x) + 5, 10, col);
          ctx.globalAlpha = night;
          Art.circle(ctx, x, y(x) + 5, 4, col, '#ffffff', 1);
        }
        Art.rr(ctx, W / 2 - 100, 47, 200, 20, 10);
        ctx.fillStyle = 'rgba(34,14,74,.92)';
        ctx.fill();
        ctx.lineWidth = 2;
        ctx.strokeStyle = B;
        ctx.stroke();
        text(ctx, `NEON RUSH  +${Math.round((CONFIG.RUSH.pay - 1) * 100)}% PAY`, W / 2, 57.5, 13.5, P);
      });
    },
  };
})();

/* A cheeky seagull. It only goes for finished food on plates; tap it to shoo it off. */
class Gull {
  constructor(plate) {
    this.side = plate.x < CONFIG.W / 2 ? 1 : -1;
    this.sx = this.x = this.side > 0 ? CONFIG.W + 60 + CONFIG.VIEW.x : -60 - CONFIG.VIEW.x;
    this.sy = this.y = 110;
    this.plate = plate;
    this.t = 0;
    this.state = 'in';
    this.dir = -this.side;
  }
  static food(p) {
    return p.dish && p.dish.patty !== false && !p.dish.grab;
  }
  hit(x, y) {
    return this.state === 'in' && Math.hypot(x - this.x, y - this.y) < 46;
  }
  shoo(game) {
    Awards.add('gulls');
    if (Awards.stat('gulls') >= Secrets.GULLS) Secrets.clue('BIRDBRAIN');
    this.state = 'out';
    this.vy = -260;
    this.vx = this.dir * -330;
    this.dir *= -1;
    const r = CONFIG.GULL.reward * (game.twist === 'gulls' ? 3 : 1);
    game.earned += r;
    Save.data.coins += r;
    Save.write();
    Sfx.play('gull');
    FX.puff(this.x, this.y, '#ffffff', 6, 6, 30);
    FX.coins(this.x, this.y, 80, 27, 2);
    FX.float(`SHOO! +${CONFIG.CURRENCY}${r}`, this.x, this.y - 30, '#5dff8a', 26);
  }
  update(dt, game) {
    this.t += dt;
    if (this.state === 'out') {
      this.x += this.vx * dt;
      this.y += this.vy * dt;
      return;
    }
    if (!Gull.food(this.plate) && game.twist !== 'gulls') {
      // already served: look for another plate, or give up
      const p = game.plates.find(Gull.food);
      if (!p) {
        this.state = 'out';
        this.vx = this.dir * 260;
        this.vy = -200;
        return;
      }
      this.plate = p;
    }
    const k = Math.min(1, this.t / CONFIG.GULL.flight),
      tx = this.plate.x,
      ty = this.plate.y - 34;
    this.x = this.sx + (tx - this.sx) * Math.min(1, k * 1.25);
    this.y = this.sy + (ty - this.sy) * Math.max(0, (k - 0.55) / 0.45) + Math.sin(this.t * 4) * 7;
    if (k >= 1) {
      this.state = 'out';
      this.vx = this.dir * 300;
      this.vy = -230;
      if (!Gull.food(this.plate)) return;
      this.loot = this.plate.dish;
      this.plate.dish = null;
      Sfx.play('gull');
      FX.float('STOLEN!', tx, ty - 20, '#ff5a4a', 28);
      game.stolen++;
    }
  }
  get gone() {
    return (
      this.state === 'out' && (this.y < -80 - CONFIG.VIEW.y || this.x < -120 - CONFIG.VIEW.x || this.x > CONFIG.W + 120 + CONFIG.VIEW.x)
    );
  }
  draw(ctx, t) {
    const I = GUI.INK,
      flap = Math.sin(this.t * (this.state === 'in' ? 13 : 22)),
      S = (f, w = 3) => {
        ctx.lineWidth = w;
        ctx.strokeStyle = I;
        ctx.stroke();
        ctx.fillStyle = f;
        ctx.fill();
      };
    ctx.save();
    ctx.translate(this.x, this.y);
    ctx.lineJoin = ctx.lineCap = 'round';
    if (this.loot) Art.food(ctx, this.loot.id, 0, 30, 0.6, { tops: this.loot.tops });
    ctx.scale(this.dir, 1);
    ctx.rotate(this.state === 'in' ? 0.08 : -0.25);
    const wing = (x, far) => {
      ctx.save();
      ctx.translate(x, -6);
      ctx.rotate(-0.25 - flap * 0.75);
      ctx.beginPath();
      ctx.moveTo(-12, 4);
      ctx.quadraticCurveTo(-26, -26, -40, -40);
      ctx.quadraticCurveTo(-4, -40, 13, 2);
      ctx.closePath();
      S(far ? '#a9b4c4' : '#cfd8e4');
      ctx.beginPath();
      ctx.moveTo(-40, -40);
      ctx.lineTo(-27, -26);
      ctx.lineTo(-22, -38.5);
      ctx.closePath();
      ctx.fillStyle = '#3a4252';
      ctx.fill();
      ctx.restore();
    };
    wing(6, true);
    ctx.beginPath();
    ctx.moveTo(-22, 2);
    ctx.lineTo(-42, -4);
    ctx.lineTo(-40, 8);
    ctx.closePath();
    S('#e8eef6'); // tail
    ctx.beginPath();
    ctx.ellipse(0, 3, 27, 15, 0, 0, 7);
    S('#ffffff');
    ctx.beginPath();
    ctx.arc(24, -9, 13, 0, 7);
    S('#ffffff');
    ctx.beginPath();
    ctx.ellipse(13, -1, 11, 9, 0, 0, 7);
    ctx.fillStyle = '#ffffff';
    ctx.fill();
    ctx.beginPath();
    ctx.moveTo(34, -13);
    ctx.quadraticCurveTo(52, -10, 51, 1);
    ctx.quadraticCurveTo(42, -3, 34, -4);
    ctx.closePath();
    S('#ffa51e');
    ctx.fillStyle = I;
    ctx.beginPath();
    ctx.arc(27, -11, 3.2, 0, 7);
    ctx.fill();
    ctx.fillStyle = '#ffffff';
    ctx.beginPath();
    ctx.arc(28, -12, 1.1, 0, 7);
    ctx.fill();
    ctx.beginPath();
    ctx.moveTo(20, -18);
    ctx.lineTo(31, -14.5);
    ctx.lineWidth = 3;
    ctx.strokeStyle = I;
    ctx.stroke(); // cheeky eyebrow
    ctx.beginPath();
    ctx.ellipse(-2, 9, 18, 5, 0, 0, 7);
    ctx.fillStyle = 'rgba(150,170,200,.35)';
    ctx.fill();
    wing(-3);
    ctx.restore();
    if (this.state === 'in') {
      const q = 1 + 0.08 * Math.sin(t * 10);
      ctx.save();
      ctx.translate(this.x, this.y - 50);
      ctx.scale(q, q);
      Art.rr(ctx, -34, -12, 68, 24, 12);
      ctx.fillStyle = GUI.gloss(ctx, '#f0302a', -12, 24);
      ctx.fill();
      ctx.lineWidth = 3;
      ctx.strokeStyle = I;
      ctx.stroke();
      Art.text(ctx, 'TAP ME!', 0, 0.5, 15, '#ffffff', 'center', 3, 900);
      ctx.restore();
    }
  }
}
