# chamadas Classe.membro( com numero de argumentos, contra o que a classe do projeto declara
import re,glob,collections
import os
R=os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','src','main','java','')
def strip(s):
    s=re.sub(r'"""[\s\S]*?"""','""',s)
    return re.sub(r'"(?:\\.|[^"\\\n])*"|\'(?:\\.|[^\'\\\n])+\'|/\*[\s\S]*?\*/|//[^\n]*',lambda m:'""' if m[0][0]=='"' else "' '" if m[0][0]=="'" else ' ',s)
src={f:strip(open(f,encoding='utf8').read()) for f in glob.glob(R+'**/*.java',recursive=True)}
def args(s,i):
    d=0;n=0;a=0;any_=False
    for j in range(i,len(s)):
        c=s[j]
        if c in '([{':d+=1
        elif c in ')]}':
            d-=1
            if d==0:return (n+1 if any_ else 0)
        elif c==','and d==1:
            n+=1
        if d>=1 and j>i and not c.isspace():any_=True
def gen(t): 
    p=None
    while p!=t:p=t;t=re.sub(r'<[^<>()]*>','',t)
    return t
decl={};ext={}
for f,s in src.items():
    c=f.split('/')[-1][:-5]
    g=gen(s)
    m=collections.defaultdict(set)
    for x in re.finditer(r'\b([\w.\[\]]+)\s+(\w+)\s*\(([^()]*(?:\([^()]*\)[^()]*)*)\)\s*(?:throws [\w., ]+)?\s*[{;]',g):
        if x[1] in('return','new','else','throw','case'):continue
        a=x[3].strip();n=0 if not a else a.count(',')+1
        m[x[2]].add(-1 if '...' in a else n)
    decl[c]=(m,g); ext[c]=bool(re.search(r'\bclass '+c+r'\b[^{]*extends',g)) or bool(re.search(r'\b(enum|record) '+c+r'\b',g))
for f,s in src.items():
    for x in re.finditer(r'(?<![\w)\]])((?:\w+\.)*)([A-Z]\w*)\.([a-z]\w*)\s*(\()?',s):
        c,mm,call=x[2],x[3],x[4]
        if c not in decl or mm in('class','this','super','length'):continue
        if x[1] and not x[1].startswith('com.ohm.'):continue
        if re.search(r'import (?!static|com\.ohm)[\w.]+\.'+c+';',s):continue
        m,g=decl[c]
        w=os.path.relpath(f,R)+':'+str(s[:x.start()].count('\n')+1)
        if call:
            if mm not in m:
                if not ext[c]:print('SEM',w,c+'.'+mm)
            else:
                n=args(s,x.end()-1)
                if -1 not in m[mm] and n not in m[mm] and '<' not in s[x.end():x.end()+80]:print('ARGS',w,c+'.'+mm,n,m[mm])
        elif not re.search(r'\b'+mm+r'\b',g):print('CAMPO',w,c+'.'+mm)
        # privado visto de fora
        if f.split('/')[-1][:-5]!=c:
            if call: vis=re.findall(r'([\w \t@]*)\b[\w.\[\]]+\s+'+mm+r'\s*\(',g); 
            else: vis=[]
            v=[q for q in vis if re.search(r'\b(static)\b',q)]
            if v and all('private' in q for q in v):print('PRIV',w,c+'.'+mm)
            pk=f.split('/')[-2]
            of=[k for k in src if k.endswith('/'+c+'.java')][0].split('/')[-2]
            if v and pk!=of and not any('public' in q for q in v):print('PACOTE',w,c+'.'+mm)
# 0.10.38: importação de uma classe do projeto que não existe naquele pacote
ONDE={p.split('java/',1)[-1][:-5].replace('/','.') for p in src}
for p in src:
    for imp in re.findall(r'^import (com\.ohm\.[\w.]+);',src[p],flags=re.M):
        if imp not in ONDE and imp.rsplit('.',1)[0] not in ONDE:print('IMPORTA',p.split('/')[-1],imp)
# 0.10.36: método privado com o nome de um herdado que a classe de baixo não pode estreitar
C={}
for p in src:
    s=re.sub(r'/\*.*?\*/','',re.sub(r'//[^\n]*','',src[p]),flags=re.S)
    m=re.search(r'class (\w+)(?:<[^{]*?>)?(?:\s+extends\s+([\w.]+))?',s)
    if not m: continue
    d=0;L=[]
    ms={}
    for x in re.finditer(r'^    ((?:(?:public|protected|private|static|final|abstract|synchronized)\s+|@Override\s+)*)(?:<[^>]+>\s+)?([\w.<>\[\], ?]+?)\s+(\w+)\(([^)]*)\)\s*(?:throws [\w., ]+)?[{;]',s,re.M):
        a=x[4].strip(); n=0 if not a else len(re.sub(r'<[^<>]*>','',re.sub(r'<[^<>]*>','',a)).split(','))
        ms.setdefault((x[3],n),[]).append((x[1],a,p))
    C[m[1]]=((m[2] or '').split('.')[-1],ms)
T=lambda a:[w.strip().rsplit(' ',1)[0].replace('final ','').split('.')[-1] for w in a.split(',')] if a else []
for c,(b,ms) in C.items():
    while b in C:
        for k,v in C[b][1].items():
            for q,a,_ in v:
                if 'private' in q: continue
                for q2,a2,p in ms.get(k,[]):
                    if T(a)==T(a2) and 'private' in q2: print('TAPA',os.path.relpath(p,R),c+'.'+k[0],'esconde',b)
        b=C[b][0]

# 0.10.54: classe do projeto usada sem importação (outro pacote), e variável com o nome de um parâmetro do mesmo método
PAC={}
for p in src: PAC.setdefault(p.split('/')[-1][:-5],set()).add(p.split('/')[-2])
for p in src:
    s=src[p];eu=p.split('/')[-1][:-5];pk=p.split('/')[-2]
    sabe=set(re.findall(r'^import (?:static )?[\w.]*?(\w+);',s,re.M))|set(re.findall(r'\b(?:class|interface|enum|record) (\w+)',s))
    todos={i.split('.')[-1] for i in re.findall(r'^import (com\.ohm[\w.]*)\.\*;',s,re.M)}
    for x in re.finditer(r'(?<![\w.])([A-Z]\w*)\s*\.\s*\w',re.sub(r'^import[^\n]*','',s,flags=re.M)):
        c=x[1]
        if c in PAC and c!=eu and c not in sabe and pk not in PAC[c] and not PAC[c]&todos:
            sabe.add(c);print('FORA',os.path.relpath(p,R),c)
    for x in re.finditer(r'\b\w[\w.<>\[\]?, ]*\s+(\w+)\(([^()]*)\)\s*(?:throws [\w., ]+)?\{',s):
        if x[1] in('if','for','while','switch','catch','synchronized'):continue
        nomes=set(re.findall(r'(\w+)\s*(?:,|$)',x[2].strip()));d=1;j=x.end()
        while d and j<len(s): d+=(s[j]=='{')-(s[j]=='}');j+=1
        for y in re.finditer(r'(?<=[;{}(])\s*(?:final )?(?!return\b|new\b|throw\b|else\b|yield\b|case\b)[A-Za-z][\w.]*(?:<[^;=()]*>)?(?:\[\])* (\w+)\s*(?:=(?!=)|;|:)',s[x.end():j]):
            if y[1] in nomes:print('REPETE',os.path.relpath(p,R)+':'+str(s[:x.end()+y.start()].count('\n')+2),y[1])
