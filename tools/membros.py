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
