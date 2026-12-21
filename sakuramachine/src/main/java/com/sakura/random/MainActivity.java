package com.sakura.random;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class MainActivity extends Activity {
    int pink=Color.rgb(205,65,139), ink=Color.rgb(125,62,99), pale=Color.rgb(255,239,247);
    String last="", mode="组合随机";
    TextView output, previous, historyView;
    LinearLayout root, modes;
    ArrayList<String> history=new ArrayList<>();
    ArrayList<String> comboBag=new ArrayList<>();
    String[] all={"大","小","单","双","大单","大双","小单","小双"};
    Random random=new Random();

    public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(pale);
        getWindow().setNavigationBarColor(pale);
        refillComboBag();
        build();
    }
    GradientDrawable bg(int color,int radius){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);return d;
    }
    TextView text(String s,int size,int color){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);return t;
    }
    void build(){
        root=new LinearLayout(this);root.setOrientation(1);root.setPadding(22,18,22,18);root.setBackgroundColor(pale);
        TextView title=text("🌸 樱花随机水机 🌸",25,pink);title.setTypeface(null,Typeface.BOLD);root.addView(title,new LinearLayout.LayoutParams(-1,60));
        TextView sub=text("SAKURA · RANDOM STATION",11,ink);root.addView(sub,new LinearLayout.LayoutParams(-1,28));
        TextView deco=text("♡ ｡ﾟ･ ｡ﾟ☆ ･ﾟ｡ ♡\n日本二次元 · 粉色樱花主题",16,ink);root.addView(deco,new LinearLayout.LayoutParams(-1,100));
        output=text("等待生成",34,pink);output.setTypeface(null,Typeface.BOLD);output.setBackground(bg(Color.WHITE,28));
        LinearLayout.LayoutParams op=new LinearLayout.LayoutParams(-1,150);op.setMargins(0,10,0,14);root.addView(output,op);
        previous=text("上一把：暂无",13,ink);root.addView(previous,new LinearLayout.LayoutParams(-1,36));
        modes=new LinearLayout(this);modes.setOrientation(1);root.addView(modes);
        addMode("大小随机");
        addMode("单双随机");
        addMode("组合随机");
        addMode("跟上把一样");
        Button go=new Button(this);go.setText("✿  随机生成  ✿");go.setTextSize(18);go.setTextColor(Color.WHITE);go.setBackground(bg(pink,50));
        LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(-1,58);gp.setMargins(0,14,0,8);root.addView(go,gp);go.setOnClickListener(v->generate());
        historyView=text("最近记录：暂无",14,ink);historyView.setGravity(Gravity.TOP|Gravity.CENTER_HORIZONTAL);
        root.addView(historyView,new LinearLayout.LayoutParams(-1,0,1));
        TextView note=text("结果包含：大、小、单、双、大单、大双、小单、小双\n仅供随机娱乐，不预测真实结果",11,ink);
        root.addView(note,new LinearLayout.LayoutParams(-1,42));
        setContentView(root);
    }
    void addMode(String m){
        Button b=new Button(this);b.setText(m);b.setTextSize(14);b.setTextColor(m.equals(mode)?pink:ink);b.setBackground(bg(Color.WHITE,30));
        if(m.equals(mode))b.setTypeface(null,Typeface.BOLD);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,43);p.setMargins(0,3,0,3);modes.addView(b,p);
        b.setOnClickListener(v->{mode=m;for(int i=0;i<modes.getChildCount();i++){Button x=(Button)modes.getChildAt(i);boolean selected=x==b;x.setTextColor(selected?pink:ink);x.setTypeface(null,selected?Typeface.BOLD:Typeface.NORMAL);}});
    }
    void refillComboBag(){
        comboBag.clear();
        comboBag.add("大单");comboBag.add("大双");comboBag.add("小单");comboBag.add("小双");
        Collections.shuffle(comboBag,random);
    }
    void generate(){
        String r;
        if(mode.equals("大小随机")) r=random.nextBoolean()?"大":"小";
        else if(mode.equals("单双随机")) r=random.nextBoolean()?"单":"双";
        else if(mode.equals("跟上把一样")) r=last.isEmpty()?all[random.nextInt(all.length)]:last;
        else {
            if(comboBag.isEmpty()) refillComboBag();
            r=comboBag.remove(0);
        }
        output.setText(r);
        last=r;
        previous.setText("上一把："+r);
        history.add(0,r);
        if(history.size()>10)history.remove(10);
        historyView.setText("最近记录：\n"+android.text.TextUtils.join("   ·   ",history));
    }
}