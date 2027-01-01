/* =====================================================================
   INPUT – Pointer Events cover mouse (PC) and touch (phones) with one
   code path. Screen pixels are converted to the game's logical units.
   ===================================================================== */
const Input = {
  init(canvas, onTap, onMove, onUp, onArrow, zoom) {
    /* Two fingers on the map = pinch: zoom.pinch(how much, middle x, middle y, moved x, moved y). Elsewhere every finger is its own tap. */
    const fingers = new Map();
    let pinch = null;
    const spread = () => {
      const [a, b] = [...fingers.values()];
      return { d: Math.max(20, Math.hypot(a[0] - b[0], a[1] - b[1])), x: (a[0] + b[0]) / 2, y: (a[1] + b[1]) / 2 };
    };
    const lift = e => {
      fingers.delete(e.pointerId);
      if (!pinch) return false;
      if (fingers.size < 2) {
        pinch = null;
        if (fingers.size) zoom.end(...[...fingers.values()][0]);
      } else pinch = spread();
      return true;
    };
    const ARROWS = { ArrowLeft: [-1, 0], ArrowRight: [1, 0], ArrowUp: [0, -1], ArrowDown: [0, 1] },
      held = new Set(); // two at once = diagonal
    const arrows = () => {
      let x = 0,
        y = 0;
      for (const k of held) {
        x += ARROWS[k][0];
        y += ARROWS[k][1];
      }
      onArrow && onArrow(x, y);
    };
    const pos = e => {
      const r = canvas.getBoundingClientRect(),
        V = CONFIG.VIEW;
      return [((e.clientX - r.left) / r.width) * (CONFIG.W + 2 * V.x) - V.x, ((e.clientY - r.top) / r.height) * (CONFIG.H + 2 * V.y) - V.y];
    };
    canvas.addEventListener('pointermove', e => {
      if (fingers.has(e.pointerId)) fingers.set(e.pointerId, pos(e));
      if (pinch) {
        const n = spread();
        zoom.pinch(n.d / pinch.d, n.x, n.y, n.x - pinch.x, n.y - pinch.y);
        pinch = n;
        return;
      }
      UI.mouse = e.pointerType === 'mouse' ? pos(e) : null;
      const [x, y] = pos(e);
      onMove && onMove(x, y, undefined, undefined, e.pointerId);
    });
    window.addEventListener('pointerup', e => {
      Sfx.unlock();
      if (!lift(e) && onUp) {
        const [x, y] = pos(e);
        onUp(x, y, e.pointerId);
      }
    }); // (on a phone, sound may only start when the finger lifts)
    window.addEventListener('pointercancel', e => !lift(e) && onUp && onUp(null, null, e.pointerId)); // the phone took the touch away (call, gesture)
    canvas.addEventListener(
      'wheel',
      e => {
        // wheel or trackpad pinch = zoom at the mouse, shift + wheel = sideways
        e.preventDefault();
        const u = e.deltaMode ? 30 : 1,
          d = Math.max(-150, Math.min(150, (e.deltaY || e.deltaX) * u));
        if (e.shiftKey) onMove(null, null, d, 0);
        else zoom.wheel(Math.exp(-d * (e.ctrlKey ? 0.01 : 0.002)), ...pos(e));
      },
      { passive: false },
    );
    canvas.addEventListener(
      'pointerdown',
      e => {
        e.preventDefault();
        Sfx.unlock(); // browsers only allow audio after a user gesture
        const [x, y] = pos(e);
        fingers.set(e.pointerId, [x, y]);
        try {
          canvas.setPointerCapture(e.pointerId);
        } catch (_) {} // keep following when a drag leaves the picture
        if (fingers.size === 2 && zoom.start()) {
          pinch = spread();
          return;
        }
        if (pinch) {
          pinch = spread();
          return;
        }
        onTap(x, y, undefined, e.pointerId);
      },
      { passive: false },
    );
    canvas.addEventListener('contextmenu', e => e.preventDefault());
    window.addEventListener('keydown', e => {
      if (!e.ctrlKey && !e.metaKey && Secrets.key(e.key)) {
        e.preventDefault();
        return;
      }
      if (e.key === 'Escape' && (App.screen === 'code' || App.screen === 'book')) {
        App.go(App.screen === 'code' ? 'settings' : 'code');
        return;
      }
      if (e.key === 'Escape' || e.key === 'p') onTap(-1, -1, 'pause');
      if (e.key === '+' || e.key === '=') zoom.wheel(1.35);
      if (e.key === '-' || e.key === '_') zoom.wheel(1 / 1.35);
      if (ARROWS[e.key]) {
        e.preventDefault();
        if (!held.has(e.key)) {
          held.add(e.key);
          arrows();
          if (App.screen === 'map' && !UI.shopCard) Secrets.move(...ARROWS[e.key]);
        }
      }
    });
    window.addEventListener('blur', () => {
      held.clear();
      fingers.clear();
      pinch = null;
    });
    window.addEventListener('keyup', e => {
      if (held.delete(e.key)) arrows();
    });
  },
};
