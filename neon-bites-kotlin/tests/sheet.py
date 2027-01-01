from PIL import Image
import sys
o,*l=sys.argv[1:]; s=Image.new('RGB',(3*800,((len(l)+2)//3)*450))
for i,n in enumerate(l): s.paste(Image.open(f'/home/user/neon-bites-kotlin/tests/shots/{n}.png').convert('RGB').resize((800,450)),((i%3)*800,(i//3)*450))
s.save(f'/tmp/claude-0/s/175575099048/scratchpad/{o}.png')
