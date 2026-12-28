#version 300 es
precision highp float;
// Um pedaco de campo em blocos, um chefe e um jogador, so para a lente ter o que dobrar. Nao e o jogo.
in vec2 uv; out vec4 cor;
uniform mat4 Volta, Ida; uniform vec3 Olho; uniform vec4 Chefe; uniform vec3 Eu; uniform float Braco; // Chefe: lugar e pose
float h1(vec2 p){p=fract(p*vec2(123.34,456.21));p+=dot(p,p+45.32);return fract(p.x*p.y);}
float gr(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.-2.*f);return mix(mix(h1(i),h1(i+vec2(1,0)),f.x),mix(h1(i+vec2(0,1)),h1(i+vec2(1,1)),f.x),f.y);}
float alt(vec2 c){float d=length(c);return floor(smoothstep(11.,34.,d)*(5.+9.*gr(c*.09))+ (d>8.?step(.86,h1(c+3.)):0.));}
bool tronco(vec2 c){return length(c)>13.&&h1(c*1.7+9.)>.965;}
vec2 bloco(vec3 a,vec3 b,vec3 o,vec3 d,out vec3 n){vec3 m=1./d,q=(o-a)*m,k=abs(m)*b,t1=-q-k,t2=-q+k;float x=max(max(t1.x,t1.y),t1.z),y=min(min(t2.x,t2.y),t2.z);n=-sign(d)*step(t1.yzx,t1.xyz)*step(t1.zxy,t1.xyz);return x>y||y<0.?vec2(1e9):vec2(x,y);}
float melhor;vec3 N;vec3 C;
void caixa(vec3 a,vec3 b,vec3 o,vec3 d,vec3 c){vec3 n;vec2 t=bloco(a,b,o,d,n);if(t.x>0.&&t.x<melhor){melhor=t.x;N=n;vec3 p=o+d*t.x;vec2 w=floor((abs(n.y)>.5?p.xz:abs(n.x)>.5?p.zy:p.xy)*8.);C=c*(.82+.3*h1(w));}}
void main(){
 vec4 p=Volta*vec4(uv*2.-1.,1.,1.);vec3 d=normalize(p.xyz/p.w),o=Olho;melhor=1e9;N=vec3(0,1,0);C=vec3(0);
 vec2 cel=floor(o.xz),st=sign(d.xz);vec2 inv=1./abs(d.xz),t=(st*(cel-o.xz)+max(st,0.))*inv;float ent=0.;vec3 nl=vec3(0,1,0);
 for(int i=0;i<150;i++){float H=alt(cel),sai=min(t.x,t.y);
  float ty=(H-o.y)/d.y;bool tr=tronco(cel);
  if(o.y+d.y*ent<H){melhor=ent;N=nl;vec3 q=o+d*ent;vec2 w=floor(vec2(abs(nl.x)>.5?q.z:q.x,q.y)*16.);bool gz=fract(q.y)>.8||H-q.y<.2;C=(gz?vec3(.30,.42,.16):vec3(.42,.31,.21))*(.75+.4*h1(w));break;}
  if(d.y<0.&&ty>=ent&&ty<=sai){melhor=ty;N=vec3(0,1,0);vec3 q=o+d*ty;C=(length(cel)<7.5?mix(vec3(.46,.45,.43),vec3(.34,.42,.22),step(.62,h1(cel))):vec3(.33,.45,.18))*(.78+.36*h1(floor(q.xz*16.)));break;}
  if(tr){float a=o.y+d.y*ent;if(a<H+6.&&a>H){melhor=ent;N=nl;C=vec3(.30,.22,.15)*(.7+.5*h1(floor(vec2((o+d*ent).x+(o+d*ent).z,a)*8.)));break;}}
  ent=sai;if(ent>140.)break;if(t.x<t.y){t.x+=inv.x;cel.x+=st.x;nl=vec3(-st.x,0,0);}else{t.y+=inv.y;cel.y+=st.y;nl=vec3(0,0,-st.y);}}
 vec3 b=Chefe.xyz;vec3 fe=vec3(.26,.23,.24),ou=vec3(.62,.47,.24);
 caixa(b+vec3(-.45,.8,0),vec3(.3,.8,.32),o,d,fe);caixa(b+vec3(.45,.8,0),vec3(.3,.8,.32),o,d,fe);caixa(b+vec3(0,2.35,0),vec3(.95,.85,.5),o,d,fe*1.15);caixa(b+vec3(0,3.1,0),vec3(1.15,.2,.55),o,d,ou);
 caixa(b+vec3(0,3.65,.05),vec3(.38,.4,.38),o,d,vec3(.36,.30,.28));caixa(b+vec3(0,4.12,.05),vec3(.44,.12,.44),o,d,ou);
 caixa(b+vec3(1.25,2.2+Braco*1.3,.2+Braco*.4),vec3(.26,.9,.3),o,d,fe);caixa(b+vec3(-1.25,2.2,0),vec3(.26,.9,.3),o,d,fe);
 caixa(b+vec3(1.25,3.+Braco*2.4,.9),vec3(.14,.14,1.3),o,d,vec3(.35,.25,.16));caixa(b+vec3(1.25,3.+Braco*2.4,2.2),vec3(.5,.55,.42),o,d,vec3(.5,.5,.52));
 vec3 e=Eu;caixa(e+vec3(0,.38,0),vec3(.22,.38,.13),o,d,vec3(.20,.22,.38));caixa(e+vec3(0,1.12,0),vec3(.25,.36,.14),o,d,vec3(.52,.18,.16));caixa(e+vec3(.34,1.1,0),vec3(.1,.38,.12),o,d,vec3(.52,.18,.16));caixa(e+vec3(-.34,1.1,0),vec3(.1,.38,.12),o,d,vec3(.52,.18,.16));caixa(e+vec3(0,1.72,0),vec3(.24),o,d,vec3(.36,.24,.14));caixa(e+vec3(.4,1.5,-.35),vec3(.05,.05,.8),o,d,vec3(.8,.8,.84));
 vec3 sol=normalize(vec3(.5,.75,.35));vec3 ceu=mix(vec3(.72,.80,.92),vec3(.32,.52,.86),clamp(d.y*1.7+.05,0.,1.));
 if(melhor>200.){cor=vec4(ceu,1);gl_FragDepth=1.;return;}
 vec3 q=o+d*melhor;float s=.55+.45*max(0.,dot(N,sol))+.12*N.y;vec2 sm=q.xz-b.xz+vec2(.3,.2)*b.y;s*=N.y>.5?1.-.38*smoothstep(1.7,.9,length(sm)):1.;s*=N.y>.5?1.-.4*smoothstep(.5,.25,length(q.xz-e.xz)):1.;
 cor=vec4(mix(C*s*1.25,ceu,smoothstep(50.,140.,melhor)),1);
 vec4 z=Ida*vec4(q-o,1.);gl_FragDepth=z.z/z.w*.5+.5;}
