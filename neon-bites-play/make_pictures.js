// Makes every picture for the Google Play page from the real game:  node make_pictures.js
const { chromium } = require('playwright');
const GAME = 'file://' + require('path').resolve(__dirname, '../neon-bites/index.html');
const SHOTS = __dirname + '/screenshots/', PICS = __dirname + '/pictures/';
(async () => {
  const b = await chromium.launch({ args: ['--allow-file-access-from-files'] });
  const p = await b.newPage({ viewport: { width: 960, height: 540 }, deviceScaleFactor: 2 });
  p.on('pageerror', e => console.log('ERROR', e.message));
  await p.goto(GAME);
  await p.waitForFunction(() => App.screen !== 'loading');
  await p.evaluate(() => {
    Save.write = () => {};
    Object.assign(Save.data, { tut: true, giftDay: Daily.day(), coins: 2480, difficulty: 'hard', owned: ['hotdog', 'donut', 'pizza', 'beach', 'taco', 'ramen', 'sushi'] });
  });
  const shot = async (name, ms = 700) => { await p.waitForTimeout(ms); await p.screenshot({ path: SHOTS + name + '.png' }); };
  // a busy kitchen: customers waiting, food cooking, food ready on the plates
  const kitchen = async (shop, level, time) => {
    await p.evaluate(([shop, level, time]) => {
      Save.switchShop(shop); App.startLevel(level);
      const g = App.game; g.introT = 0; g.gullT = 99; g.rudeT = -1; g.spawnT = 0; Eggs.ufoT = 0; if (time) g.time = time;
    }, [shop, level, time]);
    for (let i = 0; i < 9; i++) { await p.evaluate(() => { App.game.spawnT = 0; }); await p.waitForTimeout(450); }
    await p.evaluate(() => {
      const g = App.game, main = CONFIG.shop().main, tops = CONFIG.TOPPINGS;
      g.customers.forEach((c, i) => { c.patience = c.maxPatience * [0.95, 0.7, 0.85, 0.55, 0.9][i % 5]; });
      g.stations.filter(s => s.slots).forEach(s => s.slots.slice(0, 2).forEach(q => q.start && q.state === 'empty' && q.start()));
      g.plates.forEach((q, i) => { q.accept(main, { tops: tops.slice(0, 2 - (i % 2)) }); q.pop = 0; });
      g.combo = 4; g.comboT = 6; g.earned = 164; if (g.heat !== undefined) g.heat = 62;
    });
    await p.waitForTimeout(1500);
  };
  await kitchen('hotdog', 6); await shot('1-cook-and-serve', 100);
  await kitchen('sushi', 5); await shot('2-seventeen-shops', 100);
  await kitchen('pizza', 8, 24); await shot('3-neon-rush', 2500);
  await p.evaluate(() => { App.openMap(); }); await shot('4-town-map', 1800);
  await p.evaluate(() => { Save.switchShop('ramen'); App.go('upgrades'); }); await shot('5-upgrades');
  await p.evaluate(() => { Styles.open(App); }); await shot('6-styles');
  await p.evaluate(() => { Save.data.reg = Save.data.reg || {}; App.go('missions'); }); await shot('7-missions');
  await p.evaluate(() => { Save.switchShop('hotdog'); App.go('title'); }); await shot('8-start');
  // the banner at the top of the store page: 1024 x 500
  await p.setViewportSize({ width: 1024, height: 500 });
  await p.evaluate(async () => {
    window.requestAnimationFrame = () => 0;
    await new Promise(r => setTimeout(r, 300));
    const c = document.createElement('canvas'); c.width = 1024; c.height = 500;
    c.style.cssText = 'position:fixed;left:0;top:0;width:1024px;height:500px;z-index:9';
    const x = c.getContext('2d'), beach = Art.img('menu') || Art.img('beach'), k = Math.max(1024 / beach.width, 500 / beach.height);
    x.drawImage(beach, (1024 - beach.width * k) / 2, (500 - beach.height * k) / 2, beach.width * k, beach.height * k);
    x.save(); x.translate(512, 138); x.scale(1.22, 1.22); GUI.logo(x, 0, 0, 3.7); x.restore();
    const foods = ['hotdog', 'donut', 'pizza', 'beach', 'taco', 'sushi', 'icecream'];
    for (let n = 0; n < 2; n++) {
      if (n === 0) { foods.forEach(f => Art.img('food_' + f)); await new Promise(r => setTimeout(r, 1200)); }
      else foods.forEach((f, i) => { const d = Math.abs(i - 3); Save.data.shop = f; Art.food(x, CONFIG.SHOPS[f].main, 102 + i * 137, 418 - (d < 3 ? 12 : 0), 1.5, { cook: 1, tops: CONFIG.SHOPS[f].toppings.slice(0, 2) }); });
    }
    document.body.appendChild(c);
  });
  await p.screenshot({ path: PICS + 'banner-1024x500.png', scale: 'css' });
  await b.close();
})();
