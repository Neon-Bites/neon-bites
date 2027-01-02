"""Chef Pip, the tutorial guide: eight moves (columns) in five steps each (rows) -> neon-bites/img/guide.webp"""
import os
from PIL import Image

MOVES = 'talk wave point tap drag wait cheer worry'.split()
W, H = 480, 378
sheet = Image.new('RGBA', (W * len(MOVES), H * 5))
for i, move in enumerate(MOVES):
    for k in range(5):
        sheet.paste(Image.open(f'out/world/chef_{move}_{k}.png').convert('RGBA'), (i * W, k * H))
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../neon-bites/img/guide.webp')
sheet.save(out, quality=88, method=4)
print(sheet.size, os.path.getsize(out) // 1024, 'KB')
