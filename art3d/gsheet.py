import sys
from PIL import Image
q=float(sys.argv[1]); w,h,m=int(550*q),int(350*q),int(12*q); S=Image.new('RGB',(w*4,h*4),'#888')
for a in range(4):
    for b in range(4):
        try: I=Image.open(f'out/town/g_{a}_{b}.png').convert('RGB')
        except Exception: continue
        S.paste(I.crop((m,m,m+w,m+h)),(a*w,b*h))
S.save('out/town/ground.png')
