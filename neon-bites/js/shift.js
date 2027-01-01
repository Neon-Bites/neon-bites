/* =====================================================================
   SHIFT EXTRAS – what makes every shift a bit different:
   - a CHALLENGE with a reward,
   - the secret FOOD CRITIC, whose review counts five times,
   - decorations that show what people think of your restaurant.
   Only switched on by App.startLevel, so the tutorial stays simple.
   ===================================================================== */
const Shift = {
  CRITIC: { fromLevel: 3, reviews: 5 },
  CHALLENGES: [
    {
      key: 'happy',
      text: n => `Get ${n} five-star comments`,
      need: lv => 3 + Math.min(5, Math.floor(lv / 3)),
      now: g => g.reviews.filter(r => r.stars >= 4.5).length,
    },
    { key: 'burn', text: () => CONFIG.ruin().task, last: g => g.burnt === 0 && g.served >= 6 },
    { key: 'combo', text: n => `Reach combo x${n}`, need: lv => (lv < 4 ? 1.2 : lv < 9 ? 1.4 : 1.6), now: g => g.bestMult },
    { key: 'stay', text: () => 'Nobody walks out', last: g => g.lost === 0 && g.served >= 6 },
    { key: 'fever', text: n => (n > 1 ? `Start FEVER ${n} times` : 'Start FEVER once'), need: lv => (lv < 6 ? 1 : 2), now: g => g.fevers },
    { key: 'serve', text: n => `Serve ${n} customers`, need: lv => 10 + Math.min(10, lv), now: g => g.served },
  ],
  reward: lv => Math.min(100, 15 + lv * 5),

  /* a real shift starts: pick the challenge (always the same one for the same level) and when the critic comes */
  begin(game) {
    const lv = game.level,
      C = this.CHALLENGES[(lv - 1 + CONFIG.shopOrder(Save.data.shop)) % this.CHALLENGES.length],
      n = C.need ? C.need(lv) : 0;
    game.challenge = { key: C.key, text: C.text(n), n, reward: this.reward(lv), done: false };
    game.criticT = lv >= this.CRITIC.fromLevel ? game.time * (0.35 + Math.random() * 0.3) : 0; // comes when this much time is left
  },
  kind(game) {
    return this.CHALLENGES.find(c => c.key === game.challenge.key);
  },
  win(game) {
    const c = game.challenge;
    c.done = true;
    Awards.add('challenges');
    Save.data.coins += c.reward;
    Sfx.play('award');
    if (!game.over) FX.float(`CHALLENGE DONE!  +${CONFIG.CURRENCY}${c.reward}`, CONFIG.W / 2, 330, '#b8ff7a', 30, 2.4);
  },
  check(game) {
    const c = game.challenge;
    if (!c || c.done) return;
    const k = this.kind(game);
    if (k.now && k.now(game) >= c.n) this.win(game);
  },
  finish(game) {
    const c = game.challenge;
    if (!c || c.done) return;
    const k = this.kind(game);
    if (k.last && k.last(game)) this.win(game);
  },

  /* ---------- the critic ---------- */
  arrive(game, c) {
    if (!game.criticT || game.time > game.criticT) return;
    game.criticT = 0;
    c.critic = true;
    c.reg = { name: '???' };
    c.hearts = 0;
    Sfx.play('critic');
    FX.float('Someone is taking notes...', CONFIG.W / 2, 330, '#ffffff', 25, 2.4);
  },
  verdict(game, c, stars) {
    if (stars >= 4) {
      Awards.add('critic');
      Secrets.clue('FIVESTAR');
      const gift = 2 * this.reward(game.level);
      Save.data.coins += gift;
      Sfx.play('win');
      FX.float(`THE FOOD CRITIC LOVED IT!  +${CONFIG.CURRENCY}${gift}`, CONFIG.W / 2, 330, '#ffe14d', 29, 2.8);
    } else
      FX.float(
        stars >= 2.7 ? 'THE FOOD CRITIC: "It was fine."' : 'THE FOOD CRITIC HATED IT!',
        CONFIG.W / 2,
        330,
        stars >= 2.7 ? '#ffffff' : '#ff8a7a',
        29,
        2.8,
      );
  },
  /* notebook and pencil: the only clue (in the customer's own units) */
  drawNotes(ctx, x, y, t) {
    ctx.save();
    ctx.translate(x + 62, y + 34);
    ctx.rotate(0.12);
    Art.rr(ctx, -19, -25, 38, 50, 5);
    ctx.fillStyle = '#ffffff';
    ctx.fill();
    ctx.lineWidth = 4;
    ctx.strokeStyle = GUI.INK;
    ctx.stroke();
    Art.rr(ctx, -19, -25, 38, 12, 5);
    ctx.fillStyle = '#f0423a';
    ctx.fill();
    ctx.stroke();
    ctx.beginPath();
    for (const k of [-4, 5, 14]) {
      ctx.moveTo(-11, k);
      ctx.lineTo(k === 14 ? 2 : 11, k);
    }
    ctx.lineWidth = 3;
    ctx.strokeStyle = '#9ab0c8';
    ctx.stroke();
    ctx.translate(12 + 5 * Math.sin(t * 9), 8);
    ctx.rotate(0.6);
    Art.rr(ctx, -4, -26, 8, 26, 2);
    ctx.fillStyle = '#ffc81e';
    ctx.fill();
    ctx.lineWidth = 3;
    ctx.strokeStyle = GUI.INK;
    ctx.stroke();
    ctx.beginPath();
    ctx.moveTo(-4, 0);
    ctx.lineTo(4, 0);
    ctx.lineTo(0, 8);
    ctx.closePath();
    ctx.fillStyle = GUI.INK;
    ctx.fill();
    ctx.restore();
  },

  /* ---------- the place looks as good as its name ---------- */
  decor(ctx, t, night) {
    const at = Reviews.tier().at,
      W = CONFIG.W,
      ex = Math.max(0, CONFIG.VIEW.x);
    if (at >= 3.7 && night < 1) {
      const y = x => 53 + 13 * Math.abs(Math.sin((x / 192) * Math.PI)),
        gold = at >= 4.4,
        n = Math.ceil(ex / 32),
        cols = ['#ff4f86', '#ffd23f', '#4cc832', '#2aa8f0', '#a86af0'];
      ctx.save();
      ctx.globalAlpha = 1 - night;
      ctx.beginPath();
      for (let i = -n * 2; i <= 60 + n * 2; i++) ctx.lineTo(i * 16, y(i * 16));
      ctx.lineWidth = 3;
      ctx.strokeStyle = GUI.INK;
      ctx.stroke();
      for (let i = -n; i < 30 + n; i++) {
        const x = 16 + i * 32,
          q = y(x);
        if (gold && i % 2 === 0) GUI.icon(ctx, 'star', x, q + 10, 11 + Math.sin(t * 4 + i));
        else {
          ctx.beginPath();
          ctx.moveTo(x - 9, q);
          ctx.lineTo(x + 9, q);
          ctx.lineTo(x, q + 19);
          ctx.closePath();
          ctx.fillStyle = cols[(i + 100) % 5];
          ctx.fill();
          ctx.lineWidth = 2;
          ctx.stroke();
        }
      }
      ctx.restore();
    }
    if (at < 2.7) {
      // dusty corners
      for (const s of at < 1.9 ? [-1, 1] : [1]) {
        const x = s > 0 ? W + ex : -ex;
        ctx.beginPath();
        for (const r of [22, 42, 62]) {
          ctx.moveTo(x - s * r, 50);
          ctx.quadraticCurveTo(x - s * r * 0.45, 50 + r * 0.45, x, 50 + r);
        }
        for (const [a, b] of [
          [72, 12],
          [50, 50],
          [12, 72],
        ]) {
          ctx.moveTo(x, 50);
          ctx.lineTo(x - s * a, 50 + b);
        }
        ctx.lineWidth = 3;
        ctx.strokeStyle = 'rgba(255,255,255,.95)';
        ctx.stroke();
      }
    }
  },
  /* and flies buzz over the counter of a place everyone avoids */
  flies(ctx, t) {
    if (Reviews.tier().at >= 1.9) return;
    for (let i = 0; i < 3; i++) {
      const x = 480 + 330 * Math.sin(t * (0.5 + i * 0.13) + i * 2) + 14 * Math.sin(t * 9 + i),
        y = 262 + 34 * Math.sin(t * (0.9 + i * 0.2) + i);
      ctx.fillStyle = 'rgba(255,255,255,.8)';
      for (const s of [-1, 1]) {
        ctx.beginPath();
        ctx.ellipse(x + s * 4, y - 4, 5, 2.6 + Math.sin(t * 60), s * 0.5, 0, 7);
        ctx.fill();
      }
      ctx.beginPath();
      ctx.arc(x, y, 4, 0, 7);
      ctx.fillStyle = '#2a1a10';
      ctx.fill();
    }
  },
};
