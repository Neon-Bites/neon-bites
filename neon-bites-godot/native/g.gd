class_name G
extends RefCounted
## Small helpers the converted game code uses, so lists, text and "is it set?" behave as in the original.

static var tree: SceneTree
static var _re := {}

static func now(): return Time.get_ticks_usec() / 1000.0
static func t(x) -> bool:
	if x is Array or x is Dictionary: return true
	return not not x
static func n(x):
	if x is String: return x.length()
	return x.size() if x != null else 0
static func up(x) -> int: return ceili(x)
static func s(x) -> String:
	if x is String: return x
	if x is float:
		if x == floor(x) and absf(x) < 1e15: return str(int(x))
		return str(x)
	if x is Array: return join(x)
	return "null" if x == null else str(x)
static func num(x): return float(x)
static func eq(a, b) -> bool:
	if a == null or b == null: return a == null and b == null
	var ta := typeof(a); var tb := typeof(b)
	if ta == tb: return is_same(a, b) if ta == TYPE_DICTIONARY or ta == TYPE_ARRAY else a == b
	return a == b if ta in [TYPE_INT, TYPE_FLOAT] and tb in [TYPE_INT, TYPE_FLOAT] else false
static func type(x) -> String:
	if x is String: return "string"
	if x is float or x is int: return "number"
	return "undefined" if x == null else "boolean" if x is bool else "function" if x is Callable else "object"
static func hex(x) -> int: return x.hex_to_int()
static func i(o, k):
	if o is Array:
		if k == null: return null
		var j := int(k)
		return o[j] if j >= 0 and j < o.size() else null
	if o is String:
		var j := int(k)
		return o[j] if j >= 0 and j < o.length() else null
	return o.get(s(k)) if o != null else null
static func si(o, k, v):
	if o is Array:
		var j := int(k)
		while o.size() <= j: o.append(null)
		o[j] = v
	else: o[s(k)] = v
static func at(o, k):
	if k < 0: k += o.size()
	return o[int(k)] if k < o.size() else null
static func c(f, args: Array):
	if f == null: return null
	var k: int = f.get_argument_count()
	return f.callv(args.slice(0, k) if args.size() > k else args)
static func m(o, name: String, args: Array):
	return c(o.get(name), args) if o is Dictionary else o.callv(name, args)
static func later(f: Callable, ms: float): tree.create_timer(ms / 1000.0).timeout.connect(f)

static func map(a, f):
	var r := []
	for j in a.size(): r.append(f.call(a[j], j))
	return r
static func filter(a, f):
	var r := []
	for j in a.size():
		if t(f.call(a[j], j)): r.append(a[j])
	return r
static func forEach(a, f):
	for j in a.size(): f.call(a[j], j)
static func find(a, f):
	for j in a.size():
		if t(f.call(a[j], j)): return a[j]
	return null
static func findIndex(a, f):
	for j in a.size():
		if t(f.call(a[j], j)): return j
	return -1
static func some(a, f) -> bool:
	for j in a.size():
		if t(f.call(a[j], j)): return true
	return false
static func every(a, f) -> bool:
	for j in a.size():
		if not t(f.call(a[j], j)): return false
	return true
static func flatMap(a, f):
	var r := []
	for j in a.size():
		var v = f.call(a[j], j)
		if v is Array: r.append_array(v)
		else: r.append(v)
	return r
static func reduce(a, f, v):
	for x in a: v = f.call(v, x)
	return v
static func sort(a, f = null):      # in place and stable; lists here are short
	for j in range(1, a.size()):
		var x = a[j]; var k := j - 1
		while k >= 0 and (f.call(a[k], x) > 0.0 if f != null else s(a[k]) > s(x)):
			a[k + 1] = a[k]; k -= 1
		a[k + 1] = x
	return a
static func includes(a, x) -> bool: return a.contains(x) if a is String else indexOf(a, x) >= 0
static func has(a, x) -> bool: return indexOf(a, x) >= 0
static func indexOf(a, x):
	if a is String: return a.find(x)
	for j in a.size():
		if eq(a[j], x): return j
	return -1
static func slice(a, from = 0, to = null):
	if a is String:
		var L: int = a.length(); from = int(from); to = L if to == null else int(to)
		if from < 0: from += L
		if to < 0: to += L
		return a.substr(from, maxi(0, to - from))
	return a.slice(int(from), a.size() if to == null else int(to))
static func splice(a, at_, del, x = null):
	for j in int(del): a.remove_at(int(at_))
	if x != null: a.insert(int(at_), x)
static func concat(a, b): return a + b
static func join(a, by = ","):
	var r := PackedStringArray()
	for x in a: r.append(s(x))
	return by.join(r)
static func pop(a): return a.pop_back()
static func shift(a): return a.pop_front()
static func reverse(a): a.reverse(); return a
static func entries(a): return map(a, func(x, j): return [j, x])
static func toUpperCase(x): return x.to_upper()
static func toLowerCase(x): return x.to_lower()
static func startsWith(x, y): return x.begins_with(y)
static func split(x, y): return Array(x.split(y))
static func padStart(x, k, y): return x.lpad(int(k), y)
static func charCodeAt(x, k): return x.unicode_at(int(k))
static func toFixed(x, k): return ("%." + str(int(k)) + "f") % x
static func re(p: String, x) -> bool:
	if not _re.has(p): _re[p] = RegEx.create_from_string(p)
	return _re[p].search(x) != null
static func replace(x, p, y):
	if not _re.has(p): _re[p] = RegEx.create_from_string(p)
	return _re[p].sub(x, y)
static func o_keys(o): return o.keys()
static func o_values(o): return o.values()
static func o_entries(o):
	var r := []
	for k in o: r.append([k, o[k]])
	return r
static func o_fromEntries(a):
	var r := {}
	for e in a: r[s(e[0])] = e[1]
	return r
static func o_assign(o, d):
	for k in d:
		if o is Dictionary: o[k] = d[k]
		else: o.set(k, d[k])
	return o
static func merged(a: Array) -> Dictionary:
	var r := {}
	for d in a:
		if d is Dictionary: r.merge(d, true)
	return r
static func gen(k, f):
	var r := []
	for j in int(k): r.append(f.call(null, j))
	return r
static func filled(k, v): var r := []; r.resize(int(k)); r.fill(v); return r
static func min_of(a): return a.min()
static func max_of(a): return a.max()
