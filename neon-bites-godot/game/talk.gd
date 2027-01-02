# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Talk
extends RefCounted

static var HELLO
static var OWN
static var WAIT
static var HURRY
static var MORE
static var BRAVO
static var VIP
static var RUDE
static var R_HELLO
static var R_WAIT
static var R_NO
static var R_PAID
static var R_KICK
static var R_RUN
static var FROM
static var TIME
static var FEE
static var THIRSTY
static var COOL
static var DAY
static var EVENING
static var last

static func setup():
	pass
	HELLO = ["Hi there!", "Hello, chef!", "Something smells good!", "I'm so hungry!", "Lovely day today!", "Good to be back!"]
	OWN = [["Hello, neighbour!", "I brought flowers!"], ["Lifeguard on a break!", "All safe out there!"], ["What a sunset today!", "No hurry at all!"], ["Dude! Surf is up!", "Quick bite, dude!"], ["Timer starts... now!", "Ready, set, cook!"], ["Ah, the good old days!", "Take your time, dear."], ["Just a normal customer!", "Smile for my blog!"], ["Is it night yet?", "Good evening!"], ["Drop the beat, chef!", "I love this rhythm!"], ["Sorry I'm late!", "What time is it?"], ["Party time!", "Let's celebrate!"], ["Ahoy, chef!", "Arr, feed this sailor!"], ["I counted my coins twice!", "Can I sit at the front?"], ["Hello, sweetheart!", "What lovely manners!"], ["I danced all the way here!", "Turn up the music!"], ["Strong people need a break!", "I carried my chair here!"], ["I have five minutes!", "Exam day today!"], ["Rock and roll, chef!", "Loud enough for you?"], ["I can count to a hundred!", "Look, I lost a tooth!"], ["Nothing to report!", "Everything in order here?"], ["Just a quick stop!", "Kilometre twenty!"], ["Bravo, bravo!", "La la laaa!"], ["My taxi is right outside!", "The meter is running!"], ["Say hi to my viewers!", "We are live, chef!"], ["Howdy, chef!", "My horse says hello!"], ["So warm here! I love it!", "Where I live it snows."], ["Boom, tap, boom!", "Feel that beat!"], ["Simply fascinating!", "Is it Tuesday?"], ["What beautiful colours!", "Please hold still!"], ["Ding ding! Round one!", "The champ is here!"], ["It is my birthday! Again!", "Did you bring balloons?"], ["That is a good first line!", "I write everything down."], ["Ahoy, landlubbers!", "Where is the treasure?"], ["On my tiptoes!", "The show starts soon!"], ["The light is perfect!", "Art takes time!"], ["You may greet me!", "A table for a queen!"], ["The fish are hiding!", "Slowly does it."], ["Three, two, one, hello!", "The moon looks good today!"], ["Did you know? Crabs dance!", "I am on page two hundred!"], ["Game, set, match!", "Quick serve, please!"], ["New high score!", "One more level!"], ["Smell this flower!", "Good morning, sunshine!"], ["Skål, my friend!", "The sea was wild today!"], ["Colours, colours, colours!", "Style is everything!"], ["Gooooal!", "What a match today!"], ["Hocus pocus!", "The stars told me to come."], ["Bow to the king!", "My castle has a tower!"], ["A song for the chef!", "Olé, my friend!"], ["Special delivery: me!", "Post for the chef!"], ["My bees say hello!", "Sweet day, chef!"], ["Good food needs time!", "That smells right!"], ["I have questions!", "Nobody leave the room!"], ["My bus is waiting!", "Next stop: lunch!"], ["Clear skies today!", "Just landed, chef!"], ["Engine is still warm!", "Zoom zoom, dear!"], ["Nothing but net!", "Pass me a plate!"], ["I smell like seagull, sorry!", "Be nice to animals!"], ["Abracadabra!", "Nothing up my sleeve!"], ["What a lovely wind!", "Look up, chef!"], ["Anything dripping here?", "Quick lunch, chef!"], ["The water is lovely!", "I saw an octopus!"], ["Tick tock, chef!", "Right on time!"], ["Who needs a repair?", "Hands are clean! Nearly."], ["Use the bin, please!", "Spotless today!"]]
	WAIT = ["Is it ready yet?", "Almost done, chef?", "My tummy is rumbling!", "Still waiting here!", "Any minute now..."]
	HURRY = ["Hurry up, please!", "I can't wait much longer!", "Hello? My food!", "I'm about to leave!"]
	MORE = ["Yay! And the rest?", "Great! One more thing!", "Yum! Keep it coming!"]
	BRAVO = ["Bravo, chef!", "Good riddance!", "Finally some peace!", "Well done!"]
	VIP = [["Impress me!", "My pen is ready.", "I expect the best."], ["Show me how you work!", "I am watching you!", "Time is money!"]]
	RUDE = [{"name": "Grumpy Gus", "color": "#ff9a8a"}, {"name": "Madam Snoot", "color": "#ff9a8a"}]
	R_HELLO = ["Oi! Food! Now!", "Out of my way!", "What a dump!", "You there! Hurry!"]
	R_WAIT = ["Are you asleep?", "My cat cooks faster!", "Useless service!"]
	R_NO = ["I'm not paying!", "Pay? For THAT?", "Money? Ha! No.", "It was awful. No pay!"]
	R_PAID = ["Fine! Take it!", "Okay, okay! Here!", "Alright, stop shouting!"]
	R_KICK = ["Heeey! Put me down!", "You will regret this!", "Not my new shoes!"]
	R_RUN = ["Ha ha! Free food!", "Bye bye, loser!", "Catch me if you can!"]
	FROM = 2.0
	TIME = 9.0
	FEE = 10.0
	THIRSTY = {"I'm so hungry!": "I'm so thirsty!", "Something smells good!": "A cold drink, please!", "Quick bite, dude!": "Quick drink, dude!", "Ready, set, cook!": "Ready, set, pour!", "Arr, feed this sailor!": "Arr, a thirsty sailor!", "My tummy is rumbling!": "My mouth is so dry!", "Hello? My food!": "Hello? My drink!", "Oi! Food! Now!": "Oi! Drink! Now!", "My cat cooks faster!": "My cat pours faster!", "Ha ha! Free food!": "Ha ha! Free drinks!", "Finally! I was starving.": "Finally! I was so thirsty.", "Still no food? Bye!": "Still no drink? Bye!", "Good food, smoky kitchen!": "Good drink, smoky kitchen!", "Good food, sticky kitchen!": "Good drink, sticky kitchen!", "Good food, messy kitchen!": "Good drink, messy kitchen!"}
	COOL = {"icecream": {"Something smells good!": "Everything looks so good!", "Ready, set, cook!": "Ready, set, scoop!", "My cat cooks faster!": "My cat scoops faster!"}, "sushi": {"Something smells good!": "Everything looks so good!", "Ready, set, cook!": "Ready, set, roll!", "My cat cooks faster!": "My cat rolls faster!"}}
	DAY = ["Lovely day today!", "Good morning, sunshine!", "Is it night yet?", "The light is perfect!"]
	EVENING = ["Good evening!", "What a sunset today!"]
	last = ""

static func need(_p1 = null):
	return (G.i({"easy": 3.0, "normal": 4.0, "hard": 5.0}, Save.data.get("difficulty")) if G.t(G.i({"easy": 3.0, "normal": 4.0, "hard": 5.0}, Save.data.get("difficulty"))) else 4.0)

static func fit(c = null, line = null, _p1 = null, _p2 = null, _p3 = null, _p4 = null, _p5 = null, _p6 = null, _p7 = null, _p8 = null):
	var _t10 = func(o, _p9):
		return (not G.t(o.get("done")))
	var left = G.filter(c.get("order"), _t10)
	var all = (left if G.t(G.n(left)) else c.get("order"))
	var _t12 = func(o_2, _p11):
		return (o_2.get("id") == "soda")
	if G.every(all, _t12):
		return (G.i(THIRSTY, line) if G.t(G.i(THIRSTY, line)) else line)
	return (G.i((G.i(COOL, Save.data.get("shop")) if G.t(G.i(COOL, Save.data.get("shop"))) else {}), line) if G.t(G.i((G.i(COOL, Save.data.get("shop")) if G.t(G.i(COOL, Save.data.get("shop"))) else {}), line)) else line)

static func pick(list = null):
	var _t2 = func(x, _p1):
		return (not G.eq(x, last))
	var l = G.filter(list, _t2)
	last = (G.i(l, floor((randf() * G.n(l)))) if G.t(G.n(l)) else G.i(list, 0.0))
	return last

static func hello(c = null, game = null):
	var list = (R_HELLO if G.t(c.get("rude")) else (G.i(VIP, (c.get("who") - Shift.FACE)) if G.t(c.get("critic")) else (G.i(OWN, c.get("who")) if ((randf() < 0.5) and G.t(G.i(OWN, c.get("who")))) else HELLO)))
	var late = (game.get("rush") if G.t(game.get("rush")) else (game.get("dusk") > 0.5))
	var _t2 = func(l, _p1):
		return ((not G.includes((DAY if G.t(late) else EVENING), l)) and ((l != "Good to be back!") or (Regulars.visits(c.get("who")) > 0.0)))
	c.speak(pick(G.filter(list, _t2)), 1.7)
	c.gesture(("fist" if G.t(c.get("rude")) else "wave"), 1.3)

static func more(c = null):
	var _t2 = func(o, _p1):
		return (not G.t(o.get("done")))
	var one = (G.n(G.filter(c.get("order"), _t2)) == 1.0)
	var _t4 = func(l, _p3):
		return (one if G.t(one) else (l != "Great! One more thing!"))
	c.speak(pick(G.filter(MORE, _t4)), 1.4)

static func waiting(c = null):
	if ((c.get("asked") == 0.0) and (c.get("frac") < 0.58)):
		c.asked = 1.0
		c.speak(pick((R_WAIT if G.t(c.get("rude")) else WAIT)), 1.7)
		c.gesture(("fist" if G.t(c.get("rude")) else "cross"), 1.7)
	if ((c.get("asked") == 1.0) and (c.get("frac") < 0.24)):
		c.asked = 2.0
		c.speak(pick((R_WAIT if G.t(c.get("rude")) else HURRY)), 1.8)
		c.gesture("fist", 1.8)

static func drawWord(ctx = null, c = null):
	if ((c.get("wordT") <= 0.0) or (not G.t(c.get("word")))):
		return
	var k = min(1.0, (c.get("wordT") / 0.12), max(0.1, (c.get("wordAge") / 0.12)))
	var w = min(188.0, (GUI.width(ctx, c.get("word"), 14.5) + 24.0))
	var z = CONFIG.folkZoom()
	var half = ((w / 2.0) + (4.0 / float(z)))
	var x = (c.get("x") + max((half - ((c.get("x") + CONFIG.VIEW.get("x")) / float(z))), min(((((CONFIG.W + CONFIG.VIEW.get("x")) - c.get("x")) / float(z)) - half), 0.0)))
	var y = 251.0
	ctx.save()
	ctx.translate(x, y)
	ctx.scale(k, k)
	ctx.beginPath()
	ctx.moveTo(-9.0, -9.0)
	ctx.lineTo(0.0, -22.0)
	ctx.lineTo(9.0, -9.0)
	ctx.closePath()
	ctx.lineWidth = 5.0
	ctx.lineJoin = "round"
	ctx.strokeStyle = ("#c8281e" if G.t(c.get("rude")) else GUI.INK)
	ctx.stroke()
	Art.rr(ctx, ((-w) / 2.0), -14.0, w, 28.0, 14.0)
	ctx.stroke()
	ctx.fillStyle = ("#ffe4de" if G.t(c.get("rude")) else "#fffaf0")
	ctx.fill()
	ctx.beginPath()
	ctx.moveTo(-8.0, -10.0)
	ctx.lineTo(0.0, -20.0)
	ctx.lineTo(8.0, -10.0)
	ctx.closePath()
	ctx.fill()
	GUI.fit(ctx, c.get("word"), 0.0, 1.0, 14.5, (w - 18.0), ("#b81e14" if G.t(c.get("rude")) else "#5a2e12"), "center")
	ctx.restore()

static func begin(game = null):
	game.rudeT = (((game.get("time") - 14.0) - (randf() * 20.0)) if ((game.get("level") >= FROM) and (not G.t(Secrets.on("polite")))) else -1.0)

static func arrive(game = null, c = null):
	var _t2 = func(o, _p1):
		return (o.get("rude") if (not G.eq(o, c)) else (not G.eq(o, c)))
	if ((((game.get("rudeT") < 0.0) or (game.get("time") > game.get("rudeT"))) or G.t(c.get("critic"))) or G.some(game.get("customers"), _t2)):
		return
	game.rudeT = ((game.get("time") - 32.0) - (randf() * 26.0))
	if (game.get("rudeT") < 12.0):
		game.rudeT = -1.0
	make(c, floor((randf() * G.n(RUDE))))

static func make(c = null, i = null):
	c.rude = true
	c.who = (90.0 + i)
	c.get("look").who = (90.0 + i)
	c.reg = G.i(RUDE, i)
	c.hearts = 0.0

static func refuse(game = null, c = null):
	c.state = "refusing"
	c.end = 0.0
	c.joy = 0.0
	c.nag = 0.0
	c.sulk = TIME
	c.wordT = 0.0
	c.line = pick(R_NO)

static func update(dt = null, game = null, c = null):
	var was = c.get("end")
	c.end += dt
	c.munch(was, c.get("end"))
	if (c.get("end") < Reviews.EAT):
		return
	if (was < Reviews.EAT):
		Sfx.play("angry")
		if (not G.t(Save.data.get("rude"))):
			FX.float_("Tap PAY UP! fast, or KICK them OUT!", (CONFIG.W / 2.0), 400.0, "#ffffff", 26.0, 3.0)
			Save.data.rude = 1.0
	c.sulk -= dt
	c.nag = max(0.0, (c.get("nag") - (dt * 0.7)))
	c.flinch = max(0.0, (c.get("flinch") - dt))
	if (c.get("sulk") > 0.0):
		return
	c.leave(false)
	c.gone_ = "ran"
	c.stay = 0.7
	c.speak(pick(R_RUN), 1.6)
	game.dodged += 1.0
	game.combo = 0.0
	game.comboT = 0.0
	Sfx.play("nope")
	FX.float_("RAN OFF WITHOUT PAYING!", (CONFIG.W / 2.0), 372.0, "#ff7a6a", 28.0, 2.0)

static func rects(c = null):
	return {"pay": [(c.get("x") - 86.0), 90.0, 84.0, 44.0], "kick": [(c.get("x") + 2.0), 90.0, 84.0, 44.0]}

static func tap(game = null, x = null, y = null, _p1 = null):
	for c in game.get("customers"):
		if ((c.get("state") != "refusing") or (c.get("end") < Reviews.EAT)):
			continue
		var R = rects(c)
		var px = (c.get("x") + ((x - c.get("x")) / float(CONFIG.folkZoom())))
		var _t2 = func(r = null):
			return ((((px >= (G.i(r, 0.0) - 1.0)) and (px <= ((G.i(r, 0.0) + G.i(r, 2.0)) + 1.0))) and (y >= (G.i(r, 1.0) - 8.0))) and (y <= ((G.i(r, 1.0) + G.i(r, 3.0)) + 14.0)))
		var on = _t2
		if G.t(on.call(R.get("pay"))):
			nagging(game, c)
			return true
		if G.t(on.call(R.get("kick"))):
			kick(game, c)
			return true
	return false

static func nagging(game = null, c = null):
	c.nag += 1.0
	c.flinch = 0.16
	Sfx.play("ding", (0.8 + (0.1 * c.get("nag"))))
	FX.puff(c.get("x"), 150.0, "#ffffff", 2.0, 5.0, 30.0)
	if (c.get("nag") < (need() - 0.5)):
		return
	c.gone_ = "paid"
	Sfx.play("cash")
	game.pay(c, false)
	c.speak(pick(R_PAID), 1.7)
	c.stay = 1.2
	c.end = Reviews.EAT

static func kick(game = null, c = null):
	c.leave(false)
	c.gone_ = "kicked"
	c.stay = 0.0
	c.end = 0.0
	c.speak(pick(R_KICK), 1.6)
	game.kicked += 1.0
	Secrets.clue("LOSTWALLET")
	Sfx.play("whoosh")
	FX.puff(c.get("x"), 200.0, "#ffffff", 10.0, 9.0, 50.0)
	FX.shake = 7.0
	FX.float_("KICKED OUT!", c.get("x"), 300.0, "#ffe14d", 32.0, 1.5)
	var first = true
	for o in game.get("customers"):
		if ((o.get("state") == "waiting") and (not G.t(o.get("rude")))):
			o.joy = 1.0
			o.patience = min(o.get("maxPatience"), (o.get("patience") + (o.get("maxPatience") * 0.15)))
			if G.t(first):
				o.speak(pick(BRAVO), 1.5)
			first = false

static func drawPanel(ctx = null, c = null, t = null):
	if ((c.get("state") != "refusing") or (c.get("end") < Reviews.EAT)):
		return
	var k = min(1.0, (((c.get("end") - Reviews.EAT) / 0.15) + 0.1))
	var R = rects(c)
	var left = max(0.0, ceil(((need() - 0.5) - c.get("nag"))))
	ctx.save()
	ctx.translate(c.get("x"), 156.0)
	ctx.scale(k, k)
	ctx.translate((-c.get("x")), -156.0)
	ctx.lineJoin = "round"
	ctx.beginPath()
	ctx.moveTo((c.get("x") - 11.0), 146.0)
	ctx.lineTo(c.get("x"), 163.0)
	ctx.lineTo((c.get("x") + 11.0), 146.0)
	ctx.closePath()
	ctx.lineWidth = 7.0
	ctx.strokeStyle = "#c8281e"
	ctx.stroke()
	Art.rr(ctx, (c.get("x") - 91.0), 59.0, 182.0, 90.0, 15.0)
	ctx.stroke()
	ctx.fillStyle = "#ffe4de"
	ctx.fill()
	ctx.beginPath()
	ctx.moveTo((c.get("x") - 10.0), 145.0)
	ctx.lineTo(c.get("x"), 160.0)
	ctx.lineTo((c.get("x") + 10.0), 145.0)
	ctx.closePath()
	ctx.fill()
	GUI.fit(ctx, c.get("line"), c.get("x"), 75.0, 17.0, 168.0, "#b81e14", "center")
	var _t1 = func(r = null, color = null, label = null, sub = null, pop = null):
		var x = G.at(r, 0)
		var y = G.at(r, 1)
		var w = G.at(r, 2)
		var h = G.at(r, 3)
		ctx.save()
		ctx.translate((x + (w / 2.0)), (y + (h / 2.0)))
		ctx.scale(pop, pop)
		Art.rr(ctx, (((-w) / 2.0) + 1.0), ((-h) / 2.0), (w - 2.0), h, 11.0)
		ctx.lineWidth = 5.0
		ctx.strokeStyle = GUI.INK
		ctx.stroke()
		ctx.fillStyle = GUI.gloss(ctx, color, ((-h) / 2.0), h)
		ctx.fill()
		Sprites.Art_text(ctx, label, 0.0, -7.0, 15.5, "#ffffff", "center", 5.0, 900.0)
		Sprites.Art_text(ctx, sub, 0.0, 11.0, 12.0, "#ffffff", "center", 4.0, 900.0)
		ctx.restore()
	var button = _t1
	button.call(R.get("pay"), "#35b52a", "PAY UP!", (("tap " + G.s(left) + " times") if (left > 1.0) else "once more!"), (0.92 if (c.get("flinch") > 0.0) else (1.0 + (0.03 * sin((t * 9.0))))))
	button.call(R.get("kick"), "#e8402a", "KICK OUT", "no money", 1.0)
	GUI.bar(ctx, (c.get("x") - 80.0), 138.0, 160.0, 8.0, (c.get("sulk") / float(TIME)), "#ff8a2a")
	ctx.restore()

