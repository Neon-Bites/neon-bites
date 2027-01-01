"""Shared Blender helpers. 1 Blender unit = 50 game pixels. Camera looks down 40 degrees."""
import bpy, math, random
from mathutils import Vector, Matrix, noise
PX=50.0; ELEV=math.radians(40)
R=random.Random(7)
S=lambda: bpy.context.scene

def reset(samples=48, threads=1):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    MATS.clear(); s=S(); s.render.engine='CYCLES'; c=s.cycles
    c.device='CPU'; c.samples=samples; c.use_denoising=True; c.denoiser='OPENIMAGEDENOISE'
    c.max_bounces=8; c.transparent_max_bounces=12; c.sample_clamp_indirect=4; c.caustics_reflective=False; c.caustics_refractive=False
    s.render.threads_mode='FIXED'; s.render.threads=threads
    s.render.film_transparent=True; s.render.image_settings.file_format='PNG'; s.render.image_settings.color_mode='RGBA'
    s.view_settings.view_transform='Khronos PBR Neutral'; s.render.resolution_percentage=100
    w=bpy.data.worlds.new('w'); s.world=w; w.use_nodes=True
    R.seed(7)

def lin(h):
    if not isinstance(h,str): return tuple(h)+((1,) if len(h)==3 else ())
    v=[int(h[i:i+2],16)/255 for i in (1,3,5)]
    return tuple((x/12.92 if x<=.04045 else ((x+.055)/1.055)**2.4) for x in v)+(1,)
MATS={}
def mat(c1,c2=None,rough=.45,scale=4,bump=0,bscale=None,sss=0,coat=0,trans=0,metal=0,emit=0,contrast=.5,ior=1.45,stretch=None,kind='noise',sheen=0,alpha=1,cr=.06,detail=6):
    key=(c1,c2,rough,scale,bump,bscale,sss,coat,trans,metal,emit,contrast,ior,stretch,kind,sheen,alpha,cr,detail)
    if key in MATS: return MATS[key]
    m=bpy.data.materials.new('m'); m.use_nodes=True; nt=m.node_tree; N=nt.nodes; L=nt.links
    b=next(n for n in N if n.type=='BSDF_PRINCIPLED'); I=b.inputs
    I['Base Color'].default_value=lin(c1); I['Roughness'].default_value=rough; I['Metallic'].default_value=metal; I['IOR'].default_value=ior
    I['Subsurface Weight'].default_value=sss; I['Subsurface Radius'].default_value=(1,.45,.25); I['Subsurface Scale'].default_value=.09
    I['Coat Weight'].default_value=coat; I['Coat Roughness'].default_value=cr; I['Transmission Weight'].default_value=trans; I['Alpha'].default_value=alpha
    I['Sheen Weight'].default_value=sheen
    if emit: I['Emission Color'].default_value=lin(c1); I['Emission Strength'].default_value=emit
    if c2 or bump:
        tc=N.new('ShaderNodeTexCoord'); mp=N.new('ShaderNodeMapping'); L.new(tc.outputs['Object'],mp.inputs[0])
        if stretch: mp.inputs['Scale'].default_value=stretch
    if c2:
        if kind=='brick':
            t=N.new('ShaderNodeTexBrick'); t.inputs['Scale'].default_value=scale; t.inputs['Color1'].default_value=lin(c1); t.inputs['Color2'].default_value=lin(c2); t.inputs['Mortar'].default_value=lin('#8a7a6a'); L.new(mp.outputs[0],t.inputs['Vector']); L.new(t.outputs['Color'],I['Base Color'])
        else:
            t=N.new('ShaderNodeTexVoronoi' if kind=='voronoi' else 'ShaderNodeTexNoise'); t.inputs['Scale'].default_value=scale
            if kind!='voronoi': t.inputs['Detail'].default_value=detail
            r=N.new('ShaderNodeValToRGB'); r.color_ramp.elements[0].position=max(0,.5-contrast/2); r.color_ramp.elements[1].position=min(1,.5+contrast/2)
            r.color_ramp.elements[0].color=lin(c1); r.color_ramp.elements[1].color=lin(c2)
            L.new(mp.outputs[0],t.inputs['Vector']); L.new(t.outputs[0],r.inputs[0]); L.new(r.outputs[0],I['Base Color'])
    if bump:
        t=N.new('ShaderNodeTexNoise'); t.inputs['Scale'].default_value=bscale or scale*3; t.inputs['Detail'].default_value=5
        bp=N.new('ShaderNodeBump'); bp.inputs['Strength'].default_value=bump; bp.inputs['Distance'].default_value=.05
        L.new(mp.outputs[0],t.inputs['Vector']); L.new(t.outputs[0],bp.inputs['Height']); L.new(bp.outputs[0],I['Normal'])
    MATS[key]=m; return m

# ---------- geometry ----------
def add(o,m=None,smooth=True,loc=(0,0,0),rot=(0,0,0),scale=None):
    if o.name not in S().collection.all_objects: S().collection.objects.link(o)
    if m: o.data.materials.append(m)
    if smooth and o.type=='MESH': o.data.shade_smooth()
    o.location=loc; o.rotation_euler=rot
    if scale is not None: o.scale=(scale,)*3 if isinstance(scale,(int,float)) else scale
    return o
def mesh(v,f,m,**k):
    me=bpy.data.meshes.new('o'); me.from_pydata([tuple(x) for x in v],[],f); me.update(); return add(bpy.data.objects.new('o',me),m,**k)
def nz(p,s=2,seed=0): return noise.noise(Vector((p[0]*s+seed*3.7,p[1]*s-seed*1.3,p[2]*s+seed)))
def grid(fn,nu,nv,m,closeu=False,closev=False,**k):
    v=[fn(i/(nu if closeu else nu-1),j/(nv if closev else nv-1)) for i in range(nu) for j in range(nv)]
    f=[]
    for i in range(nu if closeu else nu-1):
        for j in range(nv if closev else nv-1):
            a,b=(i+1)%nu,(j+1)%nv; f.append((i*nv+j,a*nv+j,a*nv+b,i*nv+b))
    return mesh(v,f,m,**k)
def lathe(prof,m,seg=56,wob=0,ws=2,seed=0,sub=4,**k):
    """prof = [(radius,z)...]; smoothed with Catmull-Rom"""
    P=[]
    if sub>1:
        q=[prof[0]]+list(prof)+[prof[-1]]
        for i in range(1,len(q)-2):
            for t in range(sub):
                t/=sub; a,b,c,d=q[i-1],q[i],q[i+1],q[i+2]
                P.append(tuple(max(0,x) if n==0 else x for n,x in enumerate(.5*((2*b[n])+(-a[n]+c[n])*t+(2*a[n]-5*b[n]+4*c[n]-d[n])*t*t+(-a[n]+3*b[n]-3*c[n]+d[n])*t**3) for n in (0,1))))
        P.append(prof[-1])
    else: P=list(prof)
    def fn(u,vv):
        r,z=P[round(vv*(len(P)-1))]; a=u*math.tau; p=(r*math.cos(a),r*math.sin(a),z)
        w=1+wob*nz(p,ws,seed) if wob else 1; return (p[0]*w,p[1]*w,z*(1+(wob*.7*nz(p,ws,seed+5) if wob else 0)))
    return grid(fn,seg,len(P),m,closeu=True,**k)
def ball(r,m,sq=(1,1,1),wob=0,ws=2,seed=0,sub=4,**k):
    bpy.ops.mesh.primitive_ico_sphere_add(subdivisions=sub,radius=1); o=bpy.context.object
    for v in o.data.vertices:
        w=1+(wob*nz(v.co,ws,seed) if wob else 0); v.co=Vector((v.co.x*r*sq[0],v.co.y*r*sq[1],v.co.z*r*sq[2]))*w
    return add(o,m,**k)
def box(sz,m,bevel=.03,**k):
    x,y,z=[s/2 for s in sz]; v=[(a,b,c) for a in(-x,x) for b in(-y,y) for c in(-z,z)]
    o=mesh(v,[(0,1,3,2),(4,6,7,5),(0,4,5,1),(2,3,7,6),(0,2,6,4),(1,5,7,3)],m,**k)
    if bevel:
        b=o.modifiers.new('b','BEVEL'); b.width=bevel; b.segments=4
    o.data.shade_smooth(); w=o.modifiers.new('n','WEIGHTED_NORMAL') if bevel else None; return o
def tube(pts,r,m,cyc=False,taper=None,smooth=True,res=4,**k):
    c=bpy.data.curves.new('c','CURVE'); c.dimensions='3D'; c.bevel_depth=r; c.bevel_resolution=res; c.use_fill_caps=True
    many=pts if isinstance(pts[0][0],(tuple,list,Vector)) else [pts]
    for P in many:
        s=c.splines.new('NURBS' if smooth else 'POLY'); s.points.add(len(P)-1)
        for i,(q,p) in enumerate(zip(s.points,P)): q.co=(*p,1); q.radius=taper(i/max(1,len(P)-1)) if taper else 1
        if smooth: s.order_u=3; s.use_endpoint_u=True
        s.use_cyclic_u=cyc
    return add(bpy.data.objects.new('c',c),m,**k)
def cyl(r,h,m,bevel=.02,seg=40,sq=1,**k): return lathe([(0,0),(r-bevel,0),(r,bevel),(r,h-bevel),(r-bevel,h),(0,h)],m,seg=seg,sub=1,scale=(1,sq,1),**k) if 'scale' not in k else lathe([(0,0),(r-bevel,0),(r,bevel),(r,h-bevel),(r-bevel,h),(0,h)],m,seg=seg,sub=1,**k)
def torus(R0,r,m,sq=1,wob=0,seed=0,a0=0,a1=1,nu=64,nv=24,**k):
    def fn(u,v):
        a=u*math.tau; b=(a0+(a1-a0)*v)*math.tau; p=((R0+r*math.cos(b))*math.cos(a),(R0+r*math.cos(b))*math.sin(a),r*sq*math.sin(b)); w=1+wob*nz(p,2.5,seed); return tuple(x*w for x in p)
    return grid(fn,nu,nv,m,closeu=True,closev=(a1-a0>=1),**k)
def join_under(fn,loc=(0,0,0),rot=(0,0,0),scale=1):
    """run fn() and parent everything it makes to one empty placed at loc/rot/scale"""
    before=set(bpy.data.objects); fn(); e=bpy.data.objects.new('e',None); S().collection.objects.link(e)
    for o in set(bpy.data.objects)-before-{e}:
        if o.parent is None: o.parent=e
    e.location=loc; e.rotation_euler=rot; e.scale=(scale,)*3; return e
def scatter(n,rad,mind,seed=1,sq=1):
    r=random.Random(seed); out=[]; t=0
    while len(out)<n and t<4000:
        t+=1; a=r.random()*math.tau; d=rad*math.sqrt(r.random()); p=(d*math.cos(a),d*math.sin(a)*sq)
        if all((p[0]-q[0])**2+(p[1]-q[1])**2>mind*mind for q in out): out.append(p)
    return out

# ---------- light, camera, render ----------
def area(loc,size,power,col=(1,1,1),target=(0,0,0),sy=None):
    l=bpy.data.lights.new('a','AREA'); l.energy=power; l.color=col; l.size=size
    if sy: l.shape='RECTANGLE'; l.size_y=sy
    o=bpy.data.objects.new('a',l); S().collection.objects.link(o); o.location=loc
    o.rotation_euler=(Vector(target)-Vector(loc)).to_track_quat('-Z','Y').to_euler(); return o
def world(strength=.55,top='#dcecff',bot='#ffe9cc'):
    nt=S().world.node_tree; nt.nodes.clear(); N=nt.nodes; L=nt.links
    tc=N.new('ShaderNodeTexCoord'); sp=N.new('ShaderNodeSeparateXYZ'); r=N.new('ShaderNodeValToRGB'); bg=N.new('ShaderNodeBackground'); o=N.new('ShaderNodeOutputWorld')
    r.color_ramp.elements[0].color=lin(bot); r.color_ramp.elements[1].color=lin(top); r.color_ramp.elements[0].position=.35; r.color_ramp.elements[1].position=.75
    m=N.new('ShaderNodeMapRange'); m.inputs[1].default_value=-1
    L.new(tc.outputs['Generated'],sp.inputs[0]); L.new(sp.outputs[2],m.inputs[0]); L.new(m.outputs[0],r.inputs[0]); L.new(r.outputs[0],bg.inputs[0]); bg.inputs[1].default_value=strength; L.new(bg.outputs[0],o.inputs[0])
def studio(k=1,w=1):
    """warm sun from the back right, big soft window front left = highlights that read as gloss"""
    world(.6)
    area((4*w,3.5,6),2.2,430*k*w*w,(1,.93,.82)); area((-5*w,-3,5),3.5,190*k*w*w,(.88,.94,1)); area((-1,4.5,3.2),3,150*k*w*w,(1,1,1),sy=1)
def camera(wpx,hpx,anchor_y=.5,res=2,elev=ELEV,target=(0,0,0)):
    """orthographic: world `target` lands at (0.5, anchor_y from the top) of a wpx*hpx sprite"""
    c=bpy.data.cameras.new('c'); c.type='ORTHO'; c.ortho_scale=max(wpx,hpx)/PX; o=bpy.data.objects.new('c',c); S().collection.objects.link(o); S().camera=o
    d=Vector((0,-math.cos(elev),math.sin(elev))); up=Vector((0,math.sin(elev),math.cos(elev)))
    o.location=Vector(target)+d*40+up*((anchor_y-.5)*hpx/PX); o.rotation_euler=(math.pi/2-elev,0,0); c.clip_end=200
    r=S().render; r.resolution_x=round(wpx*res); r.resolution_y=round(hpx*res)
def catcher(size=20,z=0):
    o=mesh([(-size,-size,z),(size,-size,z),(size,size,z),(-size,size,z)],[(0,1,2,3)],mat('#ffffff')); o.is_shadow_catcher=True
def render(path): S().render.filepath=path; bpy.ops.render.render(write_still=True)

# =====================================================================
#  CARTOON STYLE: clean saturated colours, big glossy
#  highlights, almost no surface noise, dark warm outlines (see ink()).
# =====================================================================
import colorsys
_mat=mat
def _pop(h,s=1.06,v=1.05):
    if not isinstance(h,str): return h
    if len(h)==4: h='#'+''.join(c*2 for c in h[1:])
    r,g,b=[int(h[i:i+2],16)/255 for i in(1,3,5)]; H,S_,V=colorsys.rgb_to_hsv(r,g,b); S_=min(1,S_*s) if S_>.06 else S_; V=min(1,V*v+.03)
    return '#%02x%02x%02x'%tuple(round(x*255) for x in colorsys.hsv_to_rgb(H,S_,V))
def _blend(a,b,t): f=lambda h:[int(h[i:i+2],16) for i in(1,3,5)]; return '#%02x%02x%02x'%tuple(round(x+(y-x)*t) for x,y in zip(f(a),f(b)))
def mat(c1,c2=None,rough=.45,scale=4,bump=0,bscale=None,sss=0,coat=0,trans=0,metal=0,emit=0,**k):
    c1=_pop(c1); c2=_pop(c2) if c2 else None
    if c2 and k.get('kind')!='brick': c2=_blend(c1,c2,.62); scale=scale*.7; k['detail']=1.5
    return _mat(c1,c2,min(.5,rough*.85),scale,bump*.22,bscale and bscale*.6,sss,max(coat,.45) if not metal else coat,trans,metal*.75,emit,**k)
def catcher(*a,**k): pass          # soft shadows are drawn by the game instead
def studio(k=1,w=1):
    world(1.0,'#ffffff','#ffe2c2'); area((3*w,-1.5,7),2.6,330*k*w*w,(1,.95,.86)); area((-5*w,-4,5),3,130*k*w*w,(1,.97,.95)); area((-1.2,4.4,3.4),2.2,210*k*w*w,(1,1,1),sy=.8)
def ids(path):
    """flat pass: every object gets its own colour -> used to find the inner outlines"""
    s=S(); m=bpy.data.materials.new('id'); m.use_nodes=True; N=m.node_tree.nodes; L=m.node_tree.links; N.clear(); oi=N.new('ShaderNodeObjectInfo'); hs=N.new('ShaderNodeCombineColor'); hs.mode='HSV'; w=N.new('ShaderNodeTexWhiteNoise'); w.noise_dimensions='1D'; L.new(oi.outputs['Random'],w.inputs['W']); L.new(oi.outputs['Random'],hs.inputs[0]); hs.inputs[1].default_value=.9; L.new(w.outputs['Value'],hs.inputs[2]); e=N.new('ShaderNodeEmission'); L.new(hs.outputs[0],e.inputs[0]); o=N.new('ShaderNodeOutputMaterial'); L.new(e.outputs[0],o.inputs[0])
    vl=bpy.context.view_layer; vl.material_override=m; a=(s.cycles.samples,s.cycles.use_denoising,s.view_settings.view_transform,s.cycles.max_bounces); s.cycles.samples=1; s.cycles.use_denoising=False; s.cycles.max_bounces=0; s.view_settings.view_transform='Raw'; s.cycles.pixel_filter_type='BOX'
    s.render.filepath=path; bpy.ops.render.render(write_still=True); vl.material_override=None
def ink(rgba,idp,out,line=2.4,inner=.42,sat=1.07,paint=True,col=(26,40,74)):
    """painted finish: smooth the shading, boost colour, add inner lines and a dark outline. col is BGR"""
    import cv2,numpy as np
    im=cv2.imread(rgba,cv2.IMREAD_UNCHANGED).astype(np.float32); al=im[...,3]; sm=cv2.GaussianBlur(al,(0,0),2.2); part=(sm>18)&(sm<236)&(cv2.erode((al>6).astype(np.uint8),np.ones((5,5)))>0); a=np.where(part,sm,al)[...,None]/255; c=im[...,:3]
    if paint:
        u=c.astype(np.uint8)
        for _ in range(2): u=cv2.bilateralFilter(u,7,26,5)
        c=u.astype(np.float32)
    g=c.mean(2,keepdims=True); c=np.clip(g+(c-g)*sat,0,255); x=c/255; c=255*np.clip(x+.16*(x-.5)*(1-(2*x-1)**2)*2,0,1)
    if idp:
        d=cv2.imread(idp,cv2.IMREAD_UNCHANGED).astype(np.float32)[...,:3]; e=np.zeros(d.shape[:2],np.float32)
        for dx,dy in((1,0),(0,1)): e=np.maximum(e,(np.abs(d-np.roll(d,(dy,dx),(0,1))).max(2)>14).astype(np.float32))
        e=cv2.GaussianBlur(cv2.dilate(e,np.ones((2,2))),(0,0),.8)[...,None]; dens=cv2.blur(e,(25,25))[...,None]; e=np.clip(e,0,1)*inner*np.clip(1.25-dens*2.2,.12,1); c=c*(1-e)+(c*.42+np.array(col)*.22)*e
    if line:
        n=int(math.ceil(line))*2+1; k=cv2.getStructuringElement(cv2.MORPH_ELLIPSE,(n,n)); o=cv2.GaussianBlur(cv2.dilate((a[...,0]>.4).astype(np.float32),k),(0,0),.7)[...,None]; A=np.clip(a+o*(1-a),0,1); c=(c*a+np.array(col,np.float32)*o*(1-a))/np.maximum(A,1e-4); a=A
    cv2.imwrite(out,np.dstack([np.clip(c,0,255),a*255]).astype(np.uint8))
def render(path,style=None):
    s=S(); st=dict(style or {}); raw=path+'.raw.png'; s.render.filepath=raw; bpy.ops.render.render(write_still=True); idp=None
    if st.pop('ids',True): idp=path+'.id.png'; ids(idp)
    ink(raw,idp,path,**st)
    import os
    for f in(raw,idp): f and os.remove(f)

# =====================================================================
#  IMAGE BASED LIGHTING + CAST SHADOWS: everything stands on the same beach.
#  out/env.exr (made by env.py) is a 360 degree picture of that beach: blue
#  sky above, bright sand below, sea in the reflections. One sun on the left,
#  where it also stands in the beach picture, throws the shadows to the right.
# =====================================================================
ENV='/home/user/art3d/out/env.exr'; CATCH=[None]
def ibl(sky=1.3,sun=3.1,soft=.16,rim=0,w=1,rot=(40,0,-68)):
    nt=S().world.node_tree; nt.nodes.clear(); N=nt.nodes; L=nt.links
    tc=N.new('ShaderNodeTexCoord'); mp=N.new('ShaderNodeMapping'); mp.inputs['Rotation'].default_value=(0,0,math.radians(-90)); t=N.new('ShaderNodeTexEnvironment'); t.image=bpy.data.images.load(ENV,check_existing=True)
    hs=N.new('ShaderNodeHueSaturation'); hs.inputs['Saturation'].default_value=.5; bg=N.new('ShaderNodeBackground'); bg.inputs[1].default_value=sky; o=N.new('ShaderNodeOutputWorld')
    L.new(tc.outputs['Generated'],mp.inputs[0]); L.new(mp.outputs[0],t.inputs[0]); L.new(t.outputs[0],hs.inputs['Color']); L.new(hs.outputs[0],bg.inputs[0]); L.new(bg.outputs[0],o.inputs[0])
    l=bpy.data.lights.new('s','SUN'); l.energy=sun; l.angle=soft; l.color=(1,.94,.82); o=bpy.data.objects.new('s',l); S().collection.objects.link(o); o.rotation_euler=[math.radians(a) for a in rot]
    # one soft window high up: the big white highlight of the painted cartoon look
    if rim: area((-1.2,4.4,3.4),2.2,rim*w*w,(1,1,1),sy=.8); area((-3*w,-2,7),2.2,90*w*w,(1,.96,.88))
def studio(k=1,w=1): ibl(rim=230*k,w=w)
def catcher(size=20,z=0): CATCH[0]=(size,z)
_reset=reset
def reset(*a,**k): CATCH[0]=None; _reset(*a,**k)
def shadow_pass(path):
    """only the shadow that everything throws on the ground: the things themselves are hidden from the camera"""
    s=S(); size,z=CATCH[0]
    for o in list(s.collection.all_objects):
        if o.type in('MESH','CURVE'): o.visible_camera=False
        if o.type=='LIGHT' and o.data.type=='AREA': o.hide_render=True      # one sun, one shadow
    p=mesh([(-size,-size,z),(size,-size,z),(size,size,z),(-size,size,z)],[(0,1,2,3)],_mat('#ffffff')); p.is_shadow_catcher=True
    a=(s.cycles.samples,s.render.resolution_percentage,s.cycles.pixel_filter_type); s.cycles.samples=16; s.cycles.use_denoising=True; s.cycles.max_bounces=2; s.view_settings.view_transform='Khronos PBR Neutral'; s.render.resolution_percentage=50; s.cycles.pixel_filter_type='BLACKMAN_HARRIS'
    s.render.filepath=path; bpy.ops.render.render(write_still=True)
def under(pic,sh,k=.62,col=(20,34,66)):
    """lay the shadow under the finished picture; it fades out before the edge of the picture"""
    import cv2,numpy as np
    im=cv2.imread(pic,cv2.IMREAD_UNCHANGED).astype(np.float32); h,w=im.shape[:2]; a=cv2.resize(cv2.imread(sh,cv2.IMREAD_UNCHANGED)[...,3].astype(np.float32),(w,h),interpolation=cv2.INTER_CUBIC)/255; a=np.clip((cv2.GaussianBlur(a,(0,0),1.2)-.13)/.8,0,1)*k
    m=max(10,min(26,w*.09)); f=lambda n:np.clip(np.minimum(np.arange(n)+.5,n-np.arange(n)-.5)/m,0,1); a=a*np.minimum.outer(f(h),np.ones(w))*np.minimum.outer(np.ones(h),f(w))
    A=im[...,3]/255; O=A+a*(1-A); c=(im[...,:3]*A[...,None]+np.array(col,np.float32)*(a*(1-A))[...,None])/np.maximum(O,1e-4)[...,None]
    cv2.imwrite(pic,np.dstack([np.clip(c,0,255),O*255]).round().astype(np.uint8))
_render=render
def render(path,style=None):
    import os
    st=dict(style or {}); k=st.pop('shadow',.62); _render(path,st)
    if CATCH[0] and k: shadow_pass(path+'.sh.png'); under(path,path+'.sh.png',k); os.remove(path+'.sh.png')
