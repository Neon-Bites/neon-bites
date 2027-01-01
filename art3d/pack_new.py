"""48 regulars + 2 rude ones (person48/49), and the kitchen looks (candy, galaxy, neon, gold) -> neon-bites/img. Skips what is not rendered yet."""
from PIL import Image
import os,json,sys
W='/home/user/art3d/out/ibl/world'; G='/home/user/neon-bites/img'; K='/home/user/art3d/out/kit'; n=0
def sheet(files,w,h,out):
    global n
    if not all(os.path.exists(f'{W}/{f}.png') for f in files): return
    S=Image.new('RGBA',(w*len(files),h))
    for k,f in enumerate(files): S.paste(Image.open(f'{W}/{f}.png').convert('RGBA'),(k*w,0))
    S.save(f'{G}/{out}.webp',quality=84,method=4); n+=1
for i in list(range(12,48))+[48,49]:
    p=i+3 if i<48 else i-35         # number in world3d.PEOPLE
    sheet([f'p{p}_{m}' for m in('ok','happy','worried','angry')],255,350,f'person{i}'); sheet([f'p{p}_a_{q}' for q in('hold','cheer','wave','shrug','fist','cross')],357,360,f'acts{i}')
for j in json.load(open('/home/user/art3d/looks.json')):
    f=os.path.basename(j['out'])
    if os.path.exists(f'{K}/{f}'):
        im=Image.open(f'{K}/{f}'); (im.convert('RGB') if f.startswith('floor') else im.convert('RGBA')).save(f'{G}/{f[:-4]}.webp',quality=80,method=4); n+=1
print('made',n)
