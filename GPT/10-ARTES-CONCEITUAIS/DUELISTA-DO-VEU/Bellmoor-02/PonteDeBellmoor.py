# OHM | Bellmoor · cena de estudo. Blender 4.5 LTS. Dependência: iven_duelista_veu.bbmodel na mesma pasta.
import bpy as b, math, random, json, base64, os, sys
from mathutils import Vector as V, Euler, Matrix
from pathlib import Path
from math import sin,cos,pi,radians as rad
D=Path(__file__).resolve().parent
b.ops.wm.read_factory_settings(use_empty=True)
sc=b.context.scene
sc.render.engine='CYCLES'
sc.cycles.samples=5
sc.cycles.max_bounces=0
sc.cycles.use_denoising=False
sc.cycles.use_adaptive_sampling=False
sc.render.use_persistent_data=True
sc.render.resolution_x=960; sc.render.resolution_y=540; sc.render.resolution_percentage=100
sc.render.fps=24; sc.frame_start=1; sc.frame_end=240
sc.view_settings.view_transform='Standard'
sc.render.image_settings.file_format='PNG'
sc.render.film_transparent=False
sc.world=b.data.worlds.new('Manhã')
sc.world.use_nodes=True
bg=sc.world.node_tree.nodes.get('Background'); bg.inputs[0].default_value=(.49,.73,.98,1); bg.inputs[1].default_value=1
random.seed(11); pick=random.choice
def col(name):
 c=b.data.collections.new(name);sc.collection.children.link(c);return c
world=col('01 • Ponte da Conferência | 25 x 17')
hill=col('02 • Vale e torre de Bellmoor')
orun=col('03 • Canal e braseiros | Orun')
npc=col('04 • Iven | controles FK')
effects=col('05 • Aethr | quinta passagem')
cams=col('06 • Câmeras e iluminação')
def put(n,data,c):
 o=b.data.objects.new(n,data);c.objects.link(o);return o
def pos(n,p,c=world):
 o=put(n,None,c);o.location=p;o.empty_display_type='PLAIN_AXES';o.empty_display_size=.07;return o
def color(h):return [((int(h[i:i+2],16)/255)**2.2) for i in (0,2,4)]+[1]
materials={}
def mat(h):
 if h in materials:return materials[h]
 emit=h.startswith('!');m=b.data.materials.new(h);m.use_nodes=True
 val=color(h[-6:]);m.diffuse_color=val
 nd=m.node_tree.nodes;li=m.node_tree.links;bs=nd.get('Principled BSDF')
 if emit:
  q=nd.new('ShaderNodeEmission');q.inputs[0].default_value=val;q.inputs[1].default_value=float(h[1:-6]);li.new(q.outputs[0],nd.get('Material Output').inputs[0])
 else:
  geo=nd.new('ShaderNodeNewGeometry')
  dot=nd.new('ShaderNodeVectorMath');dot.operation='DOT_PRODUCT';dot.inputs[1].default_value=(-.31,-.28,.69);li.new(geo.outputs['Normal'],dot.inputs[0])
  add=nd.new('ShaderNodeMath');add.operation='ADD';add.inputs[1].default_value=.65;li.new(dot.outputs['Value'],add.inputs[0])
  q=nd.new('ShaderNodeEmission');q.inputs[0].default_value=val;li.new(add.outputs[0],q.inputs[1]);li.new(q.outputs[0],nd.get('Material Output').inputs[0])
 materials[h]=m;return m
faces=[(0,1,5,4),(2,6,7,3),(1,3,7,5),(0,4,6,2),(4,5,7,6),(0,2,3,1)]
class Build:
 def __init__(self):self.v=[];self.f=[];self.m=[];self.uv=[]
 def block(self,p,d,m,rot=(0,0,0),origin=None,uv=None):
  off=len(self.v);pv=V(p);O=V(origin or p);R=Euler(tuple(rad(x) for x in rot)).to_matrix()
  for i in range(8):
   v=pv+V([d[j]*(.5 if i&(1<<j) else -.5) for j in range(3)])
   self.v.append(O+R@(v-O))
  for j,f in enumerate(faces):
   self.f.append(tuple(i+off for i in f));self.m.append(m)
   if uv:
    u,v,U,W=uv[j];self.uv.extend([(u,W),(U,W),(U,v),(u,v)])
 def mesh(self,name,c=world):
  me=b.data.meshes.new(name);me.from_pydata(self.v,[],self.f);me.update()
  slots={}
  for poly,ma in zip(me.polygons,self.m):
   if ma not in slots:
    slots[ma]=len(slots);me.materials.append(mat(ma) if isinstance(ma,str) else ma)
   poly.material_index=slots[ma]
  if self.uv:
   layer=me.uv_layers.new(name='Atlas')
   for loop,uv in zip(layer.data,self.uv):loop.uv=uv
  return put(name,me,c)
def cube(n,p,d,m,c=effects):
 a=Build();a.block((0,0,0),d,m);o=a.mesh(n,c);o.location=p;return o
def key(o,prop,tm,value):
 setattr(o,prop,value);o.keyframe_insert(data_path=prop,frame=tm)
def euler(a):return tuple(rad(x) for x in a)
def lamp(name,p,typ,energy,rgb,r=1):
 data=b.data.lights.new(name,typ);data.energy=energy;data.color=rgb
 ob=put(name,data,cams);ob.location=p
 if typ=='POINT':data.shadow_soft_size=r
 return ob
sun=lamp('Sol de outono',(0,0,19),'SUN',3.2,(1,.86,.72));sun.rotation_euler=euler((31,-29,-17));sun.data.angle=.015
stone=['767583','686978','82818b','606572','777886','8b8990']
light=['c3b4a1','cdbfa9','dbceb5','b4aa9c','b6aa97']
dark=['424152','535363','424858','4b5260']
metal='ad703c';brass='dfac5b';wood='593836'; slate='2c3045';blue='26254c'
a=Build();f=a.block
# Lajes, juntas, costuras de metal e grandes pilares
f((0,0,-.86),(17,25,1.48),dark[0])
for j in range(-12,13):
 for i in range(-8,9):
  if i==-6:continue
  f((i,j,-.093),(.99,.99,.186),pick(stone if abs(i)<5 else dark))
  if random.random()<.6:f((i+random.uniform(-.35,.35),j+random.uniform(-.3,.3),.001),(.13,.06,.004),pick(stone))
for x in (-4.5,4.5,-.105,.105,-5.45,-6.55):
 f((x,0,.01),(.065,25,.019),brass)
for y in (-.13,.13):f((0,y,.016),(11,.065,.026),brass)
for x in (-3,-2,-1,1,2,3):
 f((x,0,.026),(.32,.32,.03),metal,(0,0,45));f((x,0,.045),(.2,.2,.012),brass,(0,0,45))
for side in (-1,1):
 x=side*8
 for y in range(-12,13):
  f((x,y,.5),(.94,.99,1),pick(light));f((x,y,1.08),(1.02,1,.18),pick(stone))
  if y%4==0:
   f((x,y,1.34),(1.02,1,.61),pick(light));f((x,y,1.72),(1.14,1.14,.18),slate)
 for y in (-12,-6,0,6,12):
  f((side*7,y,-4),(2.54,2.7,6),pick(stone))
  for dz in range(1,4):f((side*7,y,-dz-.95),(2.2,6.31-dz*1.28,1),pick(stone))
for s in (-1,1):
 y=11.55*s
 for side in (-1,1):
  x=side*4.7
  for j in range(9):
   f((x,y,j+.5),(1.95,1.82,.988),pick(light))
   f((x-side*1.12,y,j+.5),(.39,1.4,.99),pick(light))
  for h in (.33,4.52,8.58):f((x,y,h),(2.72,2.42,.55),pick(stone))
  for j in range(3):f((side*(3.1-.65*j),y,5.16+j*.73),(1.45,1.53,.8),pick(light))
  f((x,y-s*1.01,5.02),(1.51,.12,4.8),blue)
  for h in (3.2,6.93):f((x,y-s*1.1,h),(1.53,.12,.09),brass)
  for j in range(5):f((x,y-s*1.1,4.13+j*.38),(.26,.13,.24),brass if j<4 else slate)
  f((side*4.7,y,10.38),(1.86,1.88,3.2),wood)
  for j in range(6):
   f((side*(6+j*.43),y,7.7-j*.52),(1,2.13,.64),pick(light))
 f((0,y,7.55),(11.68,2.12,1.42),pick(light))
 f((0,y,8.39),(12.22,2.56,.34),slate)
 for j in range(5):
  f((0,y,11.83+j*.5),(13-j*2.35,3.08,.57),slate)
 f((0,y,11.28),(10.32,.64,.8),wood)
 for j in range(3):
  w=[3.2,2.65,2.3][j]
  f((0,y,9.02+j*.61),(w,w*.78,.62),metal);f((0,y,8.83+j*.61),(w+.12,w*.78+.12,.12),brass)
 f((0,y,10.76),(.45,.45,1.43),wood);f((0,y,8.58),(.44,.44,.55),brass)
a.mesh('Ponte • lajes, arcadas, sinos e latão')
a=Build();f=a.block
# Marcador de papel à direita da linha
for s in (-1,1):f((5.6,s*.42,.64),(.18,.19,1.24),wood)
f((5.6,0,1.24),(.85,1.36,.21),metal);f((5.57,0,1.38),(.4,1.51,.09),'f4dec2')
for i in range(5):f((5.57,-.5+i*.25,1.439),(.13,.13,.03),slate if i<4 else brass)
f((5.89,.51,1.77),(.17,.24,.92),wood);f((5.6,.51,2.16),(.71,.25,.17),brass)
a.mesh('Chapa de conferência • quinto espaço')
a=Build();f=a.block
for i in range(25):
 f((-6,i-12,-.078),(1,1,.06),'347786')
 for j in range(4):f((-6+random.uniform(-.4,.4),i-12+random.uniform(-.35,.35),-.035),(.11,random.uniform(.09,.31),.012),pick(['79bcc5','5199ac','337290']))
for y in (-5.5,5.5):
 x=6.1
 for h,w,d,m in [(.2,1.24,.4,slate),(.74,.64,.75,metal),(1.23,1.28,.31,wood),(1.42,1.4,.13,brass)]:f((x,y,h),(w,w,d),m)
 for j in range(9):
  ob=cube('Brasa '+str(j),(x+random.uniform(-.44,.44),y+random.uniform(-.4,.4),1.68),(.28,.28,.7),pick(['!2ff7c21','!3ffbe4a','!2ff500a']),orun)
  for t in range(1,245,8):key(ob,'scale',t,(1,1,random.uniform(.6,1.58)))
 lamp('Fogo',(x,y,2.07),'POINT',120,(1,.28,.046),.5)
a.mesh('Água rasa e braseiros',orun)
a=Build();f=a.block
f((0,0,-7.4),(140,140,.3),'43818f')
for i in range(105):
 x=random.choice([-1,1])*random.randint(16,58); y=random.randint(-45,45)
 h=random.randint(2,16)+abs(x)*.22
 f((x,y,-8+h*.5),(6,7,h),'737789' if abs(x)<30 else '778da1')
 f((x,y,h-7.99),(6,7,.4),'788258')
for s in [-1,1]:
 f((0,s*25,-3),(25,25,5.9),'72733f')
 for i in range(25):
  x,y=random.randrange(-13,14),random.randint(16,34)*s;h=random.uniform(4,8)
  f((x,y,h*.5-1),(.7,.7,h),wood)
  m=pick(['aa6c37','798449','4a7252','c18542'])
  for j in range(3):f((x,y,h+j-2),(4-j,4-j,1.66),m)
for i in range(24):
 x=pick([-1,1])*random.randint(11,20);y=random.randint(-29,29);h=random.randint(3,10)
 f((x,y,h/2-6),(3,4,h),pick(light))
 for z0 in range(4):f((x,y,h-6+.55*z0),(4-.89*z0,4.6,.6),slate)
a.mesh('Margens • vale, telhados e pomar',hill)
# Importa atlas e hierarquia do personagem. Frente norte = -Y, 16 unidades por bloco.
model=json.loads((D/'iven_duelista_veu.bbmodel').read_text(encoding='utf8'))
texpath=D/'iven_atlas.png';texpath.write_bytes(base64.b64decode(model['textures'][0]['source'].split(',')[1]))
im=b.data.images.load(str(texpath));im.pack()
cloth=mat('464277');nd=cloth.node_tree.nodes;li=cloth.node_tree.links
img=nd.new('ShaderNodeTexImage');img.image=im;img.interpolation='Closest'
bs=nd.get('Principled BSDF')
li.new(img.outputs[0],nd.get('Emission').inputs[0])
bs.inputs['Emission Strength'].default_value=.64
mdata={o['uuid']:o for o in model['elements']}
def axes(q):return V([-q[0],q[2],q[1]])/16
def rot(q):return euler((-q[0],q[2],q[1]))
joints={};rest={};init={}
def read(g,parent,origin):
 n=g['name'];piv=axes(g['origin']);obj=pos(n,piv-origin,npc)
 if parent:obj.parent=parent
 obj.rotation_euler=rot(g['rotation']);joints[n]=obj;rest[n]=V(obj.rotation_euler);init[n]=obj.location.copy()
 a=Build()
 for sub in g['children']:
  if isinstance(sub,dict):read(sub,obj,piv);continue
  e=mdata[sub];lo,hi=axes(e['from']),axes(e['to'])
  uv=[]
  for face in ['north','south','west','east','up','down']:
   u,v,U,w=e['faces'][face]['uv'];uv.append([u/512,1-v/512,U/512,1-w/512])
  r=e['rotation'];a.block((lo+hi)*.5-piv,[abs(x) for x in hi-lo],cloth,(-r[0],r[2],r[1]),axes(e['origin'])-piv,uv)
 if a.v:
  part=a.mesh('m • '+n,npc);part.parent=obj
# Separar botas
def splitleg(g):
 if g['name'].startswith('joelho_'):
  sd=g['name'].split('_')[-1]
  ids=[u for u in g['children'] if isinstance(u,str) and mdata[u]['name'].split('_')[0] in ('sola','bota','tornozelo','tacha')]
  g['children']=[v for v in g['children'] if v not in ids]+[dict(name='pe_'+sd,origin=[g['origin'][0],2.25,0],rotation=[0,0,0],children=ids)]
 for h in g['children']:
  if isinstance(h,dict):splitleg(h)
for g in model['outliner']:splitleg(g);read(g,None,V())
for x0,y0,w,h in [(-.02,.12,.38,.36),(-.3,.3,.22,.22)]:
 n=24;me=b.data.meshes.new('Contato')
 me.from_pydata([(x0+w*cos(j*2*pi/n),y0+h*sin(j*2*pi/n),.006) for j in range(n)],[],[tuple(range(n))]);me.materials.append(mat('393944'));sh=put('Sombra • apoio',me,world)
 for t,k in [(1,0),(33,.16),(43,-.29),(60,-.26),(81,0),(99,.25),(112,-1.02),(135,-.18),(161,.18),(174,-.45),(192,-.42),(224,0)]:key(sh,'location',t,(0,k,0))
def pose(t,n,angles):
 ob=joints[n];key(ob,'rotation_euler',t,rest[n]+V(euler(angles)))
def shift(t,n,offset):
 key(joints[n],'location',t,init[n]+V(offset))
# Cada pose contém tronco, braço dominante, cotovelo, direção da ponta em coordenadas mundiais e flexão.
seq=[
 (1,-12,10,20,23,(-.07,-.95,-.26),0,0),
 (15,-15,5,26,28,(.32,-.90,-.3),.04,.02),
 (27,19,-8,38,37,(-.84,-.28,.61),.12,.11),
 (33,23,-12,41,44,(-.8,-.31,.68),.16,.13),
 (38,-12,17,65,8,(.28,-.95,-.10),-.18,.14),
 (43,-35,14,56,6,(.88,-.25,-.34),-.29,.2),
 (50,-31,10,46,19,(.74,-.45,.47),-.28,.13),
 (55,5,-2,69,3,(-.25,-.95,-.2),-.33,.16),
 (60,26,-7,46,13,(-.95,-.27,-.07),-.26,.19),
 (70,5,1,14,22,(-.24,-.93,-.34),-.09,.08),
 (81,-12,0,7,27,(.19,-.95,-.32),0,0),
 (92,18,-5,3,6,(-.4,-.82,-.43),.2,.19),
 (99,23,-7,2,11,(-.2,-.95,-.22),.25,.23),
 (105,8,12,68,8,(.19,-.96,.13),-.67,.24),
 (112,-8,18,76,4,(.1,-.98,.05),-1.02,.26),
 (123,-10,5,24,28,(.04,-.92,-.39),-.57,.12),
 (135,-16,8,12,28,(.3,-.9,-.35),-.18,.03),
 (146,4,-1,28,41,(0,-.48,.92),.05,.07),
 (155,28,-11,62,36,(-.79,-.24,.68),.15,.16),
 (161,31,-13,64,38,(-.85,-.19,.54),.18,.19),
 (167,-4,11,66,4,(.10,-1,.1),-.18,.18),
 (174,-38,17,41,10,(.9,-.1,-.36),-.45,.19),
 (178,-36,14,34,18,(.84,-.18,-.48),-.42,.19),
 (192,-36,14,34,18,(.84,-.18,-.48),-.42,.19),
 (197,-32,12,27,24,(.68,-.5,-.55),-.38,.16),
 (210,-21,6,17,27,(.21,-.83,-.55),-.2,.07),
 (224,-12,0,8,24,(.08,-.93,-.38),0,0),
 (240,-14,3,11,27,(.01,-.97,-.24),.03,.016)]
# IK de duas pernas. Pés aterrissam alternadamente antes de cada transferência de peso.
last=None
for t,yaw,cross,swing,elbow,tip,y,low in seq:
 shift(t,'quadril',(.02*sin(t*.07),0,-low))
 shift(t,'raiz_iven',(0,y,.02))
 pose(t,'tronco',(4+low*34,low*20,yaw))
 pose(t,'cabeca',(-low*24,0,-yaw*.74))
 pose(t,'braco_dir',(-swing,-14-max(0,yaw)*.32,cross))
 pose(t,'cotovelo_dir',(-elbow+15,0,0))
 pose(t,'braco_esq',(9-.56*swing,17+low*52,-yaw*.5))
 pose(t,'cotovelo_esq',(17+elbow*.46,0,0))
 pose(t,'perfurador',(y*11,5*sin(t*.1),0))
 for s,suffix in [(1,'dir'),(-1,'esq')]:
  target=-.18*s+low*.17
  if 96<t<124:target+=s*(-.10 if t>102 else .03)
  h=.64-low
  # Comprimentos e ângulos dos dois segmentos no plano de avanço
  gap=min(.65,math.hypot(target,h));bend=math.acos(min(1,gap/.653))
  hip=-math.atan2(target,h)+bend
  pose(t,'coxa_'+suffix,(-math.degrees(hip),s*7,-s*9))
  pose(t,'joelho_'+suffix,(math.degrees(2*bend),0,0))
  pose(t,'pe_'+suffix,(math.degrees(hip-2*bend),-s*7,0))
  pose(t,'aba_'+suffix,(-11+s*y*13,-s*7,-s*yaw*.27))
 for i,n in enumerate(['veu_raiz','veu_meio','veu_ponta']):
  w=min(t,178) if t<=192 else t-14
  pose(t,n,(3*cos(w*.17-i),4.6*sin(w*.14-i)+i*3*cos(w*.22),-yaw*.35+6*sin(w*.09-i*.51)))
 # O sabre é filho da mão durante todo o gesto. A ponta determina a orientação local.
 b.context.view_layer.update()
 grip=joints['contratempo'];grip.rotation_mode='QUATERNION'
 local=grip.parent.matrix_world.to_quaternion().inverted() @ V(tip).normalized().to_track_quat('Z','Y')
 if last and last.dot(local)<0:local.negate()
 last=local.copy();key(grip,'rotation_quaternion',t,local)
joints['inclinacao'].rotation_euler=(0,0,0)
# Curvas com tangentes limitadas, sem ultrapassar os contatos
for o in joints.values():
 if o.animation_data:
  o.animation_data.action.name='Iven • '+o.name
  for fcu in o.animation_data.action.fcurves:
   for k in fcu.keyframe_points:k.handle_left_type='AUTO_CLAMPED';k.handle_right_type='AUTO_CLAMPED'
def camera(name,eye,look,fov):
 o=put(name,b.data.cameras.new(name),cams);o.location=eye;o.rotation_euler=(V(look)-V(eye)).to_track_quat('-Z','Y').to_euler();o.data.lens=fov;o.data.clip_end=170;return o
wide=camera('Ponte • leitura da arena',(32,-9,22),(0,0,3),34)
front=camera('Guarda • duas rubricas',(-2.12,-5.15,1.29),(-.04,0,1.09),45)
dash=camera('Passo • flanco',(5.45,-3.55,1.81),(0,-1.44,1.05),39)
cut=camera('Quinta passagem • Aethr',(-1.22,-6.8,1.73),(.03,-.5,1.11),43)
sc.camera=cut
for t,n,c in [(1,'01 Guarda',front),(26,'02 Duas rubricas',None),(84,'03 Passo de cobrança',dash),(132,'04 Intervalo',cut),(178,'05 Suspensão',None),(192,'06 Corte ausente',None),(217,'07 Reposição',None)]:
 mk=sc.timeline_markers.new(n,frame=t)
 if c:mk.camera=c
def tipat(t,dist=1.55):
 sc.frame_set(t);return joints['contratempo'].matrix_world @ V((0,0,dist))
# Fitas espaciais formadas pela trajetória registrada, sem objeto perseguidor.
def visible(o,a,h,small=0.00001):
 for t,v in [(a-1,small),(a,1),(h,1),(h+1,small)]:key(o,'scale',t,(v,v,v))
def strip(name,verts,ma,group=effects):
 mesh=b.data.meshes.new(name);mesh.from_pydata(verts,[],[(j,j+1,j+3,j+2) for j in range(0,len(verts)-2,2)]);mesh.materials.append(mat(ma))
 return put(name,mesh,group)
def segment(name,a,d,w,ma,st,en):
 a=V(a);d=V(d);ob=cube(name,(a+d)*.5,(w,w,(a-d).length),ma)
 ob.rotation_euler=(d-a).to_track_quat('Z','Y').to_euler();visible(ob,st,en);return ob
def path(st,en,dist):
 keys=[tipat(i,dist) for i in range(st,en+1)];points=[]
 for j in range(len(keys)-1):
  a,b0,c,d=keys[max(0,j-1)],keys[j],keys[j+1],keys[min(len(keys)-1,j+2)]
  for k in range(6):
   t=k/6;points.append(.5*(2*b0+(-a+c)*t+(2*a-5*b0+4*c-d)*t*t+(-a+3*b0-3*c+d)*t*t*t))
 points.append(keys[-1]);return points
def ribbon(st,en,dist,width,ma,lag=0,until=None,name='Fio'):
 out=path(st,en,dist);inside=path(st,en,dist-width)
 for j in range(en-st):
  vs=[]
  for k in range(j*6,j*6+7):
   w=sin(k*pi/(len(out)-1))**.75;vs.extend((out[k],out[k].lerp(inside[k],w)))
  ob=strip(name,vs,ma)
  visible(ob,st+j+1+lag,until if until else st+j+5+lag)
for f0,f1 in [(33,42),(50,59),(161,174)]:
 ribbon(f0,f1,1.52,.115,'!1.483c5fe')
 ribbon(f0,f1,1.56,.03,'!3.2cbfaff')
 ribbon(f0,f1,1.30,.018,'!1.787c5ff')
# Luz vermelha da linha de investida
for i in [-1,1]:segment('Linha de avanço',(.22*i,0,.046),(.22*i,-3.35,.046),.032,'!2.3ff443b',88,105)
for i in [-1,1]:segment('Seta de avanço',(.32*i,-2.71,.05),(0,-3.15,.05),.04,'!2ff4c3c',92,105)
# Memória espacial e marca vazia
ribbon(161,174,1.52,.045,'!2.09adfff',0,192,'01 • trajetória retida')
ribbon(161,174,1.46,.019,'!1.58bb5f5',0,192,'02 • desvio')
ribbon(161,174,1.55,.25,'!2.195d7ff',30,None,'03 • corte liberado')
ribbon(161,174,1.57,.046,'!4c8f4fc',30,None,'04 • fio de luz')
apex=tipat(167,1.52)
for j in range(5):
 sq=pos('Marca '+str(j+1),apex+V(((j-2)*.115+.75,-.10,-.39)),effects)
 for s in [-1,1]:
  for axis in [0,2]:
   ob=cube('Costura',(.045*s if axis==0 else 0,0,.045*s if axis==2 else 0),(.011 if axis==0 else .10,.012,.011 if axis==2 else .10),'!2.1c7eaf5');ob.parent=sq
 if j<4:
  ob=cube('Perfuração',(0,0,0),(.076,.015,.08),'!1.790caff');ob.parent=sq
 visible(sq,172+j,192)
for i in range(2):
 a=V((1,0,.44)).normalized() if i==0 else V((-.44,0,1)).normalized()
 ob=segment('Estalo',apex-a*.56,apex+a*.56,.032,'!6daf5ff',192,194)
for i in range(37):
 off=V((random.uniform(-1.25,1.25),random.uniform(-.8,.5),random.uniform(-.5,1.5)))
 ob=cube('Fração',apex,(.023,.023,random.uniform(.035,.175)),pick(['!2adcaff','!3d9ffff','!2f3ca82']))
 ob.rotation_euler=off.to_track_quat('Z','Y').to_euler()
 key(ob,'location',191,apex);key(ob,'location',201,apex+off);visible(ob,192,random.randint(194,201))
for j in [-1,1]:
 for i in range(9):
  q=apex+V((j*(.35+i*.088),0,j*(.14+i*.03)))
  ob=cube('Tempo que se fecha',q,(.027,.024,.044),'!2a8dbff')
  key(ob,'location',178,q);key(ob,'location',192,apex);visible(ob,177,191)
for t in [38,55,192]:
 o=lamp('Contato '+str(t),tipat(t if t<100 else 167,1.28),'POINT',1,(.36,.78,1),.36)
 for i,v in [(t-2,0),(t,24),(t+3,0)]:key(o.data,'energy',i,v)
for ob in effects.objects:
 if ob.animation_data:
  for fc in ob.animation_data.action.fcurves:
   if fc.data_path=='scale':
    for k in fc.keyframe_points:k.interpolation='CONSTANT'
sc.frame_set(184)
for ar in b.context.screen.areas if b.context.screen else []:
 if ar.type=='VIEW_3D':
  ar.spaces.active.overlay.show_overlays=False;ar.spaces.active.region_3d.view_perspective='CAMERA';ar.spaces.active.shading.color_type='TEXTURE'
sc.render.filepath='//previa/';sc['Notas']='Estudo 02 • Iven | 24 fps | quadros 178–192: suspensão. Sem scripts em execução na cena.'
b.context.preferences.filepaths.save_version=0
b.ops.wm.save_as_mainfile(filepath=str(D/'Bellmoor.blend'),compress=True)
def still(name,cam,t):
 sc.frame_set(t);sc.camera=cam;sc.render.filepath=str(D/name);b.ops.render.render(write_still=True)
still('Quinta.png',cut,184)
sc.timeline_markers.clear()
still('Ponte.png',wide,12)
still('Guarda.png',front,25)

still('Corte.png',cut,169)
still('Passo.png',dash,108)
still('Retorno.png',cut,198)

