package com.forumlinkhelper;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.View;
import android.view.Gravity;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.widget.*;
import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends Activity {
    private static final String HOME = "https://k7m2q.p8v4n6x9ra.cc:18888/forum-1.htm";
    private static final int CREATE_TEXT = 4102;
    private static final Pattern URL = Pattern.compile("(?i)https?://[^\\s\\\"'<>]+|www\\.[^\\s\\\"'<>]+");
    private EditText address;
    private WebView web;
    private LinearLayout results;
    private TextView status;
    private final LinkedHashSet<String> found = new LinkedHashSet<>();
    private final LinkedHashSet<String> visited = new LinkedHashSet<>();
    private final ArrayList<String> crawlQueue = new ArrayList<>();
    private SharedPreferences prefs;
    private boolean scanning;
    private boolean crawling;
    private String baseHost = "";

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
        LinearLayout bar = new LinearLayout(this); bar.setGravity(Gravity.CENTER_VERTICAL); bar.setPadding(dp(6),dp(3),dp(6),dp(2));
        address = new EditText(this); address.setSingleLine(true); address.setText(HOME); address.setHint("输入论坛网址");
        bar.addView(address,new LinearLayout.LayoutParams(0,dp(46),1));
        bar.addView(button("打开",v->openAddress()),new LinearLayout.LayoutParams(dp(68),dp(46)));
        root.addView(bar);
        LinearLayout row1 = new LinearLayout(this); row1.setPadding(dp(3),0,dp(3),0);
        row1.addView(button("提取本页",v->scanPage()),new LinearLayout.LayoutParams(0,dp(46),1));
        row1.addView(button("自动扫描论坛",v->startCrawl()),new LinearLayout.LayoutParams(0,dp(46),1));
        row1.addView(button("暂停",v->stopScan()),new LinearLayout.LayoutParams(0,dp(46),1));
        root.addView(row1);
        LinearLayout row2 = new LinearLayout(this); row2.setPadding(dp(3),0,dp(3),0);
        row2.addView(button("批量打开",v->batchOpen()),new LinearLayout.LayoutParams(0,dp(44),1));
        row2.addView(button("导出TXT",v->exportTxt()),new LinearLayout.LayoutParams(0,dp(44),1));
        row2.addView(button("历史记录",v->showHistory()),new LinearLayout.LayoutParams(0,dp(44),1));
        row2.addView(button("清空",v->{found.clear();render();setStatus("已清空当前结果");}),new LinearLayout.LayoutParams(0,dp(44),1));
        root.addView(row2);
        status=text("等待操作",12); status.setPadding(dp(10),dp(3),dp(10),dp(3)); root.addView(status);
        web=new WebView(this); web.getSettings().setJavaScriptEnabled(true); web.getSettings().setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient(){
            @Override public void onPageFinished(WebView v,String url){
                address.setText(url);
                if(crawling && !visited.contains(url)) scanLoadedCrawlPage(url);
                else if(!crawling) setStatus("网页已加载，可提取链接或扫描论坛");
            }
        });
        web.setWebChromeClient(new WebChromeClient());
        root.addView(web,new LinearLayout.LayoutParams(-1,0,1));
        TextView heading=text("识别到的网址（点击复制，长按打开）",14);
        heading.setPadding(dp(10),dp(6),dp(10),dp(2)); root.addView(heading);
        ScrollView scroll=new ScrollView(this); results=new LinearLayout(this); results.setOrientation(1);
        results.setPadding(dp(8),0,dp(8),dp(8)); scroll.addView(results);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,dp(125)));
        setContentView(root);
    }
    private void openAddress(){
        String u=address.getText().toString().trim(); if(u.isEmpty())return;
        if(!u.matches("(?i)^https?://.*"))u="https://"+u;
        address.setText(u); stopScan(); web.loadUrl(u);
    }
    private void scanPage(){
        if(web==null)return; scanning=true; setStatus("正在提取当前网页…");
        evaluateCurrentPage(false);
    }
    private void evaluateCurrentPage(boolean crawlPage){
        String js="(function(){var s=document.body?document.body.innerText:'';var a=[].slice.call(document.querySelectorAll('a[href]')).map(function(x){return {url:x.href,text:(x.innerText||x.textContent||'').trim()}});return JSON.stringify({text:s,links:a});})()";
        web.evaluateJavascript(js,value->{
            if(!scanning && !crawling)return;
            try{
                Object decoded=new org.json.JSONTokener(value).nextValue();
                org.json.JSONObject data=new org.json.JSONObject((String)decoded);
                collect(data.optString("text",""));
                org.json.JSONArray links=data.optJSONArray("links");
                if(links!=null) for(int i=0;i<links.length();i++){
                    org.json.JSONObject link=links.optJSONObject(i);
                    if(link==null)continue;
                    String u=link.optString("url","");
                    collect(u);
                    if(crawlPage && isForumPage(u)) enqueue(u);
                }
                render();
                if(crawlPage) nextCrawlPage();
                else { scanning=false; setStatus("本页提取完成，共 "+found.size()+" 条不重复链接。"); }
            }catch(Exception e){
                if(crawlPage) nextCrawlPage();
                else {scanning=false;setStatus("读取失败，请重试");}
            }
        });
    }
    private void startCrawl(){
        stopScan(); found.clear(); visited.clear(); crawlQueue.clear();
        String current=web.getUrl(); if(current==null)current=HOME;
        baseHost=hostOf(current); crawling=true; scanning=true;
        visited.add(current); setStatus("开始扫描同一论坛站点，最多检查 20 个页面…");
        evaluateCurrentPage(true);
    }
    private void scanLoadedCrawlPage(String url){
        if(!crawling || visited.contains(url))return;
        visited.add(url); evaluateCurrentPage(true);
    }
    private void enqueue(String url){
        if(url==null || url.length()==0 || visited.contains(url) || crawlQueue.contains(url))return;
        if(!hostOf(url).equalsIgnoreCase(baseHost))return;
        if(crawlQueue.size()+visited.size()<20) crawlQueue.add(url);
    }
    private boolean isForumPage(String url){
        if(!hostOf(url).equalsIgnoreCase(baseHost))return false;
        String x=url.toLowerCase();
        return x.contains("forum")||x.contains("thread")||x.contains("topic")||x.contains("post")||x.contains("board")||x.contains("view")||x.contains("htm")||x.contains("php");
    }
    private String hostOf(String url){
        try{return new URI(url).getHost()==null?"":new URI(url).getHost();}catch(Exception e){return "";}
    }
    private void nextCrawlPage(){
        if(!crawling)return;
        if(visited.size()>=20 || crawlQueue.isEmpty()){
            crawling=false; scanning=false;
            setStatus("论坛扫描完成：检查 "+visited.size()+" 个页面，提取 "+found.size()+" 条链接。");
            return;
        }
        String next=crawlQueue.remove(0);
        if(visited.contains(next)){nextCrawlPage();return;}
        setStatus("正在扫描第 "+(visited.size()+1)+" 个页面…");
        web.loadUrl(next);
    }
    private void stopScan(){
        crawling=false; scanning=false; crawlQueue.clear();
        if(status!=null)setStatus("扫描已停止");
    }
    private void collect(String s){
        Matcher m=URL.matcher(s==null?"":s);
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
            TextView item=text(u,12);item.setPadding(dp(5),dp(7),dp(5),dp(7));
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
        String old=prefs.getString("items","");ArrayList<String> list=new ArrayList<>();
        for(String s:old.split("\\n"))if(!s.isEmpty()&&!s.equals(u))list.add(s);
        list.add(0,u);while(list.size()>300)list.remove(list.size()-1);
        StringBuilder b=new StringBuilder();for(String s:list)b.append(s).append('\n');
        prefs.edit().putString("items",b.toString()).apply();
    }
    private ArrayList<String> history(){
        ArrayList<String> a=new ArrayList<>();
        for(String s:prefs.getString("items","").split("\\n"))if(!s.isEmpty())a.add(s);
        return a;
    }
    private void showHistory(){
        ArrayList<String> h=history();
        if(h.isEmpty()){new android.app.AlertDialog.Builder(this).setMessage("还没有复制过链接").setPositiveButton("确定",null).show();return;}
        String[] items=h.toArray(new String[0]);
        new android.app.AlertDialog.Builder(this).setTitle("历史记录（最多 300 条）").setItems(items,(d,w)->{
            String u=items[w];((ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("url",u));
            Toast.makeText(this,"已复制历史链接",Toast.LENGTH_SHORT).show();
        }).setNegativeButton("关闭",null).setNeutralButton("清空历史",(d,w)->prefs.edit().remove("items").apply()).show();
    }
    private void batchOpen(){
        if(found.isEmpty()){setStatus("请先提取链接");return;}
        String[] items=found.toArray(new String[0]); boolean[] checked=new boolean[items.length];
        new android.app.AlertDialog.Builder(this).setTitle("选择要批量打开的网址")
            .setMultiChoiceItems(items,checked,(d,w,c)->checked[w]=c)
            .setNegativeButton("取消",null).setPositiveButton("打开所选",(d,w)->{
                int count=0;
                for(int i=0;i<items.length;i++)if(checked[i]){
                    try{Intent intent=new Intent(Intent.ACTION_VIEW,Uri.parse(items[i]));startActivity(intent);count++;}
                    catch(Exception ignored){}
                }
                setStatus("已提交 "+count+" 个网址给系统浏览器打开");
            }).show();
    }
    private void exportTxt(){
        if(found.isEmpty()){setStatus("没有可导出的链接");return;}
        Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TITLE,"ForumLinkHelper-links.txt");
        startActivityForResult(i,CREATE_TEXT);
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==CREATE_TEXT && resultCode==RESULT_OK && data!=null && data.getData()!=null){
            try{
                java.io.OutputStream os=getContentResolver().openOutputStream(data.getData());
                if(os==null)throw new Exception("无法创建文件");
                for(String u:found){os.write((u+"\n").getBytes("UTF-8"));}
                os.close();setStatus("TXT 导出成功，共 "+found.size()+" 条链接。");
            }catch(Exception e){setStatus("导出失败，请重试");}
        }
    }
    private void setStatus(String s){if(status!=null)status.setText(s);}
    @Override public void onBackPressed(){
        if(crawling){stopScan();return;}
        if(web!=null&&web.canGoBack())web.goBack();else super.onBackPressed();
    }
}