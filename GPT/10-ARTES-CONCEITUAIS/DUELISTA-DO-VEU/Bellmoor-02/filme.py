import bpy as b
from pathlib import Path
s=b.context.scene
s.render.resolution_x=960;s.render.resolution_y=540;s.render.resolution_percentage=100
s.cycles.samples=3;s.cycles.use_denoising=False
s.render.use_persistent_data=True
s.render.image_settings.file_format='FFMPEG'
s.render.ffmpeg.format='MPEG4'
s.render.ffmpeg.codec='H264'
s.render.ffmpeg.constant_rate_factor='HIGH'
s.render.ffmpeg.ffmpeg_preset='GOOD'
s.render.filepath=str(Path(__file__).resolve().parent/'Iven.mp4')
b.ops.render.render(animation=True)
