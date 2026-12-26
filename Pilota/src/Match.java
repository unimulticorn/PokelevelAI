package it.pokelevel.pilota;
class Match {
 static boolean valid(byte[] a){
  int distinct=0;
  for(int i=0;i<a.length;i++) if(Math.abs((a[i]&255)-(a[i%3]&255))>42)distinct++;
  return distinct>a.length/20;
 }
 static boolean precise(byte[] a,byte[] b){
  if(a.length!=b.length)return false;
  int sum=0;
  for(int i=0;i<a.length;i++){int d=Math.abs((a[i]&255)-(b[i]&255));if(d>50)return false;sum+=d;}
  return sum<6*a.length;
 }
 static boolean close(byte[] a,byte[] b){
  if(a.length!=b.length)return false;
  int sum=0;
  for(int i=0;i<a.length;i++)sum+=Math.abs((a[i]&255)-(b[i]&255));
  return sum<11*a.length;
 }
 static int choose(boolean[] h,boolean right){
  if(h[5])return 5;
  int action=-1;
  for(int i=2;i<=4;i++)if(h[i]){if(action!=-1)return -1;action=i;}
  if(action!=-1)return action;
  return h[0]&&h[1]?(right?1:0):-1;
 }
}
