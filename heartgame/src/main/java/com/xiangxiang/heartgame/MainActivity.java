package com.xiangxiang.heartgame;
import android.app.Activity; import android.os.Bundle; import android.view.*; import android.graphics.*; import android.speech.tts.TextToSpeech; import java.util.Locale;
public class MainActivity extends Activity {
 StoryView view; public void onCreate(Bundle b){super.onCreate(b);getWindow().getDecorView().setSystemUiVisibility(5894|1024|512);view=new StoryView();setContentView(view);} protected void onDestroy(){view.close();super.onDestroy();}
 class StoryView extends View {
 Paint p=new Paint(3); TextToSpeech tts; int affection=25,scene=0; String msg="香香：徐泰阳，今天要一起去校园走走吗？";
 String[] lines={"香香：徐泰阳，今天要一起去校园走走吗？","徐泰阳：当然，我想和你一起看看校园的樱花。","香香：谢谢你一直陪着我。我们去海边看日落吧。","黄心春：这份邀请背后，似乎藏着一个秘密……"};
 StoryView(){super(MainActivity.this);setLayerType(View.LAYER_TYPE_SOFTWARE,null);tts=new TextToSpeech(MainActivity.this,s->{if(s==TextToSpeech.SUCCESS){tts.setLanguage(Locale.SIMPLIFIED_CHINESE);say("欢迎来到心动香香。与香香和朋友们聊天，约会，选择你的故事。");}});}
 void say(String s){if(tts!=null)tts.speak(s,TextToSpeech.QUEUE_FLUSH,null,"heart");} void close(){if(tts!=null){tts.stop();tts.shutdown();}}
 void text(Canvas c,String s,float x,float y,int z,int color){p.setColor(color);p.setTextSize(z);p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));c.drawText(s,x,y,p);}
 void button(Canvas c,float l,float t,float r,float b,String s){p.setColor(0xFFFCE4F0);c.drawRoundRect(l,t,r,b,18,18,p);text(c,s,l+15,b-17,20,0xFF783B64);}
 protected void onDraw(Canvas c){float w=getWidth(),h=getHeight();p.setShader(new LinearGradient(0,0,w,h,0xFFFFD9EA,0xFFB8C9F5,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);p.setShader(null);
 text(c,"心动香香",w*.39f,55,38,0xFF873D70);text(c,"校园 · 豪宅 · 商场 · 海边 · 城市夜景",w*.23f,90,18,0xFF65405F);
 p.setColor(0xFFFFD2B9);c.drawCircle(w*.35f,h*.39f,48,p);p.setColor(0xFF713B61);c.drawArc(w*.35f-49,h*.39f-55,w*.35f+49,h*.39f+40,180,180,false,p);p.setColor(0xFFE66FA5);c.drawRoundRect(w*.35f-48,h*.39f+45,w*.35f+48,h*.70f,25,25,p);
 p.setColor(0xFFFFD2B9);c.drawCircle(w*.67f,h*.39f,48,p);p.setColor(0xFF342E54);c.drawArc(w*.67f-49,h*.39f-55,w*.67f+49,h*.39f+40,180,180,false,p);p.setColor(0xFF5275B9);c.drawRoundRect(w*.67f-48,h*.39f+45,w*.67f+48,h*.70f,25,25,p);
 text(c,"香香",w*.32f,h*.75f,22,0xFF7A315F);text(c,"徐泰阳",w*.63f,h*.75f,22,0xFF303A70);
 p.setColor(0xDD35243F);c.drawRoundRect(w*.08f,h*.77f,w*.92f,h*.91f,18,18,p);text(c,msg,w*.11f,h*.84f,20,0xFFFFFFFF);text(c,"香香好感度："+affection+"%",w*.10f,h*.96f,18,0xFF6D315C);
 button(c,w*.05f,h*.10f,w*.28f,h*.20f,"聊天");button(c,w*.34f,h*.10f,w*.57f,h*.20f,"校园约会");button(c,w*.63f,h*.10f,w*.95f,h*.20f,"送礼物");
 button(c,w*.12f,h*.985f,w*.42f,h*1.10f,"温柔回应");button(c,w*.56f,h*.985f,w*.86f,h*1.10f,"追问真相");}
 public boolean onTouchEvent(android.view.MotionEvent e){if(e.getAction()==MotionEvent.ACTION_UP){float x=e.getX(),y=e.getY(),w=getWidth(),h=getHeight();
 if(y<h*.22f&&x<w*.30f){msg=lines[(scene++)%lines.length];say(msg);}else if(y<h*.22f&&x<w*.60f){affection=Math.min(100,affection+12);msg="香香：和你一起约会，我很开心！好感度上升。";say(msg);}else if(y<h*.22f){affection=Math.min(100,affection+8);msg="香香收到礼物：谢谢你！";say(msg);}else if(y>h*.94f&&x<w*.5f){affection=Math.min(100,affection+10);msg="徐泰阳：我会尊重你的选择，一直支持你。";say(msg);}else if(y>h*.94f){msg="香香：黄心春最近行为古怪，我们去调查吧。";say(msg);}else{msg=lines[(scene++)%lines.length];say(msg);}invalidate();return true;}return true;}
 }
}
