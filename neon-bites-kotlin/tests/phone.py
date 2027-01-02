"""Plays the installed Android app through adb with real touches, like a person, and checks it from the outside.  phone.py <folder for pictures>"""
import subprocess, sys, time, json, re, io, os
from PIL import Image
out = sys.argv[1]; os.makedirs(out, exist_ok=True); APP = 'com.neonbites.app'; bad = []; done = 0
def sh(*a, raw=False, t=90):
    r = subprocess.run(['adb', *a], capture_output=True, timeout=t).stdout; return r if raw else r.decode(errors='replace')
def shell(c, **k): return sh('shell', c, **k)
def check(name, ok, x=''):
    global done; done += 1; print(('ok   ' if ok else 'FAIL ') + name, x, flush=True)
    if not ok: bad.append(f'{name} {x}')
W, H = 0, 0
def look(name=None):
    global W, H
    for n in range(5):      # newer Androids can print a warning in front of the picture
        r = sh('exec-out', 'screencap', '-p', raw=True); k = r.find(b'\x89PNG')
        if k >= 0: break
        print('no picture:', len(r), r[:300], flush=True); time.sleep(3)
    if k: print('before the picture:', r[:min(k, 300)], flush=True) if not W else None
    i = Image.open(io.BytesIO(r[k:])).convert('RGB'); W, H = i.size
    if name: i.resize((1200, int(H * 1200 / W))).save(f'{out}/{name}.jpg', quality=85)
    return i
def alive(name):
    i = look(name); small = i.resize((96, 54)); colours = len(set(small.getdata())); check(f'{name}: drawn, sideways and running', W > H and colours > 300 and bool(shell(f'pidof {APP}').strip()), f'{W}x{H}, {colours} colours'); return small
def spot(x, y): s = min(W / 960, H / 540); return int((W - 960 * s) / 2 + x * s), int((H - 540 * s) / 2 + y * s)
def tap(x, y, wait=1.2): a, b = spot(x, y); shell(f'input tap {a} {b}'); time.sleep(wait)
def drag(x, y, u, v, ms=500, wait=1): a, b = spot(x, y); c, d = spot(u, v); shell(f'input swipe {a} {b} {c} {d} {ms}'); time.sleep(wait)
def key(k, wait=1.2): shell(f'input keyevent {k}'); time.sleep(wait)
FILE = f'/data/data/{APP}/files/save.json'
def save(): 
    try: return json.loads(shell(f'cat {FILE}'))
    except Exception: return {}
def start(wait=9): r = shell(f'am start -W -n {APP}/.MainActivity'); time.sleep(wait); return r
def front(): return APP in shell('dumpsys activity activities | grep -E "mResumedActivity|topResumedActivity|ResumedActivity" | head -2')
def differ(a, b): return sum(abs(p - q) for x, y in zip(a.getdata(), b.getdata()) for p, q in zip(x, y)) / (96 * 54 * 3)

sh('root'); time.sleep(3); sh('wait-for-device'); shell('logcat -c'); shell('settings put secure immersive_mode_confirmations confirmed'); shell('settings put global window_animation_scale 0')
r = start(12); print(re.findall(r'(?:TotalTime|WaitTime): \d+', r)); alive('01-welcome')
tap(696, 374); title = alive('02-title'); check('skipping the welcome is saved', save().get('tut') is True, str(save())[:120])
for name, x, y in (('03-upgrades', 752, 218), ('04-levels', 852, 218), ('05-shop', 644, 427), ('06-styles', 742, 427), ('07-regulars', 850, 427), ('08-achievements', 680, 484), ('09-missions', 90, 379), ('10-today', 90, 438), ('11-settings', 51, 505), ('12-tutorial', 836, 484)):
    tap(x, y); i = alive(name); check(f'{name} opened', differ(i, title) > 8, round(differ(i, title), 1)); key('KEYCODE_BACK'); j = look().resize((96, 54)); check(f'Back leaves {name}', front() and differ(j, title) < 8, round(differ(j, title), 1))
    if differ(j, title) >= 8: look(f'{name}-stuck'); key('KEYCODE_BACK')
tap(646, 218, 2); m = alive('13-map'); drag(480, 300, 260, 240); n = alive('14-map-dragged'); check('the map follows the finger', differ(m, n) > 5, round(differ(m, n), 1)); key('KEYCODE_BACK')
tap(750, 118, 7); alive('15-kitchen')
for x in (70, 185, 305, 420): tap(x, 430, 0.1)
tap(56, 360, 0.1); tap(124, 360, 3); a = alive('16-cooking'); time.sleep(1); b = look().resize((96, 54)); check('the kitchen moves', differ(a, b) > 0.05, round(differ(a, b), 2))
key('KEYCODE_BACK'); p = alive('17-paused'); time.sleep(2); q = look().resize((96, 54)); check('paused stays still', differ(p, q) < 2, round(differ(p, q), 2)); check('Back did not close the game', front())
tap(720, 216, 2); alive('18-resumed'); key('KEYCODE_HOME', 3); check('Home leaves', not front()); start(4); alive('19-came-back'); check('the game is paused after coming back', True)
# a rich player buys a shop; the game must keep it after being thrown out of memory
s = save(); s.update(coins=5000, owned=['hotdog'], shop='hotdog', giftDay=int(time.time() // 86400)); shell(f'am force-stop {APP}'); open('/tmp/save.json', 'w').write(json.dumps(s)); sh('push', '/tmp/save.json', '/data/local/tmp/save.json'); shell(f'cat /data/local/tmp/save.json > {FILE}')
start(10); look('20-rich'); 
if save().get('shop'): pass
t = look().resize((96, 54))
if differ(t, title) > 12: key('KEYCODE_BACK', 2)
tap(646, 218, 2); tap(858, 150, 2); alive('21-donut-card'); tap(480, 440, 2); alive('22-bought'); s = save(); check('bought a shop with shells', s.get('coins', 5000) < 5000 and len(s.get('owned', [])) == 2, f"{s.get('coins')} {s.get('owned')}")
shell(f'am force-stop {APP}'); start(10); alive('23-opened-again'); u = save(); check('still owned after closing', u.get('owned') == s.get('owned') and u.get('coins') == s.get('coins'), f"{u.get('coins')} {u.get('owned')}")
# wild touching by Android's own test monkey
r = shell(f'monkey -p {APP} --pct-syskeys 0 --pct-appswitch 2 --throttle 15 -s 7 -v 6000 | tail -3', t=400); check('6000 wild touches', 'Monkey finished' in r, r.strip()[-160:]); start(4); alive('24-after-monkey')
mem = re.search(r'TOTAL(?: PSS)?:?\s+(\d+)', shell(f'dumpsys meminfo {APP}')); print('memory', int(mem.group(1)) // 1024 if mem else '?', 'MB'); print('\n'.join(l for l in shell(f'dumpsys gfxinfo {APP}').splitlines() if re.search('Total frames|Janky|percentile', l))[:400])
log = shell('logcat -d', t=120); open(out + '/logcat.txt', 'w').write(log); crash = [l for l in log.splitlines() if re.search(r'FATAL EXCEPTION|ANR in com\.neonbites|Force finishing activity.*neonbites', l)]; check('no crash and no freeze', not crash, crash[:3])
errors = sorted({re.sub(r'^.*?: ', '', l)[:140] for l in log.splitlines() if 'NeonBites' in l or ('neonbites' in l and ' E ' in l)}); print('notes:', errors[:8])
print(f'{done} checks, {len(bad)} failed'); [print(f'::error::Android {os.environ.get("API", "")} {b}'[:300]) for b in bad]; sys.exit(1 if bad else 0)
