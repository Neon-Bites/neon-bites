"""Kitchen restyle in a glossy cartoon look: rounded wooden trays, thick rims, slate cooker tops,
chunky black pans, rounded red drinks machines. Imported by scenes.py; replaces its older versions."""
import scenes as Z
from scenes import *
from lib import _blend
PAL=dict(  # wood top, wood grain, rim, front, front panel, slate
 steel=('#f3bd74','#e2a052','#d9802c','#c9661c','#f09a3c','#33506a'),
 stone=('#f6cc94','#e8b070','#cf5a34','#b8432a','#ea7048','#464350'),
 tile =('#f0c484','#dfa95e','#2b8c96','#1f747e','#45a8ae','#2a5468'),
 wood =('#d8904c','#bd7234','#8e4a20','#74371a','#b5642c','#403c48'))
PAL['freezer']=('#dff3ff','#bfe2f8','#3a9fe0','#2478bc','#5cbcf2','#2a5468'); PAL['fridge']=('#eef4f6','#d2dee4','#7fa3b4','#54788a','#b8d2de','#2a5468')
PAL.update(candy=('#ffeaf3','#ffcfe2','#ff5f9f','#ea4a8a','#ffa3c8','#a8487c'), galaxy=('#6a4cc8','#4c36a0','#8a56f0','#3a2486','#5e3cc0','#1f174e'),
 neon=('#322b50','#241f3c','#1f1a34','#17132a','#2a2444','#14121e'), gold=('#fff3cc','#f6dc98','#e8a81e','#c8860e','#ffd25a','#7a1428'))
STYLES=dict(  # accent, metal, dark
 candy=('#ff5a9c',('#ffe6f0','#ffc2d8',.35),('#6e3458','#552444')), galaxy=('#a566ff',('#c8c0ff','#9a8cf0',.7),('#2a2058','#1c1540')),
 neon=('#ff2e8a',('#7a80a8','#5a5f88',.9),('#1a1826','#100f1a')), gold=('#c4183a',('#ffd047','#e8a010',.75),('#4a1a22','#331016')))
LOOK=[None]
_REDS='#d8341f #d01a2c #e8302a #c8402a #d02418 #f08a24 #e23a24 #2f9a45 #3aa4ea #2fb8c8 #e8641c #e8442c #ffb31a #e0341c'.split(); _DARK='#b8240f #a80f22 #b01810 #d86a10 #c0240f #237a34 #1f7030 #2486cc #1f97a8'.split()
_mat0=mat
def _tone(c):
    if LOOK[0] is None or not isinstance(c,str): return c
    a=STYLES[LOOK[0]][0]; return a if c in _REDS else _blend(a,'#200818',.25) if c in _DARK else c
def mat(c1,c2=None,*a,**k): return _mat0(_tone(c1),_tone(c2),*a,**k)
Z.mat=mat
_steel0=Z.STEEL
def STEEL(*a): return _steel0(*a) if LOOK[0] is None else CHROME()
Z.STEEL=STEEL
W_=lambda a,b: mat(a,b,.36,1.6,.05,8,coat=.55,cr=.14,stretch=(1,7,7),contrast=.8)
gl=lambda c,c2=None,r=.2: mat(c,c2,r,3,coat=.9,cr=.08)
BLACK=lambda: _mat0(*STYLES[LOOK[0]][2],.26,3,coat=.8,cr=.12) if LOOK[0] else mat('#34363d','#292b31',.3,3,metal=.25,coat=.6,cr=.12)
CHROME=lambda: _mat0(STYLES[LOOK[0]][1][0],STYLES[LOOK[0]][1][1],.16,4,metal=STYLES[LOOK[0]][1][2],coat=.8) if LOOK[0] else mat('#d5dbe2','#bcc4cd',.16,4,metal=1)
def rr(prof,w,d,r,m,loc=(0,0,0),rot=(0,0,0),cap0=True,cap1=True,seg=9):
    """rounded-rectangle solid: prof = [(inset,z)...] outlines joined bottom to top"""
    v=[];f=[]
    for ins,z in prof:
        a,b=w/2-ins,d/2-ins; q=max(.015,min(r-ins,a-.001,b-.001))
        for sx,sy,s in((1,1,0),(-1,1,1),(-1,-1,2),(1,-1,3)):
            for k in range(seg): t=(s+k/(seg-1))*math.pi/2; v.append((sx*(a-q)+q*math.cos(t),sy*(b-q)+q*math.sin(t),z))
    n=4*seg
    for i in range(len(prof)-1):
        for k in range(n): f.append((i*n+k,i*n+(k+1)%n,(i+1)*n+(k+1)%n,(i+1)*n+k))
    if cap0: f.append(tuple(range(n-1,-1,-1)))
    if cap1: f.append(tuple(range((len(prof)-1)*n,len(prof)*n)))
    o=mesh(v,f,m,loc=loc,rot=rot); o.modifiers.new('n','WEIGHTED_NORMAL'); return o
def bev(z0,z1,b,k=5):  # solid with a round top edge
    return [(b*.5,z0),(0,z0+b*.5)]+[(b*(1-math.cos(t)),z1-b+b*math.sin(t)) for t in[i/k*math.pi/2 for i in range(k+1)]]
def rim(t,z0,z1,k=8):  # round-topped frame of width t
    return [(t/2-t/2*math.cos(a),z0+(z1-z0)*math.sin(a)) for a in[i/k*math.pi for i in range(k+1)]]
def cabinet(w,h,t,top='wood'):
    hi=.1 if h>120 else .012
    W,D,H=w/PX,(h-FRONT)/(PX*SN),FRONT/(PX*CS); p=PAL[t]; m=W_(p[0],p[1]) if top=='wood' else gl(p[5],None,.3)
    rr([(.1,-H),(.05,-H+.06),(.05,-.1)],W,D,.3,gl(p[3]),cap1=False)
    rr([(.02,-.14),(.02,0)],W,D,.3,m)
    fr=CHROME() if top!='wood' or LOOK[0]=='gold' else W_(p[2],_blend(p[2],p[3],.6))
    rr(rim(.2,-.12,hi),W,D,.3,fr,cap0=False,cap1=False); rr([(0,-.2),(0,-.1)],W,D,.3,fr,cap0=False,cap1=False)
    n=max(1,round(W/3)); f=-D/2+.04
    for i in range(n): rr(bev(0,.05,.04),W/n-.3,H-.34,.12,gl(p[4]),loc=((i+.5)*W/n-W/2,f,-H/2-.07),rot=(math.pi/2,0,0))
    if LOOK[0]: trim(w,W,D,H,hi,f,n)
    return W,D,H
def star(x,y,z,r,m,flat=False):
    p=[]
    for k in range(10): a=k*math.pi/5+math.pi/2; q=r if k%2==0 else r*.45; p.append((q*math.cos(a),q*math.sin(a)))
    v=[(x+a,y,z+b) if flat else (x+a,y+b,z) for a,b in p]; e=(0,-.05,0) if flat else (0,0,.05); v+=[(a+e[0],b+e[1],c+e[2]) for a,b,c in v]; f=[tuple(range(10)),tuple(range(19,9,-1))]+[(k,(k+1)%10,10+(k+1)%10,10+k) for k in range(10)]
    mesh(v,f,m,smooth=False)
def trim(w,W,D,H,hi,f,n):
    """what makes a bought style special: on the rim and on the front of every piece"""
    s=LOOK[0]; r=random.Random(int(w)); top=hi+.02
    if s=='candy':
        k=max(4,round(W/.62))
        for i in range(k): x=-W/2+(i+.5)*W/k; ball(.085,gl(['#ffffff','#7fe3f0','#ffe26a'][i%3]),sq=(1,1,.6),loc=(x,-D/2+.1,top+.02),sub=3); ball(.07,gl('#ffffff'),sq=(1,.5,1),loc=(x,f-.06,-H/2-.07+(.13 if i%2 else -.13)),sub=3)
    if s=='galaxy':
        g=glow('#ffe88a',1.5); v=glow('#bfe8ff',1.4); k=max(4,round(W/.7))
        for i in range(k): x=-W/2+(i+.5)*W/k; star(x+.1*(r.random()-.5),f-.06,-H/2-.07+.12*(r.random()*2-1),.13+.05*(i%2),g,True); ball(.04,v,loc=(x+W/k/2.2,f-.07,-H/2+.12*(r.random()*2-1)),sub=2)
        for i in range(k): x=-W/2+(i+.5)*W/k; ball(.05 if i%2 else .035,v if i%2 else g,loc=(x,-D/2+.1,top+.02),sub=2); ball(.04,g if i%2 else v,loc=(x,D/2-.1,top+.02),sub=2)
    if s=='neon':
        a=glow('#22e8ff',2.6); b=glow('#ff3fa0',2.4); q=.10; R=.22
        def loop(W1,D1,z,m,t): P=[]; [P.append((sx*(W1/2-R)+R*math.cos(th),sy*(D1/2-R)+R*math.sin(th),z)) for sx,sy,s0 in((1,1,0),(-1,1,1),(-1,-1,2),(1,-1,3)) for th in[(s0+u/5)*math.pi/2 for u in range(6)]]; tube(P,t,m,cyc=True)
        loop(W-2*q,D-2*q,top+.01,a,.05); 
        for i in range(n): u=W/n-.44; cx=(i+.5)*W/n-W/2; h2=H/2-.26; tube([(cx+sx*u/2,f-.07,-H/2-.07+sz*h2) for sx,sz in((1,1),(-1,1),(-1,-1),(1,-1))],.035,b,cyc=True,smooth=False)
    if s=='gold':
        for i in range(n):
            cx=(i+.5)*W/n-W/2; u=W/n-.7; ball(.13,gl('#e0183c',None,.05),sq=(1.1,.5,1),loc=(cx,f-.07,-H/2-.07),sub=3); torus(.14,.03,CHROME(),loc=(cx,f-.07,-H/2-.07),rot=(math.pi/2,0,0),nv=8)
            for sx in(-1,1): ball(.08,gl('#28b8e8',None,.05),sq=(1,.5,1),loc=(cx+sx*u*.36,f-.07,-H/2-.07),sub=3)
        k=max(4,round(W/.55))
        for i in range(k): ball(.06,gl('#ffffff','#f4ecff',.05),loc=(-W/2+(i+.5)*W/k,-D/2+.1,top+.02),sub=3)
def handle(x,y0,y1,z=.16,c='#e8641c'):
    tube([(x,y0-.15,z),(x,y0+.12,z+.04),(x,y0+.35,z+.16)],.07,CHROME()); tube([(x,y0+.25,z+.12),(x,(y0+y1)/2,z+.22),(x,y1,z+.28)],.12,gl('#2b2c32')); tube([(x,y1-.2,z+.265),(x,y1-.08,z+.275)],.128,gl(c))
_old=Z.equip
def equip(id,x,y,w):
    s=min(w/2-.05,1.07); b=BLACK(); back=y+1.05
    if id in('beach','kebab'):
        body=b if id=='beach' else gl('#d8341f','#b8240f'); handle(x,back,y+2.15)
        rr([(.12,-.02),(.02,.06)]+[(i,z+.02) for i,z in rim(.16,.06,.2)]+[(.18,.05)],2*s,2.1,.42,body,loc=(x,y+.05,0))
        rr([(.0,.05),(.0,.06)],2*s-.34,1.78,.3,mat('#c8380c','#3a100a',.6,3.2,emit=.18,contrast=.9),loc=(x,y+.05,0))
        for i in range(6): bx=x-s+.33+(2*s-.66)*i/5; tube([(bx,y-.78,.17),(bx,y+.88,.17)],.085,b,smooth=False)
    elif id=='hotdog':
        rr([(.1,-.02),(0,.06)]+[(i,z+.02) for i,z in rim(.16,.06,.2)]+[(.18,.05)],2*s+.05,2.1,.36,gl('#d8341f','#b8240f'),loc=(x,y+.05,0)); rr([(0,.05),(0,.06)],2*s-.3,1.78,.25,b,loc=(x,y+.05,0))
        for i in range(5): lathe([(0,-s+.2),(.09,-s+.2),(.15,-s+.27),(.15,s-.27),(.09,s-.2),(0,s-.2)],CHROME(),sub=1,seg=32,loc=(x,y-.65+i*.35,.13),rot=(0,math.pi/2,0))
    elif id=='taco':
        handle(x,back,y+2.15,c='#ffb31a'); rr([(.12,-.02),(.02,.05)]+[(i,z+.02) for i,z in rim(.17,.05,.2)]+[(.2,.1)],2*s,2.1,.5,b,loc=(x,y+.05,0)); rr([(.02,.1),(0,.13)],2*s-.4,1.7,.32,mat('#4d515b','#40434c',.24,2,metal=.3,coat=.8,cr=.1),loc=(x,y+.05,0))
    elif id=='crepe':
        handle(x,y+.98,y+2.15,c='#e8442c'); lathe([(0,-.02),(.92,-.02),(1.03,.06),(1.07,.17),(1.03,.21),(.98,.17),(.94,.11),(0,.11)],b,sub=2,seg=90,loc=(x,y+.02,0)); cyl(.93,.02,mat('#4a4d56','#3c3f47',.22,3,metal=.3,coat=.8,cr=.1),.005,loc=(x,y+.02,.105),seg=80)
    elif id in('donut','fishchips'):
        _old(id,x,y,w); rr([(i,z) for i,z in rim(.2,.02,.24)],2*s+.22,2.24,.32,CHROME(),loc=(x,y+.05,0),cap0=False,cap1=False)
    elif id=='bbq':
        q=min(w/2,1.1); rr([(.1,-.02),(0,.06)]+[(i,z+.02) for i,z in rim(.16,.06,.22)]+[(.18,.05)],2*q,2.0,.32,b,loc=(x,y,0)); rr([(0,.05),(0,.06)],2*q-.34,1.7,.25,mat('#c8380c','#3a100a',.6,3.2,emit=.18,contrast=.9),loc=(x,y,0))
        for i in range(6): tube([(x-q+.18,y-.68+i*.27,.17),(x+q-.18,y-.68+i*.27,.17)],.07,CHROME(),smooth=False)
        def lid(u,v): a=u*math.pi*.62+.2; e=min(1,(1-abs(v*2-1))*6)**.5; k=.86+.14*e; return (x+(v-.5)*2*(q-.02),y+1.62-.71*math.cos(a)*k,.12+.79*math.sin(a)*k)
        o=grid(lid,30,40,gl('#d02418','#b01810')); o.modifiers.new('s','SOLIDIFY').thickness=.06
        tube([(x-.42,y+.93,.42),(x-.4,y+.76,.5),(x+.4,y+.76,.5),(x+.42,y+.93,.42)],.07,W_('#e0a050','#c07c30')); cyl(.14,.05,gl('#fff6e4'),loc=(x,y+1.0,.76),rot=(1.1,0,0))
    else: _old(id,x,y,w)
def cook(j):
    id,w,h,n=j['id'],j['w'],152,j['n']; W,D,H=cabinet(w,h,LOOK[0] or SHOP[id],'slate'); yy=Y(93,h)+.06; pit=w/n/PX
    for i in range(n): equip(id,(i+.5)*pit-W/2,yy,pit-.14)
    f=-D/2-.03
    for i in range(n):
        x=(i+.5)*pit-W/2+(.72 if n==4 else 1.0); cyl(.15,.12,gl('#fff1d8'),.04,loc=(x,f,-.36),rot=(math.pi/2,0,0)); box((.05,.05,.2),gl('#e0341c'),.015,loc=(x,f-.12,-.36),rot=(0,.5,0))
    if id not in('pizza','waffle','bbq','icecream','donut','fishchips','beach','kebab','taco','crepe'): props(id,[(i+1)*pit-W/2 for i in range(n-1)],Y(30,h))
    return w,h
_pan=Z.pan
def pan(id,cx,cy,w,d,t):
    """a rounded wooden compartment, filled by the older pan() with its steel box hidden"""
    p=PAL[t]; rr([(i,z) for i,z in rim(.17,-.02,.2)],w+.08,d+.1,.32,W_(_blend(p[1],'#a8622a',.35),_blend(p[1],'#a8622a',.6)),loc=(cx,cy,0),cap0=False,cap1=False); rr([(0,0),(0,.035)],w-.1,d-.1,.24,W_('#b8763a','#a0602a'),loc=(cx,cy,0))
    b=Z.box; Z.box=lambda sz,m,bevel=.03,**k: None if sz[0]>=w-.01 or sz[1]>=d-.01 else b(sz,m,bevel,**k)
    try: _pan(id,cx,cy,w-.18,d-.2)
    finally: Z.box=b
def bar(j):
    w,h=462,152; t=SHOP[j['id']]; W,D,H=cabinet(w,h,t)
    for id,x,cw in j['pans']: pan(id,X(x+cw/2,w),Y(73,h),(cw-7)/PX,98/(PX*SN),t); rr(bev(0,.07,.05),cw/PX-.24,.36,.14,gl('#6a3010'),loc=(X(x+cw/2,w),-D/2-.1,-.37),rot=(math.pi/2,0,0))
    return w,h
def drinks(j):
    w,h=186,114; W,D,H=cabinet(w,h,j['t']); y=Y(83,h); red=gl('#d01a2c','#a80f22',.16); dk=gl('#2a2630'); n=len(j['taps']); bw=min(1.12,3.3/n)
    rr(bev(0,.14,.08),W-.36,1.1,.3,dk,loc=(0,-D/2+.62,.02)); [tube([(-W/2+.45,y+.0+k*.17,.165),(W/2-.45,y+.0+k*.17,.165)],.025,CHROME(),smooth=False) for k in range(5)]
    for px,c in j['taps']:
        x=X(px,w); rr(bev(0,.95,.2),bw,.85,.28,red,loc=(x,.55,.0)); box((bw*.62,.04,.5),dk,.1,loc=(x,.12,.42))
        rr(bev(0,.42,.2),bw,1.45,.36,red,loc=(x,.2,.86)); box((bw*.7,.05,.09),CHROME(),.03,loc=(x,-.53,.95))
        cyl(.15,.16,CHROME(),.03,loc=(x,-.22,.72)); cyl(.21,.07,CHROME(),.03,loc=(x,-.18,1.27)); ball(.17,gl(c,None,.1),sq=(1,1,.6),loc=(x,-.18,1.33))
    return w,h
def cupstack(x,y):
    m=gl('#fffaf0'); q=gl('#e8302a')
    for k in range(3): z=.02+k*.09; lathe([(.22,0),(.16,.36),(.18,.37),(.23,.02)],m,seg=40,sub=1,loc=(x,y,z))
    for a in range(8): t=a*math.tau/8; tube([(x+.225*math.cos(t),y+.225*math.sin(t),.24),(x+.175*math.cos(t),y+.175*math.sin(t),.54)],.026,q,smooth=False)
def rack(j):
    w,h=152,114; W,D,H=cabinet(w,h,j['t']); y=Y(83,h); p=PAL[j['t']]
    for i in range(3): x=X(w/3*(i+.5),w); cyl(.4,.05,gl('#8a4a1c'),.01,loc=(x,y+.16,.01)); torus(.4,.055,gl('#e8302a'),loc=(x,y+.16,.06),nv=12); cupstack(x,D/2-.55)
    return w,h
def warmer(j):
    w,h=140,114; W,D,H=cabinet(w,h,j['t']); y=Y(83,h); o=gl('#f08a24','#d86a10'); 
    rr([(i,z) for i,z in rim(.16,-.02,.16)],W-.3,1.6,.32,CHROME(),loc=(0,-D/2+.84,.03),cap0=False,cap1=False); rr([(0,0),(0,.05)],W-.5,1.42,.24,mat('#f0a040','#dd8226',.4,2,coat=.3),loc=(0,-D/2+.84,.03))
    for sx in(-1,1): tube([(sx*(W/2-.2),D/2-.3,0),(sx*(W/2-.2),D/2-.32,.6),(sx*(W/2-.2),D/2-.6,1.1)],.085,o)
    rr(bev(0,.24,.1),W-.12,.42,.18,o,loc=(0,D/2-.6,1.0))
    for i in range(3):
        x=X(24+46*i,w); lathe([(.07,.34),(.1,.31),(.3,.08),(.34,.02),(.3,0),(.07,.24),(0,.25)],gl('#e23a24','#c0240f'),loc=(x,D/2-.74,.7)); ball(.16,glow('#ffd060',1.2),sq=(1,1,.7),loc=(x,D/2-.74,.72)); area((x,D/2-.8,.64),.35,3.5,(1,.6,.25),target=(x,y,0))
    return w,h
def cold(j):
    """the warmer's place in shops with cold food: a snowy freezer (ice cream) or a glass fridge on crushed ice (sushi)"""
    c=j['cold']; w,h=140,114; W,D,H=cabinet(w,h,LOOK[0] or c); r=random.Random(4); fz=c=='freezer'
    snow=mat('#ffffff','#e2f1ff',.55,5,bump=.25,bscale=9,coat=.2); ice=mat('#c9ecff','#8fd2f8',.08,3,coat=1); o=gl('#f4fbff','#d6ecfa') if fz else CHROME()
    rr([(i,z) for i,z in rim(.16,-.02,.16)],W-.3,1.6,.32,gl('#ffffff','#dcefff') if fz else CHROME(),loc=(0,-D/2+.84,.03),cap0=False,cap1=False)
    rr([(0,0),(0,.05)],W-.5,1.42,.24,mat('#9ad8fa','#5cb4ec',.3,2,coat=.6) if fz else mat('#d4f0fb','#a4d8ee',.25,3,coat=.8),loc=(0,-D/2+.84,.03))
    if not fz:
        for i in range(120):
            q=.06+r.random()*.07; x=(r.random()-.5)*(W-.75); y=-D/2+.84+(r.random()-.5)*1.15; box((q,q,q),ice if i%3 else gl('#ffffff'),.02,loc=(x,y,.1),rot=(r.random()*3,r.random()*3,r.random()*3))
    else:
        for i in range(34):
            q=i/34*4; e=int(q); u=(q-e)*2-1; x,y=[(u,1),(1,-u),(-u,-1),(-1,u)][e]; ball(.07+r.random()*.07,snow,sq=(1.35,1.1,.8),wob=.25,seed=i,loc=(x*(W/2-.27),-D/2+.84+y*.73,.12),sub=3)
    for sx in(-1,1): tube([(sx*(W/2-.2),D/2-.3,0),(sx*(W/2-.2),D/2-.32,.6),(sx*(W/2-.2),D/2-.6,1.1)],.085,o)
    rr(bev(0,.24,.1),W-.12,.42,.18,gl('#3aa4ea','#2486cc') if fz else gl('#2fb8c8','#1f97a8'),loc=(0,D/2-.6,.98))
    if fz:
        for i in range(9):
            x=-W/2+.28+i*(W-.56)/8; ball(.14+r.random()*.05,snow,sq=(1.45,1,.55),wob=.2,seed=40+i,loc=(x,D/2-.66,1.2),sub=3)
        for i in range(11):
            x=-W/2+.3+i*(W-.6)/10; l=.2+.26*r.random(); lathe([(0,-l),(.03,-l*.6),(.065,-.05),(.07,.03),(0,.03)],ice,loc=(x,D/2-.84,1.0))
    else:
        rr([(0,0),(0,.06)],W-.5,.16,.05,glow('#c8f4ff',1.6),loc=(0,D/2-.8,.92)); area((0,D/2-.8,.86),W*.6,14,(.7,.92,1),(0,-D/2+.8,0),.3)
        for sx in(-1,1): box((.03,1.5,.6),mat('#dff4ff',None,.02,alpha=.28,coat=1),.01,loc=(sx*(W/2-.17),-D/2+.95,.36))
    return w,h
_warm=warmer
def warmer(j): return cold(j) if j.get('cold') else _warm(j)
def floor(j):
    t=j['t']; p=PAL[t]; W=20.4; r=random.Random(t); top=lambda q: (141-q)/(PX*SN); y1,y0=top(8),top(118); d=y1-y0; n=4
    for i in range(n):
        x=-W/2-r.random()*4
        while x<W/2: l=4+r.random()*3; k=r.random()*.35; rr(bev(-.3,0,.05),l-.02,d/n-.02,.1,W_(_blend(p[0],p[1],k),_blend(p[1],p[2],k*.5)),loc=(x+l/2,y0+(i+.5)*d/n,0)); x+=l
    box((W+1,d,.2),gl(p[3]),0,loc=(0,(y0+y1)/2,-.25)); e=W_(p[2],_blend(p[2],p[3],.6)); box((W+1,.26,.26),e,.12,loc=(0,y1+.02,.02)); box((W+1,.2,.46),e,.1,loc=(0,y0-.05,-.18))
    if t=='neon': tube([(-W/2,y0-.07,.0),(W/2,y0-.07,.0)],.06,glow('#22e8ff',2.6),smooth=False); tube([(-W/2,y1-.03,.16),(W/2,y1-.03,.16)],.05,glow('#ff3fa0',2.4),smooth=False)
    if t=='gold': box((W+1,.2,.12),CHROME(),.05,loc=(0,y0-.06,.0)); [ball(.09,gl(['#e0183c','#28b8e8','#ffffff'][i%3],None,.05),sq=(1,.6,1),loc=(-W/2+(i+.5)*W/24,y0-.17,-.18),sub=3) for i in range(24)]
    if t=='galaxy': [star(-W/2+(i+.5)*W/18+.2*(r.random()-.5),y0+(.15+.7*r.random())*d,.012,.10+.08*r.random(),glow(['#ffe88a','#bfe8ff','#ffb0f0'][i%3],1.2)) for i in range(18)]
    if t=='candy': [ball(.10,gl(['#ffffff','#7fe3f0','#ffe26a'][i%3]),sq=(1,.6,1),loc=(-W/2+(i+.5)*W/26,y0-.17,-.18),sub=3) for i in range(26)]
    z=-.9; f1=y0+1.0; s=1.25; c={'steel':('#f0c890','#e2ac6c'),'stone':('#e8a078','#d88860'),'tile':('#ecd4a4','#7fb4b0'),'wood':('#a8642c','#8f5222'),'candy':('#fff0f6','#ffc0d8'),'galaxy':('#5240aa','#3a2c84'),'neon':('#2c2850','#1e1b38'),'gold':('#fbeac0','#b83248')}[t]
    box((W,10,.1),gl(_blend(c[1],'#5a2a0a',.45)),0,loc=(0,f1-4.7,z-.12))
    for i in range(int(W/s)+1):
        for k in range(8): rr(bev(-.05,.05,.04),s-.04,s-.04,.12,gl(c[(i+k)%2]),loc=(-W/2+(i+.5)*s,f1-(k+.5)*s,z))
def _styled(fn):
    def go(j):
        LOOK[0]=j.get('look')
        if LOOK[0] and 't' in j: j={**j,'t':LOOK[0]}
        try: return fn(j)
        finally: LOOK[0]=None
    return go
cook,bar,drinks,rack,warmer,floor=[_styled(q) for q in(cook,bar,drinks,rack,warmer,floor)]; Z.trash=_styled(Z.trash)
for n in('cabinet','equip','cook','pan','bar','drinks','rack','warmer','floor','cupstack'): setattr(Z,n,globals()[n])
