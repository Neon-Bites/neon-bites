import sys
from PIL import Image
n=sys.argv[2:]; I=[Image.open(f'out/town/b_{i}.png') for i in n]; c=min(6,len(I)); w,h=I[0].size
S=Image.new('RGB',(w*c,h*(-(-len(I)//c))),'#9aa4b4')
for k,i in enumerate(I): S.paste(i,(k%c*w,k//c*h),i)
S.thumbnail((1700,1700)); S.save(sys.argv[1])
