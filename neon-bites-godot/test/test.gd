extends Node
## Test driver (not part of the game): godot --path . res://test/test.tscn -- <what>
var m
var out := "user://"
func wait(t: float): await get_tree().create_timer(t).timeout
func shot(n: String):
	await RenderingServer.frame_post_draw
	get_viewport().get_texture().get_image().save_png(out + n + ".png")
func perf(label: String):
	var a := []; var g = App.game
	for i in 40:
		await get_tree().process_frame
		var t := Time.get_ticks_usec(); m.draw_all(g); a.append(Time.get_ticks_usec() - t)
	a.sort(); print("draw ms ", label, " ", a[20] / 1000.0, " new ", m.ctx.built, " of ", m.ctx._order)
func _ready():
	if not "keep" in OS.get_cmdline_user_args(): DirAccess.remove_absolute("user://save.json")
	var args := OS.get_cmdline_user_args(); out = args[1] if args.size() > 1 else out
	m = load("res://main.tscn").instantiate(); add_child(m)
	Save.locked = true
	await call(args[0] if args.size() else "shots"); print("done"); get_tree().quit()
func shots():
	await wait(1.2); await shot("loading"); while App.screen == "loading": await wait(0.1)
	await wait(0.6); await shot("welcome"); Save.data.tut = true; Save.data.coins = 700.0; App.go("title"); await wait(0.8); await shot("title"); await perf("title")
	App.openMap(); await wait(0.8); await shot("map"); await perf("map")
	UI.openCard("pizza"); await wait(0.9); await shot("card"); UI.closeCard()
	App.go("upgrades"); await wait(0.6); await shot("upgrades"); await perf("upgrades")
	for s in ["levels", "regulars", "shop", "awards", "daily", "settings", "howto"]: App.go(s); await wait(0.6); await shot(s)
	App.startLevel(8.0); var g = App.game; g.introT = 0.0
	for i in 4: g.spawnT = 0.0; g.update(0.016)
	for st in g.stations[0].slots: st.tap(g)
	g.warmer.add(CONFIG.shop().main, {}); g.deliverToPlate(CONFIG.shop().main, {"cook": 1.0})
	await wait(1.6); await shot("play"); await perf("play")
	g.time = 25.0; await wait(1.8); await shot("rush"); await perf("rush")
	App.go("paused"); await wait(0.5); await shot("paused")
	g.time = 0.01; App.go("playing"); await wait(1.0); await shot("results")
var bad := 0; var n := 0
func ok(name: String, c, x = null):
	n += 1
	if not G.t(c): bad += 1; print("FAIL ", name, " ", x if x != null else "")
func tap(x, y): m.press(0, Vector2(x, y)); m.motion(0, Vector2(x + 4, y + 3), false); m.lift(0, Vector2(x + 4, y + 3), false)
func drag(a, b):
	m.press(0, Vector2(a[0], a[1])); for i in 4: m.motion(0, Vector2(lerpf(a[0], b[0], (i + 1) / 4.0), lerpf(a[1], b[1], (i + 1) / 4.0)), false)
	m.lift(0, Vector2(b[0], b[1]), false)
func press(l: String) -> bool:
	for b in UI.buttons: if G.s(b.label).begins_with(l) and not b.get("disabled"): tap(b.x + b.w / 2, b.y + b.h / 2); return true
	ok("button " + l, false); return false
func fresh(): Save.reset(); Save.data.tut = true
func booted(): while App.screen == "loading": await wait(0.05)
## every restaurant can be bought with taps, and every screen opens
func buy():
	await booted(); ok("new player sees welcome", App.screen == "welcome", App.screen)
	for id in CONFIG.SHOPS:
		if id == "hotdog": continue
		var sh = CONFIG.SHOPS[id]; fresh(); Save.data.coins = float(sh.cost); App.go("title"); App.openMap(); UI.mapZ = 1.0; UI.centerMap(id); UI.build(App); await wait(0.05)
		tap((sh.map.x - UI.mapX) * UI.mapZ, (sh.map.y - 50 - UI.mapY) * UI.mapZ); ok("card opens " + id, UI.shopCard and UI.shopCard.id == id); await wait(0.05)
		press("BUY FOR"); ok("bought " + id, Save.owns(id) and Save.data.shop == id and Save.data.coins == 0, Save.data); await wait(0.05)
		press("START COOKING"); await wait(0.1); ok("plays " + id, App.screen == "playing" and CONFIG.shop().main == sh.main)
	fresh(); Save.data.coins = 100.0; App.go("title"); App.openMap(); UI.centerMap("donut"); UI.openCard("donut"); ok("too poor", UI.buttons[0].disabled); UI.closeCard()
	var x0 = UI.mapX; m.press(0, Vector2(480, 200)); for i in 6: m.motion(0, Vector2(480 - i * 20, 200), false); await wait(0.02)
	m.lift(0, Vector2(380, 200), false); ok("drag", UI.mapX != x0 and not UI.shopCard)
	var z0 = UI.mapZ; m.press(0, Vector2(400, 270)); m.press(1, Vector2(500, 270)); m.motion(1, Vector2(620, 270), false); m.lift(1, Vector2(620, 270), false); m.lift(0, Vector2(400, 270), false); ok("pinch zoom", UI.mapZ > z0, [z0, UI.mapZ])
	App.go("title"); Save.data.coins = 100.0; App.go("upgrades"); await wait(0.05); UI.buttons[0].onTap.call(); ok("bought upgrade", Save.data.coins < 100, Save.data)
	var txt := JSON.stringify(Save.data); ok("save text", JSON.parse_string(txt).coins == Save.data.coins)
	for s in ["title", "levels", "regulars", "shop", "awards", "daily", "missions", "settings", "howto", "paused", "confirmReset", "confirmQuit", "welcome"]: App.go(s); await wait(0.05)
	print(n, " checks ", bad, " failed")
## a player that cooks and serves, at every shop and difficulty
func play():
	await booted(); var k := 0
	for id in CONFIG.SHOPS: for d in ["easy", "normal", "hard"]:
		k += 1; fresh(); Save.data.owned = CONFIG.SHOPS.keys(); Save.data.difficulty = d; Save.switchShop(id); App.startLevel(3.0); var g = App.game; g.introT = 0.0; seed(k); m.set_process(false)
		var steps := 0
		while not g.over and steps < 9000:
			steps += 1; g.update(1 / 30.0)
			if steps % 4 == 0: bot(g)
			if steps % 400 == 0: m.draw_all(g)
		ok("%s %s: level ends" % [id, d], g.over); ok("%s %s: food sold" % [id, d], g.served > 3, [g.served, g.lost, g.earned]); App.finishLevel(); m.draw_all(g)
		if d == "hard": print(id, " hard served ", g.served, " lost ", g.lost, " earned ", g.earned, " of ", g.target)
		m.set_process(true); await get_tree().process_frame
	print(n, " checks ", bad, " failed")
## to the first good place (a customer first), or the bin
func carry(g, h, bin := false):
	for q in g.targets(h): if (q.kind == "trash") == bin: g.drop(h, q); return
func bot(g):
	var food = CONFIG.shop().main
	if g.gull: g.tap(g.gull.x, g.gull.y)
	for st in g.stations: if st is CookStation:
		for s in st.slots:
			if s.state in ["empty", "flip", "burnt"] or s.stirShown: s.tap(g)
			elif s.state == "done": carry(g, g.hand("slot", s, 0.0, st.def.produces, {"flavor": s.flavor, "crispy": s.crispy}, s.x, s.y))
	for p in g.plates: if p.dish:
		if p.dish.id == "burger" and not p.dish.patty: continue
		var want = null
		for c in g.customers: if c.state == "waiting": for o in c.order: if not o.done and o.id == p.dish.id: want = o; break
		if want and want.get("tops"): for t in want.tops: if not t in p.dish.tops: p.accept(t, {})
		carry(g, g.hand("plate", p, 0.0, p.dish.id, p.dish, p.x, p.y))
	if food == "burger": 
		for p in g.plates: if not p.dish: p.accept("bun", {}); break
	for r in g.racks: for i in r.cups.size(): if r.cups[i]: carry(g, g.hand("rack", r, i, r.item, r.cups[i], r.spots[i].x, r.spots[i].y))
	for i in 3: if g.warmer.items[i]:
		var e = g.warmer.items[i]
		if e.state == "cold": g.warmer.reheat(i)
		elif e.state != "reheating": carry(g, g.hand("warmer", g.warmer, i, e.item, e.opts, 0.0, 0.0), e.state == "ruined")
	if randf() < 0.01: for p in g.plates: if p.dish: p.dish = null
## whole shifts played by finger only: every tap goes through App.tap at a screen position
func rounds():
	await booted(); var k := 0; var D := ["hard", "normal", "easy"]
	for id in CONFIG.SHOPS:
		k += 1; fresh(); Save.data.owned = CONFIG.SHOPS.keys(); Save.data.unlocked = 9; Save.data.difficulty = D[k % 3]; Save.switchShop(id); seed(k); m.set_process(false)
		for e in CONFIG.shopUpgrades(): Save.setUpg(e[0], [0, 1, e[1].costs.size()][k % 3] if e[1].costs.size() else 0)
		var tw: bool = k % 3 == 0; App.go("title"); App.startLevel(float(k % 7 + 2), tw); var g = App.game; var steps := 0; var last := 0; var odd := {}; var dead := 0; var c0 = Save.data.coins
		while App.screen == "playing" and steps < 9000:
			steps += 1; g.update(1 / 30.0)
			if g.over: App.finishLevel(); break
			var ws = g.customers.filter(func(c): return c.state != "leaving").map(func(c): return c.slot)
			for i in ws.size(): if ws.find(ws[i]) != i: odd["same spot"] = ws
			for c in g.customers:
				if is_nan(c.x + c.y + c.patience): odd["nan"] = c.reg.name
				if c.state == "waiting" and c.order.all(func(o): return G.t(o.get("done"))): odd["fed but waiting"] = c.reg.name
			if g.earned < last or g.earned != floorf(g.earned) or Save.data.coins < 0: odd["money"] = [last, g.earned]
			last = g.earned
			if g.introT <= 0 and steps % 8 == 0:
				var t = finger(g)
				if t:
					var a := state(g); if t.size() > 3: drag([t[1], t[2]], [t[3], t[4]]) 
					else: App.tap(t[1], t[2]); App.up(t[1], t[2])
					if state(g) == a: dead += 1; odd["dead " + t[0]] = [t[1], t[2], g.time]
			if steps % 60 == 0: m.draw_all(g)
			if steps == 1500: m.draw_all(g); await shot("n_" + id)
		ok(id + " odd", odd.is_empty(), odd); ok(id + " results", App.screen == "results" and g.served > 3, [App.screen, g.served]); m.draw_all(g)
		print(id, " ", D[k % 3], " ", g.twist, " served ", g.served, " lost ", g.lost, " earned ", g.earned, "/", g.target, " burnt ", g.burnt)
		m.set_process(true); await get_tree().process_frame
	print(n, " checks ", bad, " failed")
func state(g) -> String:
	return str([g.kicked, g.customers.map(func(c): return round(c.nag)), g.earned, g.gull.state if g.gull else "", g.plates.map(func(p): return str(p.dish)), g.racks.map(func(r): return str(r.cups)), g.warmer.items.map(func(e): return [e.item, e.state] if e else null), g.stations.map(func(s): return s.slots.map(func(q): return [q.state, q.flipped, q.stirShown]) if s is CookStation else null)])
func finger(g):
	var w := []; var cs = g.customers.filter(func(c): return c.state == "waiting"); cs.sort_custom(func(a, b): return a.frac < b.frac)
	for c in cs: for o in c.order: if not G.t(o.get("done")): w.append(o)
	var main = CONFIG.shop().main; var burger: bool = main == "burger"; var mains := w.filter(func(o): return o.id == main); var cook := []; var drinks := []; var trash; var bar
	for s in g.stations:
		if s is CookStation: (drinks if s.def.id == "drinks" else cook).append_array(s.slots)
		elif s.def.kind == "trash": trash = s.def
		else: bar = s
	var T := [trash.x + trash.w / 2.0, trash.y + trash.h / 2.0]; var W = g.warmer
	for c in g.customers: if c.state == "refusing" and c.end > 1: var q = Talk.rects(c)["pay" if int(g.level) % 2 else "kick"]; return ["rude", q[0] + q[2] / 2, q[1] + q[3] / 2]
	if g.gull and g.gull.state == "in": return ["gull", g.gull.x, g.gull.y]
	for q in cook: if G.t(q.stirShown) or q.state in ["flip", "burnt"]: return ["twist", q.x, q.y]
	for p in g.plates: if G.t(p.ready) and mains.any(func(o): return same_tops(o, p.dish)): return ["serve", p.x, p.y] + who(g, p.dish.id, p.dish)
	for p in g.plates:
		if not p.dish or not p.dish.get("tops") is Array: continue
		if not useful(p, mains):
			if mains.size(): return ["trash", p.x, p.y] + T
			continue
		for o in mains: if p.dish.tops.all(func(z): return z in o.tops):
			for z in o.tops: if not z in p.dish.tops:
				for b in bar.bins: if b.id == z: return ["top", b.x + b.w / 2.0, b.y + b.h / 2.0, p.x, p.y]
			break
	for r in g.racks: for i in r.cups.size(): if r.cups[i] and w.any(func(o): return o.id == r.item and (not o.get("flavor") or o.flavor == r.cups[i].get("flavor"))): return ["cup", r.spots[i].x, r.spots[i].y] + who(g, r.item, r.cups[i])
	var free: bool = g.plates.any(func(p): return p.dish and p.dish.get("patty") == false) if burger else g.plates.any(func(p): return not p.dish)
	var P = []; for p in g.plates: if P.is_empty() and p.takes("patty" if burger else main): P = [p.x, p.y]
	for i in 3:
		var e = W.items[i]
		if e and e.state == "ruined": return ["ruined", W.spots[i].x, W.spots[i].y] + T
		if e and e.state == "cold": return ["heat", W.spots[i].x, W.spots[i].y]
		if e and e.state == "hot" and mains.size() and free: return ["warm", W.spots[i].x, W.spots[i].y] + P
	if burger and mains.size() > g.plates.filter(func(p): return p.dish).size() and g.plates.any(func(p): return not p.dish): 
		for p in g.plates: if not p.dish: return ["bun", bar.def.x + 60, bar.def.y + 80, p.x, p.y]
	for q in cook: if q.state == "done" and (free or W.items.any(func(e): return not e)): return ["done", q.x, q.y] + (P if free else [W.x + W.w / 2.0, W.y + W.h / 2.0])
	for q in drinks:
		if q.state == "done" and g.racks.any(func(r): return r.item == "soda" and r.cups.any(func(c): return not c)): 
			for r in g.racks: if r.item == "soda": return ["drink", q.x, q.y, r.x + r.w / 2.0, r.y + r.h / 2.0]
		if q.state == "empty" and w.any(func(o): return o.id == "soda" and (not o.get("flavor") or o.flavor == q.flavor)): return ["pour", q.x, q.y]
	if cook.filter(func(q): return q.state != "empty").size() <= mains.size(): for q in cook: if q.state == "empty": return ["cook", q.x, q.y]
	return null
func who(g, id, spec) -> Array:
	for c in g.customers: if c.wants(id, spec): return [c.x, 170.0]
	return [0.0, 0.0]
func same_tops(o, d) -> bool:
	if o.id != d.id: return false
	return not o.get("tops") is Array or (o.tops.size() == d.get("tops", []).size() and o.tops.all(func(z): return z in d.tops))
func useful(p, mains) -> bool: return not p.dish.get("tops") is Array or p.dish.tops.is_empty() or mains.any(func(o): return p.dish.tops.all(func(z): return z in o.tops))
## music and sounds
func sound():
	await booted(); fresh(); App.go("title"); await wait(1.0)
	var on = func(n): return Sfx._loops.has(n) and Sfx._loops[n].p.playing
	var names := ["tap","nope","sizzle","flip","ding","place","pour","squish","trash","serve","coin","cash","burn","cold","gull","angry","fever","win","lose","award","door","star","tick","critic","whoosh"]
	ok("all files", names.all(func(x): return Sfx._snd.has(x)) and Sfx._snd.size() == 28, Sfx._snd.keys()); ok("menu music", on.call("beach") and not on.call("song_hotdog")); await shot("m_title")
	App.startLevel(1.0); var g = App.game; g.introT = 0.0; g.spawnT = 99.0; await wait(1.5); ok("kitchen music", on.call("song_hotdog") and not on.call("beach")); ok("no frying yet", not on.call("fry"))
	g.stations[0].slots[0].tap(g); await wait(0.5); ok("frying", on.call("fry")); App.go("paused"); await wait(1.0); ok("quieter in pause", Sfx._loops["song_hotdog"].v < 0.2 and not on.call("fry"), Sfx._loops["song_hotdog"].v); await shot("m_pause")
	ok("settings", press("SETTINGS") and App.screen == "settings"); await wait(0.6); await shot("m_settings"); tap(660, 220); await get_tree().process_frame; await get_tree().process_frame
	ok("music off at once", Sfx.musicOff and not on.call("song_hotdog") and Save.data.musicOff); tap(660, 220); await wait(0.2); ok("back at once", on.call("song_hotdog") and absf(Sfx._loops["song_hotdog"].v - 0.42) < 0.01, Sfx._loops["song_hotdog"].v)
	m.press(0, Vector2(507, 222)); m.motion(0, Vector2(400, 230), false); m.motion(0, Vector2(378, 260), false); await wait(0.1); ok("slider follows", absf(Sfx.musicVol - 0.25) < 0.01 and absf(Sfx._loops["song_hotdog"].v - 0.15) < 0.01, Sfx.musicVol); m.lift(0, Vector2(378, 260), false); ok("kept", Save.data.musicVol == Sfx.musicVol and UI.slide == ""); await shot("m_slid")
	tap(306, 332); await wait(0.1); ok("sound slider to nothing", Sfx.muted and not Sfx.musicOff); tap(660, 330); await wait(0.1); ok("on again is audible", not Sfx.muted and Sfx.soundVol == 0.7); m.back(); ok("back to pause", App.screen == "paused")
	App.go("playing"); g.time = 5.0; await wait(1.5); ok("rush music", on.call("rush") and not on.call("song_hotdog"), g.rush)
	g.time = 60.0; g.rush = false; var slow := 0
	for k in CONFIG.SHOPS:
		App.go("title"); await wait(0.05); Save.data.shop = k; Save.data.owned.append(k); CONFIG.useShop.call(k); App.startLevel(1.0)
		var t0 := Time.get_ticks_usec(); App.sound(); slow = maxi(slow, Time.get_ticks_usec() - t0); await wait(0.1)
		var l = Sfx._loops.get("song_" + k); ok("song " + k, l and l.p.playing and l.p.stream.loop and l.p.stream.get_length() > 40 and Sfx._loops.keys().filter(func(x): return x.begins_with("song_")).size() == 1, Sfx._loops.keys())
	print("slowest song start ms ", slow / 1000.0)
	print(n, " checks ", bad, " failed")
## how long one sound, and one step of the game, takes
func cost():
	await booted(); fresh(); await wait(0.5)
	for x in ["tap", "sizzle", "serve", "door"]:
		var t := Time.get_ticks_usec(); for i in 200: Sfx.play(x)
		print(x, " us each ", (Time.get_ticks_usec() - t) / 200.0)
	for mute in [false, true]:
		Sfx.muted = mute; seed(3); App.startLevel(5.0); var g = App.game; g.introT = 0.0; m.set_process(false); var t := Time.get_ticks_usec(); var worst := 0; var steps := 0
		while not g.over and steps < 3000:
			var t1 := Time.get_ticks_usec(); steps += 1; g.update(1 / 30.0); worst = maxi(worst, Time.get_ticks_usec() - t1)
			if steps % 4 == 0: bot(g)
		print("muted " if mute else "sound ", "us per step ", (Time.get_ticks_usec() - t) / steps, " worst ", worst); m.set_process(true)
## achievements and their prizes
func awards():
	await booted(); fresh(); Save.locked = false; Save.data.difficulty = "easy"; Save.data.stat = {"served": 25.0, "five": 4.0, "challenges": 10.0, "earned": 50000.0}; App.go("title"); await wait(0.6); await shot("a_title")
	ok("three ready", Awards.LIST.filter(func(a): return Awards.state(a) == 1).size() == 3, Save.data.get("awards")); ok("open", press("ACHIEVEMENTS") and App.screen == "awards"); await wait(0.6); await shot("a_easy")
	tap(180, 227); await wait(0.1); ok("easy prize", Boosts.have("time") == 1 and Save.data.coins == 60, Save.data.coins)
	tap(480, 107); await wait(0.1); tap(770, 227); await wait(0.4); ok("medium prize", Boosts.have("double") == 1 and Save.data.armed == "double", Save.data.get("boosts")); await shot("a_medium")
	tap(692, 107); await wait(0.1); tap(476, 227); await wait(0.4); ok("hard prize", Boosts.have("double") == 2 and Boosts.have("gold") == 1); await shot("a_hard"); tap(862, 414); await wait(0.1); ok("switch to gold", Save.data.armed == "gold", Save.data.armed)
	App.startLevel(1.0); await wait(0.8); await shot("a_intro"); var g = App.game; g.introT = 0.0; g.spawnT = 99.0; g.gullT = 99.0
	var one = func():
		var c = Customer.new(1, g.slotX[1], ["hotdog"], 30.0); c.x = c.tx; c.state = "waiting"; c.reg = {"name": "x"}; c.who = 1.0; c.food = 0.5; g.combo = 0.0; g.comboT = 0.0; g.customers.append(c); var e = g.earned; g.pay(c, false); return g.earned - e
	var a1 = one.call(); ok("gold runs", g.goldT > 55 and Boosts.pay(g) == 3, g.goldT); await wait(0.7); await shot("a_gold"); await perf("gold"); g.goldT = 0.0; var a2 = one.call(); ok("3x then normal", a1 / a2 > 2.5 and a1 / a2 < 3.6, [a1, a2])
	ok("used", Boosts.have("gold") == 0 and Boosts.have("double") == 2 and Save.data.armed == "", Save.data.armed); App.go("title"); Save.locked = true; print(n, " checks ", bad, " failed")
## challenge, food critic, decorations
func missions():
	await booted(); fresh(); Save.data.giftDay = Daily.day(); App.go("title"); ok("open", press("MISSIONS") and App.screen == "missions"); await wait(0.6); await shot("mnew")
	ok("three", Missions.list("normal").size() == 3 and Missions.list("normal")[0].k == "served"); ok("swap", press("SWAP") and Missions.list("normal")[0].k != "served" and not Missions.canSwap()); press("BACK"); ok("title", App.screen == "title")
	Save.data.jobs["normal"] = [Missions.fresh("normal", "served", 0), Missions.fresh("normal", "food", 0), Missions.fresh("normal", "drinks", 1)]; Save.data.jobs["normal"][0].n = 3
	App.startLevel(2.0); var g = App.game; g.introT = 0.0; var i := 0
	Save.locked = false
	while g.served < 6 and i < 6000:
		i += 1; g.update(1 / 30.0)
		if i % 4 == 0: bot(g)
	Save.locked = true
	ok("served", Missions.have(Save.data.jobs["normal"][0]) == 3 and Save.data.jobs["normal"][0].told, Save.data.jobs); ok("food, drinks", Missions.have(Save.data.jobs["normal"][1]) + Missions.have(Save.data.jobs["normal"][2]) >= 6, Save.data.stat)
	App.screen = "playing"; await wait(0.2); App.go("paused"); await wait(0.6); await shot("mpause"); App.go("playing"); g.earned = g.target; g.over = true; App.finishLevel(); await wait(1.2); await shot("mres")
	ok("results button", press("MISSION") and App.screen == "missions"); var c0 = Save.data.coins; var pay = Save.data.jobs["normal"][0].pay; ok("prize", press("GET PRIZE") and Save.data.coins == c0 + pay and Save.data.misN == 2); ok("back", press("BACK") and App.screen == "results")
	# every kind, after a trip through the save file
	var pays := {}
	for d in ["easy", "normal", "hard"]: for q in Missions.KINDS: for s in 3:
		Save.data.difficulty = d; Save.data.jobs = {d: [Missions.fresh(d, q.k, s), Missions.fresh(d, "served", 0), Missions.fresh(d, "five", 0)]}; Save.data = JSON.parse_string(JSON.stringify(Save.data)); var mm = Missions.list(d)[0]; var tx = Missions.text(mm)
		var key: String = "food_" + mm.shop if q.k == "food" else "friend_%d" % int(mm.who) if q.k == "friend" else q.k; var other = "easy" if d == "hard" else "hard"
		Save.data.difficulty = other; Awards.add(key, mm.n); ok(d + q.k + " not on another difficulty", Missions.have(mm) == 0, mm)
		Save.data.difficulty = d; Awards.add(key, mm.n); pays[d + str(s)] = pays.get(d + str(s), 0) + mm.pay
		ok(d + q.k + str(s), Missions.isDone(mm) and Missions.claim(d, 0) and not "<null>" in tx and not ".0" in tx, [mm, tx])
	for s in ["0", "1", "2"]: ok("harder pays more", pays["easy" + s] < pays["normal" + s] and pays["normal" + s] < pays["hard" + s], pays)
	ok("old save", old_missions()); Save.data.misN = 45
	App.go("title"); await wait(0.1); press("MISSIONS"); ok("tabs", press("EASY") and Missions.tab == "easy" and press("HARD") and Missions.tab == "hard")
	var L = Missions.list("hard"); Awards.add("food_" + L[1].shop if L[1].k == "food" else "friend_%d" % int(L[1].who) if L[1].k == "friend" else L[1].k, L[1].n); UI.build(App); await wait(0.6); await shot("mhard")
	ok("rank", Missions.rank() == 5 and absf(Missions.pay() - 1.1) < 0.0001, [Missions.total(), Missions.rank()]); Missions.back = "title"; Missions.tab = "easy"; App.go("missions"); await wait(0.6); await shot("mrank")
	print(n, " checks ", bad, " failed")
func old_missions() -> bool:
	Save.data.difficulty = "normal"; Save.data.jobs = {}; Save.data.stat = {"served": 20.0, "food_hotdog": 9.0}; Save.data.friends = {"3": 4.0}; Save.data.erase("pals")
	Save.data.mis = [{"k": "served", "size": 0.0, "n": 15.0, "from": 12.0, "pay": 50.0, "shop": "hotdog", "who": 1.0, "told": false}, {"k": "friend", "size": 1.0, "n": 3.0, "from": 2.0, "pay": 90.0, "shop": "hotdog", "who": 3.0, "told": false}, {"k": "food", "size": 2.0, "n": 50.0, "from": 4.0, "pay": 200.0, "shop": "hotdog", "who": 1.0, "told": false}]
	var N = Missions.list("normal"); return Missions.have(N[0]) == 8 and Missions.have(N[1]) == 2 and Missions.have(N[2]) == 5 and Save.data.mis == null
func daily():
	await booted(); fresh(); ok("day", absi(Daily.day() - floori(Time.get_unix_time_from_system() / 86400.0)) <= 1 and Daily.day() is int, Daily.day())
	App.go("title"); await wait(0.1); await shot("dtitle"); ok("today", press("TODAY") and App.screen == "daily"); await wait(0.8); await shot("daily")
	ok("open", press("OPEN") and Save.data.coins == 100 and not Daily.ready(), Save.data.coins); await wait(0.6); await shot("daily2")
	for i in 7: Save.data.giftDay = Daily.day() - 3; ok("gift %d" % (i + 2), Daily.claim())
	ok("sum", Save.data.coins == 1950 and Boosts.have("double") == 1 and Save.data.armed == "double", [Save.data.coins, Save.data.get("boosts")]); Save.data.armed = ""
	App.go("daily"); ok("play", press("PLAY") and App.screen == "playing" and App.game.twist == Daily.twist().key and App.game.twistPrize > 0); await wait(0.6); await shot("dintro")
	for T in Daily.TWISTS:
		Save.data.specialDay = 0; App.startLevel(3, true); var g = App.game; g.twist = T.key; g.introT = 0; g.gullT = 6; var gulls := 0; var n := 0; var its := 0; var soda := 0
		for i in 1800:
			g.update(1 / 60.0); if g.gull: gulls += 1
			for c in g.customers: n += 1; its += c.order.size(); soda += c.order.filter(func(o): return o.id == "soda").size()
		ok(T.key, {"gulls": gulls > 60, "night": g.rush, "feast": its == 3 * n, "turbo": true, "dry": soda == 0, "rich": true}[T.key], [gulls, n, its, soda])
		if T.key == "gulls": g.gullT = 0; g.gull = null; for i in 90: g.update(1 / 60.0)
		App.screen = "playing"; await wait(0.1); await shot("t_" + T.key)
		g.earned = g.target; g.over = true; var c0 = Save.data.coins; App.finishLevel(); ok(T.key + " prize", g.twistWon and Daily.done() and Save.data.coins >= c0 + g.twistPrize)
	await wait(1.2); await shot("dres"); Save.data.erase("pals"); Save.data.friends = {"1": 16, "0": 1}; App.go("title"); ok("badge", UI.buttons.any(func(b): return b.label == "REGULARS" and b.get("alert")))
	press("REGULARS"); ok("story", press("Marcus") and UI.friend == 1 and Save.data.heard[Save.data.shop + "_1"] == 3, Save.data.get("heard")); await wait(0.6); await shot("friend"); press("BACK"); await wait(0.6); await shot("regs"); ok("back", UI.friend == -1); press("BACK"); ok("title", App.screen == "title")
	print(n, " checks ", bad, " failed")
func extras():
	await booted(); fresh(); Save.data.difficulty = "easy"; var kinds := {}
	for l in range(1, 7):
		App.startLevel(float(l)); var q = App.game; kinds[q.challenge.key] = 1; q.served = 30.0; q.fevers = 5.0; q.bestMult = 2.5
		for i in 9: q.reviews.append({"stars": 5.0})
		var was = Save.data.coins; Shift.check(q); q.over = true; Shift.finish(q); ok("challenge " + q.challenge.key, q.challenge.done and Save.data.coins == was + q.challenge.reward)
	ok("six kinds", kinds.size() == 6, kinds)
	Save.data.rep = {"hotdog": 3.2}; App.startLevel(5.0); await wait(0.9); await shot("e_intro"); var g = App.game; g.introT = 0.0; g.spawnT = 99.0; g.gullT = 99.0; g.criticT = 999.0
	var c = Customer.new(1, g.slotX[1], ["hotdog"], 30.0); c.x = c.tx; c.state = "waiting"; g.customers.append(c); Shift.arrive(g, c); ok("critic", c.critic); await wait(0.6); await shot("e_critic")
	c.give("hotdog", {"age": 1.0}); g.pay(c, false); ok("counts five times", g.ratings.size() == 5, g.ratings); await wait(0.6); await shot("e_loved")
	Save.data.rep = {"hotdog": 4.9}; await wait(0.3); await shot("e_famous"); await perf("famous"); Save.data.rep = {"hotdog": 1.2}; await wait(0.3); await shot("e_avoided"); App.go("paused"); await wait(0.5); await shot("e_pause"); App.go("title")
	print(n, " checks ", bad, " failed")
## the SHOP: buy boosts by tapping, use them in a shift
func shop():
	await booted(); fresh(); Save.data.difficulty = "easy"; Save.data.coins = 1000.0; App.go("title"); await wait(0.6); await shot("s_title"); ok("open", press("SHOP") and App.screen == "shop", App.screen); await wait(0.6)
	for x in [200, 480, 760]: tap(x, 309); await wait(0.1)
	ok("one of each", Boosts.have("time") == 1 and Boosts.have("cash") == 1 and Boosts.have("calm") == 1, Save.data.boosts); ok("paid", Save.data.coins < 1000, Save.data.coins); await wait(0.4); await shot("s_shop")
	ok("nothing for real money", UI.buttons.size() == 4, UI.buttons.size())
	App.startLevel(1.0); var g = App.game; ok("30 s longer", g.time > g.diff.time + 28, g.time); await wait(0.6); await shot("s_intro")
	var c = Customer.new(0, g.slotX[0], ["hotdog"], 30.0); c.reg = {"name": "x"}; c.who = 1.0; c.food = 0.5; g.pay(c, false); ok("used up", Boosts.have("cash") == 0, Save.data.boosts); g.pay(c, false); ok("only one used", Boosts.have("time") == 0)
	App.go("title"); print(n, " checks ", bad, " failed")
## customers comment on what really happened, and that changes the restaurant
func rev():
	await booted(); fresh(); Save.data.difficulty = "easy"
	var one = func(age, wait_, opts):
		App.startLevel(1.0); var g = App.game; g.introT = 0.0; g.spawnT = 99.0; g.gullT = 99.0
		var c = Customer.new(0, g.slotX[0], ["hotdog"], 30.0); c.reg = Regulars.LIST[1]; c.x = c.tx; c.state = "waiting"; c.patience = c.maxPatience * wait_; g.customers.append(c)
		g.plates[0].accept("hotdog", opts)
		for i in int(age * 20): g.plates[0].update(0.05)
		drag([g.plates[0].x, g.plates[0].y], [c.x, 160.0]); return g
	var g = one.call(2.0, 0.95, {}); ok("best", g.reviews.size() == 1 and g.reviews[0].kind == "best", g.reviews); ok("reputation up", Reviews.rep() > 3); await wait(0.5); await shot("r_best")
	g = one.call(30.0, 0.9, {}); ok("cold", g.reviews[0].kind == "cold", g.reviews); await wait(0.5); await shot("r_cold")
	g = one.call(1.0, 0.95, {"kept": true, "again": true}); ok("reheated", g.reviews[0].kind == "again", g.reviews)
	g = one.call(1.0, 0.1, {}); ok("slow", g.reviews[0].kind == "slowHot", g.reviews); for i in 80: if g.customers.size(): await wait(0.1)
	ok("customer gone", g.customers.is_empty())
	var c = Customer.new(1, g.slotX[1], ["hotdog"], 30.0); c.x = c.tx; c.state = "waiting"; c.patience = 0.01; g.customers.append(c); await wait(0.5)
	ok("left", g.reviews[-1].kind == "left" and g.lost == 1, g.reviews); await shot("r_left")
	for i in 60: Reviews.add(g, c, {"stars": 5.0, "kind": "best"})
	ok("famous", Reviews.tier().name == "FAMOUS"); ok("other shop untouched", Reviews.rep("pizza") == 3); ok("kept in the save", JSON.parse_string(JSON.stringify(Save.data)).rep.hotdog > 4.4)
	g.earned = 400.0; g.served = 9.0; g.over = true; App.finishLevel(); await wait(1.6); await shot("r_results"); App.go("title"); await wait(0.8); await shot("r_title")
	App.openMap(); UI.openCard("hotdog"); await wait(0.9); await shot("r_card"); print(n, " checks ", bad, " failed")
## the whole tutorial, tapping only where Chef Pip points
func tut():
	await booted(); Engine.time_scale = 4.0; press("SHOW ME"); await wait(0.3); ok("lesson", App.screen == "tutorial" and Save.locked)
	var t0 := Time.get_ticks_msec(); var seen := {}
	while App.screen == "tutorial" and Time.get_ticks_msec() - t0 < 50000:
		await wait(0.12)
		if App.screen != "tutorial": break
		if Tutorial.phase == "lesson":
			seen[int(Tutorial.i)] = 1; var s = Tutorial.step()
			if s.get("to"): var r = s.at.call(); var z = s.to.call(); drag([r[0] + r[2] / 2, r[1] + r[3] / 2], [z[0] + z[2] / 2, z[1] + z[3] / 2])
			elif s.get("tap"): var r = s.at.call(); tap(r[0] + r[2] / 2, r[1] + r[3] / 2)
			elif not s.get("run"): tap(900, 300)
		elif Tutorial.phase == "ready": tap(576, 378)
		elif Tutorial.phase == "trial" and Tutorial.tip and Tutorial.tip.get("to"): var r = Tutorial.tip.at; var z = Tutorial.tip.to; drag([r[0] + r[2] / 2, r[1] + r[3] / 2], [z[0] + z[2] / 2, z[1] + z[3] / 2])
		elif Tutorial.phase == "trial" and Tutorial.tip: var r = Tutorial.tip.at; tap(r[0] + r[2] / 2, r[1] + r[3] / 2)
	ok("all 19 steps", seen.size() == 19, seen.size()); ok("done screen", App.screen == "tutdone", App.screen); print(Tutorial.result); ok("won", Tutorial.result and Tutorial.result.won); ok("gift", Save.data.coins == 80, Save.data)
	await wait(0.3); print(n, " checks ", bad, " failed")

func prof():
	await booted(); Save.data.tut = true; Save.data.coins = 700.0; var c = load("res://test/slim.gd").new(m.get_canvas_item()); m.ctx.begin(m.base); var old = m.ctx; m.ctx = c
	for w in ["upgrades", "play"]:
		if w == "play":
			App.startLevel(8.0); App.game.introT = 0.0
			for i in 4: App.game.spawnT = 0.0; App.game.update(0.016)
			await wait(1.2)
		else: App.go(w); await wait(0.4)
		for k in ["", "f", "s", "t", "i", "r", "o", "u", "m", "fstiroum"]: c.skip = k; await perf(w + " without " + k)
	m.ctx = old; c.free_items()

## progress survives closing the game: run "saveA", then "saveB x keep"
func saveA():
	await booted(); Save.locked = false; fresh(); Save.data.coins = 2300.0; App.go("title"); App.openMap(); UI.openCard("pizza"); await wait(0.05); press("BUY FOR"); await wait(0.05)
	Save.data.stars["3"] = 2.0; Save.write(); ok("file", FileAccess.file_exists("user://save.json")); print(n, " checks ", bad, " failed")
func saveB():
	await booted(); ok("title, not welcome", App.screen == "title", App.screen); ok("coins", Save.data.coins == 100, Save.data); ok("pizza kept", Save.owns("pizza") and Save.data.shop == "pizza", Save.data); ok("right food", CONFIG.shop().main == CONFIG.SHOPS.pizza.main)
	App.startLevel(1.0); await wait(0.3); ok("plays", App.screen == "playing"); m.back(); ok("back pauses", App.screen == "paused", App.screen); m.back(); ok("back to title", App.screen == "title", App.screen)
	App.openMap(); UI.openCard("taco"); m.back(); ok("back closes card", App.screen == "map" and not UI.shopCard); print(n, " checks ", bad, " failed")

## a kept picture must look exactly like one drawn from scratch, on every screen, after a lot of switching around
func same():
	await booted(); Save.data.tut = true; Save.data.coins = 700.0; m.set_process(false)
	var go := func(w):
		if w in ["play", "rush"]:
			seed(5); App.startLevel(8.0); App.game.introT = 0.0
			for i in 4: App.game.spawnT = 0.0; App.game.update(0.016)
			if w == "rush": App.game.time = 25.0
			for i in 90: App.game.update(0.02)
		elif w == "map": App.openMap()
		else: App.go(w)
	for round in 3: for w in ["title", "map", "upgrades", "play", "rush", "levels", "regulars", "shop", "awards", "settings", "howto"]:
		go.call(w); FX.shake = 0.0; await wait(0.7)
		for i in 35: App.t += 0.016; m.draw_all(App.game)
		seed(9); m.draw_all(App.game); await RenderingServer.frame_post_draw; var a := get_viewport().get_texture().get_image()
		var old = m.ctx; old.begin(m.base); old.finish(); m.ctx = Canvas.new(m.get_canvas_item()); seed(9); m.draw_all(App.game); await RenderingServer.frame_post_draw; var b := get_viewport().get_texture().get_image()
		m.ctx.free_items(); m.ctx = old; var d = a.compute_image_metrics(b, false); ok("%s %d looks the same" % [w, round], d.max < 24 and d.mean < 0.1, d)
		if d.max >= 24: a.save_png(out + "same_a.png"); b.save_png(out + "same_b.png")
	print(n, " checks ", bad, " failed")

## while the map zooms, every single frame must look exactly like one drawn from scratch (no leftovers from the frame before)
func zoomsame():
	await booted(); Save.data.tut = true; Save.data.coins = 700.0; App.openMap(); await wait(0.7); m.set_process(false); var worst := 0.0
	for i in 24:
		var z := 1.0 + 0.7 * sin(i * 0.4); UI.setZoom(z, 480.0, 270.0); UI.build(App); m.draw_all(App.game); await RenderingServer.frame_post_draw; var a := get_viewport().get_texture().get_image()
		var hidden := []
		for l in m.ctx._looks.values(): for it in l.items: if it.on: hidden.append(it.rid); RenderingServer.canvas_item_set_visible(it.rid, false)
		for q in m.ctx._loose: RenderingServer.canvas_item_set_visible(q, false)
		var old = m.ctx; m.ctx = Canvas.new(m.get_canvas_item()); m.draw_all(App.game); await RenderingServer.frame_post_draw; var b := get_viewport().get_texture().get_image(); m.ctx.free_items(); m.ctx = old
		for q in hidden: RenderingServer.canvas_item_set_visible(q, true)
		for q in m.ctx._loose: RenderingServer.canvas_item_set_visible(q, true)
		var d = a.compute_image_metrics(b, false); worst = maxf(worst, d.mean); ok("zoom step %d" % i, d.mean < 0.05, [d.max, d.mean])
	m.set_process(true); UI.setZoom(1.0, 480.0, 270.0)
	m.press(0, Vector2(400, 270)); m.press(1, Vector2(560, 270))
	for i in 6: m.motion(1, Vector2(560 + i * 12, 270), false); await wait(0.016)
	m.lift(1, Vector2(620, 270), false)
	for i in 3: m.motion(0, Vector2(400 + i * 14, 270), false); await wait(0.016)
	m.lift(0, Vector2(428, 270), false); var at = [UI.mapX, UI.mapY]; await wait(0.4); ok("map stays put after a pinch", at == [UI.mapX, UI.mapY], [at, UI.mapX, UI.mapY])
	var flips := 0; var was = null; UI.setZoom(1.0, 480.0, 270.0); UI.build(App)
	for i in 40: UI.setZoom(0.9 + (0.012 if i % 2 else -0.012), 480.0, 270.0); UI.build(App); flips += int(was != null and was != UI.signs); was = UI.signs
	ok("signs do not flicker", flips == 0, flips)
	print("worst difference ", worst, "; ", n, " checks ", bad, " failed")

## drag and drop with two real fingers, a pause in the middle, a wrong place
func hands():
	await booted(); fresh(); Save.data.owned = CONFIG.SHOPS.keys(); Save.data.difficulty = "easy"; Save.switchShop("hotdog"); App.startLevel(1.0); var g = App.game; g.introT = 0.0; g.spawnT = 99.0; g.gullT = 99.0
	var put = func(i, id):
		var c = Customer.new(i, g.slotX[i], [id], 60.0); c.reg = Regulars.LIST[1]; c.x = c.tx; c.state = "waiting"; g.customers.append(c)
	put.call(0, "hotdog"); put.call(1, "soda"); var st; var dr; var bin
	for s in g.stations:
		if s.def.kind == "trash": bin = s.def
		elif s is CookStation: 
			if s.def.id == "drinks": dr = s
			else: st = s
	var q = st.slots[0]; var d = dr.slots[0]; var cook = func(z): z.start(); z.state = "done"; z.held = 0.0
	cook.call(q); cook.call(d); var A := [q.x, q.y]; var C0 := [g.slotX[0], 160.0]; var C1 := [g.slotX[1], 160.0]; var P := [g.plates[1].x, g.plates[1].y]
	tap(q.x, q.y); for i in 60: if q.grab: await wait(0.05)
	ok("a tap does not move food", q.state == "done" and not q.grab and not g.plates[0].dish)
	drag(A, C1); await wait(0.3); ok("wrong customer", q.state == "done" and not q.grab and g.earned == 0)
	drag(A, P); await wait(0.1); ok("on the plate I chose", g.plates[1].dish and not g.plates[0].dish and q.state == "empty")
	m.press(0, Vector2(P[0], P[1])); m.press(1, Vector2(d.x, d.y)); m.motion(0, Vector2(300, 240), false); m.motion(1, Vector2(420, 230), false); await wait(0.15); ok("two hands", g.hands.size() == 2, g.hands.size()); await shot("h_two")
	m.motion(0, Vector2(C0[0], C0[1]), false); m.motion(1, Vector2(C1[0], C1[1]), false); m.lift(0, Vector2(C0[0], C0[1]), false); m.lift(1, Vector2(C1[0], C1[1]), false); ok("both served", g.served == 2, g.served)
	cook.call(q); m.press(0, Vector2(q.x, q.y)); m.motion(0, Vector2(500, 300), false); await wait(0.1); m._notification(NOTIFICATION_APPLICATION_FOCUS_OUT); ok("a call puts it back", App.screen == "paused" and g.hands.is_empty() and not q.grab and q.state == "done")
	App.go("playing"); m.press(0, Vector2(q.x, q.y)); m.motion(0, Vector2(500, 300), false); m.lift(0, Vector2(500, 300), true); await wait(0.3); ok("touch taken away", g.hands.is_empty() and not q.grab)
	drag(A, [bin.x + bin.w / 2.0, bin.y + 60.0]); await wait(0.1); ok("into the trash", q.state == "empty" and g.hands.is_empty()); await shot("h_end")
	print(n, " checks ", bad, " failed")

## what customers do when they get their food, and when they don't
func acts():
	await booted(); fresh(); Save.data.difficulty = "hard"; App.startLevel(1.0); var g = App.game; g.introT = 0.0; g.spawnT = 99.0; g.gullT = 99.0; var T := ["ketchup", "mustard"]; var c := []
	for i in 5:
		var x = Customer.new(i, g.slotX[i], [{"id": "hotdog", "tops": T}, "soda"] if i == 3 else [{"id": "hotdog", "tops": T}], 60.0); x.who = [0.0, 7.0, 9.0, 6.0, 4.0][i]; x.reg = Regulars.LIST[int(x.who)]; x.look.who = x.who; x.critic = false; x.x = x.tx; x.state = "waiting"; x.patience = x.maxPatience * [0.95, 0.9, 0.05, 0.9, 0.0001][i]; g.customers.append(x); c.append(x)
	for i in 3: c[i].give("hotdog", {"tops": T, "age": 99.0 if i == 2 else 0.0}); g.pay(c[i], false)
	c[3].give("soda", {}); await wait(0.25); ok("eating", c[0].act == "hold" and c[2].act == "hold", c.map(func(x): return x.act)); ok("half", c[3].act == "cheer" and c[3].state == "waiting"); ok("fist", c[4].act == "fist"); await shot("a_1")
	print("game clock ", c[0].end); for i in 100: if c[0].end < 1.1: await wait(0.05)
	ok("cheers", c[0].act == "cheer", c[0].act); ok("shrugs", c[2].act == "shrug", c[2].act); ok("back to normal", c[3].act == ""); await shot("a_2")
	g.warmer.add("hotdog", {}); drag([g.warmer.spots[0].x, g.warmer.spots[0].y], [c[3].x, 160.0]); ok("wrong food", c[3].act == "shrug", c[3].act); for i in 160: if g.customers.size() > 1: await wait(0.05)
	ok("they left", g.customers.size() == 1, g.customers.size())
	print(n, " checks ", bad, " failed")

## rude customers: pay, get kicked out, or run
func rude():
	await booted(); fresh(); Save.data.difficulty = "easy"; App.startLevel(1.0); ok("none in level 1", App.game.rudeT < 0); App.startLevel(3.0); var g = App.game; ok("later on", g.rudeT > 0); g.introT = 0.0; g.spawnT = 99.0; g.gullT = 99.0; g.rudeT = -1.0; var c := []
	for i in 3:
		var x = Customer.new(i, g.slotX[i], ["hotdog"], 60.0); if i != 1: Talk.make(x, i / 2.0)
		x.x = x.tx - 5.0; g.customers.append(x); c.append(x)
	for i in 60: if c[1].word == "": await wait(0.03)
	await wait(0.2); ok("everyone says hello", c.all(func(x): return x.word != "" and x.wordT > 0), c.map(func(x): return x.word)); ok("and moves", c[1].act == "wave" and c[0].act == "fist"); await shot("r_1")
	for i in [0, 2]: c[i].give("hotdog", {"age": 0.0}); g.pay(c[i], false)
	ok("no money yet", g.earned == 0 and c[0].state == "refusing"); for i in 80: if c[0].end < 1.2: await wait(0.04)
	ok("arms crossed", c[0].act == "cross", c[0].act); await shot("r_2")
	var R = Talk.rects(c[0]); for i in 3: tap(R.pay[0] + 40, R.pay[1] + 20)
	ok("pays", c[0].gone_ == "paid" and g.earned >= 10, [c[0].gone_, g.earned]); var e = g.earned; var K = Talk.rects(c[2]).kick; c[1].patience = 20.0; tap(K[0] + 40, K[1] + 20); ok("kicked", c[2].gone_ == "kicked" and g.kicked == 1 and g.earned == e); ok("the others cheer up", c[1].patience > 20 and c[1].act == "cheer"); await wait(0.25); await shot("r_3")
	for i in 100: if g.customers.size() > 1: await wait(0.05)
	ok("both gone", g.customers.size() == 1)
	var z = Customer.new(2, g.slotX[2], ["hotdog"], 60.0); Talk.make(z, 1.0); z.x = z.tx; z.state = "waiting"; g.customers.append(z); z.give("hotdog", {}); g.pay(z, false); z.sulk = 0.1; for i in 80: if z.gone_ == "": await wait(0.05)
	ok("ran", z.gone_ == "ran" and g.dodged == 1 and g.earned == e); await shot("r_4"); print(n, " checks ", bad, " failed")

func typed(code: int, down := true):
	var e := InputEventKey.new(); e.keycode = code; e.physical_keycode = code; e.pressed = down; m._input(e)
func hit(code: int): typed(code); typed(code, false)
## the newest things: comments, secret codes and actions, the cheat menu, zoom with wheel, keys and double tap
func secrets():
	await booted(); fresh(); App.go("title"); await wait(0.3)
	tap(260, 353); await wait(0.6); ok("stars open the window", App.screen == "reviews", App.screen); await shot("pc_none"); App.go("title")
	for i in 7: tap(300, 150); await wait(0.08)
	ok("logo", Save.data.coins == 300, Save.data.coins); await wait(0.4); await shot("pc_found")
	UI.openSettings(App); press("SECRET CODE"); await wait(0.2); ok("code window", App.screen == "code", App.screen)
	for c in "NEONBITEZ": hit(c.unicode_at(0))
	hit(KEY_BACKSPACE); hit(KEY_S); hit(KEY_ENTER); ok("typed NEONBITES", Save.data.coins == 800, Save.data.coins)
	for c in "JACKPOT": press(c)
	press("USE CODE"); ok("JACKPOT", Boosts.have("mega") == 1)
	for q in [["BEACHPARTY", "double"], ["GOLDRUSH", "gold"], ["CHILLOUT", "calm"]]:
		for c in q[0]: hit(c.unicode_at(0))
		hit(KEY_ENTER); ok(q[0], Boosts.have(q[1]) == 5, Boosts.have(q[1]))
	await wait(0.3); await shot("pc_code"); hit(KEY_ESCAPE); ok("escape", App.screen == "settings", App.screen); App.go("title"); await wait(3.7)
	for c in "ddcdcc":
		if c == "d": tap(250, 424)
		else: tap(388, 430)
		await wait(0.12)
	ok("cheat menu", App.screen == "cheats", App.screen); await wait(0.5)
	for i in 12: var at = Secrets.spotOf(float(i)); tap(at[0] + 235, at[1] + 56); await wait(0.05)
	await shot("pc_cheats"); ok("all restaurants", Save.data.owned.size() == 17, Save.data.owned.size()); ok("ten times", Boosts.pay({"perks": [], "goldT": 0.0}) == 10)
	Save.switchShop("beach"); App.startLevel(8.0); var g = App.game; g.introT = 0.0; var k = g.stations[0].slots[0]; k.tap(g)
	for i in 900: g.update(0.0167)
	if k.state == "flip": k.tap(g)
	for i in 900: g.update(0.0167)
	ok("never burns", k.state == "done", k.state); ok("nobody leaves", g.lost == 0, g.lost); ok("fever", g.fever > 0)
	for c in Secrets.CHEATS: if not c.once: Secrets.cheat(c)
	App.go("title"); App.startLevel(1.0); App.game.introT = 0.0
	for i in 5400: if not App.game.over: App.game.update(0.0167)
	ok("comments kept", Reviews.said().size() > 3, Reviews.said().size()); App.go("title"); tap(260, 353); await wait(0.6); await shot("pc_said"); ok("advice", Reviews.advice().size() > 0)
	App.openMap(); await wait(0.3); UI.setZoom(1.0, 480.0, 270.0); UI.mapX = 0.0; UI.mapY = 0.0; UI.build(App)
	for i in 7: tap(264, 200); await wait(0.08)
	ok("wheel", Boosts.have("double") >= 12, Boosts.have("double")); var c0 = Save.data.coins
	for a in [KEY_UP, KEY_UP, KEY_DOWN, KEY_DOWN, KEY_LEFT, KEY_RIGHT, KEY_LEFT, KEY_RIGHT]: hit(a); await wait(0.05)
	ok("steps", Save.data.coins == c0 + 1000, Save.data.coins - c0)
	UI.setZoom(1.0, 480.0, 270.0); UI.build(App); var w := InputEventMouseButton.new(); w.button_index = MOUSE_BUTTON_WHEEL_UP; w.pressed = true; w.position = Vector2(600, 270); m._input(w); await wait(0.9); ok("mouse wheel", UI.mapZ > 1.15, UI.mapZ)
	hit(KEY_MINUS); await wait(0.9); ok("minus key", UI.mapZ < 1.0, UI.mapZ)
	print(n, " checks, ", bad, " failed")

## the codes hidden in the game, the code book and the second page of cheats
func clues():
	await booted(); Save.locked = false; fresh(); App.startLevel(2.0); var g = App.game; g.introT = 0.0; await wait(1.0); Secrets.bottleT = g.time;
	for i in 60: if Secrets.thing == null: await wait(0.05)
	ok("bottle comes", Secrets.thing != null); Secrets.thing.x = 300.0; await wait(0.05); await shot("pc_bottle"); tap(Secrets.thing.x, Secrets.thing.y); ok("bottle", Secrets.noted("BEACHPARTY")); await wait(0.6); await shot("pc_paper")
	for s in g.stations: if s.def.kind == "trash": for i in 5: tap(s.def.x + s.def.w / 2, s.def.y + s.def.h / 2); await wait(0.08)
	ok("trash", Secrets.noted("RECYCLE")); g.time = 20.0; Secrets.starT = 20.0; await wait(0.7); ok("star comes", Secrets.thing != null); Secrets.thing.x = 420.0; await wait(0.05); await shot("pc_star"); tap(Secrets.thing.x, Secrets.thing.y); ok("star", Secrets.noted("NIGHTOWL"))
	g.earned = 100000.0; g.over = true; await wait(0.6); ok("receipt", App.screen == "results" and Secrets.noted("NEONBITES"), App.screen); App.go("title"); App.openMap(); await wait(0.5); UI.setZoom(1.0, 480.0, 270.0); UI.mapX = 400.0; UI.mapY = 80.0; UI.build(App)
	for i in 5: tap(440, 265); await wait(0.08)
	ok("fountain", Secrets.noted("GOLDRUSH"))
	for id in ["JACKPOT", "CHILLOUT", "BIRDBRAIN", "LOSTWALLET", "FIVESTAR"]: ok(id, Secrets.clue(id) and not Secrets.clue(id))
	App.go("title"); UI.openSettings(App); press("SECRET CODE"); await wait(0.1); press("CODE BOOK"); await wait(0.5); ok("book", App.screen == "book", App.screen); await shot("pc_book"); var c0 = Save.data.coins
	for i in 10: var a = Secrets.bookSpot(float(i)); tap(a[0] + 384, a[1] + 34); await wait(0.05)
	ok("all paid", Save.data.coins - c0 == 3200, Save.data.coins - c0); hit(KEY_ESCAPE); ok("escape", App.screen == "code", App.screen)
	App.go("cheats"); await wait(0.3); press("MORE CHEATS")
	for i in 12: var a = Secrets.spotOf(float(i)); tap(a[0] + 235, a[1] + 56); await wait(0.05)
	await shot("pc_cheats2"); ok("friends", Secrets.spent("friends")); Save.switchShop("beach"); App.startLevel(8.0); g = App.game; g.introT = 0.0; var k = g.stations[0].slots[0]; k.tap(g); g.warmer.add("burger", {}); var done := false
	for i in 660: g.update(0.0167); if k.state == "done": done = true
	ok("cooks itself", done, k.state); ok("warmer", g.warmer.items[0].state == "hot"); ok("neon", g.rush); ok("busy", g.customers.size() >= 3, g.customers.size()); ok("one thing", g.customers.all(func(c): return c.order.size() == 1)); await wait(0.2); await shot("pc_dance")
	App.go("cheats"); press("ALL OFF"); ok("all off", not Secrets.anyOn()); print(n, " checks, ", bad, " failed")

func cold():
	await booted(); fresh()
	for w in [["icecream", "FREEZER", 27.0], ["sushi", "FRIDGE", 27.0], ["hotdog", "WARMER", 18.0]]:
		Save.data.owned = CONFIG.SHOPS.keys(); Save.switchShop(w[0]); App.startLevel(3.0); var g = App.game; g.introT = 0.0; g.warmer.add(CONFIG.shop().main, {}); ok(w[0], CONFIG.keeper() == w[1] and is_equal_approx(g.warmer.items[0].max, w[2]), [CONFIG.keeper(), g.warmer.items[0].max]); await wait(2.5); await shot("pc_cold_" + w[0])
	var c = Customer.new(0.0, 100.0, ["soda"], 50.0); c.speak("I'm so hungry!", 1.0); ok("thirsty", c.word == "I'm so thirsty!", c.word); print(n, " checks, ", bad, " failed")

func styles():
	await booted(); fresh(); Save.data.shop = "hotdog"; Save.data.owned = ["hotdog"]; Save.data.erase("pals"); Save.data.erase("heard"); Save.data.friends = {"0": 9.0, "5": 16.0}; CONFIG.useShop.call("hotdog"); Save.data.coins = 20000.0
	ok("old hearts", Regulars.visits(0) == 9 and Regulars.best() == 1, [Regulars.visits(0), Regulars.best(), Save.data.pals])
	Styles.open(App); await wait(0.7); await shot("pc_styles"); var gold = Styles.LOOKS[4]
	for p in ["stove", "box", "drinks", "counter", "bin"]: ok("buy " + p, Styles.buy(p, gold), p)
	ok("pay", is_equal_approx(Styles.pay(), 1.3) and Save.data.coins == 5000, [Styles.pay(), Save.data.coins]); UI.build(App); await wait(0.3); await shot("pc_styles2")
	App.startLevel(5.0); App.game.introT = 0.0; await wait(4.5); await shot("pc_gold"); Save.data.owned.append("donut"); Save.switchShop("donut"); App.go("regulars"); await wait(0.5); await shot("pc_reg")
	ok("fresh", Regulars.here().all(func(i): return Regulars.hearts(i) == 0) and Styles.worn("stove") == "", Regulars.here()); App.startLevel(4.0); App.game.introT = 0.0; await wait(6.5); await shot("pc_donut"); print(n, " checks, ", bad, " failed")
## the ribs smoker: the lid closes while it smokes, opens to baste and when the ribs are ready
func smoker():
	await booted(); fresh(); Save.data.owned = CONFIG.SHOPS.keys(); Save.data.difficulty = "normal"; Save.switchShop("bbq"); App.startLevel(4.0); var g = App.game; g.introT = 0.0; g.spawnT = 99.0
	var q = g.stations.filter(func(s): return s is CookStation and s.def.id != "drinks")[0].slots; await wait(0.6)
	q[0].tap(g); q[1].start(); q[1].t = q[1].cookTime * 0.6; q[1].flipped = true; await wait(0.7)
	ok("lids closed", q[0].lid >= 1.0 and q[1].lid >= 1.0 and q[2].lid <= 0.0, [q[0].lid, q[1].lid, q[2].lid]); ok("smoke", FX.parts.size() > 5, FX.parts.size())
	q[2].start(); q[2].t = q[2].cookTime * 0.5; await wait(0.4); q[2].tap(g); q[3].start(); q[3].flipped = true; q[3].t = q[3].cookTime - 0.01; await wait(0.25); await shot("smoker")
	ok("open while basting", q[2].flipAnim > 0.0 and q[2].lid < 1.0, [q[2].flipAnim, q[2].lid]); var f0 := Engine.get_process_frames(); var t0 := Time.get_ticks_msec(); while q[2].lid < 1.0 and q[2].state == "cooking" and Time.get_ticks_msec() - t0 < 6000: await get_tree().process_frame
	print("closed after ms ", Time.get_ticks_msec() - t0, " pictures ", Engine.get_process_frames() - f0, " ", q[2].state, " ", q[2].t / q[2].cookTime); ok("closed again", q[2].lid >= 1.0, [q[2].lid, q[2].flipAnim, q[2].state]); await wait(0.6); ok("open when ready", q[3].state == "done" and q[3].lid <= 0.0)
	App.go("paused"); await wait(0.3); var had = FX.parts.size(); await wait(1.0); ok("no smoke piles up in pause", FX.parts.size() <= had, [had, FX.parts.size()]); print(n, " checks, ", bad, " failed")
## surprises: visitors, the treasure, the ball, the switches, and a damaged save
func eggs():
	await booted(); print("locked ", Save.locked); Save.locked = false; fresh(); Save.data.owned = CONFIG.SHOPS.keys(); Save.data.coins = 0.0; App.go("title"); await wait(0.3)
	for i in 8: tap(525, 325); await wait(0.15)
	ok("ball", Eggs.has("ball") and Save.data.coins == 150, Save.data.coins); await shot("ball")
	App.openMap(); await wait(0.6); UI.setZoom(1.0, 480.0, 270.0); UI.mapX = 0.0; UI.mapY = 9999.0; UI.panMap(0.0, 0.0); UI.build(App); await wait(0.5)
	for i in 5: tap((Eggs.X[0] - UI.mapX) * UI.mapZ, (Eggs.X[1] - UI.mapY) * UI.mapZ); await wait(0.12)
	ok("chest", Eggs.has("chest")); await wait(0.4); await shot("chest"); Save.switchShop("hotdog"); App.startLevel(4.0); App.game.introT = 0.0; App.game.spawnT = 99.0; await wait(0.2)
	for k in ["crab", "duck", "dolphin"]:
		Eggs.note = null; Eggs.send(k); Eggs.guest.x = 400.0
		if k == "dolphin": Eggs.guest.t = 0.35
		await wait(0.1); tap(Eggs.guest.x, Eggs.guest.y - (Eggs.leap(Eggs.guest) if k == "dolphin" else 0.0)); await wait(0.25); ok(k, Eggs.has(k)); await shot(k); Eggs.guest = null
	App.game.time = 29.9; Eggs.ufoT = 0.0; await wait(1.5); Eggs.send("ufo"); Eggs.guest.x = 300.0
	for i in 3: tap(Eggs.guest.x, Eggs.guest.y); await wait(0.15)
	ok("ufo", Eggs.has("ufo")); await shot("ufo"); Eggs.guest = null
	ok("new year", Eggs.newYear(20818.0) == Eggs.newYear(20819.0) and Eggs.newYear(20818.0) and not Eggs.newYear(20817.0) and not Eggs.newYear(20820.0))
	Save.data.fun = {"year": true}; await wait(1.5); await shot("year")
	Save.switchShop("icecream"); App.startLevel(4.0); App.game.introT = 0.0; App.game.spawnT = 0.0; await wait(0.3); var w = App.game.warmer
	for i in 5: tap(w.x + w.w / 2, w.y + w.h - 11); await wait(0.12)
	ok("cold", Eggs.has("cold")); Save.data.fun = {"crab": true, "ufo": true, "cold": true}; await wait(2.0); await shot("fun")
	Save.data.eggs["year"] = 1.0; Secrets.open(App); App.go("book"); await wait(0.3); press("SURPRISES"); await wait(0.3); await shot("book"); tap(425, 108); await wait(0.1); ok("switch", not Eggs.on("crab")); ok("all", Eggs.found() == 8, Eggs.found())
	Save.reset(); ok("reset", Eggs.found() == 0 and not Eggs.on("ufo"))
	var f = FileAccess.open("user://save.json", FileAccess.WRITE); f.store_string('{"coins":null,"owned":["hotdog","mars"],"shop":"mars","difficulty":"insane","stars":null,"tut":true}'); f.close(); Save.load_()
	ok("damaged save", Save.data.coins == 0 and Save.data.owned.size() == 1 and Save.data.shop == "hotdog" and Save.data.difficulty == "normal" and Save.data.stars != null, Save.data); App.go("title"); await wait(0.2); App.openMap(); await wait(0.3); fresh(); print(n, " checks, ", bad, " failed")
## the auto server: nothing without it, slow as an upgrade, fast as a cheat; and places on a tablet-shaped window fit both ways
func server():
	await booted(); fresh(); Save.locked = false
	var shift := func(shop, cheat, level):
		Save.data.owned = CONFIG.SHOPS.keys(); Save.switchShop(shop); Save.data.cheats = {"self": true, "server": cheat}; Save.setUpg("server", level); App.startLevel(5.0); var g = App.game; g.introT = 0.0; g.gullT = 99.0
		for i in 60 * 60:
			for s in g.stations: if s.def.kind == "cook" and s.active: for q in s.slots: if q.state == "empty" or q.state == "burnt": q.tap(g)
			g.update(1 / 60.0)
		return [g.served, g.lost]
	for id in CONFIG.SHOPS.keys(): var r = shift.call(id, true, 0.0); ok("fast server " + id, r[0] >= 15 and r[1] == 0, r)
	Save.data.difficulty = "easy"; var none = shift.call("hotdog", false, 0.0)[0]; var slow = shift.call("hotdog", false, 1.0)[0]; ok("none without", none == 0, none); ok("slow", slow >= 1 and slow <= 8, slow); print("served in a minute: ", slow)
	for y in range(-60, 620, 17): ok("there and back", absf(CONFIG.unlift(CONFIG.lift(float(y))) - y) < 0.01, y)
	print("server tested, room above ", CONFIG.VIEW.y)
## both helpers together run the place; server or cook, never both; the food critic and the boss
func chef():
	await booted(); fresh(); Save.locked = false
	for id in CONFIG.SHOPS.keys():
		Save.data.owned = CONFIG.SHOPS.keys(); Save.switchShop(id); Save.data.cheats = {"server": true, "chef": true}; App.startLevel(5.0); var g = App.game; g.introT = 0.0; g.gullT = 99.0
		for i in 60 * 60: g.update(1 / 60.0)
		ok("runs itself " + id, g.served >= 15 and g.lost == 0 and g.burnt == 0, [g.served, g.lost, g.burnt])
	fresh(); Save.data.cheats = {}; Save.setUpg("chef", 1.0); ok("barred", CONFIG.barred("server") and not CONFIG.barred("chef")); Save.data.coins = 9000.0; App.go("upgrades"); await wait(0.4); await shot("chef_upgrades")
	for i in 2:
		App.startLevel(5.0); var g = App.game; g.introT = 0.0; g.spawnT = 99.0; g.gullT = 99.0; var c = Customer.new(1, g.slotX[1], ["hotdog"], 30.0); c.x = c.tx; c.state = "waiting"; g.customers.append(c); Shift.makeVip(c, i); await wait(0.5); await shot("vip%d" % i)
		c.give("hotdog", {"age": 99.0 * i}); g.pay(c, false); ok("stars", g.reviews[-1].stars == (3.0 if i else 5.0), g.reviews[-1]); await wait(0.9); await shot("vip%d_marks" % i)
	for i in Regulars.here(): Regulars.book()[i] = 15.0
	App.go("regulars"); await wait(0.5); await shot("regulars12"); print(n, " checks, ", bad, " failed")
