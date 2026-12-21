package com.dongjiang.village;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.content.*;
import android.speech.tts.TextToSpeech;
import java.util.Locale;

public class MainActivity extends Activity {
    StoryView game;
    TextToSpeech voice;
    boolean voiceReady=false;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(13,20,37));
        getWindow().setNavigationBarColor(Color.rgb(13,20,37));
        voice = new TextToSpeech(this, status -> { if(status==TextToSpeech.SUCCESS) { voiceReady=true; voice.setLanguage(Locale.SIMPLIFIED_CHINESE); voice.setSpeechRate(0.96f); if(game!=null) game.speak(); } });
        game = new StoryView(this);
        setContentView(game);
        if(voiceReady) game.speak();
    }
    @Override protected void onPause(){ super.onPause(); if(game!=null) game.save(); }
    @Override protected void onDestroy(){ if(voice!=null){voice.stop();voice.shutdown();} super.onDestroy(); }

    class StoryView extends View {
        Paint p=new Paint(3); Canvas c; float sx,sy;
        int chapter=0, trust=0, courage=0, energy=5, page=0;
        boolean journal=false, muted=false;
        String speaker="徐太阳", line="新学期第一天，我终于来到了大觉寺。听说这里藏着一个没人愿意提起的秘密。";
        String[] options={"走进教室，先和同学打招呼","去校园里找香香","直接去办公室向黄医生报到"};
        String location="大觉寺 · 校门";
        int accent=0xffd7ad78;
        StoryView(Context x){super(x);setLayerType(View.LAYER_TYPE_SOFTWARE,null);load();}
        void load(){android.content.SharedPreferences s=getSharedPreferences("dajuesi_save",0);chapter=s.getInt("chapter",0);trust=s.getInt("trust",0);courage=s.getInt("courage",0);energy=s.getInt("energy",5);page=s.getInt("page",0);setBeat();}
        void save(){getSharedPreferences("dajuesi_save",0).edit().putInt("chapter",chapter).putInt("trust",trust).putInt("courage",courage).putInt("energy",energy).putInt("page",page).apply();}
        String[] speakers={"徐太阳","燕","文杰","罗宾","香香","徐太阳","黄医生","香香","燕","文杰","罗宾","徐太阳","香香","黄医生","徐太阳","燕","文杰","罗宾","香香","徐太阳"};
        String[] lines={
        "新学期第一天，我终于来到了大觉寺。校门旁的旧钟慢了七分钟，门卫说这座学校从来不准时。",
        "你就是徐太阳吧？我是燕。你的座位在靠窗那边，不过今天大家都在讨论一件怪事。",
        "昨天整理旧教室时，我们发现一张没有署名的借书单。上面写着你的名字，日期却是十年前。",
        "我查过图书室的登记册，那一页被人撕掉了。奇怪的是，撕页边缘还有新鲜的墨水。",
        "徐太阳！先别急着翻那些东西。我叫香香，我知道旧图书室的钥匙放在哪里。",
        "我明明第一次来这里，为什么旧记录上会出现我的名字？这件事一定有人能解释。",
        "徐太阳，开学第一天就四处打听旧档案？先把课本放下，来办公室一趟。",
        "黄医生平时不会主动提旧图书室。太阳，你先别顶撞他，我们把线索弄清楚再说。",
        "我听见办公室里有人提到东江村。放学后我们去老街问问那位修钟的老爷爷吧。",
        "老街钟表铺的老板说，十年前有个学生也叫徐太阳，曾经把一本蓝色日记交给学校保管。",
        "等等，蓝色日记的封面上有大觉寺的校徽。它不在档案室，而是在河边旧仓库附近。",
        "天快黑了。我们分头找线索，但谁也不要单独行动。香香，你和我一起去仓库。",
        "这里有一张合照。照片里的人和我们很像，可背面写着：不要相信值日记录。",
        "你们不应该来这里。那本记录牵涉到很多年前的误会，把它交给我，我会解释。",
        "黄医生，你一直说是误会，却从来没有告诉我们当年究竟发生了什么。",
        "我在记录本夹层里找到一封信。信上说，当年有人替同学承担了责任，后来却被所有人误解。",
        "我记得那天的值日安排。只要找到旧公告栏上的名单，就能知道谁说了谎。",
        "名单最后一行被水浸过，但还能看见一个姓氏。罗宾，你能把它辨认出来吗？",
        "太阳，无论答案是什么，我们都一起面对。朋友不是只在顺利的时候才站在一起。",
        "天亮了。大觉寺的秘密终于有了线索，而徐太阳和朋友们的故事，才刚刚开始。"};
        String[][] choices={
        {"走进教室，认识新同学","去校园里找香香","先去办公室见黄医生"},
        {"问燕到底是什么怪事","先认识文杰和罗宾","暂时不追问，先上课"},
        {"拿起借书单仔细查看","把借书单交给老师","请文杰一起调查"},
        {"去找图书室登记册","询问罗宾发现了什么","先把线索告诉香香"},
        {"请香香带路","问清楚钥匙的来历","约她放学后一起调查"},
        {"去办公室问清楚","先和朋友核对日期","悄悄寻找旧照片"},
        {"认真解释自己的疑问","坚持要求查看档案","请香香和燕一起说明"},
        {"相信香香，先离开办公室","回去继续询问黄医生","请燕去打听消息"},
        {"放学后一起去老街","先回教室找文杰","去校门口查看旧钟"},
        {"追问十年前的学生","寻找蓝色日记","把消息告诉香香"},
        {"立刻前往旧仓库","先确认仓库是否安全","回学校查校徽资料"},
        {"和香香一起进入仓库","让罗宾先观察四周","大家一起行动"},
        {"仔细查看照片背面","先收好照片再离开","寻找蓝色日记"},
        {"要求黄医生说出真相","暂时把记录交给他","请他一起看那封信"},
        {"继续追问当年的误会","先听黄医生解释","把信交给朋友们阅读"},
        {"一起寻找旧公告栏","请燕回忆当年的名单","先保护好信件"},
        {"交给罗宾辨认","请香香帮忙寻找线索","拍下名单留作证据"},
        {"把真相告诉所有朋友","先和香香单独谈谈","明天再向老师求证"},
        {"感谢大家并继续调查","回到大觉寺整理线索","保存进度，稍后继续"},
        {"重新体验故事","继续探索东江村","保存并退出"}};
        void beat(){
            int i=Math.max(0,Math.min(chapter,lines.length-1));
            speaker=speakers[i];line=lines[i];options=choices[i];
            if(i<=5)location=i==0?"大觉寺 · 校门":i<=3?"大觉寺 · 教室":"大觉寺 · 林荫长廊";
            else if(i<=8)location="大觉寺 · 班主任办公室";
            else if(i<=11)location="东江村 · 老街与旧仓库";
            else if(i<=17)location="大觉寺 · 旧图书室";
            else location="东江村 · 河边与清晨";
        }
        void setBeat(){beat();}
        void choose(int n){
            if(chapter>=19){
                if(n==0){chapter=0;trust=0;courage=0;energy=5;page=0;}
                else if(n==1){chapter=9;}
                else {save();return;}
            }else{
                trust+=(n==0?2:n==1?1:0);courage+=(n==1?2:1);
                energy=Math.max(0,energy-1);if(energy==0)energy=5;chapter++;
            }
            page++;beat();save();invalidate();speak();
        }
        void speak(){
            if(muted||voice==null||!voiceReady)return;
            // Prefer distinct installed Chinese voice profiles; pitch/rate provide fallback differentiation.
            java.util.List<android.speech.tts.Voice> pool=new java.util.ArrayList<>();
            if(voice.getVoices()!=null) for(android.speech.tts.Voice v:voice.getVoices()){
                if(v.getLocale()!=null && v.getLocale().getLanguage().equals("zh")
                    && !v.isNetworkConnectionRequired()) pool.add(v);
            }
            String[] cast={"徐太阳","香香","燕","文杰","罗宾","黄医生"};
            int index=0;
            for(int i=0;i<cast.length;i++) if(cast[i].equals(speaker)){index=i;break;}
            if(!pool.isEmpty()){
                android.speech.tts.Voice selected=pool.get(index%pool.size());
                try{voice.setVoice(selected);}catch(Exception ignored){}
            }
            float rate=0.96f,pitch=1.0f;
            if(speaker.equals("徐太阳")){rate=0.97f;pitch=1.02f;}
            else if(speaker.equals("香香")){rate=1.02f;pitch=1.22f;}
            else if(speaker.equals("燕")){rate=1.08f;pitch=1.14f;}
            else if(speaker.equals("文杰")){rate=1.04f;pitch=0.94f;}
            else if(speaker.equals("罗宾")){rate=0.91f;pitch=0.88f;}
            else if(speaker.equals("黄医生")){rate=0.86f;pitch=0.78f;}
            voice.setSpeechRate(rate);
            voice.setPitch(pitch);
            voice.speak(speaker+"。"+line,TextToSpeech.QUEUE_FLUSH,null,"storyline");
        }
        void fill(int color){p.setColor(color);p.setStyle(Paint.Style.FILL);p.setShader(null);p.clearShadowLayer();}
        void round(float l,float t,float r,float b,float rad,int color){fill(color);c.drawRoundRect(l,t,r,b,rad,rad,p);}
        void text(String s,float x,float y,float size,int color,boolean bold){fill(color);p.setTypeface(Typeface.create("sans-serif"+(bold?"-medium":""),bold?Typeface.BOLD:Typeface.NORMAL));p.setTextSize(size);c.drawText(s,x,y,p);}
        void path(int color,float... pts){fill(color);Path q=new Path();q.moveTo(pts[0],pts[1]);for(int i=2;i<pts.length;i+=2)q.lineTo(pts[i],pts[i+1]);q.close();c.drawPath(q,p);}
        @Override protected void onDraw(Canvas canvas){
            c=canvas;sx=getWidth()/420f;sy=getHeight()/900f;c.save();c.scale(sx,sy);
            drawWorld();drawHeader();if(journal)drawJournal();else drawDialogue();c.restore();
        }
        void drawWorld(){
            int top=chapter==6?0xff111c35:chapter==4||chapter==5?0xff25364c:0xff50617a;
            int bottom=chapter==6?0xff39415c:0xffd6a98a;
            p.setShader(new LinearGradient(0,0,0,590,new int[]{top,0xff77849a,bottom},null,Shader.TileMode.CLAMP));c.drawRect(0,0,420,900,p);p.setShader(null);
            // distant ridges, atmospheric depth
            path(0xff394a62,0,430,70,280,132,390,214,250,310,400,420,300,420,570,0,570);
            path(0xff59677a,0,485,90,370,175,455,270,340,420,480,420,640,0,640);
            // architecture changes by location
            if(chapter<=3||chapter==5){
                for(int i=0;i<5;i++){float x=-20+i*94;round(x,390-(i%2)*32,x+88,565,5,0xffc8b9a6);path(0xff5b4d52,x-8,395-(i%2)*32,x+42,345-(i%2)*32,x+96,395-(i%2)*32);round(x+13,440-(i%2)*32,x+34,478-(i%2)*32,3,0xff52647b);round(x+51,440-(i%2)*32,x+72,478-(i%2)*32,3,0xff52647b);}
                round(150,290,270,510,7,0xffd8cbb7);path(0xff6e5860,135,300,210,230,285,300);round(195,410,228,510,3,0xff765b52);
                text("大觉寺",174,325,16,0xff4a4550,true);
            } else {
                for(int i=0;i<5;i++){float x=-25+i*95;round(x,420-(i%2)*25,x+95,575,5,0xffa98d7d);path(0xff594c53,x-8,425-(i%2)*25,x+43,375-(i%2)*25,x+102,425-(i%2)*25);round(x+36,465-(i%2)*25,x+58,575,2,0xff5a4c50);}
                // river ribbon
                path(0xff526f83,0,580,120,530,210,580,315,540,420,590,420,680,0,680);
            }
            // trees with soft canopy
            for(int i=0;i<7;i++){float x=18+i*66,y=390+(i%3)*28;round(x-4,y,x+5,y+100,4,0xff514b4b);fill(i%2==0?0xff455d5a:0xff59685f);p.setShadowLayer(12,0,4,0x667b8d7c);c.drawCircle(x,y-18,28,p);p.clearShadowLayer();}
            // foreground path / cinematic vignette
            path(0xff9a887b,135,535,285,535,420,900,0,900);
            path(0x33fff0d6,195,550,220,550,295,900,255,900);
            // warm floating dust
            for(int i=0;i<18;i++){float x=(i*73+chapter*19)%410,y=170+(i*47)%380;fill(0x55fff0c7);c.drawCircle(x,y,1.5f+(i%3),p);}
            // main character stage, different pose / mood
            drawPerson(210,430,0,chapter==3?2:chapter==6?1:0);
            if(chapter==2||chapter==6)drawPerson(320,455,1,1);
            if(chapter==1||chapter==4)drawPerson(320,455,2,0);
            if(chapter==3)drawPerson(320,450,3,2);
            if(chapter==5)drawPerson(320,455,4,1);
            // cinematic lower fade
            p.setShader(new LinearGradient(0,520,0,760,0x0010192d,0xee10192d,Shader.TileMode.CLAMP));c.drawRect(0,520,420,760,p);p.setShader(null);
        }
        void drawPerson(float x,float y,int who,int mood){
            // portrait-like full figure, custom silhouette and palette per cast
            int hair=who==1?0xff4a304a:who==2?0xff3c3540:who==3?0xff554338:who==4?0xff292c3a:0xff29354b;
            int coat=who==1?0xffbd8197:who==2?0xff627f83:who==3?0xff756d83:who==4?0xff52606b:0xff536b91;
            fill(0x330c1425);c.drawOval(new RectF(x-46,y+135,x+48,y+153),p);
            fill(0xffe6c9b3);round(x-11,y+42,x+12,y+76,8,0xffe6c9b3);
            path(coat,x-18,y+65,x-43,y+95,x-52,y+158,x+52,y+158,x+43,y+95,x+18,y+65);
            fill(0xfff0d9c9);c.drawOval(new RectF(x-31,y-42,x+31,y+50),p);
            fill(hair);c.drawOval(new RectF(x-34,y-53,x+34,y+25),p);
            fill(0xfff0d9c9);c.drawOval(new RectF(x-28,y-34,x+28,y+48),p);
            path(hair,x-31,y-6,x-34,y-44,x-12,y-57,x+21,y-51,x+34,y-24,x+20,y-31,x+5,y-17,x-9,y-31);
            fill(0xff594957);p.setStrokeWidth(2.3f);c.drawLine(x-19,y-5,x-8,y-7,p);c.drawLine(x+8,y-7,x+19,y-5,p);
            fill(0xff39445b);c.drawOval(new RectF(x-19,y,x-8,y+12),p);c.drawOval(new RectF(x+8,y,x+19,y+12),p);
            fill(Color.WHITE);c.drawCircle(x-13,y+3,2.6f,p);c.drawCircle(x+14,y+3,2.6f,p);
            fill(0xffad6b70);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.2f);
            if(mood==2)c.drawOval(new RectF(x-5,y+25,x+5,y+35),p);else if(mood==1)c.drawLine(x-6,y+31,x+6,y+28,p);else c.drawArc(new RectF(x-7,y+25,x+7,y+37),10,160,false,p);
            p.setStyle(Paint.Style.FILL);
            if(who==1){fill(0x66e58eaa);c.drawCircle(x-22,y+20,5,p);c.drawCircle(x+22,y+20,5,p);}
        }
        void drawHeader(){
            round(18,26,402,104,20,0xb9162035);text("东 江 村   /   大 觉 寺 风 云",34,57,17,0xffffe7c8,true);text("CHAPTER  "+String.format(Locale.US,"%02d",Math.min(chapter+1,8))+"     "+location,34,82,11,0xffd5d9e2,false);
            round(25,116,395,152,14,0x99202c43);text("关系 "+trust+"     勇气 "+courage+"     精力 "+energy,43,139,12,0xffffdfb0,true);
            round(248,166,326,207,12,0xbb18233a);text(muted?"语音关":"语音开",260,192,12,Color.WHITE,true);
            round(334,166,395,207,12,0xbb18233a);text("日志",345,192,12,Color.WHITE,true);
        }
        void drawWrapped(String value,float x,float y,float maxWidth,float size,int color,int maxLines){
            fill(color);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));
            StringBuilder row=new StringBuilder();int count=0;
            for(int i=0;i<value.length();i++){
                char ch=value.charAt(i);String candidate=row.toString()+ch;
                if(p.measureText(candidate)>maxWidth && row.length()>0){
                    c.drawText(row.toString(),x,y+count*(size+7),p);count++;row.setLength(0);
                    if(count>=maxLines-1){break;}
                }
                row.append(ch);
            }
            if(count<maxLines)c.drawText(row.toString(),x,y+count*(size+7),p);
        }
        void drawDialogue(){
            round(18,625,402,880,24,0xf0142036);
            round(34,646,151,680,12,0xffd6ad7c);text(speaker,47,669,15,0xff263044,true);
            drawWrapped(line,37,708,345,13,0xfff5f0e9,3);
            text("选择你的回应：",37,759,12,0xffc9d4e4,true);
            for(int i=0;i<3;i++){float y=774+i*32;round(34,y,386,y+29,9,0xff34445e);text((i+1)+"",44,y+19,10,0xffffdfb0,true);drawWrapped(options[i],62,y+13,310,10,0xfff5e8d5,2);}
            text("触碰选项推进剧情   ·   自动保存",37,873,10,0xff9caec5,false);
        }
        void drawJournal(){
            round(18,620,402,880,24,0xf0142036);text("故事档案 / 人物关系",36,660,20,0xffffdfb0,true);
            text("徐太阳：大觉寺的新生，正在寻找旧记录的秘密。",36,705,12,Color.WHITE,false);
            text("香香：可靠的朋友，愿意陪太阳一起面对难题。",36,737,12,Color.WHITE,false);
            text("燕、文杰、罗宾：同班伙伴，各自掌握不同线索。",36,769,12,Color.WHITE,false);
            text("黄医生：班主任，态度严厉，似乎隐瞒着往事。",36,801,12,Color.WHITE,false);
            text("当前关系 "+trust+"   勇气 "+courage+"   已作选择 "+page,36,843,12,0xffffdfb0,true);
            round(280,830,384,866,10,0xff9b7894);text("返回故事",292,853,11,Color.WHITE,true);
        }
        @Override public boolean onTouchEvent(android.view.MotionEvent e){
            if(e.getAction()!=MotionEvent.ACTION_UP)return true;
            float x=e.getX()/sx,y=e.getY()/sy;
            if(y>160&&y<220&&x>240&&x<=330){if(muted){muted=false;speak();}else{speak();}invalidate();return true;}
            if(y>160&&y<220&&x>330){journal=!journal;invalidate();return true;}
            if(journal){journal=false;invalidate();return true;}
            if(y>=770&&y<=875){int n=Math.min(2,Math.max(0,(int)((y-774)/32)));choose(n);}
            else if(y>620){choose(0);}
            return true;
        }
    }
}
