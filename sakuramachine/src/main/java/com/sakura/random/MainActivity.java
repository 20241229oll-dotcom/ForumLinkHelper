package com.sakura.random;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class MainActivity extends Activity {
    int pink=Color.rgb(224,83,151), deep=Color.rgb(120,54,105), pale=Color.rgb(255,241,248);
    String last="", mode="组合随机";
    TextView output, previous, historyView;
    LinearLayout root, modes;
    ArrayList<String> history=new ArrayList<>();
    ArrayList<String> comboBag=new ArrayList<>();
    String[] all={"大","小","单","双","大单","大双","小单","小双"};
    Random random=new Random();

    public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(255,226,240));
        getWindow().setNavigationBarColor(Color.rgb(255,226,240));
        refillComboBag();
        build();
    }
    GradientDrawable bg(int color,int radius){
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.WHITE,color});
        d.setCornerRadius(radius);
        d.setStroke(2,Color.rgb(255,190,220));
        return d;
    }
    TextView text(String s,int size,int color){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
        t.setGravity(Gravity.CENTER);return t;
    }
    LinearLayout.LayoutParams lp(int h){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,h);
        p.setMargins(0,5,0,5);return p;
    }
    void build(){
        ScrollView scroll=new ScrollView(this);
        scroll.setFillViewport(true);
        root=new LinearLayout(this);root.setOrientation(1);
        root.setPadding(18,12,18,18);
        GradientDrawable backdrop=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.rgb(255,231,243),Color.rgb(255,248,252),Color.rgb(255,225,239)});
        root.setBackground(backdrop);

        TextView title=text("🌸 樱花快3随机生成器 🌸",25,pink);
        title.setTypeface(null,Typeface.BOLD);root.addView(title,lp(54));
        TextView subtitle=text("SAKURA  ·  きらきら RANDOM",11,deep);
        root.addView(subtitle,lp(24));

        AnimeBanner banner=new AnimeBanner(this);
        LinearLayout.LayoutParams bp=lp(178);bp.setMargins(0,8,0,12);
        banner.setBackground(bg(Color.rgb(255,220,239),24));root.addView(banner,bp);

        LinearLayout resultCard=new LinearLayout(this);
        resultCard.setOrientation(1);resultCard.setPadding(12,10,12,12);
        resultCard.setBackground(bg(Color.WHITE,24));
        TextView resultTitle=text("✿  本次随机结果  ✿",17,deep);
        resultTitle.setTypeface(null,Typeface.BOLD);resultCard.addView(resultTitle,lp(32));
        output=text("等待生成",34,pink);output.setTypeface(null,Typeface.BOLD);
        resultCard.addView(output,lp(72));
        previous=text("上一局：暂无",13,deep);resultCard.addView(previous,lp(28));
        root.addView(resultCard,lp(145));

        TextView modeTitle=text("♡ 选择生成方式 ♡",17,deep);
        modeTitle.setTypeface(null,Typeface.BOLD);root.addView(modeTitle,lp(38));
        modes=new LinearLayout(this);modes.setOrientation(1);
        root.addView(modes);
        addMode("大小随机","🎲");
        addMode("单双随机","☯");
        addMode("组合随机","⭐");
        addMode("跟着上一局","🔁");

        Button go=new Button(this);go.setText("🌸  开始随机生成  🌸");
        go.setTextSize(18);go.setTextColor(Color.WHITE);go.setAllCaps(false);
        go.setTypeface(null,Typeface.BOLD);go.setBackground(bg(pink,40));
        LinearLayout.LayoutParams gp=lp(58);gp.setMargins(0,12,0,12);root.addView(go,gp);
        go.setOnClickListener(v->generate());

        LinearLayout historyCard=new LinearLayout(this);
        historyCard.setOrientation(1);historyCard.setPadding(10,8,10,10);
        historyCard.setBackground(bg(Color.WHITE,22));
        TextView historyTitle=text("🌷 最近 10 次记录",16,deep);
        historyTitle.setTypeface(null,Typeface.BOLD);historyCard.addView(historyTitle,lp(30));
        historyView=text("还没有记录",14,deep);historyView.setGravity(Gravity.CENTER);
        historyCard.addView(historyView,lp(65));root.addView(historyCard,lp(115));

        TextView note=text("大 / 小 · 单 / 双 · 大单 / 大双 / 小单 / 小双\n仅供随机娱乐，不预测真实开奖结果",11,deep);
        root.addView(note,lp(42));
        scroll.addView(root);
        setContentView(scroll);
    }
    void addMode(String m,String icon){
        Button b=new Button(this);b.setText(icon+"   "+m);b.setTextSize(15);
        b.setTextColor(m.equals(mode)?pink:deep);b.setAllCaps(false);
        b.setTypeface(null,m.equals(mode)?Typeface.BOLD:Typeface.NORMAL);
        b.setBackground(bg(Color.WHITE,28));
        LinearLayout.LayoutParams p=lp(46);p.setMargins(0,3,0,3);modes.addView(b,p);
        b.setOnClickListener(v->{mode=m;for(int i=0;i<modes.getChildCount();i++){
            Button x=(Button)modes.getChildAt(i);boolean selected=x==b;
            x.setTextColor(selected?pink:deep);
            x.setTypeface(null,selected?Typeface.BOLD:Typeface.NORMAL);
            x.setBackground(bg(selected?Color.rgb(255,226,241):Color.WHITE,28));
        }});
    }
    void refillComboBag(){
        comboBag.clear();comboBag.add("大单");comboBag.add("大双");
        comboBag.add("小单");comboBag.add("小双");Collections.shuffle(comboBag,random);
    }
    void generate(){
        String r;
        if(mode.equals("大小随机"))r=random.nextBoolean()?"大":"小";
        else if(mode.equals("单双随机"))r=random.nextBoolean()?"单":"双";
        else if(mode.equals("跟着上一局"))r=last.isEmpty()?all[random.nextInt(all.length)]:last;
        else{if(comboBag.isEmpty())refillComboBag();r=comboBag.remove(0);}
        output.setText(r);last=r;previous.setText("上一局："+r);
        history.add(0,r);if(history.size()>10)history.remove(10);
        historyView.setText(android.text.TextUtils.join("     ·     ",history));
    }

    class AnimeBanner extends View{
        Paint p=new Paint(3);
        AnimeBanner(Activity c){super(c);setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
        void oval(Canvas c,int color,float l,float t,float r,float b){
            p.setColor(color);p.setStyle(Paint.Style.FILL);c.drawOval(l,t,r,b,p);
        }
        void petal(Canvas c,float x,float y,float s,int color,float rot){
            c.save();c.rotate(rot,x,y);oval(c,color,x-s*.42f,y-s,x+s*.42f,y+s);c.restore();
        }
        protected void onDraw(Canvas c){
            super.onDraw(c);float w=getWidth(),h=getHeight();
            p.setShader(new LinearGradient(0,0,w,h,Color.rgb(255,239,249),Color.rgb(225,220,255),Shader.TileMode.CLAMP));
            c.drawRoundRect(0,0,w,h,24,24,p);p.setShader(null);
            // soft sakura scenery
            for(int i=0;i<24;i++){
                float x=(i*67%((int)w)),y=(i*41%((int)h));
                petal(c,x,y,5+(i%3)*2,Color.argb(150,255,155,205),i*23);
            }
            // anime girl's hair silhouette
            oval(c,Color.rgb(75,43,78),w*.12f,h*.05f,w*.53f,h*.95f);
            oval(c,Color.rgb(255,221,207),w*.22f,h*.22f,w*.48f,h*.77f);
            oval(c,Color.rgb(75,43,78),w*.16f,h*.08f,w*.52f,h*.43f);
            // side locks
            oval(c,Color.rgb(75,43,78),w*.13f,h*.30f,w*.24f,h*.90f);
            oval(c,Color.rgb(75,43,78),w*.45f,h*.31f,w*.55f,h*.84f);
            // fringe
            Path fringe=new Path();fringe.moveTo(w*.18f,h*.32f);fringe.quadTo(w*.29f,h*.04f,w*.39f,h*.30f);
            fringe.quadTo(w*.46f,h*.14f,w*.49f,h*.36f);fringe.quadTo(w*.34f,h*.28f,w*.18f,h*.32f);
            p.setColor(Color.rgb(91,52,91));c.drawPath(fringe,p);
            // eyes and blush
            oval(c,Color.rgb(255,157,174),w*.25f,h*.49f,w*.30f,h*.55f);
            oval(c,Color.rgb(255,157,174),w*.40f,h*.49f,w*.45f,h*.55f);
            oval(c,Color.rgb(115,66,139),w*.265f,h*.47f,w*.29f,h*.54f);
            oval(c,Color.rgb(115,66,139),w*.415f,h*.47f,w*.44f,h*.54f);
            oval(c,Color.WHITE,w*.273f,h*.48f,w*.283f,h*.495f);
            oval(c,Color.WHITE,w*.423f,h*.48f,w*.433f,h*.495f);
            oval(c,Color.rgb(255,166,183),w*.22f,h*.57f,w*.27f,h*.60f);
            oval(c,Color.rgb(255,166,183),w*.43f,h*.57f,w*.48f,h*.60f);
            // small smile
            p.setColor(Color.rgb(190,85,115));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.5f);
            c.drawArc(w*.32f,h*.57f,w*.40f,h*.65f,15,150,false,p);p.setStyle(Paint.Style.FILL);
            // pink hair bow
            p.setColor(Color.rgb(255,121,181));Path bow=new Path();
            bow.moveTo(w*.17f,h*.24f);bow.quadTo(w*.08f,h*.12f,w*.12f,h*.07f);
            bow.quadTo(w*.22f,h*.08f,w*.25f,h*.20f);bow.quadTo(w*.22f,h*.31f,w*.17f,h*.24f);
            bow.moveTo(w*.20f,h*.20f);bow.quadTo(w*.29f,h*.08f,w*.33f,h*.12f);
            bow.quadTo(w*.32f,h*.24f,w*.20f,h*.20f);c.drawPath(bow,p);
            oval(c,Color.rgb(255,205,225),w*.18f,h*.17f,w*.23f,h*.23f);
            // title on right
            p.setColor(Color.rgb(128,62,116));p.setTypeface(Typeface.create("sans-serif-rounded",Typeface.BOLD));
            p.setTextSize(21);c.drawText("樱花随机小站",w*.59f,h*.40f,p);
            p.setTextSize(13);p.setTypeface(Typeface.DEFAULT);
            c.drawText("今天也有好心情 ♡",w*.61f,h*.56f,p);
            c.drawText("きらきら · SAKURA",w*.62f,h*.68f,p);
            // tiny blossoms
            for(int i=0;i<3;i++){float x=w*(.69f+i*.10f),y=h*(.20f+(i%2)*.12f);
                for(int j=0;j<5;j++)petal(c,x+(float)Math.cos(j*1.256)*7,y+(float)Math.sin(j*1.256)*7,4,Color.rgb(255,135,190),j*72);
                oval(c,Color.rgb(255,220,110),x-2,y-2,x+2,y+2);
            }
        }
    }
}