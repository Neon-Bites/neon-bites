from PIL import Image
o=Image.new('RGB',(1560,860),(244,205,150)); L=('candy','galaxy','neon','gold')
for i,l in enumerate(L):
    x=i%2*780; y=i//2*430
    def p(n,X,Y,w):
        im=Image.open(f'out/lk/{n}.png').convert('RGBA'); im=im.resize((w,round(im.height*w/im.width)),Image.LANCZOS); o.paste(im,(x+X,y+Y),im)
    p('floor_'+l,0,0,775); p(f'drinks_{l}_2',5,0,170); p(f'rack_{l}',175,0,150); p(f'warmer_{l}',330,0,140); p(f'trash_{l}_0',480,0,140); p(f'cook_hotdog_4_{l}',20,150,560)
o.save('/tmp/claude-0/s/175575099048/scratchpad/rr.png')
