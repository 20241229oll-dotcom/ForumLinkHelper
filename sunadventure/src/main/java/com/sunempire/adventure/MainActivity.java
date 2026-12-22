package com.sunempire.adventure;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebChromeClient;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import android.speech.tts.TextToSpeech;
import java.util.Locale;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private final ArrayList<String[]> pendingSpeech = new ArrayList<>();

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(0xff071a32);
        getWindow().setNavigationBarColor(0xff071a32);
        WebView w = new WebView(this);
        w.setBackgroundColor(0xff090b12);
        w.getSettings().setJavaScriptEnabled(true);
        w.getSettings().setDomStorageEnabled(true);
        w.addJavascriptInterface(new Bridge(), "Game");
        w.setWebViewClient(new WebViewClient());
        w.setWebChromeClient(new WebChromeClient());
        setContentView(w);
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = tts.setLanguage(Locale.SIMPLIFIED_CHINESE);
                ttsReady = result != TextToSpeech.LANG_MISSING_DATA
                        && result != TextToSpeech.LANG_NOT_SUPPORTED;
                if (ttsReady) {
                    tts.setSpeechRate(1.0f);
                    tts.setPitch(1.0f);
                    for (String[] item : pendingSpeech) speakNow(item[0], item[1]);
                    pendingSpeech.clear();
                }
            }
        });
        w.loadUrl("file:///android_asset/index.html");
    }

    public class Bridge {
        @JavascriptInterface
        public void speak(String text, String role) {
            runOnUiThread(() -> {
                if (text == null || text.trim().isEmpty()) return;
                if (!ttsReady) { pendingSpeech.add(new String[]{text, role}); return; }
                speakNow(text, role);
            });
        }

        private void speakNow(String text, String role) {
            if (tts == null || !ttsReady) return;
            tts.setSpeechRate("male".equals(role) ? 0.91f : 1.02f);
            tts.setPitch("male".equals(role) ? 0.78f : 1.16f);
            tts.speak(text, TextToSpeech.QUEUE_ADD, null, "case033_" + System.nanoTime());
        }

        @JavascriptInterface
        public void stopSpeech() {
            runOnUiThread(() -> {
                if (tts != null) tts.stop();
                pendingSpeech.clear();
            });
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}