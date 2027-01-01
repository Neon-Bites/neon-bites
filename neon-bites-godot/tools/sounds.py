"""Makes the sounds, the menu music and the Neon Rush music of Neon Bites (original, nothing sampled). The shops' own songs: songs.py.
   python tools/sounds.py  ->  snd/*.ogg and *.wav (Godot)  +  ../neon-bites/js/sounds.js (the same sounds for the web version)"""
import numpy as np, subprocess, base64, json, os, sys
R = 44100; rng = np.random.default_rng(7); HERE = os.path.dirname(os.path.abspath(__file__)); OUT = HERE + '/../snd/'; TMP = sys.argv[1] if len(sys.argv) > 1 else '/tmp'
hz = lambda m: 440 * 2 ** ((m - 69) / 12)
T = lambda d: np.arange(int(d * R)) / R
def fade(x, a=.002, r=.01):
    x = x.copy(); n, m = max(1, int(a * R)), min(len(x), max(1, int(r * R))); x[:n] *= np.linspace(0, 1, n)[:len(x)]; x[-m:] *= np.linspace(1, 0, m); return x
def band(x, lo, hi):
    f = np.fft.rfft(x); q = np.fft.rfftfreq(len(x), 1 / R); f *= 1 / (1 + (lo / np.maximum(q, 1)) ** 4) / (1 + (q / hi) ** 4); return np.fft.irfft(f, len(x))
noise = lambda d, lo=20, hi=18000: band(rng.standard_normal(int(d * R)), lo, hi)
# ---------- instruments ----------
def marimba(m, d=.5): t = T(d); f = hz(m); return fade((np.sin(2*np.pi*f*t) * np.exp(-t*7) + .35*np.sin(2*np.pi*f*3.93*t) * np.exp(-t*22) + .12*np.sin(2*np.pi*f*9.2*t) * np.exp(-t*50)))
def pan(m, d=.7): t = T(d); f = hz(m); return fade((np.sin(2*np.pi*f*t + 1.1*np.exp(-t*9)*np.sin(2*np.pi*2*f*t)) + .4*np.sin(2*np.pi*2.004*f*t)) * np.exp(-t*4.5), .003)
def uke(m, d=.5):
    t = T(d); f = hz(m); return fade(sum(np.sin(2*np.pi*f*k*t + k) / k ** 1.3 * np.exp(-t * (4 + 2.2*k)) for k in range(1, 8)), .001)
def bass(m, d=.35): t = T(d); f = hz(m); return fade((np.sin(2*np.pi*f*t) + .45*np.sin(4*np.pi*f*t) + .15*np.sin(6*np.pi*f*t)) * np.exp(-t*3.2), .004, .03)
def lead(m, d=.2):
    t = T(d); f = hz(m); return fade(sum(np.sin(2*np.pi*f*q*k*t) / k for k in range(1, 9) for q in (.997, 1.003)) * .5 * np.exp(-t*6), .003, .03)
def pad(m, d): t = T(d); f = hz(m); return fade(sum(np.sin(2*np.pi*f*q*t + q*9) + .3*np.sin(4*np.pi*f*q*t) for q in (.996, 1, 1.004)) / 3, .12, .2)
def kick(): t = T(.22); return fade(np.sin(2*np.pi*(48*t + 9*(1-np.exp(-t*28)))) * np.exp(-t*13))
def clap(): x = noise(.18, 900, 5500); t = T(.18); return fade(x * (np.exp(-t*30) + .6*np.exp(-np.abs(t-.012)*250)))
def snare(): t = T(.16); return fade(noise(.16, 1200, 9000) * np.exp(-t*24) * .8 + np.sin(2*np.pi*190*t) * np.exp(-t*30) * .6)
def hat(d=.05): t = T(d); return fade(noise(d, 7000, 16000) * np.exp(-t*70))
def shaker(): t = T(.09); return fade(noise(.09, 4500, 12000) * np.sin(np.pi * t / .09) ** 2, .01)
def bongo(f=300): t = T(.18); return fade(np.sin(2*np.pi*(f*t + 3*(1-np.exp(-t*40)))) * np.exp(-t*22))
# ---------- a loop: notes that ring past the end come back in at the start, so it never clicks ----------
class Loop:
    def __init__(s, bpm, bars): s.b = 60 / bpm; s.n = int(round(bars * 4 * s.b * R)); s.x = np.zeros((2, s.n)); s.wet = np.zeros((2, s.n))
    def add(s, w, beat, vol=1., p=0., rev=.15):
        w = w * vol; i = (int(round(beat * s.b * R)) + np.arange(len(w))) % s.n
        for c, g in ((0, np.cos((p+1)*np.pi/4)), (1, np.sin((p+1)*np.pi/4))): np.add.at(s.x[c], i, w*g); np.add.at(s.wet[c], i, w*g*rev)
    def done(s, level=.16):
        t = T(1.3)
        for c in (0, 1):
            ir = np.zeros(s.n); ir[:len(t)] = band(rng.standard_normal(len(t)), 250, 6000) * np.exp(-t*5); ir /= np.sqrt((ir**2).sum()); s.x[c] += np.fft.irfft(np.fft.rfft(s.wet[c]) * np.fft.rfft(ir), s.n)
        x = s.x * level / np.sqrt((s.x ** 2).mean()); return np.tanh(x * 1.15) / 1.15
CH = {'C': [60,64,67], 'G': [59,62,67], 'Am': [57,60,64], 'F': [57,60,65], 'Em': [59,64,67], 'Dm': [57,62,65], 'Bb': [58,62,65], 'C7': [58,60,64], 'Gm': [58,62,67]}
RT = {'C': 36, 'G': 43, 'Am': 45, 'F': 41, 'Em': 40, 'Dm': 38, 'Bb': 46, 'C7': 36, 'Gm': 43}
def tune(L, bar, notes, ins, vol, p=.1, step=.5, rev=.25, swing=0.):
    for i, m in enumerate(notes):
        if m: L.add(ins(m), bar*4 + i*step + (swing if i % 2 else 0), vol, p, rev)

def beach():                                                   # menus: easy-going, ukulele and steel pan
    L = Loop(98, 16); prog = ['F','Dm','Bb','C7','F','Dm','Gm','C7'] * 2; sw = .08
    mel = [[72,0,69,72,0,77,0,76],[74,0,0,69,0,0,0,0],[70,0,74,77,0,74,0,70],[72,0,0,67,0,64,67,0],[69,0,72,77,0,81,0,79],[77,0,74,0,69,0,0,0],[70,0,67,70,74,0,72,70],[67,0,64,0,60,0,0,0],
           [81,0,77,81,0,84,0,81],[77,0,0,74,0,69,0,0],[74,0,77,82,0,81,77,74],[76,0,0,72,0,0,67,70],[69,72,77,0,76,0,74,72],[74,0,69,0,65,0,69,0],[70,0,74,0,72,0,67,0],[65,0,0,0,0,0,0,0]]
    for b, c in enumerate(prog):
        for q, v in ((0,1),(1,.7),(1.5,.55),(2.5,.7),(3,.85),(3.5,.5)):
            for k, m in enumerate(CH[c] + [CH[c][0]+12]): L.add(uke(m+12, .45), b*4 + q + (sw if q % 1 else 0) + k*.018, .2*v, -.35, .15)
        for q, m, v in ((0,RT[c],1),(1.5,RT[c],.6),(2,RT[c]+7,.8),(3,RT[c]+12 if RT[c] < 42 else RT[c],.6)): L.add(bass(m, .5), b*4+q, .62*v, 0, .02)
        for i in range(8): L.add(shaker(), b*4 + i*.5 + (sw if i % 2 else 0), .16 if i % 2 else .09, .5, .05)
        for q, f in ((1,330),(2.5,250),(3,330),(3.5,390)): L.add(bongo(f), b*4+q, .2, .3, .12)
        tune(L, b, mel[b], pan, .42, .12, rev=.35, swing=sw)
    return L.done()
def rush():                                                    # the neon half minute: fast and electric
    L = Loop(148, 16); prog = ['Am','F','C','G'] * 4
    mel = [[76,0,76,74,76,0,72,0],[77,0,76,0,72,0,69,0],[72,0,72,74,76,0,79,0],[74,0,71,0,74,76,74,71],[76,0,76,79,81,0,79,0],[77,0,81,0,79,77,76,0],[79,0,76,0,72,74,76,79],[74,0,79,0,83,0,0,0]] * 2
    for b, c in enumerate(prog):
        for q in range(4): L.add(kick(), b*4+q, .85, 0, .01); L.add(hat(.07), b*4+q+.5, .16, .3, .05)
        for q in (1, 3): L.add(snare(), b*4+q, .4, 0, .15)
        for i in range(8): L.add(bass(RT[c] + (12 if i % 2 else 0), .17), b*4+i*.5, .5, 0, .01)
        n = CH[c] + [CH[c][0]+12]
        for i in range(16): L.add(lead(n[[0,1,2,3,2,1,2,3][i % 8]]+12, .13), b*4+i*.25, .1, -.5 if i % 2 else .5, .25)
        tune(L, b, mel[b], lead if b >= 8 else marimba, .27 if b >= 8 else .62, 0, rev=.3)
        if b % 4 == 3:
            for i in range(4): L.add(snare(), b*4+3+i*.25, .14+.07*i, 0, .1)
    return L.done()
# ---------- effects ----------
def mix(*parts):
    n = max(int(o*R) + len(w) for o, w in parts); x = np.zeros(n)
    for o, w in parts: i = int(o*R); x[i:i+len(w)] += w
    return x
def bell(m, d=.7): t = T(d); f = hz(m); return fade(sum(a*np.sin(2*np.pi*f*k*t)*np.exp(-t*q) for k, a, q in ((1,1,5),(2.76,.5,8),(5.4,.25,14),(8.9,.12,22))))
def sweep(f0, f1, d, kind='sin'): t = T(d); ph = 2*np.pi*np.cumsum(f0*(f1/f0)**(t/d))/R; return np.sin(ph) if kind == 'sin' else sum(np.sin(ph*k)/k for k in range(1, 8))
def crackle(d, rate):
    x = np.zeros(int(d*R))
    for i in rng.integers(0, len(x)-400, int(d*rate)): x[i:i+300] += noise(300/R, 1500, 9000) * np.exp(-np.arange(300)/40) * rng.uniform(.3, 1)
    return x
env = lambda d, k: np.exp(-T(d)*k)
def fry():
    n = int(3*R); x = band(rng.standard_normal(n), 2500, 9000) * .25; x *= 1 + .25*np.sin(2*np.pi*np.arange(n)*2/n); c = crackle(3, 38); return x + c[:n]*.6
FX = {
 'tap': lambda: mix((0, bongo(520)[:3000]), (0, marimba(84, .08)*.5)), 'nope': lambda: mix((0, fade(sweep(220,150,.12,'saw')*env(.12,9)*.6)), (.11, fade(sweep(190,120,.16,'saw')*env(.16,9)*.6))),
 'sizzle': lambda: fade((noise(.9, 2500, 10000)*.7 + crackle(.9, 60))*env(.9, 3.6), .01, .1), 'flip': lambda: mix((0, fade(noise(.14, 700, 4000)*np.sin(np.pi*T(.14)/.14)**2*.7)), (.1, fade(noise(.35, 2500, 9000)*env(.35, 9)*.6)), (.1, bongo(210)*.8)),
 'ding': lambda: mix((0, bell(91)), (.09, bell(96)*.7)), 'place': lambda: mix((0, bongo(260)), (.005, bell(98, .16)*.25)), 'pour': lambda: fade(band(rng.standard_normal(int(.8*R)), 400, 2600) * (.5+.5*np.abs(np.sin(2*np.pi*13*T(.8)))) * .6 + sweep(420, 900, .8)*.18*(.6+.4*np.sin(2*np.pi*17*T(.8))), .05, .15),
 'squish': lambda: fade(sweep(520, 190, .13)*env(.13, 10) + noise(.13, 500, 2500)*env(.13, 20)*.4), 'trash': lambda: mix((0, bongo(130)), (0, noise(.2, 200, 1800)*env(.2, 18)*.9), (.16, fade(bell(62, .3)*.35))),
 'serve': lambda: mix(*[(i*.07, marimba(m, .4)) for i, m in enumerate((76, 79, 84))]), 'coin': lambda: mix((0, bell(95, .25)*.7), (.07, bell(100, .5))), 'cash': lambda: mix((0, noise(.05, 1500, 8000)*env(.05, 60)), (.06, noise(.09, 900, 5000)*env(.09, 40)*.7), (.13, bell(93, .8)), (.14, bell(97, .8)*.8), (.2, crackle(.35, 50)*.35)),
 'burn': lambda: mix((0, fade(noise(.7, 300, 2200)*env(.7, 5), .02)), (0, fade(sweep(200, 70, .5, 'saw')*env(.5, 5)*.5))), 'cold': lambda: mix((0, marimba(74)), (.12, marimba(70)), (.24, marimba(65)*.9)),
 'gull': lambda: mix(*[(o, fade(sweep(a, b, d, 'saw')*np.sin(np.pi*T(d)/d)*.6)) for o, a, b, d in ((0,1100,1750,.1),(.1,1750,900,.24),(.4,1050,1650,.08),(.48,1650,850,.26))]), 'angry': lambda: mix((0, fade(sweep(330, 210, .16, 'saw')*env(.16, 5)*.5)), (.17, fade(sweep(290, 130, .32, 'saw')*env(.32, 5)*.6))),
 'fever': lambda: mix((0, fade(noise(.5, 500, 7000)*(T(.5)/.5)**2*.5)), *[(.1+i*.06, pan(m, .5)) for i, m in enumerate((72,76,79,84,88))], (.42, bell(100)*.5)), 'win': lambda: mix(*[(o, pan(m, .8)) for o, m in ((0,72),(.12,76),(.24,79),(.36,84),(.36,76),(.36,79))]),
 'lose': lambda: mix(*[(o, marimba(m, .7)) for o, m in ((0,69),(.18,65),(.36,62),(.6,57))]), 'award': lambda: mix(*[(o, pan(m, .9)) for o, m in ((0,67),(.1,72),(.2,76),(.3,79),(.48,76),(.58,84),(.58,79),(.58,88))], (.58, bell(96, 1)*.5), (.6, crackle(.5, 60)*.2)),
 'door': lambda: mix((0, bell(88, .5)*.7), (.13, bell(84, .7)*.6)), 'star': lambda: mix((0, bell(91, .5)), (0, bongo(180)*.7), (.05, bell(98, .5)*.5)), 'tick': lambda: fade(marimba(96, .08) + noise(.08, 2000, 7000)*env(.08, 90)*.5),
 'critic': lambda: mix(*[(o, uke(m, .5)) for o, m in ((0,57),(.16,60),(.32,63),(.48,66))]), 'whoosh': lambda: mix((0, fade(noise(.8, 400, 6000)*np.sin(np.pi*T(.8)/.8)**3)), (.3, fade(sweep(200, 1400, .4, 'saw')*T(.4)/.4*.35, .01, .05)), (.68, kick())),
}
QUIET = {'tap': .5, 'tick': .45, 'door': .45, 'place': .7, 'fry': .5, 'pour': .7, 'squish': .7, 'nope': .6, 'gull': .7, 'angry': .7, 'sizzle': .8}
def save(name, x, roll=0, kbps='80k'):
    x = np.atleast_2d(x).astype(np.float64)
    for ext in ('ogg' if roll else 'wav', 'mp3'):         # Godot: long loops as ogg, short effects as wav (starts instantly)
        y = np.concatenate([x[:, -roll:], x, x[:, :roll]], 1) if roll and ext == 'mp3' else x         # mp3 adds a little silence: the web loops inside these margins
        raw = (np.clip(y.T, -1, 1) * 32700).astype('<i2').tobytes(); music = roll and len(x) == 2
        out = OUT + name + '.' + ext if ext != 'mp3' else f'{TMP}/{name}.mp3'
        codec = ['-c:a', 'libvorbis', '-q:a', ('2' if kbps == '64k' else '4') if music else '3'] if ext == 'ogg' else ['-c:a', 'pcm_s16le'] if ext == 'wav' else ['-c:a', 'libmp3lame', '-b:a', kbps if music else '56k']
        subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-f', 's16le', '-ar', str(R), '-ac', str(len(x)), '-i', '-', *codec, '-map_metadata', '-1', out], input=raw, check=True)
    return base64.b64encode(open(f'{TMP}/{name}.mp3', 'rb').read()).decode()
def main():
    os.makedirs(OUT, exist_ok=True); data, loops = {}, {}
    for k, f in FX.items(): x = f(); data[k] = save(k, fade(x / np.abs(x).max() * .8 * QUIET.get(k, 1), .001, .02))
    x = fry(); x = x / np.abs(x).max() * .5; data['fry'] = save('fry', x, R // 4); loops['fry'] = len(x) / R
    for f in (beach, rush): x = f(); n = f.__name__; data[n] = save(n, x, R // 4); loops[n] = x.shape[1] / R; print(n, round(loops[n], 1), 's  peak', round(np.abs(x).max(), 2), 'rms', round(np.sqrt((x**2).mean()), 3))
    with open(HERE + '/../../neon-bites/js/sounds.js', 'w') as o: o.write('/* Made by neon-bites-godot/tools/sounds.py: every sound and all music, as mp3. Loops have 0.25 s of margin on both sides. */\nconst SOUNDS = { loops: ' + json.dumps(loops) + ', data: ' + json.dumps(data) + ' };\n')
    print('sounds', len(data), 'web file KB', os.path.getsize(HERE + '/../../neon-bites/js/sounds.js') // 1024)
if __name__ == '__main__': main()
