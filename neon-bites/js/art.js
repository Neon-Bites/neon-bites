/* =====================================================================
   ART – small drawing helpers: rounded boxes, panels, circles, colours.
   The food, people and kitchens are drawn in skin.js, realism.js and sprites.js.
   ===================================================================== */
const Art = {
  rr(ctx, x, y, w, h, r) {
    // rounded-rect path
    ctx.beginPath();
    ctx.roundRect ? ctx.roundRect(x, y, w, h, r) : ctx.rect(x, y, w, h);
  },
  panel(ctx, x, y, w, h, r, fill, stroke, glow = 0) {
    ctx.save();
    if (glow) {
      ctx.shadowColor = stroke;
      ctx.shadowBlur = glow;
    }
    this.rr(ctx, x, y, w, h, r);
    ctx.fillStyle = fill;
    ctx.fill();
    if (stroke) {
      ctx.lineWidth = 3;
      ctx.strokeStyle = stroke;
      ctx.stroke();
    }
    ctx.restore();
  },
  circle(ctx, x, y, r, fill, stroke, lw = 3) {
    ctx.beginPath();
    ctx.arc(x, y, r, 0, Math.PI * 2);
    if (fill) {
      ctx.fillStyle = fill;
      ctx.fill();
    }
    if (stroke) {
      ctx.lineWidth = lw;
      ctx.strokeStyle = stroke;
      ctx.stroke();
    }
  },
  ellipse(ctx, x, y, rx, ry, fill, stroke, lw = 3) {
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
  },
  lerpColor(a, b, t) {
    const pa = parseInt(a.slice(1), 16),
      pb = parseInt(b.slice(1), 16);
    const ch = s => [(s >> 16) & 255, (s >> 8) & 255, s & 255];
    const A = ch(pa),
      B = ch(pb);
    return `rgb(${A.map((v, i) => Math.round(v + (B[i] - v) * t)).join(',')})`;
  },
  ring(ctx, x, y, r, p, color) {
    // cooking progress ring
    ctx.save();
    ctx.lineWidth = 7;
    ctx.lineCap = 'round';
    ctx.strokeStyle = '#ffffff22';
    ctx.beginPath();
    ctx.arc(x, y, r, 0, Math.PI * 2);
    ctx.stroke();
    ctx.strokeStyle = color;
    ctx.shadowColor = color;
    ctx.shadowBlur = 10;
    ctx.beginPath();
    ctx.arc(x, y, r, -Math.PI / 2, -Math.PI / 2 + Math.PI * 2 * Math.min(1, p));
    ctx.stroke();
    ctx.restore();
  },
};
