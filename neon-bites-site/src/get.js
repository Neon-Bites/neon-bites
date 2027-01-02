/* The download buttons: they always point at the newest Android and Windows files among the releases on GitHub. */
const PLAY = ''; // the link to Neon Bites on Google Play. Put it between the quotes once the game is there, and every button follows
const REPO = 'Neon-Bites/neon-bites';
const files = { apk: `https://github.com/${REPO}/releases/latest/download/NeonBites.apk`, pc: '' };
const phone = /iPhone|iPad|iPod/.test(navigator.userAgent) || (navigator.platform === 'MacIntel' && navigator.maxTouchPoints > 1) ? 'apple' : /Android/.test(navigator.userAgent) ? 'android' : 'pc';
function links() {
  for (const a of document.querySelectorAll('[data-get=play]')) {
    if (PLAY) a.href = PLAY;
    a.classList.toggle('soon', !PLAY);
    a.lastElementChild.hidden = !!PLAY;
  }
  for (const a of document.querySelectorAll('[data-get=apk]')) a.href = files.apk;
  for (const a of document.querySelectorAll('[data-get=pc]')) {
    a.hidden = !files.pc || phone !== 'pc';
    if (files.pc) a.href = files.pc;
  }
  for (const p of document.querySelectorAll('[data-for]')) p.hidden = p.dataset.for !== phone;
}
links();
fetch(`https://api.github.com/repos/${REPO}/releases?per_page=10`)
  .then(r => (r.ok ? r.json() : []))
  .then(list => {
    const all = list.flatMap(r => r.assets),
      apk = all.find(f => f.name.endsWith('.apk')),
      pc = all.find(f => /pc.*\.zip$/i.test(f.name));
    if (apk) files.apk = apk.browser_download_url;
    if (pc) files.pc = pc.browser_download_url;
    links();
  })
  .catch(() => {});
