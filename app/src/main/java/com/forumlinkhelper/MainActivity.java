package com.forumlinkhelper;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.view.Gravity;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.*;
import java.net.URI;
import java.util.LinkedHashSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends Activity {
    private static final String HOME = "https://k7m2q.p8v4n6x9ra.cc:18888/forum-1.htm";
    private static final Pattern URL = Pattern.compile("(?i)https?://[^\\s\\\"'<>]+|www\\.[^\\s\\\"'<>]+");
    private EditText address;
    private WebView web;
    private LinearLayout results;
    private TextView status;
    private final LinkedHashSet<String> found = new LinkedHashSet<>();
    private SharedPreferences prefs;
    private boolean scanning;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("link_history", MODE_PRIVATE);
        buildUi();
        web.loadUrl(HOME);
    }
    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density + .5f); }
    private TextView text(String s, int size) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size);
        t.setTextColor(Color.rgb(35,35,35)); return t;
    }
    private Button button(String s, View.OnClickListener l) {
        Button b = new Button(this); b.setText(s); b.setOnClickListener(l); return b;
    }
    private void buildUi() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(1); root.setBackgroundColor(Color.WHITE);
        LinearLayout bar = new LinearLayout(this); bar.setGravity(Gravity.CENTER_VERTICAL); bar.setPadding(dp(8),dp(5),dp(8),dp(3));
        address = new EditText(this); address.setSingleLine(true); address.setText(HOME); address.setHint("输入论坛网址");
        bar.addView(address,new LinearLayout.LayoutParams(0,dp(48),1));
        bar.addView(button("打开",v->openAddress()),new LinearLayout.LayoutParams(dp(72),dp(48)));
        root.addView(bar);
        LinearLayout actions = new LinearLayout(this); actions.setPadding(dp(5),0,dp(5),0);
        actions.addView(button("提取本页",v->scan()),new LinearLayout.LayoutParams(0,dp(48),1));
        actions.addView(button("暂停",v->{scanning=false;setStatus("已暂停");}),new LinearLayout.LayoutParams(0,dp(48),1));
        actions.addView(button("清空",v->{found.clear();render();setStatus("已清空结果");}),new LinearLayout.LayoutParams(0,dp(48),1));
        root.addView(actions);
        status=text("等待操作",12); status.setPadding(dp(10),dp(4),dp(10),dp(4)); root.addView(status);
        web=new WebView(this); web.getSettings().setJavaScriptEnabled(true); web.getSettings().setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient(){
            @Override public void onPageFinished(WebView v,String url){address.setText(url);setStatus("网页已加载，可点击“提取本页”");}
        });
        web.setWebChromeClient(new WebChromeClient());
        root.addView(web,new LinearLayout.LayoutParams(-1,0,1));
        TextView heading=text("识别到的网址（点击复制，长按打开）",14);
        heading.setPadding(dp(10),dp(7),dp(10),dp(3)); root.addView(heading);
        ScrollView scroll=new ScrollView(this); results=new LinearLayout(this); results.setOrientation(1);
        results.setPadding(dp(8),0,dp(8),dp(8)); scroll.addView(results);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,dp(145)));
        setContentView(root);
    }
    private void openAddress(){
        String u=address.getText().toString().trim(); if(u.isEmpty())return;
        if(!u.matches("(?i)^https?://.*"))u="https://"+u;
        address.setText(u);web.loadUrl(u);
    }
    private void scan(){
        if(web==null)return; scanning=true;setStatus("正在读取当前网页内容…");
        String js="(function(){var s=document.body?document.body.innerText:'';var a=[].slice.call(document.querySelectorAll('a[href]')).map(function(x){return x.href});return JSON.stringify({text:s,links:a});})()";
        web.evaluateJavascript(js,value->{
            if(!scanning)return;
            try{
                Object decoded=new org.json.JSONTokener(value).nextValue();
                org.json.JSONObject data=new org.json.JSONObject((String)decoded);
                collect(data.optString("text",""));
                org.json.JSONArray links=data.optJSONArray("links");
                if(links!=null)for(int i=0;i<links.length();i++)collect(links.optString(i,""));
                render();setStatus("提取完成，共识别 "+found.size()+" 条链接。");
            }catch(Exception e){setStatus("读取失败，请重试");}
            scanning=false;
        });
    }
    private void collect(String s){
        Matcher m=URL.matcher(s);
        while(m.find()){
            String u=m.group();
            while(u.matches(".*[.,;)]$"))u=u.substring(0,u.length()-1);
            if(u.startsWith("www."))u="https://"+u;
            try{
                URI x=new URI(u);
                if(("http".equalsIgnoreCase(x.getScheme())||"https".equalsIgnoreCase(x.getScheme()))&&x.getHost()!=null&&x.getHost().contains("."))found.add(u);
            }catch(Exception ignored){}
        }
    }
    private void render(){
        results.removeAllViews();
        if(found.isEmpty()){results.addView(text("暂无结果",13));return;}
        for(String u:found){
            TextView item=text(u,13);item.setPadding(dp(6),dp(9),dp(6),dp(9));
            item.setOnClickListener(v->{
                ((ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("url",u));
                saveHistory(u);Toast.makeText(this,"已复制链接",Toast.LENGTH_SHORT).show();
            });
            item.setOnLongClickListener(v->{
                new android.app.AlertDialog.Builder(this).setMessage("打开这个网址？\n"+u)
                    .setNegativeButton("取消",null).setPositiveButton("打开",(d,w)->web.loadUrl(u)).show();return true;
            });
            results.addView(item);View line=new View(this);line.setBackgroundColor(0xffe5e5e5);
            results.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));
        }
    }
    private void saveHistory(String u){
        String old=prefs.getString("items","");java.util.ArrayList<String> list=new java.util.ArrayList<>();
        for(String s:old.split("\\n"))if(!s.isEmpty()&&!s.equals(u))list.add(s);
        list.add(0,u);while(list.size()>100)list.remove(list.size()-1);
        StringBuilder b=new StringBuilder();for(String s:list)b.append(s).append('\n');
        prefs.edit().putString("items",b.toString()).apply();
    }
    private void setStatus(String s){status.setText(s);}
    @Override public void onBackPressed(){if(web!=null&&web.canGoBack())web.goBack();else super.onBackPressed();}
}