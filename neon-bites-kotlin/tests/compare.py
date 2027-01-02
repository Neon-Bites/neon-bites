"""Puts Android's pictures (tests/shots) next to the iPhone's (tests/apple-shots) and says how much they differ.  compare.py out.png name name ..."""
from PIL import Image, ImageChops, ImageStat
import sys, os
here = os.path.dirname(os.path.abspath(__file__)); out, *names = sys.argv[1:]
sheet = Image.new('RGB', (1600, 450 * len(names)))
for i, n in enumerate(names):
    a, b = [Image.open(f'{here}/{d}/{n}.png').convert('RGB') for d in ('shots', 'apple-shots')]
    d = ImageChops.difference(a, b); print(f'{n:10} average difference {sum(ImageStat.Stat(d).mean) / 3:.2f} of 255')
    sheet.paste(a.resize((800, 450)), (0, 450 * i)); sheet.paste(b.resize((800, 450)), (800, 450 * i))
sheet.save(out)
