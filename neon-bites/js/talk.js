/* =====================================================================
   TALK – what customers say while they are here, and the RUDE customers.
   Everybody says hello, speaks up while waiting, and does something with
   their body to match. Reviews (js/reviews.js) are what they say at the end.

   A rude customer orders and eats like anyone else, but then refuses to
   pay. Two buttons appear:
     PAY UP!    tap it a few times, quickly: they give in and pay extra
     KICK OUT   one tap: they fly out. No money, but the place is free again
                and everyone else in the queue cheers up
   Do nothing and they run off without paying.
   Only switched on by App.startLevel, so the tutorial has no rude ones.
   ===================================================================== */
const Talk = {
  HELLO: ['Hi there!', 'Hello, chef!', 'Something smells good!', "I'm so hungry!", 'Lovely day today!', 'Good to be back!'],
  OWN: [
    // same order as Regulars.LIST
    ['Hello, neighbour!', 'I brought flowers!'],
    ['Lifeguard on a break!', 'All safe out there!'],
    ['What a sunset today!', 'No hurry at all!'],
    ['Dude! Surf is up!', 'Quick bite, dude!'],
    ['Timer starts... now!', 'Ready, set, cook!'],
    ['Ah, the good old days!', 'Take your time, dear.'],
    ['Just a normal customer!', 'Smile for my blog!'],
    ['Is it night yet?', 'Good evening!'],
    ['Drop the beat, chef!', 'I love this rhythm!'],
    ["Sorry I'm late!", 'What time is it?'],
    ['Party time!', "Let's celebrate!"],
    ['Ahoy, chef!', 'Arr, feed this sailor!'],
    ['I counted my coins twice!', 'Can I sit at the front?'],
    ['Hello, sweetheart!', 'What lovely manners!'],
    ['I danced all the way here!', 'Turn up the music!'],
    ['Strong people need a break!', 'I carried my chair here!'],
    ['I have five minutes!', 'Exam day today!'],
    ['Rock and roll, chef!', 'Loud enough for you?'],
    ['I can count to a hundred!', 'Look, I lost a tooth!'],
    ['Nothing to report!', 'Everything in order here?'],
    ['Just a quick stop!', 'Kilometre twenty!'],
    ['Bravo, bravo!', 'La la laaa!'],
    ['My taxi is right outside!', 'The meter is running!'],
    ['Say hi to my viewers!', 'We are live, chef!'],
    ['Howdy, chef!', 'My horse says hello!'],
    ['So warm here! I love it!', 'Where I live it snows.'],
    ['Boom, tap, boom!', 'Feel that beat!'],
    ['Simply fascinating!', 'Is it Tuesday?'],
    ['What beautiful colours!', 'Please hold still!'],
    ['Ding ding! Round one!', 'The champ is here!'],
    ['It is my birthday! Again!', 'Did you bring balloons?'],
    ['That is a good first line!', 'I write everything down.'],
    ['Ahoy, landlubbers!', 'Where is the treasure?'],
    ['On my tiptoes!', 'The show starts soon!'],
    ['The light is perfect!', 'Art takes time!'],
    ['You may greet me!', 'A table for a queen!'],
    ['The fish are hiding!', 'Slowly does it.'],
    ['Three, two, one, hello!', 'The moon looks good today!'],
    ['Did you know? Crabs dance!', 'I am on page two hundred!'],
    ['Game, set, match!', 'Quick serve, please!'],
    ['New high score!', 'One more level!'],
    ['Smell this flower!', 'Good morning, sunshine!'],
    ['Skål, my friend!', 'The sea was wild today!'],
    ['Colours, colours, colours!', 'Style is everything!'],
    ['Gooooal!', 'What a match today!'],
    ['Hocus pocus!', 'The stars told me to come.'],
    ['Bow to the king!', 'My castle has a tower!'],
    ['A song for the chef!', 'Olé, my friend!'],
    ['Special delivery: me!', 'Post for the chef!'],
    ['My bees say hello!', 'Sweet day, chef!'],
    ['Good food needs time!', 'That smells right!'],
    ['I have questions!', 'Nobody leave the room!'],
    ['My bus is waiting!', 'Next stop: lunch!'],
    ['Clear skies today!', 'Just landed, chef!'],
    ['Engine is still warm!', 'Zoom zoom, dear!'],
    ['Nothing but net!', 'Pass me a plate!'],
    ['I smell like seagull, sorry!', 'Be nice to animals!'],
    ['Abracadabra!', 'Nothing up my sleeve!'],
    ['What a lovely wind!', 'Look up, chef!'],
    ['Anything dripping here?', 'Quick lunch, chef!'],
    ['The water is lovely!', 'I saw an octopus!'],
    ['Tick tock, chef!', 'Right on time!'],
    ['Who needs a repair?', 'Hands are clean! Nearly.'],
    ['Use the bin, please!', 'Spotless today!'],
  ],
  WAIT: ['Is it ready yet?', 'Almost done, chef?', 'My tummy is rumbling!', 'Still waiting here!', 'Any minute now...'],
  HURRY: ['Hurry up, please!', "I can't wait much longer!", 'Hello? My food!', "I'm about to leave!"],
  MORE: ['Yay! And the rest?', 'Great! One more thing!', 'Yum! Keep it coming!'],
  BRAVO: ['Bravo, chef!', 'Good riddance!', 'Finally some peace!', 'Well done!'],
  // the food critic and the boss, same order as Shift.VIPS
  VIP: [
    ['Impress me!', 'My pen is ready.', 'I expect the best.'],
    ['Show me how you work!', 'I am watching you!', 'Time is money!'],
  ],

  RUDE: [
    // img/person90 and 91
    { name: 'Grumpy Gus', color: '#ff9a8a' },
    { name: 'Madam Snoot', color: '#ff9a8a' },
  ],
  R_HELLO: ['Oi! Food! Now!', 'Out of my way!', 'What a dump!', 'You there! Hurry!'],
  R_WAIT: ['Are you asleep?', 'My cat cooks faster!', 'Useless service!'],
  R_NO: ["I'm not paying!", 'Pay? For THAT?', 'Money? Ha! No.', 'It was awful. No pay!'],
  R_PAID: ['Fine! Take it!', 'Okay, okay! Here!', 'Alright, stop shouting!'],
  R_KICK: ['Heeey! Put me down!', 'You will regret this!', 'Not my new shoes!'],
  R_RUN: ['Ha ha! Free food!', 'Bye bye, loser!', 'Catch me if you can!'],
  FROM: 2, // first level with rude customers
  TIME: 9, // seconds until they run off without paying
  FEE: 10, // extra shells when they give in
  need: () => ({ easy: 3, normal: 4, hard: 5 })[Save.data.difficulty] || 4, // taps on PAY UP!

  // someone who only wants a drink (or only waits for the drink) does not talk about food
  THIRSTY: {
    "I'm so hungry!": "I'm so thirsty!",
    'Something smells good!': 'A cold drink, please!',
    'Quick bite, dude!': 'Quick drink, dude!',
    'Ready, set, cook!': 'Ready, set, pour!',
    'Arr, feed this sailor!': 'Arr, a thirsty sailor!',
    'My tummy is rumbling!': 'My mouth is so dry!',
    'Hello? My food!': 'Hello? My drink!',
    'Oi! Food! Now!': 'Oi! Drink! Now!',
    'My cat cooks faster!': 'My cat pours faster!',
    'Ha ha! Free food!': 'Ha ha! Free drinks!',
    'Finally! I was starving.': 'Finally! I was so thirsty.',
    'Still no food? Bye!': 'Still no drink? Bye!',
    'Good food, smoky kitchen!': 'Good drink, smoky kitchen!',
    'Good food, sticky kitchen!': 'Good drink, sticky kitchen!',
    'Good food, messy kitchen!': 'Good drink, messy kitchen!',
  },
  // ice cream and sushi: nothing is cooking, so nothing smells of cooking
  COOL: {
    icecream: {
      'Something smells good!': 'Everything looks so good!',
      'Ready, set, cook!': 'Ready, set, scoop!',
      'My cat cooks faster!': 'My cat scoops faster!',
    },
    sushi: {
      'Something smells good!': 'Everything looks so good!',
      'Ready, set, cook!': 'Ready, set, roll!',
      'My cat cooks faster!': 'My cat rolls faster!',
    },
  },
  // hellos that only make sense at a certain time of the day
  DAY: ['Lovely day today!', 'Good morning, sunshine!', 'Is it night yet?', 'The light is perfect!'],
  EVENING: ['Good evening!', 'What a sunset today!'],
  fit(c, line) {
    const left = c.order.filter(o => !o.done),
      all = left.length ? left : c.order;
    if (all.every(o => o.id === 'soda')) return this.THIRSTY[line] || line;
    return (this.COOL[Save.data.shop] || {})[line] || line;
  },
  last: '',
  pick(list) {
    const l = list.filter(x => x !== this.last);
    return (this.last = l.length ? l[Math.floor(Math.random() * l.length)] : list[0]);
  },

  /* ---------- everybody ---------- */
  hello(c, game) {
    const list = c.rude
        ? this.R_HELLO
        : c.critic
          ? this.VIP[c.who - Shift.FACE]
          : Math.random() < 0.5 && this.OWN[c.who]
            ? this.OWN[c.who]
            : this.HELLO,
      late = game.rush || game.dusk > 0.5;
    c.speak(
      this.pick(
        list.filter(l => !(late ? this.DAY : this.EVENING).includes(l) && (l !== 'Good to be back!' || Regulars.visits(c.who) > 0)),
      ),
      1.7,
    );
    c.gesture(c.rude ? 'fist' : 'wave', 1.3);
  },
  /* something arrived, but not everything yet */
  more(c) {
    const one = c.order.filter(o => !o.done).length === 1;
    c.speak(this.pick(this.MORE.filter(l => one || l !== 'Great! One more thing!')), 1.4);
  },
  /* They speak up twice while waiting: at a bit over half of their patience, and when they are nearly gone. */
  waiting(c) {
    if (c.asked === 0 && c.frac < 0.58) {
      c.asked = 1;
      c.speak(this.pick(c.rude ? this.R_WAIT : this.WAIT), 1.7);
      c.gesture(c.rude ? 'fist' : 'cross', 1.7);
    }
    if (c.asked === 1 && c.frac < 0.24) {
      c.asked = 2;
      c.speak(this.pick(c.rude ? this.R_WAIT : this.HURRY), 1.8);
      c.gesture('fist', 1.8);
    }
  },
  /* the words, on a small bubble at the edge of the counter, so face and hands stay in view (game units) */
  drawWord(ctx, c) {
    if (c.wordT <= 0 || !c.word) return;
    const k = Math.min(1, c.wordT / 0.12, Math.max(0.1, c.wordAge / 0.12)),
      w = Math.min(188, GUI.width(ctx, c.word, 14.5) + 24),
      z = CONFIG.folkZoom(), // it must stay on the screen, also when the people are bigger
      half = w / 2 + 4 / z,
      x = c.x + Math.max(half - (c.x + CONFIG.VIEW.x) / z, Math.min((CONFIG.W + CONFIG.VIEW.x - c.x) / z - half, 0)),
      y = 251;
    ctx.save();
    ctx.translate(x, y);
    ctx.scale(k, k);
    ctx.beginPath();
    ctx.moveTo(-9, -9);
    ctx.lineTo(0, -22);
    ctx.lineTo(9, -9);
    ctx.closePath();
    ctx.lineWidth = 5;
    ctx.lineJoin = 'round';
    ctx.strokeStyle = c.rude ? '#c8281e' : GUI.INK;
    ctx.stroke();
    Art.rr(ctx, -w / 2, -14, w, 28, 14);
    ctx.stroke();
    ctx.fillStyle = c.rude ? '#ffe4de' : '#fffaf0';
    ctx.fill();
    ctx.beginPath();
    ctx.moveTo(-8, -10);
    ctx.lineTo(0, -20);
    ctx.lineTo(8, -10);
    ctx.closePath();
    ctx.fill();
    GUI.fit(ctx, c.word, 0, 1, 14.5, w - 18, c.rude ? '#b81e14' : '#5a2e12', 'center');
    ctx.restore();
  },

  /* ---------- rude customers ---------- */
  begin(game) {
    game.rudeT = game.level >= this.FROM && !Secrets.on('polite') ? game.time - 14 - Math.random() * 20 : -1;
  }, // the next one comes when this much time is left
  arrive(game, c) {
    if (game.rudeT < 0 || game.time > game.rudeT || c.critic || game.customers.some(o => o !== c && o.rude)) return;
    game.rudeT = game.time - 32 - Math.random() * 26;
    if (game.rudeT < 12) game.rudeT = -1;
    this.make(c, Math.floor(Math.random() * this.RUDE.length));
  },
  make(c, i) {
    c.rude = true;
    c.who = 90 + i;
    c.look.who = 90 + i;
    c.reg = this.RUDE[i];
    c.hearts = 0;
  },
  /* The order is complete, but they will not pay. */
  refuse(game, c) {
    c.state = 'refusing';
    c.end = 0;
    c.joy = 0;
    c.nag = 0;
    c.sulk = this.TIME;
    c.wordT = 0;
    c.line = this.pick(this.R_NO);
  },
  update(dt, game, c) {
    const was = c.end;
    c.end += dt;
    c.munch(was, c.end);
    if (c.end < Reviews.EAT) return;
    if (was < Reviews.EAT) {
      Sfx.play('angry');
      if (!Save.data.rude) {
        FX.float('Tap PAY UP! fast, or KICK them OUT!', CONFIG.W / 2, 400, '#ffffff', 26, 3);
        Save.data.rude = 1;
      }
    }
    c.sulk -= dt;
    c.nag = Math.max(0, c.nag - dt * 0.7);
    c.flinch = Math.max(0, c.flinch - dt);
    if (c.sulk > 0) return;
    c.leave(false);
    c.gone_ = 'ran';
    c.stay = 0.7;
    c.speak(this.pick(this.R_RUN), 1.6);
    game.dodged++;
    game.combo = 0;
    game.comboT = 0; // too late: they got away with it
    Sfx.play('nope');
    FX.float('RAN OFF WITHOUT PAYING!', CONFIG.W / 2, 372, '#ff7a6a', 28, 2);
  },
  /* the two buttons: [x, y, w, h] */
  rects(c) {
    return { pay: [c.x - 86, 90, 84, 44], kick: [c.x + 2, 90, 84, 44] };
  },
  tap(game, x, y) {
    for (const c of game.customers) {
      if (c.state !== 'refusing' || c.end < Reviews.EAT) continue;
      const R = this.rects(c),
        px = c.x + (x - c.x) / CONFIG.folkZoom(),
        on = r => px >= r[0] - 1 && px <= r[0] + r[2] + 1 && y >= r[1] - 8 && y <= r[1] + r[3] + 14;
      if (on(R.pay)) {
        this.nagging(game, c);
        return true;
      }
      if (on(R.kick)) {
        this.kick(game, c);
        return true;
      }
    }
    return false;
  },
  nagging(game, c) {
    c.nag += 1;
    c.flinch = 0.16;
    Sfx.play('ding', 0.8 + 0.1 * c.nag);
    FX.puff(c.x, 150, '#ffffff', 2, 5, 30);
    if (c.nag < this.need() - 0.5) return; // (it sinks a little between taps)
    c.gone_ = 'paid';
    Sfx.play('cash');
    game.pay(c, false);
    c.speak(this.pick(this.R_PAID), 1.7);
    c.stay = 1.2;
    c.end = Reviews.EAT;
  },
  kick(game, c) {
    c.leave(false);
    c.gone_ = 'kicked';
    c.stay = 0;
    c.end = 0;
    c.speak(this.pick(this.R_KICK), 1.6);
    game.kicked++;
    Secrets.clue('LOSTWALLET');
    Sfx.play('whoosh');
    FX.puff(c.x, 200, '#ffffff', 10, 9, 50);
    FX.shake = 7;
    FX.float('KICKED OUT!', c.x, 300, '#ffe14d', 32, 1.5);
    let first = true;
    for (const o of game.customers)
      if (o.state === 'waiting' && !o.rude) {
        o.joy = 1;
        o.patience = Math.min(o.maxPatience, o.patience + o.maxPatience * 0.15);
        if (first) o.speak(this.pick(this.BRAVO), 1.5);
        first = false;
      }
  },
  drawPanel(ctx, c, t) {
    if (c.state !== 'refusing' || c.end < Reviews.EAT) return;
    const k = Math.min(1, (c.end - Reviews.EAT) / 0.15 + 0.1),
      R = this.rects(c),
      left = Math.max(0, Math.ceil(this.need() - 0.5 - c.nag));
    ctx.save();
    ctx.translate(c.x, 156);
    ctx.scale(k, k);
    ctx.translate(-c.x, -156);
    ctx.lineJoin = 'round';
    ctx.beginPath();
    ctx.moveTo(c.x - 11, 146);
    ctx.lineTo(c.x, 163);
    ctx.lineTo(c.x + 11, 146);
    ctx.closePath();
    ctx.lineWidth = 7;
    ctx.strokeStyle = '#c8281e';
    ctx.stroke();
    Art.rr(ctx, c.x - 91, 59, 182, 90, 15);
    ctx.stroke();
    ctx.fillStyle = '#ffe4de';
    ctx.fill();
    ctx.beginPath();
    ctx.moveTo(c.x - 10, 145);
    ctx.lineTo(c.x, 160);
    ctx.lineTo(c.x + 10, 145);
    ctx.closePath();
    ctx.fill();
    GUI.fit(ctx, c.line, c.x, 75, 17, 168, '#b81e14', 'center');
    const button = (r, color, label, sub, pop) => {
      const [x, y, w, h] = r;
      ctx.save();
      ctx.translate(x + w / 2, y + h / 2);
      ctx.scale(pop, pop);
      Art.rr(ctx, -w / 2 + 1, -h / 2, w - 2, h, 11);
      ctx.lineWidth = 5;
      ctx.strokeStyle = GUI.INK;
      ctx.stroke();
      ctx.fillStyle = GUI.gloss(ctx, color, -h / 2, h);
      ctx.fill();
      Art.text(ctx, label, 0, -7, 15.5, '#ffffff', 'center', 5, 900);
      Art.text(ctx, sub, 0, 11, 12, '#ffffff', 'center', 4, 900);
      ctx.restore();
    };
    button(R.pay, '#35b52a', 'PAY UP!', left > 1 ? `tap ${left} times` : 'once more!', c.flinch > 0 ? 0.92 : 1 + 0.03 * Math.sin(t * 9));
    button(R.kick, '#e8402a', 'KICK OUT', 'no money', 1);
    GUI.bar(ctx, c.x - 80, 138, 160, 8, c.sulk / this.TIME, '#ff8a2a'); // time until they run
    ctx.restore();
  },
};
