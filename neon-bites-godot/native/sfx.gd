class_name Sfx
extends RefCounted
## Sound effects and background music. The files in snd/ are made by tools/sounds.py.
static var muted = false
static var musicOff = false
static var musicVol = 0.7        # the sliders in SETTINGS, 0 to 1
static var soundVol = 0.7
const MUSIC := 0.6              # loudness with the slider at 100%
const FRY := 0.23
static var _last := -1.0
static var _lastFry := -1.0
const LOOPS := ["beach", "rush", "fry"]        # and the song of the shop: "song_ramen" is snd/songs/ramen.ogg
static var _owner: Node
static var _snd := {}
static var _players: Array[AudioStreamPlayer] = []
static var _loops := {}
static var _i := 0
static func unlock(): pass
static func start(owner: Node):
	_owner = owner
	for i in 12: var p := AudioStreamPlayer.new(); owner.add_child(p); _players.append(p)
	for f in ResourceLoader.list_directory("res://snd"):
		if f.get_extension() in ["ogg", "wav"]: _snd[f.get_basename()] = load("res://snd/" + f)
	for n in LOOPS: _add(n, _snd[n])
static func _add(name: String, stream):
	stream.loop = true; var p := AudioStreamPlayer.new(); p.stream = stream; _owner.add_child(p); _loops[name] = {"p": p, "v": 0.0}
## only the song of the shop you play is in memory
static func _song(name: String):
	for n in _loops.keys(): if n.begins_with("song_"): _loops[n].p.queue_free(); _loops.erase(n)
	_add(name, load("res://snd/songs/" + name.trim_prefix("song_") + ".ogg"))
static func play(name = null, rate = null):
	if muted or _players.is_empty() or not _snd.has(name): return
	var p := _players[_i]; _i = (_i + 1) % _players.size(); p.stream = _snd[name]; p.volume_db = linear_to_db(maxf(0.001, soundVol)); p.pitch_scale = 1.0 if rate == null else float(rate); p.play()
## a loop towards a loudness: slowly between two songs, at once (now) when the player moves a slider or switches it off
static func _loop(name: String, vol: float, now: bool):
	var l: Dictionary = _loops[name]; var p: AudioStreamPlayer = l.p
	if vol == 0.0 and not p.playing: return
	l.v = vol if now else move_toward(l.v, vol, 0.75 * p.get_process_delta_time())       # by time, so slow phones fade just as fast
	if l.v <= 0.0: l.v = 0.0; p.stop(); return
	p.volume_db = linear_to_db(l.v)
	if not p.playing: p.play()
## called every frame with what should be playing; quiet = the game is paused
static func music(track = null, quiet = null):
	if _loops.is_empty(): return
	var v: float = 0.0 if musicOff else musicVol * MUSIC; var now := v != _last; _last = v
	if v > 0.0 and track.begins_with("song_") and not _loops.has(track): _song(track)
	for t in _loops: if t != "fry": _loop(t, v * (0.4 if quiet else 1.0) if t == track else 0.0, now or v == 0.0)
static func fry(on = null):
	if _loops.is_empty(): return
	if muted: for p in _players: p.stop()
	var v: float = 0.0 if muted else soundVol * FRY; var now := v != _lastFry; _lastFry = v
	_loop("fry", v if on else 0.0, now or v == 0.0)
## the app went to the background or came back
static func hold(on: bool): AudioServer.set_bus_mute(0, on); for n in _loops: _loops[n].p.stream_paused = on
