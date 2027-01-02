/* =====================================================================
   TIPS – one is shown on every loading screen. Add a line to the list and
   it is in the game. Some only fit certain shops or difficulties.
   ===================================================================== */
const Tips = {
  last: '',
  list() {
    const next = Object.entries(CONFIG.SHOPS)
        .filter(([id]) => !Save.owns(id))
        .sort((a, b) => a[1].cost - b[1].cost)[0],
      more = next && next[1].cost - Save.data.coins;
    return [
      'Watch the hearts! Serve whoever is running out of patience first.',
      'Serve customers quickly one after another to build a combo and earn more.',
      'Fill the HEAT bar to start Fever. Tips are doubled while it lasts!',
      CONFIG.ruin().combo,
      `Plates full? Drag finished food into the ${CONFIG.keeper().toLowerCase()}.`,
      `Food in the ${CONFIG.keeper().toLowerCase()} goes off. Tap ${CONFIG.reheatWord()} to save it, but it only works once.`,
      'Ice cream goes in a freezer and sushi in a fridge. Cold food lasts longer there!',
      'Pour drinks before anyone asks. Drag full cups onto the drinks rack, where they wait.',
      'The faster you serve, the bigger the tip.',
      'Big shift coming up? The SHOP sells extra time and money boosts.',
      'Read what customers say! Their reviews make your restaurant better or worse.',
      'A FAMOUS restaurant gets more customers and 50% bigger tips.',
      CONFIG.servedCold()
        ? 'Food left too long on a plate is not fresh any more, and customers complain.'
        : 'Steam means the food is hot. Left too long on the plate, it goes cold and customers complain.',
      CONFIG.ruin().clear,
      'Earn almost three times the goal to get all 3 stars.',
      'The food critic or the boss drops in? Good food, in time! Their review counts five times.',
      'Auto server or auto cook? You can only have one of them in each restaurant.',
      'ACHIEVEMENTS give prizes like 2x money for a whole shift. You choose when to use them.',
      'Every shift has a challenge. Finish it for extra shells.',
      'A popular restaurant gets decorations. A bad one gets cobwebs!',
      'Made the wrong thing? Drag it into the trash.',
      'Upgrades only work in the shop where you buy them.',
      'Every shop has one gold upgrade that does something special.',
      'A red ! means there is something you can afford to buy.',
      'When the sun goes down it is Neon Rush! Everyone pays 50% more.',
      'Save finished food for the last 30 seconds. Neon Rush pays more!',
      'Seagull! Tap it before it reaches your food and you get a few shells.',
      'A rude customer who will not pay? Tap PAY UP! quickly, or kick them out.',
      'Kick out a rude customer and everyone else in the queue cheers up.',
      'Regulars remember you. Serve them often to earn hearts and gifts.',
      (r => `${r.name} is a regular. ${r.quirk}.`)(Regulars.LIST[Regulars.here()[Math.floor(Math.random() * 8)]]),
      'Zoom out on the map to see the whole town.',
      'Psst! 10 secret codes are hidden around the game. Your CODE BOOK in SETTINGS has hints.',
      'See something floating on the sea? Tap it!',
      'Strange visitors pass by the beach. Tap them! Page 2 of your CODE BOOK has hints.',
      'Tap the stars under your restaurant to read what customers think.',
      'Medium pays 10% more on every order, and Hard pays 25% more.',
      'Harder shops sell their food for more shells.',
      ...(CONFIG.customOrders()
        ? [
            'Every topping on an order earns you an extra shell.',
            'Check the little pictures under the food. They show which toppings to add.',
          ]
        : ['Want a challenge? Medium and Hard add toppings and more customers.']),
      ...(!next
        ? ['You own every shop in town. Amazing!']
        : more > 0
          ? [`Only ${CONFIG.CURRENCY}${GUI.num(more)} more to open ${next[1].name}!`]
          : [`You have enough shells to open ${next[1].name}. Check the map!`]),
    ];
  },
  pick() {
    const l = this.list().filter(t => t !== this.last);
    return (this.last = l[Math.floor(Math.random() * l.length)]);
  },
};
