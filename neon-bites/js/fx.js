/* =====================================================================
   FX – particles (steam, smoke, coins), floating text, screen shake, flash.
   ===================================================================== */
const FX = {
  parts: [],
  texts: [],
  shake: 0,
  flash: 0,
  flashColor: '#ff3b3b',
  live: 0, // live: seconds that went by in the game since the last picture (0 while paused)

  reset() {
    this.parts = [];
    this.texts = [];
    this.shake = 0;
    this.flash = 0;
  },

  puff(x, y, color, n = 1, size = 10, up = 40) {
    for (let i = 0; i < n; i++) {
      this.parts.push({
        x: x + (Math.random() - 0.5) * 30,
        y,
        vx: (Math.random() - 0.5) * 20,
        vy: -up - Math.random() * 30,
        life: 0,
        max: 0.9 + Math.random() * 0.5,
        size: size + Math.random() * 8,
        color,
        kind: 'puff',
      });
    }
  },
  coins(fromX, fromY, toX, toY, n = 6) {
    for (let i = 0; i < n; i++) {
      this.parts.push({
        x: fromX + (Math.random() - 0.5) * 40,
        y: fromY + (Math.random() - 0.5) * 20,
        sx: 0,
        sy: 0,
        tx: toX,
        ty: toY,
        life: -i * 0.05,
        max: 0.7,
        kind: 'coin',
      });
    }
  },
  /* hearts that float up around a happy customer */
  hearts(x, y, n) {
    for (let i = 0; i < n; i++)
      this.parts.push({
        x: x + (i % 2 ? 1 : -1) * (40 + Math.random() * 22),
        y: y + Math.random() * 40,
        vx: (Math.random() - 0.5) * 14,
        vy: -26 - Math.random() * 22,
        life: -i * 0.09,
        max: 1,
        size: 7 + Math.random() * 4,
        kind: 'heart',
      });
  },
  float(str, x, y, color = CONFIG.COLORS.yellow, size = 34, max = 1.2) {
    this.texts.push({ str, x, y, color, size, life: 0, max });
  },
  burnHit() {
    this.shake = 14;
    this.flash = 0.55;
    this.flashColor = CONFIG.COLORS.red;
  },

  update(dt) {
    this.live += dt;
    this.shake = Math.max(0, this.shake - dt * 40);
    this.flash = Math.max(0, this.flash - dt * 1.5);
    for (const p of this.parts) {
      p.life += dt;
      if (p.kind === 'puff') {
        p.x += p.vx * dt;
        p.y += p.vy * dt;
      } else if (p.kind === 'heart') {
        p.x += p.vx * dt;
        p.y += p.vy * dt;
      } else if (p.kind === 'coin' && p.life > 0) {
        if (!p.sx) {
          p.sx = p.x;
          p.sy = p.y;
        }
        const k = Math.min(1, p.life / p.max),
          e = k * k;
        p.x = p.sx + (p.tx - p.sx) * e;
        p.y = p.sy + (p.ty - p.sy) * e - Math.sin(k * Math.PI) * 80;
      }
    }
    this.parts = this.parts.filter(p => p.life < p.max);
    for (const t of this.texts) {
      t.life += dt;
      t.y -= (60 / t.max) * dt;
    }
    this.texts = this.texts.filter(t => t.life < t.max);
  },

  draw(ctx) {
    this.live = 0;
    const big = CONFIG.folkZoom();
    for (const p of this.parts) {
      const k = Math.max(0, p.life / p.max);
      if (p.kind === 'puff') {
        ctx.globalAlpha = (1 - k) * 0.7;
        Art.puff(ctx, p.x, CONFIG.lift(p.y), p.size * (1 + k) * big, p.color);
      } else if (p.kind === 'heart') {
        ctx.globalAlpha = p.life > 0 ? Math.min(1, (1 - k) * 2) : 0;
        GUI.icon(ctx, 'heart', p.x, CONFIG.lift(p.y), p.size * big);
      } else if (p.life > 0) {
        ctx.globalAlpha = 1;
        GUI.icon(ctx, 'coin', p.x, CONFIG.lift(p.y), 14 * big);
      }
    }
    ctx.globalAlpha = 1;
    for (const t of this.texts) {
      ctx.globalAlpha = 1 - Math.max(0, (t.life - t.max + 0.6) / 0.6);
      Art.text(ctx, t.str, t.x, CONFIG.lift(t.y), t.size * CONFIG.barZoom(), t.color, 'center', 14);
    }
    ctx.globalAlpha = 1;
  },
  drawFlash(ctx) {
    if (this.flash <= 0) return;
    ctx.globalAlpha = this.flash * 0.5;
    ctx.fillStyle = this.flashColor;
    CONFIG.fill(ctx);
    ctx.globalAlpha = 1;
  },
};
