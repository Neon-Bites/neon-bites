"""Takes the Android tests over for the iPhone (apple/src/iosTest), where Bench.kt stands in for Android."""
import re, os
os.chdir(os.path.dirname(os.path.abspath(__file__)) + '/..'); out = 'apple/src/iosTest/kotlin/com/neonbites/app/made/'; os.makedirs(out, exist_ok=True)
for name in ('PlayTest', 'MonkeyTest', 'TwinTest'):
    s = open(f'androidApp/src/test/kotlin/com/neonbites/app/{name}.kt').read()
    def swap(a, b, least=1):
        global s
        s, n = re.subn(a, b, s); assert n >= least, f'{name}: {a} not found'
    swap(r'import org\.junit\.Test\n', 'import kotlin.test.Test\n'); swap(r'import (org\.|java\.).*\n', ''); swap(r'@RunWith.*\n', '')
    if name == 'TwinTest': swap(r'\.also \{ v -> if \(System\.getenv\("DICE"\)[^\n]*', ' }')
    if name == 'MonkeyTest': swap(r'val d = Bench\.bmp\.getPixel\((.*?), (.*?)\); if \(d ushr 24 != 255\)', r'if (Bench.alpha(\1, \2) != 255)')
    open(out + name + '.kt', 'w').write('// made by tools/apple_tests.py: do not edit\n' + s)
