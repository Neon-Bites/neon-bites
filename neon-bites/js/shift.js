/* =====================================================================
   SHIFT EXTRAS – what makes every shift a bit different:
   - a CHALLENGE with a reward,
   - sometimes the FOOD CRITIC or the BOSS, who judge the food and the time, and whose review counts five times,
   - decorations that show what people think of your restaurant.
   Only switched on by App.startLevel, so the tutorial stays simple.
   ===================================================================== */
const Shift = {
  CRITIC: { fromLevel: 3, chance: 0.6, reviews: 5, inTime: 0.4 }, // inTime: this much of their patience must be left
  FACE: 92, // img/person92 and 93
  VIPS: [
    { name: 'FOOD CRITIC', who: 'The food critic', here: 'THE FOOD CRITIC IS HERE!' },
    { name: 'THE BOSS', who: 'The boss', here: 'THE BOSS IS HERE!' },
  ],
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
    game.criticT = lv >= this.CRITIC.fromLevel && Math.random() < this.CRITIC.chance ? game.time * (0.35 + Math.random() * 0.3) : 0; // comes when this much time is left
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

  /* ---------- the food critic and the boss ----------
     They want two things: good food (not reheated, not cold) and to be served in time. The line on their patience bar
     shows until when that is. */
  arrive(game, c) {
    if (!game.criticT || game.time > game.criticT) return;
    if (c.order.every(o => o.id === 'soda')) return; // the next one: a drink says nothing about your cooking
    game.criticT = 0;
    this.makeVip(c, Math.floor(Math.random() * this.VIPS.length));
    Sfx.play('critic');
    FX.float(c.reg.here, CONFIG.W / 2, 318, '#ffe14d', 34, 2.6);
    FX.float('Serve good food, and in time!', CONFIG.W / 2, 352, '#ffffff', 22, 2.6);
  },
  makeVip(c, i) {
    c.critic = true;
    c.who = this.FACE + i;
    c.look.who = this.FACE + i;
    c.reg = this.VIPS[i];
    c.hearts = 0;
  },
  /* What they think when they have everything: { stars, kind, text, good, quick } */
  judge(c, kind) {
    const good = c.food === null || c.food >= 0,
      quick = c.frac >= this.CRITIC.inTime;
    return {
      stars: good && quick ? 5 : good || quick ? 3 : 1.5,
      kind: kind,
      text: good && quick ? 'Perfect!' : good ? 'Too late!' : 'Bad food!',
      good: good,
      quick: quick,
    };
  },
  verdict(game, c, r) {
    c.marks = { good: r.good, quick: r.quick };
    c.stay = Math.max(c.stay, 3.2); // time to read it
    const all = r.good && r.quick;
    if (all) {
      Awards.add('critic');
      Secrets.clue('FIVESTAR');
      const gift = 3 * this.reward(game.level);
      Save.data.coins += gift;
      Sfx.play('win');
      FX.float(`${c.reg.name} LOVED IT!  +${CONFIG.CURRENCY}${gift}`.replace('THE ', ''), CONFIG.W / 2, 330, '#ffe14d', 29, 2.8);
    } else
      FX.float(
        r.good ? 'GOOD FOOD, BUT TOO LATE!' : r.quick ? 'IN TIME, BUT THE FOOD WAS BAD!' : 'BAD FOOD, AND TOO LATE!',
        CONFIG.W / 2,
        330,
        r.good || r.quick ? '#ffffff' : '#ff8a7a',
        29,
        2.8,
      );
  },
  /* They gave up waiting. */
  left(c) {
    FX.float(`${c.who === this.FACE ? 'THE CRITIC' : 'THE BOSS'} LEFT WITHOUT FOOD!`, CONFIG.W / 2, 330, '#ff8a7a', 29, 2.8);
  },
  /* their two marks, where the order was (in the customer's own units) */
  drawMarks(ctx, c) {
    const x = c.x,
      M = c.marks,
      all = M.good && M.quick;
    ctx.beginPath();
    ctx.moveTo(x - 14, 206);
    ctx.lineTo(x, 226);
    ctx.lineTo(x + 14, 206);
    ctx.fillStyle = '#ffffff';
    ctx.fill();
    Art.rr(ctx, x - 112, 92, 224, 116, 20);
    ctx.fillStyle = '#ffffff';
    ctx.fill();
    ctx.lineWidth = 5;
    ctx.strokeStyle = all ? '#ffb81e' : GUI.INK;
    ctx.stroke();
    const row = (y, ok, text) => {
      Art.circle(ctx, x - 86, y, 18, ok ? '#4cc832' : '#f0382e', GUI.INK, 3);
      GUI.icon(ctx, ok ? 'check' : 'close', x - 86, y, 11);
      GUI.fit(ctx, text, x - 62, y + 1, 25, 164, ok ? '#2a8a1a' : '#d8281e', 'left');
    };
    row(125, M.good, M.good ? 'GOOD FOOD' : 'BAD FOOD');
    row(175, M.quick, M.quick ? 'IN TIME' : 'TOO LATE');
  },
  /* notebook and pencil (in the customer's own units) */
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
