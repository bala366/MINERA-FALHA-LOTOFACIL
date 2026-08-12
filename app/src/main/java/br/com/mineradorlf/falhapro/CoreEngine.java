package br.com.mineradorlf.falhapro;
import java.io.*; import java.util.*; import java.util.regex.*;

public final class CoreEngine {
 public static final int FULL=(1<<25)-1;
 public interface Progress { void update(int p,String s); }
 public static class Model {
   int[] draw,fail; HashSet<Integer> winners=new HashSet<>();
   Model(List<int[]> h){draw=new int[h.size()];fail=new int[h.size()];
    for(int i=0;i<h.size();i++){draw[i]=mask(h.get(i));fail[i]=FULL^draw[i];winners.add(draw[i]);}}
   int last(){return draw[draw.length-1];} int mirror(){return fail[fail.length-1];}
 }
 public static class Result { public int game, failure, repeats; public double score; public String report;
   Result(int g,int f,int r,double s,String x){game=g;failure=f;repeats=r;score=s;report=x;} }
 static int mask(int[] a){int m=0;for(int n:a)if(n>=1&&n<=25)m|=1<<(n-1);return m;}
 static int[] nums(int m){int[]a=new int[Integer.bitCount(m)];int k=0;for(int n=1;n<=25;n++)if((m&(1<<(n-1)))!=0)a[k++]=n;return a;}
 public static String fmt(int m){StringBuilder s=new StringBuilder();for(int n:nums(m)){if(s.length()>0)s.append(" ");s.append(String.format(Locale.US,"%02d",n));}return s.toString();}
 static int ov(int a,int b){return Integer.bitCount(a&b);}
 public static List<int[]> parse(InputStream in)throws IOException{
   ArrayList<int[]>o=new ArrayList<>();BufferedReader br=new BufferedReader(new InputStreamReader(in,"UTF-8"));String line;
   while((line=br.readLine())!=null){Matcher mt=Pattern.compile("\\d+").matcher(line);ArrayList<Integer>v=new ArrayList<>();
    while(mt.find())try{v.add(Integer.parseInt(mt.group()));}catch(Exception e){}
    for(int st=Math.max(0,v.size()-15);st>=0;st--){if(st+15>v.size())continue;TreeSet<Integer>s=new TreeSet<>();boolean ok=true;
     for(int j=0;j<15;j++){int n=v.get(st+j);if(n<1||n>25||!s.add(n)){ok=false;break;}}
     if(ok){int[]a=new int[15];int k=0;for(int n:s)a[k++]=n;o.add(a);break;}}
   } if(o.size()<10)throw new IOException("TXT com poucos concursos.");return o;
 }
 static void rec(int[]v,int k,int at,int ch,int m,List<Integer>o){if(ch==k){o.add(m);return;}for(int i=at;i<=v.length-(k-ch);i++)rec(v,k,i+1,ch+1,m|(1<<(v[i]-1)),o);}
 static List<Integer> combos(int source,int k){ArrayList<Integer>o=new ArrayList<>();rec(nums(source),k,0,0,0,o);return o;}

 // padrões estruturais
 static final int PRIME=mask(new int[]{2,3,5,7,11,13,17,19,23});
 static final int FIB=mask(new int[]{1,2,3,5,8,13,21});
 static final int MIOLO=mask(new int[]{7,8,9,12,13,14,17,18,19});
 static final int CRUZ=mask(new int[]{3,8,11,12,13,14,15,18,23});
 static final int BORDA=FULL^MIOLO;
 static int sum(int g){int s=0;for(int n:nums(g))s+=n;return s;}
 static int even(int g){int c=0;for(int n:nums(g))if(n%2==0)c++;return c;}
 static int rowCount(int g,int r){int c=0;for(int n=1+r*5;n<=5+r*5;n++)if((g&(1<<(n-1)))!=0)c++;return c;}
 static int colCount(int g,int c0){int c=0;for(int n=c0+1;n<=25;n+=5)if((g&(1<<(n-1)))!=0)c++;return c;}
 static boolean pattern(int g){
   int s=sum(g),e=even(g),pr=ov(g,PRIME),fi=ov(g,FIB),mi=ov(g,MIOLO),cr=ov(g,CRUZ),bo=ov(g,BORDA);
   if(s<160||s>220||e<6||e>9||pr<4||pr>7||fi<3||fi>5||mi<4||mi>6||cr<4||cr>6||bo<8||bo>11)return false;
   for(int r=0;r<5;r++)if(rowCount(g,r)<2||rowCount(g,r)>4)return false;
   for(int c=0;c<5;c++)if(colCount(g,c)<1||colCount(g,c)>4)return false;
   return true;
 }
 static int patternScore(int g){
   int sc=0,s=sum(g); sc+=Math.max(0,30-Math.abs(192-s));
   int[]vals={even(g),ov(g,PRIME),ov(g,FIB),ov(g,MIOLO),ov(g,BORDA),ov(g,CRUZ)};
   int[]tar={7,5,4,5,10,5}; for(int i=0;i<vals.length;i++)sc+=Math.max(0,12-Math.abs(vals[i]-tar[i])*4);
   return sc;
 }

 // falha inteira domina; parcial só desempata
 static double failStrength(Model m,int c,int endExclusive){
   int k=Integer.bitCount(c),full=0,partial=0,consecutive=0,apa=0,prevFull=0;
   for(int i=0;i<endExclusive;i++){
     int x=ov(c,m.fail[i]); boolean f=x==k;
     if(f){full++; if(prevFull==1)consecutive++;}
     partial+=x;
     if(i>=2 && ov(c,m.fail[i-2])==k && ov(c,m.draw[i-1])==k && f)apa++;
     prevFull=f?1:0;
   }
   return full*1000.0 + apa*1600.0 + consecutive*450.0 + partial*2.0;
 }
 static double recentStrength(Model m,int c){
   int n=m.draw.length;double s=0;
   int[]w={50,20,10,6,3};double[]mult={1,2,4,7,11};
   for(int z=0;z<w.length;z++){int st=Math.max(0,n-w[z]);int k=Integer.bitCount(c),full=0;
    for(int i=st;i<n;i++)if(ov(c,m.fail[i])==k)full++;
    s+=full*mult[z]*300.0;}
   return s;
 }
 static double acendeApaga(Model m,int c){
   int k=Integer.bitCount(c),n=m.draw.length,hit=0;
   for(int i=2;i<n;i++)if(ov(c,m.fail[i-2])==k&&ov(c,m.draw[i-1])==k&&ov(c,m.fail[i])==k)hit++;
   // bônus se agora está aceso após vir do espelho
   if(n>=2 && ov(c,m.fail[n-2])==k && ov(c,m.draw[n-1])==k)hit+=3;
   return hit*1800.0;
 }
 static double force(Model m,int c){return failStrength(m,c,m.draw.length)+recentStrength(m,c)+acendeApaga(m,c);}

 static int tendency(Model m){
   int[]h=new int[16],r20=new int[16],r6=new int[16];int n=m.draw.length;
   for(int i=1;i<n;i++){int r=ov(m.draw[i],m.draw[i-1]);h[r]++;if(i>=n-20)r20[r]++;if(i>=n-6)r6[r]++;}
   int best=9;double bs=-1;for(int r=8;r<=10;r++){double s=h[r]+r20[r]*5+r6[r]*15;if(s>bs){bs=s;best=r;}}return best;
 }

 // tenta construir bloco por composição: k inteiro e fusões 5+1,4+2,3+3 etc.
 static List<Integer> top(Model m,int source,int k,int limit){
   List<Integer>a=combos(source,k);a.sort((x,y)->Double.compare(force(m,y),force(m,x)));return new ArrayList<>(a.subList(0,Math.min(limit,a.size())));
 }
 static int bestFailureBlock(Model m,int source,int k){
   List<Integer>direct=top(m,source,k,120);int best=direct.get(0);double bs=force(m,best);
   for(int a=2;a<=k-2;a++){int b=k-a;List<Integer>A=top(m,source,a,35),B=top(m,source,b,35);
    for(int x:A)for(int y:B)if((x&y)==0){int z=x|y;if(Integer.bitCount(z)!=k)continue;
      double s=force(m,z)+.20*(force(m,x)+force(m,y));if(s>bs){bs=s;best=z;}}}
   return best;
 }
 static int bestEntryBlock(Model m,int source,int k){
   // Para entrada, mede presença histórica e retorno após falha.
   double bs=-1;int best=0;
   for(int c:combos(source,k)){int full=0,ret=0,partial=0;
    for(int i=0;i<m.draw.length;i++){int x=ov(c,m.draw[i]);partial+=x;if(x==k)full++;
      if(i>=1&&ov(c,m.fail[i-1])==k&&x==k)ret++;}
    double s=full*1000.0+ret*1400.0+partial*2.0;
    if(s>bs){bs=s;best=c;}}
   return best;
 }

 public static Result runCut(Model m,Progress p){
   int rep=tendency(m),outK=15-rep,inK=outK;
   if(p!=null)p.update(10,"Tendência: "+rep+" repetidas. Medindo falha do resultado...");
   int out=bestFailureBlock(m,m.last(),outK);
   if(p!=null)p.update(45,"Medindo força de retorno no espelho...");
   int in=bestEntryBlock(m,m.mirror(),inK);
   int game=(m.last()&~out)|in;
   // se não passa padrão ou já fez 15, varre candidatos fortes e só aceita 8/9/10 + padrão
   if(!pattern(game)||m.winners.contains(game)||ov(game,m.last())<8||ov(game,m.last())>10){
     List<Integer>outs=top(m,m.last(),outK,160),ins=combos(m.mirror(),inK);
     ins.sort((a,b)->Double.compare(entryScore(m,b),entryScore(m,a)));
     double bs=-1;int bg=0,bo=0,bi=0;int oi=0;
     for(int o:outs){for(int j=0;j<Math.min(160,ins.size());j++){int ii=ins.get(j),g=(m.last()&~o)|ii;
       int rr=ov(g,m.last());if(rr<8||rr>10||!pattern(g)||m.winners.contains(g))continue;
       double s=force(m,o)+entryScore(m,ii)+patternScore(g)*100;if(s>bs){bs=s;bg=g;bo=o;bi=ii;}}
       oi++;if(p!=null)p.update(45+oi*50/Math.max(1,outs.size()),"Cruzando blocos e padrões");
     }
     if(bg==0)throw new IllegalStateException("Nenhum candidato passou todos os filtros.");game=bg;out=bo;in=bi;
   }
   int failure=FULL^game;
   String report="MINERADOR LOTOFÁCIL — FALHA PRO\n\n"+
    "TENDÊNCIA MEDIDA: "+rep+" repetidas\n"+
    "TROCA NECESSÁRIA: "+outK+" por "+inK+"\n\n"+
    "BLOCO DO RESULTADO PROJETADO PARA FALHAR:\n"+fmt(out)+"\n"+
    "Força do bloco: "+String.format(Locale.US,"%.2f",force(m,out))+"\n\n"+
    "BLOCO DO ESPELHO PROJETADO PARA ENTRAR:\n"+fmt(in)+"\n"+
    "Força de retorno: "+String.format(Locale.US,"%.2f",entryScore(m,in))+"\n\n"+
    "10 FALHAS PROJETADAS:\n"+fmt(failure)+"\n\n"+
    "JOGO FINAL DE 15:\n"+fmt(game)+"\n"+
    "Repetidas do último resultado: "+ov(game,m.last())+"\n"+
    "Soma: "+sum(game)+" | Pares: "+even(game)+" | Primos: "+ov(game,PRIME)+" | Fibonacci: "+ov(game,FIB)+"\n"+
    "Miolo: "+ov(game,MIOLO)+" | Borda: "+ov(game,BORDA)+" | Cruz: "+ov(game,CRUZ)+"\n"+
    "Filtro final: padrão estrutural + 8/9/10 repetidas + nunca ter feito 15 pontos.";
   return new Result(game,failure,rep,force(m,out)+entryScore(m,in),report);
 }
 static double entryScore(Model m,int c){int k=Integer.bitCount(c),full=0,ret=0,partial=0;
   for(int i=0;i<m.draw.length;i++){int x=ov(c,m.draw[i]);partial+=x;if(x==k)full++;if(i>=1&&ov(c,m.fail[i-1])==k&&x==k)ret++;}
   return full*1000.0+ret*1400.0+partial*2.0;
 }

 // ==========================================================
 // MÓDULO 1 — FALHA INTEIRA
 // A combinação completa manda. Pedaços menores apenas confirmam/desempatam.
 // ==========================================================
 static double wholeConfirmation(Model m,int combo){
   int k=Integer.bitCount(combo);
   double confirm=0;
   // confirmação por pedaços fortes, mas com peso baixo para não substituir a força inteira
   for(int part=Math.max(2,k-3);part<k;part++){
     double best=0;
     for(int c:combos(combo,part)) best=Math.max(best,force(m,c));
     confirm+=best*0.025;
   }
   return confirm;
 }

 static int bestWholeFailureBlock(Model m,int source,int k,Progress p,int pctStart,int pctEnd,String label){
   double best=-1e100;int bm=0;
   List<Integer> all=combos(source,k);
   int total=all.size(),i=0,lastPct=-1;
   for(int c:all){
     double sc=force(m,c)+wholeConfirmation(m,c);
     if(sc>best){best=sc;bm=c;}
     i++;
     int pct=pctStart+(int)((long)i*(pctEnd-pctStart)/Math.max(1,total));
     if(p!=null && (pct!=lastPct || i==1 || i==total || i%50==0)){
       p.update(pct,label+" — combinação "+i+"/"+total);
       lastPct=pct;
     }
   }
   return bm;
 }

 static int bestWholeEntryBlock(Model m,int source,int k,Progress p,int pctStart,int pctEnd,String label){
   double best=-1e100;int bm=0;
   List<Integer> all=combos(source,k);
   int total=all.size(),i=0,lastPct=-1;
   for(int c:all){
     double sc=entryScore(m,c)+entryPieceConfirmation(m,c);
     if(sc>best){best=sc;bm=c;}
     i++;
     int pct=pctStart+(int)((long)i*(pctEnd-pctStart)/Math.max(1,total));
     if(p!=null && (pct!=lastPct || i==1 || i==total || i%20==0)){
       p.update(pct,label+" — combinação "+i+"/"+total);
       lastPct=pct;
     }
   }
   return bm;
 }

 // overloads internos para rotinas que não precisam mostrar progresso
 static int bestWholeFailureBlock(Model m,int source,int k){
   return bestWholeFailureBlock(m,source,k,null,0,0,"");
 }
 static int bestWholeEntryBlock(Model m,int source,int k){
   return bestWholeEntryBlock(m,source,k,null,0,0,"");
 }

 static double entryPieceConfirmation(Model m,int combo){
   int k=Integer.bitCount(combo);double confirm=0;
   for(int part=Math.max(2,k-3);part<k;part++){
     double best=0;
     for(int c:combos(combo,part)) best=Math.max(best,entryScore(m,c));
     confirm+=best*0.025;
   }
   return confirm;
 }

 static Result finalizeCandidate(Model m,int rep,int outK,int out,int in,boolean cut,Progress p){
   int game=(m.last()&~out)|in;
   if(!pattern(game)||m.winners.contains(game)||ov(game,m.last())<8||ov(game,m.last())>10){
     List<Integer> outs=combos(m.last(),outK);
     List<Integer> ins=combos(m.mirror(),outK);

     if(cut){
       outs.sort((a,b)->Double.compare(cutBlockScore(m,b,outK),cutBlockScore(m,a,outK)));
       ins.sort((a,b)->Double.compare(cutEntryScore(m,b,outK),cutEntryScore(m,a,outK)));
     }else{
       outs.sort((a,b)->Double.compare(force(m,b)+wholeConfirmation(m,b),force(m,a)+wholeConfirmation(m,a)));
       ins.sort((a,b)->Double.compare(entryScore(m,b)+entryPieceConfirmation(m,b),entryScore(m,a)+entryPieceConfirmation(m,a)));
     }

     double bs=-1e100;int bg=0,bo=0,bi=0;
     int limO=Math.min(180,outs.size()),limI=Math.min(180,ins.size());
     for(int oi=0;oi<limO;oi++){
       int o=outs.get(oi);
       for(int ii=0;ii<limI;ii++){
         int en=ins.get(ii),g=(m.last()&~o)|en;
         int rr=ov(g,m.last());
         if(rr<8||rr>10||!pattern(g)||m.winners.contains(g))continue;
         double outScore=cut?cutBlockScore(m,o,outK):force(m,o)+wholeConfirmation(m,o);
         double inScore=cut?cutEntryScore(m,en,outK):entryScore(m,en)+entryPieceConfirmation(m,en);
         double sc=outScore+inScore+patternScore(g)*100.0;
         if(sc>bs){bs=sc;bg=g;bo=o;bi=en;}
       }
       if(p!=null)p.update(62+oi*36/Math.max(1,limO),cut?"Validando falha cortada":"Validando falha inteira");
     }
     if(bg==0)throw new IllegalStateException("Nenhum candidato passou todos os filtros.");
     game=bg;out=bo;in=bi;
   }

   int failure=FULL^game;
   String titulo=cut?"MÓDULO 2 — FALHA CORTADA / PICADA":"MÓDULO 1 — FALHA INTEIRA";
   String metodo=cut?
     "Bloco construído por recortes fortes e depois validado como combinação inteira.":
     "Combinação inteira manda; subcombinações menores apenas confirmam/desempatam.";

   String report=titulo+"\n\n"+
    "TENDÊNCIA MEDIDA: "+rep+" repetidas\n"+
    "TROCA NECESSÁRIA: "+outK+" por "+outK+"\n"+
    "MÉTODO: "+metodo+"\n\n"+
    "BLOCO DO RESULTADO PROJETADO PARA FALHAR:\n"+fmt(out)+"\n"+
    "Força inteira: "+String.format(Locale.US,"%.2f",force(m,out))+"\n"+
    "Confirmação por pedaços: "+String.format(Locale.US,"%.2f",wholeConfirmation(m,out))+"\n\n"+
    "BLOCO DO ESPELHO PROJETADO PARA ENTRAR:\n"+fmt(in)+"\n"+
    "Força de retorno inteira: "+String.format(Locale.US,"%.2f",entryScore(m,in))+"\n"+
    "Confirmação por pedaços: "+String.format(Locale.US,"%.2f",entryPieceConfirmation(m,in))+"\n\n"+
    "10 FALHAS PROJETADAS:\n"+fmt(failure)+"\n\n"+
    "JOGO FINAL DE 15:\n"+fmt(game)+"\n"+
    "Repetidas do último resultado: "+ov(game,m.last())+"\n"+
    "Soma: "+sum(game)+" | Pares: "+even(game)+" | Primos: "+ov(game,PRIME)+" | Fibonacci: "+ov(game,FIB)+"\n"+
    "Miolo: "+ov(game,MIOLO)+" | Borda: "+ov(game,BORDA)+" | Cruz: "+ov(game,CRUZ)+"\n"+
    "Filtro final: padrões + 8/9/10 repetidas + nunca ter feito 15 pontos.";

   double score=(cut?cutBlockScore(m,out,outK):force(m,out)+wholeConfirmation(m,out))+
                (cut?cutEntryScore(m,in,outK):entryScore(m,in)+entryPieceConfirmation(m,in));
   return new Result(game,failure,rep,score,report);
 }

 public static Result runWhole(Model m,Progress p){
   int rep=tendency(m),k=15-rep;
   if(p!=null)p.update(5,"Módulo 1: tendência "+rep+" repetidas. Preparando banco C("+k+") do resultado...");
   int out=bestWholeFailureBlock(m,m.last(),k,p,6,45,"Resultado: medindo força de falha inteira");
   if(p!=null)p.update(46,"Resultado concluído. Preparando banco C("+k+") do espelho...");
   int in=bestWholeEntryBlock(m,m.mirror(),k,p,47,60,"Espelho: medindo força para entrar");
   if(p!=null)p.update(61,"Blocos escolhidos. Validando padrões e cruzando alternativas...");
   Result r=finalizeCandidate(m,rep,k,out,in,false,p); if(p!=null)p.update(100,"Módulo 1 concluído"); return r;
 }

 // ==========================================================
 // MÓDULO 2 — FALHA CORTADA / PICADA
 // Monta o bloco por partes fortes e depois exige validação do conjunto inteiro.
 // ==========================================================
 static int[][] partitionsFor(int k){
   if(k==5)return new int[][]{{4,1},{3,2},{3,1,1},{2,2,1}};
   if(k==6)return new int[][]{{5,1},{4,2},{3,3},{4,1,1},{3,2,1},{2,2,2}};
   if(k==7)return new int[][]{{6,1},{5,2},{4,3},{5,1,1},{4,2,1},{3,3,1},{3,2,2},{2,2,2,1}};
   return new int[][]{{k}};
 }

 static void buildCutCandidates(Model m,int source,int[]parts,int pos,int used,int current,double pieceScore,List<int[]>out,boolean entry){
   if(pos==parts.length){
     if(Integer.bitCount(current)==Arrays.stream(parts).sum()){
       double whole=entry?entryScore(m,current):force(m,current);
       double total=whole + pieceScore*0.22; // conjunto inteiro continua mandando
       out.add(new int[]{current,(int)Math.min(Integer.MAX_VALUE,Math.round(total))});
     }
     return;
   }
   int part=parts[pos];
   List<Integer> tops;
   if(entry){
     tops=combos(source&~used,part);
     tops.sort((a,b)->Double.compare(entryScore(m,b),entryScore(m,a)));
   }else{
     tops=top(m,source&~used,part,45);
   }
   int lim=Math.min(45,tops.size());
   for(int i=0;i<lim;i++){
     int c=tops.get(i);
     if((c&used)!=0)continue;
     double ps=entry?entryScore(m,c):force(m,c);
     buildCutCandidates(m,source,parts,pos+1,used|c,current|c,pieceScore+ps,out,entry);
   }
 }

 static double cutBlockScore(Model m,int combo,int k){
   double best=force(m,combo); // falha inteira obrigatória
   for(int[]parts:partitionsFor(k)){
     double pieces=0;int remaining=combo;boolean ok=true;
     for(int part:parts){
       double bp=-1;int bc=0;
       for(int c:combos(remaining,part)){
         double s=force(m,c);
         if(s>bp){bp=s;bc=c;}
       }
       if(bc==0){ok=false;break;}
       pieces+=bp;remaining&=~bc;
     }
     if(ok)best=Math.max(best,force(m,combo)+pieces*.22);
   }
   return best;
 }

 static double cutEntryScore(Model m,int combo,int k){
   double best=entryScore(m,combo);
   for(int[]parts:partitionsFor(k)){
     double pieces=0;int remaining=combo;boolean ok=true;
     for(int part:parts){
       double bp=-1;int bc=0;
       for(int c:combos(remaining,part)){
         double s=entryScore(m,c);
         if(s>bp){bp=s;bc=c;}
       }
       if(bc==0){ok=false;break;}
       pieces+=bp;remaining&=~bc;
     }
     if(ok)best=Math.max(best,entryScore(m,combo)+pieces*.22);
   }
   return best;
 }

 static int bestCutBlock(Model m,int source,int k,boolean entry){
   double best=-1e100;int bm=0;
   for(int[]parts:partitionsFor(k)){
     ArrayList<int[]> built=new ArrayList<>();
     buildCutCandidates(m,source,parts,0,0,0,0,built,entry);
     for(int[]row:built){
       int combo=row[0];
       if(Integer.bitCount(combo)!=k)continue;
       double whole=entry?entryScore(m,combo):force(m,combo);
       double score=entry?cutEntryScore(m,combo,k):cutBlockScore(m,combo,k);
       // precisa provar força como bloco inteiro, não basta peças boas
       if(whole<=0)continue;
       if(score>best){best=score;bm=combo;}
     }
   }
   if(bm==0){
     bm=entry?bestWholeEntryBlock(m,source,k):bestWholeFailureBlock(m,source,k);
   }
   return bm;
 }

 public static Result runCutMode(Model m,Progress p){
   int rep=tendency(m),k=15-rep;
   if(p!=null)p.update(8,"Módulo 2: tendência "+rep+" repetidas. Montando recortes fortes do resultado...");
   int out=bestCutBlock(m,m.last(),k,false);
   if(p!=null)p.update(45,"Módulo 2: resultado recortado. Montando recortes fortes do espelho...");
   int in=bestCutBlock(m,m.mirror(),k,true);
   Result r=finalizeCandidate(m,rep,k,out,in,true,p); if(p!=null)p.update(100,"Módulo 2 concluído"); return r;
 }

}