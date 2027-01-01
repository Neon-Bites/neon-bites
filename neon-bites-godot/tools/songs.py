"""One original song for every shop, in the style of its food (no samples, no existing tunes).
   python tools/songs.py <temp folder> [shop ...]  ->  snd/songs/<shop>.ogg (Godot)  +  ../neon-bites/js/songs/<shop>.js (web)"""
import sys, os, re, numpy as np, functools
from multiprocessing import Pool
import sounds as S
from sounds import R, T, hz, fade, noise, band, Loop
cache = functools.lru_cache(None)
NOTE = {'c':0,'d':2,'e':4,'f':5,'g':7,'a':9,'b':11}
midi = lambda n: 12*(int(n[-1])+1) + NOTE[n[0]] + n[1:-1].count('#') - n[1:-1].count('b')
KIND = {'':(0,4,7), 'm':(0,3,7), '7':(0,4,7,10), 'm7':(0,3,7,10), '6':(0,4,7,9), '5':(0,7,12)}
def chord(c): m = re.match(r'([A-G][#b]?)(.*)', c); r = NOTE[m[1][0].lower()] + m[1].count('#') - m[1].count('b'); return r % 12, KIND[m[2]]
def voice(c, lo): r, k = chord(c); return sorted(lo + (r + i - lo) % 12 for i in k)          # the chord, just above note lo
# ---------- plucked strings: one recipe, many instruments ----------
def pluck(m, d, dec, hi, pos=.2, n=22, bend=0., vib=0., buzz=0.):
    t = T(d); f = hz(m); ph = f*t
    if bend: ph = ph + f*(2**(bend/12)-1) * (1-np.exp(-t*30))/30
    if vib: ph = ph + f*vib*.006/(2*np.pi*5.5) * (1-np.cos(2*np.pi*5.5*t)) * np.minimum(1, t*3)
    x = np.zeros(len(t))
    for k in range(1, n+1):
        if f*k > 12000: break
        x += np.sin(2*np.pi*k*ph + k*.7) * np.sin(np.pi*k*pos) / k**hi * np.exp(-t*(dec + dec*.28*k)) * (1 + buzz*k*np.exp(-t*3))
    return fade(x + np.exp(-t*220) * np.sin(2*np.pi*1900*t)*.12, .001, .04)
guitar = cache(lambda m, d: pluck(m, max(.35, d), 2.6, .95)); nylon = cache(lambda m, d: pluck(m, max(.4, d), 2.4, 1.25, .3))
twang = cache(lambda m, d: pluck(m, max(.35, d*1.1), 2.2, .75, .12, vib=1.)); banjo = cache(lambda m, d: pluck(m, .4, 6, .55, .11))
koto = cache(lambda m, d: pluck(m, max(.8, d), 2.2, .8, .13, bend=.5)); shami = cache(lambda m, d: pluck(m, .45, 6, .5, .1, buzz=.12))
oud = cache(lambda m, d: pluck(m, max(.4, d), 3.4, 1.0, .25, vib=.6)); sitar = cache(lambda m, d: pluck(m, max(.8, d), 1.7, .75, .1, n=30, bend=-1., vib=1., buzz=.16))
zheng = cache(lambda m, d: pluck(m, max(.7, d), 2.4, .85, .15, vib=1.5))
@cache
def mando(m, d):                                             # long notes are played as a quick tremolo
    one = pluck(m, .4, 5, .7, .13); n = max(1, round(d/.085)) if d > .3 else 1; x = np.zeros(int((n*.085+.5)*R))
    r = np.random.default_rng(m)
    for i in range(n): j = int((i*.085 + (r.uniform(-.012, .012) if i else 0))*R); x[j:j+len(one)] += one * (1 if not i else .5 + .12*(i % 2))
    return x
# ---------- blown and bowed: hold as long as the note ----------
def held(m, d, amps, a=.03, rel=.07, vib=0., rate=5.3, det=(0,), air=0., scoop=0., bright=0.):
    t = T(d+rel); f = hz(m); e = np.minimum(1, t/a) * np.clip((d+rel-t)/rel, 0, 1); x = np.zeros(len(t))
    v = vib*.006*np.clip((t-.15)*4, 0, 1)*np.sin(2*np.pi*rate*t)
    for c in det:
        ph = np.cumsum(f * 2**(c/1200) * (1 + v) * 2**(-scoop/12*np.exp(-t*22))) / R
        for k, g in enumerate(amps, 1):
            if f*k < 13000 and g: x += g*np.sin(2*np.pi*k*ph + k*c) * (1 - bright*(1-np.minimum(1, t/a/2))*min(1, k/5))
    x /= len(det)
    if air: x += band(np.random.default_rng(m).standard_normal(len(t)), f*.9, f*3)*air
    return fade(x*e, .002, .01)
saw = lambda n, p=1.: [1/k**p for k in range(1, n+1)]
accordion = cache(lambda m, d: held(m, d, saw(14, .9), .025, .05, det=(-9, 0, 9))); concertina = cache(lambda m, d: held(m, d, [1,.3,.6,.2,.35,.1,.2,.05,.1], .02, .05, det=(-4, 4)))
trumpet = cache(lambda m, d: held(m, d*.92, [.7,1,.9,.75,.55,.4,.28,.18,.12,.08], .022, .05, vib=.8, scoop=.4, bright=.9))
sax = cache(lambda m, d: held(m, d, [1,.75,.5,.55,.3,.22,.14,.1], .03, .06, vib=1.1, scoop=.8, air=.02)); harmonica = cache(lambda m, d: held(m, d, [.8,1,.5,.6,.3,.35,.15,.1], .035, .05, vib=.8, det=(-5, 5), scoop=.9))
flute = cache(lambda m, d: held(m, d, [1,.35,.12,.05], .045, .08, vib=1.1, air=.05, scoop=.3)); whistle = cache(lambda m, d: held(m, d, [1,.18,.12,.03], .018, .04, vib=.5, air=.03))
shaku = cache(lambda m, d: held(m, d, [1,.12,.25,.04], .08, .15, vib=1.8, rate=4.6, air=.1, scoop=1.)); erhu = cache(lambda m, d: held(m, d, saw(10, 1.05), .05, .07, vib=1.7, rate=6, scoop=.7))
bau = cache(lambda m, d: held(m, d, [1,.5,.2,.1,.04], .012, .25, vib=2.2, rate=5, scoop=1.6) * np.exp(-T(d+.25)[:int((d+.25)*R)]*1.1)); strings = cache(lambda m, d: held(m, d, saw(9, 1.2), .07, .12, vib=.7, det=(-8, 0, 7)))
organ = cache(lambda m, d: held(m, d*.9, [.9,.8,.5,.55,0,.3,0,.25], .008, .03, det=(-3, 3)) * (1 + .16*np.sin(2*np.pi*6.4*T(d*.9+.03)[:int((d*.9+.03)*R)])))
# ---------- struck ----------
def struck(m, d, parts): t = T(d); f = hz(m); return fade(sum(a*np.sin(2*np.pi*f*k*t)*np.exp(-t*q) for k, a, q in parts if f*k < 14000), .001, .04)
box = cache(lambda m, d: struck(m, 1.2, ((1,1,3.4),(2,.25,6),(4.1,.4,9),(8.9,.12,20)))); vibes = cache(lambda m, d: struck(m, 1.1, ((1,1,2.6),(4,.3,7),(10,.06,25))) * (1 + .2*np.sin(2*np.pi*5*T(1.1))))
piano = cache(lambda m, d: struck(m, max(.35, min(.9, d*1.2)), [(k*(1+.0004*k*k), 1/k**1.15, 2.4+1.1*k) for k in range(1, 11)])); ubass = cache(lambda m, d: S.bass(m, max(.3, d)))
tuba = cache(lambda m, d: held(m, max(.16, d*.8), [1,.6,.3,.12,.05], .02, .05)); gbass = cache(lambda m, d: pluck(m, .55, 3, 1.2, .3))
# ---------- drums ----------
def skin(f, dec, bend=3., d=.35, slap=0.): t = T(d); return fade(np.sin(2*np.pi*(f*t + bend*(1-np.exp(-t*40))))*np.exp(-t*dec) + slap*noise(d, 1500, 8000)*np.exp(-t*60))
def tabla(f, d=.4): t = T(d); return fade(sum(a*np.sin(2*np.pi*f*k*t)*np.exp(-t*q) for k, a, q in ((1,1,9),(2,.6,12),(3,.35,18),(4.02,.2,25))) + noise(d, 2000, 7000)*np.exp(-t*160)*.3)
def tabla_low(d=.5): t = T(d); return fade(np.sin(2*np.pi*np.cumsum(82 + 26*np.minimum(1, t*7))/R)*np.exp(-t*7))
def wood(f): t = T(.1); return fade((np.sin(2*np.pi*f*t)+.5*np.sin(2*np.pi*f*2.4*t))*np.exp(-t*55))
def gong(d=1.8): t = T(d); return fade(sum(a*np.sin(2*np.pi*f*t*(1-.012*t))*np.exp(-t*q) for f, a, q in ((196,1,2),(311,.7,2.6),(427,.6,3),(590,.4,4),(811,.3,5))))
def ring(d=.12, k=30): t = T(d); return fade(noise(d, 6000, 15000)*np.exp(-t*k))
def castanet(): x = np.zeros(int(.12*R)); w = wood(1900)[:int(.06*R)]; x[:len(w)] += w; j = int(.022*R); x[j:j+len(w)] += w*.6; return x
def brush(): t = T(.2); return fade(noise(.2, 1500, 9000)*np.sin(np.pi*np.minimum(1, t/.2))**1.5)
DR = {'kick': (S.kick, .8, 0), 'snare': (S.snare, .34, .05), 'clap': (S.clap, .32, -.1), 'hat': (S.hat, .13, .4), 'shaker': (S.shaker, .2, .45), 'brush': (brush, .12, .2), 'tamb': (ring, .15, -.45), 'ride': (lambda: ring(.3, 11), .07, .4),
      'taiko': (lambda: skin(68, 8, 4, .5, .15), .8, 0), 'taiko2': (lambda: skin(150, 16, 3, .3, .3), .35, .35), 'rim': (lambda: wood(1150), .22, -.4), 'block': (lambda: wood(820), .24, .4), 'block2': (lambda: wood(1080), .2, .3), 'gong': (gong, .22, -.3), 'cast': (castanet, .28, .45),
      'dum': (lambda: skin(95, 10, 3, .4), .7, 0), 'tek': (lambda: skin(520, 32, 2, .15, .9), .28, .25), 'ka': (lambda: skin(640, 45, 1, .1, .7), .16, -.25), 'na': (lambda: tabla(330), .3, .25), 'tin': (lambda: tabla(248), .28, .2), 'ge': (tabla_low, .7, -.15), 'bongo': (lambda: S.bongo(310), .28, .3), 'click': (lambda: wood(2300), .13, 0)}
VOL = {'X': 1.25, 'x': 1., 'o': .6, '-': .35}
# ---------- the songs. Melody: one string a bar, evenly spaced; '-' holds the note, '.' is silence ----------
B4 = lambda s: [b.split() for b in s.split('|')]
SONGS = {
 # ballpark organ on the boardwalk
 'hotdog': dict(bpm=132, form='AABA', lead=[organ, organ, organ, piano], second={3: organ}, low=(48, organ), bass=(tuba, '0...7...'), comp=(organ, '..x...x.', 60, .22), drums={'kick': 'x...x...', 'snare': '..x...x.', 'clap': '......x.', 'tamb': 'o-x-o-x-'},
  A=('C C F C C A7 D7 G7', 'c5 e5 g5 . g5 . e5 .|c5 e5 g5 . e5 . c5 .|a5 . a5 g5 f5 . a5 .|g5 - - e5 c5 . . .|c5 e5 g5 . g5 . e5 .|a5 . g5 . e5 . c#5 .|d5 . f#5 . a5 . f#5 .|g5 - d5 . b4 . g4 .'),
  B=('F F C C D7 D7 G7 G7', 'f5 . a5 . c6 - a5 .|c6 . a5 . f5 - - .|e5 . g5 . c6 - g5 .|e5 . c5 . g4 - - .|f#5 . a5 . f#5 . d5 .|c5 . d5 . f#5 . a5 .|g5 g5 . g5 b5 . g5 .|d5 . b4 . g4 - . .')),
 # fifties doo-wop
 'donut': dict(bpm=108, swing=.16, form='AABA', lead=[sax, vibes, sax, sax], bass=(ubass, '0..07.4.'), comp=(piano, 'x-ox-ox-ox-o', 60, .2), pad=.1, drums={'kick': 'x...xo..', 'snare': '..x...x.', 'ride': 'x.xox.xo', 'click': '......x.'},
  A=('C Am F G C Am F G', 'e5 - - g5 e5 - c5 .|e5 - - c5 a4 - . .|a4 - c5 d5 f5 - d5 .|d5 - - b4 g4 - . .|g5 - - e5 g5 - a5 .|c6 - - a5 e5 - . .|f5 - a5 f5 d5 - f5 .|g5 - f5 . d5 - b4 .'),
  B=('F Fm C A7 D7 D7 G7 G7', 'a5 - - f5 c5 - f5 .|ab5 - - f5 c5 - . .|g5 - - e5 c5 - e5 .|c#5 - e5 . g5 - . .|f#5 - - d5 a4 - d5 .|f#5 - a5 . c6 - . .|b5 - - g5 d5 - g5 .|f5 - d5 . b4 - . .')),
 # the ice cream van: a music box waltz
 'icecream': dict(bpm=150, beats=3, form='AABAA', lead=[box, box, vibes, box, box], second={1: flute, 4: vibes}, bass=(ubass, '0.....'), comp=(box, '..x.x.', 67, .16), pad=.05, drums={'shaker': '..x.x.', 'tamb': 'x.....'},
  A=('G G C G Em Am D7 G', 'd5 . g5 . b5 .|d6 - b5 . g5 .|e5 . g5 . c6 .|b5 - - - d5 .|e5 . g5 . b5 .|c6 - a5 . e5 .|f#5 . a5 . c6 .|b5 - g5 - - .'),
  B=('C G D7 G C G A7 D7', 'e6 - c6 . g5 .|d6 - b5 . g5 .|c6 . a5 . f#5 .|b5 - - - g5 .|e5 g5 c6 g5 e6 .|d5 g5 b5 g5 d6 .|c#6 . a5 . e5 .|d5 . f#5 . a5 .')),
 # burgers: rock and roll guitar
 'beach': dict(bpm=152, swing=.07, form='AABA', lead=[twang, twang, sax, twang], bass=(ubass, '00779977'), comp=(guitar, 'x.xox.xo', 52, .15), drums={'kick': 'x..xx...', 'snare': '..x...x.', 'hat': 'xoxoxoxo', 'clap': '..x...xo'},
  A=('A A D A E D A E', 'a4 . c#5 . e5 . f#5 e5|a5 . f#5 e5 c#5 . a4 .|d5 . f#5 . a5 . b5 a5|a5 . e5 . c#5 - - .|b4 . e5 . g#5 . e5 .|a5 . f#5 . d5 . a4 .|c#5 e5 . a5 . e5 c#5 .|b4 . e5 . e5 . . .'),
  B=('D D A A D D E E', 'f#5 - . a5 f#5 . d5 .|f#5 a5 . f#5 d5 . . .|e5 - . a5 e5 . c#5 .|e5 c#5 . a4 . . . .|a5 - . f#5 a5 . d6 .|a5 f#5 . d5 . . . .|b5 . g#5 . e5 . g#5 .|b5 . b5 . e5 . . .')),
 # pizza: a southern Italian tarantella
 'pizza': dict(bpm=184, beats=3, form='AABBAA', lead=[mando, mando, accordion, mando, mando, mando], second={1: accordion, 5: accordion}, third={3: 'mando', 1: ''}, scale='a b c d e f g', bass=(gbass, '0..7..'), comp=(guitar, '.xx.xx', 57, .15), drums={'tamb': 'x-ox-o', 'kick': 'x.....', 'clap': '...x..'},
  A=('Am Am E7 E7 E7 E7 Am Am', 'a4 c5 e5 a5 . e5|c5 e5 c5 a4 . .|b4 d5 e5 g#5 . e5|d5 e5 d5 b4 . .|e5 g#5 b5 d6 . b5|g#5 b5 g#5 e5 . .|a5 g#5 a5 c6 . a5|a5 - e5 a4 . .'),
  B=('C C G7 G7 Dm Am E7 Am', 'g5 - e5 c5 . e5|g5 a5 g5 e5 . .|g5 - d5 b4 . d5|f5 g5 f5 d5 . .|f5 - a5 d6 - a5|e5 - a5 c6 - a5|b5 a5 g#5 b5 - g#5|a5 - - a5 . .')),
 # tacos: mariachi trumpets in pairs
 'taco': dict(bpm=138, form='AABA', lead=[trumpet, nylon, trumpet, trumpet], second={1: strings}, third={0: 1, 2: 1, 3: 1}, scale='d e f# g a b c#', bass=(gbass, '0.7.0.7.'), comp=(guitar, '.x.x.x.x', 57, .2), drums={'shaker': 'xoxoxoxo', 'kick': 'o...o...', 'bongo': '...x..xo', 'clap': '..o...o.'},
  A=('D D A7 A7 A7 A7 D D', 'f#5 . f#5 g5 a5 . f#5 .|d5 . f#5 . a5 - - .|g5 . g5 f#5 e5 . c#5 .|a4 . c#5 . e5 - - .|g5 . g5 a5 g5 . e5 .|c#5 . e5 . g5 - - .|f#5 a5 . f#5 d5 . f#5 .|d5 - - . d5 . . .'),
  B=('G D A7 D G D A7 D', 'b5 - - a5 g5 . d5 .|a5 - - f#5 d5 . . .|e5 . g5 . c#6 . g5 .|f#5 - a5 - - . . .|b5 - - d6 b5 . g5 .|a5 - - d6 a5 . f#5 .|g5 e5 c#5 e5 g5 a5 b5 c#6|d6 . a5 . d5 . . .')),
 # ramen: a Japanese summer festival with shamisen, flute and big drums
 'ramen': dict(bpm=126, form='AABA', lead=[shami, whistle, whistle, shami], second={3: whistle}, bass=(gbass, '0..0.0..'), comp=(koto, 'x.....x.', 62, .12), drums={'taiko': ['x..x..x.', 'x..x.xx.'], 'taiko2': ['..o.x..o', '..o.x.xx'], 'rim': 'x.x.x.xo', 'tamb': '..x...x.'},
  A=('D5 Dm C5 Dm F C5 Am Dm', 'd5 . d5 f5 a5 . a5 .|a5 . a5 g5 a5 - - .|g5 . g5 a5 g5 f5 c5 .|f5 . d5 c5 d5 - - .|a5 . a5 c6 a5 g5 f5 .|g5 . g5 a5 g5 . c5 .|a4 . c5 c5 a5 . c5 .|f5 . d5 c5 d5 - - .'),
  B=('Bb C5 Dm Dm Bb C5 Dm Dm', 'd6 - - c6 d6 . f5 .|g5 - - a5 c6 . g5 .|a5 . f5 . d5 . f5 .|a5 - - - . . . .|d6 - - c6 d6 . f6 .|c6 - - a5 g5 . c5 .|d5 f5 g5 a5 c6 a5 g5 f5|d5 - - . d5 . d5 .')),
 # waffles: a cosy morning swing
 'waffle': dict(bpm=122, swing=.16, form='AABA', lead=[vibes, piano, sax, vibes], second={3: piano}, bass=(ubass, '0.4.7.9.'), comp=(piano, '...x..x.', 57, .16), drums={'brush': 'x.X.x.X.', 'ride': 'x.xox.xo', 'kick': 'o...o...', 'click': '..o...o.'},
  A=('F6 D7 Gm7 C7 F6 D7 Gm7 C7', 'c5 . a5 . f5 g5 . c5|f#5 . a5 . c6 - . .|bb5 . g5 . d5 . f5 .|e5 . g5 . c6 - . .|a5 . c6 . a5 g5 . f5|f#5 . d5 . a5 - . .|g5 a5 bb5 . d6 . bb5 .|g5 . e5 . c5 . . .'),
  B=('Bb Bbm F6 D7 Gm7 C7 F6 F6', 'd6 - . bb5 f5 . bb5 .|db6 - . bb5 f5 . . .|c6 - . a5 f5 . a5 .|c6 . a5 . f#5 . d5 .|g5 . bb5 . d6 . f6 .|e6 . c6 . bb5 . g5 .|a5 . f5 . c5 . d5 .|f5 - - . . . . .')),
 # crepes: a Paris accordion waltz
 'crepe': dict(bpm=165, beats=3, form='AABBA', lead=[accordion, accordion, accordion, strings, accordion], second={1: box, 3: accordion}, bass=(gbass, '0.....'), comp=(guitar, '..x.x.', 57, .2), pad=.06, drums={'brush': 'x.o.o.', 'click': '..o.o.'},
  A=('Am Am Dm Dm E7 E7 Am E7', 'e5 - - - a5 .|c6 - b5 - a5 .|a5 - - - f5 .|d5 - - - . .|e5 . g#5 . b5 .|d6 - c6 - b5 .|c6 b5 a5 . e5 .|g#5 - b5 - e5 .'),
  B=('C G7 C A7 Dm Am E7 Am', 'g5 - e5 - g5 .|f5 - d5 - b4 .|e5 - g5 - c6 .|c#6 - - - a5 .|d6 - a5 - f5 .|c6 - a5 - e5 .|b5 a5 g#5 . d6 .|a5 - - - . .')),
 # kebabs: oud and hand drum from the bazaar
 'kebab': dict(bpm=114, form='AABA', lead=[oud, flute, strings, oud], second={3: strings, 1: oud}, bass=(gbass, '0..00...'), comp=(oud, '..o...o.', 50, .12), drums={'dum': 'x...x...', 'tek': '.x.x..x.', 'ka': 'o.o.ooo-', 'tamb': '..o...x.'},
  A=('D D Cm D D Gm Cm D', 'd5 . f#5 g5 a5 . g5 f#5|a5 bb5 a5 g5 f#5 . . .|g5 . g5 f#5 eb5 . c5 .|d5 - - . d5 . . .|a5 . a5 bb5 a5 . bb5 a5|bb5 . a5 g5 g5 . d5 .|g5 f#5 eb5 . g5 . eb5 .|d5 - - . . . . .'),
  B=('Gm Gm D D Cm Cm D D', 'd6 - - c6 bb5 . g5 .|bb5 a5 g5 . d5 . . .|a5 - - g5 f#5 . d5 .|f#5 g5 a5 . a5 . . .|c6 - - bb5 g5 . eb5 .|g5 f#5 eb5 . c5 . . .|d5 eb5 f#5 g5 a5 g5 f#5 eb5|d5 - - . d5 . . .')),
 # dumplings: Chinese zither, fiddle and woodblocks
 'dumpling': dict(bpm=118, form='AABA', lead=[zheng, erhu, erhu, zheng], second={3: whistle}, bass=(gbass, '0...7...'), comp=(zheng, 'x.xox.xo', 62, .1), roll=1, drums={'block': 'x..x..x.', 'block2': '..o.o..o', 'taiko2': 'x...o...', 'gong': ['x.......', '........', '........', '........'], 'tamb': '....x...'},
  A=('G Em C G G Em D G', 'd5 . g5 a5 b5 . g5 .|e5 . g5 . b5 a5 g5 .|e5 . g5 . e5 d5 e5 .|d5 - - e5 d5 . . .|b5 . d6 b5 g5 . b5 .|g5 a5 b5 . e5 . g5 .|a5 . a5 b5 a5 . d5 .|g5 - - . g5 . . .'),
  B=('C G Em D C G D G', 'e6 - - d6 e6 . g5 .|d6 - - b5 g5 . . .|b5 . e6 . b5 a5 g5 .|a5 - - - . . . .|g5 a5 g5 e5 g5 . e6 .|d6 b5 g5 a5 b5 . g5 .|a5 b5 d6 b5 a5 . d5 .|g5 - - . . . . .')),
 # fish and chips: a harbour jig
 'fishchips': dict(bpm=172, beats=3, form='AABBAA', lead=[whistle, concertina, whistle, concertina, whistle, whistle], second={3: whistle, 5: concertina}, bass=(gbass, '0..7..'), comp=(concertina, 'x.xx.x', 57, .1), drums={'taiko2': 'x-ox-o', 'kick': 'x..o..', 'clap': '...x..', 'tamb': '..x..x'},
  A=('D D G A D G A D', 'd5 f#5 a5 d6 . a5|f#5 a5 f#5 d5 . .|g5 b5 d6 b5 . g5|a5 . e5 c#5 . e5|d5 f#5 a5 d6 . f#5|d6 e6 d6 b5 . g5|a5 g5 e5 c#5 e5 g5|f#5 . d5 d5 . .'),
  B=('Bm A G D Bm A G A', 'd6 . b5 f#5 . b5|c#6 . a5 e5 . a5|b5 . g5 d5 g5 b5|a5 - f#5 d5 . .|f#6 . d6 b5 . d6|e6 . c#6 a5 . c#6|d6 b5 g5 b5 a5 g5|a5 . a5 a5 . .')),
 # sushi: calm koto and bamboo flute
 'sushi': dict(bpm=94, form='AABA', lead=[koto, koto, shaku, koto], second={3: shaku}, bass=(gbass, '0.......'), comp=(koto, '..x...x.', 57, .12), pad=.09, drums={'rim': '..x...o.', 'taiko': 'o.......', 'shaker': 'o-o-o-o-', 'block2': ['........', '.....x.x']},
  A=('Am Am F E5 Am F E5 Am', 'e5 . a5 . a5 c6 b5 .|a5 . e5 . a4 - - .|a5 . c6 . f5 - a5 .|b5 - - - e5 . . .|c6 b5 a5 . e5 . a5 .|f5 . a5 . c6 - a5 .|e5 f5 e5 . b4 . e5 .|a4 - - - . . . .'),
  B=('F F Am Am F E5 Am Am', 'c6 - - - a5 - f5 -|a5 - c6 - a5 - - -|c6 - - b5 a5 - e5 -|a5 - - - . . . .|f6 - - - c6 - a5 -|e6 - - - b5 - e5 -|c6 - - b5 a5 - - b5|a5 - - - - - . .')),
 # pho: gentle Vietnamese strings
 'pho': dict(bpm=92, form='AABA', lead=[zheng, bau, bau, zheng], second={3: flute}, bass=(gbass, '0.....0.'), comp=(nylon, 'x.x.x.x.', 57, .13), roll=1, pad=.09, drums={'block2': '..x...x.', 'bongo': 'o..o..o.', 'shaker': 'o-o-o-o-', 'taiko2': 'o.......'},
  A=('F F Bb C5 Dm Bb C5 F', 'c5 - f5 - a5 g5 f5 .|a5 - c6 - - - . .|d6 - - c6 d6 . f5 .|g5 - - - c5 . . .|f5 - a5 g5 f5 - d5 .|d5 - f5 - d6 c6 . .|g5 a5 g5 . c5 - g5 .|f5 - - - . . . .'),
  B=('Dm Am Bb F Dm Am C5 F', 'd6 - - - a5 - f5 -|c6 - - - a5 - . .|f5 - - g5 f5 - d5 -|c5 - f5 - a5 - - .|f6 - - - d6 - a5 -|c6 - - d6 c6 - . .|g5 - c6 - g5 - - -|f5 - - - - - . .')),
 # curry: sitar over a drone, with tabla
 'curry': dict(bpm=112, form='AABA', lead=[sitar, sitar, flute, sitar], second={3: flute, 1: strings}, bass=(ubass, '0.....0.'), comp=(sitar, 'x.o.x.o.', 48, .07), drone=(48, 55, 60), drums={'ge': 'x..x..x.', 'na': '.x..x..x', 'tin': '..o..o..', 'tamb': '..x...x.', 'clap': '......o.'},
  A=('C7 C7 Bb C7 C7 F Bb C7', 'c5 . e5 f5 g5 . e5 .|g5 a5 bb5 a5 g5 - . .|f5 . d5 . bb4 . d5 .|e5 d5 c5 . c5 - . .|g5 . c6 bb5 g5 . e5 .|a5 . f5 g5 a5 . c6 .|bb5 a5 f5 . d5 . f5 .|e5 d5 c5 - - - . .'),
  B=('C C F F Bb Bb C7 C7', 'c6 - - d6 e6 . c6 .|e6 d6 c6 . g5 - . .|c6 . a5 . f5 . a5 .|c6 - - a5 f5 . . .|d6 - - c6 bb5 . f5 .|bb5 a5 f5 . d5 . . .|c5 e5 g5 bb5 c6 bb5 g5 e5|c5 - - . . . . .')),
 # barbecue: banjo and harmonica on the porch
 'bbq': dict(bpm=126, swing=.05, form='AABA', lead=[banjo, harmonica, harmonica, banjo], second={3: harmonica}, bass=(ubass, '0...7...'), comp=(banjo, 'xoxoxoxoxoxoxoxo', 55, .16), roll=2, drums={'kick': 'x...x...', 'snare': '..o...o.', 'clap': '..x...x.', 'shaker': 'xoxoxoxo'},
  A=('G G C G G Em D G', 'g4 b4 d5 . g5 d5 b4 .|d5 . g5 . b5 - g5 .|g5 . e5 . c5 . e5 .|d5 - b4 . g4 - . .|g4 b4 d5 . g5 d5 b4 .|e5 . g5 . b5 - g5 .|a5 . f#5 . d5 . a4 .|g4 - b4 . g4 - . .'),
  B=('C G D G C G D D', 'g5 - - e5 c5 . e5 .|d5 - - b4 g4 . . .|f#5 . a5 . f#5 . d5 .|b5 - g5 . d5 . . .|e6 - - c6 g5 . e5 .|d6 - - b5 g5 . d5 .|a5 g5 f#5 . d5 . f#5 .|a5 - - . d5 . . .')),
 # paella: a Spanish guitar rumba with castanets and hand claps
 'paella': dict(bpm=116, form='AABA', lead=[nylon, nylon, trumpet, nylon], second={1: strings}, third={3: 1}, scale='a b c d e f g', bass=(gbass, '0..7..0.'), comp=(guitar, 'x.oxo.xo', 52, .2), drums={'cast': ['x.....x.', 'x.x.xxxx'], 'clap': '..x...x.', 'dum': 'x..o....', 'tek': '....o..o', 'click': '.o.o.o.o'},
  A=('Am G F E7 Am G F E7', 'a4 c5 e5 . a5 - e5 .|d5 . b4 . g4 . b4 .|c5 f5 a5 . f5 - c5 .|e5 . g#5 . b5 - - .|c6 b5 a5 . e5 . a5 .|b5 a5 g5 . d5 . g5 .|a5 g5 f5 . c5 . f5 .|e5 f5 e5 . e5 . . .'),
  B=('Dm Dm Am Am E7 E7 Am E7', 'f5 - - a5 d6 . a5 .|f5 e5 d5 . a4 . . .|e5 - - a5 c6 . a5 .|e5 . c5 . a4 . . .|g#5 . b5 . d6 . b5 .|g#5 a5 g#5 . e5 . . .|a5 b5 c6 . a5 . e5 .|g#5 . b5 . e5 . . .')),
}
def notes(bar):                                               # [(step, length in steps, note)]
    out = []
    for i, k in enumerate(bar):
        if k == '-' and out and out[-1][0] + out[-1][1] == i: out[-1][1] += 1
        elif k not in '-.': out.append([i, 1, midi(k)])
    return out
def make(name):
    s = SONGS[name]; beats = s.get('beats', 4); bars = 8*len(s['form']); sw = s.get('swing', 0); b1 = 60/s['bpm']
    back, lead = Loop(s['bpm'], bars*beats/4), Loop(s['bpm'], bars*beats/4); clash = 0; total = 0
    dr = {k: (f(), v, p) for k, (f, v, p) in DR.items() if k in s['drums']}
    for n in range(bars):
        sec, i = divmod(n, 8); ch, mel = s[s['form'][sec]]; c = ch.split()[i]; bar = B4(mel)[i]; at = n*beats; root, kind = chord(c); tones = [(root+k) % 12 for k in kind]
        assert len(bar) == beats*2, (name, n, len(bar))
        when = lambda j, L: at + j*beats/L + (sw if L == 2*beats and j % 2 else 0)
        for j, l, m in notes(bar):
            d = l*.5*b1; strong = j % 2 == 0 if beats == 4 else j in (0, 3) if s['bpm'] > 170 else j % 2 == 0; total += strong; clash += strong and m % 12 not in tones
            lead.add(s['lead'][sec](m, d), when(j, len(bar)), 1/np.abs(s['lead'][sec](72, .25)).max(), .06, .28)
            if s.get('second', {}).get(sec): f = s['second'][sec]; lead.add(f(m, d), when(j, len(bar)), .45/np.abs(f(72, .25)).max(), -.35, .35)
            if s.get('third', {}).get(sec):                   # a second player, a third lower in the scale
                sc = sorted(midi(x+'4') % 12 for x in s['scale'].split()); below = [x for x in range(m-1, m-7, -1) if x % 12 in sc]
                if below[1:]: lead.add(s['lead'][sec](below[1], d), when(j, len(bar)), .6/np.abs(s['lead'][sec](72, .25)).max(), .4, .28)
        f, pat = s['bass']; third = kind[1] if len(kind) > 2 and kind[1] in (3, 4) else 7
        for j, k in enumerate(pat):
            if k != '.': m = 36 + (root + 8) % 12 - 4 + {'0': 0, '4': third, '7': 7, '9': 9}[k]; back.add(f(m, .4), when(j, len(pat)), .55/np.abs(f(40, .4)).max(), 0, .03)
        f, pat, lo, vol = s['comp']; v = voice(c, lo); g = vol/np.abs(f(64, .3)).max(); hits = 0
        for j, k in enumerate(pat):
            if k in VOL:
                if s.get('roll'): m = (v + [v[0]+12])[[0, 2, 1, 3, 2, 1, 3, 1][hits % 8] % (len(v)+1)]; hits += 1; back.add(f(m, .3), when(j, len(pat)), g*VOL[k]*1.6, -.4, .2)
                else:
                    for q, m in enumerate(v): back.add(f(m, .16 if beats == 4 else .14), when(j, len(pat)) + q*.012/b1*(1 if f in (guitar, nylon, oud, koto, box) else .1), g*VOL[k], -.35, .15)
        if s.get('low') and i % 4 == 3: back.add(s['low'][1](s['low'][0] + root, beats*b1*.45), at + beats/2, .1, -.2, .2)
        if s.get('pad'):
            for m in voice(c, 55): back.add(strings(m, beats*b1), at, s['pad'], .2 if m % 2 else -.2, .4)
        if s.get('drone'):
            for j, m in enumerate(s['drone'] + (s['drone'][0]+12,)): back.add(koto(m, 1.), at + j, .07, .5, .4)
        for k, pat in s['drums'].items():
            pat = pat[n % len(pat)] if isinstance(pat, list) else pat; w, vol, p = dr[k]
            for j, q in enumerate(pat):
                if q in VOL: back.add(w, when(j, len(pat)), vol*VOL[q]*(.0 if n == 0 and k == 'clap' else 1), p, .1)
        if i == 7 and sec % 2:                                # a little drum fill between the halves
            k = next(x for x in ('taiko2', 'tek', 'na', 'bongo', 'snare', 'tamb', 'rim', 'click') if x in dr); w, vol, p = dr[k]
            for q in range(4): back.add(w, at + beats - 1 + q*.25, vol*(.5+.18*q), p, .15)
    # the tune always sits just above the band, whatever the instruments
    r = lambda L: np.sqrt(np.mean([band(c, 350, 5000)**2 for c in L.x]))        # measured where ears are sharpest
    lead.x *= r(back)/r(lead)*1.5
    full = lambda x: np.sqrt((x**2).mean()); deep = np.array([band(c, 1, 200) for c in back.x]); high = back.x - deep          # bass and drums: firm, but phones can't play them, so never the main thing
    back.x = high + deep*min(1.5, .62*full(high + lead.x)/full(deep));
    lead.wet *= np.sqrt((lead.x**2).mean())/max(1e-9, np.sqrt((lead.wet**2).mean()))*.28; back.x += lead.x; back.wet = back.wet + lead.wet
    x = back.done(); S.OUT = S.HERE + '/../snd/songs/'; data = S.save(name, x, R//4, '64k'); secs = x.shape[1]/R
    open(f'{S.HERE}/../../neon-bites/js/songs/{name}.js', 'w').write(f"/* The song of this shop, made by neon-bites-godot/tools/songs.py */\nSfx.addSong('{name}', {secs!r}, '{data}');\n")
    f = np.abs(np.fft.rfft(x.mean(0)))**2; q = np.fft.rfftfreq(x.shape[1], 1/R); part = lambda a, b: round(f[(q >= a) & (q < b)].sum()/f.sum(), 2)
    return f'{name:10} {secs:5.1f}s peak {np.abs(x).max():.2f} rms {np.sqrt((x**2).mean()):.3f}  low {part(0,200)} mid {part(200,2000)} high {part(2000,20000)}  off-chord {clash}/{total}'
if __name__ == '__main__':
    os.makedirs(S.HERE + '/../snd/songs', exist_ok=True); os.makedirs(S.HERE + '/../../neon-bites/js/songs', exist_ok=True)
    with Pool(max(1, (os.cpu_count() or 2) - 1)) as p:
        for line in p.imap(make, sys.argv[2:] or list(SONGS)): print(line, flush=True)
