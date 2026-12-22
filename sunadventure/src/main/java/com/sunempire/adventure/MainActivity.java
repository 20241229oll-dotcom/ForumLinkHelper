package com.sunempire.adventure;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebChromeClient;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import android.speech.tts.TextToSpeech;
import java.util.Locale;
public class MainActivity extends Activity {
 private TextToSpeech tts;
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xff071a32);getWindow().setNavigationBarColor(0xff071a32);WebView w=new WebView(this);w.setBackgroundColor(0xff071a32);w.getSettings().setJavaScriptEnabled(true);w.addJavascriptInterface(new Bridge(),"Game");w.setWebViewClient(new WebViewClient());w.setWebChromeClient(new WebChromeClient());setContentView(w);w.loadUrl("file:///android_asset/index.html");}
 public class Bridge {@JavascriptInterface public void speak(String s){runOnUiThread(()->{if(tts==null)tts=new TextToSpeech(MainActivity.this,x->{if(x==TextToSpeech.SUCCESS){tts.setLanguage(Locale.SIMPLIFIED_CHINESE);tts.speak(s,TextToSpeech.QUEUE_FLUSH,null,"sun");}});else tts.speak(s,TextToSpeech.QUEUE_FLUSH,null,"sun");});}}
 @Override protected void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}