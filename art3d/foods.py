from lib import *
# ================= materials =================
BUN=lambda c=1: mat('#e0943c','#a8541a',.32,2.2,.12,14,sss=.25,coat=.35,cr=.2)
CRUMB=lambda: mat('#f2d7a0','#e6bf7c',.7,9,.35,22,sss=.3)
def cooked(raw1,raw2,d1,d2,c,**k): return mat(*( (raw1,raw2) if c==0 else (d1,d2)),**k)
CHEESE=lambda: mat('#ffb41e','#ffa305',.28,3,sss=.35,coat=.4)
LEAF=lambda: mat('#6cc42c','#2f8a16',.35,5,.25,9,sss=.3,coat=.3)
CREAM=lambda: mat('#fffaf0','#f6ecd9',.32,3,sss=.4,coat=.25)
CHOC=lambda: mat('#3c1a0b','#2a1006',.14,2,coat=.9)
OIL=lambda: mat('#e8a41c',None,.05,coat=1,sss=.2)
STEEL=lambda r=.24: mat('#c9ced4','#aeb5bd',r,6,.03,60,metal=1,stretch=(1,14,1))
IRON=lambda: mat('#26282c','#17181b',.42,7,.25,40,metal=.6)
WOOD=lambda a='#a8693a',b='#6e3c1a': mat(a,b,.38,2.2,.12,8,coat=.35,cr=.18,stretch=(1,9,9),contrast=.7)
CERAMIC=lambda c='#f6f7f9': mat(c,None,.12,coat=1,cr=.03)
# ================= topping pieces: piece(id) builds ONE at origin, sitting on z=0 =================
def ruffle(r,m,h=.07,seed=1,waves=11,**k):
    def fn(u,v):
        a=u*math.tau; q=v*r*(1+.09*math.sin(a*5+seed)); e=v**4
        return (q*math.cos(a),q*math.sin(a),h*e*math.sin(a*waves+seed)+h*.6*e*math.sin(a*(waves*2+3)+seed*2)+.02*nz((q*math.cos(a),q*math.sin(a),0),4,seed))
    return grid(fn,150,16,m,closeu=True,**k)
def disc_slice(r,h,rim,flesh,seeds=None,segs=6,rimw=.03):
    cyl(r,h,rim,bevel=min(.02,h/3)); cyl(r-rimw,h+.004,flesh,bevel=.004)
def citrus(rim,flesh,r=.2):
    cyl(r,.05,mat(rim,None,.35,bump=.1,bscale=30,coat=.4)); cyl(r-.018,.053,mat('#fffbe0',None,.5,sss=.3),bevel=.004)
    for i in range(8):
        a=i*math.tau/8; pts=[(.02,0),(r-.04,-.33),(r-.03,0),(r-.04,.33)]
        v=[(d*math.cos(a+g),d*math.sin(a+g),.062) for d,g in pts]; o=mesh(v,[(0,1,2,3)],mat(flesh,None,.12,sss=.5,coat=1,bump=.3,bscale=25)); sm=o.modifiers.new('s','SOLIDIFY'); sm.thickness=.02
def swirl(m,r=.2,h=.3,turns=3.2,t=.085):
    n=70; tube([(r*(1-i/n)**.8*math.cos(i/n*turns*math.tau),r*(1-i/n)**.8*math.sin(i/n*turns*math.tau),t*.7+h*(i/n)) for i in range(n+1)],t,m,taper=lambda q:1-.75*q**2)
def bowlet(m,r=.24,chunks=None):
    lathe([(0,0),(.6*r,0),(.72*r,.02),(1.0*r,.16),(1.06*r,.18),(1.0*r,.175),(.9*r,.13),(0,.12)],CERAMIC(),seg=40)
    lathe([(0,.165),(.5*r,.16),(.93*r,.15)],m,seg=40)
def leaf(m,l=.26,w=.1,curl=.05):
    def fn(u,v): 
        x=(u-.0)*l; hw=w*math.sin(math.pi*min(1,u**.75))*(1); y=(v-.5)*2*hw; return (x-l/2,y,.03+curl*math.sin(u*3)+abs(v-.5)*.09)
    return grid(fn,18,9,m)
def p_cheese(): o=box((.4,.4,.035),CHEESE(),.012,loc=(0,0,.03)); 
def p_lettuce(): ruffle(.24,LEAF(),.06,R.random()*9,7,loc=(0,0,.05))
def p_tomato(r=.22):
    cyl(r,.06,mat('#d8200f','#b81208',.12,4,coat=1)); cyl(r*.88,.064,mat('#f2543a','#e03a22',.14,7,sss=.4,coat=1),bevel=.004)
    for i in range(5):
        a=i*math.tau/5; ball(r*.2,mat('#ffa04a','#e8582a',.08,16,.4,30,sss=.4,coat=1),sq=(1.25,.75,.18),loc=(r*.55*math.cos(a),r*.55*math.sin(a),.062),rot=(0,0,a),sub=3)
def p_onion():
    for q,c in((.2,'#b04cc0'),(.15,'#fff4fb'),(.095,'#e2a6e6')): torus(q,.027,mat(c,None,.16,coat=.8),sq=1.5,nv=12,loc=(0,0,.04))
def p_pepperoni(): lathe([(0,.02),(.12,.02),(.17,.045),(.19,.05),(.2,.03),(.19,0)],mat('#c2240f','#8a1006',.2,22,.3,30,coat=.8,sss=.15),seg=36)
def p_mushroom():
    pts=[(-.17,.0),(-.15,.09),(-.07,.16),(.07,.16),(.15,.09),(.17,0),(.12,-.03),(.045,-.03),(.05,-.15),(-.05,-.15),(-.045,-.03),(-.12,-.03)]
    n=len(pts); o=mesh([(x,y,0) for x,y in pts]+[(x,y,.05) for x,y in pts],[tuple(range(n)),tuple(range(n,2*n))]+[(i,(i+1)%n,(i+1)%n+n,i+n) for i in range(n)],mat('#f0dfc2','#d2b48c',.4,6,.1,sss=.3,coat=.3),smooth=False); b=o.modifiers.new('b','BEVEL'); b.width=.015; b.segments=2
    tube([(x,y,.05) for x,y in pts[:6]],.016,mat('#8a5a34',None,.4)); tube([(-.1,-.0,.053),(0,.03,.053),(.1,0,.053)],.012,mat('#7a5236',None,.5))
def p_olive(): torus(.095,.05,mat('#1d1a20','#0c0a0d',.12,3,coat=1),loc=(0,0,.05),nu=32,nv=14)
def dice(m,n,rad,s,z=0,seed=1):
    r=random.Random(seed)
    for x,y in scatter(n,rad,s*.8,seed): box((s,s,s*.8),m,s*.2,loc=(x,y,z+s*.4+r.random()*s*.5),rot=(r.random(),r.random(),r.random()*3))
def p_salsa():
    ball(.2,mat('#c81e0c','#a01206',.12,5,.4,12,coat=1,sss=.2),sq=(1,.9,.4),wob=.3,loc=(0,0,.05)); dice(mat('#e83a20',None,.12,coat=1,sss=.3),7,.16,.08,.08); dice(mat('#fff2f0',None,.2,coat=.6),4,.14,.05,.12,5); dice(mat('#3c9a26',None,.3),4,.14,.045,.13,9)
def p_guac():
    ball(.2,mat('#9cc43c','#6a9a22',.3,6,.6,14,sss=.3,coat=.4),sq=(1,.9,.55),wob=.35,ws=4,loc=(0,0,.06)); dice(mat('#d8361c',None,.2,coat=.6),3,.12,.05,.12,4); dice(mat('#3c7a1c',None,.3),5,.13,.04,.13,8)
def p_sourcream(): swirl(CREAM(),.12,.17,2.2,.075)
def p_egg():
    ball(.2,mat('#fffdf6','#f2e6d0',.18,2,sss=.4,coat=.7),sq=(.82,1.08,.6),loc=(0,0,.06)); cyl(.165,.02,mat('#fffef8',None,.16,sss=.4,coat=.8),loc=(0,0,.166),scale=(.82,1.08,1)); ball(.1,mat('#ff9a0a','#ff7a00',.08,3,sss=.5,coat=1),sq=(1,1,.42),loc=(0,.01,.18))
def p_nori(): grid(lambda u,v:((u-.5)*.36,(v-.5)*.5,.03+.03*math.sin(u*4)),10,10,mat('#12291a','#0a1710',.35,18,.5,30,coat=.35))
def p_pork():
    cyl(.22,.055,mat('#8a4422','#5e2a12',.25,6,coat=.7),sq=.9); lathe([(0,.058),(.2,.058)],mat('#f0c4a4','#c07a56',.2,7,.15,12,sss=.4,coat=.8,contrast=.35),seg=32,sub=1,scale=(1,.9,1))
    tube([(.02+.13*i/40*math.cos(i*.32),(.02+.12*i/40)*math.sin(i*.32),.062) for i in range(41)],.012,mat('#fbe6d6',None,.15,coat=1,sss=.4))
def p_chocolate(): 
    box((.38,.3,.07),mat('#4a2110','#351509',.2,3,coat=.7),.015,loc=(0,0,.035))
    for x in(-.12,0,.12):
        for y in(-.07,.07): box((.1,.12,.03),mat('#4a2110','#351509',.2,3,coat=.7),.012,loc=(x,y,.08))
def p_sprinkles(n=26,rad=.17,z=.0,seed=3):
    r=random.Random(seed)
    for i in range(n):
        a=r.random()*math.tau; d=rad*math.sqrt(r.random()); t=r.random()*math.pi; x,y=d*math.cos(a),d*math.sin(a); h=z+.02+r.random()*.07*(1-d/rad); q=.035
        tube([(x-q*math.cos(t),y-q*math.sin(t),h),(x+q*math.cos(t),y+q*math.sin(t),h+.01)],.014,mat(r.choice(['#ff2f6a','#19b4ff','#ffd91f','#2fd06c','#ffffff','#ff8a1f']),None,.2,coat=.8),smooth=False,res=3)
def p_salmon():
    grid(lambda u,v:((u-.5)*.46,(v-.5)*.26,.05+.05*math.sin(u*math.pi)),20,8,mat('#ff7a3c','#ff6326',.15,3,sss=.5,coat=.9)).modifiers.new('s','SOLIDIFY').thickness=.05
    for i in range(5): tube([(-.16+i*.08-.03,-.12,.06+.045*math.sin((i+.5)/5*3.1)),(-.16+i*.08+.03,.12,.062+.045*math.sin((i+.5)/5*3.1))],.009,mat('#ffd3b8',None,.2,sss=.4,coat=.8),smooth=False)
def p_avocado():
    ball(.2,mat('#3c5c1c','#22360e',.35,12,.3,30),sq=(.78,1.1,.45),loc=(0,0,.05)); cyl(.19,.02,mat('#e6ec92','#a8cc52',.2,2.4,sss=.4,coat=.6),loc=(0,0,.125),scale=(.78,1.1,1)); ball(.085,mat('#7a4420','#54290f',.2,5,coat=.7),sq=(1,1,.8),loc=(0,-.04,.15))
def roe(pts,r=.045): 
    for x,y,z in pts: ball(r,mat('#ff5a10','#ff3a04',.04,3,sss=.7,coat=1),loc=(x,y,z),sub=3)
def p_roe(): roe([(x,y,.045+.09*(1-(x*x+y*y)/.03)*.6) for x,y in scatter(16,.16,.07,4)])
def p_strawberry(loc=(0,0,0),half=False):
    m=mat('#e01a18','#c00a10',.16,3,sss=.35,coat=.9); lathe([(0,0),(.05,.015),(.12,.1),(.165,.22),(.14,.31),(.06,.33),(0,.32)],m,seg=36,loc=(0,-.13,.13),rot=(-1.25,0,.3))
    e=join_under(lambda:[ball(.012,mat('#ffd95a',None,.3),sq=(1,1,1.6),sub=2,loc=(q*math.cos(a+k*.5),q*math.sin(a+k*.5),z)) for k,(q,z) in enumerate([(.08,.05),(.128,.11),(.155,.17),(.167,.23),(.15,.29)]) for a in [i*math.tau/8 for i in range(8)]],(0,-.13,.13),(-1.25,0,.3))
    join_under(lambda:[leaf(mat('#4aa828','#2c7a14',.4,5),.15,.04,.03).__setattr__('rotation_euler',(0,.3,i*math.tau/6)) for i in range(6)],(.05,.18,.24),(-1.25,0,.3),1.2)
def p_banana(): cyl(.17,.06,mat('#f6dc6a',None,.4)); cyl(.16,.064,mat('#fff3c0','#ffe99a',.25,3,sss=.4,coat=.5),bevel=.004); [ball(.012,mat('#6a4a1c',None,.4),sq=(1.8,1,.4),loc=(.04*math.cos(i*2.1),.04*math.sin(i*2.1),.066),rot=(0,0,i*2.1),sub=2) for i in range(3)]
def raspberry(loc=(0,0,0),r=.13):
    def f():
        for k in range(5):
            z=.03+k*.045; q=r*math.sin((k+1.2)/6*math.pi); n=max(1,int(q/.02))
            for i in range(n): ball(.036,mat('#d8143c','#a80a28',.15,4,sss=.5,coat=.7),loc=(q*.8*math.cos(i*math.tau/n+k*.4),q*.8*math.sin(i*math.tau/n+k*.4),z),sub=3)
    join_under(f,loc)
def blueberry(loc=(0,0,0),r=.095): ball(r,mat('#3a4a9a','#1e2658',.35,4,.05,coat=.25),sq=(1,1,.92),loc=(loc[0],loc[1],loc[2]+r*.9)); torus(r*.28,r*.1,mat('#1a2048',None,.5),loc=(loc[0],loc[1]-r*.35,loc[2]+r*1.72),rot=(.4,0,0),nu=12,nv=6)
def p_berries(): raspberry((-.09,.03,0)); blueberry((.1,.06,0)); blueberry((.05,-.1,0),.085); blueberry((-.08,-.14,0),.07)
def p_cream(): swirl(CREAM(),.15,.22,2.8,.085)
def p_chilli():
    tube([(-.22,.04,.05),(-.1,.09,.055),(.05,.06,.05),(.17,-.04,.045),(.25,-.13,.05)],.055,mat('#e01408','#b00a04',.1,2,coat=1),taper=lambda q:1.05-.95*q**2); tube([(-.21,.04,.05),(-.27,.02,.07),(-.32,.04,.12)],.02,mat('#3f8a20',None,.35)); ball(.055,mat('#4a9a26',None,.35),sq=(.6,1.1,1.1),loc=(-.215,.04,.052),sub=3)
def p_scallion():
    for i,(x,y) in enumerate(scatter(8,.17,.09,3)): torus(.04,.013,mat('#5cc03a' if i%2 else '#8ad85c','#e4f6cc' if i%3==0 else None,.2,3,coat=.6),sq=2.4,loc=(x,y,.03+.01*(i%3)),rot=(.3*(i%3),.2,0),nu=20,nv=8)
def p_basil():
    m=mat('#3c9a24','#1f6a12',.28,5,.2,8,coat=.5,sss=.2)
    for a in (.3,1.5,2.7,4.3): 
        o=leaf(m,.27,.095,.05); o.location=(.11*math.cos(a),.11*math.sin(a),.02); o.rotation_euler=(0,-.15,a)
def p_coriander():
    m=mat('#4cb02c','#2c861a',.35,6,.1,sss=.25)
    for a in (0,2.1,4.2):
        tube([(0,0,.03),(.12*math.cos(a),.12*math.sin(a),.06)],.009,m)
        for b in (-.8,0,.8): o=leaf(m,.14,.06,.03); o.location=(.14*math.cos(a)+.05*math.cos(a+b),.14*math.sin(a)+.05*math.sin(a+b),.05); o.rotation_euler=(0,-.2,a+b)
def p_beef():
    for i in range(2): grid(lambda u,v:((u-.5)*.48,(v-.5)*.28+.07*(i*2-1),.05+i*.03+.045*math.sin(u*7+i)+.02*math.sin(v*6)),24,10,mat('#c05a50','#7a3428',.25,5,.2,14,sss=.35,coat=.7)).modifiers.new('s','SOLIDIFY').thickness=.03
def p_naan(s=1): ball(.24*s,mat('#f3d79c','#b06a24',.5,4.5,.25,12,sss=.2,contrast=.35),sq=(1.15,.85,.2),wob=.3,ws=3,loc=(0,0,.045))
def p_peas(n=11,rad=.18):
    for i,(x,y) in enumerate(scatter(n,rad,.08,6)): ball(.055,mat('#63b82c','#4a9a1c',.2,3,sss=.35,coat=.6),loc=(x,y,.05+(.05 if x*x+y*y<.008 else 0)),sub=3)
def p_coleslaw(n=60,rad=.2,seed=2):
    r=random.Random(seed)
    for i in range(n):
        a=r.random()*6.28; d=rad*r.random()**.6; t=r.random()*6.28; h=.03+.16*(1-d/rad)*r.random(); x,y=d*math.cos(a),d*math.sin(a); l=.09
        tube([(x-l*math.cos(t),y-l*math.sin(t),h),(x,y,h+.035),(x+l*math.cos(t),y+l*math.sin(t),h)],.012,mat(['#f4f2dc','#e6efc4','#ff8a2a','#b060a8','#fbfbef'][min(4,int(r.random()*5))],None,.25,sss=.3,coat=.6),res=2)
def p_pickle():
    for i,(x,y) in enumerate([(-.08,.03),(.09,-.03)]): 
        def f(): cyl(.14,.045,mat('#4c7a1e','#33580f',.25,14,.3,coat=.7)); cyl(.126,.05,mat('#b2c85a','#8aa63a',.15,6,sss=.4,coat=.9),bevel=.004); [ball(.016,mat('#e4e8b0',None,.2),sq=(1.8,.8,.4),loc=(.065*math.cos(j*1.05),.065*math.sin(j*1.05),.052),rot=(0,0,j*1.05),sub=2) for j in range(6)]
        join_under(f,(x,y,i*.045),(0,.12*i,0))
def p_shrimp():
    m=mat('#ff8a5c','#ffd2b8',.18,5,sss=.5,coat=.9,stretch=(1,1,1)); n=16; P=[(.13*math.cos(.4+i/n*4.4),.13*math.sin(.4+i/n*4.4),.075) for i in range(n+1)]
    tube(P,.075,m,taper=lambda q:.95-.55*q)
    for i in range(2,14,2): 
        a=.4+i/n*4.4; torus(.072*(.95-.55*i/n)+.004,.007,mat('#ff5a26',None,.2,coat=.8),loc=P[i],rot=(math.pi/2,0,a),nu=24,nv=6)
    e=.4+4.4
    for b in(-.45,0,.45): o=leaf(mat('#ff5a26','#ff8a5c',.2,4,coat=.7),.15,.045,.02); o.location=(.13*math.cos(e)-.06*math.sin(e)*-1*.9+.0,.13*math.sin(e)-.07,.06); o.rotation_euler=(0,0,e+1.57+b)
def p_mussel():
    def half(rx): ball(.2,mat('#1c1e34','#0b0b14',.12,4,.15,18,coat=1),sq=(.62,1.1,.35),rot=(rx,0,0),loc=(0,0,.06))
    half(0); cyl(.185,.012,mat('#a8b4cc','#5c6a94',.12,3,coat=1),loc=(0,0,.12),scale=(.6,1.06,1)); ball(.13,mat('#ff9a3c','#f0761a',.12,5,.2,sss=.5,coat=1),sq=(.62,1.05,.5),wob=.2,loc=(0,-.01,.135))
def p_cherry(): 
    ball(.13,mat('#c4060f','#90020a',.05,2,sss=.3,coat=1),sq=(1.05,1.05,.95),loc=(0,0,.125)); tube([(0,0,.235),(.03,.01,.35),(.11,.03,.47)],.011,mat('#5a7a24',None,.4))
SAUCE={'ketchup':('#c8120a','#b00c06'),'mustard':('#f2b705','#e6a800'),'chocsauce':('#3a180a','#2a1006'),'syrup':('#c06a10','#a85408'),'bbqsauce':('#6a1a0a','#4a0e05'),'soy':('#2a1008','#1a0804'),'chillioil':('#d8300a','#b01c04'),'pinkglaze':('#ff7ab8','#ff68ac'),'yogurt':('#fffaf0','#f6ecd9'),'tartar':('#f7f2d8','#ece4c0')}
def sauce(i): a,b=SAUCE[i]; return mat(a,b,.08 if i not in('yogurt','tartar') else .25,3,.25 if i=='tartar' else 0,sss=.25,coat=1)
def bottle(i):
    lathe([(0,0),(.12,0),(.135,.03),(.135,.3),(.11,.37),(.05,.4),(.045,.43)],mat(SAUCE[i][0],None,.18,sss=.2,coat=.8),loc=(0,0,0)); lathe([(.06,.4),(.055,.45),(.02,.56),(0,.565)],mat(SAUCE[i][0] if i=='mustard' else '#ffffff',None,.25,coat=.5))
def p_sauce(i):
    if i in('ketchup','mustard'): return bottle(i)
    bowlet(sauce(i),.25)
    if i in('tartar','yogurt'): swirl(sauce(i),.09,.05,1.6,.04) if False else None
    if i=='tartar': dice(mat('#5c8a2c',None,.3),7,.18,.03,.15,3)
    if i=='chillioil': [ball(.014,mat('#ffb020' if k%2 else '#7a0a04',None,.3),loc=(x,y,.165),sub=2) for k,(x,y) in enumerate(scatter(14,.2,.05,5))]
def piece(i,loc=(0,0,0),rz=0,s=1,tilt=(0,0)):
    return join_under((lambda:p_sauce(i)) if i in SAUCE else globals()['p_'+i],loc,(tilt[0],tilt[1],rz),s)
def zig(m,w,h,n,r,z,x0=0,y0=0,fz=None,rot=0):
    P=[]
    for i in range(n*6+1):
        u=i/(n*6); x=(u-.5)*w; y=h*math.sin(u*n*math.pi); x,y=x*math.cos(rot)-y*math.sin(rot)+x0,x*math.sin(rot)+y*math.cos(rot)+y0
        P.append((x,y,fz(x,y) if fz else z))
    return tube(P,r,m)
# ================= dishes: fn(tops, cook) origin = where it touches the plate =================
def patty(c=1,z=0,r=.8): lathe([(0,0),(r*.8,.0),(r*.98,.06),(r,.13),(r*.93,.2),(r*.6,.225),(0,.22)],mat(*(('#6e3418','#38170a') if c else ('#d0605a','#a83c40')),.3,7,.9,13,sss=.1,coat=.45,cr=.18),wob=.1,ws=5,loc=(0,0,z),seg=90)
def seeds(rad,h,z,n=60):
    r=random.Random(4)
    for x,y in scatter(n,rad*.82,.12,8):
        q=math.hypot(x,y)/rad; zz=z+h*math.sqrt(max(0,1-q**2.2)); n_=Vector((x/rad**2*1.1,y/rad**2*1.1,.9)); 
        ball(.03,mat('#fff0cc','#f0d49a',.35,8,sss=.3),sq=(1.5,.85,.5),loc=(x,y,zz+.006),rot=(math.atan2(-y,1)*.0-n_.y*.7,n_.x*.7,r.random()*6),sub=2)
def topbun(z,r=.82): lathe([(0,.0),(r*.86,0),(r*.99,.07),(r,.16),(r*.9,.32),(r*.66,.46),(r*.34,.53),(0,.55)],BUN(),wob=.03,ws=2,loc=(0,0,z)); seeds(r,.55,z)
def botbun(z=0,r=.8): lathe([(0,0),(r*.92,0),(r,.07),(r*.99,.15),(r*.95,.19)],BUN(),wob=.03,loc=(0,0,z)); lathe([(r*.96,.17),(r*.9,.2),(0,.2)],CRUMB(),wob=.03,loc=(0,0,z))
def burger(tops,cook=1,has=True,lid=True):
    botbun(); z=.2
    if has: patty(1,z); z+=.22
    if 'cheese' in tops:
        def fn(u,v):
            x,y=(u-.5)*1.32,(v-.5)*1.32; c,s=math.cos(.6),math.sin(.6); x,y=x*c-y*s,x*s+y*c; d=math.hypot(x,y); return (x*(1 if d<.8 else .8/d*1.06),y*(1 if d<.8 else .8/d*1.06),.03-max(0,d-.72)*1.25)
        o=grid(fn,40,40,CHEESE(),loc=(0,0,z)); s=o.modifiers.new('s','SOLIDIFY'); s.thickness=.04; z+=.05
    if 'lettuce' in tops: ruffle(.93,LEAF(),.08,2,13,loc=(0,0,z+.03)); ruffle(.88,LEAF(),.07,5,11,loc=(0,0,z+.06)); z+=.1
    if 'tomato' in tops:
        for a in range(4): join_under(lambda:p_tomato(.4),(.5*math.cos(a*1.57+.78),.5*math.sin(a*1.57+.78),z+.01*a),(.03,0,a))
        z+=.08
    if lid and has: topbun(z)
def zramp(stops,z0,z1,rough=.3,coat=.6,sss=.15,noise_=.12):
    """glossy material whose colour changes with height (pale base -> toasted top)"""
    m=bpy.data.materials.new('z'); m.use_nodes=True; N=m.node_tree.nodes; L=m.node_tree.links; I=next(n for n in N if n.type=='BSDF_PRINCIPLED').inputs
    I['Roughness'].default_value=rough; I['Coat Weight'].default_value=coat; I['Coat Roughness'].default_value=.1; I['Subsurface Weight'].default_value=sss; I['Subsurface Scale'].default_value=.08
    t=N.new('ShaderNodeTexCoord'); p=N.new('ShaderNodeSeparateXYZ'); L.new(t.outputs['Object'],p.inputs[0]); n=N.new('ShaderNodeTexNoise'); n.inputs['Scale'].default_value=2.2; n.inputs['Detail'].default_value=1; L.new(t.outputs['Object'],n.inputs['Vector'])
    r=N.new('ShaderNodeMapRange'); r.inputs[1].default_value=z0; r.inputs[2].default_value=z1; L.new(p.outputs[2],r.inputs[0]); a=N.new('ShaderNodeMath'); a.operation='MULTIPLY_ADD'; a.inputs[1].default_value=noise_; a.inputs[2].default_value=-noise_/2; L.new(n.outputs[0],a.inputs[0]); b=N.new('ShaderNodeMath'); L.new(a.outputs[0],b.inputs[0]); L.new(r.outputs[0],b.inputs[1])
    c=N.new('ShaderNodeValToRGB'); e=c.color_ramp.elements
    while len(e)<len(stops): e.new(.5)
    for k,(q,h) in zip(e,stops): k.position=q; k.color=lin(h)
    L.new(b.outputs[0],c.inputs[0]); L.new(c.outputs[0],I['Base Color']); return m
def wiener(c,L,r,z,bend=.05,marks=5):
    """one plump sausage along x: round ends with a little knot, browned grill stripes when cooked"""
    zc=lambda x: z+bend*(x/L)**2*2
    col=[(0,'#7a2410'),(.5,'#a03418'),(1,'#b84a28')] if c else [(0,'#e87c72'),(.55,'#f79a90'),(1,'#ffb4a8')]
    def fn(u,v):
        t=2*u-1; x=t*L; k=max(0,1-abs(t)**7)**.42; a=v*math.tau; k*=1+.02*math.sin(t*5+1); return (x,r*k*math.cos(a),zc(x)+r*k*math.sin(a))
    grid(fn,90,40,zramp(col,z-r,z+r,.2,1,.2),closev=True)
    for s in(-1,1): ball(r*.26,mat('#7a2410' if c else '#d8685e',None,.25,coat=.8),sq=(1.1,.9,.9),loc=(s*(L+r*.04),0,zc(L)),sub=3)
    if c:
        for i in range(marks):
            x0=(i-(marks-1)/2)*(1.62*L/marks); P=[]
            for q in range(13): a=math.radians(28+q*11.5); P.append((x0+.1*math.cos(a),(r+.001)*math.cos(a),zc(x0)+(r+.001)*math.sin(a)))
            tube(P,.032,mat('#4a1408','#3c0e04',.35,3,coat=.4),taper=lambda q:.35+.65*math.sin(math.pi*q))
def dogbun(L):
    """a soft roll split along the top: toasted crust outside, cream crumb inside"""
    out=[(-.33,.45),(-.41,.49),(-.52,.45),(-.6,.31),(-.57,.13),(-.44,.02),(0,0),(.44,.02),(.6,.14),(.64,.36),(.58,.56),(.48,.63),(.38,.60)]; inn=[(.38,.60),(.31,.5),(.22,.34),(.1,.24),(0,.22),(-.1,.24),(-.22,.34),(-.28,.4),(-.33,.45)]
    def cr(P,v):
        n=len(P)-1; f=min(v*n,n-1e-6); i=int(f); t=f-i; g=lambda k:P[max(0,min(n,k))]; a,b,c,d=g(i-1),g(i),g(i+1),g(i+2)
        return [.5*((2*b[q])+(-a[q]+c[q])*t+(2*a[q]-5*b[q]+4*c[q]-d[q])*t*t+(-a[q]+3*b[q]-3*c[q]+d[q])*t**3) for q in(0,1)]
    def sec(P): 
        def fn(u,v):
            t=2*u-1; k=max(0,1-abs(t)**3.6)**.46; y,zz=cr(P,v); return (t*L,y*(.25+.75*k)*k**.3,.26+(zz-.26)*k)
        return fn
    grid(sec(out),90,70,zramp([(0,'#f4d096'),(.3,'#ecb468'),(.68,'#d99040'),(1,'#c07028')],0,.62,.3,.7)); grid(sec(inn),90,40,zramp([(0,'#f2cf92'),(.6,'#fdebc4'),(1,'#fff3d6')],.2,.6,.5,.1,.3))
DOG=dict(L=1.08,r=.215,z=.5,rz=-.6)     # sausage size, and how far the hot dog is turned on the plate
def hotdog(tops,cook=1):
    L,r,z=DOG['L'],DOG['r'],DOG['z']; top=lambda x,y,up=.02: z+.1*(x/L)**2+math.sqrt(max(.0004,(r+up)**2-y*y))
    def make():
        dogbun(1.03); wiener(1,L,r,z)
        both={'ketchup','mustard'}<=set(tops); n=9
        def wave(i,y0,amp,rad):
            P=[]
            for k in range(n*8+1): t=k/(n*8); x=(t-.5)*1.66; y=y0+amp*math.sin(t*n*math.pi); P.append((x,y,top(x,y)))
            m=mat(*SAUCE_[i],.12,3,coat=1); tube(P,rad,m); [ball(rad*1.1,m,loc=P[q],sub=3) for q in(0,-1)]
        if 'ketchup' in tops: wave('ketchup',.075 if both else -.02,.075 if both else .14,.047 if both else .056)
        if 'mustard' in tops: wave('mustard',-.105 if both else -.02,.075 if both else .14,.047 if both else .056)
        if 'onion' in tops:      # sliced red onion
            w1,w2=mat('#fffafd',None,.2,coat=.7),mat('#c874d2',None,.2,coat=.7); up=.06 if set(tops)&{'ketchup','mustard'} else .02; q=random.Random(11)
            def slice_():        # half ring: white flesh with a purple skin
                for rad,t,m,z0 in((.105,.036,w1,0),(.138,.017,w2,.004)): tube([(rad*math.cos(a),rad*.85*math.sin(a)-.05,z0) for a in[math.pi*(k/10*1.1-.05) for k in range(11)]],t,m)
            for i in range(9):
                x=(i-4)*.185; y=(.085 if i%2 else -.085)+(q.random()-.5)*.03
                join_under(slice_,(x,y,top(x,y,up)),(-y*2.6,.1*(-1)**i,(0 if i%2 else math.pi)+(q.random()-.5)*1.5))
    join_under(make,(0,-.2,0),(0,0,DOG['rz']))
SAUCE_={'ketchup':('#e01408','#cc0e04'),'mustard':('#ffc400','#f8b400')}
def ring(c=1,z=.24): 
    torus(.5,.31,mat(*(('#d08a3a','#a85c1c') if c else ('#f4e0b0','#ead09a')),.4,3,.15,14,sss=.25,coat=.2,cr=.3),sq=.78,wob=.05,loc=(0,0,z),nu=90,nv=36); 
    if c: torus(.5,.313,mat('#eec583','#e0ae66',.5,5,.1,sss=.3),sq=.78,wob=.05,loc=(0,0,z),a0=-.035,a1=.03,nu=90,nv=6)
def glaze(m,seed=1,grow=.028,z=.24):
    def fn(u,v):
        a=u*math.tau; e=.07+.045*math.sin(a*7+seed)+.03*math.sin(a*13); b0=-e+.06; b1=.5+e-.06; b=(b0+(b1-b0)*v)*math.tau; g=grow*min(1,min(v,1-v)*9)+.004; q=.31+g; return ((.5+q*math.cos(b))*math.cos(a),(.5+q*math.cos(b))*math.sin(a),q*.8*math.sin(b))
    grid(fn,140,40,m,closeu=True,loc=(0,0,z))
def onring(n,f,seed):
    r=random.Random(seed)
    for i in range(n):
        a=r.random()*math.tau; b=math.pi*(.18+.64*r.random()); q=.345; f((.5+q*math.cos(b))*math.cos(a),(.5+q*math.cos(b))*math.sin(a),.24+q*.8*math.sin(b),a,b,r)
def donut(tops,cook=1):
    ring(cook); g=None
    if 'chocolate' in tops: glaze(CHOC())
    elif 'pinkglaze' in tops: glaze(sauce('pinkglaze'))
    if 'chocolate' in tops and 'pinkglaze' in tops:
        for i in range(-4,5):
            P=[]
            for k in range(41):
                y=(k/40-.5)*1.5; x=i*.17+.05*math.sin(y*3); d=math.hypot(x,y); q=(d-.5)/.35
                if abs(q)<.93: P.append((x,y,.245+.28*math.sqrt(1-q*q)))
                elif len(P)>2: tube(P,.022,sauce('pinkglaze')); P=[]
                else: P=[]
            if len(P)>2: tube(P,.022,sauce('pinkglaze'))
    if 'sprinkles' in tops:
        def f(x,y,z,a,b,r):
            t=r.random()*3.14; q=.035; tube([(x-q*math.cos(t),y-q*math.sin(t),z),(x+q*math.cos(t),y+q*math.sin(t),z)],.015,mat(r.choice(['#ff2f6a','#19b4ff','#ffd91f','#2fd06c','#ffffff','#ff8a1f']),None,.2,coat=.8),smooth=False,res=3)
        onring(75,f,5)
def pizza(tops,cook=1):
    c=cook; lathe([(0,0),(.78,0),(.86,.04),(.87,.12),(.8,.17),(.73,.13),(.7,.08)],mat(*(('#e0a050','#9a5218') if c else ('#f4e4bc','#ecd6a4')),.5,5,.3,12,sss=.2),wob=.07,ws=4,seg=90)
    lathe([(0,.095),(.4,.1),(.74,.09)],mat('#c42a0c','#a01a06',.15,5,.4,14,coat=.8),seg=80); 
    lathe([(0,.125),(.35,.128),(.6,.12),(.7,.095)],mat(*(('#ffdf8a','#e8973a') if c else ('#fff8e0','#ffeebc')),.2,5,.6,8,sss=.3,coat=.7,contrast=.42),wob=.12,ws=5,seg=90)
    r=random.Random(2)
    if 'pepperoni' in tops: [piece('pepperoni',(.44*math.cos(a),.44*math.sin(a),.12),a,1.0) for a in [i*math.tau/6+.2 for i in range(6)]]; piece('pepperoni',(0,0,.125))
    if 'mushroom' in tops: [piece('mushroom',(d*math.cos(a),d*math.sin(a),.15),r.random()*6,.82,(.1,.1)) for a,d in [(.7,.24),(1.7,.55),(2.7,.27),(3.8,.56),(4.9,.24),(5.9,.55),(.0,.55)]]
    if 'olive' in tops: [piece('olive',(d*math.cos(a),d*math.sin(a),.145),0,.72) for a,d in [(.2,.3),(1.2,.6),(2.2,.45),(2.9,.62),(3.4,.2),(4.3,.42),(5.0,.62),(5.6,.4),(.75,.62)]]
def meatcrumbs(n,sx,sy,z,c=1,s=.09,seed=5):
    r=random.Random(seed)
    for i in range(n): x,y=(r.random()-.5)*2,(r.random()-.5)*2; ball(s*(.7+r.random()*.6),mat(*(('#8a4a22','#4e230d') if c else ('#d47a6c','#b85650')),.3,7,.5,14,coat=.5),sq=(1.1,.9,.8),wob=.5,ws=3,seed=i,loc=(x*sx,y*sy,z(x*sx) if callable(z) else z),sub=3)
def fold(m,rad,gap,thick,ripple=0,h0=.06):
    """tortilla/pita folded along x, open at the top"""
    def fn(u,v):
        t=(v-.5)*2; a=u*math.pi; s=abs(t); L=rad*math.sin(a)**.62 if True else rad; x=-rad*math.cos(a); y=(1 if t>0 else -1)*gap*min(1,s*2.2)**.6*(.25+.75*math.sin(a)**.4); z=h0+L*max(0,s-.08)*1.02
        return (x,y*(1+.25*s)+ripple*nz((x,s,t),3),z)
    o=grid(fn,60,41,m); q=o.modifiers.new('s','SOLIDIFY'); q.thickness=thick; q.offset=0; return o
def shreds(n,sx,sy,zf,seed=2,cols=('#6cc42c','#8ad84a','#4a9e20')):
    r=random.Random(seed)
    for i in range(n):
        x,y=(r.random()-.5)*2*sx,(r.random()-.5)*2*sy; t=r.random()*6; l=.12; z=zf(x)+r.random()*.08
        tube([(x-l*math.cos(t),y-l*math.sin(t)*.5,z),(x,y,z+.06),(x+l*math.cos(t),y+l*math.sin(t)*.5,z-.02)],.02,mat(cols[i%3],None,.3,sss=.3,coat=.4),res=2)
def taco(tops,cook=1):
    def f():
        fold(mat(*(('#f0bc58','#cc8426') if cook else ('#f8e6b4','#f0d89a')),.45,7,.25,14,sss=.2,contrast=.6),.86,.2,.045,.05); zf=lambda x:.06+.8*max(0,1-(x/.86)**2)**.31*.93
        meatcrumbs(46,.66,.13,lambda x:zf(x)-.04,cook); shreds(26,.66,.13,zf)
        if 'salsa' in tops: [dice(mat('#e02c14','#c41a08',.1,4,sss=.3,coat=1),9,.13,.085,zf(x)+.05,k) or S().collection for k,x in enumerate(())]
        r=random.Random(8)
        if 'salsa' in tops:
            for i in range(30): x=(r.random()-.5)*1.15; box((.1,.1,.08),mat('#e02c14','#c41a08',.1,4,sss=.3,coat=1),.022,loc=(x,(r.random()-.5)*.26,zf(x)+.05+r.random()*.05),rot=(r.random(),r.random(),r.random()))
        if 'guac' in tops: [piece('guac',(x,-.04,zf(x)+.05),x*9,.8) for x in (-.45,.42)]
        if 'sourcream' in tops: piece('sourcream',(-.02,-.03,zf(0)+.07),0,1.05)
    join_under(f,(0,0,.0),(.32,0,0))
def bowl(m,r=.86,h=.52,inner=None):
    lathe([(0,.0),(.36*r,0),(.4*r,.05),(.62*r,.12),(.88*r,.33),(1*r,h),(1.02*r,h+.02),(.98*r,h+.02)],m,seg=80); lathe([(.985*r,h+.02),(.94*r,h-.02),(.8*r,.33),(.5*r,.2),(0,.18)],inner or m,seg=80)
def noodles(z,rad,m,r=.028,n=26,seed=3,flat=1):
    q=random.Random(seed); L=[]
    for i in range(n):
        cx,cy=(q.random()-.5)*rad*.7,(q.random()-.5)*rad*.7; a0=q.random()*6; R1=rad*(.25+.42*q.random()); w=2+q.random()*3; P=[]
        for k in range(26):
            a=a0+k/25*w; x,y=cx+R1*math.cos(a),cy+R1*math.sin(a)*.8; d=math.hypot(x,y)
            if d>rad*.93: x*=rad*.93/d; y*=rad*.93/d
            P.append((x,y,z+.05*math.sin(k*.7+i)+.05*(1-min(1,d/rad))+q.random()*.004))
        L.append(P)
    tube(L,r,m)
def broth(z,rad,a,b,rough=.04): lathe([(0,z),(rad*.6,z),(rad,z+.004)],mat(a,b,rough,3,.05,6,sss=.15,coat=1),seg=70); [cyl(q,.004,mat('#ffc860',None,.02,coat=1,trans=.5),bevel=.001,loc=(x,y,z+.003)) for (x,y),q in zip(scatter(12,rad*.85,.14,9),[.03,.05,.04,.06]*3)]
def ramen(tops,cook=1):
    bowl(CERAMIC('#a80d12'),inner=CERAMIC('#f4ead8')); [torus(q,.012,mat('#f6dfa0',None,.2,metal=.8),loc=(0,0,zz),nv=8) for q,zz in ((.845,.45),(.76,.27))]
    broth(.43,.78,'#d88a3a','#b8641c'); noodles(.44,.7,mat('#ffe29a','#f6c95c',.2,3,sss=.4,coat=.7),.026,34)
    if 'nori' in tops: 
        for i in range(2): join_under(p_nori,(-.5+.1*i,.4-.03*i,.72),(1.15,0,.35),1.35)
    if 'egg' in tops: piece('egg',(.34,.02,.47),.4,1.25,(-.15,.1)); 
    if 'pork' in tops: piece('pork',(-.3,-.24,.52),0,1.35,(.12,-.1)); piece('pork',(.05,-.4,.53),1,1.3,(.15,.05))
    if tops: piece('scallion',(.05,.32,.53),0,1.1)
def maki(x,y,tops,rz=0):
    def f():
        lathe([(0,0),(.26,0),(.275,.02),(.275,.36),(.262,.385)],mat('#14261a','#0a140e',.35,16,.5,30,coat=.3),seg=48); lathe([(.262,.375),(.255,.39),(0,.385)],mat('#fdfcf4','#e6e2d2',.35,20,1,26,sss=.5,coat=.3,kind='voronoi'),wob=.02,ws=9,seg=48)
        r=random.Random(int(x*50)+9)
        for px,py in scatter(46,.235,.036,int(x*9)+20): ball(.027,mat('#fffef8','#f1eee0',.3,4,sss=.5,coat=.4),sq=(1.5,.8,.7),loc=(px,py,.392),rot=(0,0,r.random()*6),sub=2)
        k=[t for t in('salmon','avocado') if t in tops]
        cols={'salmon':('#ff7434','#ff5a1c'),'avocado':('#b8d85a','#8cbc34')}
        for j,t in enumerate(k): ball(.115,mat(*cols[t],.12,4,sss=.5,coat=1),sq=(1,.95,.42) if len(k)==1 else (.72,1.05,.42),loc=(0 if len(k)==1 else (-.085+.17*j),.07 if 'roe' in tops else 0,.395),sub=3)
        if 'roe' in tops: roe([(px,py-(.12 if k else 0),.43+.03*(1-(px*px+py*py)/.02)) for px,py in ([(a,b) for a,b in scatter(8 if k else 12,.1 if k else .13,.062,6)])],.038)
    join_under(f,(x,y,.1),(0,0,rz))
def sushi(tops,cook=1):
    box((1.8,1.02,.1),mat('#2e2f33','#1d1e21',.4,6,.3,20,coat=.15),.03,loc=(0,0,.05)); [maki(x,y,tops,x*3) for x,y in ((-.56,.18),(0,.2),(.56,.18),(-.28,-.24),(.28,-.24))]
    ball(.085,mat('#9cc85a','#7aa83c',.6,6,.4,sss=.2),wob=.3,loc=(.72,-.33,.15)); 
def crepe(tops,cook=1):
    m=mat(*(('#f3cf82','#b87428') if cook else ('#fbeec4','#f6e2a8')),.4,5,.12,14,sss=.3,coat=.25,contrast=.45)
    for i in range(5):
        def fn(u,v):
            a=math.radians(-90-44+88*u)+math.pi; q=v*(1.55-.03*i); z=.03+i*.045+.05*v*math.sin(u*9+i*1.7)*v+.05*math.sin(u*math.pi); return (q*math.sin(a+math.pi/2+math.pi)*1.0,q*math.cos(a+math.pi/2+math.pi)-.75,z)
        o=grid(lambda u,v:((v*1.5)*math.sin((u-.5)*1.5+.04*i),(v*1.5)*math.cos((u-.5)*1.5+.04*i)-.78,.03+i*.05+.07*v**3*math.sin(u*(9+i)+i*1.7)+.06*math.sin(u*math.pi)*v),50,24,m); o.modifiers.new('s','SOLIDIFY').thickness=.022
    z=.36
    if 'chocsauce' in tops: zig(CHOC(),1.15,.36,7,.032,z,0,.12,lambda x,y:.335+.03*nz((x,y,0),3)); 
    if 'strawberry' in tops: [piece('strawberry',(x,y,z-.04),r_,.95) for x,y,r_ in ((-.3,.3,.3),(.0,.02,2.),(.02,.5,-.6))]
    if 'banana' in tops: [piece('banana',(x,y,z),0,1.05,(.15,t)) for x,y,t in ((.33,.42,.1),(.38,.16,-.1),(.2,-.12,.15),(-.2,-.1,0))]
def waffle(tops,cook=1):
    def fn(u,v):
        x,y=(u-.5)*2,(v-.5)*2; q=lambda t: min(1,max(0,(abs(((t*2.5+.5)%1)-.5)*2-.32)*7)); e=max(abs(x),abs(y)); g=1-(1-q(x))*(1-q(y)) if e<.96 else 1
        edge=1 if e<.93 else max(0,1-((e-.93)/.07)**2)**.5; sx=.82; return (x*sx*(1-.02*(y**4)),y*sx*(1-.02*(x**4)),(.03+.2*g)*edge if e<1 else 0)
    grid(fn,150,150,mat(*(('#e2a044','#b46a1c') if cook else ('#f8e6b0','#f0d890')),.42,3.5,.15,16,sss=.25,coat=.2,cr=.25))
    if 'syrup' in tops:
        m=mat('#c8700c','#a85206',.03,2,coat=1,trans=.35,ior=1.4); lathe([(0,.262),(.35,.258),(.52,.24),(.56,.215)],m,wob=.45,ws=2.2,seg=80); [ball(.07,m,sq=(.8,.6,2.0),loc=(x,-.815,.12),sub=3) for x in(-.3,.12)]; tube([(-.3,-.4,.24),(-.3,-.78,.235),(-.3,-.84,.1)],.06,m); tube([(.12,-.4,.24),(.12,-.78,.235),(.12,-.84,.14)],.05,m)
    if 'cream' in tops: piece('cream',(.05,.12,.24),0,1.5)
    if 'berries' in tops: piece('berries',(-.38,-.12,.23),0,1.25); piece('berries',(.45,-.25,.23),2,1.1)
def kebab(tops,cook=1):
    def f():
        fold(mat('#f2d9a4','#b9762c',.5,4,.25,10,sss=.25,contrast=.4),.86,.3,.1,.08); zf=lambda x:.06+.74*max(0,1-(x/.86)**2)**.31*.95
        r=random.Random(6); shreds(16,.6,.24,lambda x:zf(x)-.02)
        for i in range(34): x=(r.random()-.5)*1.25; grid(lambda u,v,x=x,i=i,a=r.random()*3,y=(r.random()-.5)*.38,h=r.random()*.1:(x+(u-.5)*.36*math.cos(a)-(v-.5)*.14*math.sin(a),y+(u-.5)*.3*math.sin(a)+(v-.5)*.14*math.cos(a),zf(x)+.0+h+.05*math.sin(u*5+i)),10,5,mat('#9a5024','#5a260c',.25,6,.4,16,coat=.6)).modifiers.new('s','SOLIDIFY').thickness=.035
        if 'tomato' in tops: [join_under(lambda:p_tomato(.2),(x,-.1,zf(x)+.12),(.7,.2*x,0)) for x in(-.42,.05,.45)]
        if 'onion' in tops: [piece('onion',(x,.0,zf(x)+.14),0,.85,(.5,x)) for x in(-.2,.27,-.6)]
        if 'chilli' in tops: [piece('chilli',(x,-.12,zf(x)+.2),a,.9,(.3,0)) for x,a in((-.25,.2),(.3,-.3))]
    join_under(f,(0,0,0),(.32,0,0))
def dumplet(x,y,z,s=1,seed=1,c=1):
    m=mat('#fdf6e6','#efe0c0',.25,3,sss=.6,coat=.5) if c else mat('#f4ead2','#e8dab8',.55,3,sss=.3)
    def fn(u,v):
        a=u*math.tau; t=v; q=.3*math.sin(min(1,t*1.25+.12)*math.pi*.92)**.7*(1-.25*t); pl=1+.13*t*math.cos(a*12+t*5); q=q*pl if t<.93 else .05; return (q*math.cos(a),q*math.sin(a),.3*t**.85+(0 if t<.93 else -.02))
    grid(fn,120,24,m,closeu=True,loc=(x,y,z),scale=s,rot=(0,0,seed))
def steamer(h=.3,r=.9):
    w=mat('#d8a860','#a87432',.4,3,.15,12,coat=.3,stretch=(1,1,8)); lathe([(r-.07,.05),(r-.07,h),(r,h),(r,0),(r-.07,0)],w,sub=1,seg=80); [torus(r+.005,.022,mat('#b88440',None,.4),loc=(0,0,q),nv=8) for q in(.05,h-.04)]
    [box((2*math.sqrt((r-.07)**2-y*y),.07,.03),w,.008,loc=(0,y,.08)) for y in [i*.1-.8 for i in range(17)] if abs(y)<r-.09]
def dumpling(tops,cook=1):
    steamer(); P=[(-.36,.24),(.36,.24),(0,-.1),(-.46,-.32),(.46,-.32)]; [dumplet(x,y,.1,1.08,i,1) for i,(x,y) in enumerate(P)]
    if 'chillioil' in tops: 
        for x,y in P: lathe([(0,.012),(.06,.008),(.12,-.05),(.16,-.13)],mat('#e0380a','#b81c04',.05,4,coat=1,sss=.2),wob=.5,ws=5,seed=x*5,loc=(x,y,.42),seg=30)
        r=random.Random(3); [ball(.016,mat('#7a0a04',None,.3),loc=(P[i%5][0]+(r.random()-.5)*.25,P[i%5][1]-.08+(r.random()-.5)*.15,.41),sub=2) for i in range(25)]
    if 'soy' in tops: join_under(lambda:bowlet(sauce('soy'),.27),(0,-.62,.12),(0,0,0))
    if 'scallion' in tops: [piece('scallion',(x,y-.04,.4),i,.8) for i,(x,y) in enumerate(P[:3])]
def pho(tops,cook=1):
    bowl(CERAMIC('#f3f6f4'),inner=CERAMIC('#f3f6f4')); [torus(q,.014,mat('#2a7a4a',None,.15,coat=1),loc=(0,0,zz),nv=8) for q,zz in ((.85,.46),(.7,.2))]
    broth(.43,.78,'#c88434','#a8601c',.03); noodles(.42,.68,mat('#fffaf0','#f0e8d8',.18,3,sss=.6,coat=.7),.034,24,5)
    if 'beef' in tops: [piece('beef',(x,y,.5),a,1.15) for x,y,a in((-.28,-.2,.3),(.12,-.4,-.3),(-.1,.1,.9))]
    if 'basil' in tops: piece('basil',(-.32,.32,.53),0,1.4); 
    if 'lime' in tops: [join_under(lambda:citrus('#4c9a1c','#b4e050'),(x,y,.57),(.55,0,a),1.15) for x,y,a in((.42,.1,.3),(.3,.34,-.2))]
    if tops: piece('scallion',(.1,.0,.53),0,1)
def rice(rx,ry,h,m,n=300,seed=4,loc=(0,0,0),gr=.026):
    def f():
        ball(1,m,sq=(rx,ry,h),sub=4); r=random.Random(seed)
        me=None
        for i in range(n):
            a=r.random()*6.28; t=r.random()**.5; x,y=t*math.cos(a),t*math.sin(a); z=math.sqrt(max(0,1-t*t)); ball(gr,m,sq=(2,.8,.8),loc=(x*rx,y*ry,z*h+gr*.3),rot=(r.random()*.6,r.random()*.6,r.random()*6),sub=1)
    join_under(f,loc)
def curry(tops,cook=1):
    bowl(CERAMIC('#2c6a8a'),inner=CERAMIC('#e8eef0')); [torus(q,.012,mat('#e8b23a',None,.2,metal=1),loc=(0,0,zz),nv=8) for q,zz in ((.85,.46),)]
    lathe([(0,.45),(.5,.45),(.8,.44)],mat('#d8740e','#a84806',.12,3,.5,6,sss=.2,coat=.9),wob=.04,ws=5,seg=80); rice(.4,.5,.2,mat('#fffdf4','#f2ead4',.4,4,sss=.5),230,loc=(.36,.06,.44))
    r=random.Random(2); [ball(.12,mat('#c06a20','#8a420e',.2,5,.3,sss=.2,coat=.8),sq=(1.1,.9,.7),wob=.4,ws=2,seed=i,loc=(x-.22,y,.48),sub=3) for i,(x,y) in enumerate(scatter(7,.42,.23,8))]
    if 'naan' in tops: join_under(lambda:p_naan(1.9),(-.42,.52,.72),(1.0,.2,.25))
    if 'yogurt' in tops: lathe([(0,.05),(.1,.045),(.19,.02),(.21,-.01)],sauce('yogurt'),wob=.25,ws=6,loc=(-.2,-.22,.52),seg=40); torus(.1,.02,sauce('yogurt'),loc=(-.2,-.22,.565),nv=8)
    if 'coriander' in tops: piece('coriander',(.12,-.18,.58),.4,1.3); piece('coriander',(-.45,-.02,.56),2,1.1)
def chips(n,sx,sy,z,c=1,seed=4,hi=.3):
    r=random.Random(seed); m=mat(*(('#f6c648','#d88e1c') if c else ('#fbf0c0','#f4e4a4')),.4,5,.2,14,sss=.3,coat=.2)
    for i in range(n): box((.1,.62*(.7+.4*r.random()),.1),m,.018,loc=((r.random()-.5)*2*sx,(r.random()-.5)*2*sy,z+r.random()*hi),rot=((r.random()-.5)*.8,(r.random()-.5)*.5,r.random()*3.1))
def fillet(c=1,loc=(0,0,.2),rz=.1,s=1): ball(.7*s,mat(*(('#e0962c','#a85c10') if c else ('#f8e8bc','#efdaa0')),.4,6,1,11,coat=.3,cr=.25),sq=(1.05,.4,.28),wob=.22,ws=5,loc=loc,rot=(.1,0,rz),sub=5)
def fishchips(tops,cook=1):
    def tr(u,v):
        x,y=(u-.5)*2,(v-.5)*2; e=max(abs(x),abs(y)); return (x*.92,y*.68,.02+.22*max(0,e-.72)/.28+.03*nz((x,y,0),4))
    o=grid(tr,60,60,mat('#fbf7ea','#efe7d0',.6,3,.2,8)); o.modifiers.new('s','SOLIDIFY').thickness=.02
    chips(26,.5,.22,.12,1); fillet(1,(-.05,-.1,.42),.18)
    if 'lemon' in tops: [join_under(lambda:citrus('#f2c40e','#ffe75a'),(x,y,z),(.6,0,a),1.25) for x,y,z,a in((.45,.05,.62,.2),(.22,.2,.66,-.2))]
    if 'peas' in tops: join_under(lambda:(bowlet(mat('#5aa826','#478c18',.3,5,.5),.27),join_under(lambda:p_peas(16,.2),(0,0,.12))),(-.6,-.42,.08),(0,0,0),1.05)
    if 'tartar' in tops: join_under(lambda:p_sauce('tartar'),(.6,-.42,.08),(0,0,0),1.1)
def ribs(c=1,z=0,glossy=False):
    m=mat(*(('#7a2c10','#381004') if c else ('#d07a6c','#b4524a')),.1 if glossy else .35,5,.6,9,coat=1 if glossy else .4,cr=.05)
    def fn(u,v):
        a=v*math.tau; x=(u-.5)*1.5; k=(1-abs(2*u-1)**6)**.4; rib=1+.09*math.cos(x*4*math.tau/1.0*.72); return (x,.4*k*math.copysign(abs(math.cos(a))**.7,math.cos(a)),z+.15+.14*rib*k*math.copysign(abs(math.sin(a))**.8,math.sin(a))+.03*nz((x,a,0),4))
    grid(fn,110,30,m,closev=True)
    for i in range(6): 
        x=-.6+i*.24
        for sg in(-1,1): tube([(x,sg*.32,z+.15),(x,sg*.52,z+.15)],.05,mat('#fbf0dc','#e6d2ac',.35,5,sss=.3)); ball(.062,mat('#fbf0dc','#e6d2ac',.35,5,sss=.3),loc=(x,sg*.52,z+.15),sub=3)
def bbq(tops,cook=1):
    box((1.84,1.24,.1),WOOD(),.05,loc=(0,0,.05)); join_under(lambda:ribs(1,0,'bbqsauce' in tops),(0,.1,.1),(0,0,.08))
    if 'bbqsauce' in tops: zig(sauce('bbqsauce'),1.2,.25,7,.035,.42,0,.1); lathe([(0,.02),(.1,.02),(.16,.004)],sauce('bbqsauce'),wob=.4,ws=5,loc=(.12,-.5,.1))
    if 'coleslaw' in tops: join_under(lambda:p_coleslaw(110,.27),(-.58,-.36,.1),(0,0,0),1.15)
    if 'pickle' in tops: piece('pickle',(.56,-.4,.1),.3,1.35); piece('pickle',(.3,-.47,.1),1.8,1.05)
def paella(tops,cook=1):
    lathe([(0,0),(.74,0),(.86,.16),(.89,.18),(.86,.185),(.74,.05),(0,.04)],IRON(),seg=80); [tube([(s*.86,-.16,.17),(s*1.0,-.13,.2),(s*1.0,.13,.2),(s*.86,.16,.17)],.035,mat('#c8302a',None,.25,coat=.8)) for s in(-1,1)]
    rice(.77,.77,.08,mat('#ffc62a','#f09c0a',.25,5,sss=.4,coat=.5),900,loc=(0,0,.1),gr=.026)
    r=random.Random(5)
    for i,(x,y) in enumerate(scatter(12,.66,.2,7)): tube([(x-.09,y,.19),(x,y+.03,.21),(x+.09,y,.19)],.028,mat('#d8240e',None,.12,coat=.9,sss=.2),rot=(0,0,0))
    if 'shrimp' in tops: [piece('shrimp',(.42*math.cos(a),.42*math.sin(a),.17),a,1.45,(.1,0)) for a in(.5,2.2,3.7,5.2)]
    if 'mussel' in tops: [piece('mussel',(d*math.cos(a),d*math.sin(a),.17),a+1.2,1.15) for a,d in((0,0),(1.35,.52),(2.95,.55),(4.45,.52),(6.0,.56))]
    if 'lemon' in tops: [join_under(lambda:citrus('#f2c40e','#ffe75a'),(.62*math.cos(a),.62*math.sin(a),.24),(.5,0,a*.3),1.1) for a in(.9,2.4,4.05,5.6)]
def scoop(x,y,z,r,a,b,seed): 
    ball(r,mat(a,b,.38,5,.9,13,sss=.5,coat=.12),wob=.07,ws=5,seed=seed,loc=(x,y,z),sub=5); torus(r*.93,r*.17,mat(a,b,.4,5,.9,13,sss=.5),wob=.16,seed=seed,loc=(x,y,z-r*.42),nu=70,nv=16)
def sundaecup():
    g=mat('#dff2ff',None,.02,alpha=.55,coat=.4); lathe([(0,.0),(.42,0),(.44,.03),(.14,.08),(.1,.16),(.3,.24),(.62,.42),(.78,.7),(.8,.72),(.76,.71),(.58,.44),(.28,.28),(0,.24)],g,seg=80)
def icecream(tops,cook=1):
    sundaecup(); k=1 if cook else .8
    scoop(-.31,-.02,.78,.36*k,'#ff9cc4','#f77cae',1); scoop(.31,-.02,.78,.36*k,'#fff4d8','#fbe6b8',2)
    if cook: scoop(0,.03,1.18,.36,'#8a5030','#6e3a1e',3)
    if 'chocsauce' in tops:
        def cap(x,y,z,r): lathe([(0,r*1.05),(r*.4,r*.97),(r*.75,r*.72),(r*.98,r*.3),(r*1.0,.22*r)],mat('#2c1006','#1e0a04',.06,2,coat=1),wob=.13,ws=6,loc=(x,y,z),seg=70)
        cap(0,.03,1.18,.375); [tube([(.375*math.sin(a),.03-.375*math.cos(a),1.28),(.39*math.sin(a),.03-.39*math.cos(a),1.28-l)],.035,mat('#2c1006','#1e0a04',.06,2,coat=1)) for a,l in((-.7,.2),(-.1,.28),(.6,.16),(1.2,.2),(-1.3,.15))]
    if 'sprinkles' in tops:
        r=random.Random(9)
        for (x,y,z) in ((0,.03,1.18),(-.31,-.02,.78),(.31,-.02,.78)):
            for i in range(26):
                a=r.random()*6.28; b=.25+r.random()*1.0; d=Vector((math.sin(b)*math.cos(a),math.sin(b)*math.sin(a),math.cos(b)))*.385; t=r.random()*3; q=.032; tube([(x+d.x-q*math.cos(t),y+d.y-q*math.sin(t),z+d.z),(x+d.x+q*math.cos(t),y+d.y+q*math.sin(t),z+d.z)],.014,mat(r.choice(['#ff2f6a','#19b4ff','#ffd91f','#2fd06c','#ffffff','#ff8a1f']),None,.2,coat=.8),smooth=False,res=3)
    if 'cherry' in tops: piece('cherry',(0,.02,1.5),0,1.1)
# ================= what you see ON THE STOVE =================
def pot_fill(kind,c):
    r=.7
    if kind=='ramen': broth(0,r,'#d88a3a' if c else '#c8a878','#b8641c' if c else '#b08e5c'); noodles(.02,.62,mat('#ffe29a' if c else '#f8ecc8','#f6c95c' if c else '#efe0b0',.2,3,sss=.4,coat=.7),.028,30)
    if kind=='pho': broth(0,r,'#c88434' if c else '#cdb58c','#a8601c' if c else '#b89c6c'); noodles(.01,.6,mat('#fffaf0','#f0e8d8',.18,3,sss=.6,coat=.7),.034,20,5); piece('scallion',(.1,0,.06),0,1.2) if c else None
    if kind=='sushi': rice(.68,.68,.14,mat('#fffef6' if c else '#efe9d6','#f2eedd' if c else '#e2dabf',.35,4,sss=.5,coat=.3),900 if c else 700,gr=.028)
    if kind=='dumpling': [dumplet(x,y,0,1.0,i,c) for i,(x,y) in enumerate([(-.32,.22),(.32,.22),(0,-.3)])]
    if kind=='curry': lathe([(0,.02),(.5,.02),(.7,0)],mat('#d8740e' if c else '#d8a04a','#a84806' if c else '#b87a2a',.12,3,.5,6,sss=.2,coat=.9),wob=.04,ws=5,seg=80); [ball(.12,mat('#c06a20','#8a420e',.2,5,.3,coat=.8),sq=(1.1,.9,.7),wob=.4,seed=i,loc=(x,y,.04),sub=3) for i,(x,y) in enumerate(scatter(9,.5,.27,8))]
    if kind=='paella': rice(.68,.68,.08,mat('#ffc62a' if c else '#f8ecc0','#f09c0a' if c else '#ecd890',.25,5,sss=.4,coat=.5),800); [tube([(x-.09,y,.1),(x,y+.03,.12),(x+.09,y,.1)],.028,mat('#d8240e',None,.12,coat=.9)) for x,y in scatter(9,.55,.22,7)]
def skewers(c):
    for y in(-.26,.26):
        tube([(-1.0,y,.18),(1.0,y,.18)],.022,STEEL(),smooth=False)
        for i in range(6): 
            x=-.68+i*.27; m=mat(*(('#9a4a1e','#4e1f09') if c else ('#d87468','#bc504c')),.3,6,.5,12,coat=.6) if i%3!=2 else mat('#d8361c' if y>0 else '#4ea02a','#a81e0a' if y>0 else '#357a18',.2,3,coat=.7,sss=.2)
            box((.23,.32 if i%3!=2 else .3,.28 if i%3!=2 else .22),m,.06,loc=(x,y,.18),rot=(i*.3,0,.05*(i%2)))
def stove(id,c):
    if id=='beach': patty(c)
    elif id=='hotdog': join_under(lambda:wiener(c,.86,.25,.24,.03),(0,-.02,0),(0,0,-.1))
    elif id=='donut': ring(c,.1)
    elif id=='crepe':
        def fn(u,v): a=u*6.283; q=v*.88; return (q*math.cos(a),q*math.sin(a),.02+.015*nz((q*math.cos(a),q*math.sin(a),0),5)+.02*v**8*math.sin(a*14))
        grid(fn,120,24,mat(*(('#f3cf82','#a8621c') if c else ('#fbeec4','#f8e6b0')),.4,4,.12,14,sss=.3,coat=.25,contrast=.45),closeu=True)
    elif id=='kebab': skewers(c)
    elif id=='bbq': ribs(c,0,bool(c))
    elif id=='fishchips': chips(14,.45,.2,.02,c,hi=.1); fillet(c,(0,-.05,.22),.12,.92)
    elif id in('ramen','pho','sushi','dumpling','curry','paella'): pot_fill(id,c)
    else: globals()[id](set(),c)     # pizza, taco, waffle, icecream: the plain dish
def cup(flavor,full):
    F={'cola':('#4a1606','#2a0a02'),'orange':('#ff8a10','#f06a04'),'lemon':('#ffe85a','#f6d020')}
    lathe([(.445,.86),(.46,.98),(.48,1.0)] if full else [(0,.0),(.32,0),(.345,.03),(.46,.98),(.48,1.0)],mat('#d8efff',None,.05,alpha=.42,coat=.3),seg=60,sub=1); torus(.468,.014,mat('#ffffff',None,.05,alpha=.75,coat=1),loc=(0,0,1.0),nv=10)
    if full:
        a,b=F[flavor]; lathe([(0,.0),(.32,0),(.345,.03),(.447,.86),(.43,.88),(0,.88)],mat(a,b,.05,2,coat=.6,sss=.25),seg=60,sub=1)
        r=random.Random(3); [box((.19,.19,.19),mat('#ffffff',None,.03,alpha=.5,coat=1),.04,loc=(x,y,.88),rot=(r.random(),r.random(),r.random())) for x,y in((-.18,.1),(.14,.16),(.05,-.17),(-.2,-.17))]
        [ball(.02,mat('#ffffff',None,.05,alpha=.6,coat=1),loc=(.455*math.sin(q)*(.75+z*.27),-.455*math.cos(q)*(.75+z*.27),z),sub=2) for q,z in [(r.random()*2.4-1.2,.1+r.random()*.75) for _ in range(38)]]
        tube([(.1,.02,.3),(.17,.05,1.0),(.27,.09,1.42)],.045,mat('#ff3f8e',None,.2,coat=.8),smooth=False,res=6)
        if flavor!='cola': join_under(lambda:citrus('#f07a08','#ffa62a') if flavor=='orange' else citrus('#f2c40e','#ffe75a'),(-.4,-.08,1.0),(1.35,.0,.35),1.1)
def plate():
    lathe([(0,.0),(.6,0),(.66,.02),(1.02,.12),(1.08,.145),(1.07,.155),(.98,.14),(.68,.055),(0,.045)],CERAMIC('#fbfcfd'),seg=110); [torus(q,w,mat('#5aa6ee',None,.12,coat=1),sq=.3,loc=(0,0,z),nv=8,nu=100) for q,w,z in((1.02,.05,.146),(.86,.012,.112))]
def p_lemon(): citrus('#f2c40e','#ffe75a')
def p_lime(): citrus('#4c9a1c','#b4e050')
