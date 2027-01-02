extends Node2D
## Starts the game, fits it to the screen, reads touch / mouse / keys and runs one frame at a time.
var ctx: Canvas
var base := Transform2D.IDENTITY
var warm := []                 # pictures still to get ready
var fingers := {}
var pinch = null
var held := {}
const ARROWS := {KEY_LEFT: Vector2(-1, 0), KEY_RIGHT: Vector2(1, 0), KEY_UP: Vector2(0, -1), KEY_DOWN: Vector2(0, 1)}
const MENUS := ["title", "levels", "confirmReset", "upgrades", "map", "loading", "regulars", "reviews", "code", "book", "cheats", "shop", "styles", "awards", "daily", "missions", "welcome", "tutdone"]

func _ready():
	G.tree = get_tree(); Canvas.lilita = load("res://fonts/lilita.woff2"); Canvas.fredoka = load("res://fonts/fredoka.woff2")
	ctx = Canvas.new(get_canvas_item()); Sfx.start(self)
	for c in [CONFIG, Save, Art, SkinArt, FX, Regulars, Reviews, Talk, Boosts, Styles, Secrets, Eggs, Shift, Awards, Daily, Missions, Neon, Stations, Plates, Customers, Sprites, Games, GUI, Tips, Tutorial, UI, App]: c.setup()
	Save.load_()
	for f in ResourceLoader.list_directory("res://img"): if f.ends_with(".webp"): warm.append(f.trim_suffix(".webp"))
	get_viewport().size_changed.connect(fit); fit()
	App.load_(func(): App.go("welcome" if Tutorial.isNew() else "daily" if Daily.ready() else "title"))
func _exit_tree(): ctx.free_items()

## The 16:9 layout sits in the middle; longer phones and squarer tablets get extra scenery around it.
func fit():
	var W = CONFIG.W; var H = CONFIG.H; var V = CONFIG.VIEW; var z := Vector2(get_viewport().get_visible_rect().size); var s := minf(z.x / W, z.y / H)
	V.x = clampf((z.x / s - W) / 2.0, 0.0, V.MAX_X); V.y = clampf((z.y / s - H) / 2.0, 0.0, V.MAX_Y)
	base = Transform2D(0.0, Vector2(s, s), 0.0, Vector2((z.x - W * s) / 2.0, (z.y - H * s) / 2.0))
	if App.screen == "map": UI.setZoom(UI.mapZ, W / 2.0, H / 2.0)
	if App.screen in ["map", "playing", "tutorial"]: UI.build(App)  # their buttons sit at the edges

func _process(delta):
	var dt := clampf(delta, 0.0, 0.05); App.t += dt
	if App.wait: App.waitStep(dt)
	if App.screen == "loading":
		var t0 := Time.get_ticks_msec()
		while warm.size() and Time.get_ticks_msec() - t0 < 12: Sprites.img(warm.pop_back())
		App.loadStep(dt)
	if App.screen == "tutorial": Tutorial.update(dt)
	var g = App.game
	if App.screen == "map": UI.glideMap(dt, App)
	if App.screen == "playing":
		g.update(dt)
		if g.over: App.finishLevel()
	draw_all(g); App.sound()
func draw_all(g):
	ctx.begin(base); ctx.save()
	if g and FX.shake > 0.0: ctx.translate((randf() - 0.5) * FX.shake, (randf() - 0.5) * FX.shake)
	if g and not (App.screen == "settings" and App.from == "title") and (not App.screen in MENUS or (App.screen == "upgrades" and g.over)):
		g.draw(ctx, App.t)
		if App.screen == "tutorial": UI.hud(ctx, g, App.t)
		if App.screen == "playing":
			UI.hud(ctx, g, App.t)
			if g.introT > 0.0: UI.drawIntro(ctx, g)
	else: Sprites.Art_beach_2(ctx, App.t, CONFIG.H, false)
	FX.drawFlash(ctx); ctx.restore(); UI.render(ctx, App, App.t); ctx.finish()

# ---------- input ----------
func pos(p: Vector2) -> Vector2: return base.affine_inverse() * p
func spread():
	var v := fingers.values(); return {"d": maxf(20.0, v[0].distance_to(v[1])), "at": (v[0] + v[1]) / 2.0}
func press(id: int, p: Vector2):
	fingers[id] = p
	if fingers.size() == 2 and App.zoom.start.call(): pinch = spread(); return
	if pinch: pinch = spread()
	else: App.tap(p.x, p.y, null, float(id))
func motion(id: int, p: Vector2, mouse: bool):
	if fingers.has(id): fingers[id] = p
	if pinch:
		var n = spread(); var d: Vector2 = n.at - pinch.at; App.zoom.pinch.call(n.d / pinch.d, n.at.x, n.at.y, d.x, d.y); pinch = n; return
	UI.mouse = [p.x, p.y] if mouse else null
	App.move(p.x, p.y, null, null, float(id))
func lift(id: int, p: Vector2, cancelled: bool):
	fingers.erase(id)
	if pinch:
		if fingers.size() < 2:
			pinch = null
			if fingers.size(): var q: Vector2 = fingers.values()[0]; App.zoom.end.call(q.x, q.y)
		else: pinch = spread()
	elif cancelled: App.up(null, null, float(id))
	else: App.up(p.x, p.y, float(id))
func _input(e):
	if e is InputEventScreenTouch:
		if e.pressed: press(e.index, pos(e.position))
		else: lift(e.index, pos(e.position), e.canceled)
	elif e is InputEventScreenDrag: motion(e.index, pos(e.position), false)
	elif e is InputEventMouseMotion: motion(100, pos(e.position), true)
	elif e is InputEventMouseButton:
		var p := pos(e.position)
		if e.button_index == MOUSE_BUTTON_LEFT:
			if e.pressed: press(100, p)
			else: lift(100, p, false)
		elif e.pressed and e.button_index in [MOUSE_BUTTON_WHEEL_UP, MOUSE_BUTTON_WHEEL_DOWN]:
			var up: bool = e.button_index == MOUSE_BUTTON_WHEEL_UP
			if e.shift_pressed: App.move(null, null, -60.0 if up else 60.0, 0.0)
			else: App.zoom.wheel.call(1.2 if up else 1 / 1.2, p.x, p.y)
	elif e is InputEventKey and not e.echo:
		if e.pressed:
			if App.screen == "code":                      # typing a secret code
				if e.keycode == KEY_ESCAPE: App.go("settings")
				elif e.keycode == KEY_BACKSPACE: Secrets.key("Backspace")
				elif e.keycode in [KEY_ENTER, KEY_KP_ENTER]: Secrets.key("Enter")
				elif e.keycode >= KEY_A and e.keycode <= KEY_Z: Secrets.key(char(e.keycode))
				return
			if ARROWS.has(e.keycode) and App.screen == "map" and UI.shopCard == null: Secrets.move(ARROWS[e.keycode].x, ARROWS[e.keycode].y)
			if e.keycode == KEY_ESCAPE and App.screen == "book": App.go("code"); return
			if e.keycode in [KEY_ESCAPE, KEY_P]: back() if e.keycode == KEY_ESCAPE and App.screen == "map" else App.tap(-1.0, -1.0, "pause")
			if e.keycode in [KEY_PLUS, KEY_EQUAL, KEY_KP_ADD]: App.zoom.wheel.call(1.35, null, null)
			if e.keycode in [KEY_MINUS, KEY_KP_SUBTRACT]: App.zoom.wheel.call(1 / 1.35, null, null)
			if e.keycode == KEY_F11: get_window().mode = Window.MODE_WINDOWED if get_window().mode == Window.MODE_FULLSCREEN else Window.MODE_FULLSCREEN
		if ARROWS.has(e.keycode):
			if e.pressed: held[e.keycode] = 1
			else: held.erase(e.keycode)
			var d := Vector2.ZERO
			for k in held: d += ARROWS[k]
			App.arrow(d.x, d.y)
func back():
	if App.screen == "loading": return
	if App.screen == "map" and UI.shopCard: UI.closeCard()
	elif App.screen == "playing": App.go("paused")
	elif App.screen == "title": get_tree().quit()
	elif App.screen == "tutorial": Tutorial.skip()
	elif App.screen == "settings": App.go(App.from)
	else: App.go("title")
func _notification(what):
	if what == NOTIFICATION_APPLICATION_PAUSED: Sfx.hold(true)
	elif what == NOTIFICATION_APPLICATION_RESUMED: Sfx.hold(false)
	if what == NOTIFICATION_WM_GO_BACK_REQUEST: back()
	elif what in [NOTIFICATION_APPLICATION_PAUSED, NOTIFICATION_APPLICATION_FOCUS_OUT, NOTIFICATION_WM_WINDOW_FOCUS_OUT]:
		held.clear(); fingers.clear(); pinch = null
		if ctx: 
			App.hold = null; UI.letGo()
			if App.game: App.game.dropAll()
			if App.screen == "playing": App.go("paused")
