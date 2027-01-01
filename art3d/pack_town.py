"""Turns out/town/ into the game's map pictures: town_<col>_<row>.webp ground tiles and house_<shop>.webp buildings."""
import os,glob
from PIL import Image
G='/home/user/neon-bites/img'; O='/home/user/art3d/out/town'; m=24
for f in glob.glob(O+'/g_*.png'): I=Image.open(f).convert('RGB'); I.crop((m,m,m+1102,m+702)).save(f"{G}/town_{os.path.basename(f)[2:-4]}.webp",quality=84,method=5)
for f in glob.glob(O+'/b_*.png'): Image.open(f).convert('RGBA').save(f"{G}/house_{os.path.basename(f)[2:-4]}.webp",quality=88,method=5)
N=[f for f in os.listdir(G) if f.startswith(('town_','house_'))]; print(len(N),sum(os.path.getsize(f'{G}/{f}') for f in N)//1024,'KB')
