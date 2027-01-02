// Makes the website in ./out: the front page, and the demo with only the files the demo may show.  node build.js
const fs = require('fs'), path = require('path'), G = path.join(__dirname, '../neon-bites'), O = path.join(__dirname, 'out'), S = path.join(__dirname, 'src');
fs.rmSync(O, { recursive: true, force: true }); fs.mkdirSync(O);
const copy = (a, b) => { fs.mkdirSync(path.dirname(path.join(O, b)), { recursive: true }); fs.copyFileSync(a, path.join(O, b)); };
const shops = fs.readdirSync(G + '/js/songs').map(f => f.replace('.js', ''));
const walk = (d, r = '') => fs.readdirSync(d, { withFileTypes: true }).flatMap(f => (f.isDirectory() ? walk(d + '/' + f.name, r + f.name + '/') : [r + f.name]));
// the people of Top Dog, and the two rude ones
const Regulars = new Function(fs.readFileSync(G + '/js/regulars.js', 'utf8') + ';return Regulars')(), folk = [...Regulars.here('hotdog'), 90, 91, 92, 93];
const wanted = f => {
  const n = f.replace(/\.\w+$/, ''), who = n.match(/^(person|acts)(\d+)$/);
  if (who) return folk.includes(+who[2]);
  if (/^(house|town)_|_(candy|galaxy|neon|gold)(_|$)/.test(n)) return false; // the map and the kitchen styles
  return n === 'food_beach' || n === 'food_pizza' || n === 'beach' || !shops.some(s => s !== 'hotdog' && n.split('_').includes(s)); // those two are on the loading screen
};
for (const f of walk(G + '/img')) if (wanted(f)) copy(`${G}/img/${f}`, 'img/' + f);
for (const f of walk(G + '/js')) if (!f.startsWith('songs/') || f === 'songs/hotdog.js') copy(`${G}/js/${f}`, 'js/' + f);
for (const f of walk(G + '/css')) copy(`${G}/css/${f}`, 'css/' + f);
for (const f of ['index.html', 'site.css', 'play.css', 'get.js', 'demo.js', 'demo-save.js']) copy(`${S}/${f}`, f);
for (const f of fs.readdirSync(__dirname + '/pics')) copy(`${__dirname}/pics/${f}`, 'pics/' + f);
// the demo page is the game's own page with the demo's parts added
let page = fs.readFileSync(G + '/index.html', 'utf8'); const put = (a, b) => { if (!page.includes(a)) throw Error('not found: ' + a); page = page.replace(a, () => b); };
put('<title>Neon Bites</title>', '<title>Neon Bites: free demo</title>');
put('<script src="js/config.js">', fs.readFileSync(S + '/wall.html', 'utf8') + '<script src="js/config.js">');
put('<script src="js/audio.js">', "<script src=\"demo-save.js\"></script>\n<script src=\"js/audio.js\">");
put('<script src="js/main.js"></script>', '<script src="js/main.js"></script>\n<script src="demo.js"></script>');
fs.writeFileSync(O + '/play.html', page); fs.writeFileSync(O + '/.nojekyll', '');
const all = walk(O); console.log(`${all.length} files, ${(all.reduce((n, f) => n + fs.statSync(O + '/' + f).size, 0) / 1e6).toFixed(1)} MB`);
