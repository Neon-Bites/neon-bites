from lib import *; import foods as F
from foods import STEEL,IRON,WOOD,CERAMIC,CREAM
import lib
_marble=lambda *a,**k: lib._mat(*a,**k)
SN,CS=math.sin(ELEV),math.cos(ELEV); FRONT=24; PAD=14
def Y(px,h): return ((h-FRONT)/2-px)/(PX*SN)          # px below the station's top edge -> world y on the worktop
def X(px,w): return (px-w/2)/PX
SHOP=dict(beach='steel',hotdog='steel',kebab='steel',fishchips='steel',pizza='stone',crepe='stone',paella='stone',taco='tile',donut='tile',waffle='tile',curry='tile',icecream='tile',ramen='wood',sushi='wood',dumpling='wood',pho='wood',bbq='wood')
MARBLE=lambda: _marble('#f4f1ec','#a9a29a',.1,1.6,sss=.1,coat=1,contrast=.28,detail=12)
def glow(c,e): return mat(c,None,.5,emit=e)
def topmat(t): return {'steel':STEEL(.22),'stone':MARBLE(),'tile':mat('#f7ecd2','#efdfba',.12,3,coat=1),'wood':WOOD('#9a5c30','#5c2f14')}[t]
def cabinet(w,h,t):
    W,D,H=w/PX,(h-FRONT)/(PX*SN),FRONT/(PX*CS); m=topmat(t)
    box((W,D,.16),m,.045,loc=(0,0,-.08)); f=-D/2+.03
    if t=='steel':
        box((W-.05,D-.1,H-.1),STEEL(.32),.02,loc=(0,0,-.1-(H-.1)/2)); n=max(1,round(W/3.1))
        for i in range(n):
            x=(i+.5)/n*W-W/2; box((W/n-.12,.05,H-.2),STEEL(.26),.03,loc=(x,f,-.13-(H-.2)/2)); tube([(x+W/n*.18,f-.05,-.3),(x+W/n*.18,f-.13,-.3),(x+W/n*.4,f-.13,-.3),(x+W/n*.4,f-.05,-.3)],.032,STEEL(.12))
    elif t=='stone':
        box((W-.06,D-.1,H-.1),mat('#6a5548','#57463b',.8,5,.4,20),0,loc=(0,0,-.1-(H-.1)/2)); r=random.Random(3); y0=-.17
        for row in range(3):
            x=-W/2+.05-(row%2)*.25
            while x<W/2-.05:
                a,b=max(x,-W/2+.04),min(x+.48,W/2-.04)
                if b-a>.08: box((b-a-.025,.1,.145),mat(*r.choice([('#b4583a','#8e3e26'),('#c46a46','#9c4a2e'),('#a04a30','#7c3420')]),.7,6,.5,24),.018,loc=((a+b)/2,f+.0,y0-.07-row*.165))
                x+=.5
    elif t=='tile':
        box((W-.06,D-.1,H-.1),mat('#fbf6ea',None,.5),0,loc=(0,0,-.1-(H-.1)/2)); s=(H-.12); n=round((W-.08)/s); s2=(W-.08)/n
        for i in range(n):
            x=-W/2+.04+(i+.5)*s2; box((s2-.02,.06,s-.02),mat('#1c57b0' if i%2 else '#fdf8ec',None,.1,coat=1),.02,loc=(x,f,-.13-s/2+.02)); q=mat('#ffc62a' if i%2 else '#d8391c',None,.1,coat=1); p=mat('#fdf8ec' if i%2 else '#1c57b0',None,.1,coat=1)
            cyl(.07,.02,q,.005,seg=20,loc=(x,f-.025,-.13-s/2+.02),rot=(math.pi/2,0,0)); [ball(.05,p,sq=(1.4,.5,.3),loc=(x+.13*math.cos(a),f-.032,-.13-s/2+.02+.13*math.sin(a)),rot=(math.pi/2,0,a) if 0 else (0,-a,0),sub=2) for a in[math.pi/4+k*math.pi/2 for k in range(4)]]
    else:
        box((W-.05,D-.1,H-.1),WOOD('#5a3018','#3a1c0c'),.02,loc=(0,0,-.1-(H-.1)/2)); n=max(1,round(W/1.55))
        for i in range(n): x=(i+.5)/n*W-W/2; box((W/n-.09,.06,H-.18),WOOD('#8a4c26','#542a12'),.03,loc=(x,f,-.13-(H-.2)/2)); torus(.055,.016,mat('#e0b050',None,.2,metal=1),loc=(x,f-.05,-.36),rot=(math.pi/2,0,0),nu=24,nv=8)
    return W,D,H
def embers(x0,x1,y0,y1,z,n,seed=2):
    r=random.Random(seed)
    for i in range(n): ball(.09,glow('#ff5a00',.95) if r.random()<.3 else mat('#3a2a26','#120c0a',.8,8,.6,20),wob=.4,seed=i,loc=(x0+(x1-x0)*r.random(),y0+(y1-y0)*r.random(),z+r.random()*.04),sub=2)
LIFT=dict(pot=15,oven=5,waffle=6,disc=4,bbq=5,icecream=4,fryer=0,grill=4,roller=3,plancha=3)   # px the food sits above the worktop
def equip(id,x,y,w):
    st=STEEL(.16); ir=IRON(); r=random.Random(id)
    if id=='beach' or id=='kebab':
        s=w/2; box((2*s+.12,2.08,.1),st,.04,loc=(x,y+.06,.03)); box((2*s-.04,1.92,.04),mat('#1a1513','#0c0908',.7,6,.3),.02,loc=(x,y+.06,.075)); embers(x-s+.1,x+s-.1,y-.8,y+.9,.06,70 if id=='beach' else 120,int(x*7)+50)
        nb=11
        for i in range(nb): bx=x-s+.1+(2*s-.2)*i/(nb-1); box((.085,1.86,.07),ir,.025,loc=(bx,y+.06,.17))
        for sy in(-.62,.72): box((2*s-.06,.05,.05),ir,.015,loc=(x,y+sy,.12))
    elif id=='hotdog':
        s=w/2; box((2*s+.1,1.95,.14),st,.05,loc=(x,y+.05,.04))
        for i in range(7): lathe([(0,-s+.06),(.1,-s+.06),(.115,-s+.09),(.115,s-.09),(.1,s-.06),(0,s-.06)],mat('#e4e8ec',None,.09,metal=1),sub=1,seg=32,loc=(x,y-.72+i*.255,.14),rot=(0,math.pi/2,0))
    elif id=='taco':
        s=w/2; box((2*s+.06,2.0,.12),st,.04,loc=(x,y+.05,.04)); box((2*s-.08,1.84,.06),mat('#4a4d52','#33353a',.2,2,.05,30,metal=.9,coat=.4),.03,loc=(x,y+.05,.1)); 
    elif id=='crepe':
        cyl(1.02,.12,st,.03,loc=(x,y+.02,0)); cyl(.96,.17,mat('#2a2b2f','#1a1b1e',.25,4,.06,40,metal=.6,coat=.5),.03,loc=(x,y+.02,0),seg=80)
    elif id=='pizza':
        br=lambda: mat(*r.choice([('#b85c3c','#8e4026'),('#c87048','#a04e30'),('#a34c32','#7e3622')]),.75,6,.5,22); d0,d1=y+.42,y+1.55; hh=1.02; ow=.72
        box((2.12,2.2,.1),mat('#b8b0a4','#8e867a',.6,5,.4,18),.04,loc=(x,y+.15,.04)); box((1.96,d1-d0-.1,hh-.05),mat('#7c4632','#5c3020',.8,5,.4),.05,loc=(x,(d0+d1)/2+.08,hh/2))
        for row in range(7):
            z=.12+row*.145
            for c in range(-1,6):
                bx=x-.98+c*.36+(row%2)*.18; a,b=max(bx,x-1),min(bx+.35,x+1); cx=(a+b)/2
                if b-a<.06: continue
                if abs(cx-x)<ow+.02 and z<.38+math.sqrt(max(0,(ow+.02)**2-(cx-x)**2))*.62: continue
                box((b-a-.02,.12,.128),br(),.02,loc=(cx,d0,z+.02))
        for k in range(11): a=math.pi*(k+.5)/11; box((.15,.18,.2),br(),.025,loc=(x+(ow+.05)*math.cos(a),d0-.04,.34+(ow+.05)*.66*math.sin(a)),rot=(0,-a+math.pi/2+math.pi/2,0))
        def arch(u,v): a=math.pi*u; return (x+ow*math.cos(a)*(1),d0-.065-.002*v,.1+v*(.26+ow*.62*math.sin(a)))
        grid(arch,40,6,mat('#150804',None,.9)); [lathe([(0,0),(.1,.02),(.13,.1),(.09,.1*s),(.03,.17*s),(0,.2*s)],glow(c,.45),seg=20,loc=(x+dx,d0-.09-.012*i,.12),rot=(0,dx*.5,0),scale=(1.15,.3,1)) for i,(dx,s,c,e) in enumerate([(-.42,2,'#f04a08',7),(-.2,2.9,'#f8700c',8),(.06,3.4,'#f8860c',9),(.28,2.7,'#f8700c',8),(.45,1.9,'#f04a08',7),(-.06,2,'#ffc81c',9),(.16,1.6,'#ffd838',9)])]
        for k in range(3): a=[-.3,.05,.32][k]; tube([(x+a-.25,d0-.12,.13),(x+a+.25,d0-.1,.15)],.05,mat('#4a2c18','#24120a',.8,6,.6),smooth=False)
        area((x,d0-.35,.45),.6,9,(1,.5,.15),target=(x,y-1,0))
        for row in range(3): 
            for c in range(5): box((.38,.12 if 0 else .3,.05),br(),.02,loc=(x-.78+c*.39,d0+.3+row*.32,hh+.02))
    elif id=='waffle':
        cyl(1.0,.12,mat('#1d1e22','#121316',.3,4,coat=.6),.05,loc=(x,y,0)); cyl(.94,.17,st,.03,loc=(x,y,0))
        def pl(u,v):
            px,pv=(u-.5)*1.78,(v-.5)*1.78; q=lambda t: min(1,max(0,(abs(((t*3+.5)%1)-.5)*2-.35)*7)); rr=math.hypot(px,pv); f=min(1,.9/max(rr,1e-6)); px,pv=px*f,pv*f; return (px,pv,.2-.06*(1-(1-q(px))*(1-q(pv))) if 0 else .16+.05*(q(px)*q(pv)))
        g=mat('#34363b','#232428',.28,4,metal=.7,coat=.4); o=grid(pl,110,110,g,loc=(x,y,.02)); 
        def lid(): cyl(.98,.16,mat('#c8202a','#a01018',.15,3,coat=1),.06); torus(.9,.03,st,loc=(0,0,.16)); box((1.5,1.5,.04),g,.02,loc=(0,0,-.02)); [box((.2,.2,.07),g,.03,loc=(a*.33,b*.33,-.05)) for a in range(-2,3) for b in range(-2,3) if a*a+b*b<7]; tube([(-.2,.95,.08),(-.2,1.12,.08),(.2,1.12,.08),(.2,.95,.08)],.05,mat('#17181b',None,.35))
        join_under(lid,(x,y+1.3,.62),(-1.95+math.pi,0,0),.92)
    elif id=='bbq':
        s=min(w/2,1.35); box((2*s,1.95,.2),mat('#1b1c1f','#101113',.35,5,.1,30,coat=.4),.07,loc=(x,y+.02,.03)); embers(x-s+.15,x+s-.15,y-.8,y+.8,.12,80,int(x*5)+60); 
        for i in range(17): tube([(x-s+.1,y-.82+i*.103,.21),(x+s-.1,y-.82+i*.103,.21)],.024,st,smooth=False)
        def lid(u,v): a=u*math.pi*.62+.2; q=.75; return (x+(v-.5)*2*(s-.02),y+1.0+.62-q*math.cos(a)*.95,.12+q*math.sin(a)*1.05)
        o=grid(lid,24,10,mat('#232428','#141518',.2,4,.06,30,coat=.9)); o.modifiers.new('s','SOLIDIFY').thickness=.06
        tube([(x-.4,y+.95,.42),(x-.4,y+.82,.5),(x+.4,y+.82,.5),(x+.4,y+.95,.42)],.045,mat('#c08a4a','#8a5a28',.4,4)); cyl(.12,.05,mat('#fafafa',None,.2,coat=1),loc=(x,y+1.0,.72),rot=(1.1,0,0))
    elif id in('donut','fishchips'):
        s=min(w/2-.06,1.2); box((2*s+.1,2.06,.14),st,.05,loc=(x,y+.05,.03)); box((2*s-.12,1.84,.04),mat('#6a6f76',None,.3,metal=1),.02,loc=(x,y+.05,.09))
        def oil(u,v): p=(x+(u-.5)*(2*s-.18),y+.05+(v-.5)*1.78); return (*p,.15+.008*nz((*p,0),3.2)+.004*nz((*p,0),8))
        grid(oil,60,60,mat('#e39a14','#c87a08',.04,2,coat=1,sss=.2)); q=random.Random(int(x*9)+3)
        [ball(.02+q.random()*.03,mat('#ffe9a8',None,.05,coat=1,alpha=.8),sq=(1,1,.6),loc=(x+(q.random()-.5)*(2*s-.3),y+.05+(q.random()-.5)*1.7,.13),sub=2) for _ in range(55)]
        wm=mat('#d8dce0',None,.15,metal=1)
        for i in range(9): bx=x-s+.16+(2*s-.32)*i/8; tube([(bx,y-.82,.2),(bx,y-.8,.13),(bx,y+.9,.13),(bx,y+.92,.2)],.011,wm,smooth=False)
        for i in range(8): by=y-.7+i*.22; tube([(x-s+.13,by,.2),(x-s+.15,by,.13),(x+s-.15,by,.13),(x+s-.13,by,.2)],.011,wm,smooth=False)
        tube([(x-s+.12,y-.84,.22),(x+s-.12,y-.84,.22),(x+s-.12,y+.93,.22),(x-s+.12,y+.93,.22)],.028,wm,cyc=True,smooth=False); tube([(x-.1,y+.93,.22),(x-.1,y+1.25,.42),(x-.1,y+1.75,.5)],.026,wm); tube([(x+.1,y+.93,.22),(x+.1,y+1.25,.42),(x+.1,y+1.75,.5)],.026,wm); box((.3,.62,.12),mat('#16171a',None,.4,coat=.3),.05,loc=(x,y+1.62,.5),rot=(.1,0,0))
    elif id=='icecream':
        cyl(.86,.07,st,.03,loc=(x,y,0)); cyl(.8,.075,mat('#50555c',None,.3,metal=1),loc=(x,y,0)); [box((1.4*math.sqrt(1-(k*.2)**2),.03,.02),st,.006,loc=(x,y+k*.16,.085)) for k in range(-4,5)]
        box((1.7,.9,1.25),mat('#f7fbfd',None,.14,coat=1),.12,loc=(x,y+1.32,.62)); box((1.5,.04,.62),st,.03,loc=(x,y+.86,.78)); box((1.2,.03,.2),mat('#3cc4ee',None,.15,coat=1),.02,loc=(x,y+.84,.3))
        for dx,c in((-.42,'#ff9cc4'),(0,'#8a5030'),(.42,'#fff4d8')): cyl(.1,.34,st,.02,loc=(x+dx,y+.66,.72)); lathe([(0,0),(.05,0),(.085,.12),(.085,.16),(0,.16)],mat('#22252a',None,.3),loc=(x+dx,y+.66,.58),sub=1); tube([(x+dx,y+.66,1.05),(x+dx,y+.5,1.22)],.03,st); ball(.07,mat(c,None,.15,coat=1),loc=(x+dx,y+.48,1.24))
    else:   # pots: every soup shop has its own kind
        kind={'ramen':('#b9bec5','steel'),'pho':('#b9bec5','steel'),'curry':('#d8763a','copper'),'sushi':('#d8a860','wood'),'dumpling':('#d8a860','bamboo'),'paella':('#1b1c1f','pan')}[id]
        z=LIFT['pot']/(PX*CS); [cyl(.9,.06,ir,.02,loc=(x,y,0))]; [box((.08,.5,.06),ir,.02,loc=(x+.8*math.cos(a),y+.8*math.sin(a),.05),rot=(0,0,a+1.57)) for a in[k*math.pi/2+.78 for k in range(4)]]
        if kind[1]!='pan': 
            for k in range(26): a=k*math.tau/26; ball(.035,glow('#2a8aff',1.3),sq=(.7,.7,1.8),loc=(x+.79*math.cos(a),y+.79*math.sin(a),.08),sub=2)
        m={'steel':STEEL(.14),'copper':mat('#e08848','#b8622a',.16,4,.05,14,metal=1),'wood':WOOD('#dcb070','#b07c3c'),'bamboo':WOOD('#e2b970','#b98842'),'pan':IRON()}[kind[1]]; R_=.84; top=z+.2
        lathe([(0,.06),(R_-.06,.06),(R_,.12),(R_,top-.02),(R_+.03,top),(R_-.02,top+.02),(R_-.07,top-.02),(R_-.08,z-.1),(0,z-.1)],m,sub=1,seg=90,loc=(x,y,0))
        if kind[1] in('wood','bamboo'): [torus(R_+.005,.026,mat('#e0a838' if id=='sushi' else '#a87432',None,.25,metal=.8 if id=='sushi' else 0),loc=(x,y,q),nv=8,nu=90) for q in(.2,top-.1)]
        if kind[1]=='bamboo': [box((2*math.sqrt(.72**2-k*k*.01),.06,.03),m,.008,loc=(x,y+k*.1,z-.02)) for k in range(-7,8)]
        elif id=='sushi': cyl(.74,.02,WOOD('#c89a58','#a87434'),loc=(x,y,z-.04))
        elif id=='paella': cyl(.76,.02,mat('#2c2620','#1a1613',.12,3,coat=1),loc=(x,y,z-.05))
        else:
            def wat(u,v): a=u*math.tau; q=v*.765; p=(q*math.cos(a),q*math.sin(a)); return (x+p[0],y+p[1],z-.015+.012*nz((*p,x),6))
            grid(wat,60,20,mat('#9cc4d4' if id!='curry' else '#c8b080','#6a9cb0' if id!='curry' else '#a88a58',.03,2,coat=1),closeu=True)
        if kind[1] in('steel','copper','pan'):
            for s in(-1,1): tube([(x+s*R_,y-.2,top-.12),(x+s*(R_+.2),y-.16,top-.1),(x+s*(R_+.2),y+.16,top-.1),(x+s*R_,y+.2,top-.12)],.042,m if kind[1]!='pan' else mat('#c8302a',None,.25,coat=.8))
def props(id,xs,yy):
    """little things standing at the back of the worktop, between the cookers"""
    r=random.Random(id+'p'); 
    def oil(): lathe([(0,0),(.13,0),(.14,.03),(.14,.36),(.05,.5),(.045,.62),(0,.62)],mat('#c8a018',None,.05,coat=1,alpha=.85)); cyl(.05,.08,mat('#2a2a2a',None,.4),loc=(0,0,.62))
    def salt(): lathe([(0,0),(.1,0),(.1,.24),(.07,.28)],mat('#eef4f8',None,.08,alpha=.6,coat=1),sub=1); cyl(.09,.15,mat('#fff',None,.7) if 0 else mat('#ffffff',None,.7)); ball(.085,STEEL(.12),sq=(1,1,.7),loc=(0,0,.28))
    def pep(): lathe([(0,0),(.1,0),(.11,.04),(.07,.14),(.09,.26),(.06,.32),(.085,.4),(.03,.46),(0,.47)],WOOD('#6a3818','#3e1e0a'))
    def crock():
        lathe([(0,0),(.17,0),(.19,.05),(.18,.34),(.16,.34),(.16,.1),(0,.1)],CERAMIC(r.choice(['#e8e2d4','#3c6a8c','#c8452c']))); 
        for k in range(4): a=k*1.6; tube([(.05*math.cos(a),.05*math.sin(a),.12),(.15*math.cos(a),.12*math.sin(a),.62)],.022,WOOD('#c88f52','#9a6430'),smooth=False); ball(.07,WOOD('#c88f52','#9a6430') if k%2 else STEEL(.15),sq=(1,.4,1.5),loc=(.165*math.cos(a),.13*math.sin(a),.68),sub=3)
    for i,x in enumerate(xs): join_under([oil,crock,salt,pep][i%4],(x,yy,0),(0,0,r.random()),.95)
class Inst:
    """many copies of one topping without rebuilding its geometry"""
    def __init__(s,id,n=3):
        s.c=[]
        for i in range(n):
            before=set(bpy.data.objects); e=F.piece(id); col=bpy.data.collections.new('i')
            for o in set(bpy.data.objects)-before: S().collection.objects.unlink(o); col.objects.link(o)
            s.c.append(col)
    def at(s,loc,rot,sc): o=bpy.data.objects.new('i',None); o.instance_type='COLLECTION'; o.instance_collection=R.choice(s.c); S().collection.objects.link(o); o.location=loc; o.rotation_euler=rot; o.scale=(sc,)*3
def pan(id,cx,cy,w,d):
    st=STEEL(.13); z=.1; t=.09
    for a,b,c,e in((w,t,0,-d/2),(w,t,0,d/2),(t,d,-w/2,0),(t,d,w/2,0)): box((a+t,b,z+.03) if b==t and a==w else (a,b+t,z+.03),st,.035,loc=(cx+c,cy+e,z/2))
    box((w,d,.03),mat('#7c838b','#646a72',.3,5,metal=1),0,loc=(cx,cy,.015)); r=random.Random(id); iw,idp=w-.16,d-.16
    if id=='bun':
        n=max(2,round(iw/1.0)); s=min(iw/n/1.72,.62); 
        for row in range(3):
            for i in range(n): join_under(lambda:(F.botbun(),F.topbun(.2)),(cx-iw/2+(i+.5)*iw/n,cy-idp/2+(row+.5)*idp/3,.06),(.12*(r.random()-.5),.1*(r.random()-.5),r.random()*3),s*1.02)
        return
    if id in F.SAUCE and id not in('ketchup','mustard'):
        def f(u,v): p=(cx+(u-.5)*iw,cy+(v-.5)*idp); d2=math.hypot(p[0]-cx-.1,p[1]-cy); return (*p,.1+(.05 if id in('tartar','yogurt') else .012)*(nz((*p,0),2.2)+.5*math.sin(d2*11)))
        grid(f,90,90,mat(*F.SAUCE[id],.38,3,sss=.2,coat=.12,cr=.3))
        for x,y in scatter(40,1,.13,3):
            p=(cx+x*iw*.45,cy+y*idp*.45,.13)
            if id=='tartar': box((.06,.05,.05),mat('#5c8a2c',None,.3),.01,loc=p,rot=(1,x*9,y*9))
            if id=='chillioil': ball(.022,mat('#ffb020' if x>0 else '#7a0a04',None,.3),loc=p,sub=2)
        ball(.2,STEEL(.1),sq=(1,.85,.35),loc=(cx+.15,cy-.1,.14)); tube([(cx+.25,cy,.17),(cx+iw*.4,cy+idp*.5,.45),(cx+iw*.5,cy+idp*.62,.62)],.035,STEEL(.1)); return
    if id in('ketchup','mustard'):
        for row in range(3):
            for i in range(max(2,round(iw/.5))): n=max(2,round(iw/.5)); F.piece(id,(cx-iw/2+(i+.5)*iw/n,cy-idp/2+(row+.45)*idp/3,.03),0,1.55)
        return
    sz=dict(lettuce=1.5,cheese=1.35,tomato=1.5,onion=1.45,sprinkles=1.6,coleslaw=1.6,peas=1.45,roe=1.5,naan=2.0,salsa=1.5,guac=1.5,sourcream=1.7,cream=1.7,egg=1.5,cherry=1.5,scallion=1.4,coriander=1.6,basil=1.5).get(id,1.4)
    I=Inst(id,3); sp=.42*sz*.72
    for layer in range(3):
        ny=max(1,round(idp/sp)); nx=max(1,round(iw/sp))
        for j in range(ny-(layer>1)):
            for i in range(nx-(layer>1)):
                x=(i+.5+(layer%2)*.35)/nx; y=(j+.5+(layer>1)*.5)/ny
                if x>1 or y>1: continue
                flat=id in('cream','sourcream','cherry','egg'); 
                if layer>0 and id in('cream','sourcream','egg'): continue
                I.at((cx-iw/2+x*iw+(r.random()-.5)*.1,cy-idp/2+y*idp+(r.random()-.5)*.1,.03+layer*.085*sz),(0 if flat else (r.random()-.5)*.7,0 if flat else (r.random()-.5)*.7,r.random()*6.28),sz*(.8+.15*r.random())*.8)
def cook(j):
    id,w,h,n=j['id'],j['w'],152,j['n']; t=SHOP[id]; W,D,H=cabinet(w,h,t); yy=Y(93,h); pit=w/n/PX
    for i in range(n): equip(id,(i+.5)*pit-W/2,yy,pit-.1)
    f=-D/2-.02
    for i in range(n):
        x=(i+.5)*pit-W/2+(.75 if n==4 else 1.0); cyl(.1,.09,mat('#17181b',None,.3,coat=.6),.02,loc=(x,f,-.36),rot=(math.pi/2,0,0)); box((.03,.02,.12),mat('#ff5a2a',None,.4),.004,loc=(x,f-.095,-.33)); ball(.035,glow('#ff8a20',1),loc=(x+.2,f-.01,-.36),sub=2)
    if id not in('pizza','waffle','bbq','icecream','donut','fishchips'): props(id,[(i+1)*pit-W/2 for i in range(n-1)]+[W/2-.3],Y(16,h))
    tube([(-W/2+.15,Y(5,h),.0),(-W/2+.15,Y(5,h),.16),(W/2-.15,Y(5,h),.16),(W/2-.15,Y(5,h),0)],.03,STEEL(.12) if t!='stone' else mat('#c89a4a',None,.2,metal=1),smooth=False)
    return w,h
def bar(j):
    w,h=462,152; W,D,H=cabinet(w,h,SHOP[j['id']])
    for id,x,cw in j['pans']: pan(id,X(x+cw/2,w),Y(73,h),(cw-7)/PX,(98)/(PX*SN)); box((cw/PX-.3,.03,.3),mat('#24262b',None,.35,coat=.5),.02,loc=(X(x+cw/2,w),-D/2-.17,-.37))
    return w,h
def drinks(j):
    w,h=186,114; W,D,H=cabinet(w,h,j['t']); y=Y(83,h); red=mat('#d0141c','#b00a14',.1,2,coat=1)
    box((W-.3,.95,1.0),red,.12,loc=(0,.2,.5)); box((W-.4,1.3,.26),red,.1,loc=(0,-.05,1.0)); box((W-.6,.03,.5),STEEL(.18),.03,loc=(0,-.29,.42)); box((W-.35,.05,.05),mat('#ffd24a',None,.15,metal=1),.015,loc=(0,-.71,.9))
    box((W-.24,.95,.07),STEEL(.2),.03,loc=(0,y+.02,.03)); [box((W-.4,.03,.02),mat('#2a2c30',None,.4),.004,loc=(0,y-.32+k*.09,.075)) for k in range(8)]
    for px,c in j['taps']:
        x=X(px,w); cyl(.1,.2,STEEL(.1),.02,loc=(x,y+.32,.72)); cyl(.055,.12,mat('#1b1c1f',None,.3),.01,loc=(x,y+.32,.62)); cyl(.17,.05,mat('#ffffff',None,.1,coat=1),.015,loc=(x,-.7,1.02),rot=(math.pi/2,0,0)); cyl(.13,.06,mat(c,None,.08,coat=1),.015,loc=(x,-.7,1.02),rot=(math.pi/2,0,0))
    return w,h
def rack(j):
    w,h=152,114; W,D,H=cabinet(w,h,j['t']); y=Y(83,h); box((W-.3,1.5,.08),STEEL(.18),.04,loc=(0,y+.32,.03)); box((W-.42,1.36,.03),mat('#22252a','#191b1f',.5,4,.2,40),.02,loc=(0,y+.32,.08))
    for i in range(3): torus(.36,.022,mat('#e03a30',None,.2,coat=.8),loc=(X(w/3*(i+.5),w),y,.1),nv=8)
    tube([(-W/2+.3,D/2-.25,0),(-W/2+.3,D/2-.25,.42),(W/2-.3,D/2-.25,.42),(W/2-.3,D/2-.25,0)],.035,STEEL(.1)); m=mat('#ffffff',None,.08,coat=1)
    for i in range(3): 
        for k in range(4): lathe([(.2,0),(.15,.3),(.17,.31),(.21,.02)],m,loc=(X(w/3*(i+.5),w),D/2-.5,.02+k*.07),seg=30,sub=1)
    return w,h
def warmer(j):
    w,h=140,114; W,D,H=cabinet(w,h,j['t']); y=Y(83,h); st=STEEL(.14); box((W-.24,1.55,.08),st,.04,loc=(0,y+.4,.03)); box((W-.36,1.4,.02),mat('#ffd9a0','#f6b868',.25,3,emit=0,coat=.6),.01,loc=(0,y+.4,.08))
    for sx in(-1,1): tube([(sx*(W/2-.16),D/2-.3,0),(sx*(W/2-.16),D/2-.3,1.0),(sx*(W/2-.16),D/2-.6,1.08)],.04,st); box((.02,1.3,.55),mat('#dff4ff',None,.02,alpha=.22,coat=1),.005,loc=(sx*(W/2-.13),y+.42,.36))
    box((W-.2,.2,.14),st,.05,loc=(0,D/2-.6,1.06))
    for i in range(3):
        x=X(24+46*i,w); lathe([(.05,.3),(.08,.27),(.27,.04),(.3,0),(.27,0),(.06,.22),(0,.23)],mat('#e0541a','#c23c0c',.12,2,coat=1),loc=(x,D/2-.72,.72)); ball(.13,glow('#ffc84a',1.3),sq=(1,1,.7),loc=(x,D/2-.72,.74)); area((x,D/2-.8,.66),.35,7,(1,.55,.2),target=(x,y,0))
    return w,h
def trash(j):
    w,h=146,114; W,D,H=cabinet(w,h,j['t']); y=Y(78,h); g=mat('#2f9a45','#237a34',.18,3,coat=.8)
    lathe([(0,0),(.5,0),(.53,.04),(.62,1.0),(.6,1.0),(.52,.2),(0,.15)],g,seg=60,sub=1,loc=(0,y,.02)); [tube([((.515+.09*z)*math.sin(a),y-(.515+.09*z)*math.cos(a),z) for z in(.1,.5,.9)],.018,mat('#1f7030',None,.3,coat=.6)) for a in[k*.35-1.4 for k in range(9)]]; torus(.62,.045,STEEL(.12),loc=(0,y,1.0),nv=12)
    def lid(): lathe([(0,.16),(.3,.14),(.58,.05),(.66,0),(.6,-.02),(0,.08)],g,seg=60); tube([(-.13,0,.14),(-.11,0,.25),(.11,0,.25),(.13,0,.14)],.035,STEEL(.12))
    join_under(lid,(0,y+(.62 if j['open'] else 0),1.05+(.42 if j['open'] else 0)),(1.15 if j['open'] else 0,0,0))
    if j['open']: [ball(.16,mat(c,None,.6,bump=.8,bscale=9),wob=.5,seed=i,loc=(x,y+q,.9),sub=3) for i,(x,q,c) in enumerate([(-.25,0,'#f0ece0'),(.2,.1,'#c89a5a'),(.02,-.2,'#d8d0bc'),(.3,-.15,'#7a9a4a')])]
    return w,h
def floor(j):
    """serving counter (top 120px) with the kitchen floor below: 960 x 290"""
    t=j['t']; W=20.4; D=122/(PX*SN); ys=0; r=random.Random(t)
    top=lambda p: (141-p)/(PX*SN)       # px from sprite top -> y on z=0
    y1,y0=top(8),top(118); cy,d=(y0+y1)/2,y1-y0
    if t in('steel','wood'):
        a=[('#d09a5c','#a8703a'),('#c58c50','#9c6432'),('#dba86a','#b57e44')] if t=='steel' else [('#8a5028','#542a10'),('#7a4420','#48220c'),('#965a2e','#5e3014')]
        n=5
        for i in range(n):
            x=-W/2-r.random()*3
            while x<W/2: l=3+r.random()*3; box((l-.012,d/n-.012,.3),WOOD(*r.choice(a)),.02,loc=(x+l/2,y0+(i+.5)*d/n,-.15)); x+=l
    elif t=='stone': box((W,d,.3),mat('#f6f3ee','#9c948b',.07,.7,coat=1,contrast=.26,detail=14),.05,loc=(0,cy,-.15))
    else:
        nx=24; s=W/nx; ny=round(d/s)
        for i in range(nx):
            for k in range(ny): box((s-.03,d/ny-.03,.3),mat(*(('#fbf0d6','#f2e2bc') if (i+k)%2 else ('#f3d79a','#e8c47c')),.1,3,coat=1),.03,loc=(-W/2+(i+.5)*s,y0+(k+.5)*d/ny,-.15))
        box((W,d,.26),mat('#d8cbb0',None,.7),0,loc=(0,cy,-.15))
    e={'steel':STEEL(.15),'stone':mat('#d8ae5a',None,.18,metal=1),'tile':mat('#1c57b0',None,.1,coat=1),'wood':mat('#d8ae5a',None,.2,metal=1)}[t]
    box((W,.24,.2),e,.07,loc=(0,y1+.05,.02)); box((W,.1,.34),e if t!='steel' else WOOD('#b07a44','#8a5628'),.04,loc=(0,y0-.03,-.14))
    z=-.9; f1=y0+1.0; f0=f1-9.4; fs={'steel':('#dfe9ec','#cfdcdf',1.0),'stone':('#c4714a','#a8552f',1.15),'tile':('#f6f1e4','#2f6cb8',.85),'wood':('#6a3c1e','#40210e',0)}[t]
    box((W,10,.1),mat('#a8a49c' if t!='wood' else '#1c0e06',None,.8),0,loc=(0,(f0+f1)/2,z-.12))
    if t=='wood':
        for i in range(10):
            x=-W/2-r.random()*3
            while x<W/2: l=3+r.random()*3; box((l-.02,.92,.1),WOOD(*r.choice([('#7a4824','#4c260f'),('#6a3c1c','#40200c'),('#865230','#563016')])),.02,loc=(x+l/2,f1-i*.94-.4,z)); x+=l
    else:
        s=fs[2]; 
        for i in range(int(W/s)+1):
            for k in range(int(9.4/s)+1):
                c=(fs[0],fs[1]) if t!='tile' else (('#f8f3e6','#eee6d2') if (i+k)%2 else ('#2f6cb8','#22569a')); g=(i*7+k*13)%5
                if t=='steel' and (i+k)%2: c=('#a9c4cc','#98b6bf')
                if t=='stone' and g<2: c=('#b8633c','#9a4a28')
                box((s-.012,s-.012,.1),mat(*c,.14 if t!='stone' else .4,3,.05,8,coat=.9 if t!='stone' else .3),.022,loc=(-W/2+(i+.5)*s,f1-(k+.5)*s,z))
                if t=='tile': cyl(.13,.01,mat('#e0401c' if (i+k)%2 else '#ffc62a',None,.12,coat=1),.004,loc=(-W/2+(i+.5)*s,f1-(k+.5)*s,z+.05),seg=20)
    return None
def do(j):
    k=j['k']
    if __name__=='scenes': import kit2
    if k=='floor': 
        ibl(1.35,3.2); area((-3,9,6.5),20,900,(1,.98,.94),(0,0,0),sy=2.5); floor(j); camera(960,290,141/290,j.get('res',2)); S().render.film_transparent=False; return
    if k in globals() and k in('cook','bar','drinks','rack','warmer','trash'):
        w,h=globals()[k](j); sp=max(1,w/300); 
        ibl(1.1,3.3); area((0,5,4),w/PX,60*sp,(1,1,1),sy=1.2)
        pt=PAD if h>120 else 38; camera(w+2*PAD,h+PAD+pt,(pt+(h-FRONT)/2)/(h+PAD+pt),j.get('res',2)); catcher(30,-FRONT/(PX*CS)); return
    import world3d; world3d.do(j)
