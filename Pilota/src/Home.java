package it.pokelevel.pilota;
import android.app.*;
import android.os.*;
import android.widget.*;
import android.content.*;
import android.provider.Settings;
import android.graphics.*;

public class Home extends Activity {
 LinearLayout box;
 void label(String s,int size,int color){
  TextView t=new TextView(this); t.setText(s);t.setTextColor(color);t.setTextSize(size);t.setPadding(0,20,0,14);box.addView(t);
 }
 public void onCreate(Bundle b){
  super.onCreate(b);
  ScrollView scroll=new ScrollView(this);
  box=new LinearLayout(this);box.setOrientation(1);box.setPadding(54,115,54,130);
  scroll.setBackgroundColor(0xff101928);scroll.addView(box);setContentView(scroll);
  label("POKÉLEVEL    /    ANDROID    0.2.2",14,0xff69e5ce);
  label("Pilota",36,Color.WHITE);
  label("PokeMMO vieta i comandi automatici. Rischi il ban permanente anche durante una prova con tocchi attivi.",17,0xffffbf87);

  label("Accesso limitato a PokeMMO",20,Color.WHITE);
  label(Guard.GAME,14,0xff69e5ce);
  label("Dopo il consenso, Pilota controlla il nome del pacchetto in primo piano. Durante la calibrazione, le prove e il gioco automatico acquisisce lo schermo intero, incluse eventuali notifiche visibili. Conserva sul telefono piccoli campioni di colore, coordinate e durate. Nessun accesso a Internet.",16,0xffcfdaea);
  label("Osserva analizza senza toccare. Avvia esegue gesti automatici fino allo stop. Registrare un passo esegue subito quel gesto. Tocca STOP per interrompere il ciclo. Un gesto già inviato può terminare.",16,0xffcfdaea);
  CheckBox consent=new CheckBox(this);
  consent.setText("Autorizzo i controlli, le acquisizioni e i gesti descritti per questa sessione.");
  consent.setTextSize(16);consent.setChecked(Guard.consent);consent.setFilterTouchesWhenObscured(true);
  consent.setOnCheckedChangeListener((v,checked)->Guard.consent=checked);
  box.addView(consent);
  Button a=new Button(this);a.setText("Apri Accessibilità");a.setBackgroundColor(0xff69e5ce);a.setTextColor(0xff101928);
  a.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));box.addView(a);
  label("Abilita Pilota in Accessibilità. Apri PokeMMO e tocca PL. Se il processo riparte, rinnova il consenso qui. Per revocarlo togli la spunta. Per revocare i permessi disattiva il servizio Android.",16,Color.WHITE);
  Button wipe=new Button(this);wipe.setText("Cancella campioni e percorso");box.addView(wipe);
  wipe.setOnClickListener(v->new AlertDialog.Builder(this).setMessage("Eliminare i campioni e tutti i passi salvati?")
    .setNegativeButton("Annulla",null).setPositiveButton("Elimina",(d,w)->{
     consent.setChecked(false);getSharedPreferences("pilot",0).edit().clear().apply();
     Toast.makeText(this,"Dati eliminati",Toast.LENGTH_SHORT).show();
    }).show());
 }
}
