/* The free demo on the website: only Chef Pip's tutorial and the trial game at its end. Everything else asks the player to download the game.
   Loaded after the game's own files, which stay as they are. */
(() => {
  const OPEN = ['loading', 'welcome', 'tutorial', 'tutdone', 'title', 'settings'],
    MORE = 'To play more, download the game!';
  const wall = document.getElementById('wall'),
    badge = document.getElementById('badge');
  const ask = why => {
    document.getElementById('why').textContent = why;
    if (fingers) waiting = true;
    else show();
  };
  /* The window only opens once the finger is off the screen, and ignores the click that the same tap still sends: it must not press a button in it. */
  let fingers = 0,
    waiting = false,
    opened = 0;
  const show = () => {
    waiting = false;
    if (wall.open) return;
    opened = performance.now();
    wall.showModal();
  };
  const off = () => {
    fingers = 0;
    if (waiting) setTimeout(show, 30);
  };
  window.addEventListener('pointerdown', () => (fingers = 1), true);
  window.addEventListener('pointerup', off, true);
  window.addEventListener('pointercancel', off, true);
  window.addEventListener('blur', off);
  wall.addEventListener(
    'click',
    e => {
      if (performance.now() - opened > 350) return;
      e.preventDefault();
      e.stopPropagation();
    },
    true,
  );
  badge.onclick = () => ask('You are playing the free demo.');

  /* no levels: only the tutorial and its trial game can start a kitchen */
  App.loadLevel = App.startLevel = () => ask('Every level is waiting for you in the full game.');
  App.openMap = () => ask('Open more restaurants on the town map in the full game.');
  const WHY = {
    levels: 'Every level is waiting for you in the full game.',
    upgrades: 'Make your kitchen faster and better in the full game.',
    shop: 'The boost shop is in the full game.',
    styles: 'Dress up your kitchen in the full game.',
    regulars: 'Make friends with your regulars in the full game.',
    reviews: 'See what customers say about you in the full game.',
    awards: 'Win achievements in the full game.',
    missions: 'Missions are in the full game.',
    daily: 'Get a gift every day in the full game.',
    code: 'Find the secret codes in the full game.',
  };
  const go = App.go.bind(App);
  App.go = screen => (OPEN.includes(screen) ? go(screen) : ask(WHY[screen] || 'This is in the full game.'));
  Styles.open = () => App.go('styles');
  Missions.open = () => App.go('missions');
  Reviews.open = () => App.go('reviews');
  Tutorial.GIFT = 0; // there is nothing to buy here
  Daily.ready = () => false;
  Secrets.title = () => false;
  Art.needTown = () => {}; // the map's pictures are not on the website

  /* SKIP leaves out the lesson, not the trial game */
  const skip = Tutorial.skip.bind(Tutorial);
  Tutorial.skip = () => {
    if (!Tutorial.real) Tutorial.start(true);
    else if (Tutorial.phase === 'lesson') Tutorial.beginTrial();
    else skip();
  };

  const LOCKED = ['MAP', 'UPGRADES', 'LEVELS', 'SHOP', 'STYLES', 'REGULARS', 'ACHIEVEMENTS', 'MISSIONS', 'TODAY', 'EASY', 'MEDIUM', 'HARD', 'SECRET CODE', 'RESET'];
  const build = UI.build.bind(UI);
  UI.build = app => {
    build(app);
    for (const b of UI.buttons) {
      if (App.screen === 'title' && b.label === 'PLAY') {
        b.onTap = () => Tutorial.start(true);
        b.sub = 'TRIAL GAME';
      }
      if (b.label.startsWith('PLAY LEVEL')) b.label = 'PLAY MORE';
      if (!LOCKED.includes(b.label)) continue;
      b.alert = false;
      b.locked = true;
      if (['EASY', 'MEDIUM', 'HARD'].includes(b.label)) b.onTap = () => ask('Easy, Medium and Hard are in the full game.');
      if (b.label === 'RESET') b.onTap = () => ask('You are playing the free demo.');
    }
  };
  const render = UI.render.bind(UI);
  UI.render = (ctx, app, t) => {
    render(ctx, app, t);
    badge.hidden = App.screen !== 'title';
    if (!['title', 'settings'].includes(App.screen) || (App.screen === 'settings' && UI.age < 0.4)) return;
    for (const b of UI.buttons) if (b.locked) GUI.icon(ctx, 'lock', b.x + b.w - 9, b.y + 9, 9);
  };
  document.getElementById('more').textContent = MORE;
})();
