// OHM • fontes paramétricas dos dois modelos. Node.js, sem dependências externas.
// Execute em uma pasta vazia para obter novas cópias. Nunca sobrescreve o trabalho do artista.
const fs=require('node:fs'), z=require('node:zlib'),crypto=require('node:crypto')
const save=(name,data)=>fs.writeFileSync(name,data,{flag:'wx'})
const uid=()=>crypto.randomUUID(), V=[0,0,0], round=x=>Math.round(x*10000)/10000
function png(w,h,data){
 function u(n){let a=Buffer.alloc(4);a.writeUInt32BE(n>>>0);return a}
 function part(n,b){let s=Buffer.concat([Buffer.from(n),b]),r=-1;for(let c of s){r^=c;for(let i=0;i<8;i++)r=(r>>>1)^(r&1?0xedb88320:0)}return Buffer.concat([u(b.length),s,u(~r)])}
 let rows=[];for(let i=0;i<h;i++)rows.push(Buffer.from([0]),data.subarray(i*w*4,(i+1)*w*4))
 return Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),part('IHDR',Buffer.concat([u(w),u(h),Buffer.from([8,6,0,0,0])])),part('IDAT',z.deflateSync(Buffer.concat(rows),{level:9})),part('IEND',Buffer.alloc(0))])
}
const colors={cabelo:'2e2530',sombra:'17141e',franja:'3e3035',olho:'100f17',pele:'965f43',marfim:'e9d7b8',osso:'bdab95',veu:'292449',borda:'453e65',vinco:'171831',luz:'e7d2a3',aco:'968d86',botas:'382937',couro:'583828',cinto:'372523',ouro:'d5a458',latao:'b6803f',bronze:'745034',sola:'191626',pano:'302c3a',casaco:'28252e',linha:'534954',calca:'211f2d',luva:'2b2023',punho:'483036',prata:'ccd6de',fio:'f2f3ff',azul:'8290a8',canal:'49526c',raio:'9bf0ef'}
let p,atlas,S,X,Y,H,seed=92,bones,unit
function init(name,item){
 S=item?256:512;unit=item?5:3;atlas=Buffer.alloc(S*S*4);X=Y=1;H=0;bones={}
 p={meta:{format_version:'4.10',model_format:item?'java_block':'free',box_uv:false},name,model_identifier:'ohm:'+name,visible_box:[4,3,1],resolution:{width:S,height:S},elements:[],outliner:[],textures:[]}
}
const rand=()=>((seed=seed*16807%2147483647)/2147483647)
function tile(w,h,m){
 w=Math.max(2,Math.round(w*unit));h=Math.max(2,Math.round(h*unit))
 if(X+w+1>=S){Y+=H+1;X=1;H=0}if(Y+h+1>=S)throw Error('aumentar atlas')
 let uv=[X,Y,X+w,Y+h];H=Math.max(h,H)
 let a=parseInt(colors[m],16),metal=['prata','bronze','latao','ouro','aco','fio','azul','canal'].includes(m)
 for(let j=0;j<h;j++)for(let i=0;i<w;i++){
 let t=rand(), f=(t>.91?1.13:t<.17?.87:1)+(.5-j/h)*.09
 if(metal)f+=(j===0?.19:j===h-1?-.16:0)+((i+Math.floor(j*.55))%13<2?.11:0)
 if(m==='cabelo'||m==='franja')f+=.095*(i%4)+.12*(j<2)
 if(m==='casaco'||m==='pano')f+=((i+j)%9===0||(i-j)%9===0)?.19:-.015
 if(m==='veu')f+=.08*Math.sin(j*1.42+i*.33)
 if(m==='marfim')f=0.58+0.42*f
 if(h>4&&w>4&&(i===0||i===w-1||j===h-1))f*=.85
 let k=4*((Y+j)*S+X+i)
 for(let c=0;c<3;c++)atlas[k+c]=Math.min(255,Math.round((a>>(16-8*c)&255)*f));atlas[k+3]=255
 }
 X+=w+1;return uv
}
function group(parent,name,origin,rotation=V){
 let g={name,origin:origin.map(round),rotation,uuid:uid(),export:true,visibility:true,isOpen:false,mirror_uv:false,children:[]}
 ;(parent?parent.children:p.outliner).push(g);bones[name]=g;return g
}
function cube(g,name,from,to,mat,rotation=V,origin=null){
 let dims=to.map((v,i)=>v-from[i]),[w,h,d]=dims,faces={}
 for(let [n,[a,b]] of Object.entries({north:[w,h],south:[w,h],west:[d,h],east:[d,h],up:[w,d],down:[w,d]}))faces[n]={uv:tile(a,b,mat),texture:0}
 let e={name,type:'cube',autouv:0,box_uv:false,from:from.map(round),to:to.map(round),origin:(origin||from.map((v,i)=>v+dims[i]/2)).map(round),rotation,faces,visibility:true,export:true,uuid:uid()}
 p.elements.push(e);g.children.push(e.uuid)
}
function box(g,n,x,y,z,w,h,d,m,r=V){cube(g,n,[x-w/2,y-h/2,z-d/2],[x+w/2,y+h/2,z+d/2],m,r)}
function finish(item=false){
 if(item){p.resolution={width:16,height:16};for(let e of p.elements)for(let f of Object.values(e.faces))f.uv=f.uv.map(x=>x*16/S)}
 let name=p.name,b=png(S,S,atlas)
 p.textures=[{path:'',name:name+'.png',folder:item?'item':'entity',namespace:'ohm',id:'0',width:S,height:S,uv_width:S,uv_height:S,particle:true,render_mode:'default',visible:true,internal:true,saved:true,uuid:uid(),source:'data:image/png;base64,'+b.toString('base64')}]
 if(item)p.textures[0].uv_width=p.textures[0].uv_height=16
 save(name+'.png',b);save(name+'.bbmodel',JSON.stringify(p))
 console.log(name,p.elements.length,'cubos',Object.keys(bones).length,'grupos',Y+H,'px')
}
function saber(parent,base,scale){
 const t=([x,y,z])=>[base[0]+scale*(x-8),base[1]+scale*(y+3),base[2]+scale*(z-8)]
 let cab=group(parent,'empunhadura',base),guard=group(parent,'guarda_latao',t([8,1,8])),blade=group(parent,'lamina',t([8,2,8])),tip=group(parent,'ponta',t([8,23,8]))
 function sl(g,n,x,y,w,h,d,m,a=0){box(g,n,...t([x,y,8]),w*scale,h*scale,d*scale,m,[0,0,a])}
 sl(cab,'cabo',8,-3.1,1.35,8.3,1.4,'punho')
 sl(cab,'pomo',8,-7.5,1.92,1.02,1.82,'latao');sl(cab,'base',8,-8.15,1.35,.45,1.38,'ouro')
 for(let j=0;j<6;j++)sl(cab,'trama_'+j,8,-6.35+j*1.18,1.47,.39,1.54,j===0||j===5?'bronze':'sombra')
 sl(guard,'colar',8,.5,2.1,1.3,2.12,'bronze');sl(guard,'travessa',8,1.38,6.4,.76,2.68,'latao')
 sl(guard,'perfil',8,1.85,6.36,.22,2.73,'ouro')
 for(let dir of [-1,1])sl(guard,'aba_'+dir,8+dir*2.97,1.07,.63,1.84,2.65,'ouro')
 sl(guard,'talao',8,2.57,2.15,1.15,1.29,'ouro')
 // Perfil progressivo da curvatura. Aro e quadrados repetem a costura do véu.
 let ys=[3,10,16,20,23,25.6,27.7,29.5,30.6,31.25,31.8],cx=[8,8,8.08,8.23,8.41,8.6,8.79,9.02,9.26,9.47],ws=[2.04,1.95,1.87,1.78,1.65,1.48,1.22,.89,.59,.28]
 for(let i=0;i<cx.length;i++){
 let y=(ys[i]+ys[i+1])/2,h=ys[i+1]-ys[i],w=ws[i],x=cx[i],g=i<4?blade:tip,d=.74-.026*i
 sl(g,'dorso_'+i,x+w*.36,y,w*.28,h,d,'azul')
 sl(g,'mesa_'+i,x-w*.04,y,w*.52,h,d+.013,'prata')
 sl(g,'gume_'+i,x-w*.40,y,w*.20,h,d*.75,'fio')
 if(i<5)sl(g,'sulco_'+i,x+.22,y,.14,h,d+.049,'canal')
 }
 for(let j=0;j<4;j++)sl(blade,'puncao_'+j,7.88,3.7+j*.84,.46,.46,.82,'latao')
 for(let dir of [-1,1]){sl(blade,'aro_h_'+dir,7.88,7.06+dir*.26,.64,.10,.82,'ouro');sl(blade,'aro_v_'+dir,7.88+dir*.27,7.06,.1,.45,.82,'ouro')}
}
init('contratempo',true)
saber(null,[8,-3,8],1)
p.display={}
for(let [n,r,t,k] of [['thirdperson_righthand',[0,90,-10],[0,8.65,.3],.8],['thirdperson_lefthand',[0,-90,10],[0,8.65,.3],.8],['firstperson_righthand',[0,90,20],[1.13,5.45,1.13],.6],['firstperson_lefthand',[0,-90,-20],[1.13,5.45,1.13],.6],['gui',[0,0,-45],[-1.05,-1,0],.48],['ground',[0,0,-45],[0,2,0],.31],['fixed',[0,180,-45],[1,-1,0],.48]])p.display[n]={rotation:r,translation:t,scale:[k,k,k]}
finish(true)
init('iven_duelista_veu',false)
const root=group(null,'raiz_iven',[0,0,0]),pelvis=group(root,'quadril',[0,12,0]),torso=group(pelvis,'tronco',[0,13,0]),neck=group(torso,'cabeca',[0,24,0])
box(torso,'gibao',0,18.4,0,8,11.6,4.45,'casaco')
box(torso,'lapela',-.3,19,-2.32,1.15,7.1,.25,'sombra',[0,0,-9])
for(let i=0;i<3;i++)box(torso,'botao_'+i,.65-i*.18,16.6+i*1.85,-2.54,.58,.58,.32,'latao')
box(torso,'pala',0,21,2.32,8.12,2.5,.31,'pano')
box(torso,'emenda',0,18.1,2.28,.38,5.54,.23,'linha')
box(pelvis,'base_casaca',0,12.9,0,8.46,3.1,4.64,'casaco')
box(pelvis,'correia',0,14.43,0,8.78,1.62,5.03,'couro')
box(pelvis,'fivela',-.24,14.48,-2.66,2.26,1.83,.47,'latao')
box(pelvis,'vazio_fivela',-.24,14.46,-2.94,1.43,1.07,.12,'cinto')
box(pelvis,'lingueta',-.67,14.46,-3.08,.84,.22,.21,'ouro')
const token=group(pelvis,'perfurador',[2.99,14,-2.7],[0,0,-7])
box(token,'passante',3,13.71,-2.81,.68,1.78,.42,'cinto')
box(token,'chapa',3,12.12,-2.87,1.61,2.46,.51,'latao')
box(token,'dobra',3,13.22,-3.18,1.82,.39,.28,'ouro')
for(let j=0;j<4;j++)box(token,'furo_'+j,2.68+(j%2)*.61,12.45-Math.floor(j/2)*.69,-3.17,.32,.38,.16,'cinto')
for(let sign of [1,-1]){
 let side=sign===1?'dir':'esq',x=sign*2.24
 let thigh=group(pelvis,'coxa_'+side,[x,12.7,0]),shin=group(thigh,'joelho_'+side,[x,6.48,0])
 box(thigh,'calca_'+side,x,9.69,0,4.14,6.6,4.16,'calca')
 box(shin,'caneleira_'+side,x,4.32,0,4.04,5.02,4.05,'cinto')
 box(shin,'cinta_'+side,x,5.97,0,4.29,1.32,4.36,'botas')
 box(shin,'virola_'+side,x,6.59,0,4.33,.23,4.41,'bronze')
 box(shin,'bota_'+side,x,1.66,-.48,4.26,2.06,5.18,'botas')
 box(shin,'sola_'+side,x,.37,-.49,4.31,.74,5.26,'sola')
 box(shin,'tornozelo_'+side,x,2.93,0,4.24,.74,4.22,'couro')
 box(shin,'tacha_'+side,x+sign*2.15,2.94,-1,.23,.51,.51,'ouro')
 let tail=group(pelvis,'aba_'+side,[x,13.62,0],[0,0,sign*6])
 box(tail,'saia_'+side,x,11.2,0,4.2,4.8,5.12,'pano')
 box(tail,'barra_'+side,x,8.88,0,4.24,.39,5.16,'bronze')
 box(tail,'debrum_'+side,x-sign*1.91,11.36,-2.62,.28,4.53,.15,'latao')
 box(tail,'cauda_'+side,x,9.52,2.82,4.08,6.68,.61,'casaco',[-6,0,0])
 let ax=sign*6.34,arm=group(torso,'braco_'+side,[ax,23,0]),fore=group(arm,'cotovelo_'+side,[ax,18,0],[sign===1?22:8,0,0]),hand=group(fore,'mao_'+side,[ax,14,0])
 let mat=sign===1?'osso':'pano'
 box(arm,'manga_'+side,ax,21,0,4.15,6.14,4.26,mat)
 box(fore,'braco_baixo_'+side,ax,16.1,0,3.94,4.7,4.08,mat)
 for(let i=0;i<3;i++)box(fore,'faixa_'+side+i,ax,17.68-1.18*i,0,4.01,.59,4.13,sign===1?'marfim':'casaco',[0,0,i%2?4:-4])
 box(fore,'bracelete_'+side,ax,14.34,0,4.19,1.31,4.28,'cinto')
 box(fore,'friso_'+side,ax,14.85,0,4.25,.24,4.32,'bronze')
 box(hand,'luva_'+side,ax,12.69,0,3.69,2.85,3.8,'luva')
 box(hand,'polegar_'+side,ax-sign*1.59,12.96,-1.57,1.04,1.48,1.28,'punho')
 if(sign===1){
 let shoulder=group(arm,'ombreira',[ax,23.8,0])
 box(shoulder,'lamela_baixa',ax,21.72,0,4.82,1.87,4.9,'bronze')
 box(shoulder,'friso_inferior',ax,20.91,0,4.9,.32,4.98,'latao')
 box(shoulder,'lamela_alta',ax,23.23,0,5.13,2.24,5.16,'latao')
 box(shoulder,'topo',ax,24.46,0,4.48,.52,4.69,'bronze')
 for(let i of [-1,1])box(shoulder,'rebite_'+i,ax+1.76*i,23.23,-2.64,.53,.54,.22,'ouro')
 const grip=[ax,12.61,0],weapon=group(hand,'contratempo',grip,[0,-51,0]),tilt=group(weapon,'inclinacao',grip,[0,0,131])
 saber(tilt,grip,.715)
 }
}
box(neck,'rosto',0,28.24,.06,8.1,8.06,7.96,'pele')
box(neck,'nuca',0,29.18,3.6,8.44,6.93,1.39,'cabelo')
box(neck,'cabelo_alto',0,32.11,0,8.88,2.24,8.69,'cabelo')
box(neck,'mecha_superior',.68,33.2,.34,6.33,.93,7.17,'cabelo',[0,0,4])
for(let sign of [-1,1]){
 box(neck,'costeleta_'+sign,sign*4.01,29.42,.07,1.13,4.87,7.53,'cabelo')
 box(neck,'mecha_'+sign,sign*4.13,28.55,1.8,1.19,4.95,3.81,'sombra')
}
let mask=group(neck,'mascara',[0,28,-3.9])
box(mask,'ceramica',0,28.12,-4.03,7.98,6.83,.83,'marfim')
box(mask,'emenda_ouro',-2.16,28.57,-4.48,.31,5.73,.1,'latao')
box(mask,'quina',-2.01,30,-4.51,.20,.56,.1,'ouro')
for(let i of [-1,1])box(mask,'fenda_'+i,i*2.14,28.39,-4.57,2.27,.69,.22,'olho')
for(let [i,x,y,w,h,a] of [[0,-3.63,31.1,1.21,1.67,0],[1,-2.47,31.67,1.26,1.39,0],[2,.4,31.73,4.89,1.96,6],[3,2.14,31.1,1.42,2.81,7],[4,3.68,30.75,1.13,3.77,0],[5,1.23,32.72,4.76,1.36,7]])box(neck,'franja_'+i,x,y,-4.15,w,h,1.03,i===2||i===4?'franja':'cabelo',[0,0,a])
box(neck,'gola',0,25.43,-.09,9.05,2.94,9.34,'veu')
box(neck,'prega',0,25.62,-4.8,8.93,1.04,.54,'vinco',[0,0,7])
box(neck,'bainha',0,26.53,-4.79,8.87,.38,.44,'borda',[0,0,-3])
box(torso,'peitilho',0,23.82,-1.28,8.72,1.89,5.89,'vinco')
box(torso,'laco',3.68,24.41,3.56,2.59,2.33,2.65,'veu')
let v1=group(torso,'veu_raiz',[3.4,24.75,4.47],[0,-12,13])
let v2=group(v1,'veu_meio',[9.4,24.75,4.47],[0,7,-23])
let v3=group(v2,'veu_ponta',[15.4,24.75,4.47],[0,10,14])
for(let [i,b,x,w] of [[1,v1,6.4,6.03],[2,v2,12.4,6.03],[3,v3,19.7,8.62]]){
 box(b,'tecido_'+i,x,24.75,4.47,w+(i===2?1.64:.34),4.4,i===2?.54:.56,'veu')
 box(b,'orla_'+i,x,22.7,4.47,w+(i===2?1.64:.34),.33,i===2?.59:.61,'borda')
 box(b,'dobra_'+i,x,26.62,4.47,w+(i===2?1.64:.34),.38,i===2?.57:.59,'vinco')
}
function patch(n,x,y,w,h){box(v3,'marca_'+n,x,y,4.47,w,h,.645,'luz')}
for(let j=0;j<4;j++)patch(j,22.99-1.55*j,24.2,1.03,1.02)
for(let s of [-1,1]){patch('h'+s,16.79,24.2+s*.46,1.09,.17);patch('v'+s,16.79+s*.46,24.2,.17,.76)}
p.animations=[]
function anim(name,length,loop,map){
 let animators={}
 for(let [key,track] of Object.entries(map)){
 let [bone,channel='rotation']=key.split('/')
 animators[bones[bone].uuid]={name:bone,type:'bone',keyframes:track.map(([time,x,y,z])=>({channel,data_points:[{x:String(x),y:String(y),z:String(z)}],uuid:uid(),time,color:-1,interpolation:'linear'}))}
 }
 p.animations.push({uuid:uid(),name,length,loop:loop?'loop':'once',override:false,snapping:20,selected:false,anim_time_update:'',blend_weight:'',start_delay:'',loop_delay:'',animators})
}
const zero=[0,0,0,0]
anim('vigilia',3,true,{
 'tronco/position':[zero,[1.5,0,.22,0],[3,0,0,0]],cabeca:[zero,[1.55,2,-3,0],[3,0,0,0]],braco_dir:[zero,[1.5,3,0,2],[3,0,0,0]],
 veu_raiz:[zero,[1.3,0,5,3],[3,0,0,0]],veu_meio:[zero,[.55,0,-5,-3],[1.75,0,4,7],[3,0,0,0]],veu_ponta:[zero,[.8,0,8,7],[2.2,0,-6,-10],[3,0,0,0]]})
anim('saudacao',1.8,false,{tronco:[zero,[.55,-14,0,0],[1,-14,0,0],[1.8,0,0,0]],cabeca:[zero,[.45,-12,0,0],[.98,-12,0,0],[1.65,0,0,0]],cotovelo_dir:[zero,[.55,36,0,0],[1,36,0,0],[1.8,0,0,0]],inclinacao:[zero,[.55,0,0,-36],[1,0,0,-36],[1.8,0,0,0]],veu_ponta:[zero,[.75,0,7,-14],[1.8,0,0,0]]})
anim('intervalo',1.6,false,{tronco:[zero,[.25,0,14,0],[.5,0,-9,0],[1.1,0,-9,0],[1.6,0,0,0]],inclinacao:[zero,[.25,0,0,-64],[.5,0,0,4],[1.1,0,0,4],[1.6,0,0,0]],braco_dir:[zero,[.25,23,0,13],[.5,10,0,2],[1.1,10,0,2],[1.6,0,0,0]],veu_meio:[zero,[.5,0,0,17],[1.1,0,0,17],[1.35,0,0,-8],[1.6,0,0,0]],veu_ponta:[zero,[.5,0,0,-14],[1.1,0,0,-14],[1.4,0,0,12],[1.6,0,0,0]]})
finish()
