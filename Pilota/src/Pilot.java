package it.pokelevel.pilota;
import android.accessibilityservice.*;
import android.view.accessibility.*;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import android.os.*;
import android.content.*;
import android.util.Base64;
import android.hardware.HardwareBuffer;
import android.app.KeyguardManager;

public class Pilot extends AccessibilityService {
 final String[] names={"Sinistra","Destra","Lotta","Mossa","Continua","Arresto","PS vuoti","PP zero","Indietro","Fuga"};
 final Handler h=new Handler(Looper.getMainLooper());
 SharedPreferences p;
 WindowManager wm;
 View panel;
 Button badge;
 int epoch,miss,last=-1,reps;
 boolean running,observe,right;
 Trip trip; long progress;
 boolean game(){
  if(!Guard.consent || !getSystemService(PowerManager.class).isInteractive()
     || getSystemService(KeyguardManager.class).isKeyguardLocked())return false;
  AccessibilityNodeInfo n=getRootInActiveWindow();
  if(n==null)return false;
  boolean ok=Guard.allowed(Guard.consent,getSystemService(PowerManager.class).isInteractive(),getSystemService(KeyguardManager.class).isKeyguardLocked(),n.getPackageName());
  n.recycle();return ok;
 }
 public void onServiceConnected(){
  wm=getSystemService(WindowManager.class);p=getSharedPreferences("pilot",0);
  // Never reuse a route calibrated for another package.
  if(!Guard.GAME.equals(p.getString("pkg",Guard.GAME)))p.edit().clear().apply();
  else if(p.contains("pkg"))p.edit().remove("pkg").apply();
  h.removeCallbacksAndMessages(null);
  clear();
  h.post(new Runnable(){public void run(){
   if(game()){if(panel==null&&!running) idle("PL");}
   else if(panel!=null||running) clear();
   h.postDelayed(this,450);
  }});
 }
 public void onAccessibilityEvent(AccessibilityEvent e){}
 public void onInterrupt(){clear();}
 public void onConfigurationChanged(android.content.res.Configuration config){
  super.onConfigurationChanged(config);clear();
 }
 public void onDestroy(){h.removeCallbacksAndMessages(null);clear();super.onDestroy();}
 void clear(){epoch++;running=false;if(panel!=null){wm.removeViewImmediate(panel);panel=null;}}
 Button button(String s,Runnable r){
  Button b=new Button(this);b.setText(s);b.setTextSize(13);b.setAllCaps(false);b.setTextColor(Color.WHITE);
  b.setBackgroundColor(0xf0203850);b.setOnClickListener(v->r.run());return b;
 }
 void show(View v,boolean full){
  if(panel!=null)wm.removeViewImmediate(panel);
  int size=full?-1:-2;
  WindowManager.LayoutParams a=new WindowManager.LayoutParams(size,size,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);
  a.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;
  wm.addView(v,a);panel=v;
 }
 void idle(String s){clear();if(game())show(button(s,this::menu),false);}
 void menu(){
  clear();LinearLayout col=new LinearLayout(this);col.setOrientation(1);col.setBackgroundColor(0xff102134);
  for(int j=0;j<5;j++){
   LinearLayout row=new LinearLayout(this);col.addView(row);
   for(int k=0;k<2;k++){
    final int i=j*2+k;
    row.addView(button((p.contains("s"+i)?"✓ ":"+ ")+names[i]+(i>=4&&i<6?" (fac.)":""),()->learn(i)));
   }
  }
  LinearLayout row=new LinearLayout(this);col.addView(row);
  row.addView(button("Osserva",()->start(true)));row.addView(button("Avvia",this::confirmStart));
  row.addView(button("Chiudi",()->idle("PL")));
  routeMenu(col);col.addView(button("Azzera tutto",()->{
   SharedPreferences.Editor ed=p.edit();ed.clear().apply();menu();
  }));
  ScrollView sv=new ScrollView(this);sv.addView(col);show(sv,false);
 }
 void learn(int i){
  clear();FrameLayout f=new FrameLayout(this);
  Button cancel=button("Tocca "+title(i)+" oppure qui per annullare",()->idle("PL"));
  f.addView(cancel,new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL));
  f.setOnTouchListener((v,e)->{
   if(e.getAction()==MotionEvent.ACTION_UP){
    int x=(int)e.getRawX(), y=(int)e.getRawY();
    show(button("Acquisizione schermo…",()->idle("PL")),false);
    int id=epoch;
    h.postDelayed(()->{if(epoch==id)capture(i,x,y);},650);
   }return true;
  });show(f,true);
 }
 void capture(int slot,int x,int y){
  if(!game()){clear();return;}
  int id=epoch;
  try {takeScreenshot(Display.DEFAULT_DISPLAY,getMainExecutor(),new TakeScreenshotCallback(){
   public void onFailure(int err){if(epoch==id)idle("Errore schermo "+err);}
   public void onSuccess(ScreenshotResult s){
    try(HardwareBuffer buf=s.getHardwareBuffer()){
     if(epoch!=id)return;
     if(!game()){clear();return;}
     Bitmap hw=Bitmap.wrapHardwareBuffer(buf,s.getColorSpace());
     if(hw==null){idle("Schermo non disponibile");return;}
     Bitmap b=hw.copy(Bitmap.Config.ARGB_8888,false);hw.recycle();
     try{
      if(slot>=0){
       if(!same(b)) {idle("Azzera e ricalibra");return;}
       byte[] a=sample(b,x,y,slot);
       if(slot!=6&&!Match.valid(a)){idle("Scegli un dettaglio visibile");return;}
       p.edit().putInt("w",b.getWidth()).putInt("h",b.getHeight()).putInt("x"+slot,x).putInt("y"+slot,y)
        .putString("s"+slot,Base64.encodeToString(a,Base64.NO_WRAP)).apply();
       if(slot>10)recordAction(slot);else idle("✓ "+title(slot));
      }else if(running)step(b);
     }finally{b.recycle();}
    }catch(RuntimeException ex){if(epoch==id)idle("Acquisizione fallita");}
   }
  });}catch(RuntimeException failure){clear();}
 }
 boolean same(Bitmap b){
  return !p.contains("w")
   ||(p.getInt("w",0)==b.getWidth()&&p.getInt("h",0)==b.getHeight());
 }
 byte[] sample(Bitmap b,int x,int y,int slot){
  int u=slot==6?2:slot==7?4:15,v=slot==6?1:slot==7?6:7; byte[] a=new byte[(2*u+1)*(2*v+1)*3];int n=0;
  float d=Math.max(1f,Math.min(b.getWidth(),b.getHeight())/320f);
  if(slot==6||slot==7)d=Math.max(1f,d/2);for(int j=-v;j<=v;j++)for(int i=-u;i<=u;i++){
   int c=b.getPixel(Math.max(0,Math.min(b.getWidth()-1,x+Math.round(i*d))),Math.max(0,Math.min(b.getHeight()-1,y+Math.round(j*d))));
   a[n++]=(byte)Color.red(c);a[n++]=(byte)Color.green(c);a[n++]=(byte)Color.blue(c);
  }return a;
 }
 void confirmStart(){
  clear();
  if(!game())return;
  LinearLayout ask=new LinearLayout(this);ask.setOrientation(1);
  ask.addView(button("Confermo · cattura e tocchi automatici",()->start(false)));
  ask.addView(button("Annulla",()->idle("PL")));
  show(ask,false);
 }
 void start(boolean dry){
  if(!game()){clear();return;}
  for(int i=0;i<4;i++)if(!p.contains("s"+i)){idle("Manca "+names[i]);return;}
  clear();running=true;observe=dry;miss=reps=0;last=-1;right=false;trip=new Trip();progress=SystemClock.elapsedRealtime();
  badge=button(dry?"TEST · cattura":"STOP · cattura",()->idle("PL"));badge.setBackgroundColor(0xff9f3243);show(badge,false);next(750);
 }
 void next(int delay){int id=epoch;h.postDelayed(()->{if(epoch==id&&running)capture(-1,0,0);},delay);}
 int count(){return p.getInt("count",0);}
 String title(int i){return i<10?names[i]:i==10?"Arrivo":"Riferimento "+(i-10);}
 boolean ready(){return count()>0&&p.contains("s10")&&p.contains("s8")&&p.contains("s9");}
 void routeMenu(LinearLayout col){
  col.addView(button("Passo "+(count()+1)+" · scegli riferimento",()->learn(11+count())));
  col.addView(button(p.contains("s10")?"✓ Arrivo in zona XP":"Segna arrivo in zona XP",()->{
    if(count()>0)learn(10);else idle("Registra prima i passi");
  }));
  col.addView(button("Elimina ultimo passo",()->{
   if(count()>0)p.edit().remove("s"+(10+count())).remove("s10").putInt("count",count()-1).apply();
   menu();
  }));
  col.addView(button("Prova percorso senza tocchi",()->{
   if(!ready()){idle("Mancano percorso, Indietro o Fuga");return;}
   start(true);if(running)trip.active=true;
  }));
 }
 boolean send(int x,int y,int ms){
  if(!game() || (running && observe))return false;
  Display display=getSystemService(android.hardware.display.DisplayManager.class).getDisplay(Display.DEFAULT_DISPLAY);
  if(display==null)return false;
  Point bounds=new Point();
  display.getRealSize(bounds);
  if(bounds.x!=p.getInt("w",-1)||bounds.y!=p.getInt("h",-1)
     ||!Guard.validTouch(x,y,ms,bounds.x,bounds.y))return false;
  Path path=new Path();path.moveTo(x,y);
  GestureDescription g=new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(path,0,ms)).build();
  int token=epoch;
  try {
   return dispatchGesture(g,new GestureResultCallback(){
    public void onCancelled(GestureDescription ignored){
     if(epoch==token)idle("Gesto annullato");
    }
   },h);
  }catch(RuntimeException failure){return false;}
 }
 void recordAction(int slot){
  FrameLayout f=new FrameLayout(this);
  f.addView(button("Al rilascio eseguo il gesto · qui per annullare",()->idle("PL")),new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL));
  f.setOnTouchListener((v,e)->{
   if(e.getAction()==MotionEvent.ACTION_UP){
    int x=(int)e.getRawX(),y=(int)e.getRawY();
    int ms=(int)Math.max(80,Math.min(5000,e.getEventTime()-e.getDownTime()));
    int id=epoch;
    show(button("Passo "+(slot-10),()->idle("PL")),false);
    h.postDelayed(()->{
     if(epoch!=id)return;
     if(!send(x,y,ms)){idle("Gesto fallito");return;}
     p.edit().putInt("ax"+slot,x).putInt("ay"+slot,y).putInt("ms"+slot,ms).putInt("count",slot-10).remove("s10").apply();
     idle("✓ Passo "+(slot-10));
    },250);
   }return true;
  });show(f,true);
 }
 boolean hit(Bitmap b,int i){
  if(!p.contains("s"+i))return false;
  byte[] ref=Base64.decode(p.getString("s"+i,""),Base64.NO_WRAP);
  byte[] a=sample(b,p.getInt("x"+i,0),p.getInt("y"+i,0),i);
  return i==7||i==6?Match.precise(ref,a):Match.close(ref,a);
 }
 void step(Bitmap b){
  if(!same(b)){idle("Schermo cambiato");return;}
  boolean[] hits=new boolean[10];
  for(int j=0;j<10;j++)hits[j]=hit(b,j);
  int slot=trip.index==count()?10:11+trip.index;
  int i=trip.decide(hits,ready(),hit(b,slot),count(),right);
  if(i==5){idle("Arresto rilevato");return;}
  if(i==Trip.FAIL){idle("Cura richiesta · configura percorso");return;}
  if(i==Trip.WAIT){
   badge.setText("STOP · Attesa "+(trip.active?title(slot):""));
   if(++miss>=20||SystemClock.elapsedRealtime()-progress>90000&&trip.active)idle("Controlla posizione");
   else next(1000);return;
  }
  miss=0;
  if(i==Trip.DONE){right=false;last=-1;badge.setText("STOP · Rientro");next(1200);return;}
  if(i==Trip.MOVE){
   progress=SystemClock.elapsedRealtime();last=-1;
   int ms=p.getInt("ms"+slot,80);
   badge.setText((observe?"TEST · ":"STOP · ")+"Passo "+(slot-10));
   if(!observe&&!send(p.getInt("ax"+slot,0),p.getInt("ay"+slot,0),ms)){idle("Gesto fallito");return;}
   next(ms+1200);return;
  }
  if(!trip.active)progress=SystemClock.elapsedRealtime();
  else if(SystemClock.elapsedRealtime()-progress>90000){idle("Percorso bloccato");return;}
  if(i<2)right=!right;
  reps=i==last?reps+1:1;last=i;
  if(!observe&&reps>4){idle("Comando ripetuto");return;}
  badge.setText((observe?"TEST · ":"STOP · ")+(trip.active?"Cura · ":"")+names[i]);
  if(!observe&&!send(p.getInt("x"+i,0),p.getInt("y"+i,0),i<2?650:80)){idle("Gesto non disponibile");return;}
  next(i<2?950:1450);
 }
}
