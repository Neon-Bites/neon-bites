/* =====================================================================
   STYLES – new looks for the kitchen, bought with shells on the STYLES
   screen. Every restaurant has its own set, like the upgrades. The better
   the style, the more every order pays while it is in use.
   Saved per restaurant: Save.data.looks[shop] = { stove_gold: 1, … } (bought)
   and Save.data.worn[shop] = { stove: 'gold', … } (in use; '' = classic).
   The pictures are img/<thing>_<style>.webp (see js/sprites.js).
   ===================================================================== */
const Styles = {
  LOOKS: [
    // cost: times the restaurant's own price level. pay: extra pay for every order
    { key: '', name: 'CLASSIC', cost: 0, pay: 0, color: '#b5793a' },
    { key: 'candy', name: 'CANDY', cost: 250, pay: 0.01, color: '#ff6fae' },
    { key: 'galaxy', name: 'GALAXY', cost: 600, pay: 0.02, color: '#7a4ae0' },
    { key: 'neon', name: 'NEON', cost: 1400, pay: 0.04, color: '#12a8c8' },
    { key: 'gold', name: 'ROYAL GOLD', cost: 3000, pay: 0.06, color: '#e8a010' },
  ],
  PIECES: [
    { key: 'stove', name: 'STOVE', icon: 'flame' },
    { key: 'box', name: '', icon: 'clock' },
    { key: 'drinks', name: 'DRINKS', icon: 'jar' },
    { key: 'counter', name: 'COUNTER', icon: 'plate' },
    { key: 'bin', name: 'TRASH CAN', icon: 'trash' },
  ],
  piece: 0, // the tab that is open
  /* what a piece is called: the warmer is a freezer or a fridge in some restaurants */
  title(p) {
    return p.key === 'box' ? CONFIG.keeper() : p.key === 'stove' && Save.data.shop === 'icecream' ? 'MACHINE' : p.name;
  },
  worn(piece) {
    return ((Save.data.worn || {})[Save.data.shop] || {})[piece] || '';
  },
  has(piece, look) {
    return look === '' || !!((Save.data.looks || {})[Save.data.shop] || {})[`${piece}_${look}`];
  },
  cost(look) {
    const su = CONFIG.SHOP_UPGRADES[Save.data.shop];
    return Math.round((look.cost * su.costMult) / 10) * 10;
  },
  use(piece, look) {
    const w = (Save.data.worn = Save.data.worn || {}),
      s = (w[Save.data.shop] = w[Save.data.shop] || {});
    s[piece] = look;
    Save.write();
  },
  buy(piece, look) {
    const price = this.cost(look);
    if (this.has(piece, look.key) || Save.data.coins < price) return false;
    const l = (Save.data.looks = Save.data.looks || {}),
      s = (l[Save.data.shop] = l[Save.data.shop] || {});
    Save.data.coins -= price;
    s[`${piece}_${look.key}`] = 1;
    this.use(piece, look.key);
    return true;
  },
  bonus(piece) {
    return this.LOOKS.find(l => l.key === this.worn(piece)).pay;
  },
  /* how much more orders pay with everything that is in use */
  pay() {
    let n = 1;
    for (const p of this.PIECES) n += this.bonus(p.key);
    return n;
  },
  percent(n) {
    return Math.round(n * 100);
  },

  /* ---------- the screen ---------- */
  open(app) {
    this.piece = 0;
    if (!Save.data.styled) {
      Save.data.styled = 1;
      Save.write();
    }
    app.go('styles');
  },
  build(ui, app) {
    const C = CONFIG.COLORS,
      P = this.PIECES[this.piece];
    this.PIECES.forEach((p, i) =>
      ui.btn(
        44 + i * 176,
        84,
        168,
        42,
        this.title(p),
        () => {
          this.piece = i;
          ui.build(app);
        },
        i === this.piece ? C.yellow : '#ffffff',
        { size: 18, icon: this.title(p) === 'MACHINE' ? 'bolt' : p.icon, iconSize: 13 },
      ),
    );
    this.LOOKS.forEach((l, i) => {
      const on = this.worn(P.key) === l.key,
        have = this.has(P.key, l.key),
        price = this.cost(l),
        x = 52 + i * 176;
      if (on) return; // the one in use shows a sign instead
      if (have)
        ui.btn(
          x,
          368,
          152,
          40,
          'USE',
          () => {
            this.use(P.key, l.key);
            Sfx.play('place');
            ui.build(app);
          },
          C.cyan,
          { size: 21 },
        );
      else
        ui.btn(
          x,
          368,
          152,
          40,
          GUI.num(price),
          () => {
            if (this.buy(P.key, l)) {
              Sfx.play('cash');
              ui.build(app);
            }
          },
          C.green,
          { size: 21, icon: 'coin', disabled: Save.data.coins < price },
        );
    });
    ui.btn(370, 478, 220, 52, 'BACK', () => app.go('title'), '#ffffff', { size: 23, icon: 'back' });
  },
  draw(ctx, t, TX) {
    const P = this.PIECES[this.piece];
    GUI.box(ctx, 24, 40, 912, 428, 'STYLES', '#ff4fa0');
    GUI.shade(ctx, 5, 2, () => {
      Art.rr(ctx, 24, 6, 230, 28, 14);
      ctx.fillStyle = CONFIG.shop().color;
      ctx.fill();
    });
    Art.rr(ctx, 24, 6, 230, 28, 14);
    ctx.lineWidth = 3;
    ctx.strokeStyle = GUI.INK;
    ctx.stroke();
    GUI.fit(ctx, `${CONFIG.shop().name} only`, 139, 20.5, 17, 208, '#ffffff', 'center', 5);
    this.LOOKS.forEach((l, i) => {
      const x = 44 + i * 176,
        on = this.worn(P.key) === l.key;
      GUI.card(ctx, x, 138, 168, 278, on);
      GUI.fit(ctx, l.name, x + 84, 157, 20, 150, l.color, 'center');
      ctx.save();
      Art.rr(ctx, x + 8, 172, 152, 150, 12);
      ctx.fillStyle = Art.lin(ctx, 0, 172, 0, 322, [
        [0, '#9ae4ff'],
        [1, '#ffe9b8'],
      ]);
      ctx.fill();
      ctx.clip();
      Art.stylePic(ctx, P.key, l.key, x + 84, 247 + (on ? Math.sin(t * 3) * 2 : 0));
      ctx.restore();
      Art.rr(ctx, x + 8, 172, 152, 150, 12);
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = on ? '#4cc832' : '#c98a4a';
      ctx.stroke();
      Art.text(
        ctx,
        l.pay > 0 ? `+${this.percent(l.pay)}% shells` : 'normal pay',
        x + 84,
        344,
        17,
        l.pay > 0 ? '#2a8a1a' : TX,
        'center',
        0,
        900,
      );
      if (on) {
        GUI.icon(ctx, 'check', x + 50, 388, 12);
        Art.text(ctx, 'IN USE', x + 98, 389, 19, '#2a8a1a', 'center', 0, 900);
      }
    });
    Art.text(ctx, `Your styles here: every order pays +${this.percent(this.pay() - 1)}%`, 480, 441, 19, TX, 'center', 0, 900);
  },
};
