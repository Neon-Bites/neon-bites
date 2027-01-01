/* =====================================================================
   ART – all placeholder drawing. To use real art, add a PNG path to
   CONFIG.SPRITES with the same id (e.g. 'burger') and Art.food() will
   draw the image instead of the shapes.
   ===================================================================== */
const Art = {
  C: CONFIG.COLORS,
  images: {},

  loadSprites() {
    for (const [id, src] of Object.entries(CONFIG.SPRITES)) {
      const img = new Image();
      img.onload = () => (this.images[id] = img);
      img.src = src;
    }
  },

  rr(ctx, x, y, w, h, r) {           // rounded-rect path
    ctx.beginPath();
    ctx.roundRect ? ctx.roundRect(x, y, w, h, r) : ctx.rect(x, y, w, h);
  },
  panel(ctx, x, y, w, h, r, fill, stroke, glow = 0) {
    ctx.save();
    if (glow) { ctx.shadowColor = stroke; ctx.shadowBlur = glow; }
    this.rr(ctx, x, y, w, h, r);
    ctx.fillStyle = fill; ctx.fill();
    if (stroke) { ctx.lineWidth = 3; ctx.strokeStyle = stroke; ctx.stroke(); }
    ctx.restore();
  },
  circle(ctx, x, y, r, fill, stroke, lw = 3) {
    ctx.beginPath(); ctx.arc(x, y, r, 0, Math.PI * 2);
    if (fill) { ctx.fillStyle = fill; ctx.fill(); }
    if (stroke) { ctx.lineWidth = lw; ctx.strokeStyle = stroke; ctx.stroke(); }
  },
  ellipse(ctx, x, y, rx, ry, fill, stroke, lw = 3) {
    ctx.beginPath(); ctx.ellipse(x, y, rx, ry, 0, 0, Math.PI * 2);
    if (fill) { ctx.fillStyle = fill; ctx.fill(); }
    if (stroke) { ctx.lineWidth = lw; ctx.strokeStyle = stroke; ctx.stroke(); }
  },
  text(ctx, str, x, y, size, color, align = 'center', glow = 0, weight = 800) {
    ctx.save();
    ctx.font = `${weight} ${size}px "Trebuchet MS", "Arial Rounded MT Bold", system-ui, sans-serif`;
    ctx.textAlign = align; ctx.textBaseline = 'middle';
    if (glow) { ctx.shadowColor = color; ctx.shadowBlur = glow; }
    ctx.fillStyle = color; ctx.fillText(str, x, y);
    ctx.restore();
  },
  lerpColor(a, b, t) {
    const pa = parseInt(a.slice(1), 16), pb = parseInt(b.slice(1), 16);
    const ch = s => [(s >> 16) & 255, (s >> 8) & 255, s & 255];
    const A = ch(pa), B = ch(pb);
    return `rgb(${A.map((v, i) => Math.round(v + (B[i] - v) * t)).join(',')})`;
  },
  ring(ctx, x, y, r, p, color) {     // cooking progress ring
    ctx.save();
    ctx.lineWidth = 7; ctx.lineCap = 'round';
    ctx.strokeStyle = '#ffffff22'; ctx.beginPath(); ctx.arc(x, y, r, 0, Math.PI * 2); ctx.stroke();
    ctx.strokeStyle = color; ctx.shadowColor = color; ctx.shadowBlur = 10;
    ctx.beginPath(); ctx.arc(x, y, r, -Math.PI / 2, -Math.PI / 2 + Math.PI * 2 * Math.min(1, p)); ctx.stroke();
    ctx.restore();
  },

  /* Draw any food at (x,y) – centre point. s = scale. opts.cook 0..1, opts.burnt, opts.fill */
  food(ctx, id, x, y, s = 1, opts = {}) {
    const img = this.images[id];
    if (img) { const w = 90 * s; ctx.drawImage(img, x - w / 2, y - w / 2, w, w); return; }
    const C = this.C;
    ctx.save(); ctx.translate(x, y); ctx.scale(s, s);
    switch (id) {
      case 'patty': {
        const col = opts.burnt ? '#1b1210' : this.lerpColor('#ff7b8a', '#7a3d1f', opts.cook ?? 1);
        this.ellipse(ctx, 0, 0, 38, 24, col, C.ink, 4);
        if ((opts.cook ?? 1) > 0.5 && !opts.burnt) {
          ctx.strokeStyle = '#3a1a0c'; ctx.lineWidth = 4;
          for (const dx of [-16, 0, 16]) { ctx.beginPath(); ctx.moveTo(dx - 8, -10); ctx.lineTo(dx + 8, 10); ctx.stroke(); }
        }
        break;
      }
      case 'bun':
        this.ellipse(ctx, 0, 10, 42, 14, '#e9a04f', C.ink, 4);
        break;
      case 'burger': {
        const full = opts.patty !== false;
        this.ellipse(ctx, 0, 22, 42, 13, '#e9a04f', C.ink, 4);             // bottom bun
        if (full) {
          this.ellipse(ctx, 0, 10, 44, 12, '#6b3418', C.ink, 4);           // patty
          ctx.fillStyle = '#ffd23f';                                        // cheese drip
          ctx.beginPath(); ctx.moveTo(-36, 2); ctx.lineTo(36, 2); ctx.lineTo(22, 16); ctx.lineTo(8, 6); ctx.lineTo(-10, 18); ctx.closePath(); ctx.fill();
          this.ellipse(ctx, 0, 0, 44, 7, '#39d65a', null);                  // lettuce
          ctx.beginPath(); ctx.ellipse(0, -4, 42, 30, 0, Math.PI, 0); ctx.closePath();
          ctx.fillStyle = '#f2b05a'; ctx.fill(); ctx.lineWidth = 4; ctx.strokeStyle = C.ink; ctx.stroke();
          ctx.fillStyle = '#fff6d6';
          for (const [sx, sy] of [[-18, -18], [0, -26], [16, -16], [-4, -12], [26, -8]]) { ctx.beginPath(); ctx.ellipse(sx, sy, 3, 2, 0.4, 0, 7); ctx.fill(); }
        }
        break;
      }
      case 'fries': {   // in a carton (on plates / orders) or in the basket while cooking
        const col = opts.burnt ? '#2a1a12' : this.lerpColor('#fff2b0', '#ffb800', opts.cook ?? 1);
        for (let i = 0; i < 7; i++) {
          ctx.save(); ctx.translate(-24 + i * 8, -8); ctx.rotate((i - 3) * 0.08);
          ctx.fillStyle = col; ctx.strokeStyle = C.ink; ctx.lineWidth = 2.5;
          ctx.fillRect(-4, -26, 8, 34); ctx.strokeRect(-4, -26, 8, 34); ctx.restore();
        }
        if (!opts.basket) {
          ctx.beginPath(); ctx.moveTo(-32, -4); ctx.lineTo(32, -4); ctx.lineTo(24, 34); ctx.lineTo(-24, 34); ctx.closePath();
          ctx.fillStyle = C.pink; ctx.fill(); ctx.lineWidth = 4; ctx.strokeStyle = C.ink; ctx.stroke();
          this.text(ctx, '★', 0, 15, 22, C.yellow);
          if (opts.crispy) this.text(ctx, '✦', 26, -30, 20, C.yellow, 'center', 10);
        }
        break;
      }
      case 'ramen': {
        ctx.strokeStyle = '#c98a5a'; ctx.lineWidth = 5; ctx.lineCap = 'round';      // chopsticks
        ctx.beginPath(); ctx.moveTo(10, -10); ctx.lineTo(44, -46); ctx.moveTo(20, -6); ctx.lineTo(52, -38); ctx.stroke();
        this.ellipse(ctx, 0, -4, 44, 14, '#e8913a', C.ink, 4);                        // broth
        this.noodles(ctx, -6, -4, 26, false);
        this.circle(ctx, 16, -8, 9, '#fff6e0', C.ink, 2); this.circle(ctx, 16, -8, 4.5, '#ffb800');   // egg
        ctx.fillStyle = '#1f4a2c'; ctx.fillRect(-36, -18, 12, 18);                    // nori
        ctx.beginPath(); ctx.moveTo(-44, -4); ctx.lineTo(44, -4); ctx.quadraticCurveTo(40, 34, 0, 34); ctx.quadraticCurveTo(-40, 34, -44, -4);
        ctx.fillStyle = C.pink; ctx.fill(); ctx.lineWidth = 4; ctx.strokeStyle = C.ink; ctx.stroke();
        ctx.strokeStyle = '#ffffff'; ctx.lineWidth = 3; ctx.beginPath(); ctx.moveTo(-30, 14); ctx.lineTo(30, 14); ctx.stroke();
        break;
      }
      case 'soda': {
        const fill = opts.fill ?? 1;
        ctx.beginPath(); ctx.moveTo(-24, -30); ctx.lineTo(24, -30); ctx.lineTo(18, 34); ctx.lineTo(-18, 34); ctx.closePath();
        ctx.fillStyle = '#ffffff30'; ctx.fill();
        ctx.save(); ctx.clip();
        ctx.fillStyle = C.cyan; ctx.fillRect(-30, 34 - 64 * fill, 60, 64 * fill);
        ctx.restore();
        ctx.lineWidth = 4; ctx.strokeStyle = C.ink; ctx.stroke();
        if (fill >= 1) {
          this.rr(ctx, -27, -36, 54, 9, 4); ctx.fillStyle = C.pink; ctx.fill(); ctx.stroke();
          ctx.strokeStyle = C.yellow; ctx.lineWidth = 5; ctx.beginPath(); ctx.moveTo(6, -36); ctx.lineTo(14, -56); ctx.stroke();
        }
        break;
      }
    }
    ctx.restore();
  },

  noodles(ctx, x, y, r, soggy) {
    ctx.save(); ctx.strokeStyle = soggy ? '#d9cfa0' : '#ffe680'; ctx.lineWidth = 3;
    for (let k = 0; k < 3; k++) {
      ctx.beginPath();
      for (let i = 0; i <= 12; i++) { const px = x - r + (2 * r) * i / 12, py = y - 6 + k * 6 + Math.sin(i * 1.4 + k) * 4; i ? ctx.lineTo(px, py) : ctx.moveTo(px, py); }
      ctx.stroke();
    }
    ctx.restore();
  },

  /* A customer (placeholder person). mood: happy | ok | worried | angry */
  person(ctx, x, y, look, mood, t) {
    const C = this.C;
    ctx.save(); ctx.translate(x, y);
    this.ellipse(ctx, 0, 92, 46, 10, '#00000055');
    this.panel(ctx, -42, 26, 84, 70, 26, look.shirt, C.ink);           // body
    ctx.lineWidth = 3; ctx.strokeStyle = C.ink; ctx.stroke();
    this.circle(ctx, 0, -10, 40, look.skin, C.ink, 4);                  // head
    ctx.fillStyle = look.hair;                                          // hair
    ctx.beginPath(); ctx.arc(0, -14, 41, Math.PI * 1.05, Math.PI * 1.95); ctx.closePath(); ctx.fill();
    if (look.cap) { this.panel(ctx, -40, -52, 80, 18, 8, look.cap, C.ink); this.panel(ctx, 10, -40, 46, 9, 4, look.cap, C.ink); }
    const eyeY = -6;
    ctx.fillStyle = C.ink;
    if (mood === 'happy') {
      ctx.lineWidth = 4; ctx.strokeStyle = C.ink;
      for (const ex of [-14, 14]) { ctx.beginPath(); ctx.arc(ex, eyeY + 3, 6, Math.PI * 1.1, Math.PI * 1.9); ctx.stroke(); }
    } else {
      for (const ex of [-14, 14]) { ctx.beginPath(); ctx.arc(ex, eyeY, 5, 0, 7); ctx.fill(); }
      if (mood === 'angry') {
        ctx.lineWidth = 4; ctx.strokeStyle = C.ink;
        ctx.beginPath(); ctx.moveTo(-22, -20); ctx.lineTo(-8, -14); ctx.moveTo(22, -20); ctx.lineTo(8, -14); ctx.stroke();
      }
    }
    ctx.lineWidth = 4; ctx.strokeStyle = C.ink; ctx.beginPath();
    if (mood === 'happy') ctx.arc(0, 8, 11, 0.15 * Math.PI, 0.85 * Math.PI);
    else if (mood === 'ok') { ctx.moveTo(-8, 14); ctx.lineTo(8, 14); }
    else ctx.arc(0, 22, 9, 1.2 * Math.PI, 1.8 * Math.PI);
    ctx.stroke();
    if (mood === 'angry' && Math.sin(t * 12) > 0) this.text(ctx, '💢', 34, -44, 26, C.red);
    ctx.restore();
  },
};
