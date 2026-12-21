package com.forumlinkhelper;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.graphics.*;
import android.view.*;
import android.speech.tts.TextToSpeech;
import java.util.Locale;

public class MainActivity extends Activity {
  Game game;
  @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().getDecorView().setSystemUiVisibility(5894|1024|512);game=new Game(this);setContentView(game);}
  @Override protected void onPause(){super.onPause();if(game!=null)game.stop();}
  @Override protected void onResume(){super.onResume();if(game!=null)game.start();}
  @Override protected void onDestroy(){if(game!=null)game.close();super.onDestroy();}

  static class Game extends View {
    Paint p=new Paint(3); TextToSpeech tts; long last=0;
    int scene=0,chapter=0,hp=100,enemyHp=100,weapon=0,dialog=0;
    float heroX=.22f,heroY=.72f,enemyX=.76f;
    String message="香香：徐太阳，前面的石门有古怪。";
    final String[] chapters={"第一章·雾岭入口","第二章·沉船暗河","第三章·千机石宫","第四章·黄泉祭坛"};
    final String[] dialogue={
      "香香：徐太阳，地图上的标记就在这座山下面。\n徐太阳：先找到入口，别碰两边的石像。",
      "香香：水底好像有东西在发光。\n徐太阳：小心，那不是宝物，是守墓机关。",
      "香香：黄一城的人已经先我们一步。\n徐太阳：那就追上去，拿到他们带走的铜印。",
      "香香：白雪动物又改变主意了。\n徐太阳：我早就不相信她。黄一城就在里面。"
    };
    Game(Context c){super(c);setLayerType(View.LAYER_TYPE_SOFTWARE,null);tts=new TextToSpeech(c,s->{if(s==TextToSpeech.SUCCESS){tts.setLanguage(Locale.CHINESE);tts.setSpeechRate(1f);say("徐太阳与香香，幽冥龙墓。");}});}
    void say(String s){if(tts!=null)tts.speak(s,TextToSpeech.QUEUE_FLUSH,null,"story");}
    void start(){invalidate();} void stop(){} void close(){if(tts!=null){tts.stop();tts.shutdown();}}
    Canvas c; float W,H;
    int color(String s){return Color.parseColor(s);}
    void fill(int v){p.setColor(v);p.setStyle(Paint.Style.FILL);p.setShader(null);}
    void rect(float a,float b,float d,float e,int v){fill(v);c.drawRect(a,b,d,e,p);}
    void round(float a,float b,float d,float e,int v,float r){fill(v);c.drawRoundRect(a,b,d,e,r,r,p);}
    void text(String s,float x,float y,int z,int v){fill(v);p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));p.setTextSize(z);c.drawText(s,x,y,p);}
    void line(float x,float y,float a,float b,int v,float sw){p.setColor(v);p.setStrokeWidth(sw);c.drawLine(x,y,a,b,p);}
    void cave(){
      p.setShader(new LinearGradient(0,0,0,H,color("#07131D"),color("#263A3B"),Shader.TileMode.CLAMP));c.drawRect(0,0,W,H,p);p.setShader(null);
      Path roof=new Path();roof.moveTo(0,0);roof.lineTo(W*.12f,H*.20f);roof.lineTo(W*.32f,H*.12f);roof.lineTo(W*.52f,H*.22f);roof.lineTo(W*.75f,H*.10f);roof.lineTo(W,H*.23f);roof.lineTo(W,0);roof.close();fill(color("#080D15"));c.drawPath(roof,p);
      Path floor=new Path();floor.moveTo(0,H*.68f);floor.lineTo(W*.18f,H*.55f);floor.lineTo(W*.83f,H*.55f);floor.lineTo(W,H*.68f);floor.lineTo(W,H);floor.lineTo(0,H);floor.close();fill(color("#38413B"));c.drawPath(floor,p);
      for(int i=0;i<7;i++){float x=W*(.06f+i*.145f);round(x,H*.30f,x+W*.055f,H*.61f,color("#333B38"),5);rect(x+W*.012f,H*.34f,x+W*.043f,H*.56f,color("#62634E"));}
      fill(color("#D4A65B"));c.drawCircle(W*.50f,H*.32f,Math.min(W,H)*.10f,p);fill(color("#1B2224"));c.drawCircle(W*.50f,H*.32f,Math.min(W,H)*.075f,p);
      for(int i=0;i<18;i++){float x=(i*97)%Math.max(1,(int)W);float y=(i*53)%(Math.max(1,(int)(H*.65f)));fill(0x668BC9A8);c.drawCircle(x,y,2,p);}
    }
    void person(float x,float y,float scale,int coat,boolean girl,boolean enemy){
      c.save();c.translate(x*W,y*H);c.scale(scale,scale);
      fill(0x55000000);c.drawOval(-25,0,27,9,p);
      round(-18,-52,-3,-4,color("#20232A"),5);round(3,-52,18,-4,color("#20232A"),5);
      round(-25,-105,25,-45,coat,10);fill(color("#D9AE91"));c.drawCircle(0,-116,17,p);
      fill(color(girl?"#34202B":"#101820"));c.drawArc(-18,-136,18,-104,180,180,true,p);c.drawRect(-17,-122,17,-115,p);
      fill(color("#171820"));c.drawCircle(-6,-117,2,p);c.drawCircle(6,-117,2,p);
      if(girl){fill(color("#C95B79"));c.drawCircle(-18,-129,9,p);c.drawCircle(18,-129,9,p);}
      if(enemy){fill(color("#B83E32"));c.drawRect(-22,-98,22,-93,p);}
      c.restore();
    }
    void hud(){round(14,12,W*.28f,34,0xCC000000,8);round(18,17,18+(W*.25f)*hp/100f,29,color("#4DBB75"),5);text("徐太阳  "+hp,22,53,15,Color.WHITE);text(chapters[chapter],W*.39f,28,18,color("#E8D39C"));}
    void controls(){round(16,H*.84f,82,H*.98f,0xCCFFFFFF,13);text("移动",30,H*.93f,18,color("#17212A"));round(W*.67f,H*.84f,W*.77f,H*.98f,0xCCFFFFFF,13);text("攻击",W*.685f,H*.93f,18,color("#17212A"));round(W*.79f,H*.84f,W*.89f,H*.98f,0xCCFFFFFF,13);text("武器",W*.805f,H*.93f,18,color("#17212A"));round(W*.91f,H*.84f,W*.99f,H*.98f,0xCCFFFFFF,13);text("闪避",W*.92f,H*.93f,16,color("#17212A"));}
    void dialogue(){round(W*.08f,H*.70f,W*.92f,H*.84f,0xE8172028,12);String[] a=message.split("\n");for(int i=0;i<a.length;i++)text(a[i],W*.11f,H*(.755f+i*.045f),17,Color.WHITE);text("点击继续",W*.82f,H*.88f,14,color("#F0D18C"));}
    @Override protected void onDraw(Canvas cv){super.onDraw(cv);c=cv;W=getWidth();H=getHeight();cave();
      if(scene==0){text("徐太阳与香香",W*.27f,H*.25f,36,color("#F0D18C"));text("幽冥龙墓",W*.39f,H*.34f,25,Color.WHITE);person(.40f,.75f,1.3f,color("#315A72"),false,false);person(.60f,.75f,1.1f,color("#A84E68"),true,false);round(W*.38f,H*.84f,W*.62f,H*.95f,color("#E8D39C"),12);text("进入古墓",W*.43f,H*.915f,21,color("#1B2529"));return;}
      hud();person(heroX,heroY,1.15f,color("#315A72"),false,false);person(.48f,.70f,.95f,color("#A84E68"),true,false);
      if(scene==1){text("探索中 · 寻找机关入口",W*.34f,H*.14f,19,Color.WHITE);round(W*.72f,H*.38f,W*.86f,H*.60f,color("#6A5940"),8);text("石门",W*.755f,H*.52f,17,Color.WHITE);dialogue();}
      if(scene==2){person(enemyX,.72f,1.15f,color("#693D38"),false,true);text("黄一城的守墓人",W*.61f,H*.16f,17,color("#F3B4A2"));round(W*.69f,H*.22f,W*.93f,H*.245f,0xCC000000,5);round(W*.695f,H*.225f,W*.695f+W*.23f*enemyHp/100f,H*.24f,color("#D64C42"),4);text(weapon==0?"古剑":"破甲弩",W*.12f,H*.16f,17,color("#F0D18C"));controls();}
      if(scene==3){text("章节完成",W*.39f,H*.30f,38,color("#F0D18C"));text("香香：我们拿到铜印了。",W*.27f,H*.48f,21,Color.WHITE);text("徐太阳：黄一城还在更深处。",W*.25f,H*.56f,21,Color.WHITE);round(W*.38f,H*.72f,W*.62f,H*.85f,color("#E8D39C"),12);text("继续深入",W*.43f,H*.81f,20,color("#1B2529"));}
      if(scene==4){text("幽冥龙墓 · 第一阶段结束",W*.22f,H*.32f,34,color("#F0D18C"));text("黄一城的真正计划仍未揭晓。",W*.26f,H*.50f,22,Color.WHITE);text("点击重新开始",W*.40f,H*.78f,20,color("#F0D18C"));}
    }
    @Override public boolean onTouchEvent(android.view.MotionEvent e){if(e.getAction()!=MotionEvent.ACTION_DOWN)return true;float x=e.getX(),y=e.getY();
      if(scene==0){scene=1;message=dialogue[0];say("香香：徐太阳，地图上的标记就在这座山下面。徐太阳：先找到入口。");}
      else if(scene==1){if(y>H*.68f){scene=2;say("前方发现黄一城的守墓人。徐太阳，准备战斗！");}else{heroX=Math.min(.58f,heroX+.06f);message="香香：机关在石门右侧，仔细找找。";}}
      else if(scene==2){if(x<W*.25f){heroX=Math.min(.55f,heroX+.07f);message="徐太阳：向前推进！";}
        else if(x>W*.90f){heroX=Math.max(.12f,heroX-.10f);message="徐太阳：侧身闪避！";}
        else if(x>W*.78f){weapon=1-weapon;message=weapon==0?"徐太阳：切换古剑。":"徐太阳：切换破甲弩。";}
        else if(Math.abs(heroX-enemyX)<.45f){enemyHp-=weapon==0?28:18;message=weapon==0?"徐太阳：古剑连斩！":"徐太阳：弩箭命中！";say(message);}
        else{message="香香：再靠近一点，我帮你观察敌人的动作。";}
        if(enemyHp<=0){scene=3;say("香香：守墓人倒下了，我们拿到了铜印。");}}
      else if(scene==3){chapter++;if(chapter>=chapters.length){scene=4;}else{scene=1;hp=100;enemyHp=100;heroX=.22f;message=dialogue[chapter];say(message);}}
      else{scene=0;chapter=0;hp=100;enemyHp=100;heroX=.22f;}
      invalidate();return true;
    }
  }
}