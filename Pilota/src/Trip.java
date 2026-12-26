package it.pokelevel.pilota;
class Trip {
 static final int WAIT=-1, DONE=-2, MOVE=-3, FAIL=-4;
 boolean active;
 int index;
 int decide(boolean[] h,boolean ready,boolean landmark,int count,boolean right){
  if(h[5])return 5;
  boolean battle=h[2]||h[3];
  if((battle&&h[6])||(h[3]&&h[7]))active=true;
  if(!active)return Match.choose(h,right);
  if(!ready)return FAIL;
  if(h[2]&&h[3])return WAIT;
  if(h[3])return h[8]?8:WAIT;
  if(h[2])return h[9]?9:WAIT;
  if(h[4])return 4;
  if(landmark){
   if(index==count){
    if(!h[0]||!h[1])return WAIT;
    active=false;index=0;return DONE;
   }
   index++;return MOVE;
  }
  if(index==0&&h[0]&&h[1])return right?1:0;
  return WAIT;
 }
}
