"""Turns the renders in out/ into the game's images: neon-bites/img/*.webp (one food sheet per shop)."""
import os,sys
from PIL import Image
G='/home/user/neon-bites/img'; os.makedirs(G,exist_ok=True); O='/home/user/art3d/out'
SH=['hotdog','donut','pizza','beach','taco','ramen','sushi','crepe','waffle','kebab','dumpling','pho','curry','fishchips','bbq','paella','icecream']
T=dict(beach='cheese lettuce tomato',hotdog='ketchup mustard onion',donut='chocolate pinkglaze sprinkles',pizza='pepperoni mushroom olive',taco='salsa guac sourcream',ramen='egg nori pork',sushi='salmon avocado roe',crepe='strawberry banana chocsauce',waffle='berries cream syrup',kebab='onion tomato chilli',dumpling='soy chillioil scallion',pho='basil lime beef',curry='naan coriander yogurt',fishchips='lemon peas tartar',bbq='bbqsauce coleslaw pickle',paella='shrimp mussel lemon',icecream='cherry chocsauce sprinkles')
miss=[]
def op(p):
    try: return Image.open(f'{O}/{p}.png').convert('RGBA')
    except Exception: miss.append(p); return None
def save(im,n,q=88): im.save(f'{G}/{n}.webp',quality=q,method=4)
def sheet(names,cw,ch,cols,out):
    S=Image.new('RGBA',(cw*cols,ch*(-(-len(names)//cols))))
    for i,n in enumerate(names):
        im=op(n) if n else None
        if im: S.paste(im.resize((cw,ch),Image.LANCZOS) if im.size!=(cw,ch) else im,(i%cols*cw,i//cols*ch))
    save(S,out)
# food sheets, 5 columns: 8 topping mixes, raw, cooked, (burger: 8 mixes still waiting for the patty)
for s in SH:
    f='burger' if s=='beach' else s; ch=300 if s=='icecream' else 260
    sheet([f'food/{f}_{m}' for m in range(8)]+[f'food/{s}_s0',f'food/{s}_s1']+([f'food/burger0_{m}' for m in range(8)] if s=='beach' else []),260,ch,5,'food_'+s)
DEF=dict(hotdog=3,donut=6,pizza=1,beach=7,taco=3,ramen=3,sushi=3,crepe=5,waffle=3,kebab=3,dumpling=5,pho=3,curry=3,fishchips=3,bbq=5,paella=5,icecream=5)
sheet([f"food/{'burger' if s=='beach' else s}_{DEF[s]}" for s in SH],170,196 if 0 else 170,5,'icons')
sheet(['food/top_'+t for t in sorted({x for v in T.values() for x in v.split()})],96,96,8,'tops')
sheet([f'food/cup_{c}' for c in('empty','cola','orange','lemon')],160,220,4,'cups')
im=op('food/plate'); im and save(im,'plate')
for i in range(12): sheet([f'world/p{i}_{m}' for m in('ok','happy','worried','angry')],255,350,4,f'person{i}')
for n in sorted(os.listdir(O+'/kit')):
    if n.endswith('.png') and n.count('.')==1: im=op('kit/'+n[:-4]); save(im.convert('RGB') if n.startswith('floor') else im,n[:-4],86)
for n in('beach','menu'): im=op('world/'+n); im and save(im.convert('RGB'),n,86)
import pack_town      # the map
print('missing',len(miss),miss[:12]); print('files',len(os.listdir(G)),'KB',sum(os.path.getsize(f'{G}/{f}') for f in os.listdir(G))//1024)
print('tops order',sorted({x for v in T.values() for x in v.split()}))
