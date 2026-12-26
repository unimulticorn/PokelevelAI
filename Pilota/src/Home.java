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
  label("POKÉLEVEL    /    ANDROID    0.2.1",14,0xff69e5ce);
  label("Pilota",36,Color.WHITE);
  label("PokeMMO vieta i comandi automatici. Rischi il ban permanente anche durante una prova con tocchi attivi.",17,0xffffbf87);
  label("Il servizio di accessibilità può leggere finestre, acquisire lo schermo e inviare gesti. Pilota controlla il pacchetto attivo e salva solo piccoli campioni visivi sul telefono. Nessuna connessione di rete.",16,0xffcfdaea);
  label("01    Attiva Pilota in Accessibilità e apri il gioco. Tocca PL per configurare i comandi.",17,Color.WHITE);
  label("02    Registra i due tasti direzionali della croce sullo schermo, poi Lotta e una mossa. Gioca manualmente tra le registrazioni.",17,Color.WHITE);
  label("03    Per le cure registra PS vuoti, PP zero, Indietro, Fuga e il tragitto completo. Prova con Osserva. Avvia invia tocchi senza limite di tempo. Tocca il pulsante in alto per fermarti.",17,Color.WHITE);
  Button a=new Button(this);a.setText("Apri Accessibilità");a.setBackgroundColor(0xff69e5ce);a.setTextColor(0xff101928);
  a.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));box.addView(a);
  label("Pacchetto del gioco",15,0xff69e5ce);
  SharedPreferences p=getSharedPreferences("pilot",0);
  EditText e=new EditText(this);e.setSingleLine();e.setText(p.getString("pkg","eu.pokemmo.client"));box.addView(e);
  Button save=new Button(this);save.setText("Salva pacchetto e azzera campioni");box.addView(save);
  save.setOnClickListener(v->{String s=e.getText().toString().trim();if(s.matches("[a-zA-Z0-9_.]*pokemmo[a-zA-Z0-9_.]*")){
   p.edit().clear().putString("pkg",s).apply();Toast.makeText(this,"Salvato",0).show();
  }else e.setError("Controlla il pacchetto PokeMMO");});
 }
}
