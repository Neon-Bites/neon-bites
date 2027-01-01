"""Customers' actions, six poses side by side -> neon-bites/img/acts<i>.webp; the two rude ones (13, 14 in world3d) become person12/13 and acts12/13"""
from PIL import Image
W='/home/user/art3d/out/ibl/world'; G='/home/user/neon-bites/img'
def sheet(files,w,h,out):
    S=Image.new('RGBA',(w*len(files),h))
    for k,f in enumerate(files): S.paste(Image.open(f'{W}/{f}.png').convert('RGBA'),(k*w,0))
    S.save(f'{G}/{out}.webp',quality=86,method=4)
for i in range(14):
    n=i if i<12 else i+1
    sheet([f'p{n}_a_{p}' for p in('hold','cheer','wave','shrug','fist','cross')],357,360,f'acts{i}')
    if i>=12: sheet([f'p{n}_{m}' for m in('ok','happy','worried','angry')],255,350,f'person{i}')
