/* =====================================================================
   CUSTOMER – walks to a counter slot, shows an order bubble and a
   patience bar (green → yellow → red), leaves happy or angry.
   ===================================================================== */
const LOOKS = {
  skins: ['#ffd7b5', '#f1b98a', '#c98a5a', '#8d5a3b', '#5e3b26'],
  hairs: ['#1b1b2f', '#ff2e88', '#22e4ff', '#ffe14d', '#7a3dff', '#3b2416'],
  shirts: ['#ff2e88', '#22e4ff', '#39ff88', '#ffb35c', '#8a4fff', '#ff5a36'],
  caps: [null, null, '#ff2e88', '#22e4ff', '#ffe14d'],
};
const pick = a => a[Math.floor(Math.random() * a.length)];

class Customer {
  constructor(slotIndex, x, order, patience) {
    this.slot = slotIndex;
    this.x = slotIndex % 2 ? CONFIG.W + 80 + CONFIG.VIEW.x : -80 - CONFIG.VIEW.x; // walk in from a side
    this.tx = x;
    this.y = 330; // layout units; drawn scaled by Customer.SCALE
    this.order = order.map(o => (typeof o === 'string' ? { id: o, done: false } : { ...o, done: false }));
    this.who = Regulars.deal();
    this.reg = Regulars.LIST[this.who];
    this.hearts = Regulars.hearts(this.who);
    this.maxPatience = this.patience = patience * (this.reg.patience || 1) * (1 + 0.08 * this.hearts); // friends wait a little longer
    this.state = 'arriving'; // arriving | waiting | refusing (rude, won't pay) | leaving
    this.food = null; // how good the worst dish was they got (Reviews.quality)
    this.critic = false; // the food critic or the boss (js/shift.js)
    this.marks = null; // what they thought of it: { good, quick }
    this.says = null;
    this.stay = 0; // their comment, and how long they still stand there with it
    this.got = null; // the last thing they were given: { id, flavor, tops }
    this.joy = 0;
    this.no = 0;
    this.end = 0; // seconds left of a little cheer / of shaking the head; seconds since they are done here
    this.word = '';
    this.wordT = 0;
    this.wordAge = 0;
    this.asked = 0; // what they are saying right now (js/talk.js)
    this.move = '';
    this.moveT = 0; // a gesture, and how long it lasts
    this.rude = false;
    this.gone_ = '';
    this.line = '';
    this.nag = 0;
    this.sulk = 0;
    this.flinch = 0; // rude ones: how it ended ('' | paid | kicked | ran), PAY UP! taps, seconds until they run
    this.happy = false;
    this.t = Math.random() * 10;
    this.look = { skin: pick(LOOKS.skins), hair: pick(LOOKS.hairs), shirt: pick(LOOKS.shirts), cap: pick(LOOKS.caps), who: this.who };
  }
  get frac() {
    return this.patience / this.maxPatience;
  }
  get complete() {
    return this.order.every(o => o.done);
  }
  /* Does order line o match what's being served? (Hard: flavour and toppings must match exactly.) */
  static fits(o, id, spec = {}) {
    if (o.done || o.id !== id) return false;
    if (o.flavor && o.flavor !== spec.flavor) return false;
    if (o.tops) return [...o.tops].sort().join() === [...(spec.tops || [])].sort().join();
    return true;
  }
  wants(id, spec) {
    return this.state === 'waiting' && this.order.some(o => Customer.fits(o, id, spec));
  }
  give(id, spec) {
    const o = this.order.find(o => Customer.fits(o, id, spec));
    if (!o) return;
    o.done = true;
    this.joy = 0.8;
    if (!this.complete && !this.rude) Talk.more(this);
    this.no = 0;
    this.got = { id, flavor: spec && spec.flavor, tops: o.tops };
    const q = Reviews.quality(id, spec || {});
    if (q !== null) this.food = this.food === null ? q : Math.min(this.food, q);
  }

  speak(text, secs) {
    this.word = Talk.fit(this, text);
    this.wordT = secs;
    this.wordAge = 0;
  }
  gesture(move, secs) {
    this.move = move;
    this.moveT = secs;
  }
  /* What they do with their body right now: '' | hold (eating) | cheer | wave | shrug | fist | cross (arms crossed) */
  get act() {
    if (this.state === 'waiting') return this.no > 0 ? 'shrug' : this.joy > 0 && !this.rude ? 'cheer' : this.moveT > 0 ? this.move : '';
    if (this.state === 'refusing') return this.end < Reviews.EAT ? 'hold' : this.flinch > 0 ? 'shrug' : 'cross';
    if (this.state !== 'leaving') return '';
    if (this.gone_) return { paid: 'shrug', kicked: 'fist', ran: 'cheer' }[this.gone_];
    if (!this.happy) return 'fist';
    if (this.end < Reviews.EAT) return 'hold';
    const s = this.says ? this.says.stars : 4;
    return s < 2.7 ? 'shrug' : s >= 4 && this.stay > 0 ? 'cheer' : 'wave';
  }
  /* The little things that go with it: munching, happy sparkles, steam from the ears. */
  munch(a, b) {
    if (this.got && this.got.id !== 'soda' && ((a < 0.3 && b >= 0.3) || (a < 0.62 && b >= 0.62))) {
      Sfx.play('squish', 1.35);
      FX.puff(this.x, 206, '#ffe0a0', 3, 3, 8);
    }
  }
  acting(dt) {
    const a = this.end,
      b = (this.end += dt),
      at = s => a < s && b >= s;
    if (this.gone_) return;
    if (this.happy) {
      this.munch(a, b);
      if (at(Reviews.EAT) && this.act === 'cheer') FX.hearts(this.x, 150, this.says && this.says.stars >= 4.5 ? 6 : 3);
    } else for (const s of [0.1, 0.45, 0.8, 1.15, 1.5]) if (at(s)) for (const d of [-34, 34]) FX.puff(this.x + d, 176, '#ffffff', 2, 6, 34);
  }

  tick(dt) {
    this.joy = Math.max(0, this.joy - dt);
    this.no = Math.max(0, this.no - dt);
    this.moveT = Math.max(0, this.moveT - dt);
    this.wordT = Math.max(0, this.wordT - dt);
    this.wordAge += dt;
  }
  update(dt, game) {
    this.t += dt;
    this.tick(dt);
    if (this.state === 'leaving') this.acting(dt);
    if (this.state === 'arriving') {
      this.x += Math.sign(this.tx - this.x) * Math.min(Math.abs(this.tx - this.x), 600 * dt);
      if (Math.abs(this.x - this.tx) < 1) {
        this.state = 'waiting';
        Talk.hello(this, game);
      }
    } else if (this.state === 'waiting') {
      if (!Secrets.on('calm')) this.patience -= dt;
      Talk.waiting(this);
      if (this.patience <= 0) {
        this.leave(false);
        game.onCustomerLeft(this);
      }
    } else if (this.state === 'refusing') Talk.update(dt, game, this);
    else if (this.stay > 0)
      this.stay -= dt; // telling you what they think
    else {
      this.x += (this.happy ? 1 : -1) * (this.slot % 2 ? 1 : -1) * (this.gone_ === 'kicked' ? 900 : 760) * dt;
    }
  }
  leave(happy) {
    this.state = 'leaving';
    this.happy = happy;
    this.wordT = 0;
  }
  get gone() {
    return this.state === 'leaving' && (this.x < -120 - CONFIG.VIEW.x || this.x > CONFIG.W + 120 + CONFIG.VIEW.x);
  }

  draw(ctx, t) {
    // Customers are laid out in "portrait units" and scaled down to fit the strip above the counter.
    const S = 0.62;
    ctx.save();
    if (this.gone_ === 'kicked') {
      const e = this.end,
        d = this.slot % 2 ? -1 : 1;
      ctx.translate(this.x, 200 - Math.sin(Math.min(1, e / 0.8) * Math.PI) * 95);
      ctx.rotate(d * e * -9);
      ctx.translate(-this.x, -200);
    } // head over heels
    ctx.translate(this.x, 60 - 100 * S);
    ctx.scale(S, S);
    ctx.translate(-this.x, 0);
    this.drawBody(ctx, t);
    ctx.restore();
  }
  drawName(ctx) {
    // in front of the machines on the counter; best friends get a golden name
    if (this.wordT <= 0 && (this.state === 'waiting' || this.state === 'refusing'))
      Art.text(
        ctx,
        this.reg.name,
        this.x,
        241,
        12.5,
        this.rude ? this.reg.color : this.critic || this.hearts === 3 ? '#ffe45a' : '#ffffff',
        'center',
        3,
        900,
      );
  }
  drawSays(ctx) {
    // on top of flying shells, so it can always be read
    Talk.drawWord(ctx, this);
    Talk.drawPanel(ctx, this, this.t);
    if (!this.says || this.stay <= 0) return;
    const S = 0.62;
    ctx.save();
    ctx.translate(this.x, 60 - 100 * S);
    ctx.scale(S, S);
    ctx.translate(-this.x, 0);
    if (this.marks) Shift.drawMarks(ctx, this);
    else Reviews.drawBubble(ctx, this);
    ctx.restore();
  }
  /* Up to the mouth and down again, twice; every bite makes it smaller. */
  drawEating(ctx, bob) {
    const e = this.end,
      g = this.got,
      soda = g.id === 'soda',
      up = Math.max(0, Math.sin(((e - 0.12) / 0.32) * Math.PI)),
      bites = e < 0.3 ? 0 : e < 0.62 ? 1 : 2;
    ctx.save();
    ctx.translate(this.x, this.y + 56 + bob - up * 26);
    if (soda) ctx.rotate(-0.35 * up);
    const k = soda ? 0.62 : [0.62, 0.45, 0.26][bites];
    Art.food(ctx, g.id, 0, 0, k, { flavor: g.flavor, tops: g.tops });
    ctx.restore();
  }
  drawBody(ctx, t) {
    const C = CONFIG.COLORS;
    const act = this.act,
      hop = { cheer: 13, fist: 7 }[act] || 0,
      walk = this.state === 'leaving' && this.stay <= 0;
    const bob = hop
      ? Math.abs(Math.sin(this.t * (act === 'fist' ? 13 : 9))) * -hop
      : walk
        ? Math.abs(Math.sin(this.t * 14)) * -8
        : Math.sin(this.t * 3) * 3;
    const mood = this.rude
      ? this.gone_ === 'ran' || (this.state === 'refusing' && act === 'hold')
        ? 'happy'
        : 'angry'
      : this.state === 'leaving'
        ? this.happy && !(this.says && this.says.stars < 2.7)
          ? 'happy'
          : this.happy
            ? 'worried'
            : 'angry'
        : this.frac > 0.5
          ? 'ok'
          : this.frac > 0.2
            ? 'worried'
            : 'angry';
    const sway = act === 'shrug' ? Math.sin(this.t * 16) * 5 : act === 'wave' ? Math.sin(this.t * 8) * 2 : 0; // no, no, no!
    const dance = Secrets.on('dance');
    const moon = !dance && Eggs.on('ufo'); // moon gravity: everybody floats
    if (moon) {
      const q = t * 0.9 + this.slot * 1.7;
      ctx.save();
      ctx.translate(this.x, this.y + 40);
      ctx.rotate(Math.sin(q) * 0.22);
      ctx.translate(-this.x, -this.y - 64 - Math.sin(q * 1.4) * 22);
    }
    if (dance) {
      const q = t * 7 + this.slot * 1.3;
      ctx.save();
      ctx.translate(this.x + Math.sin(q) * 16, this.y + 60);
      ctx.rotate(Math.sin(q) * 0.16);
      ctx.translate(-this.x, -this.y - 60 - Math.abs(Math.sin(q)) * 14);
    }
    Art.person(ctx, this.x + sway, this.y + bob, this.look, mood, t, act);
    if (dance || moon) ctx.restore();
    if (act === 'hold' && this.got) this.drawEating(ctx, bob);
    if (this.critic && !act) Shift.drawNotes(ctx, this.x, this.y + bob, t);
    if (this.state !== 'waiting') return;
    // order bubble
    const n = this.order.length,
      step = this.order.some(o => o.tops) ? 82 : 56,
      bw = 40 + n * step,
      bx = this.x - bw / 2,
      by = 112,
      top = 98;
    ctx.save();
    ctx.shadowColor = 'rgba(0,0,0,.25)';
    ctx.shadowBlur = 8;
    ctx.shadowOffsetY = 3;
    Art.rr(ctx, bx, top, bw, 110, 22);
    ctx.fillStyle = '#ffffff';
    ctx.fill();
    ctx.restore();
    ctx.beginPath();
    ctx.moveTo(this.x - 12, by + 95);
    ctx.lineTo(this.x, by + 112);
    ctx.lineTo(this.x + 12, by + 95);
    ctx.fillStyle = '#fff';
    ctx.fill();
    Art.rr(ctx, bx, top, bw, 110, 22);
    ctx.lineWidth = this.critic ? 6 : 2.5;
    ctx.strokeStyle = this.critic ? '#ffb81e' : '#c9a070';
    ctx.stroke();
    this.order.forEach((o, i) => {
      const ix = bx + 20 + step / 2 + i * step,
        iy = by + 43;
      ctx.globalAlpha = o.done ? 0.35 : 1;
      Art.food(ctx, o.id, ix, iy - (o.tops ? 17 : 4), o.id === 'soda' ? 0.62 : 0.6, { flavor: o.flavor, tops: o.tops });
      if (o.tops)
        o.tops.forEach((tp, k) => {
          // Hard: the toppings this order needs, as little icons
          const tx = ix + (k - (o.tops.length - 1) / 2) * (o.tops.length > 2 ? 22 : 26);
          Art.circle(ctx, tx, iy + 33, 14.5, '#ffdf9e', '#a86a30', 2);
          Art.topping(ctx, tp, tx, iy + 33.5, 0.66);
        });
      ctx.globalAlpha = 1;
      if (o.done) Art.text(ctx, '✓', ix, iy, 34, C.green, 'center', 10);
    });
    // patience bar
    const f = Math.max(0, this.frac);
    GUI.bar(ctx, this.x - 50, by + 112, 110, 18, f, f > 0.5 ? '#4cc832' : f > 0.2 ? '#ffb81e' : '#f0382e');
    if (this.critic) {
      const x = this.x - 47 + 104 * Shift.CRITIC.inTime; // be done before it gets here
      ctx.fillStyle = '#ffffff';
      ctx.fillRect(x - 3, by + 107, 6, 28);
      ctx.lineWidth = 2;
      ctx.strokeStyle = GUI.INK;
      ctx.strokeRect(x - 3, by + 107, 6, 28);
    }
    const beat = 1 + (f < 0.3 ? 0.16 : 0.04) * Math.sin(t * (f < 0.3 ? 14 : 5)); // the heart beats faster when they are about to leave
    GUI.icon(ctx, f > 0.2 ? 'heart' : 'sad', this.x - 52, by + 121, 17 * beat);
  }
}
