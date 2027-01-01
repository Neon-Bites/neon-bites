/* =====================================================================
   PLATE – assembly spot. Holds at most one dish.
   dish = null | { id:'burger', patty:false } | { id:'fries', crispy } | { id:'soda' }
   A dish is ready when it is complete (burgers need bun + patty).
   ===================================================================== */
class Plate {
  constructor(x, y, halfW = 58) {
    this.x = x;
    this.y = y;
    this.halfW = halfW;
    this.dish = null;
    this.pop = 0;
    this.wiggle = 0;
  }
  get ready() {
    return this.dish && (this.dish.id !== 'burger' || this.dish.patty);
  }

  /* May this be dropped here? */
  takes(item) {
    const d = this.dish;
    if (d && d.grab) return false;
    if (CONFIG.TOPPINGS.includes(item)) return !!(d && d.tops && !d.tops.includes(item));
    if (item === 'patty') return !!(d && d.id === 'burger' && !d.patty);
    return !d;
  }
  /* Can this plate take this item right now? Returns true and stores it if so. */
  accept(item, opts) {
    if (!this.takes(item)) return false;
    if (CONFIG.TOPPINGS.includes(item)) {
      // Normal/Hard: toppings go on a burger that lacks them
      if (this.dish && this.dish.tops && !this.dish.tops.includes(item)) {
        this.dish.tops.push(item);
        this.pop = 1;
        return true;
      }
      return false;
    }
    if (item === 'patty') {
      if (this.dish && this.dish.id === 'burger' && !this.dish.patty) {
        Object.assign(this.dish, { patty: true, age: 0, kept: !!opts.kept, again: !!opts.again });
        this.pop = 1;
        return true;
      }
      return false;
    }
    if (this.dish) return false;
    if (item === 'bun') this.dish = { id: 'burger', patty: false, tops: CONFIG.customOrders() ? [] : undefined };
    else this.dish = { id: item, crispy: !!opts.crispy, tops: CONFIG.customOrders() && item === CONFIG.shop().main ? [] : undefined };
    Object.assign(this.dish, { age: 0, kept: !!opts.kept, again: !!opts.again, grab: false }); // food on a plate slowly goes cold, and customers notice
    this.pop = 1;
    return true;
  }
  get old() {
    return this.ready && this.dish.id !== 'soda' && this.dish.age >= Reviews.COLD;
  }
  update(dt) {
    if (this.ready) {
      this.dish.age += dt;
      if (Reviews.quality(this.dish.id, this.dish) === 0.5 && !CONFIG.servedCold() && Math.random() < dt * 4)
        FX.puff(this.x + (Math.random() - 0.5) * 30, this.y - 12, '#ffffff', 1, 5, 30); // steaming hot
    }
    this.pop = Math.max(0, this.pop - dt * 4);
    this.wiggle = Math.max(0, this.wiggle - dt * 3);
  }
  draw(ctx, t, game) {
    const x = this.x + Math.sin(t * 60) * 6 * this.wiggle,
      k = Math.min(1, this.halfW / 52);
    ctx.save();
    ctx.translate(x, this.y + 26);
    ctx.scale(k, k);
    Art.plate(ctx, 0, 0, null);
    ctx.restore();
    if (!this.dish || this.dish.grab) return;
    const s = (1 + this.pop * 0.2) * k;
    if (this.dish.id === 'burger') Art.food(ctx, 'burger', x, this.y, s * 0.95, { patty: this.dish.patty, tops: this.dish.tops });
    else Art.food(ctx, this.dish.id, x, this.y, s * 0.85, { crispy: this.dish.crispy, tops: this.dish.tops });
    if (this.ready) {
      ctx.globalAlpha = 0.6 + 0.4 * Math.sin(t * 6);
      Art.tag
        ? Art.tag(
            ctx,
            this.old ? (CONFIG.servedCold() ? 'NOT FRESH' : 'COLD') : 'READY',
            x,
            this.y + 48,
            this.old ? '#2aa8f0' : '#3ab53a',
            true,
          )
        : Art.text(ctx, 'READY', x, this.y + 56, 14, '#1f8a3a', 'center', 0);
      ctx.globalAlpha = 1;
    }
  }
  hit(x, y) {
    return Math.abs(x - this.x) < this.halfW && y > this.y - 60 && y < this.y + 50;
  }
}

/* =====================================================================
   RACK – finished side items (chips, drinks) wait here, so they never
   block a food plate. Drag one to a customer.
   Add a new rack in CONFIG.RACKS with the item id it holds.
   ===================================================================== */
class Rack {
  constructor(def) {
    Object.assign(this, def);
    this.cups = Array(def.cups).fill(null); // null = empty, otherwise { flavor }
    this.spots = this.cups.map((_, i) => ({ x: this.x + (this.w / def.cups) * (i + 0.5), y: this.y + this.h * 0.58 }));
    this.wiggle = 0;
  }
  accept(opts = {}) {
    const i = this.cups.indexOf(null);
    if (i < 0) return false;
    this.cups[i] = { flavor: opts.flavor, grab: false };
    return true;
  }
  spotAt(x, y) {
    return this.spots.findIndex((s, i) => this.cups[i] && Math.abs(x - s.x) < this.w / this.cups.length / 2 && Math.abs(y - s.y) < 55);
  }
  hit(x, y) {
    return x > this.x && x < this.x + this.w && y > this.y && y < this.y + this.h;
  }
  update(dt) {
    this.wiggle = Math.max(0, this.wiggle - dt * 3);
  }
  draw(ctx, t, game) {
    const ox = Math.sin(t * 60) * 5 * this.wiggle;
    Art.tray(ctx, this.x + ox, this.y, this.w, this.h, this.label, this.color);
    this.spots.forEach((s, i) => {
      Art.ellipse(ctx, s.x + ox, s.y + 30, 20, 6, 'rgba(0,0,0,.18)');
      if (this.cups[i] && !this.cups[i].grab)
        Art.food(ctx, this.item, s.x + ox, s.y + 4, this.item === 'fries' ? 0.5 : 0.55, { flavor: this.cups[i].flavor });
    });
  }
}

/* =====================================================================
   WARMER – heat-lamp shelf. Cooked food that can't go on a plate waits
   here, but not forever:  hot → cold → (tap) reheating → hot → ruined.
   Food can be reheated once; cold food nobody reheats is ruined too, and
   ruined food blocks its spot until it is binned. Drag a hot item to a
   customer, or to a plate (to add toppings / a bun).
   ===================================================================== */
class Warmer {
  constructor(x) {
    this.x = x;
    this.y = 262;
    this.w = 140;
    this.h = 114;
    this.items = [null, null, null]; // null or { item, opts, state, t, max, reheated }
    this.spots = this.items.map((_, i) => ({ x: this.x + 24 + i * 46, y: this.y + 70 }));
    this.wiggle = 0;
  }
  add(item, opts) {
    const i = this.items.indexOf(null);
    if (i < 0) {
      this.wiggle = 1;
      return false;
    }
    this.items[i] = { item, opts: { ...opts }, grab: false };
    this.set(i, 'hot', CONFIG.WARMER.fresh * this.keep);
    return true;
  }
  get keep() {
    return CONFIG.UPGRADES.keepwarm.mult[Save.upg('keepwarm')] * (CONFIG.coldBox() ? CONFIG.WARMER.box : 1);
  }
  set(i, state, secs) {
    Object.assign(this.items[i], { state, t: secs, max: secs });
  }
  reheat(i) {
    this.items[i].reheated = true;
    this.set(i, 'reheating', CONFIG.WARMER.reheat);
  }
  spotAt(x, y) {
    return this.spots.findIndex((s, i) => this.items[i] && Math.abs(x - s.x) < 23 && Math.abs(y - s.y) < 50);
  }
  hit(x, y) {
    return x > this.x && x < this.x + this.w && y > this.y && y < this.y + this.h;
  }
  update(dt, game) {
    this.wiggle = Math.max(0, this.wiggle - dt * 3);
    this.items.forEach((e, i) => {
      if (!e || (e.state === 'hot' && Secrets.on('warm')) || (e.t -= dt) > 0) return;
      const s = this.spots[i],
        W = CONFIG.WARMER,
        word = (w, c) => FX.float(w, s.x, this.y + 14, c, 18);
      if (e.state === 'reheating') {
        this.set(i, 'hot', W.again * this.keep);
        Sfx.play('ding');
        word('READY!', '#ff9a1a');
      } else if (e.state === 'hot' && !e.reheated) {
        this.set(i, 'cold', W.cold);
        Sfx.play('cold');
      } else if (e.state !== 'ruined') {
        this.set(i, 'ruined', Save.upg('autobin') ? 0.9 : Infinity);
        game.wasted++;
        if (CONFIG.ruinKind() === 'burn') Sfx.play('burn');
        else Sfx.play('squish', 0.6);
        word('RUINED!', '#ff5a4a');
      } else {
        this.items[i] = null;
        game.trashFly(s.x, s.y);
      } // auto-bin upgrade
    });
  }
  /* food options for drawing: ruined food looks burnt (or melted) */
  look(e) {
    return { ...e.opts, cook: 1, burnt: e.state === 'ruined' };
  }
  /* time bar or call to action over each item */
  drawMarks(ctx, t, ox) {
    this.items.forEach((e, i) => {
      if (!e || e.grab) return;
      const x = this.spots[i].x + ox,
        y = this.y + 36,
        k = e.t / e.max,
        pill = (s, c, size, beat) => {
          const q = 1 + beat * Math.sin(t * 9);
          ctx.save();
          ctx.translate(x, y);
          ctx.scale(q, q);
          Art.rr(ctx, -22, -8, 44, 16, 8);
          ctx.fillStyle = GUI.gloss(ctx, c, -8, 16);
          ctx.fill();
          ctx.lineWidth = 2;
          ctx.strokeStyle = GUI.INK;
          ctx.stroke();
          GUI.fit(ctx, s, 0, 0.5, size, 38, '#ffffff', 'center', 2.5);
          ctx.restore();
        };
      const id = Save.data.shop,
        flakes = () => {
          for (let j = 0; j < 3; j++) {
            ctx.save();
            ctx.translate(x - 13 + j * 13, this.y + 62 + (j % 2) * 14 + Math.sin(t * 2 + j) * 2);
            ctx.rotate(t * 0.5 + j);
            ctx.strokeStyle = '#dff6ff';
            ctx.lineCap = 'round';
            ctx.lineWidth = 2;
            ctx.beginPath();
            for (let a = 0; a < 3; a++) {
              const q = (a * Math.PI) / 3;
              ctx.moveTo(-5 * Math.cos(q), -5 * Math.sin(q));
              ctx.lineTo(5 * Math.cos(q), 5 * Math.sin(q));
            }
            ctx.shadowColor = '#1a6ac0';
            ctx.shadowBlur = 3;
            ctx.stroke();
            ctx.restore();
          }
        };
      if (e.state === 'cold') {
        if (id !== 'icecream' && id !== 'sushi') flakes();
        pill(CONFIG.reheatWord(), '#2aa8f0', 11, 0.06);
        GUI.bar(ctx, x - 20, y + 10, 40, 8, k, k > 0.4 ? '#7ad0ff' : '#f0382e');
      } else if (e.state === 'ruined') pill('BIN IT', '#f0382e', 11, 0.03);
      else if (e.state === 'reheating') {
        GUI.bar(ctx, x - 20, y - 4, 40, 9, 1 - k, '#ff8a1a');
        if (id === 'icecream') flakes();
        else GUI.icon(ctx, id === 'sushi' ? 'star' : 'flame', x, this.y + 72, 10 + 1.5 * Math.sin(t * 14));
      } else GUI.bar(ctx, x - 20, y - 4, 40, 9, k, k > 0.5 ? '#4cc832' : k > 0.25 ? '#ffb81e' : '#f0382e');
    });
  }
  draw(ctx, t, game) {
    const ox = Math.sin(t * 60) * 5 * this.wiggle,
      x = this.x + ox,
      y = this.y;
    const cold = CONFIG.coldBox() !== '';
    Art.tray(ctx, x, y, this.w, this.h, CONFIG.keeper(), cold ? '#2a9cf0' : '#ff7a1a');
    // heat lamp bar with a warm orange glow (icy blue in a freezer or fridge)
    Art.rr(ctx, x + 10, y + 28, this.w - 20, 10, 5);
    ctx.fillStyle = Art.lin(ctx, 0, y + 28, 0, y + 38, [
      [0, '#c4ccd6'],
      [1, '#5a6474'],
    ]);
    ctx.fill();
    const g = 0.35 + 0.1 * Math.sin(t * 4);
    ctx.fillStyle = Art.lin(ctx, 0, y + 38, 0, y + this.h - 18, [
      [0, cold ? `rgba(150,220,255,${g + 0.2})` : `rgba(255,150,40,${g + 0.2})`],
      [1, cold ? 'rgba(120,200,255,0)' : 'rgba(255,120,20,0)'],
    ]);
    ctx.fillRect(x + 12, y + 38, this.w - 24, this.h - 56);
    for (let i = 0; i < 3; i++)
      Art.circle(ctx, x + 30 + i * 40, y + 38, 4, cold ? '#d8f6ff' : `rgba(255,${180 + 40 * Math.sin(t * 6 + i)},80,.95)`);
    this.spots.forEach((s, i) => {
      Art.ellipse(ctx, s.x + ox, s.y + 22, 20, 5, 'rgba(0,0,0,.2)');
      const e = this.items[i];
      if (e && !e.grab) Art.food(ctx, e.item, s.x + ox, s.y + 2, e.item === 'patty' ? 0.5 : 0.5, this.look(e));
    });
    this.drawMarks(ctx, t, ox);
  }
}
