"""Makes the copy of the web game for the Claude page, which may hold at most 512 files: all scripts go into js/game-all.js.
python3 claude_page.py <folder>"""
import os, re, shutil, sys

here = os.path.dirname(os.path.abspath(__file__))
out = sys.argv[1]
shutil.copytree(os.path.join(here, 'neon-bites'), out, ignore=shutil.ignore_patterns('README.md'))
page = os.path.join(out, 'index.html')
html = open(page).read()
scripts = re.findall(r'<script src="(js/[^"]+)"></script>\n', html)
with open(os.path.join(out, 'js/game-all.js'), 'w') as f:
    f.write('\n;\n'.join(open(os.path.join(out, s)).read() for s in scripts))
for s in scripts:
    os.remove(os.path.join(out, s))
html = re.sub(r'(<script src="js/[^"]+"></script>\n)+', '<script src="js/game-all.js"></script>\n', html)
open(page, 'w').write(html)
