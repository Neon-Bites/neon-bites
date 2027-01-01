/* Sound effects and background music. The sounds themselves are in js/sounds.js (made by neon-bites-godot/tools/sounds.py).
   Browsers only allow sound after the first tap, so everything starts in unlock(). */
const Sfx = {
  ctx: null,
  out: null,
  muted: false,
  musicOff: false,
  musicVol: 0.7,
  soundVol: 0.7, // the sliders in SETTINGS, 0 to 1
  MUSIC: 0.6,
  FRY: 0.23, // how loud the music and the sizzling kitchen are with the slider at 100%
  bufs: {},
  loops: {},
  lastVol: -1,
  unlock() {
    if (!this.ctx) {
      try {
        this.ctx = new (window.AudioContext || window.webkitAudioContext)();
      } catch (e) {
        return;
      }
      this.out = this.ctx.createGain();
      this.out.gain.value = this.soundVol;
      this.out.connect(this.ctx.destination);
      for (const k of Object.keys(SOUNDS.data)) if (!(k in SOUNDS.loops)) this.load(k);
    }
    if (this.ctx.state === 'suspended' && !document.hidden) this.ctx.resume();
  },
  /* The song of a shop ('song_ramen') is its own file, js/songs/ramen.js. It is fetched when you first play there, and only one is kept unpacked. */
  asked: {},
  fetchSong(name) {
    if (this.asked[name]) return;
    this.asked[name] = true;
    const s = document.createElement('script');
    s.src = `js/songs/${name.slice(5)}.js`;
    s.onerror = () => {
      s.remove();
      setTimeout(() => {
        this.asked[name] = false;
      }, 5000);
    };
    document.head.append(s);
  },
  addSong(id, secs, data) {
    SOUNDS.loops['song_' + id] = secs;
    SOUNDS.data['song_' + id] = data;
  },
  load(name) {
    if (name in this.bufs || !this.ctx) return;
    if (!SOUNDS.data[name]) {
      this.fetchSong(name);
      return;
    }
    if (name.startsWith('song_'))
      for (const k of Object.keys(this.bufs))
        if (k.startsWith('song_')) {
          this.kill(k);
          delete this.bufs[k];
        }
    this.bufs[name] = null;
    const s = atob(SOUNDS.data[name]),
      a = new Uint8Array(s.length);
    for (let i = 0; i < s.length; i++) a[i] = s.charCodeAt(i);
    this.ctx.decodeAudioData(
      a.buffer,
      b => {
        if (name in this.bufs) this.bufs[name] = b;
      },
      () => {},
    );
  },
  play(name, rate = 1) {
    const b = this.bufs[name];
    if (this.muted || !b) return;
    const s = this.ctx.createBufferSource();
    s.buffer = b;
    s.playbackRate.value = rate;
    s.connect(this.out);
    s.start();
  },
  /* a loop towards a loudness: slowly between two songs, at once (fast) when the player moves a slider */
  loop(name, vol, to, fast) {
    let l = this.loops[name];
    if (!vol && !l) return;
    if (!l) {
      this.load(name);
      if (!this.bufs[name]) return;
      const s = this.ctx.createBufferSource(),
        g = this.ctx.createGain(),
        m = 0.25;
      s.buffer = this.bufs[name];
      s.loop = true;
      s.loopStart = m;
      s.loopEnd = m + SOUNDS.loops[name];
      g.gain.value = 0;
      s.connect(g).connect(to);
      s.start(0, m);
      l = this.loops[name] = { s, g, vol: 0, off: 0 };
    }
    const now = this.ctx.currentTime;
    if (l.vol !== vol) {
      l.vol = vol;
      l.off = now + 2;
      l.g.gain.cancelScheduledValues(now);
      l.g.gain.setTargetAtTime(vol, now, fast ? 0.015 : 0.25);
    }
    if (!vol && now > l.off) this.kill(name);
  },
  /* silent right now, no fading */
  kill(name) {
    const l = this.loops[name];
    if (l) {
      l.g.disconnect();
      l.s.stop();
      delete this.loops[name];
    }
  },
  /* called every frame with what should be playing; quiet = the game is paused */
  music(track, quiet) {
    if (!this.ctx) return;
    const v = this.musicOff ? 0 : this.musicVol * this.MUSIC,
      fast = v !== this.lastVol;
    this.lastVol = v;
    for (const t of new Set([track, ...Object.keys(this.loops)]))
      if (t === 'fry') continue;
      else if (!v) this.kill(t);
      else this.loop(t, t === track ? v * (quiet ? 0.4 : 1) : 0, this.ctx.destination, fast);
  },
  fry(on) {
    if (!this.ctx) return;
    this.out.gain.value = this.muted ? 0 : this.soundVol; // everything but the music goes through here
    this.loop('fry', on ? this.FRY : 0, this.out);
  },
};
document.addEventListener('visibilitychange', () => {
  if (Sfx.ctx) document.hidden ? Sfx.ctx.suspend() : Sfx.ctx.resume();
});
