package com.forumlinkhelper;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.graphics.*;
import android.view.*;
import android.speech.tts.TextToSpeech;
import android.media.*;
import java.util.Locale;

public class MainActivity extends Activity {
  Game game;
  @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().getDecorView().setSystemUiVisibility(5894|1024|512);game=new Game(this);setContentView(game);}
  @Override protected void onPause(){super.onPause();if(game!=null)game.stop();}
  @Override protected void onResume(){super.onResume();if(game!=null)game.start();}
  @Override protected void onDestroy(){if(game!=null)game.close();super.onDestroy();}

  static class Game extends View {
    Paint p=new Paint(3); TextToSpeech tts; ToneGenerator tone; long last=0; int page=0,chapter=0,hp=100,bossHp=100,energy=0,choice=0;
    float heroX=.27f,bossX=.76f; boolean left,right,hit,jump; String line="香香：太阳，我会帮你查清真相。";
    final String[] chapters={
      "香香发现黄心春的骗局，却被许永平骗走证据。徐泰阳必须救回香香。",
      "霸道总裁潘永杰突然出现，声称要带走香香；白旭东也加入争夺。有人暗中帮助太阳，有人设局欺负太阳。",
      "黄心春操纵众人反目。太阳要揭穿骗局、救回香香，并面对最后的强敌。"
    };
    Game(Context c){super(c);setLayerType(View.LAYER_TYPE_SOFTWARE,null);tone=new ToneGenerator(AudioManager.STREAM_MUSIC,65);tts=new TextToSpeech(c,s->{if(s==TextToSpeech.SUCCESS){tts.setLanguage(Locale.CHINESE);tts.setSpeechRate(1f);speak("徐泰阳：六界能量战争，六界能量战争。香香会帮助徐泰阳，但这场感情与阴谋的风暴才刚刚开始。");}});}
    void speak(String s){if(tts!=null)tts.speak(s,TextToSpeech.QUEUE_FLUSH,null,"story");}
    void start(){postInvalidate();} void stop(){} void close(){if(tts!=null){tts.stop();tts.shutdown();}if(tone!=null)tone.release();}
    void sound(){if(tone!=null)tone.startTone(ToneGenerator.TONE_PROP_ACK,90);}
    int col(String s){return Color.parseColor(s);}
    void fill(int color){p.setColor(color);p.setStyle(Paint.Style.FILL);}
    void rect(float l,float t,float r,float b,int color){fill(color);c.drawRect(l,t,r,b,p);}
    void round(float l,float t,float r,float b,int color,float rad){fill(color);c.drawRoundRect(l,t,r,b,rad,rad,p);}
    void txt(String s,float x,float y,int size,int color){fill(color);p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));p.setTextSize(size);c.drawText(s,x,y,p);}
    Canvas c; float W,H;
    @Override protected void onDraw(Canvas cv){super.onDraw(cv);c=cv;W=getWidth();H=getHeight();if(page==0)cover();else if(page==1)story();else if(page==2)fight();else if(page==3)chapterWin();else if(page==4)ending();else failed();}
    void background(){
      p.setShader(new LinearGradient(0,0,0,H,col("#17152F"),col("#B65D8E"),Shader.TileMode.CLAMP));c.drawRect(0,0,W,H,p);p.setShader(null);
      // perspective arena
      Path far=new Path();far.moveTo(W*.12f,H*.46f);far.lineTo(W*.88f,H*.46f);far.lineTo(W,H*.83f);far.lineTo(0,H*.83f);far.close();fill(col("#55456F"));c.drawPath(far,p);
      for(int i=0;i<7;i++){float y=H*(.49f+i*.048f);p.setColor(0x447FEAFF);p.setStrokeWidth(1+i*.3f);c.drawLine(W*.08f,y,W*.92f,y,p);}
      for(int i=0;i<9;i++){float x=W*(.12f+i*.095f);p.setColor(0x557FEAFF);c.drawLine(W*.5f,H*.46f,x,H*.83f,p);}
      rect(0,H*.83f,W,H,col("#252238"));
      // city skyline
      for(int i=0;i<11;i++){float x=i*W/10f;float bh=H*(.12f+(i%4)*.035f);round(x,H*.46f-bh,x+W*.07f,H*.47f,col("#302A50"),4);}
      fill(col("#FFD0E4"));for(int i=0;i<22;i++)c.drawCircle((i*83)%W,(i*37)%(int)(H*.45f),2,p);
    }
    void person(float x,float base,float scale,int coat,int hair,boolean girl,boolean boss){
      c.save();c.translate(x,base);c.scale(scale,scale);
      // cast shadow / feet
      fill(0x55000000);c.drawOval(-37,0,40,12,p);
      round(-25,-80, -4,-8,col("#202035"),8);round(5,-80,26,-8,col("#202035"),8);
      round(-34,-155,34,-68,coat,18);
      fill(col("#EBC0A8"));c.drawCircle(0,-174,25,p);
      fill(hair);Path h=new Path();h.moveTo(-26,-178);h.lineTo(-22,-207);h.lineTo(-5,-196);h.lineTo(13,-210);h.lineTo(27,-184);h.lineTo(20,-164);h.lineTo(-24,-164);h.close();c.drawPath(h,p);
      fill(col("#30243A"));c.drawCircle(-8,-174,2.5f,p);c.drawCircle(9,-174,2.5f,p);
      if(girl){fill(col("#F5B7D0"));c.drawCircle(-24,-198,15,p);c.drawCircle(24,-198,15,p);}
      if(boss){fill(col("#E8D18A"));c.drawRect(-20,-149,20,-144,p);round(28,-144,48,-130,col("#C4A9FF"),5);}
      c.restore();
    }
    void cover(){background();txt("徐泰阳：六界能量战争",W*.29f,H*.24f,58,Color.WHITE);txt("六界能量战争",W*.34f,H*.34f,38,col("#FFD77D"));person(W*.42f,H*.78f,1.35f,col("#2865A8"),col("#171526"),false,false);person(W*.62f,H*.78f,1.12f,col("#E65C9A"),col("#69304F"),true,false);round(W*.35f,H*.84f,W*.65f,H*.95f,col("#FFE2F0"),16);txt("开始故事",W*.42f,H*.91f,24,col("#39233E"));txt("3D透视舞台 · 剧情格斗 · 多角色关系",W*.20f,H*.99f,17,Color.WHITE);}
    void story(){background();txt("第 "+(chapter+1)+" 章  "+(chapter==0?"谎言与约定":chapter==1?"霸总争夺战":"真相觉醒"),W*.16f,H*.16f,32,col("#FFE08A"));person(W*.32f,H*.72f,1.1f,col("#2865A8"),col("#171526"),false,false);person(W*.68f,H*.72f,1.05f,col("#E65C9A"),col("#69304F"),true,false);round(W*.10f,H*.77f,W*.90f,H*.92f,0xDD17152D,14);txt(chapters[chapter],W*.13f,H*.83f,20,Color.WHITE);txt("点击继续",W*.43f,H*.96f,19,col("#FFE08A"));}
    void fight(){background();person(heroX*W,H*.83f,1.12f,col("#2865A8"),col("#171526"),false,false);person(bossX*W,H*.83f,1.12f,col("#4B263A"),col("#171526"),false,true);
      person(W*.86f,H*.72f,.58f,col("#E65C9A"),col("#69304F"),true,false);
      round(18,15,W*.30f,39,0xBB11101F,10);round(23,20,23+(W*.25f)*hp/100f,34,col("#FF527D"),8);txt("徐泰阳 "+hp,25,60,16,Color.WHITE);
      round(W*.70f,15,W-18,39,0xBB11101F,10);round(W*.705f,20,W*.705f+(W*.285f)*bossHp/100f,34,col("#FFB64E"),8);txt("对手 "+bossHp,W*.72f,60,16,Color.WHITE);
      txt(line,W*.24f,H*.16f,18,Color.WHITE);
      round(15,H*.85f,85,H*.98f,0xDDFFFFFF,15);txt("◀",37,H*.94f,27,col("#25213A"));
      round(92,H*.85f,162,H*.98f,0xDDFFFFFF,15);txt("▶",115,H*.94f,27,col("#25213A"));
      round(W*.68f,H*.85f,W*.78f,H*.98f,0xDDFFFFFF,15);txt("拳击",W*.70f,H*.94f,19,col("#25213A"));
      round(W*.80f,H*.85f,W*.90f,H*.98f,0xDDFFFFFF,15);txt("技能",W*.82f,H*.94f,19,col("#25213A"));
      round(W*.92f,H*.85f,W*.99f,H*.98f,0xDDFFFFFF,15);txt("闪避",W*.925f,H*.94f,17,col("#25213A"));
    }
    void chapterWin(){background();txt("本章胜利",W*.37f,H*.28f,44,col("#FFE08A"));txt("香香：太阳，谢谢你没有放弃。",W*.23f,H*.48f,24,Color.WHITE);txt("新的阴谋正在逼近……",W*.32f,H*.59f,23,Color.WHITE);round(W*.38f,H*.73f,W*.62f,H*.86f,col("#FFE2F0"),14);txt(chapter==2?"迎接结局":"下一章",W*.44f,H*.82f,23,col("#39233E"));}
    void ending(){background();txt("真相大白",W*.36f,H*.25f,46,col("#FFE08A"));person(W*.42f,H*.72f,1.2f,col("#2865A8"),col("#171526"),false,false);person(W*.59f,H*.72f,1.1f,col("#E65C9A"),col("#69304F"),true,false);txt("徐泰阳与香香并肩面对未来。",W*.23f,H*.88f,24,Color.WHITE);txt("故事完 · 再次挑战",W*.37f,H*.96f,20,col("#FFE08A"));}
    void failed(){background();txt("挑战失败",W*.38f,H*.4f,44,Color.WHITE);txt("再试一次，揭开黄心春的阴谋！",W*.23f,H*.58f,22,col("#FFE08A"));}
    @Override public boolean onTouchEvent(android.view.MotionEvent e){float x=e.getX(),y=e.getY();if(e.getAction()==MotionEvent.ACTION_DOWN){
      if(page==0){page=1;speak("第一章，香香发现黄心春的骗局。");}
      else if(page==1){page=2;hp=100;bossHp=100;heroX=.27f;bossX=.76f;speak(chapters[chapter]);}
      else if(page==2){
        if(x<W*.18f){heroX=Math.max(.12f,heroX-.045f);}
        else if(x<W*.32f){heroX=Math.min(.55f,heroX+.045f);}
        else if(x>W*.90f){heroX=Math.max(.12f,heroX-.08f);}
        else if(x>W*.79f){energy+=35;line="徐泰阳：太阳能量波！";bossHp-=energy>=100?38:12;energy%=100;speak("太阳能量波！");sound();}
        else if(x>W*.65f){line="徐泰阳：连续拳击！";if(Math.abs(heroX-bossX)<.43f)bossHp-=22;else line="靠近敌人再攻击！";sound();}
        if(Math.abs(heroX-bossX)<.28f&&System.currentTimeMillis()-last>1200){last=System.currentTimeMillis();hp-=8;line="对手反击！";}
        if(bossHp<=0){page=3;line="";speak(chapter==0?"香香被许永平骗走了证据，但太阳救回了她。":chapter==1?"潘永杰和白旭东的真实目的逐渐浮出水面。":"黄心春的阴谋终于被揭穿。");}
        if(hp<=0)page=5;
      } else if(page==3){if(chapter<2){chapter++;page=1;}else page=4;}
      else {page=0;chapter=0;}
      invalidate();return true;
    }return true;}
  }
}