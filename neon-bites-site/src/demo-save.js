/* The demo has its own saved game, and only remembers the sound settings and that the tutorial was seen. */
Save.KEY = 'neonBites.demo.v2';
{
  const KEEP = ['tut', 'muted', 'musicOff', 'musicVol', 'soundVol'],
    load = Save.load.bind(Save);
  const only = d => Object.fromEntries(KEEP.filter(k => k in d).map(k => [k, d[k]]));
  Save.load = () => {
    try {
      localStorage.setItem(Save.KEY, JSON.stringify(only(JSON.parse(localStorage.getItem(Save.KEY)) || {})));
    } catch (e) {}
    load();
  };
  Save.write = () => {
    if (Save.locked) return;
    try {
      localStorage.setItem(Save.KEY, JSON.stringify(only(Save.data)));
    } catch (e) {}
  };
}
