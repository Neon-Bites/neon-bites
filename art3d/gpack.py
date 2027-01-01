"""Chef Pip, the tutorial guide: five poses side by side -> neon-bites/img/guide.webp"""
from PIL import Image
S=Image.new('RGBA',(2100,424))
for i,p in enumerate(('talk','wave','point','cheer','worry')): S.paste(Image.open(f'out/world/guide_{p}.png').convert('RGBA'),(i*420,0))
S.save('/home/user/neon-bites/img/guide.webp',quality=88,method=4)
B=Image.new('RGB',S.size,(120,190,230)); B.paste(S,(0,0),S); B.save('/tmp/claude-0/s/175575099048/scratchpad/guide.png')
