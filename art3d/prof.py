import time,town,lib
lib.reset(4); t=time.time(); n=0
import cProfile,pstats,io,signal
p=cProfile.Profile(); 
def stop(*a): raise SystemExit
signal.signal(signal.SIGALRM,stop); signal.alarm(45); p.enable()
try: town.ground(); print('done',time.time()-t)
except SystemExit: print('cut')
p.disable(); pstats.Stats(p).sort_stats('cumtime').print_stats(22)
