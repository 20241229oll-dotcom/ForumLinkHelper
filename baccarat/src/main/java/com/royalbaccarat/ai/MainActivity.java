package com.royalbaccarat.ai;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.content.Intent;
import android.net.Uri;

public class MainActivity extends Activity {
  private WebView web;
  private ValueCallback<Uri[]> upload;
  private static final int PICK_IMAGE = 421;
  @Override public void onCreate(Bundle state) {
    super.onCreate(state);
    getWindow().setStatusBarColor(0xFF160D28);
    getWindow().setNavigationBarColor(0xFF090713);
    web = new WebView(this);
    web.setBackgroundColor(0xFF160D28);
    WebSettings s = web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(true); s.setMediaPlaybackRequiresUserGesture(false);
    web.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
        if (upload != null) upload.onReceiveValue(null); upload = callback;
        Intent i = new Intent(Intent.ACTION_GET_CONTENT); i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("image/*");
        try { startActivityForResult(Intent.createChooser(i, "选择或拍摄路单照片"), PICK_IMAGE); } catch (Exception e) { upload=null; return false; }
        return true;
      }
    });
    setContentView(web); web.loadUrl("file:///android_asset/index.html");
  }
  @Override protected void onActivityResult(int requestCode,int resultCode,Intent data) { super.onActivityResult(requestCode,resultCode,data); if(requestCode==PICK_IMAGE && upload!=null){ Uri u=(resultCode==RESULT_OK && data!=null)?data.getData():null; upload.onReceiveValue(u==null?null:new Uri[]{u}); upload=null; } }
  @Override public void onBackPressed(){ if(web!=null && web.canGoBack()) web.goBack(); else super.onBackPressed(); }
}
