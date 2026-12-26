package it.pokelevel.pilota;

final class Guard {
 static final String GAME = "eu.pokemmo.client";
 // Memory only. A new process requires a fresh opt-in.
 static boolean consent;
 static boolean allowed(boolean enabled,boolean interactive,boolean locked,CharSequence pkg){
  return enabled && interactive && !locked && pkg!=null && GAME.contentEquals(pkg);
 }
 static boolean validTouch(int x,int y,int ms,int width,int height){
  return x>=0 && y>=0 && x<width && y<height && ms>=80 && ms<=5000;
 }
}
