package com.forumlinkhelper;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.media.ToneGenerator;
import android.media.AudioManager;
import android.os.Handler;
import java.util.Locale;

public class MainActivity extends Activity {
 GameView game;
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().getDecorView().setSystemUiVisibility(5894|1024|512);game=new GameView(this);setContentView(game);}
 @Override protected void onPause(){super.onPause();if(game!=null)game.pause();}
 @Override protected void onResume(){super.onResume();if(game!=null)game.resume();}
 @Override protected void onDestroy(){if(game!=null)game.close();super.onDestroy();}
 class GameView extends View {
  Canvas c; Paint p=new Paint(3); Handler h=new Handler(); TextToSpeech tts; ToneGenerator tone;
  int scene=0,stage=1,hp=100,energy=0,gold=0,level=1,weapon=0,potions=2,W=900,H=500;
  float px=150,py=0,vy=0,enemyX=650,enemyHp=70,enemyMax=70,floor=0;
  boolean left=false,right=false,attack=false,running=true,muted=false; long lastHit=0,lastEnemy=0;
  String notice="东角村，危机降临！"; final int ink=Color.rgb(28,24,45),goldc=Color.rgb(255,211,95);
  GameView(Context ctx){super(ctx);setLayerType(View.LAYER_TYPE_SOFTWARE,null);tone=new ToneGenerator(AudioManager.STREAM_MUSIC,65);tts=new TextToSpeech(ctx,s->{if(s==TextToSpeech.SUCCESS){tts.setLanguage(Locale.CHINESE);tts.setSpeechRate(1.05f);say("东角村之战，徐太阳，请准备战斗！");}});h.post(loop);}
  void say(String s){if(!muted&&tts!=null)tts.speak(s,TextToSpeech.QUEUE_FLUSH,null,"story");}
  void sound(int n){if(!muted&&tone!=null)tone.startTone(n,100);}
  void pause(){running=false;} void resume(){running=true;h.removeCallbacks(loop);h.post(loop);}
  void close(){running=false;h.removeCallbacks(loop);if(tts!=null){tts.stop();tts.shutdown();}if(tone!=null)tone.release();}
  Runnable loop=new Runnable(){public void run(){if(!running)return;update();invalidate();h.postDelayed(this,30);}};
  void update(){long now=System.currentTimeMillis();if(scene!=2)return;if(left)px-=5;if(right)px+=5;px=Math.max(40,Math.min(W-40,px));if(vy!=0||py<0){py+=vy;vy+=.7f;if(py>0){py=0;vy=0;}}
   if(attack&&now-lastHit>420){lastHit=now;sound(ToneGenerator.TONE_PROP_BEEP);if(Math.abs(px-enemyX)<145){enemyHp-=18+weapon*7;energy=Math.min(100,energy+18);if(enemyHp<=0)winStage();}}
   if(enemyHp>0&&Math.abs(px-enemyX)<105&&now-lastEnemy>1000){lastEnemy=now;hp-=8;sound(ToneGenerator.TONE_PROP_NACK);notice="敌人发动攻击！";if(hp<=0){hp=0;scene=4;say("太阳倒下了，请重新挑战。");}}
   if(enemyHp>0&&Math.abs(px-enemyX)>110)enemyX+=Math.signum(px-enemyX);
   if(energy>=100&&attack){enemyHp-=35;energy=0;notice="星火奥义·破晓！";say("星火奥义，破晓！");sound(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD);if(enemyHp<=0)winStage();}
  }
  void winStage(){gold+=35+stage*10;scene=3;notice="胜利！获得金币与装备";say(stage==3?"最终首领被击败，东角村得救了！":"关卡胜利！获得装备奖励。");}
  void next(){if(stage>=3){scene=5;say("徐太阳最终战胜黄尹成，香香和东角村恢复了和平！");return;}stage++;hp=Math.min(100,hp+25);enemyMax=stage==2?115:180;enemyHp=enemyMax;enemyX=W-130;px=130;scene=2;notice=stage==2?"第二章：自教中心外围":"最终章：黄尹成的老屋";say(notice);}
  @Override protected void onDraw(Canvas canvas){c=canvas;W=getWidth();H=getHeight();floor=H*.78f;c.drawColor(Color.rgb(28,23,55));if(scene==0)title();else if(scene==1)story();else if(scene==2)battle();else if(scene==3)reward();else if(scene==4)gameover();else ending();}
  void text(String s,float x,float y,int size,int color){p.setColor(color);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));c.drawText(s,x,y,p);}
  void round(float l,float t,float r,float b,int col,float rad){p.setColor(col);c.drawRoundRect(l,t,r,b,rad,rad,p);}
  void button(String s,float x,float y,float w,float ht){round(x,y,x+w,y+ht,0xddfdf4ff,18);p.setColor(ink);p.setTextSize(20);p.setTypeface(Typeface.DEFAULT_BOLD);c.drawText(s,x+14,y+ht*.66f,p);}
  void title(){sky();text("少女战纪",W*.31f,H*.29f,58,Color.WHITE);text("东角村之战",W*.37f,H*.39f,30,0xffff8fc4);hero(W*.49f,H*.70f,1.3f);button("开始冒险",W*.38f,H*.80f,W*.24f,55);text("横版动作 · 装备养成 · 三章剧情 · 语音播报",W*.18f,H*.95f,17,Color.WHITE);}
  void story(){sky();text("第一章  樱花下的约定",W*.22f,H*.2f,34,goldc);hero(W*.28f,H*.7f,1.1f);girl(W*.69f,H*.7f,1.05f);text("香香：太阳，黄尹成带人占了东角村！",W*.15f,H*.77f,22,Color.WHITE);text("徐太阳：我会守住这里。跟我一起上！",W*.15f,H*.84f,22,Color.WHITE);button("进入战斗",W*.39f,H*.88f,W*.22f,48);}
  void sky(){p.setShader(new LinearGradient(0,0,0,H,Color.rgb(43,38,91),Color.rgb(244,117,166),Shader.TileMode.CLAMP));c.drawRect(0,0,W,H,p);p.setShader(null);for(int i=0;i<24;i++){float xx=(i*137+30)%W,yy=(i*71+25)%(int)(H*.68);p.setColor(0x99ffffff);c.drawCircle(xx,yy,2+(i%3),p);}p.setColor(0xff563e68);for(int i=0;i<9;i++){float xx=i*W/8f;c.drawRect(xx,floor-100,xx+W/13,floor,p);}p.setColor(0xff302943);c.drawRect(0,floor,W,H,p);p.setColor(0xffe6a3bd);for(int i=0;i<16;i++)c.drawCircle((i*97+20)%W,floor-12+(i%3)*7,3,p);}
  void hero(float x,float y,float s){p.setColor(0xff202438);c.drawRoundRect(x-23*s,y-82*s,x+24*s,y-8*s,14,14,p);p.setColor(0xfff0c4aa);c.drawCircle(x,y-93*s,21*s,p);p.setColor(0xff242033);Path a=new Path();a.moveTo(x-22*s,y-97*s);a.lineTo(x-17*s,y-119*s);a.lineTo(x,y-106*s);a.lineTo(x+19*s,y-118*s);a.lineTo(x+22*s,y-91*s);a.close();c.drawPath(a,p);p.setColor(0xffb7a0ff);c.drawCircle(x+7*s,y-93*s,3*s,p);p.setColor(0xffd5e6ff);c.drawLine(x+18*s,y-64*s,x+54*s,y-101*s,p);}
  void girl(float x,float y,float s){p.setColor(0xffff8cbd);c.drawRoundRect(x-23*s,y-81*s,x+24*s,y-8*s,16,16,p);p.setColor(0xffffd6c9);c.drawCircle(x,y-94*s,21*s,p);p.setColor(0xffff78b4);c.drawCircle(x-13*s,y-107*s,13*s,p);c.drawCircle(x+14*s,y-107*s,13*s,p);p.setColor(Color.WHITE);c.drawCircle(x+7*s,y-94*s,3*s,p);}
  void enemy(float x,float y){p.setColor(0xff341b32);c.drawRoundRect(x-27,y-83,x+27,y-7,12,12,p);p.setColor(0xffd99b86);c.drawCircle(x,y-95,22,p);p.setColor(0xff16121f);Path a=new Path();a.moveTo(x-25,y-98);a.lineTo(x-16,y-125);a.lineTo(x+2,y-108);a.lineTo(x+24,y-120);a.lineTo(x+26,y-91);a.close();c.drawPath(a,p);p.setColor(Color.RED);c.drawCircle(x+8,y-95,4,p);}
  void hud(){round(18,16,220,43,0xbb17162d,10);round(25,22,25+185*hp/100f,37,0xfffa527f,8);text("太阳 HP "+hp+"/100",27,64,16,Color.WHITE);round(240,16,420,43,0xbb17162d,10);round(246,22,246+168*energy/100f,37,0xff66d9ff,8);text("奥义能量 "+energy+"%",247,64,16,Color.WHITE);text("第 "+stage+" 章  Lv."+level+"  金币 "+gold,W-260,34,17,Color.WHITE);text(notice,W*.34f,H*.14f,19,goldc);}
  void battle(){sky();hud();hero(px,floor+py,1);if(enemyHp>0){enemy(enemyX,floor);round(enemyX-55,floor-150,enemyX+55,floor-140,0xff26192b,6);round(enemyX-53,floor-148,enemyX-53+106*enemyHp/enemyMax,floor-142,0xffff4869,5);text(stage==3?"黄尹成":"黑衣打手",enemyX-45,floor-160,15,Color.WHITE);}girl(W*.86f,floor,.65f);text("香香：太阳，小心！",W*.72f,H*.22f,16,Color.WHITE);button("◀",20,H-72,65,52);button("▶",95,H-72,65,52);button("跳跃",W-280,H-72,75,52);button("攻击",W-195,H-72,75,52);button("奥义",W-105,H-72,85,52);button("药剂 "+potions, W-145,76,125,42);}
  void reward(){sky();text("战斗胜利！",W*.35f,H*.25f,44,goldc);text("金币 +"+(35+stage*10)+"     经验 +50",W*.31f,H*.39f,25,Color.WHITE);text("装备："+(stage==1?"樱花护腕（攻击提升）":stage==2?"破晓长剑（伤害提升）":"东角村守护徽章"),W*.22f,H*.52f,23,Color.WHITE);button("领取奖励并继续",W*.34f,H*.7f,W*.32f,58);}
  void gameover(){sky();text("挑战失败",W*.38f,H*.35f,48,Color.WHITE);text("太阳还可以再战！",W*.32f,H*.5f,24,Color.WHITE);button("重新挑战",W*.39f,H*.68f,W*.22f,55);}
  void ending(){sky();text("东角村之战  完美结局",W*.2f,H*.2f,40,goldc);hero(W*.39f,H*.66f,1.1f);girl(W*.56f,H*.66f,1.1f);text("徐太阳：东角村，终于恢复和平了。",W*.18f,H*.79f,22,Color.WHITE);text("香香：这一次，我们一起守住了家园。",W*.18f,H*.86f,22,Color.WHITE);text("黄尹成的计划被挫败，村民重获自由。",W*.18f,H*.93f,20,goldc);button("返回标题",W*.42f,H*.95f,W*.18f,42);}
  @Override public boolean onTouchEvent(android.view.MotionEvent e){float x=e.getX(),y=e.getY();int a=e.getActionMasked();if(a==1&&scene==0){scene=1;say("第一章，樱花下的约定。");}else if(a==1&&scene==1){scene=2;stage=1;enemyMax=70;enemyHp=70;hp=100;px=130;enemyX=W-130;say("敌人出现！徐太阳，迎战！");}else if(a==1&&scene==3){weapon++;level++;next();}else if(a==1&&scene==4){scene=2;hp=100;enemyHp=enemyMax;px=130;enemyX=W-130;}else if(a==1&&scene==5){scene=0;stage=1;weapon=0;gold=0;}else if(scene==2){if(a==0||a==2){left=x<90&&y>H-100;right=x>=90&&x<180&&y>H-100;attack=x>W-210&&x<W-110&&y>H-100;if(a==0&&x>W-300&&x<W-210&&y>H-100&&vy==0){vy=-13;sound(ToneGenerator.TONE_PROP_ACK);}if(a==0&&x>W-110&&y>H-100){energy=100;notice="奥义蓄力完成！按攻击释放";}if(a==0&&x>W-160&&x<W-15&&y>65&&y<130&&potions>0){potions--;hp=Math.min(100,hp+35);say("恢复药剂使用成功！");sound(ToneGenerator.TONE_PROP_BEEP);}}else if(a==1||a==3){left=false;right=false;attack=false;}}invalidate();return true;}
 }
}