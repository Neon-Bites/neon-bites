# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Tips
extends RefCounted

static var last

static func setup():
	pass
	last = ""

static func list(_p1 = null):
	var _t4 = func(_t2, _p3):
		var id = G.at(_t2, 0)
		return (not Save.owns(id))
	var _t5 = func(a, b):
		return (G.i(a, 1.0).get("cost") - G.i(b, 1.0).get("cost"))
	var next = G.i(G.sort(G.filter(G.o_entries(CONFIG.SHOPS), _t4), _t5), 0.0)
	var more = ((G.i(next, 1.0).get("cost") - Save.data.get("coins")) if G.t(next) else next)
	var _t6 = func(r = null):
		return (G.s(r.get("name")) + " is a regular. " + G.s(r.get("quirk")) + ".")
	var _t7 = _t6
	return (["Watch the hearts! Serve whoever is running out of patience first.", "Serve customers quickly one after another to build a combo and earn more.", "Fill the HEAT bar to start Fever. Tips are doubled while it lasts!", CONFIG.ruin().get("combo"), ("Plates full? Drag finished food into the " + G.s(G.toLowerCase(CONFIG.keeper())) + "."), ("Food in the " + G.s(G.toLowerCase(CONFIG.keeper())) + " goes off. Tap " + G.s(CONFIG.reheatWord()) + " to save it, but it only works once."), "Ice cream goes in a freezer and sushi in a fridge. Cold food lasts longer there!", "Pour drinks before anyone asks. Drag full cups onto the drinks rack, where they wait.", "The faster you serve, the bigger the tip.", "Big shift coming up? The SHOP sells extra time and money boosts.", "Read what customers say! Their reviews make your restaurant better or worse.", "A FAMOUS restaurant gets more customers and 50% bigger tips.", ("Food left too long on a plate is not fresh any more, and customers complain." if G.t(CONFIG.servedCold()) else "Steam means the food is hot. Left too long on the plate, it goes cold and customers complain."), CONFIG.ruin().get("clear"), "Earn almost three times the goal to get all 3 stars.", "The food critic or the boss drops in? Good food, in time! Their review counts five times.", "Auto server or auto cook? You can only have one of them in each restaurant.", "ACHIEVEMENTS give prizes like 2x money for a whole shift. You choose when to use them.", "Every shift has a challenge. Finish it for extra shells.", "A popular restaurant gets decorations. A bad one gets cobwebs!", "Made the wrong thing? Drag it into the trash.", "Upgrades only work in the shop where you buy them.", "Every shop has one gold upgrade that does something special.", "A red ! means there is something you can afford to buy.", "When the sun goes down it is Neon Rush! Everyone pays 50% more.", "Save finished food for the last 30 seconds. Neon Rush pays more!", "Seagull! Tap it before it reaches your food and you get a few shells.", "A rude customer who will not pay? Tap PAY UP! quickly, or kick them out.", "Kick out a rude customer and everyone else in the queue cheers up.", "Regulars remember you. Serve them often to earn hearts and gifts.", _t7.call(G.i(Regulars.LIST, G.i(Regulars.here(), floor((randf() * 8.0))))), "Zoom out on the map to see the whole town.", "Psst! 10 secret codes are hidden around the game. Your CODE BOOK in SETTINGS has hints.", "See something floating on the sea? Tap it!", "Strange visitors pass by the beach. Tap them! Page 2 of your CODE BOOK has hints.", "Tap the stars under your restaurant to read what customers think.", "Medium pays 10% more on every order, and Hard pays 25% more.", "Harder shops sell their food for more shells."] + (["Every topping on an order earns you an extra shell.", "Check the little pictures under the food. They show which toppings to add."] if G.t(CONFIG.customOrders()) else ["Want a challenge? Medium and Hard add toppings and more customers."]) + (["You own every shop in town. Amazing!"] if (not G.t(next)) else ([("Only " + G.s(CONFIG.CURRENCY) + G.s(GUI.num(more)) + " more to open " + G.s(G.i(next, 1.0).get("name")) + "!")] if (more > 0.0) else [("You have enough shells to open " + G.s(G.i(next, 1.0).get("name")) + ". Check the map!")])))

static func pick(_p1 = null):
	var _t3 = func(t, _p2):
		return (not G.eq(t, last))
	var l = G.filter(list(), _t3)
	last = G.i(l, floor((randf() * G.n(l))))
	return last

