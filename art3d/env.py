"""The light picture: a full 360 degree view of the game's own beach, taken from where the kitchen stands -> out/env.exr"""
import math, bpy
from lib import *
from lib import _mat
import world3d as W3
reset(48,4); W3.beach({'h':540,'res':1})
s=S(); c=s.camera; c.data.type='PANO'
try: c.data.panorama_type='EQUIRECTANGULAR'
except Exception: c.data.cycles.panorama_type='EQUIRECTANGULAR'
c.data.shift_y=0; c.location=(0,2,2.2); c.rotation_euler=(math.pi/2,0,0)
# the beach goes on behind the cook, otherwise half of the light would come from nowhere
grid(lambda u,v:((u-.5)*400,3.2-v*200,-.05),2,2,_mat('#f3dcae',None,.9),smooth=False)
s.render.resolution_x=1024; s.render.resolution_y=512; s.render.image_settings.file_format='OPEN_EXR'; s.render.filepath='/home/user/art3d/out/env.exr'
bpy.ops.render.render(write_still=True)
s.render.image_settings.file_format='PNG'; bpy.data.images['Render Result'].save_render('/home/user/art3d/out/env.png')
