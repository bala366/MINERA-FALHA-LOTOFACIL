package br.com.mineradorlf.falhapro;
import android.app.*;import android.os.*;import android.content.*;import android.graphics.*;import android.graphics.pdf.PdfDocument;import android.net.Uri;import android.provider.MediaStore;import android.view.*;import android.widget.*;
import java.io.*;import java.util.*;import java.util.concurrent.*;

public class MainActivity extends Activity {
 final ExecutorService ex=Executors.newSingleThreadExecutor();
 CoreEngine.Model model; TextView status,out,clock; Button mod1,mod2; ProgressBar bar;
 int currentPct=0; String currentMsg=""; long startedAt=0; boolean running=false;
 Handler handler=new Handler(Looper.getMainLooper());
 int purple=Color.rgb(166,91,194),dark=Color.rgb(106,27,154);
 int dp(int x){return(int)(x*getResources().getDisplayMetrics().density+.5f);}
 TextView t(String s,int z,boolean b){TextView v=new TextView(this);v.setText(s);v.setTextSize(z);v.setTextColor(Color.rgb(35,35,35));v.setPadding(dp(10),dp(8),dp(10),dp(8));if(b)v.setTypeface(Typeface.DEFAULT_BOLD);return v;}
 Button b(String s){Button v=new Button(this);v.setText(s);v.setAllCaps(false);v.setTextColor(Color.WHITE);v.setTextSize(15);v.setBackgroundColor(purple);return v;}

 @Override public void onCreate(Bundle x){
  super.onCreate(x);getWindow().setStatusBarColor(dark);
  ScrollView sv=new ScrollView(this);LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(14),dp(12),dp(14),dp(40));sv.addView(root);

  TextView h=t("☘  MINERADOR LOTOFÁCIL — FALHA PRO",24,true);h.setTextColor(Color.WHITE);h.setBackgroundColor(purple);h.setPadding(dp(18),dp(22),dp(18),dp(22));root.addView(h);
  root.addView(t("DOIS MÓDULOS PROFISSIONAIS DE FALHA\nMódulo 1 = bloco inteiro. Módulo 2 = falha cortada/picada por recortes fortes.",15,false));

  Button load=b("CARREGAR TXT COM TODOS OS RESULTADOS");root.addView(load,new LinearLayout.LayoutParams(-1,dp(62)));load.setOnClickListener(v->pick());
  status=t("Aguardando TXT.",14,true);root.addView(status);
  bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(100);bar.setProgress(0);root.addView(bar,new LinearLayout.LayoutParams(-1,dp(18)));
  clock=t("Progresso: 0% | Tempo: 00:00 | Estimativa: --:--",13,true);root.addView(clock);

  mod1=b("MÓDULO 1 — FALHA INTEIRA");mod1.setEnabled(false);root.addView(mod1,new LinearLayout.LayoutParams(-1,dp(66)));
  root.addView(t("A combinação completa de 5, 6 ou 7 manda. Pedaços menores só confirmam e desempatem.",13,false));

  mod2=b("MÓDULO 2 — FALHA CORTADA / PICADA");mod2.setEnabled(false);root.addView(mod2,new LinearLayout.LayoutParams(-1,dp(66)));
  root.addView(t("Monta o bloco por recortes fortes (ex.: 4+2, 3+3, 5+1) e depois valida obrigatoriamente a força da combinação inteira.",13,false));

  out=t("",14,false);out.setTextIsSelectable(true);root.addView(out);

  mod1.setOnClickListener(v->execute(false));
  mod2.setOnClickListener(v->execute(true));
  setContentView(sv);
 }

 void pick(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("text/*");startActivityForResult(i,10);}
 @Override protected void onActivityResult(int r,int c,Intent d){
  super.onActivityResult(r,c,d);if(r!=10||c!=RESULT_OK||d==null)return;
  try(InputStream in=getContentResolver().openInputStream(d.getData())){
   List<int[]>h=CoreEngine.parse(in);model=new CoreEngine.Model(h);
   status.setText("TXT carregado: "+h.size()+" concursos. Dois módulos prontos.");
   mod1.setEnabled(true);mod2.setEnabled(true);
  }catch(Exception e){status.setText("Erro: "+e.getMessage());}
 }

 void execute(boolean cut){
  if(model==null)return;
  mod1.setEnabled(false);mod2.setEnabled(false);out.setText("");
  startedAt=SystemClock.elapsedRealtime(); currentPct=0; currentMsg=cut?"Iniciando Módulo 2...":"Iniciando Módulo 1...";
  running=true; bar.setProgress(0); startHeartbeat();

  ex.submit(()->{try{
   CoreEngine.Progress prog=(p,s)->runOnUiThread(()->updateProgress(p,s));
   CoreEngine.Result r=cut?CoreEngine.runCutMode(model,prog):CoreEngine.runWhole(model,prog);
   runOnUiThread(()->{
    updateProgress(100,"Análise concluída");
    running=false;
    out.setText(r.report);
    LinearLayout parent=(LinearLayout)out.getParent();
    Button pdf=b("GERAR PDF — ANÁLISE + JOGO");
    parent.addView(pdf,new LinearLayout.LayoutParams(-1,dp(62)));
    pdf.setOnClickListener(v->pdf(r.report));
    mod1.setEnabled(true);mod2.setEnabled(true);
   });
  }catch(Exception e){runOnUiThread(()->{
    running=false;status.setText("Erro: "+e.getMessage());
    clock.setText("Execução interrompida em "+currentPct+"% | Tempo: "+fmtTime(SystemClock.elapsedRealtime()-startedAt));
    mod1.setEnabled(true);mod2.setEnabled(true);
  });}});
 }

 void updateProgress(int p,String s){
   currentPct=Math.max(0,Math.min(100,p)); currentMsg=s;
   bar.setProgress(currentPct);
   status.setText(s+" — "+currentPct+"%");
   updateClock();
 }

 void startHeartbeat(){
   handler.post(new Runnable(){public void run(){
    if(!running)return;
    updateClock();
    handler.postDelayed(this,1000);
   }});
 }

 void updateClock(){
   long elapsed=startedAt==0?0:SystemClock.elapsedRealtime()-startedAt;
   String eta="--:--";
   if(currentPct>0 && currentPct<100){
    long total=(long)(elapsed*(100.0/currentPct));
    long remain=Math.max(0,total-elapsed);
    eta=fmtTime(remain);
   }else if(currentPct>=100) eta="00:00";
   clock.setText("Progresso: "+currentPct+"% | Tempo: "+fmtTime(elapsed)+" | Estimativa restante: "+eta);
 }

 String fmtTime(long ms){
   long sec=Math.max(0,ms/1000),min=sec/60;sec%=60;
   return String.format(Locale.US,"%02d:%02d",min,sec);
 }
 void pdf(String text){
  try{
   PdfDocument doc=new PdfDocument();ArrayList<String>ls=wrap(text,80);int at=0,pn=1;
   while(at<ls.size()){
    PdfDocument.Page pg=doc.startPage(new PdfDocument.PageInfo.Builder(595,842,pn++).create());Canvas c=pg.getCanvas();Paint p=new Paint(1);
    p.setColor(purple);c.drawRect(0,0,595,82,p);p.setColor(Color.WHITE);p.setTextSize(18);p.setTypeface(Typeface.DEFAULT_BOLD);c.drawText("MINERADOR LOTOFÁCIL — FALHA PRO",22,40,p);
    p.setColor(Color.DKGRAY);p.setTextSize(9);p.setTypeface(Typeface.DEFAULT);int y=105;
    while(at<ls.size()&&y<810){c.drawText(ls.get(at++),22,y,p);y+=13;}doc.finishPage(pg);
   }
   ContentValues v=new ContentValues();v.put(MediaStore.Downloads.DISPLAY_NAME,"FALHA_PRO_2M_"+System.currentTimeMillis()+".pdf");v.put(MediaStore.Downloads.MIME_TYPE,"application/pdf");v.put(MediaStore.Downloads.RELATIVE_PATH,"Download/FALHA_PRO");
   Uri u=getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,v);OutputStream os=getContentResolver().openOutputStream(u);doc.writeTo(os);os.close();doc.close();
   Toast.makeText(this,"PDF salvo em Downloads/FALHA_PRO",Toast.LENGTH_LONG).show();
  }catch(Exception e){Toast.makeText(this,e.getMessage(),Toast.LENGTH_LONG).show();}
 }
 ArrayList<String>wrap(String x,int n){ArrayList<String>o=new ArrayList<>();for(String l:x.split("\\n",-1)){String s=l;if(s.isEmpty()){o.add("");continue;}while(s.length()>n){int q=s.lastIndexOf(' ',n);if(q<10)q=n;o.add(s.substring(0,q));s=s.substring(q).trim();}o.add(s);}return o;}
}