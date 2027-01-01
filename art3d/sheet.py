import sys,glob
from PIL import Image
out,cols,*fs=sys.argv[1:]; cols=int(cols); im=[Image.open(f).convert('RGBA') for f in fs]; w=max(i.width for i in im); h=max(i.height for i in im)
S=Image.new('RGB',(cols*w,-(-len(im)//cols)*h),'#7d8a94')
for k,i in enumerate(im): S.paste(i,(k%cols*w,k//cols*h),i)
S.save(out)
