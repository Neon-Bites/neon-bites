"""python job.py <jobs.json index filter> -- renders every job of one worker"""
import sys,json,os,time
from lib import *; import foods as F
def do(j):
    k=j['k']; reset(j.get('spp',20))
    if k in('dish','stove','top','cup','plate','burger','bun','patty'):
        studio(); w,h,a=j['size']; camera(w,h,a,j.get('res',2)); catcher()
        if k=='dish': getattr(F,j['id'])(set(j['tops']),1)
        if k=='burger': F.burger(set(j['tops']),1,j['patty'])
        if k=='stove': F.stove(j['id'],j['c'])
        if k=='top': F.piece(j['id'],(0,0,0),0,j.get('s',1)) if j['id'] not in('lemon','lime') else join_under(lambda:F.citrus(*(('#f2c40e','#ffe75a') if j['id']=='lemon' else ('#4c9a1c','#b4e050'))),(0,0,.05),(.5,0,.2))
        if k=='cup': F.cup(j['id'],j['full'])
        if k=='plate': F.plate()
        if k=='bun': F.botbun(); F.topbun(.2)
    else:
        import scenes; scenes.do(j)
    st={'beach':dict(ids=False,line=0),'sea':dict(ids=False,line=0),'island':dict(line=0,inner=.35),'floor':dict(line=0,inner=.4),'person':dict(inner=.4),'guide':dict(inner=.4),'chef':dict(inner=.4),**{q:dict(line=3,inner=.55) for q in('cook','bar','drinks','rack','warmer','trash')}}.get(k,{})
    render(j['out'],{**st,**j.get('style',{})})
if __name__=='__main__':
    jobs=json.load(open(sys.argv[1])); n,i=int(sys.argv[2]),int(sys.argv[3])
    for j in jobs[i::n]:
        if os.path.exists(j['out']) and '--force' not in sys.argv: continue
        t=time.time()
        try: do(j); print('OK',os.path.basename(j['out']),round(time.time()-t,1),flush=True)
        except Exception as e:
            import traceback; print('FAIL',j['out'],flush=True); traceback.print_exc()
