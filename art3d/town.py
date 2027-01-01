"""World map as a seaside town.
python town.py ground <worker> <workers> [spp] [res]   -> out/town/g_<col>_<row>.png tiles
python town.py shops  <worker> <workers> [spp]         -> out/town/b_<shop>.png buildings
Map space: MW x MH game px, 40 px per Blender unit, camera 40 degrees, streets run diagonally."""
import sys,json,os,time
from lib import *; import lib, foods as F
from world3d import palm
MW,MH,K=2200,1400,40.0; SN=math.sin(ELEV); TX,TY=4,4; D=math.pi/4
w2=lambda px,py: ((px-MW/2)/K,-(py-MH/2)/(K*SN))          # map px -> ground point
cell=lambda i,j: (330+240*i,300+154*j)
SHOPS=dict(hotdog=(2,0),donut=(4,0),pizza=(6,0),beach=(5,1),taco=(1,1),ramen=(0,2),sushi=(2,2),crepe=(6,2),waffle=(5,3),kebab=(3,3),dumpling=(0,4),pho=(4,4),curry=(6,4),fishchips=(7,5),bbq=(3,5),paella=(2,6),icecream=(4,6))
EXTRA={(0,0):'ferris',(3,1):'fountain',(7,1):'parking',(4,2):'parking',(1,3):'pond',(7,3):'court',(2,4):'parking',(1,5):'flats',(5,5):'pond',(0,6):'market',(6,6):'flats'}
_ICO={}
def ball(rd,m,sq=(1,1,1),wob=0,ws=2,seed=0,sub=4,**k):            # same as lib.ball, without the slow Blender operator
    if sub not in _ICO:
        import bmesh; b=bmesh.new(); bmesh.ops.create_icosphere(b,subdivisions=sub,radius=1); _ICO[sub]=([tuple(v.co) for v in b.verts],[tuple(v.index for v in f.verts) for f in b.faces]); b.free()
    V,Fc=_ICO[sub]; out=[]
    for v in V: w=1+(wob*nz(v,ws,seed) if wob else 0); out.append(tuple(v[q]*rd*sq[q]*w for q in range(3)))
    return mesh(out,Fc,m,**k)
lib.ball=ball; import world3d; world3d.ball=ball; F.ball=ball
G=lambda c,c2=None,r=.6,scale=4,**k: mat(c,c2,r,scale,**k)
def slab(w,d,r,z0,z1,m,loc=(0,0,0),rz=0,bev=.05,smooth=False):
    P=[]
    for cx,cy,a0 in((w/2-r,d/2-r,0),(-w/2+r,d/2-r,1),(-w/2+r,-d/2+r,2),(w/2-r,-d/2+r,3)):
        for q in range(9): a=(a0+q/8)*math.pi/2; P.append((cx+r*math.cos(a),cy+r*math.sin(a)))
    return prism(P,z0,z1,m,bev,loc=loc,rot=(0,0,rz))
def prism(P,z0,z1,m,bev=.05,**k):
    n=len(P); V=[(x,y,z0) for x,y in P]+[(x,y,z1) for x,y in P]
    o=mesh(V,[tuple(range(n,2*n)),tuple(reversed(range(n)))]+[(i,(i+1)%n,(i+1)%n+n,i+n) for i in range(n)],m,smooth=False,**k)
    if bev: b=o.modifiers.new('b','BEVEL'); b.width=bev; b.segments=2; b.limit_method='ANGLE'
    return o
class Stamp:                                              # build something once, then place light-weight copies of it
    def __init__(s,fn):
        b=set(bpy.data.objects); fn(); bpy.context.view_layer.update(); dg=bpy.context.evaluated_depsgraph_get(); s.o=[]; s.m=[]
        old=[o for o in set(bpy.data.objects)-b]
        for o in old:
            if o.type=='EMPTY': continue
            me=bpy.data.meshes.new_from_object(o.evaluated_get(dg),depsgraph=dg); s.o.append(bpy.data.objects.new('i',me)); s.m.append(o.matrix_world.copy())   # finished mesh without modifiers = every copy shares it
        for o in old: bpy.data.objects.remove(o,do_unlink=True)
    def at(s,x,y,z=0,rz=0,k=1):
        T=Matrix.Translation((x,y,z))@Matrix.Rotation(rz,4,'Z')@Matrix.Scale(k,4)
        for o,m in zip(s.o,s.m): c=o.copy(); S().collection.objects.link(c); c.matrix_world=T@m
def sun():
    world(.95,'#ffffff','#dfeeff'); l=bpy.data.lights.new('s','SUN'); l.energy=3.1; l.angle=.03; l.color=(1,.95,.84); o=bpy.data.objects.new('s',l); S().collection.objects.link(o); o.rotation_euler=(math.radians(44),0,math.radians(-58))   # sun high on the left
# ---------------- small things ----------------
def car(c):
    b=G(c,None,.2,coat=1); gl=G('#2c4a66',None,.1,coat=1)
    slab(1.5,.74,.2,.14,.46,b,bev=.09); slab(.86,.62,.16,.44,.76,gl,loc=(-.06,0,0),bev=.06); slab(.74,.56,.14,.74,.82,b,loc=(-.06,0,0),bev=.04)
    [cyl(.15,.1,G('#26262c'),.03,18,loc=(x,y,.15),rot=(math.pi/2,0,0)) for x in(-.46,.46) for y in(-.33,.43)]
    [ball(.07,G('#fff6c8',None,.3,emit=.4),loc=(.74,y,.34),sub=2) for y in(-.22,.22)]; [ball(.06,G('#e0281c',None,.3),loc=(-.74,y,.34),sub=2) for y in(-.22,.22)]
def tree(c='#5cb832',c2='#3c9420'):
    tube([(0,0,0),(0,0,.8)],.09,G('#8a5a34')); [ball(r,G(c,c2,.6,3),wob=.18,ws=3,loc=(x,y,z),sub=3) for r,x,y,z in((.55,0,0,1.15),(.4,.32,-.1,.95),(.42,-.3,.05,.98),(.36,.05,-.05,1.55))]
def bush(): [ball(r,G('#66c23a','#3f9a22',.6,3),wob=.2,ws=4,loc=(x,y,r*.6),sub=3) for r,x,y in((.26,0,0),(.2,.24,.03),(.2,-.22,-.02))]
def flowers(seed=1):
    r=random.Random(seed); bush()
    [ball(.055,G(r.choice(['#ff5a8a','#ffd21f','#ffffff','#ff7a2a'])),loc=((r.random()-.5)*.6,-.12-r.random()*.1,.18+r.random()*.16),sub=2) for _ in range(9)]
def lamp(): tube([(0,0,0),(0,0,1.7)],.04,G('#3a4a5c',None,.3)); cyl(.1,.08,G('#3a4a5c',None,.3),loc=(0,0,0)); ball(.15,G('#fff4c4',None,.3,emit=.5),loc=(0,0,1.8),sub=3)
def bench(): w=G('#c07a3c'); box((.8,.26,.06),w,.02,loc=(0,0,.24)); box((.8,.05,.26),w,.02,loc=(0,.14,.42)); [box((.06,.24,.24),G('#4a5464'),.01,loc=(x,0,.12)) for x in(-.3,.3)]
def person(c,h,sk): cyl(.13,.34,G(c),.05,18,loc=(0,0,.16)); [tube([(x,0,0),(x,0,.2)],.05,G('#34507a')) for x in(-.06,.06)]; ball(.15,G(sk),loc=(0,0,.62),sub=3); ball(.155,G(h),sq=(1,1,.8),loc=(0,.03,.67),sub=3)
def parasol(c):
    tube([(0,0,0),(0,0,1.15)],.03,G('#f4f0e8'))
    for k in range(8): grid(lambda u,v:(.72*v*math.cos((k+u)*math.tau/8),.72*v*math.sin((k+u)*math.tau/8),1.2-.34*v**1.7),6,6,G(c if k%2 else '#ffffff',None,.5))
# ---------------- shops ----------------
ST=dict(  # wall, trim/roof, awning, style
 hotdog=('#ffe9b8','#e8402a','#e8402a','flat'),donut=('#ffd0e4','#ff5fa8','#ff5fa8','round'),pizza=('#fff0d8','#d8382a','#2f9a45','gable'),beach=('#fff3dc','#ff8a1a','#ff8a1a','flat'),
 taco=('#ffd76a','#2fa860','#e0402c','step'),ramen=('#fbe4cc','#c4281e','#c4281e','pagoda'),sushi=('#f4f6f8','#2f7fb8','#2f7fb8','pagoda'),crepe=('#fff2e4','#ff7a4e','#ff7a4e','mansard'),
 waffle=('#ffe8c0','#d08a2a','#7a4a22','gable'),kebab=('#ffe2b4','#b8542a','#2fa8a0','dome'),dumpling=('#ffe9d8','#d83a30','#e8a820','pagoda'),pho=('#eef8dc','#3fa050','#3fa050','pagoda'),
 curry=('#ffd890','#e87a18','#8a3ab0','dome'),fishchips=('#e2f3ff','#2a72c8','#2a72c8','mansard'),bbq=('#d89a68','#7a3222','#c8321e','gable'),paella=('#ffe8a8','#e8a010','#d8342a','step'),icecream=('#ddf6ff','#38b8e8','#ff7ab4','round'))
def face(w,h,aw,trim,door,seed):
    """windows, door and striped awning on a wall that looks towards -y (wall surface at y=0)"""
    gl=G('#8fd8f4','#5cb4e0',.12,2,coat=1); fr=G('#ffffff',None,.4)
    xs=[(-w*.27,.8,door!=0),(w*.27,.8,True)] if w>2.4 else [(0,.9,True)]
    for n,(x,ww,win) in enumerate(xs):
        if not win or (door and n==0):
            box((.82,.08,1.32),fr,.03,loc=(x,-.02,.66)); box((.64,.08,1.16),G('#a85a2a','#8a4420',.4),.03,loc=(x,-.06,.6)); box((.4,.06,.5),gl,.03,loc=(x,-.1,.84)); ball(.045,G('#ffd040',None,.2,metal=.4),loc=(x+.22,-.13,.5),sub=2); box((.9,.34,.1),G('#d8d0c0'),.03,loc=(x,-.18,.05))
        else:
            box((ww+.18,.08,1.0),fr,.03,loc=(x,-.02,.82)); box((ww,.08,.82),gl,.02,loc=(x,-.05,.82)); box((.05,.05,.82),fr,.01,loc=(x,-.1,.82)); box((ww+.26,.2,.12),G('#b86a34'),.03,loc=(x,-.1,.3))
            r=random.Random(seed+n); [ball(.075,G(r.choice(['#ff5a8a','#ffd21f','#ff7a2a','#66c23a','#66c23a'])),loc=(x-ww/2+.05+q*.13,-.13,.41),sub=2) for q in range(int(ww/.13)+1)]
    n=10; W=w*.98
    for k in range(n):
        o=grid(lambda u,v:(-W/2+(k+u)*W/n,-.02-.5*v,1.66-.27*v-.05*v*v-(.07*math.sin(u*math.pi) if v>.95 else 0)),7,7,G('#ffffff' if k%2 else aw,None,.45)); o.modifiers.new('s','SOLIDIFY').thickness=.03
def building(id,side):
    wc,tc,ac,st=ST[id]; W,H=3.15,2.3; wall=G(wc,None,.5); tr=G(tc,None,.3,coat=.7); r=.32; sd=len(id)*7
    if st=='round': r=.95
    slab(W+.24,W+.24,r+.1,0,.16,G('#cfc6b6'),bev=.04); slab(W,W,r,.1,H,wall,bev=.06); slab(W+.06,W+.06,r,.12,.34,tr,bev=.03)
    fw=W-2*r+.35
    for rz,d in((0,1),(side*math.pi/2,0)):          # the front and the one side wall you can see
        join_under(lambda:face(fw,H,ac,tc,d,sd),(math.sin(rz)*(W/2+.02),-math.cos(rz)*(W/2+.02),.1),(0,0,rz))
    top=H
    if st in('flat','round'):
        slab(W+.3,W+.3,r+.12,H-.12,H+.14,tr,bev=.07); slab(W+.02,W+.02,r,H+.1,H+.3,G('#ffffff',None,.4),bev=.05); slab(W-.4,W-.4,r*.8,H+.2,H+.34,G(lib._blend(wc,tc,.35)),bev=.03); top=H+.34
    if st=='step':
        slab(W+.2,W+.2,r,H-.1,H+.1,tr,bev=.05); [slab(a,.26,.08,H,H+b,wall,loc=(sx*(W/2-.12) if s else 0,0 if s else -(W/2-.12),0),rz=math.pi/2 if s else 0,bev=.04) for a,b in((W,.22),(W*.62,.44),(W*.3,.64)) for s,sx in((0,1),(1,side))]; [slab(.42,.42,.1,H,H+.42,wall,loc=(a*(W/2-.12),b*(W/2-.12),0),bev=.05) for a,b in((-1,-1),(1,-1),(side,1))]; slab(W-.1,W-.1,.2,H,H+.13,tr); top=H+.16
    if st=='mansard':
        for q in range(5): t=q/5; slab(W+.34-t*.95,W+.34-t*.95,r,H-.06+q*.16,H+.12+q*.16,tr if q%2 else G(lib._blend(tc,'#ffffff',.18),None,.3,coat=.6),bev=.05)
        slab(W-.5,W-.5,.2,H+.72,H+.84,G('#ffffff'),bev=.04); top=H+.84
    if st=='pagoda':
        def roof(sz,z,hh):
            def fn(u,v):
                a=u*4; s=int(a)%4; f=a-int(a); q=1-v; x=(f*2-1); e=sz/2*(q*.72+.28)+.22*q**3; lift=.26*q**2*abs(x)**3; p=(x*e,-e); c,ss=[(1,0),(0,1),(-1,0),(0,-1)][s]; return (p[0]*c-p[1]*ss,p[0]*ss+p[1]*c,z+hh*v**1.3+lift)
            o=grid(fn,64,14,tr,closeu=True); o.modifiers.new('s','SOLIDIFY').thickness=.09
            for s in range(4):
                a=s*math.pi/2; P=[]
                for q in range(10): v=q/9; qq=1-v; e=sz/2*(qq*.72+.28)+.22*qq**3; x,y=e,-e; P.append((x*math.cos(a)-y*math.sin(a),x*math.sin(a)+y*math.cos(a),z+hh*v**1.3+.26*qq**2+.04))
                tube(P,.055,G('#ffc83a',None,.25,coat=.6)); ball(.1,G('#ffc83a',None,.25,coat=.6),loc=P[0],sub=2)
        roof(W+.75,H-.1,.75); slab(1.75,1.75,.12,H+.3,H+.95,wall,bev=.04); top=H+.95; slab(1.9,1.9,.15,H+.9,H+1.02,G('#ffc83a',None,.25,coat=.6),bev=.04); top=H+1.02
        [ (ball(.17,G('#ff3a2a',None,.4,emit=.25),sq=(1,1,1.15),loc=(sx*1.62,-1.98,1.62),sub=3), cyl(.08,.06,G('#ffc83a'),.01,14,loc=(sx*1.62,-1.98,1.79))) for sx in(-1,1)]
    if st=='gable':
        for sg in(-1,1):
            for row in range(5):
                for k in range(8): t=row/5; box((.46,.4,.07),G(lib._blend(tc,'#ffffff',.14*((k+row)%2)),None,.35,coat=.6),.03,loc=((-3.5+k)*.45,sg*(1.72-t*1.45),H+.02+t*.72),rot=(-sg*.47,0,0))
        [mesh([(sx*(W/2),-W/2,H-.05),(sx*(W/2),W/2,H-.05),(sx*(W/2),.2,H+.7),(sx*(W/2),-.2,H+.7)],[(0,1,2,3)],wall,smooth=False) for sx in(-1,1)]
        slab(1.7,1.0,.12,H+.55,H+.92,G('#ffffff'),bev=.04); box((.42,.42,1.0),G('#b8543a','#9a4030',.5),.04,loc=(1.0,.8,H+.75)); top=H+.92
    if st=='dome':
        slab(W+.26,W+.26,r+.1,H-.1,H+.12,tr,bev=.06); g=G('#ffc83a',None,.25,coat=.6)
        lathe([(1.36,0),(1.4,.25),(1.12,.62),(.62,.8),(0,.84)],tr,seg=48,loc=(0,0,H+.1)); torus(1.36,.07,g,loc=(0,0,H+.14))
        for sx in(-1,1):
            for sy in(-1,1): cyl(.2,.42,wall,.03,20,loc=(sx*1.34,sy*1.34,H+.08)); lathe([(.24,0),(.27,.14),(.1,.36),(0,.52)],g,seg=24,loc=(sx*1.34,sy*1.34,H+.48))
        top=H+.92
    return top
def shop(id,x=0,y=0,rz=None,out=False):
    i,j=SHOPS[id]; rz=(D if (i+j//2)%2 else -D) if rz is None else rz; t=[0]
    def b(): t[0]=building(id,-1 if rz>0 else 1)
    join_under(b,(0,0,.2),(0,0,rz)); T={'burger':7,'donut':6,'icecream':5,'hotdog':3,'crepe':5}
    tops=dict(beach='cheese lettuce tomato',hotdog='ketchup mustard',donut='pinkglaze sprinkles',pizza='pepperoni mushroom olive',taco='salsa guac',ramen='egg nori pork',sushi='salmon avocado',crepe='strawberry chocsauce',waffle='berries cream',kebab='onion tomato',dumpling='soy scallion',pho='basil lime beef',curry='naan coriander',fishchips='lemon peas',bbq='bbqsauce pickle',paella='shrimp mussel lemon',icecream='cherry sprinkles')[id].split()
    s={'taco':1.9,'icecream':1.35,'beach':1.45,'donut':1.6,'pizza':1.55,'hotdog':1.75}.get(id,1.45)
    cyl(.62,.2,G('#ffffff',None,.3),.05,36,loc=(0,0,t[0]+.16)); zf=t[0]+.36
    join_under(lambda:(F.burger if id=='beach' else getattr(F,id))(set(tops),1),(0,-.1,zf+.45),(.42 if id not in('icecream','beach') else .12,0,0),s)
def shops(w,n,spp,only=None):
    for id in (only or list(SHOPS))[w::n]:
        t=time.time(); reset(spp); sun(); area((-3,-6,9),4,160); shop(id); camera(280*1.25,310*1.25,225/310,2/1.25); 
        render(f'out/town/b_{id}.png',dict(line=2.4,inner=.45)); print('OK',id,round(time.time()-t,1),flush=True)
# ---------------- ground ----------------
def smoothpoly(P,sub=10,closed=False):
    out=[]; n=len(P)
    for i in range(n if closed else n-1):
        a,b,c,d=(P[(i-1)%n],P[i],P[(i+1)%n],P[(i+2)%n]) if closed else (P[max(0,i-1)],P[i],P[i+1],P[min(n-1,i+2)])
        for q in range(sub): t=q/sub; out.append(tuple(.5*(2*b[k]+(c[k]-a[k])*t+(2*a[k]-5*b[k]+4*c[k]-d[k])*t*t+(3*b[k]-a[k]-3*c[k]+d[k])*t**3) for k in(0,1)))
    return out+([] if closed else [P[-1]])
def offset(P,d):
    out=[]
    for i,p in enumerate(P): a=P[max(0,i-1)]; b=P[min(len(P)-1,i+1)]; tx,ty=b[0]-a[0],b[1]-a[1]; l=math.hypot(tx,ty) or 1; out.append((p[0]-ty/l*d,p[1]+tx/l*d))
    return out
COAST=[(300,1700),(215,1480),(165,1300),(150,1130),(110,980),(100,840),(125,700),(90,560),(80,420),(130,270),(280,160),(500,128),(760,150),(980,118),(1200,150),(1450,128),(1680,140),(1900,205),(2060,330),(2200,400),(2500,440)]
def ground():
    sun(); q=random.Random(4); C=smoothpoly([w2(*p) for p in COAST],8); L=offset(C,0); far=[(60,-60),(-30,-60)]
    sea=mat('#25b4e4','#1496d2',.16,.22,bump=.35,bscale=1.2); lib.S(); mesh([(-60,-60,-1),(60,-60,-1),(60,60,-1),(-60,60,-1)],[(0,1,2,3)],sea,smooth=False)
    def band(d0,d1,z0,z1,m,nm=0):                       # strip that follows the coast (d>0 = out to sea)
        A=offset(C,d0); B=offset(C,d1); n=len(C); wig=[.45*nz((k*.35,nm,0),1) for k in range(n)]
        B=[(b[0]+(b[0]-a[0])/max(.01,abs(d1-d0))*w,b[1]+(b[1]-a[1])/max(.01,abs(d1-d0))*w) for a,b,w in zip(A,B,wig)]
        mesh([(x,y,z0) for x,y in A]+[(x,y,z1) for x,y in B],[(k,k+1,k+1+n,k+n) for k in range(n-1)],m)
    band(-.5,5.6,-.96,-.985,G('#4fd0ee',None,.2),3); band(-.5,3.9,-.9,-.965,G('#8fe8f2',None,.2),5); band(-.5,3.0,-.85,-.95,G('#ffffff',None,.5),9); band(-.5,2.75,-.1,-.945,mat('#fbe3ac','#f0cf8c',.6,.8),9)
    prism(C+far,-1.2,-.02,G('#f2ead8'),.06); prism(offset(C,-.75)+far,-.1,.05,G('#e4a878','#d8986a',.6,1.2),.03); prism(offset(C,-1.05)+far,-.1,.09,mat('#8a94a6','#7e889a',.6,.5),.02)
    for k in range(0,len(C)-1,2):                           # white promenade railing
        a,b=[offset(C,-.22)[m] for m in(k,min(k+2,len(C)-1))]; tube([(*a,.55),(*b,.55)],.035,G('#ffffff')); tube([(*a,.32),(*b,.32)],.025,G('#ffffff')); tube([(*a,0),(*a,.62)],.045,G('#ffffff'))
    # road markings: streets lie half way between the plots
    P=6*math.sqrt(2); c0=w2(*cell(0,0)); rot=lambda u,v:(c0[0]+(u-v)*math.cos(D),c0[1]+(u+v)*math.sin(D)); wm=G('#f6f8fb')
    inside=lambda x,y:_in(x,y,LANDP)
    LANDP=offset(C,-1.4)+far
    for k in range(-9,9):
        for ax in(0,1):
            m=(k+.5)*P; t=-80
            while t<80:
                t+=1.1; near=((t/P)%1); x,y=rot(m,t) if ax==0 else rot(t,m)
                if abs(near-.5)<.17 or not inside(x,y): continue
                mesh([(-.32,-.05,.1),(.32,-.05,.1),(.32,.05,.1),(-.32,.05,.1)],[(0,1,2,3)],wm,smooth=False,loc=(x,y,0),rot=(0,0,D+(math.pi/2 if ax==0 else 0)))
    zeb=0
    for a in range(-8,9):
        for b in range(-8,9):
            zeb+=1
            if zeb%3: continue
            m,t=(a+.5)*P,(b+.5)*P-1.85
            for s in range(6):
                x,y=rot(m-1.0+s*.4,t)
                if inside(x,y): mesh([(-.11,-.42,.101),(.11,-.42,.101),(.11,.42,.101),(-.11,.42,.101)],[(0,1,2,3)],wm,smooth=False,loc=(x,y,0),rot=(0,0,D))
    # stamps
    pal=[Stamp(lambda s=s:palm(0,0,2.3+.25*s,.3-.3*s,s+3,.44)) for s in range(3)]; trees=[Stamp(tree),Stamp(lambda:tree('#8cc83a','#64a428'))]; bu=Stamp(bush); fl=[Stamp(lambda s=s:flowers(s)) for s in(1,2)]; la=Stamp(lamp); be=Stamp(bench)
    cars=[Stamp(lambda c=c:car(c)) for c in('#e8362a','#ffb81e','#2f86e0','#ffffff','#ff7a2a','#4cc06a')]; ppl=[Stamp(lambda a=a:person(*a)) for a in(('#ff5a8a','#5a2f18','#f4c8a0'),('#2f9ae0','#2a1a14','#b87a4c'),('#ffd040','#e0a040','#f8d4b0'),('#5cc05a','#1c1414','#8a5434'))]
    par=[Stamp(lambda c=c:parasol(c)) for c in('#e8402e','#1f8ad8','#ffb61e','#2fa65a')]
    kerb,walk,lawn=G('#fbf8f0'),mat('#ecd9b8','#e2cba4',.6,1.4),mat('#84d044','#64b830',.6,.9)
    def lot(x,y,shop):
        slab(5.95,5.95,.9,0,.2,kerb,loc=(x,y,0),rz=D,bev=.05); slab(5.6,5.6,.78,.1,.215,walk,loc=(x,y,0),rz=D,bev=.01); slab(5.0,5.0,.6,.1,.27,lawn,loc=(x,y,0),rz=D,bev=.04)
        if shop: slab(4.1,4.1,.4,.1,.29,walk,loc=(x,y-.55,0),rz=D,bev=.02)
    cells=[(i,j) for j in range(-1,9) for i in range(-1,10) if (i+j)%2==0]
    for i,j in cells:
        px,py=cell(i,j); x,y=w2(px,py); id=next((s for s,c in SHOPS.items() if c==(i,j)),None); kind=EXTRA.get((i,j)); r=random.Random(i*31+j*7)
        if not id and not kind:
            if not all(inside(x+a,y+b) for a,b in((-4.3,0),(4.3,0),(0,4.3),(0,-4.3))): continue
            kind='park'
        lot(x,y,id)
        if id:
            for sx in(-1,1): r.choice(pal).at(x+sx*3.0,y+.55,.25,r.random()*6,.95+.15*r.random()); bu.at(x+sx*2.55,y-.45,.25,r.random()*6,1.1)
            r.choice(pal).at(x+r.choice([-1,1])*1.35,y+2.5,.25,r.random()*6,1.05); r.choice(trees).at(x-.2,y+2.9,.25,0,.8); [fl[k%2].at(x+(k-1.5)*.95,y-3.05+.95*abs(k-1.5)*1.0,.25,0,.85) for k in range(4) if r.random()<.75]
            o=slab(3.3,3.3,.3,.2,2.85,G('#ffffff'),loc=(x,y,0),rz=D); o.visible_camera=False; b=ball(1.25,G('#ffffff'),loc=(x,y,4.1),sub=3); b.visible_camera=False; o.visible_diffuse=b.visible_diffuse=False      # invisible, only for the shadow
            ppl[r.randrange(4)].at(x+r.choice([-1,1])*(1.6+r.random()*.5),y-2.35,.28,0,1.15)
        elif kind=='parking':
            slab(5.0,5.0,.5,.1,.3,mat('#98a2b2','#8c96a6',.6,.6),loc=(x,y,0),rz=D,bev=.03); R2=lambda u,v:(x+(u-v)*math.cos(D),y+(u+v)*math.sin(D))
            for row in(-1,1):
                for k in range(5):
                    a=R2(-2.1+k*1.05,row*1.45); box((.07,1.7,.01),wm,0,loc=(*a,.305),rot=(0,0,D))
                    if k<4 and r.random()<.78: r.choice(cars).at(*R2(-1.575+k*1.05,row*1.45),.3,D+math.pi/2*row,.98)
            [r.choice(trees).at(x+sx*3.75,y,.25,0,.62) for sx in(-1,1)]; bu.at(x,y+3.65,.25)
        elif kind=='fountain':
            cyl(2.35,.1,walk,.03,60,loc=(x,y,.24)); st=G('#f4f1ea',None,.35); wa=G('#58d4f6',None,.08,coat=1)
            lathe([(1.75,0),(1.8,.42),(1.62,.46),(1.56,.2),(0,.2)],st,seg=60,sub=1,loc=(x,y,.3)); cyl(1.6,.32,wa,.01,50,loc=(x,y,.3)); lathe([(.3,0),(.2,.7),(.95,1.0),(1.0,1.1),(.9,1.12),(0,1.05)],st,seg=48,sub=2,loc=(x,y,.4)); cyl(.88,.05,wa,.01,40,loc=(x,y,1.48)); lathe([(.12,0),(.1,.5),(.48,.66),(.5,.74),(0,.72)],st,seg=36,sub=2,loc=(x,y,1.5)); ball(.17,G('#ffffff',None,.2),loc=(x,y,2.45),sub=3)
            fo=G('#e4fbff',None,.15,coat=1)
            for k in range(14): a=k*math.tau/14; tube([(x+math.cos(a)*d,y+math.sin(a)*d,h) for d,h in((.5,2.2),(.72,2.2),(.86,1.55))] if k%2 else [(x+math.cos(a)*d,y+math.sin(a)*d,h) for d,h in((.98,1.5),(1.25,1.45),(1.4,.66))],.045,fo); ball(.1,fo,sq=(1.4,1.4,.5),loc=(x+1.4*math.cos(a),y+1.4*math.sin(a),.65),sub=2)
            [be.at(x+sx*2.6,y+sy*1.0,.3,0,1) for sx,sy in((-1,1),(1,1))]; [r.choice(pal).at(x+sx*3.3,y,.25,r.random()*6,.85) for sx in(-1,1)]; [fl[k%2].at(x+sx*(1.3+.55*k),y-2.75+.55*k,.25) for k in range(3) for sx in(-1,1)]; r.choice(pal).at(x,y+3.2,.25,1); [ppl[k].at(x+(-1.3+k*.95),y-2.05-.2*(k%2),.32,0,1.15) for k in range(3)]
        elif kind in('pond','park'):
            if kind=='pond':
                B=smoothpoly([(x+a,y+b) for a,b in((-1.9,0),(-1,.95),(.4,.8),(1.7,1.1),(2.1,.1),(1.0,-.8),(-.4,-1.2),(-1.5,-.9))],8,True); prism([(x+(a-x)*1.12,y+(b-y)*1.14) for a,b in B],.2,.31,G('#f4e2b4'),.03); prism(B,.2,.325,G('#4ccaf0','#36b4e4',.08,.6,coat=1),0); [ball(.13,G('#5cb832'),sq=(1.3,1,.2),loc=(x+a,y+b,.34),sub=2) for a,b in((-1.1,.1),(-.7,-.35),(1.2,.4))]; ball(.12,G('#ffffff'),sq=(1.5,1,.8),loc=(x+.4,y,.4),sub=3); ball(.075,G('#ffffff'),loc=(x+.55,y,.53),sub=2)
            for a,b in((-2.7,.4),(2.8,.3),(0,2.7),(-1.3,2.0),(1.5,1.9),(-1.6,-1.7),(1.8,-1.5)): r.choice(trees+pal[:1]).at(x+a,y+b,.25,r.random()*6,.85+.2*r.random())
            be.at(x+.2,y-2.0,.27); fl[0].at(x-.8,y-2.6,.25); fl[1].at(x+.9,y-2.5,.25); ppl[r.randrange(4)].at(x-.4,y-2.2,.27,0,1.15)
        elif kind=='court':
            slab(4.5,3.4,.15,.1,.31,G('#e8743a'),loc=(x,y,0),rz=D,bev=.02); slab(4.1,3.0,.05,.1,.315,G('#3f8ed8'),loc=(x,y,0),rz=D,bev=0); R2=lambda u,v:(x+(u-v)*math.cos(D),y+(u+v)*math.sin(D))
            box((.06,3.0,.01),wm,0,loc=(x,y,.32),rot=(0,0,D)); torus(.5,.03,wm,sq=.2,loc=(x,y,.32))
            for s in(-1,1):
                a=R2(s*2.0,0); torus(.8,.03,wm,sq=.2,loc=(*R2(s*1.75,0),.32)); tube([(*a,.3),(*a,1.5)],.05,G('#3a4a5c')); box((.06,.8,.55),G('#ffffff'),.02,loc=(*a,1.65),rot=(0,0,D)); torus(.16,.025,G('#ff6a1a'),loc=(*R2(s*1.78,0),1.48),nu=24,nv=8)
            ball(.13,G('#ff8a2a'),loc=(x+.4,y-.2,.45),sub=3); [ppl[k].at(x-.9+k*.9,y+(k%2)*.6-.2,.32,0,1.15) for k in range(3)]; [r.choice(trees).at(x+sx*3.2,y+.2,.25,0,.8) for sx in(-1,1)]
        elif kind=='ferris':
            zc=3.3; wh=G('#ffffff',None,.3)
            for yy in(-.35,.35): torus(2.35,.075,G('#ff5a7a',None,.3),loc=(x,y+yy,zc),rot=(math.pi/2,0,0),nv=10); torus(1.3,.05,wh,loc=(x,y+yy,zc),rot=(math.pi/2,0,0),nv=8); [tube([(x,y+yy,zc),(x+2.35*math.cos(a),y+yy,zc+2.35*math.sin(a))],.035,wh) for a in[k*math.tau/12 for k in range(12)]]; [tube([(x,y+yy*1.5,zc),(x+sx*1.6,y+yy*2.2,.25)],.1,G('#4a90e0',None,.3)) for sx in(-1,1)]
            ball(.3,G('#ffd040',None,.25),loc=(x,y-.5,zc),sub=3)
            for k in range(12): a=k*math.tau/12; c=['#e8362a','#ffb81e','#2f86e0','#4cc06a'][k%4]; gx,gz=x+2.35*math.cos(a),zc+2.35*math.sin(a)-.28; lathe([(0,-.2),(.22,-.16),(.28,.02),(.26,.06)],G(c,None,.3),seg=20,loc=(gx,y,gz)); lathe([(.31,.26),(.2,.4),(0,.44)],G(c,None,.3),seg=20,loc=(gx,y,gz)); tube([(gx,y,gz),(gx,y,gz+.4)],.02,wh)
            box((1.1,.8,.6),G('#ffd76a'),.05,loc=(x+1.5,y-1.6,.5)); parasol_at=par[0].at(x+1.5,y-1.6,.5,0,1.3); [r.choice(pal).at(x+sx*3.2,y+.2,.25,2,.8) for sx in(-1,1)]; [ppl[k].at(x-1.2+k*.6,y-2.0,.27,0,1.15) for k in range(4)]
        elif kind=='flats':
            c1,c2=(('#ffb48a','#7cc8f0') if i==1 else ('#b8a4f0','#ffd27a'))
            for dx,dy,hh,c in((-1.25,.3,3.2,c1),(1.25,.3,2.5,c2)):
                slab(1.75,1.75,.15,.2,hh,G(c),loc=(x+dx,y+dy,0),rz=D,bev=.05); slab(1.95,1.95,.18,hh-.05,hh+.16,G('#ffffff'),loc=(x+dx,y+dy,0),rz=D,bev=.05); slab(1.3,1.3,.1,hh+.1,hh+.2,G('#9ab0c0'),loc=(x+dx,y+dy,0),rz=D)
                for s in(-1,1):
                    for f in range(int((hh-.6)/.75)):
                        for k in(-1,1):
                            u=k*.42; ax=(x+dx+s*.63+u*.707,y+dy-.63+u*.707*s,1.0+f*.75); box((.42,.05,.42),G('#ffffff'),.01,loc=ax,rot=(0,0,s*D)); box((.32,.09,.32),G('#7cd0f0',None,.12,coat=1),.01,loc=ax,rot=(0,0,s*D))
            [r.choice(trees).at(x+a,y+b,.25,0,.75) for a,b in((-3.1,0),(3.1,0),(0,-1.9),(0,2.6))]; r.choice(cars).at(x-1.0,y-2.75,.27,-D,.9)
        elif kind=='market':
            for k,(a,b) in enumerate(((-1.8,.3),(0,1.7),(1.8,.3),(0,-1.2))):
                c=['#e8402e','#1f8ad8','#ffb61e','#2fa65a'][k]
                def stall(c=c):
                    box((1.4,.7,.6),G('#c07a3c','#a4622c',.5),.04,loc=(0,0,.3)); [tube([(sx*.65,sy*.4,0),(sx*.65,sy*.4,1.4)],.04,G('#ffffff')) for sx in(-1,1) for sy in(-1,1)]
                    for q in range(6): grid(lambda u,v:(-.8+(q+u)*.267,.55-1.15*v,1.55-.3*v+.0*u),4,4,G('#ffffff' if q%2 else c,None,.5)).modifiers.new('s','SOLIDIFY').thickness=.03
                    [ball(.1,G(['#ff5a2a','#ffc62a','#6cc42c','#e8362a'][q%4]),loc=(-.55+q*.16,-.18+.18*(q%2),.68),sub=2) for q in range(8)]
                join_under(stall,(x+a,y+b,.27),(0,0,[-D,0,D,0][k])); 
            [ppl[k].at(x-.9+k*.7,y-.1-.3*(k%2),.27,0,1.15) for k in range(4)]; [r.choice(pal).at(x+sx*3.3,y,.25,1,.8) for sx in(-1,1)]
        la.at(x,y-3.85,.2,0,1) if r.random()<.55 else None
    # cars on the streets
    r=random.Random(12)
    for k in range(-8,9):
        for m in range(-8,9):
            for ax in(0,1):
                if r.random()<.23:
                    s=r.choice([-1,1]); a=(k+.5)*P+s*.55; b=(m+(r.random()-.5)*.35)*P; x,y=rot(a,b) if ax==0 else rot(b,a)
                    if inside(x,y): r.choice(cars).at(x,y,.09,(D+math.pi/2 if ax==0 else D)+(0 if (s>0)==(ax==0) else math.pi),1.0)
    # beach life, boats, little islands
    A=offset(C,1.45)
    for k in range(6,len(A)-10):
        if k%4==0: x,y=A[k]; r.choice(par).at(x,y,-.5,0,1.1); box((.9,.4,.05),G(r.choice(['#ff7aa8','#58c8f0','#ffe066'])),.02,loc=(x+.9,y-.25,-.45),rot=(0,0,.5))
        if k%12==2: x,y=A[k]; r.choice(pal).at(x,y,-.55,r.random()*6,.95)
        if k%5==3: x,y=A[k]; r.choice(ppl).at(x,y,-.5,0,1.1)
    def boat(px,py,c,rz,s=1):
        x,y=w2(px,py)
        def f():
            ball(1,G('#ffffff',None,.25,coat=1),sq=(1.35,.5,.42),loc=(0,0,0),sub=4); ball(1,G(c,None,.3),sq=(1.38,.52,.2),loc=(0,0,.06),sub=4); tube([(0,0,.2),(0,0,3)],.05,G('#8a5a30')); mesh([(.1,0,.55),(.1,0,2.9),(1.3,.1,.6)],[(0,1,2)],G('#ffffff',None,.8)); mesh([(-.1,0,.55),(-.1,0,2.6),(-1.1,.1,.6)],[(0,1,2)],G(c,None,.8))
        join_under(f,(x,y,-.95),(0,0,rz),s)
    for b in((40,250,'#ff5a4a',.3),(48,760,'#ffb81e',-.3,.9),(60,1200,'#2f86e0',.4),(640,42,'#2fa65a',.2,.9),(1330,52,'#ff5a4a',-.2),(2090,120,'#2f86e0',.2,1.1)): boat(*b)
    for px,py,s in((1880,60,1.0),(300,60,.8)):
        x,y=w2(px,py); lathe([(2.3,0),(1.9,.14),(0,.25)],mat('#fbe3ac','#f0cf8c',.6,.8),wob=.1,ws=1,loc=(x,y,-1.02)); ball(1,lawn,sq=(1.3*s,1.0*s,.4),loc=(x,y,-.85)); pal[0].at(x-.4,y,-.6,1,1.0); pal[2].at(x+.6,y+.1,-.6,3,.9)
def _in(x,y,P):
    c=False; n=len(P)
    for i in range(n):
        (x1,y1),(x2,y2)=P[i],P[i-1]
        if (y1>y)!=(y2>y) and x<(x2-x1)*(y-y1)/(y2-y1)+x1: c=not c
    return c
def rgnd(w,n,spp,res,tiles=None):
    t=time.time(); reset(spp,2); S().cycles.max_bounces=4; ground(); print('built',round(time.time()-t,1),len(bpy.data.objects),flush=True)
    tw,th=MW/TX,MH/TY; m=12; todo=tiles or [(a,b) for b in range(TY+1) for a in range(TX)]
    for a,b in todo[w::n]:
        t=time.time(); W,H=tw+2*m,th+2*m; c=w2((a+.5)*tw,(b+.5)*th); camera(W*1.25,H*1.25,.5,res/1.25,target=(*c,0)); S().camera.data.clip_end=500; S().camera.data.clip_start=-60 if False else .1
        c_=S().cycles; c_.samples=spp; c_.use_denoising=True; c_.max_bounces=4; c_.pixel_filter_type='BLACKMAN_HARRIS'; S().view_settings.view_transform='Khronos PBR Neutral'      # the outline pass of the last tile changed these
        f=f'out/town/g_{a}_{b}.png'; render(f,dict(line=0,inner=.3)); print('OK',a,b,round(time.time()-t,1),flush=True)
if __name__=='__main__':
    os.makedirs('out/town',exist_ok=True); k,w,n=sys.argv[1],int(sys.argv[2]),int(sys.argv[3]); a=sys.argv[4:]
    if k=='shops': shops(w,n,int(a[0]) if a else 20,a[1].split(',') if len(a)>1 else None)
    else: rgnd(w,n,int(a[0]) if a else 16,float(a[1]) if len(a)>1 else 2,[tuple(map(int,q.split('.'))) for q in a[2].split(',')] if len(a)>2 else None)
