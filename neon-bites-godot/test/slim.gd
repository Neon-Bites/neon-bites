extends Canvas
var skip := ""
func fill(r = null): if not "f" in skip: super.fill(r)
func stroke(): if not "s" in skip: super.stroke()
func _text(s, x, y, c: Color, o: float): if not "t" in skip: super._text(s, x, y, c, o)
func drawImage(im, a, b, c = null, d = null, e = null, f = null, g = null, h = null): if not "i" in skip: super.drawImage(im, a, b, c, d, e, f, g, h)
func fillRect(x, y, w, h): if not "r" in skip: super.fillRect(x, y, w, h)
func _soft(p: PackedVector2Array, k: float): if not "o" in skip: super._soft(p, k)
func roundRect(x, y, w, h, r): if not "u" in skip: super.roundRect(x, y, w, h, r)
func measureText(s): return super.measureText(s) if not "m" in skip else {"width": 50.0}
