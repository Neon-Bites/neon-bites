class_name Pic
extends RefCounted
## One picture from res://img. `width` is 0 when it does not exist.
var tex: Texture2D
var width := 0.0
var height := 0.0

static func of(t: Texture2D) -> Pic:
	var p := Pic.new(); p.tex = t; p.width = t.get_width(); p.height = t.get_height(); return p
static func open(name: String) -> Pic:
	var path := "res://img/%s.webp" % name
	return of(load(path)) if ResourceLoader.exists(path) else Pic.new()
static func _plain(im: Image) -> Image:
	if im.is_compressed(): im.decompress()
	im.clear_mipmaps(); im.convert(Image.FORMAT_RGBA8); return im
static func _done(im: Image) -> Pic:
	im.generate_mipmaps(); return of(ImageTexture.create_from_image(im))
## a shop that is not bought yet
static func grey(p: Pic) -> Pic:
	var im := _plain(p.tex.get_image()); im.adjust_bcs(1.0, 1.0, 0.0); return _done(im)
## one food picture, charred
static func burnt(p: Pic, r: Rect2i, col: Color) -> Pic:
	var cell := _plain(p.tex.get_image()).get_region(r)
	var data := cell.get_data(); var a := col.a; var c := [col.r * 255.0 * a, col.g * 255.0 * a, col.b * 255.0 * a]
	for k in range(0, data.size(), 4):
		if data[k + 3] == 0: continue
		data[k] = int(data[k] * (1.0 - a) + c[0]); data[k + 1] = int(data[k + 1] * (1.0 - a) + c[1]); data[k + 2] = int(data[k + 2] * (1.0 - a) + c[2])
	return _done(Image.create_from_data(r.size.x, r.size.y, false, Image.FORMAT_RGBA8, data))
