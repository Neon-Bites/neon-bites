import lib
from lib import *; import foods as F
from foods import WOOD,STEEL,CERAMIC
E3=math.exp
# ================= customers =================
#   skin, skin shadow, hair light, hair dark, style, shirt a, shirt b(pattern), extras, build(1=broad)
PEOPLE=[
 ('#f3c3a0','#e0a07c','#8a5228','#4a2812','bob','#f4f1ea','#e0483a',['ear'],0),
 ('#8a5636','#6e3f24','#1c1412','#0a0706','short','#2f7fd0',None,['beard'],1),
 ('#e8b48c','#cf9068','#2a1a12','#120a07','long','#ffb62e',None,['hat'],0),
 ('#f6d0b4','#e6ab8a','#d8a24a','#a8702a','short','#2fa86a','#f4f1ea',['sun'],1),
 ('#5e3a26','#452718','#17100e','#080505','afro','#ff6f91',None,['ear'],0),
 ('#f2c8a8','#dea07e','#d9d6d2','#a8a4a0','short','#6a78a8',None,['glasses','mustache'],1),
 ('#d59b70','#b87a50','#2c1c14','#140b08','bun','#38b6b0',None,['ear','glasses'],0),
 ('#f5ccae','#e2a583','#b8431e','#7a240c','curly','#5b3fa0',None,['freckles'],0),
 ('#a86c44','#8a5230','#1a1210','#0a0606','short','#f4f1ea','#2f7fd0',['cap'],1),
 ('#f0c4a2','#d99c78','#1c1512','#0c0807','ponytail','#e8402a',None,[],0),
 ('#7a4a2e','#5e341e','#241612','#0e0706','long','#7fd069',None,['sun'],0),
 ('#eebb96','#d6946c','#5a3a22','#2e1a0c','short','#ff8a2a',None,['hat','beard'],1),
 ('#e6ae84','#cc8c62','#ff5a9c','#d92a74','bob','#ffffff',None,['chef','ear'],0),      # 12: Chef Pip, the tutorial guide
 ('#eeb492','#d08e6a','#26262c','#0c0c10','short','#33343e',None,['sun','beard'],1),      # 13, 14: the rude ones
 ('#f4cdb2','#dfa184','#efe2b8','#c2a868','bun','#8a2fc0',None,['sun','ear'],0),
]
# 36 more regulars (15 and up; in the game they are person12 and up). Extras can carry a colour: 'cap:#2f5fd0'
PEOPLE+=[
 ('#f8d0b0','#e8a888','#d8622a','#a03c12','short','#3fb8e8','#ffffff',['kid','freckles'],1),            # Benny
 ('#f0c8a8','#d8a080','#f2f0ee','#c4c0c0','bun','#b48ad8',None,['glasses','ear'],0),                    # Nana Bea
 ('#b87a4c','#96582e','#1c1210','#0a0606','long','#ff8a1e',None,['flower:#ff4f86','ear'],0),            # Priya
 ('#f4c4a4','#dc9a78','#6a3c1c','#3c1e0c','bald','#f4f1ea','#2f6fd0',['mustache'],1),                   # Otto
 ('#d8a47c','#b87e56','#2a1a12','#120a07','bald','#f2f0ea',None,['hijab:#1fa8a0'],0),                   # Amina
 ('#f6d2b8','#e4a88c','#3fd84a','#1a9a2c','mohawk','#2c2c34',None,['ear'],1),                           # Spike
 ('#fad8bc','#ecb090','#ffd45a','#d89a22','bob','#ff7ab0',None,['kid','pigtails','bow:#ff3f86'],0),     # Lily
 ('#8a5636','#6e3f24','#1c1412','#0a0706','short','#2f5fc0',None,['cap:#2348a0','mustache'],1),         # Officer Hale
 ('#f0c49a','#d89c70','#1a1614','#0a0808','short','#ff5a3c','#ffffff',['band:#ffffff'],1),              # Kenji
 ('#f2c0a0','#dc9474','#c0281e','#7a120c','curly','#8a1f5a',None,['ear','crown'],0),                    # Valentina
 ('#a8703e','#865026','#1c1210','#0a0606','bald','#2f9a6a',None,['turban:#ff8a1e','beard'],1),          # Harpreet
 ('#f8d4bc','#e8ac90','#ff8ac8','#d8489a','bob','#3c3c58',None,['phones:#22d4e8'],0),                   # Skye
 ('#e8b08a','#cc8862','#8a5a2a','#54300f','short','#c8402a',None,['cowboy:#a8703c','mustache'],1),      # Duke
 ('#fadcc6','#ecb498','#f4d88a','#d0a448','bob','#e8e4dc','#c8382e',['pigtails','beanie:#d8342e'],0),   # Ingrid
 ('#4e2e1c','#38200f','#17100e','#080505','afro','#ffc81e',None,['sun'],1),                             # Kofi
 ('#f2ccb0','#dca284','#eceae6','#b8b4b0','curly','#7a5a3c',None,['glasses','mustache','bowtie:#d8342e'],1),  # Professor Quill
 ('#f4d0ac','#dca67e','#1a1416','#0a0708','bob','#f4f1ea','#24304a',['beret:#d8342e'],0),               # Mei
 ('#6e4428','#523018','#1a1210','#0a0606','bald','#d8342e',None,['band:#ffd21f','beard'],1),            # Rocky
 ('#7a4a2e','#5e341e','#241612','#0e0706','curly','#a86af0',None,['kid','party:#ff4f86'],0),            # Tilly
 ('#c48a5c','#a26a3e','#2a1a12','#120a07','bald','#ffffff',None,['hijab:#e86a9a','glasses'],0),         # Salma
 ('#e0a47c','#c07e56','#3a2010','#1c0e06','short','#f4f1ea','#c8302a',['wrap:#c8302a','patch','beard'],1),  # Pirate Pete
 ('#f8dcc8','#eab49c','#6a3a1e','#3c1c0c','bun','#ffb0cc',None,['ear','bow:#ffffff'],0),                # Nina
 ('#f0c4a2','#d89a76','#2c2018','#140c08','short','#ffffff','#24304a',['beret:#24304a','mustache'],1),  # Hugo
 ('#8e5a38','#6e4022','#8a3fe0','#4e1a96','long','#ffd21f',None,['crown','ear'],0),                     # Zara
 ('#f2c8a8','#dea07e','#f0eeec','#c8c4c2','bald','#6a8a4a',None,['glasses','beard','cap:#8a6a44'],1),   # Grandpa Joe
 ('#d8a078','#b87a52','#5a2c14','#30140a','ponytail','#e8eef4',None,['phones:#ffffff','ear'],0),        # Stella
 ('#6a4028','#4e2c18','#1a1210','#0a0606','afro','#4cc832','#ffffff',['kid','glasses'],0),              # Leo
 ('#fad4b4','#e8a684','#f0c860','#c08a20','ponytail','#ffffff',None,['band:#22a8f0'],0),                # Bianca
 ('#f2caa2','#da9f74','#22b8e8','#0a78b0','short','#24243a',None,['phones:#ff4f86','glasses'],1),       # Hiro
 ('#fadcc8','#eeb49c','#b83a1a','#74200a','long','#2f8a4a',None,['flower:#ffd21f','freckles'],0),       # Olga
 ('#f2bc9a','#da9272','#c85a1e','#8a3208','long','#3a5a8a',None,['beanie:#2f8a6a','beard'],1),          # Magnus
 ('#5a3622','#422414','#17100e','#080505','bald','#e8402a',None,['turban:#ffc81e','ear'],0),            # Fatou
 ('#a86a40','#864c28','#1a1210','#0a0606','short','#ffd21f','#1f9a4a',['cap:#1f9a4a'],1),               # Rio
 ('#ecd8c4','#ccb09a','#3aa86a','#1a6a3a','long','#6a2fb0',None,['witch:#4a1f86'],0),                   # Wanda
 ('#eebc94','#d6946a','#3a2012','#1c0e06','short','#e8402a',None,['kid','crown'],1),                    # Milo
 ('#c4865a','#a2643a','#1c1412','#0a0706','short','#24242c',None,['cowboy:#2a2a30','mustache'],1),      # Santiago
 # 16 newer regulars (51-66 here, person48-63 in the game)
 ('#f0c29c','#d89872','#b8702a','#7a4214','short','#2f7fd0',None,['cap:#ffb81e','freckles'],1),          # Sam
 ('#b47a50','#945c36','#2a1a12','#120a07','bald','#f4f1ea','#ffb81e',['hijab:#e89a1a'],0),        # Aisha
 ('#eeba92','#d6926a','#f0eeec','#c8c4c2','bald','#f4f1ea',None,['mustache','beard','band:#e8402a'],1),  # Bruno
 ('#f4ccae','#dea082','#4a2412','#281208','bob','#8a5a34',None,['kid','beret:#6a4a2a','glasses'],0),    # Pia
 ('#c98a5e','#a86a40','#241612','#0e0706','short','#1f8a8a',None,['mustache','cap:#16605f'],1),         # Tomas
 ('#9a6440','#7a4828','#1a1210','#0a0606','bun','#24304a',None,['sun','ear'],0),                        # Noor
 ('#f6d2ba','#e2a88e','#eceae8','#bab6b4','long','#2a2a32',None,['sun','band:#e0243a'],0),             # Greta
 ('#5a3624','#402414','#17100e','#080505','short','#ff7a1e','#ffffff',['band:#ffffff','beard'],1),      # Jamal
 ('#e2a880','#c4845c','#5a2410','#300f04','ponytail','#3fc08a',None,['ear','freckles'],0),              # Lucia
 ('#f2c8aa','#dc9e7e','#2a1c18','#120a08','short','#7a2fc0',None,['tophat:#2a1a4a','mustache','bowtie:#ffd23f'],1),  # Oscar
 ('#f4d0ac','#dca67e','#1a1416','#0a0708','long','#ff8ab0',None,['flower:#ffffff','ear'],0),             # Yuki
 ('#eab892','#d08e68','#8a3a1a','#54200a','short','#3a6ab0','#8ab4e8',['beard','cap:#2fa84a'],1),      # Baxter
 ('#7a4a2e','#5e341e','#241612','#0e0706','ponytail','#12b0c8',None,['sun','ear'],0),                   # Maya
 ('#f4ccb0','#e0a286','#e6e2dc','#b0aaa4','curly','#8a6a3a',None,['glasses','bowtie:#2f8a4a','beard'],1),  # Emil
 ('#f6d0b4','#e6a88a','#ff6a2a','#c83a0a','bob','#2f5fa0',None,['wrap:#2a8fe0','freckles'],0),         # Bonnie
 ('#8e5a38','#6e4022','#3a2010','#1c0e06','afro','#8ad04a',None,['band:#2fa8f0'],1),                     # Arlo
 ('#f2c8b0','#dca08a','#5a5660','#2e2a34','short','#3a1a4a',None,['tophat:#24142e','mustache','glasses','bowtie:#e0243a'],0),  # 67: Monsieur Gourmand, the food critic
 ('#dca078','#bc7a54','#c8c4c2','#8a8684','bun','#c8283a',None,['glasses','ear','bow:#ffd23f'],0),       # 68: Mrs. Sterling, the boss
]
def head_r(d,b):
    """radius of the head surface in unit direction d"""
    x,y,z=d; r=.62*(1+.0*z); jaw=max(0,-z); 
    sx=.60-.13*jaw**1.6+(.03*b*jaw); sy=.64-.04*jaw; sz=.74 if z>0 else .75
    return 1/math.sqrt((x/sx)**2+(y/sy)**2+(z/sz)**2)
def strands(paths,ma,mb,r):
    k=len(paths); tube(paths[:k//3],r,ma,smooth=False,res=1,taper=lambda q:1-.55*q); tube(paths[k//3:],r,mb,smooth=False,res=1,taper=lambda q:1-.55*q)
def person(i,mood,pose=None):
    sk,sd,ha,hb,style,sa,sb,ex,b=PEOPLE[i]; r=random.Random(i); XC=dict(e.split(':') for e in ex if ':' in e); ex=[e.split(':')[0] for e in ex]
    skin=lib._mat(sk,None,.45,sss=.35,coat=.12,cr=.35); hm=mat(ha,None,.32,coat=.3,cr=.25); hm2=mat(hb,None,.34,coat=.25,cr=.25); dark=mat('#2a120c',None,.4)
    hz=0; before=set(bpy.data.objects)
    ico=ball(1,skin,sub=6); 
    for v in ico.data.vertices:
        d=v.co.normalized(); q=head_r(d,b); p=d*q
        for sx in(-1,1):
            p.y+=.085*E3(-((p.x-sx*.22)**2/.012+(p.z-.03)**2/.010))*(p.y<0)                    # eye sockets
            c=E3(-((p.x-sx*.30)**2/.02+(p.z+.17)**2/.02))*(p.y<0); p.y-=.045*c; p.x+=sx*.015*c   # cheeks
        p.y-=.03*E3(-(p.x**2/.12+(p.z-.17)**2/.006))*(p.y<0); p.y-=.05*E3(-(p.x**2/.02+(p.z+.62)**2/.012))*(p.y<0)  # brow ridge, chin
        v.co=p
    ns=1+.12*b; tip=(0,-.73,-.12)
    tube([(0,-.57,.06),(0,-.655,-.03),(0,-.70,-.11)],.062*ns,skin,taper=lambda q:.75+.5*q); ball(.083*ns,skin,sq=(1.05,.95,.85),loc=tip,sub=4); [ball(.055*ns,skin,sq=(1,1.1,.8),loc=(s*.075*ns,-.665,-.14),sub=4) for s in(-1,1)]
    for s in(-1,1):
        ball(.15,skin,sq=(.42,.75,1.1),loc=(s*.60,.04,-.04),rot=(0,s*.18,s*.45),sub=4)
    tube([(0,.05,-.5),(0,.07,-1.0)],.27+.05*b,skin)
    # fuse the parts into one smooth skin
    sel=[o for o in set(bpy.data.objects)-before]; bpy.ops.object.select_all(action='DESELECT')
    for o in sel: o.select_set(True)
    bpy.context.view_layer.objects.active=ico; bpy.ops.object.convert(target='MESH'); bpy.ops.object.join(); o=bpy.context.object
    m=o.modifiers.new('r','REMESH'); m.mode='VOXEL'; m.voxel_size=.022; m.use_smooth_shade=True; m2=o.modifiers.new('s','SMOOTH'); m2.iterations=7; m2.factor=.5
    for s in(-1,1): torus(.075,.018,skin,sq=1,loc=(s*.655,-.01,-.02),rot=(1.35,0,s*1.25),nu=30,nv=10,scale=(.75,1.25,1))
    # eyes
    lid={'happy':1.05,'ok':1.2,'worried':1.32,'angry':.80}[mood]; K=1.36
    for s in(-1,1):
        c=Vector((s*.225,-.45,.045)); ball(.125*K,mat('#fdfdfb','#f3ece8',.08,3,sss=.2,coat=1),loc=c); iris=['#5a3418','#3a6a94','#3f7a48','#4a2a14'][i%4]
        d=Vector((-s*.03,-1,-.03)).normalized(); q=d.to_track_quat('Z','Y').to_euler()
        for rad,off,mm in((.086*K,.114*K,mat(iris,hb if i%2 else '#1a0e08',.1,30,coat=1,contrast=.8)),(.05*K,.127*K,mat('#050303',None,.05,coat=1))): lathe([(0,.018),(rad*.6,.014),(rad,0)],mm,seg=40,loc=c+d*off,rot=q)
        ball(.027,mat('#ffffff',None,.2,emit=1),loc=c+d*.148*K+Vector((.04,-.0,.05)),sub=2)
        def lidf(sgn,open_):   # eyelid = slice of a slightly larger sphere
            def fn(u,v):
                a=(u-.5)*math.pi*1.06; e0=math.pi/2*1.25; e1=open_; e=(e0+(e1-e0)*v); return (.139*math.sin(a)*math.cos(e*.0+0)*1.0*math.cos(e) if 0 else .139*math.sin(a),-.139*math.cos(a)*math.cos(e),sgn*.139*math.cos(a)*math.sin(e))
            o=grid(fn,30,14,skin,loc=c); o.modifiers.new('s','SOLIDIFY').thickness=.014
        lidf(1,lid-.38); lidf(-1,.30 if mood=='happy' else .50)
        w=.139*K; e=lid-.38; tube([(c.x+w*1.03*math.sin(a),c.y-w*1.05*math.cos(a)*math.cos(e),c.z+w*1.04*math.cos(a)*math.sin(e)) for a in[-1.35+k*.27 for k in range(11)]],.0125 if b else .017,dark)
        # eyebrow made of hairs
        up={'happy':.035,'ok':.0,'worried':.035,'angry':-.035}[mood]; tl={'happy':.0,'ok':0,'worried':-.5,'angry':.55}[mood]; P=[]
        for k in range(60):
            u=k/59; x=(u-.5)*.27; z=.305+up+.035*math.sin(u*math.pi)+tl*(x)*.45*1; X0=s*(.225+x); y=-math.sqrt(max(.0,1-(X0/.60)**2-(z/.74)**2))*.64-.02; P.append([(X0,y-.0,z-.02+r.random()*.02),(X0+s*.03,y-.012,z+.012+r.random()*.012),(X0+s*.06,y+.0,z+.014)])
        tube(P,.011 if not b else .015,hm2 if i not in(3,5) else hm,smooth=False,res=1)
    # mouth
    lip=mat({0:'#d8606a',2:'#c85a56',4:'#8e3c3c',6:'#c4504e',7:'#d06a68',9:'#cf4a50',10:'#8e4038'}.get(i,'#b8705c' if i not in(1,8) else '#7a4434'),None,.28,sss=.4,coat=.35); fy=lambda x,z:-math.sqrt(max(.01,1-(x/.56)**2-(z/.76)**2))*.645
    if mood=='happy':
        W=.2; top=lambda x:-.315+.075*(x/W)**2; bot=lambda x:-.445+.205*(x/W)**2
        grid(lambda u,v:((u-.5)*2*W,fy((u-.5)*2*W,-.36)-.012+.02*math.sin(v*3.14),top((u-.5)*2*W)*(1-v)+bot((u-.5)*2*W)*v),24,10,mat('#4a0f10',None,.4)); 
        grid(lambda u,v:((u-.5)*2*W*.9,fy((u-.5)*2*W*.9,-.34)-.026,(top((u-.5)*2*W*.9)-.0)*(1-v)+(top((u-.5)*2*W*.9)-.055*(1-.6*(2*u-1)**2))*v),24,6,mat('#ffffff','#f6f1e8',.12,3,coat=1)); ball(.09,mat('#e0686a',None,.25,coat=.5,sss=.4),sq=(1.2,.5,.42),loc=(0,fy(0,-.42)+.012,-.425),sub=3)
        for f in(top,bot): tube([(x,fy(x,f(x))-.022,f(x)) for x in[-W+k*W/8 for k in range(17)]],.026,lip,taper=lambda q:.35+.75*math.sin(q*math.pi))
    else:
        cv={'ok':.16,'worried':-.13,'angry':-.3}[mood]; W={'ok':.155,'worried':.12,'angry':.14}[mood]; f=lambda x:-.355+cv*(x/W)**2*.2
        for dz,t in((.018,.028),(-.022,.034)): tube([(x,fy(x,f(x)+dz)-.012,f(x)+dz*(1-(x/W)**2)) for x in[-W+k*W/8 for k in range(17)]],t,lip,taper=lambda q:.3+.75*math.sin(q*math.pi))
        tube([(x*1.04,fy(x,f(x))-.034,f(x)-.001) for x in[-W+k*W/8 for k in range(17)]],.006,dark)
    if 'freckles' in ex: [ball(.011,mat('#c07850',None,.6),sq=(1,.3,1),loc=(x,fy(x,z)-.034,z),sub=2) for x,z in[(s*(.17+r.random()*.2),-.1-r.random()*.12) for s in(-1,1) for _ in range(12)]]
    # ---- hair: thousands of thin strands combed over the skull ----
    hat='hat' in ex or 'cap' in ex; C=Vector((0,.0,.0))
    def surf(d,off): d=d.normalized(); return d*(head_r(d,b)+off)
    def onface(p): return p.y<-.10 and p.z<.36-.25*max(0,abs(p.x)-.2) and abs(p.x)<.60
    L=[]; part=Vector((.18 if i%2 else -.18,-.1,1)).normalized()
    if style in('short','bob','long','bun','ponytail'):
        cap=ball(1,hm2,sub=5)
        for v in cap.data.vertices:
            d=v.co.normalized(); p=surf(d,.012); keep=(p.z>.40 if p.y<-.25 else p.z>(-.02 if p.y<.1 else -.38)); v.co=p if keep else surf(d,-.06)
        n={'short':2600,'bob':3000,'long':3200}.get(style,2400)
        for k in range(n):
            a=r.random()*math.tau; t=math.acos(1-r.random()*(1.18 if style!='short' else 1.12)); d=Vector((math.sin(t)*math.cos(a),math.sin(t)*math.sin(a)+.1,math.cos(t))).normalized(); p=surf(d,.01)
            if p.y<-.2 and p.z<.44: continue
            if p.y<.12 and p.z<.02: continue
            tang=d-part*d.dot(part)
            if tang.length<.02: continue
            tang.normalize(); lay=.03+.075*r.random()*(1.25 if style in('bob','long') else .8); steps=11; ln={'short':.42,'bob':1.15,'long':1.9,'bun':.9,'ponytail':.9}[style]*(.75+.4*r.random()); P=[]
            if style in('bun','ponytail'):   # combed back to a knot
                kn=Vector((0,.42,.55)) if style=='bun' else Vector((0,.62,.32))
                for q in range(steps): u=q/(steps-1); e=(d*(1-u)+kn.normalized()*u); P.append(tuple(surf(e,.02+lay*.5*math.sin(u*3)+.03*u)))
                L.append(P); continue
            flow=(tang+Vector((0,.35 if d.y>-.35 else -.05,-.2))); free=None
            for q in range(steps):
                u=q/(steps-1); e=d+flow*u*ln
                if free is None:
                    pt=surf(e,lay*(.25+.75*math.sin(min(1,u*1.6)*1.57))); 
                    if pt.z<-.05 and style in('bob','long'): free=pt; free_n=0
                    if style in('bob','long') and pt.y<-.30 and pt.z<.42: pt=Vector((math.copysign(max(abs(pt.x),.50),pt.x or 1),max(pt.y,-.30),pt.z)); 
                    P.append(tuple(pt))
                else:
                    free_n+=1; dz=.115*ln; sg=math.copysign(1,free.x or 1); x=free.x+sg*.012*free_n+.012*math.sin(free_n*1.1+k%7*.2); y=max(free.y,-.22)+.01*free_n; P.append((x if abs(x)>.5 or y>.25 else sg*.52,y,free.z-dz*free_n*(.6 if style=='bob' else .85)))
            L.append(P)
        if style=='bun': 
            for k in range(420): a=r.random()*6.28; t=.6+r.random()*.5; L.append([(.23*math.cos(a+q*.5)*math.cos((q-4)*.3*t),.34+.0+.21*math.sin(a+q*.5)*math.cos((q-4)*.3*t),.80+.2*math.sin((q-4)*.3*t)) for q in range(9)])
            ball(.21,hm2,loc=(0,.34,.80))
        if style=='ponytail':
            for k in range(500): a=r.random()*6.28; q0=.13*r.random()**.5; s=.0; L.append([(q0*math.cos(a)*(1+1.2*u)+.42*u**1.2+.03*math.sin(u*6),.62+.25*math.sin(u*3)+q0*math.sin(a),.42+.18*math.sin(u*2.6)-1.35*u**1.6+q0*math.sin(a*2)*.4) for u in[z/9 for z in range(10)]])
            torus(.10,.035,mat('#ff3f6e',None,.3,coat=.6),loc=(.04,.66,.45),rot=(1.2,.3,0),nv=10)
        strands(L,hm,hm2,.0105)
    elif style in('bald','mohawk'):
        if style=='mohawk': P=[Vector((0,math.sin(t),math.cos(t))) for t in[-.72+k*.0011*1.5 for k in range(1500)]]; strands([[tuple(surf(d+Vector((r.random()-.5,0,0))*.30,.0)*(1+q*.13)+Vector(((r.random()-.5)*.02,0,0))) for q in range(5)] for d in P],hm,hm2,.016); ball(1,hm2,sub=4,sq=(.13,.56,.72),loc=(0,.16,.14))
    else:   # curls
        n=520 if style=='afro' else 420; 
        for k in range(n):
            a=r.random()*math.tau; t=math.acos(1-r.random()*1.3); d=Vector((math.sin(t)*math.cos(a),math.sin(t)*math.sin(a)+.18,math.cos(t))).normalized(); p=surf(d,.0)
            if p.y<-.2 and p.z<.42: continue
            if p.y<.1 and p.z<-.05: continue
            off=(.05+.26*r.random()) if style=='afro' else (.04+.2*r.random()); c=surf(d,off); u1=d.orthogonal().normalized(); u2=d.cross(u1); q=.055 if style=='afro' else .075; ph=r.random()*6; hh=.05 if style=='afro' else .16
            down=Vector((0,0,-1)) if style=='curly' else d; L.append([tuple(c+u1*q*math.cos(ph+z*.75)+u2*q*math.sin(ph+z*.75)+down*(z/16*hh)) for z in range(17)])
        ball(1,hm2,sub=4,sq=(.64 if style!='afro' else .74,.66 if style!='afro' else .72,.72 if style!='afro' else .82),loc=(0,.17,.13 if style!='afro' else .16)); strands(L,hm,hm2,.017)
    if 'beard' in ex or 'mustache' in ex:
        P=[]
        for k in range(1500):
            x=(r.random()-.5)*1.12; z=-.12-r.random()*.66; 
            must=abs(x)<.21 and -.29<z<-.215
            side=abs(x)>.43 and z<-.02; low=z<-.45 or (abs(x)>.26+.2*max(0,(z+.45)) and z<-.30)
            if not(must or ('beard' in ex and (side or low))): continue
            if (x/.53)**2+(z/.76)**2>.97: continue
            y=fy(x,z)-.004-(.02 if must else 0); P.append([(x,y,z),(x*1.01,y-.022,z-.03),(x*1.0,y-.02,z-.07)])
        tube(P,.0095,hm if i==5 else hm2,smooth=False,res=1)
    # ---- extras ----
    if 'glasses' in ex or 'sun' in ex:
        fr=mat('#1a1a1e' if 'sun' in ex or b else '#a8322e',None,.12,coat=1)
        for s in(-1,1):
            up_=.42 if 'sun' in ex and i==10 else 0; torus(.195,.02,fr,loc=(s*.225,-.70+up_*.35,.03+up_),rot=(math.pi/2-up_*.9,0,s*.12),nv=10,scale=(1.08,.95,1)); cyl(.19,.012,mat('#1c1a22','#3a2a30',.03,2,coat=1) if 'sun' in ex else mat('#e8f4ff',None,.02,alpha=.13,coat=1),.003,loc=(s*.225,-.695+up_*.35,.03+up_),rot=(math.pi/2-up_*.9,0,s*.12),scale=(1.08,.95,1)); tube([(s*.37,-.62+up_*.35,.06+up_),(s*.60,-.35,.07+up_),(s*.63,.02,.06+up_*.6)],.014,fr)
        tube([(-.065,-.672+up_*.35,.05+up_),(0,-.70+up_*.35,.065+up_),(.065,-.672+up_*.35,.05+up_)],.014,fr)
    if 'ear' in ex: [ball(.04,mat('#ffd36a',None,.1,metal=1),loc=(s*.645,-.03,-.24),sub=3) for s in(-1,1)]
    if 'hat' in ex:
        st=mat('#ecd093','#c89e56',.6,18,.5,40,stretch=(1,1,5)); lathe([(1.08,.0),(.98,-.03),(.72,.03),(.665,.08),(.655,.26),(.6,.44),(.4,.53),(0,.52)],st,wob=.02,seg=90,loc=(0,.06,.33),rot=(-.10,0,0)).modifiers.new('s','SOLIDIFY').thickness=.03; lathe([(.68,.075),(.675,.2)],mat('#d8343a' if i==2 else '#24508a',None,.5),sub=1,seg=90,loc=(0,.06,.33),rot=(-.10,0,0)).modifiers.new('s','SOLIDIFY').thickness=.03
        for q in range(5): torus(.72+q*.08,.012,mat('#c89e56',None,.6),loc=(0,.06,.36-.004*q),rot=(-.10,0,0),nv=6)
    if 'chef' in ex:
        w=mat('#ffffff',None,.45,coat=.2); lathe([(.655,.0),(.665,.03),(.655,.30),(.64,.34)],w,seg=80,loc=(0,.06,.36),rot=(-.12,0,.0)).modifiers.new('s','SOLIDIFY').thickness=.04
        lathe([(.67,.03),(.672,.11)],mat('#ff3f86',None,.4),sub=1,seg=80,loc=(0,.06,.36),rot=(-.12,0,0)).modifiers.new('s','SOLIDIFY').thickness=.04
        for k in range(8): a=k*math.tau/8+.2; ball(.33,w,sq=(1,1,.95),loc=(.45*math.cos(a),.12+.40*math.sin(a),.86+.03*(k%2)),sub=4)
        ball(.52,w,sq=(1,1,.72),loc=(0,.12,.98),sub=5)
    headgear(ex,XC,hm,hm2,surf,strands,r)
    if 'cap' in ex:
        cc=XC.get('cap','#e23a2e'); cm=mat(cc,lib._blend(cc,'#101020',.18),.6,8,.15,60); lathe([(.665,.0),(.672,.12),(.62,.32),(.42,.47),(0,.52)],cm,seg=80,loc=(0,.05,.28)); ball(.04,cm,loc=(0,.05,.80),sub=3); o=grid(lambda u,v:((u-.5)*1.12*(1-.25*v*v),-.50-.46*v*math.sin(math.pi*(.12+.76*u))**.6,.34-.09*v-.16*(2*u-1)**2),30,12,cm); o.modifiers.new('s','SOLIDIFY').thickness=.035; cyl(.12,.02,mat('#ffffff',None,.4),loc=(0,-.60,.50),rot=(1.35,0,0))
    e=bpy.data.objects.new('head',None); S().collection.objects.link(e); q=1.2
    for o in list(bpy.data.objects):
        if o.parent is None and o is not e: o.parent=e
    e.scale=(q,)*3; e.location=(0,0,-.72+.72*q-.02)
    # ---- body ----
    bw=1.0+.12*b; cl=mat(sa,None,.7,bump=.12,bscale=45,sheen=.3); 
    def shade(p): return p
    def torso(u,v):
        a=u*math.tau; z=-.74-1.55*v; k=min(1,v*3.6); sh=(.25+.61*bw*math.sin(k*math.pi/2)**.75) if v<.5 else .86*bw*(1-.10*(v-.5)*(1 if b else 1.4)); x=sh*math.copysign(abs(math.cos(a))**.8,math.cos(a)); y=.08+(.24+.20*min(1,v*3))*math.copysign(abs(math.sin(a))**.85,math.sin(a)); f=.02*nz((x*2,y,z*.8),2.4,i)+.018*math.sin(z*7+x*5)*min(1,v*2)*nz((x,y,z),2,3); return (x*(1+f),y*(1+f)-(.10*(1-b)*E3(-((abs(x)-.27)**2/.03+(z+1.42)**2/.04)) if y<0 else 0),z+f*.4)
    body=grid((lambda u,v: torso(u,v*1.5)) if isinstance(pose,dict) else torso,120,70,cl,closeu=True) # Chef Pip moves: a longer jacket, so its end never shows
    if sb:
        m=mat(sa,None,.7,bump=.12,bscale=45,sheen=.31); nt=m.node_tree; N=nt.nodes; w=N.new('ShaderNodeTexWave'); w.bands_direction='Z'; w.inputs['Scale'].default_value=1.6; rp=N.new('ShaderNodeValToRGB'); rp.color_ramp.interpolation='CONSTANT'; rp.color_ramp.elements[0].color=lin(sa); rp.color_ramp.elements[1].color=lin(sb); rp.color_ramp.elements[1].position=.5; tc=N.new('ShaderNodeTexCoord'); nt.links.new(tc.outputs['Object'],w.inputs['Vector']); nt.links.new(w.outputs[0],rp.inputs[0]); nt.links.new(rp.outputs[0],next(n for n in N if n.type=='BSDF_PRINCIPLED').inputs['Base Color']); body.data.materials[0]=m; cl2=m
    else: cl2=cl
    torus(.31+.03*b,.038,mat(sa if not sb else sb,None,.7,bump=.1,bscale=45),loc=(0,.06,-.785),rot=(.16,0,0),nv=12,scale=(1,.92,1))
    if pose and 'chef' in ex: guide_arms(pose,skin,cl)
    elif pose: cust_arms(pose,skin,cl2,bw,b)
    else:
        for s in(-1,1):
            tube([(s*.70*bw,.08,-.98),(s*.88*bw,.04,-1.2),(s*.94*bw,-.02,-1.5)],.215+.02*b,cl2,res=10,taper=lambda q:.9+.2*q); arm=[(s*.93*bw,-.0,-1.4),(s*.96*bw,-.08,-1.85),(s*.86*bw,-.4,-2.12),(s*.48*bw,-.72,-2.1)]; tube(arm,.135+.015*b,skin,res=10,taper=lambda q:1.05-.3*q)
            ball(.15,skin,sq=(1.25,.9,.6),loc=(s*.37*bw,-.78,-2.07),rot=(0,0,-s*.3),sub=4); [tube([(s*(.30-.0)*bw,-.80+k*.075-.09,-2.04),(s*.20*bw,-.83+k*.075-.09,-2.05),(s*.13*bw,-.82+k*.07-.09,-2.1)],.042,skin,res=6) for k in range(4)]
    if mood=='worried': lathe([(0,.0),(.05,.03),(.06,.08),(.03,.15),(0,.2)],mat('#bfe6ff',None,.02,coat=1,alpha=.8),loc=(.44,-.50,.22),seg=24)
    if 'bowtie' in ex: bt=mat(XC['bowtie'],None,.4,coat=.3); [ball(.12,bt,sq=(1.2,.6,.8),loc=(s*.13,-.40,-.95),sub=3) for s in(-1,1)]; ball(.06,bt,loc=(0,-.45,-.95),sub=3)
    if 'kid' in ex:      # smaller, standing on the same floor
        e2=bpy.data.objects.new('kid',None); S().collection.objects.link(e2)
        for o in list(bpy.data.objects):
            if o.parent is None and o is not e2 and o.type!='CAMERA' and o.type!='LIGHT': o.parent=e2
        e2.scale=(.84,)*3; e2.location=(0,0,-.30)
def headgear(ex,XC,hm,hm2,surf,strands,r):
    at=dict(loc=(0,.06,.33),rot=(-.10,0,0)); M=lambda k,d='#d8342e',ro=.55: mat(XC.get(k,d),lib._blend(XC.get(k,d),'#101020',.2),ro,6,.12,40,coat=.15); gold=mat('#ffcf3a','#e8a010',.14,3,metal=.7,coat=1)
    def L_(p,m,**k):
        o=lathe(p,m,seg=90,**{**at,**k}); o.modifiers.new('s','SOLIDIFY').thickness=.03; return o
    if 'hijab' in ex:
        m=M('hijab')
        def sh(u,v):
            a=u*math.tau; op=.74+.12*max(0,-math.cos(a))-.05*abs(math.sin(a)); t=op+(2.75-op)*v; d=Vector((math.sin(t)*math.sin(a)*.98,-math.cos(t),math.sin(t)*math.cos(a)+.02)); p=surf(d,.055+.035*math.sin(min(1,v*5)*math.pi/2)+.012*math.sin(a*5+v*9)); return tuple(p)
        grid(sh,80,40,m,closeu=True); torus(.60,.035,m,loc=(0,-.40,-.02),rot=(math.pi/2,0,0),nv=10,scale=(.82,1.08,1)) if 0 else None
        lathe([(.50,.30),(.56,.16),(.60,.02),(.70,-.12),(.78,-.26),(.70,-.30)],m,wob=.05,ws=3,seg=80,loc=(0,.08,-.72)); ball(.045,gold,loc=(.30,-.52,-.62),sub=3)
    if 'turban' in ex:
        m=M('turban'); c=XC['turban']; m2=mat(lib._blend(c,'#ffffff',.18),c,.5,6,.12,40)
        ball(1,m,sq=(.62,.64,.50),loc=(0,.08,.50),sub=4)
        for k in range(6): torus(.60-.055*k,.115,m if k%2 else m2,loc=(0,.08,.40+.085*k),rot=(-.12,(.26 if k%2 else -.26)*(1-k*.08),0),nu=60,nv=14)
        ball(.09,gold,sq=(1,.5,1.2),loc=(0,-.62,.62),sub=3)
    if 'band' in ex: L_([(.672,.02),(.69,.05),(.69,.15),(.665,.18)],M('band'))
    if 'wrap' in ex:
        m=M('wrap'); lathe([(.675,.0),(.682,.10),(.63,.31),(.43,.47),(0,.53)],m,seg=90,**at); [ball(.10,m,sq=(.7,.7,1.6),loc=(.62+.05*k,.25,.24-.16*k),rot=(0,-.5,0),sub=3) for k in range(2)]
        [ball(.04,mat('#ffffff',None,.5),sq=(1,.5,1),loc=tuple(surf(Vector((math.sin(a)*.75,-1,z)),.05)),sub=2) for a,z in((-.6,.78),(0,.86),(.6,.78),(-.3,1.3),(.35,1.3))]
    if 'beanie' in ex: m=M('beanie'); lathe([(.68,.0),(.70,.14),(.67,.28),(.5,.48),(0,.58)],m,seg=90,**at); w=mat('#ffffff','#e8e4dc',.8,8,.4,30); torus(.685,.075,w,loc=(0,.06,.39),rot=(-.10,0,0),nv=14); ball(.17,w,wob=.12,ws=9,loc=(0,.12,.98),sub=4)
    if 'tophat' in ex:
        m=M('tophat',ro=.35); o=L_([(.98,.06),(.90,.0),(.66,.0)],m); lathe([(.655,.0),(.60,.30),(.63,.74),(.60,.78),(0,.79)],m,seg=90,**at); L_([(.665,.02),(.632,.17)],mat('#e0243a' if XC['tophat']=='#24142e' else '#ffd23f',None,.4))
    if 'cowboy' in ex:
        m=M('cowboy'); o=grid(lambda u,v:((.64+.52*v)*math.cos(u*math.tau),.06+(.64+.40*v)*math.sin(u*math.tau),.37+.24*v*v*abs(math.cos(u*math.tau))**2-.07*v*abs(math.sin(u*math.tau))),90,10,m,closeu=True); o.modifiers.new('s','SOLIDIFY').thickness=.035
        lathe([(.66,.0),(.655,.2),(.60,.42),(.50,.54),(.30,.50),(0,.44)],m,seg=90,loc=(0,.06,.35)); L_([(.672,.03),(.668,.13)],mat('#e8c060',None,.4),loc=(0,.06,.35),rot=(0,0,0))
    if 'beret' in ex: m=M('beret',ro=.75); L_([(.665,.02),(.67,.10)],m); ball(1,m,sq=(.80,.76,.24),loc=(.14,.10,.62),rot=(0,.20,0),sub=5); tube([(.18,.1,.84),(.20,.1,.95)],.03,m)
    if 'witch' in ex:
        m=M('witch'); L_([(1.02,-.02),(.9,-.02),(.68,.05)],m); lathe([(.67,.04),(.60,.2),(.42,.55),(.22,.85),(.02,1.02)],m,seg=80,**at); L_([(.675,.05),(.62,.18)],mat('#ff9a1e',None,.4)); ball(.09,gold,sq=(1,.4,1),loc=(0,-.62,.52),sub=3)
    if 'party' in ex:
        m=M('party',ro=.3); lathe([(.34,.0),(.17,.40),(.0,.80)],m,seg=60,loc=(.10,.0,.72),rot=(-.10,.14,0)); ball(.09,mat('#ffe14d',None,.6),wob=.2,ws=9,loc=(.22,.06,1.50),sub=3)
        [ball(.045,mat(q,None,.3),loc=(.10+.02*k+x,-.30+.07*k,.86+.14*k),sub=2) for k,(x,q) in enumerate(((-.12,'#ffe14d'),(.10,'#ffffff'),(-.02,'#22d4e8'),(.05,'#ffe14d')))]
    if 'crown' in ex:
        lathe([(.50,.0),(.52,.03),(.53,.17),(.51,.17),(.49,.02)],gold,seg=80,sub=1,loc=(0,.06,.62),rot=(-.10,0,0))
        for k in range(9): a=k*math.tau/9-math.pi/2; x,y=.525*math.cos(a),.06+.525*math.sin(a); z=.76-.045*math.sin(a)*-1; lathe([(.13,0),(.0,.22)],gold,seg=20,sub=1,loc=(x,y,z),scale=(1,.45,1) if abs(math.sin(a))>.5 else (.6,.8,1)); ball(.045,mat(['#ff3f6e','#22b8f0','#4cc832'][k%3],None,.05,coat=1),loc=(x,y,z+.23),sub=3)
    if 'phones' in ex:
        m=M('phones',ro=.2); tube([(.76*math.cos(a),.02,.06+.92*math.sin(a)) for a in[.02+k*(math.pi-.04)/24 for k in range(25)]],.055,m)
        for s in(-1,1): cyl(.24,.16,m,.05,loc=(s*.66,.02,-.03),rot=(0,s*math.pi/2,0)); cyl(.13,.02,mat('#ffffff',None,.3,emit=.3),.005,loc=(s*.825,.02,-.03),rot=(0,s*math.pi/2,0))
    if 'flower' in ex: m=M('flower',ro=.4); c=Vector((.52,-.36,.50)); [ball(.10,m,sq=(1,.5,1),loc=tuple(c+Vector((.115*math.cos(a),.02,.115*math.sin(a)))),sub=3) for a in[k*math.tau/6 for k in range(6)]]; ball(.07,mat('#ffe14d',None,.4),loc=tuple(c+Vector((0,-.05,0))),sub=3)
    if 'bow' in ex: m=M('bow',ro=.35); [ball(.17,m,sq=(1.15,.55,.85),loc=(s*.19,-.22,.86),rot=(0,s*.3,0),sub=4) for s in(-1,1)]; ball(.08,m,loc=(0,-.30,.86),sub=3)
    if 'pigtails' in ex:
        for s in(-1,1):
            c=Vector((s*.80,.10,.02)); ball(.21,hm2,sq=(.75,.75,1.35),loc=tuple(c+Vector((0,0,-.12))),sub=4); torus(.09,.045,mat('#ff3f86',None,.3),loc=(s*.66,.10,.20),rot=(0,s*1.0,0),nv=10)
            strands([[(c.x-s*.12+s*(.10*math.sin(t*2.6)+.15*t)+q0*math.cos(a)*math.sin(.25+t*2.7),c.y+q0*math.sin(a)*math.sin(.25+t*2.7),c.z+.20-.62*t) for t in[z/9 for z in range(10)]] for a,q0 in[(r.random()*6.28,.23) for _ in range(420)]],hm,hm2,.013)
    if 'patch' in ex: bk=mat('#1c1a20',None,.4,coat=.4); ball(.20,bk,sq=(1,.35,.95),loc=(.225,-.66,.05),sub=4); tube([tuple(surf(Vector((x,-1.0 if abs(x)<1.2 else -.2,.10+.38*(x if x<0 else x)*-.55+.0)),.03)) for x in(-1.6,-1.0,-.5,0,.4)],.022,bk)
def guide_arms(pose,skin,cl):
    pk=mat('#ff3f86',None,.4,coat=.3)
    for s in(-1,1): tube([(s*.06,-.34,-.86),(s*.20,-.50,-1.06),(s*.26,-.52,-1.22)],.085,pk,res=8,taper=lambda q:.7+.6*q)      # neckerchief
    ball(.10,pk,loc=(0,-.40,-.90),sub=4)
    for z in(-1.32,-1.62,-1.92): [ball(.05,pk,sq=(1,.5,1),loc=(sx*.17,-.42,z),sub=3) for sx in(-1,1)]
    def arm(s,elbow,wrist,kind,up=(0,0,1)):
        E,W=Vector(elbow),Vector(wrist); d=(W-E).normalized(); side=d.cross(Vector((0,-1,0))).normalized(); tube([(s*.66,.08,-.98),(s*.84,.03,-1.12),tuple(E),tuple(E.lerp(W,.55)),tuple(W-d*.04)],.205,cl,res=10,taper=lambda q:1.05-.3*q)
        torus(.155,.045,pk,loc=tuple(W-d*.05),rot=d.to_track_quat('Z','Y').to_euler(),nv=12); side=side*1.4; P=W+d*.21; ball(.215,skin,sq=(1,.62,1.05),loc=tuple(P),rot=d.to_track_quat('Z','Y').to_euler(),sub=4)
        f=lambda o,q,l,r: tube([tuple(P+side*o*.5+d*.04),tuple(P+side*o+d*(.14+l*.7)),tuple(P+side*(o+q)+d*(.14+l*1.4))],r*1.35,skin,res=8)
        if kind=='open': [f(o,o*.55,l,.047) for o,l in((-.125,.22),(-.045,.28),(.04,.27),(.12,.21))]; tube([tuple(P-side*s*.08),tuple(P-side*s*.20+d*.05),tuple(P-side*s*.27+d*.20)],.068,skin,res=8)
        if kind=='point': f(.07*1,.0,.34,.056); [ball(.08,skin,loc=tuple(P+side*o+d*.17+Vector((0,-.07,0))),sub=3) for o in(-.03,-.11)]; tube([tuple(P+side*.08),tuple(P+side*.19+d*.05),tuple(P+side*.20+d*.2)],.068,skin,res=8)
        if kind=='fist': [ball(.092,skin,loc=tuple(P+side*o+d*.13+Vector((0,-.06,0))),sub=3) for o in(-.11,-.04,.04,.11)]
    if isinstance(pose,dict): [arm(s,q[0],q[1],q[2]) for s,q in((-1,pose['L']),(1,pose['R']))]; return
    hip=lambda s:arm(s,(s*1.34,.05,-1.62),(s*.92,-.26,-2.06),'fist')
    if pose=='wave': hip(-1); arm(1,(1.34,-.1,-1.22),(1.40,-.28,-.52),'open')
    if pose=='point': hip(-1); arm(1,(1.10,-.18,-1.42),(1.27,-.46,-1.06),'point')
    if pose=='cheer': [arm(s,(s*1.30,-.05,-1.02),(s*1.36,-.2,-.30),'fist') for s in(-1,1)]
    if pose=='talk': hip(-1); arm(1,(1.18,-.15,-1.62),(1.30,-.52,-1.22),'open')
    if pose=='worry': [arm(s,(s*1.12,-.2,-1.55),(s*.80,-.72,-.98),'open') for s in(-1,1)]
def cust_arms(pose,skin,cl,bw,b):
    """customers' actions: short sleeves, bare arms, cartoon hands"""
    def arm(s,elbow,wrist,kind):
        A,E,W=Vector((s*.70*bw,.08,-.98)),Vector(elbow),Vector(wrist); d=(W-E).normalized(); side=d.cross(Vector((0,-1,0))).normalized()*1.4; q=Vector((s*.86*bw,.04,-1.10)); R=.135+.015*b
        tube([tuple(A),tuple(q),tuple(q.lerp(E,.62))],.215+.02*b,cl,res=10,taper=lambda t:.95+.15*t)
        tube([tuple(q),tuple(q.lerp(E,.6)),tuple(E),tuple(E.lerp(W,.5)),tuple(W+d*.05)],R,skin,res=10,taper=lambda t:1.05-.2*t); P=W+d*.17; ball(.185,skin,sq=(1,.62,1.05),loc=tuple(P),rot=d.to_track_quat('Z','Y').to_euler(),sub=4)
        f=lambda o,k,l,w: tube([tuple(P+side*o*.45+d*.04),tuple(P+side*o*.9+d*(.12+l*.6)),tuple(P+side*(o*.9+k)+d*(.12+l*1.2))],w*1.25,skin,res=8)
        if kind=='open': [f(o,o*.5,l,.045) for o,l in((-.125,.22),(-.045,.28),(.04,.27),(.12,.21))]; tube([tuple(P-side*s*.07),tuple(P-side*s*.18+d*.05),tuple(P-side*s*.24+d*.18)],.062,skin,res=8)
        if kind=='fist': [ball(.082,skin,loc=tuple(P+side*o*.85+d*.11+Vector((0,-.06,0))),sub=3) for o in(-.11,-.04,.04,.11)]
    hip=lambda s:arm(s,(s*1.32,.05,-1.62),(s*.95,-.26,-2.0),'fist')
    if pose=='cheer': [arm(s,(s*1.28,-.05,-.92),(s*1.34,-.2,-.24),'open') for s in(-1,1)]
    if pose=='wave': hip(-1); arm(1,(1.30,-.1,-1.20),(1.36,-.28,-.58),'open')
    if pose=='hold': [arm(s,(s*1.16,-.25,-1.72),(s*.56,-.80,-1.36),'fist') for s in(-1,1)]
    if pose=='fist': hip(-1); arm(1,(1.32,-.2,-1.14),(1.24,-.45,-.46),'fist')
    if pose=='cross': arm(-1,(-1.10,-.16,-1.70),(.16,-.74,-1.56),'fist'); arm(1,(1.10,-.16,-1.60),(-.18,-.86,-1.34),'fist')
    if pose=='shrug': [arm(s,(s*1.10,-.1,-1.66),(s*1.40,-.42,-1.28),'open') for s in(-1,1)]
# ---- Chef Pip acts things out, from the waist up: every move goes from pose A to pose B ----
#  lean: to the side, bend: forward, turn: around; hip: (x, z) of the waist; head: (side, nod); L, R: (elbow, wrist, hand)
HIP=((1.34,.05,-1.62),(.92,-.26,-2.06),'fist')
m_=lambda q:tuple((-p[0],p[1],p[2]) if k<2 else p for k,p in enumerate(q))
MOVES=dict(
 talk=('happy',dict(lean=-.05,head=(-.06,0),R=((1.18,-.15,-1.62),(1.30,-.52,-1.22),'open'),L=m_(HIP)),
               dict(lean=.06,hip=(.05,-.08),head=(.08,.04),R=((1.30,-.15,-1.45),(1.52,-.42,-.95),'open'),L=m_(((1.28,-.12,-1.55),(1.45,-.45,-1.10),'open')))),
 wave=('happy',dict(lean=-.10,hip=(.08,0),head=(-.10,0),R=((1.32,-.1,-1.16),(1.12,-.28,-.50),'open'),L=m_(HIP)),
               dict(lean=.10,hip=(-.08,0),head=(.10,0),R=((1.36,-.1,-1.10),(1.66,-.28,-.56),'open'),L=m_(HIP))),
 point=('happy',dict(lean=-.06,hip=(-.06,-.04),head=(.04,0),R=((1.08,-.22,-1.50),(1.14,-.55,-1.16),'point'),L=m_(HIP)),
               dict(lean=.20,hip=(.20,-.12),head=(-.06,.04),R=((1.30,-.20,-1.28),(1.72,-.38,-1.08),'point'),L=m_(((1.30,.15,-1.45),(1.42,.05,-.98),'open')))),
 tap=('happy',dict(lean=-.08,hip=(0,.05),head=(.04,-.05),R=((1.28,-.2,-1.06),(1.24,-.45,-.52),'point'),L=m_(HIP)),
              dict(lean=.08,bend=.24,hip=(.04,-.16),head=(0,.12),R=((1.30,-.35,-1.02),(1.26,-.85,-1.36),'point'),L=m_(HIP))),
 drag=('happy',dict(lean=-.22,hip=(-.24,-.16),head=(.10,.08),turn=-.25,R=((.72,-.62,-1.50),(.02,-1.0,-1.62),'fist'),L=m_(((1.30,.1,-1.50),(1.44,.0,-1.05),'open'))),
               dict(lean=.22,hip=(.26,-.10),head=(-.08,0),turn=.15,R=((1.32,-.28,-1.34),(1.74,-.52,-1.10),'fist'),L=m_(HIP))),
 wait=('ok',dict(lean=-.03,head=(-.08,.02),R=((.98,-.42,-1.70),(.52,-.82,-1.16),'fist'),L=m_(((1.02,-.32,-1.68),(.34,-.80,-1.80),'fist'))),
             dict(lean=.04,hip=(-.06,0),head=(.10,-.03),R=((.98,-.42,-1.70),(.54,-.82,-1.14),'fist'),L=m_(((1.02,-.32,-1.68),(.34,-.80,-1.80),'fist')))),
 cheer=('happy',dict(bend=.14,hip=(0,-.34),head=(0,.06),R=((1.30,-.1,-1.58),(1.24,-.42,-1.08),'fist'),L=m_(((1.30,-.1,-1.58),(1.24,-.42,-1.08),'fist'))),
               dict(hip=(0,.10),head=(0,-.08),R=((1.28,-.05,-1.00),(1.40,-.2,-.34),'open'),L=m_(((1.28,-.05,-1.00),(1.40,-.2,-.34),'open')))),
 worry=('worried',dict(lean=-.08,hip=(.05,-.06),head=(-.10,.06),R=((1.12,-.2,-1.55),(.84,-.72,-1.00),'open'),L=m_(((1.12,-.2,-1.55),(.84,-.72,-1.00),'open'))),
                  dict(lean=.08,hip=(-.05,-.14),head=(.10,.06),R=((1.14,-.2,-1.48),(.86,-.72,-.90),'open'),L=m_(((1.14,-.2,-1.48),(.86,-.72,-.90),'open')))))
def chef(move,p):
    mood,A,B=MOVES[move]; z2=(0,0); get=lambda k,d:(A.get(k,d),B.get(k,d)); mix=lambda a,b: a+(b-a)*p if not isinstance(a,tuple) else tuple(mix(x,y) for x,y in zip(a,b))
    num=lambda k,d=0.: mix(*get(k,d)); side=lambda k:(mix(A[k][0],B[k][0]),mix(A[k][1],B[k][1]),(A if p<.5 else B)[k][2])
    L,R=side('L'),side('R'); person(12,mood,dict(L=L,R=R)); hx,hz=num('hip',z2); hs,hn=num('head',z2)
    he=bpy.data.objects['head']; he.rotation_euler=(hn,hs,0); he.location=(he.location.x+hs*.35,he.location.y-hn*.3,he.location.z)
    top=bpy.data.objects.new('top',None); S().collection.objects.link(top); piv=Vector((0,.08,-2.2))
    for o in list(bpy.data.objects):
        if o.parent is None and o is not top and o.type not in('CAMERA','LIGHT'): o.parent=top; o.location-=piv
    top.location=piv+Vector((hx,0,hz)); top.rotation_euler=(num('bend'),num('lean'),num('turn'))
    bpy.context.view_layer.update()
def light_person():
    ibl(.85,2.2,.3,rot=(58,0,-38)); area((2.5,4,3),1.6,260,(1,.92,.78),(0,0,0)); area((-3,4,2.4),1.4,150,(.9,.95,1),(0,0,-.2))
# ================= beach =================
def nodes(m): nt=m.node_tree; b=next(n for n in nt.nodes if n.type=='BSDF_PRINCIPLED'); return nt,nt.nodes,nt.links,b
def sky(fever=False,strength=1.0):
    nt=S().world.node_tree; nt.nodes.clear(); N=nt.nodes; L=nt.links; tc=N.new('ShaderNodeTexCoord'); sp=N.new('ShaderNodeSeparateXYZ'); L.new(tc.outputs['Generated'],sp.inputs[0])
    r=N.new('ShaderNodeValToRGB'); e=r.color_ramp.elements; e[0].position=0; e[0].color=lin('#cdeafb'); e[1].position=.55; e[1].color=lin('#1c6fc8'); k=e.new(.1); k.color=lin('#8fcdf4'); k=e.new(.25); k.color=lin('#4a9fe6'); L.new(sp.outputs[2],r.inputs[0])
    # clouds: noise on a flat layer overhead
    mx=N.new('ShaderNodeMath'); mx.operation='ADD'; mx.inputs[1].default_value=.09; L.new(sp.outputs[2],mx.inputs[0]); dv=N.new('ShaderNodeVectorMath'); dv.operation='DIVIDE'; cb=N.new('ShaderNodeCombineXYZ'); [L.new(mx.outputs[0],cb.inputs[i]) for i in range(3)]; L.new(tc.outputs['Generated'],dv.inputs[0]); L.new(cb.outputs[0],dv.inputs[1])
    def cl(off,lo,hi):
        mp=N.new('ShaderNodeMapping'); mp.inputs['Location'].default_value=off; mp.inputs['Scale'].default_value=(.62,.5,0); L.new(dv.outputs[0],mp.inputs[0]); n=N.new('ShaderNodeTexNoise'); n.inputs['Scale'].default_value=.95; n.inputs['Detail'].default_value=12; n.inputs['Roughness'].default_value=.56; n.inputs['Distortion'].default_value=.25; L.new(mp.outputs[0],n.inputs[0]); q=N.new('ShaderNodeValToRGB'); q.color_ramp.elements[0].position=lo; q.color_ramp.elements[1].position=hi; L.new(n.outputs[0],q.inputs[0]); return q
    a=cl((3.1,1.2,0),.52,.68); s=cl((3.02,1.32,0),.5,.85); cc=N.new('ShaderNodeMix'); cc.data_type='RGBA'; cc.inputs[6].default_value=(1,1,1,1); cc.inputs[7].default_value=lin('#b4c4d8'); L.new(s.outputs[0],cc.inputs[0]); m=N.new('ShaderNodeMix'); m.data_type='RGBA'; L.new(a.outputs[0],m.inputs[0]); L.new(r.outputs[0],m.inputs[6]); L.new(cc.outputs[2],m.inputs[7]); bg=N.new('ShaderNodeBackground'); bg.inputs[1].default_value=strength; L.new(m.outputs[2],bg.inputs[0]); o=N.new('ShaderNodeOutputWorld'); L.new(bg.outputs[0],o.inputs[0])
def ramp_by(m,axis,stops,noise_amt=0,nscale=.3):
    nt,N,L,b=nodes(m); g=N.new('ShaderNodeNewGeometry'); sp=N.new('ShaderNodeSeparateXYZ'); L.new(g.outputs['Position'],sp.inputs[0]); mr=N.new('ShaderNodeMapRange'); lo,hi=stops[0][0],stops[-1][0]; mr.inputs[1].default_value=lo; mr.inputs[2].default_value=hi; src=sp.outputs[axis]
    if noise_amt: n=N.new('ShaderNodeTexNoise'); n.inputs['Scale'].default_value=nscale; n.inputs['Detail'].default_value=6; L.new(g.outputs['Position'],n.inputs[0]); ma=N.new('ShaderNodeMath'); ma.operation='MULTIPLY_ADD'; ma.inputs[1].default_value=noise_amt; L.new(n.outputs[0],ma.inputs[0]); L.new(src,ma.inputs[2]); src=ma.outputs[0]
    L.new(src,mr.inputs[0]); r=N.new('ShaderNodeValToRGB'); e=r.color_ramp.elements; e[0].color=lin(stops[0][1]); e[1].color=lin(stops[-1][1])
    for p,c in stops[1:-1]: e.new((p-lo)/(hi-lo)).color=lin(c)
    L.new(mr.outputs[0],r.inputs[0]); L.new(r.outputs[0],b.inputs['Base Color'])
def palm(x,y,h,lean,seed,s=1):
    r=random.Random(seed); P=[(x+lean*(t/12)**1.7,y,h*t/12) for t in range(13)]; tube(P,.17*s,mat('#9a7850','#5e4428',.8,3,.8,9,stretch=(1,1,5)),taper=lambda q:1.25-.5*q+.12*math.sin(q*95)); T=Vector(P[-1]); g=mat('#4f9e2c','#2a6a14',.32,1.5,sss=.15,coat=.35); g2=mat('#8ab83a','#4f8a20',.35,1.5,sss=.15,coat=.3)
    for k in range(20):
        a=k*math.tau/20*2.62+r.random()*.3; l=(2.1+r.random()*.7)*s; el=.75-.055*k+r.random()*.2; V=[];Fc=[]; pts=[]
        for q in range(19): u=q/18; d=l*u; pts.append(T+Vector((math.cos(a)*d*(1-.12*u),math.sin(a)*d*(1-.12*u),math.sin(el)*d-1.05*s*u**2.1*l*.55)))
        tube(pts,.022*s,g2)
        for q in range(1,18):
            u=q/18; t=(pts[q+1]-pts[q-1]).normalized(); side=t.cross(Vector((0,0,1))).normalized(); ll=(.62*math.sin(math.pi*min(1,.12+u*.88))**.7)*s
            for sg in(-1,1):
                for sub in(0,.5): b0=pts[q]+t*sub*l/18; tipp=b0+side*sg*ll*(.85+r.random()*.2)+t*ll*.55-Vector((0,0,ll*(.38+r.random()*.25))); mid=(b0+tipp)/2+Vector((0,0,.05*s)); w=t*.034*s; n=len(V); V+=[b0-w,b0+w,mid+w*1.1,tipp,mid-w*1.1]; Fc.append((n,n+1,n+2,n+3,n+4))
        mesh(V,Fc,g if k%4 else g2,smooth=False)
    [ball(.15*s,mat('#7a5428','#4a3014',.5,5,.3),sq=(1,1,1.2),loc=T+Vector((.2*s*math.cos(q*1.3),.2*s*math.sin(q*1.3),-.15*s)),sub=3) for q in range(5)]
def umbrella(x,y,c,z=0,s=1,tilt=.12):
    def f():
        tube([(0,0,-.3),(0,0,2.5)],.035,mat('#f4f0e8',None,.3,coat=.5)); a_=mat(c,None,.55,sss=.2); w=mat('#fdfaf2',None,.55,sss=.2)
        for k in range(8):
            def fn(u,v): a=(k+u)*math.tau/8; q=1.45*v; sag=1-.07*math.sin(u*math.pi)*v; return (q*sag*math.cos(a),q*sag*math.sin(a),2.5-.62*v**1.8-.05*math.sin(u*math.pi)*v)
            grid(fn,10,12,a_ if k%2 else w).modifiers.new('s','SOLIDIFY').thickness=.012
            grid(lambda u,v:(1.45*(1-.07*math.sin(u*math.pi))*math.cos((k+u)*math.tau/8),1.45*(1-.07*math.sin(u*math.pi))*math.sin((k+u)*math.tau/8),1.88-.05*math.sin(u*math.pi)-.16*v*(.7+.3*abs(math.sin(u*math.pi*3)))),14,3,a_ if k%2 else w)
        ball(.05,w,loc=(0,0,2.54),sub=3)
    join_under(f,(x,y,z),(tilt,tilt*.6,x),s)
def lounger(x,y,c,rz,z=0,s=1):
    def f():
        w=WOOD('#c89a62','#9a6c3a'); [tube([(sx*.33,-1,.32),(sx*.33,.35,.32),(sx*.33,.95,.78)],.035,w,smooth=False) for sx in(-1,1)]; [tube([(sx*.33,yy,.32),(sx*.33,yy,0)],.03,w) for sx in(-1,1) for yy in(-.85,.3)]
        def cu(u,v): yy=-1+1.95*v; zz=.38+max(0,yy-.35)*.76; return ((u-.5)*.72,yy,zz+.02*math.sin(v*40))
        grid(cu,8,60,mat(c,None,.7,bump=.2,bscale=30)).modifiers.new('s','SOLIDIFY').thickness=.08; ball(.2,mat('#ffffff',None,.7),sq=(1.4,.8,.45),loc=(0,.78,.78),rot=(.65,0,0),sub=3)
    join_under(f,(x,y,z),(0,0,rz),s)
def beach(j):
    s=S(); s.render.film_transparent=False; sky(); SH=25.5
    sun=bpy.data.lights.new('s','SUN'); sun.energy=4.2; sun.angle=.02; sun.color=(1,.93,.8); so=bpy.data.objects.new('s',sun); s.collection.objects.link(so); so.rotation_euler=(math.radians(52),0,math.radians(-52))
    def sf(u,v): x,y=(u-.5)*90,3+(v**1.6)*32; return (x,y,.16*nz((x,y,0),.35)+.05*nz((x,y,2),1.6)-.075*max(0,y-19)**1.05*.9)
    sm=mat('#f3dcae','#dcb878',.85,.9,.9,28,contrast=.8); grid(sf,420,300,sm); ramp_by(sm,1,[(3,'#f2d9a6'),(20.5,'#efd29a'),(23.3,'#cda266'),(26,'#b88c54')],1.6,.5)
    r=random.Random(5); [ball(.05+.05*r.random(),mat(r.choice(['#fff3e6','#f0b8a0','#e8d2b8','#c8a890']),None,.35,coat=.5),sq=(1.2,.8,.5),loc=(x,y,.12*nz((x,y,0),.35)+.05),rot=(0,0,r.random()*6),sub=2) for x,y in[((r.random()-.5)*2*(d*.75),d) for d in[7+r.random()*12 for _ in range(26)]]]
    def wf(u,v): x=(u-.5)*(120+900*v*v); y=18.5+(v**3)*900; k=max(0,1-y/160); return (x,y,-.06+k*(.10*nz((x,y,0),.22)+.05*nz((x,y,1),.7)+.04*math.sin((y+2.4*nz((x,0,0),.14))*1.25)*E3(-((y-29)/6)**2)))
    wm=mat('#1a8fb8',None,.06,bump=.55,bscale=1.6,ior=1.33); w=grid(wf,420,420,wm); ramp_by(wm,1,[(20,'#bfeee0'),(26,'#7fe0d0'),(34,'#2fc0c4'),(60,'#1290b8'),(130,'#0c62a0')],3.5,.12)
    nt,N,L,b=nodes(wm); col=b.inputs['Base Color'].links[0].from_socket; g=N.new('ShaderNodeNewGeometry'); sp=N.new('ShaderNodeSeparateXYZ'); L.new(g.outputs['Position'],sp.inputs[0]); n=N.new('ShaderNodeTexNoise'); n.inputs['Scale'].default_value=1.1; n.inputs['Detail'].default_value=9; mp=N.new('ShaderNodeMapping'); mp.inputs['Scale'].default_value=(.45,1.3,1); L.new(g.outputs['Position'],mp.inputs[0]); L.new(mp.outputs[0],n.inputs[0])
    # foam: bands near the shore broken up by noise
    wv=N.new('ShaderNodeMath'); wv.operation='MULTIPLY_ADD'; wv.inputs[1].default_value=5.5; L.new(n.outputs[0],wv.inputs[0]); L.new(sp.outputs[1],wv.inputs[2]); fr=N.new('ShaderNodeValToRGB'); e=fr.color_ramp.elements; e[0].position=0; e[0].color=(1,1,1,1); e[1].position=1; e[1].color=(0,0,0,1)
    for p,c in((.17,.95),(.2,.12),(.33,.05),(.37,.75),(.40,.08),(.62,.0),(.655,.5),(.68,0)): e.new(p).color=(c,c,c,1)
    mr=N.new('ShaderNodeMapRange'); mr.inputs[1].default_value=26.3; mr.inputs[2].default_value=48; L.new(wv.outputs[0],mr.inputs[0]); L.new(mr.outputs[0],fr.inputs[0]); mix=N.new('ShaderNodeMix'); mix.data_type='RGBA'; L.new(fr.outputs[0],mix.inputs[0]); L.new(col,mix.inputs[6]); mix.inputs[7].default_value=(1,1,1,1); L.new(mix.outputs[2],b.inputs['Base Color'])
    # islands and boats
    for x,y,wd,ht,c in((-190,560,150,46,('#5f9a78','#3c7460')),(-90,640,110,28,('#7fb0a4','#5f9490')),(230,700,170,34,('#8fbcc0','#74a6b0'))): grid(lambda u,v:(x+(u-.5)*wd*2,y+(v-.5)*60,ht*max(0,1-(2*u-1)**2)*max(0,1-(2*v-1)**2)*(.75+.7*nz((u*5,v*2,x),1.3))-1),90,30,mat(*c,.95,.06,bscale=.3,bump=.5))
    for x,y,q in((-5,120,1.3),(24,190,1.6)):
        ball(1,mat('#ffffff',None,.3,coat=.8),sq=(3.2*q,1*q,.7*q),loc=(x,y,.3)); mesh([(x-.2*q,y,1*q),(x-.2*q,y,9*q),(x+3.6*q,y-.3,1.3*q)],[(0,1,2)],mat('#ffffff',None,.8)); mesh([(x-.5*q,y,1.2*q),(x-.5*q,y,7.5*q),(x-2.8*q,y-.2,1.4*q)],[(0,1,2)],mat('#ff6a4a',None,.8)); tube([(x-.3*q,y,0),(x-.3*q,y,9.4*q)],.09*q,mat('#8a5a30',None,.5))
    tall=j['h']>300
    for x,y,c in((-10.6,17.5,'#e8402e'),(-3.6,19.2,'#1f8ad8'),(4.4,18.3,'#ffb61e'),(11.4,19.6,'#2fa65a')): umbrella(x,y,c,0,1.15); lounger(x+1.5,y-.7,c,2.5+.1*x%1,.05); lounger(x-1.4,y-.8,c,3.7,.05)
    if tall: palm(-6.6,9.5,5.2,1.0,2,1.0); palm(7.0,10,5.0,-.9,5,1.0); palm(-10.5,14,6,-.8,8,1.1)
    else: palm(-9.0,12.4,4.0,.9,2,.95); palm(9.3,12.6,3.9,-.9,5,.95)
    [ball(.35+.3*r.random(),mat('#b0a494','#7c7064',.8,3,.8,8),wob=.35,seed=k,loc=(x,y,.05),sub=4) for k,(x,y) in enumerate([(-13,20),(-12.3,20.6),(13.6,18),(14.4,18.7)])]
    ball(.27,mat('#ffffff',None,.25,coat=.8),loc=(1.0,13.5,.3)); [ball(.272,mat(c,None,.25,coat=.8),sq=(.32,1,1),loc=(1.0,13.5,.3),rot=(0,0,a),sub=4) for a,c in((.5,'#ff3b3b'),(1.55,'#2a8ae8'),(2.6,'#ffd21f'))]
    c=bpy.data.cameras.new('c'); o=bpy.data.objects.new('c',c); s.collection.objects.link(o); s.camera=o; c.sensor_width=36; c.lens=18/math.tan(math.radians(37.5)); o.location=(0,0,2.2); o.rotation_euler=(math.pi/2,0,0); c.clip_end=5000; c.shift_y=-(.06*j['h']/960); q=j.get('res',2); s.render.resolution_x=int(960*q); s.render.resolution_y=int(j['h']*q)
# ================= map =================
def sea(j):
    s=S(); s.render.film_transparent=False; world(1,'#d8efff','#9fd0ea'); wm=mat('#0f8fc4',None,.07,bump=.5,bscale=1.1,ior=1.33); W=22
    grid(lambda u,v:((u-.5)*W,(v-.5)*26,.13*nz(((u-.5)*W,(v-.5)*26,0),.8)+.05*nz(((u-.5)*W,(v-.5)*26,1),2.1)),260,260,wm); ramp_by(wm,1,[(-11,'#0a6eb0'),(-2,'#1290c8'),(11,'#35c0dc')],7,.22); camera(960,540,.5,j.get('res',2))
def island(j):
    c=j['color']; r=random.Random(j['id']); studio(1.7,1.3)
    lathe([(2.72,-.12),(2.5,.02),(2.2,.13),(1.6,.2),(0,.24)],mat('#f8e2ac','#e2bd78',.85,2.5,.6,20),wob=.07,ws=.9,seg=110,seed=len(j['id'])); 
    lathe([(2.95,-.13),(2.62,-.06),(2.3,-.02)],mat('#5fe4dc',None,.05,alpha=.55,coat=1),wob=.07,ws=.9,seg=110,seed=len(j['id'])); lathe([(2.69,-.05),(2.60,-.02),(2.52,-.04)],mat('#ffffff',None,.6,alpha=.85),wob=.09,ws=1.4,seg=140,seed=len(j['id']))
    ball(1,mat('#6fb83a','#3f8a1e',.8,3,.8,22),sq=(1.75,1.35,.36),wob=.1,loc=(-.1,.35,.1)); gm=mat('#7cc846','#4c9a24',.6,4)
    P=[]
    for x,y in scatter(260,1.5,.05,4): x-=.1; y=y*.75+.35; z=.1+.36*math.sqrt(max(0,1-((x+.1)/1.75)**2-((y-.35)/1.35)**2)); P.append([(x,y,z-.02),(x+(r.random()-.5)*.05,y,z+.08+.06*r.random())])
    tube(P,.012,gm,smooth=False,res=1,taper=lambda q:1-.8*q)
    z=.4; wall=mat('#fff4de','#f0dfbe',.6,3,.15,20); box((1.7,1.1,1.05),wall,.04,loc=(0,.35,z+.5)); wd=WOOD('#a8703c','#74451e')
    [box((.09,.09,1.1),wd,.02,loc=(sx*.86,.35+sy*.55,z+.52)) for sx in(-1,1) for sy in(-1,1)]; box((1.95,1.35,.1),wd,.03,loc=(0,.33,z-.03)); box((1.55,.02,.62),mat('#3a2010','#24120a',.6,3),.01,loc=(0,-.205,z+.62)); box((1.75,.34,.07),wd,.02,loc=(0,-.32,z+.3))
    rm=mat(c,None,.38,2,coat=.5); 
    for sg in(-1,1):
        for row in range(6):
            for k in range(10): t=row/6; yy=.35+sg*(.92-t*.92); zz=z+1.02+t*.74; box((.225,.19,.05),mat(c,None,.35+.1*(k%3),coat=.4) if (row+k)%2 else mat(c,None,.5,coat=.2),.02,loc=(-1.02+k*.227,yy,zz+.02*(k%2)),rot=(-sg*.69,0,0))
    [mesh([(sx*.9,-.2,z+1.02),(sx*.9,.9,z+1.02),(sx*.9,.35,z+1.55)],[(0,1,2)],wall,smooth=False) for sx in(-1,1)]; tube([(-1.12,.35,z+1.78),(1.12,.35,z+1.78)],.06,mat(c,None,.3,coat=.6))
    for k in range(9): grid(lambda u,v:(-.88+(k+u)*.1955,-.25-.42*v,z+1.0-.2*v+.03*math.sin(u*3.14)),6,8,mat('#ffffff' if k%2 else c,None,.6,sss=.1)).modifiers.new('s','SOLIDIFY').thickness=.015
    palm(1.55,.75,1.9,.35,len(j['id'])+3,.42); palm(-1.65,.9,1.6,-.3,len(j['id'])+9,.38)
    [ball(.13+.12*r.random(),mat('#a89c8c','#746a5e',.8,4,.8,9),wob=.35,seed=k,loc=(2.25*math.cos(a),1.95*math.sin(a),.05),sub=3) for k,a in enumerate([.2,.33,2.8,3.95,5.6])]
    [box((.34,.09,.05),wd,.01,loc=(-.0,-1.55-k*.105,.16)) for k in range(11)]; [tube([(sx*.15,-1.6-k*.5,.15),(sx*.15,-1.6-k*.5,-.2)],.03,wd) for sx in(-1,1) for k in range(3)]; [ball(.05,mat(q,None,.5),loc=(x,y,.42),sub=2) for x,y,q in[(-1.2+.13*k,-.35-.05*(k%3),r.choice(['#ff5a8a','#ffd21f','#ffffff','#b06aff'])) for k in range(6)]+[(1.05+.09*k,-.2-.06*(k%2),r.choice(['#ff5a8a','#ffd21f','#ffffff'])) for k in range(4)]]
    camera(320,250,.64,j.get('res',2)); 
def do(j):
    k=j['k']
    if k=='person':
        o=j.get('pose'); person(j['i'],j['mood'],o); light_person(); camera(*((210,212,98/212) if o else (150,206,92/206)),j.get('res',2),math.radians(6))
    if k=='guide': person(12,j['mood'],j['pose']); light_person(); camera(210,212,98/212,j.get('res',2),math.radians(6))
    if k=='chef': chef(j['move'],j['p']); light_person(); camera(300,236,116/236,j.get('res',1.7),math.radians(6))
    if k=='beach': beach(j)
    if k=='sea': sea(j)
    if k=='island': island(j)
