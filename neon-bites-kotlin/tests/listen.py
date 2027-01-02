"""Compares the iPhone's recordings (SoundTest) with the original sounds: the same music, at the right speed, without gaps.  listen.py <folder with sound_*.wav>"""
import sys, glob, os, subprocess, numpy as np
d = sys.argv[1]; G = os.path.dirname(os.path.abspath(__file__)) + '/../assets/snd/'; bad = 0
def read(f): return np.frombuffer(subprocess.run(['ffmpeg', '-v', 'error', '-i', f, '-f', 'f32le', '-ac', '1', '-ar', '44100', '-'], capture_output=True).stdout, np.float32)
for f in sorted(glob.glob(d + '/sound_*.wav')):
    n = os.path.basename(f)[6:-4]; again = n.endswith('_repeats'); k = n.replace('_repeats', ''); src = G + (f'songs/{k[5:]}.ogg' if k.startswith('song_') else f'{k[3:]}.wav' if k.startswith('fx_') else f'{k}.ogg')
    a = read(f); o = read(src); b = np.concatenate([o] * (len(a) // len(o) + 2))[:len(a)] if not k.startswith('fx_') else np.pad(o, (0, max(0, len(a) - len(o))))[:len(a)]
    m = 1 << (2 * len(a) - 1).bit_length(); c = np.fft.irfft(np.fft.rfft(a, m) * np.conj(np.fft.rfft(b, m)), m); i = int(np.argmax(c)); late = i if i < m // 2 else i - m; same = c[i] / (np.linalg.norm(a) * np.linalg.norm(b) + 1e-9)
    ok = same > 0.9 and abs(late) < 4000; bad += not ok; print(('ok  ' if ok else 'FAIL'), f'{n:22} {same * 100:5.1f}% the same, {late / 44.1:5.1f} ms late')
print('recordings compared:', len(glob.glob(d + '/sound_*.wav')), 'bad:', bad)
