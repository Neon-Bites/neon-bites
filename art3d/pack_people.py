"""The newer people (world3d 51 and up): four faces and six poses side by side -> neon-bites/img/person<i>.webp and acts<i>.webp"""
import os; from PIL import Image
W='/home/user/art3d/out/ibl/world'; G='/home/user/neon-bites/img'; n=0
def sheet(files,w,h,out):
    global n
    if not all(os.path.exists(f'{W}/{f}.png') for f in files): print('not ready',out); return
    S=Image.new('RGBA',(w*len(files),h))
    for k,f in enumerate(files): S.paste(Image.open(f'{W}/{f}.png').convert('RGBA'),(k*w,0))
    S.save(f'{G}/{out}.webp',quality=86,method=4); n+=1
for p in range(51,69):
    i=p-3 if p<67 else p+25                      # 48-63: regulars, 92: the food critic, 93: the boss
    sheet([f'p{p}_{m}' for m in('ok','happy','worried','angry')],255,350,f'person{i}'); sheet([f'p{p}_a_{m}' for m in('hold','cheer','wave','shrug','fist','cross')],357,360,f'acts{i}')
print(n,'sheets')
