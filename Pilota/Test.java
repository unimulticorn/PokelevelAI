package it.pokelevel.pilota;
public class Test {
 public static void main(String[] args){
  boolean[] h=new boolean[6];
  assert Match.choose(h,false)==-1;
  h[0]=h[1]=true;
  assert Match.choose(h,false)==0;
  assert Match.choose(h,true)==1;
  h[2]=true;assert Match.choose(h,true)==2;
  h[3]=true;assert Match.choose(h,true)==-1;
  h[5]=true;assert Match.choose(h,true)==5;
  byte[] a=new byte[300],b=new byte[300];
  assert !Match.valid(a);
  for(int i=0;i<150;i++){a[i]=(byte)215;b[i]=(byte)210;}
  assert Match.valid(a)&&Match.close(a,b);
  assert !Match.close(a,new byte[300]);
  Trip t=new Trip();h=new boolean[10];
  h[6]=true;assert t.decide(h,true,false,2,false)==-1;
  h[2]=true;h[9]=true;assert t.decide(h,true,false,2,false)==9;
  h=new boolean[10];h[0]=h[1]=true;
  assert t.decide(h,true,false,2,true)==1;
  assert t.decide(h,true,true,2,true)==Trip.MOVE;
  assert t.decide(h,true,false,2,true)==Trip.WAIT;
  assert t.decide(h,true,true,2,true)==Trip.MOVE;
  assert t.decide(h,true,true,2,true)==Trip.DONE;
  assert !t.active&&t.index==0;
  assert t.decide(h,true,false,2,false)==0;
  h[3]=h[7]=h[8]=true;assert t.decide(h,true,false,2,false)==8;
  h[5]=true;assert t.decide(h,true,true,2,false)==5;
  h[5]=false;assert t.decide(h,false,false,0,false)==Trip.FAIL;
  assert Match.precise(a,b);b[0]=0;assert !Match.precise(a,b);
  assert Guard.allowed(true,true,false,"eu.pokemmo.client");
  assert !Guard.allowed(false,true,false,Guard.GAME);
  assert !Guard.allowed(true,false,false,Guard.GAME);
  assert !Guard.allowed(true,true,true,Guard.GAME);
  assert !Guard.allowed(true,true,false,null);
  assert !Guard.allowed(true,true,false,"eu.pokemmo.client.other");
  assert !Guard.allowed(true,true,false,"other.pokemmo");
  assert Guard.validTouch(0,0,80,2400,1080);
  assert !Guard.validTouch(-1,0,80,2400,1080);
  assert !Guard.validTouch(0,1080,80,2400,1080);
  assert !Guard.validTouch(2400,0,80,2400,1080);
  assert !Guard.validTouch(0,0,5001,2400,1080);
  assert !Guard.validTouch(0,0,0,2400,1080);
  System.out.println("36 checks passed");
 }
}
