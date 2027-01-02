/* =====================================================================
   STATIONS
   - CookStation has slots. Each slot runs a small state machine:
       empty → cooking → (twist) → done → (warning) → burnt
   - SourceStation (bun crate) gives an item instantly.
   - TrashStation is where wrong food is dropped.
   To add a station: add it to CONFIG.STATIONS and, if it needs a new
   twist, add a case in CookSlot.update/tap.
   ===================================================================== */
class CookSlot {
  constructor(station, x, y, flavor) {
    this.st = station;
    this.def = station.def;
    this.flavor = flavor;
    this.x = x;
    this.y = y;
    this.r = station.def.r || 50;
    this.lid = 0; // smoker: 0 = open, 1 = closed (js/sprites.js)
    this.clear();
  }
  clear() {
    this.state = 'empty'; // empty | cooking | flip | done | burnt
    this.t = 0; // cook progress in seconds
    this.byChef = false; // the auto cook put it on, and looks after it
    this.grab = false; // the player is dragging it away right now
    this.held = 0; // seconds sitting done (burn timer)
    this.flipped = false;
    this.flipT = 0;
    this.shakeShown = false;
    this.crispy = false;
    this.shakeT = 0;
    this.stirShown = false;
    this.stirred = false;
    this.stirT = 0;
  }
  get cookTime() {
    return Secrets.on('cook') ? 0.25 : (Secrets.on('chef') ? 0.3 : 1) * this.def.cookTime * CONFIG.UPGRADES.speed.mult[Save.upg('speed')];
  }
  get progress() {
    return this.t / this.cookTime;
  }
  get burnTime() {
    return this.def.burnTime * CONFIG.diff().burn * CONFIG.UPGRADES.nonstick.mult[Save.upg('nonstick')];
  }
  get warn() {
    return this.state === 'done' && this.def.burnTime !== Infinity && this.held > this.burnTime * 0.55;
  }

  start(chef = false) {
    this.clear();
    this.byChef = chef;
    this.state = 'cooking';
    Sfx.play(
      this.def.id === 'drinks' || this.def.wet ? 'pour' : this.def.smoke ? 'place' : this.def.produces === 'icecream' ? 'squish' : 'sizzle',
    );
  }

  update(dt, game) {
    const d = this.def;
    this.shakeT = Math.max(0, this.shakeT - dt);
    if (this.flipAnim > 0) this.flipAnim -= dt;
    if (d.smoke) {
      // the lid of the smoker moves
      const shut = this.state === 'cooking' && !(this.flipAnim > 0);
      if (!shut && this.lid >= 1) FX.puff(this.x, d.y + 42, '#cfc8c4', 6, 13, 46); // opened: out comes the smoke
      this.lid = Math.max(0, Math.min(1, this.lid + (shut ? 5 : -5) * dt));
    }
    if (this.state === 'cooking') {
      // Twist: grill – stops at halfway until the player taps FLIP
      if (d.twist === 'flip' && !this.flipped && this.progress >= 0.5) {
        this.state = 'flip';
        this.flipT = d.flipWindow;
        return;
      }
      // Twist: fryer – optional SHAKE prompt between 35% and 75% gives crispy bonus
      if (d.twist === 'shake') this.shakeShown = !this.crispy && this.progress > 0.35 && this.progress < 0.75;
      // Twist: ramen – STIR! prompt; ignore it and the pot boils over (loses progress, no burn)
      if (d.twist === 'stir' && !this.stirred) {
        if (!this.stirShown && this.progress >= d.stirAt) {
          this.stirShown = true;
          this.stirT = d.stirWindow * CONFIG.diff().burn;
        }
        if (this.stirShown && (Save.upg('autostir') || Secrets.on('self'))) {
          this.tap(game);
        } // ramen shop special: Noodle robot
        if (this.stirShown) {
          if (!Secrets.on('burn')) this.stirT -= dt;
          if (this.stirT <= 0) {
            this.stirShown = false;
            this.t = Math.max(0, this.t - this.cookTime * 0.35);
            FX.puff(this.x, this.y - 10, '#ffffffaa', 8, 10, 70);
            FX.float(d.overLabel || 'BOILED OVER!', this.x, this.y - 60, CONFIG.COLORS.red, 20);
            Sfx.play('nope');
            game.onBoilOver();
          }
        }
      }
      this.t += dt;
      if (Math.random() < dt * 3 && d.id !== 'drinks' && !d.smoke && d.produces !== 'icecream')
        FX.puff(this.x, this.y - 20, '#ffffff55', 1, 6, 30);
      if (this.t >= this.cookTime) {
        this.state = 'done';
        this.held = 0;
        this.stirShown = false;
        Sfx.play('ding');
      }
    } else if (this.state === 'flip') {
      if (Save.upg('autoflip') || Secrets.on('self')) {
        this.tap(game);
        return;
      } // Beach special: Robo spatula
      if (!Secrets.on('burn') || this.flipT > this.def.flipWindow - 0.5) this.flipT -= dt * (1 / CONFIG.diff().burn);
      if (this.flipT <= 0) this.burn(game);
    } else if (this.state === 'done') {
      if (this.grab) return; // in the player's hand it can't burn
      if (!Secrets.on('burn')) this.held += dt;
      if (Save.upg('autopeel') && d.id !== 'drinks' && game.deliverToPlate(d.produces, { flavor: this.flavor })) {
        this.clear();
        return;
      } // Pizza special: Pizza peel
      if (this.warn && d.produces !== 'icecream' && Math.random() < dt * 8) FX.puff(this.x, this.y - 20, '#cfcfcf', 1, 9, 50); // steam warning
      if (this.held >= this.burnTime) this.burn(game);
    } else if (this.state === 'burnt') {
      if (CONFIG.ruinKind() === 'burn' && Math.random() < dt * 6) FX.puff(this.x, this.y - 20, '#2b2b2b', 1, 12, 45); // smoke
    }
  }

  burn(game) {
    this.state = 'burnt';
    if (CONFIG.ruinKind() === 'burn') Sfx.play('burn');
    else Sfx.play('squish', 0.6);
    FX.burnHit();
    game.onBurn(this);
  }

  /* Player tapped this slot. */
  tap(game) {
    switch (this.state) {
      case 'empty':
        this.start();
        break;
      case 'flip':
        this.flipped = true;
        this.state = 'cooking';
        Sfx.play('flip');
        FX.float(this.def.flipLabel || 'FLIP!', this.x, this.y - 50, CONFIG.COLORS.cyan, 26);
        break;
      case 'cooking':
        if (this.stirShown) {
          this.stirred = true;
          this.stirShown = false;
          Sfx.play('flip');
          FX.float(this.def.stirred || 'STIRRED!', this.x, this.y - 50, CONFIG.COLORS.pink, 22);
          break;
        }
        if (this.shakeShown) {
          this.crispy = true;
          this.shakeShown = false;
          this.shakeT = 0.4;
          Sfx.play('flip');
          FX.float('CRISPY!', this.x, this.y - 50, CONFIG.COLORS.yellow, 24);
        }
        break;
      case 'burnt':
        game.trashFly(this.x, this.y, this.def.produces);
        this.clear();
        break;
    }
  }

  /* Its food was dragged away. */
  empty() {
    this.clear();
    if (this.def.twist === 'autorefill' && Save.upg('refill') > 0) this.start();
  } // Twist: upgraded drink machine refills itself

  draw(ctx, t) {
    const C = CONFIG.COLORS,
      d = this.def;
    const shakeX = this.shakeT > 0 ? Math.sin(t * 80) * 5 : 0;
    // burner / basket / nozzle base
    const hot = this.state !== 'empty',
      base = d.base || d.id;
    if (d.id !== 'drinks') {
      ctx.save();
      ctx.fillStyle = 'rgba(0,0,0,.3)';
      ctx.beginPath();
      ctx.ellipse(this.x + 4, this.y + this.r + 2, this.r + 6, 9, 0, 0, 7);
      ctx.fill();
      ctx.restore();
    } // contact shadow
    if (base === 'oven') {
      // brick pizza oven with a fire glow inside
      Art.rr(ctx, this.x - 54, this.y - 56, 108, 108, 16);
      ctx.fillStyle = Art.lin(ctx, 0, this.y - 56, 0, this.y + 52, [
        [0, '#c8603a'],
        [1, '#8a3a1e'],
      ]);
      ctx.fill();
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = '#4a1a0a';
      ctx.stroke();
      ctx.strokeStyle = 'rgba(60,20,8,.45)';
      ctx.lineWidth = 1.5;
      for (let yy = this.y - 44; yy < this.y + 50; yy += 14) {
        ctx.beginPath();
        ctx.moveTo(this.x - 52, yy);
        ctx.lineTo(this.x + 52, yy);
        ctx.stroke();
      }
      ctx.beginPath();
      ctx.moveTo(this.x - 44, this.y + 44);
      ctx.lineTo(this.x - 44, this.y - 8);
      ctx.arc(this.x, this.y - 8, 44, Math.PI, 0);
      ctx.lineTo(this.x + 44, this.y + 44);
      ctx.closePath();
      const glow = hot ? 0.75 + 0.25 * Math.sin(t * 8) : 0.3;
      ctx.fillStyle = Art.rad(ctx, this.x, this.y + 30, 70, [
        [0, `rgba(255,200,80,${glow})`],
        [0.5, `rgba(220,80,20,${glow})`],
        [1, '#2a0e06'],
      ]);
      ctx.fill();
      ctx.lineWidth = 3;
      ctx.strokeStyle = '#3a1206';
      ctx.stroke();
      if (hot)
        for (let i = 0; i < 3; i++) Art.circle(ctx, this.x - 20 + i * 20, this.y + 38 - ((t * 40 + i * 9) % 14), 5, 'rgba(255,170,40,.8)');
    } else if (base === 'grill') {
      // cast-iron griddle with glowing ridges
      Art.rr(ctx, this.x - 56, this.y - 52, 112, 104, 14);
      ctx.fillStyle = Art.lin(ctx, 0, this.y - 52, 0, this.y + 52, [
        [0, '#4a4f58'],
        [1, '#22252b'],
      ]);
      ctx.fill();
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = '#15171b';
      ctx.stroke();
      ctx.lineWidth = 4;
      for (let i = -3; i <= 3; i++) {
        ctx.strokeStyle = hot ? `rgba(255,${120 + 40 * Math.sin(t * 6 + i)},40,.55)` : 'rgba(255,255,255,.12)';
        ctx.beginPath();
        ctx.moveTo(this.x - 48, this.y + i * 13);
        ctx.lineTo(this.x + 48, this.y + i * 13);
        ctx.stroke();
      }
    } else if (base === 'fryer') {
      // steel fryer well with golden oil
      Art.rr(ctx, this.x - 54, this.y - 46, 108, 92, 12);
      ctx.fillStyle = Art.lin(ctx, 0, this.y - 46, 0, this.y + 46, [
        [0, '#dfe5ec'],
        [1, '#7d8898'],
      ]);
      ctx.fill();
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = '#4a5464';
      ctx.stroke();
      Art.rr(ctx, this.x - 46, this.y - 36, 92, 72, 8);
      ctx.fillStyle = Art.lin(ctx, 0, this.y - 36, 0, this.y + 36, [
        [0, hot ? '#ffcf4a' : '#e8c46a'],
        [1, hot ? '#d98a00' : '#a8862a'],
      ]);
      ctx.fill();
      if (hot)
        for (let i = 0; i < 5; i++)
          Art.circle(ctx, this.x - 34 + ((i * 23 + t * 40) % 68), this.y + 26 - ((t * 30 + i * 13) % 50), 3, 'rgba(255,255,255,.6)');
      ctx.strokeStyle = '#3a3f48';
      ctx.lineWidth = 4;
      ctx.beginPath();
      ctx.moveTo(this.x, this.y - 36);
      ctx.lineTo(this.x, this.y - 54);
      ctx.stroke();
    } else if (base === 'pot' || base === 'ramen') {
      // steel stock pot
      ctx.beginPath();
      ctx.arc(this.x, this.y, this.r + 4, 0, Math.PI * 2);
      ctx.fillStyle = Art.rad(ctx, this.x, this.y, this.r + 6, [
        [0, '#9aa6b4'],
        [0.8, '#e8eef4'],
        [1, '#6a7684'],
      ]);
      ctx.fill();
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = '#4a5464';
      ctx.stroke();
      const liquid =
        this.state === 'empty'
          ? '#7fb0d0'
          : this.state === 'burnt'
            ? '#c8b88a'
            : Art.lerpColor('#8fd0ff', '#f0a040', Math.min(1, this.progress));
      Art.circle(ctx, this.x, this.y, this.r - 5, liquid);
      for (const sx of [-1, 1]) {
        Art.rr(ctx, this.x + sx * (this.r + 2) - 8, this.y - 5, 16, 10, 5);
        ctx.fillStyle = '#5a6474';
        ctx.fill();
      }
    } else {
      // shiny red drinks machine head + drip tray
      Art.rr(ctx, this.x - 24, this.y - 70, 48, 28, 10);
      ctx.fillStyle = Art.lin(ctx, this.x - 24, 0, this.x + 24, 0, [
        [0, '#b0101a'],
        [0.35, '#ff4a4a'],
        [1, '#8a0a12'],
      ]);
      ctx.fill();
      ctx.lineWidth = 2;
      ctx.strokeStyle = '#5a0a0a';
      ctx.stroke();
      if (CONFIG.customOrders() && this.flavor) {
        // flavour badge on each tap
        const f = CONFIG.FLAVORS[this.flavor];
        Art.circle(ctx, this.x, this.y - 56, 9, f.color, '#ffffff', 2);
      } else Art.circle(ctx, this.x - 10, this.y - 64, 4, 'rgba(255,255,255,.7)');
      ctx.fillStyle = '#3a3f48';
      ctx.fillRect(this.x - 5, this.y - 44, 10, 10);
      Art.rr(ctx, this.x - 30, this.y + 34, 60, 9, 4);
      ctx.fillStyle = Art.lin(ctx, 0, this.y + 34, 0, this.y + 43, [
        [0, '#e8eef4'],
        [1, '#7d8898'],
      ]);
      ctx.fill();
    }
    const fx = this.x + shakeX;
    if (this.state === 'empty') {
      Art.text(ctx, d.id === 'drinks' ? 'POUR' : d.startLabel || 'TAP', this.x, this.y, 18, base === 'grill' ? '#ffffff88' : '#00000066');
      return;
    }
    if (this.grab) return;
    const burnt = this.state === 'burnt';
    if (d.produces === 'patty') Art.food(ctx, 'patty', fx, this.y, 1, { cook: Math.min(1, this.progress), burnt });
    if (d.produces === 'fries') Art.food(ctx, 'fries', fx, this.y + 10, 0.9, { cook: Math.min(1, this.progress), burnt, basket: true });
    if (d.produces === 'soda')
      Art.food(ctx, 'soda', fx, this.y, 0.62, { fill: this.state === 'cooking' ? this.progress : 1, flavor: this.flavor });
    if (!['patty', 'fries', 'soda', 'ramen'].includes(d.produces)) {
      // other shops: dish fades in as it cooks
      const c = this.state === 'cooking' ? Math.min(1, this.progress) : 1;
      if (this.state !== 'cooking' || c > 0.15) {
        ctx.save();
        ctx.globalAlpha = 0.45 + 0.55 * c;
        Art.food(ctx, d.produces, fx, this.y + (base === 'fryer' ? 6 : 0), base === 'pot' ? 0.75 : 0.85, {
          cook: c,
          burnt,
          basket: base === 'fryer',
        });
        ctx.restore();
      }
      if (base === 'pot' && this.state === 'cooking' && Math.random() < 18 * FX.live) FX.puff(this.x, this.y - 10, '#ffffff40', 1, 5, 40);
    }
    if (d.produces === 'ramen') {
      if (this.state === 'done') Art.food(ctx, 'ramen', fx, this.y, 0.75);
      else if (this.progress > 0.25 || burnt) Art.noodles(ctx, fx, this.y, this.r - 12, burnt);
      if (this.state === 'cooking' && Math.random() < 18 * FX.live) FX.puff(this.x, this.y - 10, '#ffffff40', 1, 5, 40);
    }
    if (this.state === 'cooking') Art.ring(ctx, this.x, this.y, this.r + 6, this.progress, C.green);
    if (this.state === 'flip') {
      Art.ring(ctx, this.x, this.y, this.r + 6, this.flipT / d.flipWindow, C.cyan);
      const pulse = 1 + Math.sin(t * 14) * 0.08;
      ctx.save();
      ctx.translate(this.x, this.y - 66);
      ctx.scale(pulse, pulse);
      Art.panel(ctx, -42, -18, 84, 36, 18, C.cyan, C.white, 16);
      Art.text(ctx, d.flipLabel || 'FLIP!', 0, 1, 22, C.ink);
      ctx.restore();
    }
    if (this.stirShown) {
      const pulse = 1 + Math.sin(t * 14) * 0.08;
      ctx.save();
      ctx.translate(this.x, this.y - 58);
      ctx.scale(pulse, pulse);
      Art.panel(ctx, -40, -17, 80, 34, 17, C.pink, C.white, 16);
      Art.text(ctx, d.stirLabel || 'STIR!', 0, 1, 20, C.ink);
      ctx.restore();
      Art.ring(ctx, this.x, this.y, this.r + 10, this.stirT / (d.stirWindow * CONFIG.diff().burn), C.pink);
    }
    if (this.shakeShown) {
      ctx.save();
      ctx.translate(this.x, this.y - 66);
      ctx.rotate(Math.sin(t * 20) * 0.1);
      Art.panel(ctx, -48, -18, 96, 36, 18, C.yellow, C.white, 16);
      Art.text(ctx, 'SHAKE!', 0, 1, 20, C.ink);
      ctx.restore();
    }
    if (this.state === 'done') {
      const left = d.burnTime === Infinity ? 1 : 1 - this.held / this.burnTime;
      if (d.burnTime !== Infinity) Art.ring(ctx, this.x, this.y, this.r + 6, left, this.warn ? C.red : C.yellow);
      Art.text(ctx, '✓', this.x + this.r * 0.75, this.y - this.r * 0.8, 26, C.green, 'center', 12);
    }
    if (burnt) Art.text(ctx, d.burntLabel || 'BURNT', this.x, this.y + this.r - 8, 17, C.red, 'center', 10);
  }
  hit(x, y) {
    return Math.hypot(x - this.x, y - this.y) < this.r + 14;
  }
}

class CookStation {
  constructor(def) {
    this.def = def;
    this.slots = def.slots.map(([x, y, flavor]) => new CookSlot(this, x, y, flavor));
  }
  update(dt, game) {
    this.slots.forEach(s => s.update(dt, game));
  }
  draw(ctx, t) {
    const d = this.def;
    Art.tray(ctx, d.x, d.y, d.w, d.h, d.label, d.color);
    this.slots.forEach(s => s.draw(ctx, t));
  }
  nearest(x, y) {
    // where two slots are close together, the nearest one counts
    let best = null;
    for (const s of this.slots) if (s.hit(x, y) && (!best || Math.hypot(x - s.x, y - s.y) < Math.hypot(x - best.x, y - best.y))) best = s;
    return best;
  }
  tap(x, y, game) {
    const s = this.nearest(x, y);
    if (s) s.tap(game);
    return s !== null;
  }
}

class SourceStation {
  /* Burger bar / topping bar. The burger bar hands out buns from its basket.
     On Normal and Hard, every bar has one big bin per topping: drag one onto a dish. */
  constructor(def) {
    this.def = def;
    this.custom = CONFIG.customOrders();
    const d = def;
    this.basketW = d.gives ? (this.custom ? 120 : d.w - 30) : 0;
    const x0 = d.x + 18 + (this.basketW ? this.basketW + 8 : 0),
      n = CONFIG.TOPPINGS.length;
    const bw = (d.x + d.w - 18 - x0 - (n - 1) * 8) / n;
    this.bins = this.custom ? CONFIG.TOPPINGS.map((id, i) => ({ id, x: x0 + i * (bw + 8), y: d.y + 30, w: bw, h: d.h - 40 })) : [];
  }
  update() {}
  draw(ctx) {
    const d = this.def;
    Art.tray(ctx, d.x, d.y, d.w, d.h, d.label, d.color);
    // ONE ingredient tray: buns and toppings sit side by side in compartments of the same bar
    const tx = d.x + 12,
      ty = d.y + 30,
      tw = d.w - 24,
      th = d.h - 52;
    Art.rr(ctx, tx, ty, tw, th, 12);
    ctx.fillStyle = Art.lin(ctx, 0, ty, 0, ty + th, [
      [0, '#dfe5ec'],
      [1, '#9aa6b4'],
    ]);
    ctx.fill();
    ctx.lineWidth = 2.5;
    ctx.strokeStyle = '#4a5464';
    ctx.stroke();
    const comps = [];
    if (d.gives) comps.push({ id: 'bun', x: tx + 6, w: this.basketW - 6 });
    for (const b of this.bins) comps.push({ id: b.id, x: b.x, w: b.w });
    for (const c of comps) {
      const cy = ty + 6,
        ch = th - 12;
      Art.rr(ctx, c.x, cy, c.w, ch, 8); // sunken compartment
      ctx.fillStyle =
        c.id === 'bun'
          ? Art.lin(ctx, 0, cy, 0, cy + ch, [
              [0, '#c88a4a'],
              [1, '#a8682a'],
            ])
          : Art.lin(ctx, 0, cy, 0, cy + ch, [
              [0, '#5a6474'],
              [1, '#8a96a6'],
            ]);
      ctx.fill();
      ctx.save();
      Art.rr(ctx, c.x, cy, c.w, ch, 8);
      ctx.clip();
      ctx.fillStyle = 'rgba(0,0,0,.3)';
      ctx.fillRect(c.x, cy, c.w, 6);
      ctx.restore();
      const mx = c.x + c.w / 2;
      if (c.id === 'bun') for (let i = 0; i < 3; i++) Art.food(ctx, 'bun', mx, cy + ch - 26 - i * 18, Math.min(0.9, c.w / 100));
      else {
        const k = Math.min(1.25, c.w / 80);
        [
          [-14, 22],
          [14, 26],
          [0, 40],
          [-12, 50],
          [14, 52],
        ].forEach(([ox, oy]) => Art.topping(ctx, c.id, mx + ox * k, cy + oy * (ch / 90), k * 0.95));
      }
    }
    // labels on the tray's front lip
    for (const c of comps)
      Art.text(
        ctx,
        c.id === 'bun'
          ? 'BUNS'
          : { sourcream: 'SOUR CREAM', pinkglaze: 'PINK GLAZE', chocsauce: 'CHOC SAUCE', chillioil: 'CHILLI OIL', bbqsauce: 'BBQ SAUCE' }[
              c.id
            ] || c.id.toUpperCase(),
        c.x + c.w / 2,
        ty + th - 13,
        11,
        '#ffffff',
        'center',
        6,
      );
    for (let i = 1; i < comps.length; i++) {
      const x = comps[i].x - 4;
      Art.rr(ctx, x - 2, ty + 2, 4, th - 4, 2);
      ctx.fillStyle = '#eef2f6';
      ctx.fill();
    } // steel dividers
  }
  /* The topping or bun under this point: { id, x, y, w, h } */
  binAt(x, y) {
    const d = this.def,
      b = this.bins.find(b => x >= b.x && x <= b.x + b.w && y >= b.y && y <= b.y + b.h);
    if (b) return b;
    if (d.gives && x >= d.x && x <= d.x + 12 + this.basketW && y >= d.y && y <= d.y + d.h)
      return { id: d.gives, x: d.x + 12, y: d.y + 30, w: this.basketW, h: d.h - 40 };
    return null;
  }
  tap() {
    return false;
  }
}

class TrashStation {
  constructor(def) {
    this.def = def;
    this.lid = 0;
  }
  update(dt) {
    this.lid = Math.max(0, this.lid - dt * 3);
  }
  draw(ctx, t, game) {
    const d = this.def;
    Art.tray(ctx, d.x, d.y, d.w, d.h, d.label, '#3a9a4a');
    const cx = d.x + d.w / 2,
      cy = d.y + d.h / 2 + 6;
    ctx.beginPath();
    ctx.moveTo(cx - 28, cy - 28);
    ctx.lineTo(cx + 28, cy - 28);
    ctx.lineTo(cx + 22, cy + 42);
    ctx.lineTo(cx - 22, cy + 42);
    ctx.closePath();
    ctx.fillStyle = Art.lin(ctx, cx - 28, 0, cx + 28, 0, [
      [0, '#2f8a3a'],
      [0.4, '#5fd06a'],
      [1, '#246a2c'],
    ]);
    ctx.fill();
    ctx.lineWidth = 2.5;
    ctx.strokeStyle = '#1a4a20';
    ctx.stroke();
    for (const dx of [-10, 0, 10]) {
      ctx.strokeStyle = 'rgba(0,0,0,.25)';
      ctx.lineWidth = 3;
      ctx.beginPath();
      ctx.moveTo(cx + dx, cy - 18);
      ctx.lineTo(cx + dx * 0.8, cy + 34);
      ctx.stroke();
    }
    ctx.save();
    ctx.translate(cx - 32, cy - 30);
    ctx.rotate(-this.lid * 0.8);
    Art.rr(ctx, 0, -10, 64, 12, 6);
    ctx.fillStyle = '#3fa84a';
    ctx.fill();
    ctx.lineWidth = 2;
    ctx.strokeStyle = '#1a4a20';
    ctx.stroke();
    ctx.restore();
  }
  tap(x, y, game) {
    const d = this.def;
    if (x < d.x || x > d.x + d.w || y < d.y || y > d.y + d.h) return false;
    this.lid = 1;
    Sfx.play('tap');
    FX.float('DRAG FOOD IN HERE', d.x + d.w / 2, d.y + 10, '#ffffff', 18);
    return true;
  }
}

function makeStation(def) {
  if (def.kind === 'cook') return new CookStation(def);
  if (def.kind === 'source') return new SourceStation(def);
  return new TrashStation(def);
}
