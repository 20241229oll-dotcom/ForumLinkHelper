package com.dongjiang.village;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.widget.Toast;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(17,25,48));
        getWindow().setNavigationBarColor(Color.rgb(17,25,48));
        setContentView(new VillageView(this));
    }

    static class VillageView extends View {
        Paint p=new Paint(3); int scene=0, mood=0, hp=100, power=3;
        String[] lines={"徐太阳：这里就是东江村？总觉得有什么东西在呼唤我。",
          "香香：太阳！小心，村口出现了奇怪的能量波动！",
          "徐太阳：别怕，我会保护大家。梦幻之力——觉醒！",
          "华新春：哼，想阻止我？先通过我的试炼再说！"};
        String[] names={"徐太阳","香香","徐太阳","华新春"};
        int[] moods={0,1,2,3};
        VillageView(android.content.Context c){super(c);setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
        void paint(int color){p.setColor(color);p.setStyle(Paint.Style.FILL);p.setShader(null);}
        void rr(Canvas c,float l,float t,float r,float b,float rad,int color){paint(color);c.drawRoundRect(l,t,r,b,rad,rad,p);}
        void txt(Canvas c,String s,float x,float y,float size,int color){paint(color);p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));p.setTextSize(size);c.drawText(s,x,y,p);}
        protected void onDraw(Canvas c){
            float w=getWidth(),h=getHeight(); c.save(); c.scale(w/420f,h/820f);
            // dusk sky and layered mountain landscape
            p.setShader(new LinearGradient(0,0,0,520,new int[]{0xff182b55,0xff596b91,0xffe9a77f},null,Shader.TileMode.CLAMP));c.drawRect(0,0,420,560,p);p.setShader(null);
            paint(0xff293d62);Path m=new Path();m.moveTo(0,430);m.lineTo(65,260);m.lineTo(125,390);m.lineTo(220,230);m.lineTo(330,405);m.lineTo(390,290);m.lineTo(420,360);m.lineTo(420,570);m.lineTo(0,570);m.close();c.drawPath(m,p);
            paint(0xff425d70);Path hill=new Path();hill.moveTo(0,475);hill.quadTo(160,340,420,470);hill.lineTo(420,600);hill.lineTo(0,600);hill.close();c.drawPath(hill,p);
            // village houses
            for(int i=0;i<4;i++){float x=i*118-18;rr(c,x,405-(i%2)*30,x+92,520,5,0xff34465b);paint(0xff8b5660);Path roof=new Path();roof.moveTo(x-8,410-(i%2)*30);roof.lineTo(x+45,365-(i%2)*30);roof.lineTo(x+100,410-(i%2)*30);roof.close();c.drawPath(roof,p);rr(c,x+34,450-(i%2)*30,x+57,520,3,0xffffc98d);}
            // lanterns
            for(int i=0;i<5;i++){float x=35+i*88;paint(0xffffd28c);p.setShadowLayer(18,0,0,0xffffb65c);c.drawCircle(x,330+(i%2)*35,5,p);p.clearShadowLayer();paint(0xfff7c878);c.drawLine(x,300+(i%2)*35,x,325+(i%2)*35,p);}
            // foreground path
            paint(0xff29374b);Path road=new Path();road.moveTo(155,475);road.lineTo(265,475);road.lineTo(420,820);road.lineTo(0,820);road.close();c.drawPath(road,p);
            paint(0xff46556a);Path glint=new Path();glint.moveTo(200,480);glint.lineTo(220,480);glint.lineTo(300,820);glint.lineTo(255,820);glint.close();c.drawPath(glint,p);
            // character stage card
            rr(c,16,34,404,91,18,0x99303c61);txt(c,"东 江 村   ·   梦 幻 纪 元",30,68,18,0xffffe6c2);txt(c,"章节 01  /  村口的异光",30,111,13,0xffe4e9f6);
            // anime character portrait in center
            drawCharacter(c,210,360,scene==1?1:scene==3?3:scene==2?2:0);
            // HUD
            rr(c,18,590,402,804,24,0xee111b32);
            txt(c,names[scene%4],34,620,17,0xffffd99b);
            txt(c,lines[scene%4],34,651,14,Color.WHITE);
            rr(c,34,670,386,678,4,0xff34415c);rr(c,34,670,34+352*hp/100f,678,4,0xffe66f83);
            txt(c,"生命 "+hp+"%",34,700,11,0xffcbd7ee);txt(c,"梦幻之力 "+power,300,700,11,0xffffd99b);
            // controls
            button(c,24,724,118,780,"继续",0xffdb9c70);
            button(c,151,724,245,780,"技能",0xff8c80cb);
            button(c,254,724,396,780,"行动 / 驾驶",0xff5c9da6);
            c.restore();
        }
        void button(Canvas c,float l,float t,float r,float b,String s,int col){rr(c,l,t,r,b,16,0xfff5e7d6);rr(c,l+2,t+2,r-2,b-2,14,col);txt(c,s,l+15,t+35,14,Color.WHITE);}
        void drawCharacter(Canvas c,float x,float y,int expression){
            // soft aura
            paint(0x447bd8ff);p.setShadowLayer(30,0,0,0xff8bdfff);c.drawCircle(x,y-40,112,p);p.clearShadowLayer();
            // hair behind head
            paint(0xff26324e);RectF hair=new RectF(x-73,y-153,x+73,y+48);c.drawOval(hair,p);
            // neck and clothes
            paint(0xffffd5c8);rr(c,x-19,y+34,x+20,y+88,10,0xffffd5c8);
            paint(0xffe9edf7);Path shirt=new Path();shirt.moveTo(x-22,y+66);shirt.lineTo(x-65,y+100);shirt.lineTo(x-80,y+188);shirt.lineTo(x+80,y+188);shirt.lineTo(x+65,y+100);shirt.lineTo(x+22,y+66);shirt.close();c.drawPath(shirt,p);
            paint(0xff5d78a8);Path jacket=new Path();jacket.moveTo(x-23,y+68);jacket.lineTo(x-60,y+105);jacket.lineTo(x-35,y+185);jacket.lineTo(x,y+122);jacket.lineTo(x+35,y+185);jacket.lineTo(x+60,y+105);jacket.lineTo(x+23,y+68);jacket.close();c.drawPath(jacket,p);
            // face
            paint(0xffffddcf);RectF face=new RectF(x-53,y-127,x+53,y+42);c.drawOval(face,p);
            // fringe
            paint(0xff303b5b);Path fringe=new Path();fringe.moveTo(x-55,y-75);fringe.quadTo(x-68,y-162,x-3,y-157);fringe.quadTo(x+67,y-164,x+57,y-76);fringe.quadTo(x+25,y-108,x+8,y-88);fringe.quadTo(x-7,y-124,x-23,y-91);fringe.quadTo(x-39,y-70,x-55,y-75);fringe.close();c.drawPath(fringe,p);
            // expressive eyes, brows
            paint(0xff35405b);p.setStrokeWidth(3);c.drawLine(x-35,y-64,x-15,y-68,p);c.drawLine(x+15,y-68,x+35,y-64,p);
            paint(0xff354c70);c.drawOval(new RectF(x-34,y-57,x-12,y-31),p);c.drawOval(new RectF(x+12,y-57,x+34,y-31),p);
            paint(0xff101a32);c.drawCircle(x-23,y-43,8,p);c.drawCircle(x+23,y-43,8,p);
            paint(Color.WHITE);c.drawCircle(x-26,y-48,3,p);c.drawCircle(x+20,y-48,3,p);
            // mouth varies with dialogue emotion
            paint(0xffb85f70);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);
            if(expression==1)c.drawOval(new RectF(x-8,y+2,x+8,y+16),p);
            else if(expression==3)c.drawLine(x-9,y+10,x+9,y+10,p);
            else {RectF smile=new RectF(x-11,y+1,x+11,y+18);c.drawArc(smile,10,160,false,p);}
            p.setStyle(Paint.Style.FILL);
            // blush
            paint(0x55ef8294);c.drawOval(new RectF(x-47,y-10,x-29,y+1),p);c.drawOval(new RectF(x+29,y-10,x+47,y+1),p);
            // hair highlights
            paint(0xff7186b2);p.setStrokeWidth(3);p.setStyle(Paint.Style.STROKE);c.drawArc(new RectF(x-45,y-145,x+42,y-72),195,95,false,p);p.setStyle(Paint.Style.FILL);
            // role label
            rr(c,x-52,y+205,x+52,y+232,12,0xcc18233d);txt(c,scene==1?"香香":scene==3?"华新春":"徐太阳",x-35,y+224,13,0xffffe4b5);
        }
        @Override public boolean onTouchEvent(android.view.MotionEvent e){
            if(e.getAction()!=MotionEvent.ACTION_UP)return true;
            float x=e.getX()*420/getWidth(),y=e.getY()*820/getHeight();
            if(y>715&&x<145){scene=(scene+1)%4;mood=scene;invalidate();}
            else if(y>715&&x<250){power=Math.min(9,power+1);hp=Math.max(10,hp-3);scene=2;invalidate();}
            else if(y>715){hp=Math.max(0,hp-8);scene=3;invalidate();Toast.makeText(getContext(),"行动模式：东江村街道探索",Toast.LENGTH_SHORT).show();}
            else {scene=(scene+1)%4;invalidate();}
            return true;
        }
    }
}