from PIL import Image
import os
o=Image.new('RGB',(150*12,206*3),(150,205,235))
for k in range(36):
    f=f'out/pp/{k+15}.png'
    if os.path.exists(f): im=Image.open(f).convert('RGBA'); o.paste(im,(k%12*150,k//12*206),im)
o.save('/tmp/claude-0/s/175575099048/scratchpad/rr.png')
