import com.sun.source.tree.*;import com.sun.source.util.*;import javax.tools.*;import java.nio.file.*;import java.util.*;
/** Confere sem compilar: quantidade de argumentos e membros de classes do projeto. java tools/Assinaturas.java src/main/java. Tipos de fora com nome igual (Key, Field, Path) são alarme falso. */
public class Assinaturas{
 static class C{String name,sup;Map<String,Set<Integer>> m=new HashMap<>();Set<String> f=new HashSet<>();Map<String,String> ft=new HashMap<>();boolean ext,rec;C outer;Set<Integer> ctor=new HashSet<>();}
 static Map<String,C> cs=new HashMap<>();static Set<String> dup=new HashSet<>();
 static String raw(Tree t){if(t==null)return"";String s=t.toString().replaceAll("<.*","");return s.substring(s.lastIndexOf('.')+1);}
 public static void main(String[] a)throws Exception{
  JavaCompiler c=ToolProvider.getSystemJavaCompiler();var fm=c.getStandardFileManager(null,null,null);
  List<Path> ps;try(var s=Files.walk(Path.of(a[0]))){ps=s.filter(p->p.toString().endsWith(".java")).toList();}
  JavacTask t=(JavacTask)c.getTask(null,fm,d->{},null,null,fm.getJavaFileObjectsFromPaths(ps));
  List<CompilationUnitTree> us=new ArrayList<>();t.parse().forEach(us::add);
  for(var u:us)new TreeScanner<Void,C>(){
   public Void visitClass(ClassTree k,C o){C x=new C();x.name=k.getSimpleName().toString();x.outer=o;x.sup=raw(k.getExtendsClause());x.ext=k.getExtendsClause()!=null||!k.getImplementsClause().isEmpty();x.rec=k.getKind()==Tree.Kind.RECORD;int rc=0;
    for(Tree m:k.getMembers()){if(m instanceof MethodTree q){int n=q.getParameters().size();boolean va=n>0&&q.getParameters().get(n-1).toString().contains("...");Set<Integer> z=q.getName().contentEquals("<init>")?x.ctor:x.m.computeIfAbsent(q.getName().toString(),y->new HashSet<>());if(va)for(int i=n-1;i<60;i++)z.add(i);else z.add(n);}
     if(m instanceof VariableTree v){x.f.add(v.getName().toString());x.ft.put(v.getName().toString(),raw(v.getType()));if(x.rec&&!v.getModifiers().getFlags().contains(javax.lang.model.element.Modifier.STATIC)){rc++;x.m.computeIfAbsent(v.getName().toString(),y->new HashSet<>()).add(0);}}}
    if(x.rec)x.ctor.add(rc);
    if(!x.name.isEmpty()){if(cs.put(x.name,x)!=null)dup.add(x.name);map.put(k,x);}else map.put(k,x);
    return super.visitClass(k,x);}}.scan(u,null);
  for(var u:us){String fn=u.getSourceFile().getName().replaceAll(".*/","");
   new TreeScanner<Void,Void>(){Deque<C> st=new ArrayDeque<>();Deque<Map<String,String>> sc=new ArrayDeque<>();
    long line(Tree q){return u.getLineMap().getLineNumber(Trees.instance(t).getSourcePositions().getStartPosition(u,q));}
    public Void visitClass(ClassTree k,Void v){st.push(map.get(k));sc.push(new HashMap<>());super.visitClass(k,v);st.pop();sc.pop();return null;}
    public Void visitMethod(MethodTree k,Void v){sc.push(new HashMap<>());super.visitMethod(k,v);sc.pop();return null;}
    public Void visitVariable(VariableTree k,Void v){String ty=raw(k.getType());sc.peek().put(k.getName().toString(),k.getType()==null||ty.equals("var")?"?":ty);return super.visitVariable(k,v);}
    String type(String n){for(var m:sc)if(m.containsKey(n))return m.get(n);for(C x:st)if(x.ft.containsKey(n))return x.ft.get(n);return null;}
    void chk(C x,String m,int n,Tree q){if(dup.contains(x.name))return;C y=x;boolean open=false;Set<Integer> f=new HashSet<>();while(y!=null){if(y.m.containsKey(m))f.addAll(y.m.get(m));if(y.ext&&!cs.containsKey(y.sup)){open=true;break;}y=cs.get(y.sup);}
      if(f.contains(n))return;if(f.isEmpty()&&(open||Set.of("values","valueOf","ordinal","name","equals","hashCode","toString","getClass","compareTo").contains(m)))return;if(open&&!f.isEmpty()){System.out.println("? "+fn+":"+line(q)+" "+x.name+"."+m+"/"+n+" tem "+f);return;}
      System.out.println("X "+fn+":"+line(q)+" "+x.name+"."+m+"/"+n+" tem "+f);}
    public Void visitMethodInvocation(MethodInvocationTree k,Void v){int n=k.getArguments().size();var s=k.getMethodSelect();
     if(s instanceof MemberSelectTree ms){String m=ms.getIdentifier().toString();String e=ms.getExpression().toString();
       if(ms.getExpression() instanceof IdentifierTree){String ty=type(e);if(ty!=null){if(cs.containsKey(ty))chk(cs.get(ty),m,n,k);}else if(cs.containsKey(e))chk(cs.get(e),m,n,k);}
       else if(e.startsWith("com.ohm.")){String l=e.substring(e.lastIndexOf('.')+1);if(cs.containsKey(l))chk(cs.get(l),m,n,k);}}
     else if(s instanceof IdentifierTree i){String m=i.getName().toString();Set<Integer> f=new HashSet<>();boolean open=false;for(C x:st){C y=x;while(y!=null){if(y.m.containsKey(m))f.addAll(y.m.get(m));if(y.ext&&!cs.containsKey(y.sup)||y.name.isEmpty())open=true;y=cs.get(y.sup);}}
       if(!f.contains(n)&&!(f.isEmpty()&&open)&&!m.equals("super")&&!m.equals("this")&&!Set.of("values","ordinal","name").contains(m))System.out.println((open?"? ":"X ")+fn+":"+line(k)+" "+m+"/"+n+" tem "+f);}
     return super.visitMethodInvocation(k,v);}
    public Void visitNewClass(NewClassTree k,Void v){String n=raw(k.getIdentifier());C x=cs.get(n);if(x!=null&&!dup.contains(n)&&k.getClassBody()==null){int z=k.getArguments().size();if(!(x.ctor.isEmpty()?z==0:x.ctor.contains(z)))System.out.println("X "+fn+":"+line(k)+" new "+n+"/"+z+" tem "+x.ctor);}return super.visitNewClass(k,v);}
    public Void visitMemberSelect(MemberSelectTree k,Void v){if(k.getExpression() instanceof IdentifierTree i){String ty=type(i.getName().toString());if(ty!=null&&cs.containsKey(ty)&&!dup.contains(ty)){C x=cs.get(ty);String m=k.getIdentifier().toString();if(!x.ext&&!x.f.contains(m)&&!x.m.containsKey(m)&&!Set.of("length","ordinal","name","equals","hashCode","toString","compareTo","getClass").contains(m)&&cs.get(m)==null)System.out.println("X "+fn+":"+line(k)+" campo "+ty+"."+m);}}return super.visitMemberSelect(k,v);}
   }.scan(u,null);}
  for(var u:us)contrato(u);
  System.out.println(us.size()+" lidos");}
 /** 0.10.13: classe concreta que não escreve um método exigido por uma interface do projeto (a única compilação daquela entrega parou nisso). */
 static void contrato(CompilationUnitTree u){new TreeScanner<Void,Void>(){public Void visitClass(ClassTree k,Void v){
   var abs=javax.lang.model.element.Modifier.ABSTRACT;String n=k.getSimpleName().toString();
   if((k.getKind()==Tree.Kind.CLASS||k.getKind()==Tree.Kind.RECORD)&&!k.getModifiers().getFlags().contains(abs)&&k.getExtendsClause()==null)for(Tree i:k.getImplementsClause()){
    C x=cs.get(raw(i));if(x==null||dup.contains(x.name))continue;C me=map.get(k);
    for(var e:map.entrySet())if(e.getValue()==x&&e.getKey().getKind()==Tree.Kind.INTERFACE)for(Tree m:e.getKey().getMembers())
     if(m instanceof MethodTree q&&q.getBody()==null&&!me.m.getOrDefault(q.getName().toString(),Set.of()).contains(q.getParameters().size())&&!(me.rec&&q.getParameters().isEmpty()&&me.f.contains(q.getName().toString())))
      System.out.println("X "+u.getSourceFile().getName().replaceAll(".*/","")+" "+n+" não escreve "+x.name+"."+q.getName()+"/"+q.getParameters().size());}
   return super.visitClass(k,v);}}.scan(u,null);}
 static Map<ClassTree,C> map=new IdentityHashMap<>();
}
