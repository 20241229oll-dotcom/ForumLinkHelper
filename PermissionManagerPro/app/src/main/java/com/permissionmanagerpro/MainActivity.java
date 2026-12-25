package com.permissionmanagerpro;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.*;
import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {
    private static final int SHIZUKU_REQUEST = 1001;
    private LinearLayout root, list;
    private TextView shizukuStatus;
    private final int blue = 0xFF3157D5;
    private final Shizuku.OnRequestPermissionResultListener permissionListener =
        (requestCode, grantResult) -> refreshShizukuStatus();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        Shizuku.addRequestPermissionResultListener(permissionListener);
        buildUi();
        refreshShizukuStatus();
        loadApps();
    }
    @Override protected void onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener);
        super.onDestroy();
    }
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return t;
    }
    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this); root.setOrientation(1); root.setPadding(dp(18),dp(20),dp(18),dp(28));
        root.setBackgroundColor(0xFFF5F7FC); scroll.addView(root); setContentView(scroll);
        root.addView(text("Permission Manager Pro",25,0xFF17213A,true));
        TextView sub=text("应用权限 · 系统设置 · Shizuku 状态",13,0xFF68738A,false);
        sub.setPadding(0,dp(5),0,dp(18)); root.addView(sub);
        LinearLayout card=new LinearLayout(this); card.setOrientation(1);
        card.setPadding(dp(16),dp(14),dp(16),dp(14)); card.setBackground(bg(0xFFFFFFFF,18)); root.addView(card);
        card.addView(text("Shizuku 服务",16,0xFF17213A,true));
        shizukuStatus=text("正在检测…",13,0xFF68738A,false);
        shizukuStatus.setPadding(0,dp(8),0,dp(10)); card.addView(shizukuStatus);
        Button auth=button("检查 / 请求 Shizuku 授权"); auth.setOnClickListener(v->requestShizuku()); card.addView(auth);
        TextView title=text("快捷管理",18,0xFF17213A,true); title.setPadding(0,dp(22),0,dp(10)); root.addView(title);
        addAction("系统应用设置","打开 Android 应用管理页面",()->startActivity(new Intent(Settings.ACTION_APPLICATION_SETTINGS)));
        addAction("特殊应用权限","查看悬浮窗、修改系统设置等入口",()->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))));
        addAction("网络与互联网","打开系统网络设置；单个应用联网限制取决于系统和厂商",()->startActivity(new Intent(Settings.ACTION_WIRELESS_SETTINGS)));
        TextView apps=text("已安装应用",18,0xFF17213A,true); apps.setPadding(0,dp(22),0,dp(10)); root.addView(apps);
        list=new LinearLayout(this); list.setOrientation(1); root.addView(list);
    }
    private Button button(String label) {
        Button b=new Button(this); b.setText(label); b.setAllCaps(false); b.setTextColor(0xFFFFFFFF);
        b.setBackground(bg(blue,12)); return b;
    }
    private void addAction(String title,String desc,Runnable action) {
        LinearLayout c=new LinearLayout(this); c.setOrientation(1); c.setPadding(dp(15),dp(13),dp(15),dp(13));
        c.setBackground(bg(0xFFFFFFFF,15)); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.bottomMargin=dp(9); root.addView(c,p); c.addView(text(title,15,0xFF202B45,true));
        TextView d=text(desc,12,0xFF748097,false); d.setPadding(0,dp(4),0,0); c.addView(d);
        c.setOnClickListener(v->{try{action.run();}catch(Exception e){Toast.makeText(this,"当前系统不支持此入口",Toast.LENGTH_SHORT).show();}});
    }
    private void refreshShizukuStatus() {
        if(!Shizuku.pingBinder()){shizukuStatus.setText("未连接：请先安装并启动 Shizuku。基础查看功能仍可使用。");return;}
        if(Shizuku.checkSelfPermission()==PackageManager.PERMISSION_GRANTED)
            shizukuStatus.setText("已连接，应用已获得 Shizuku 授权。");
        else shizukuStatus.setText("服务已连接，但本应用尚未获得授权。点击下方按钮申请。");
    }
    private void requestShizuku() {
        if(!Shizuku.pingBinder()){
            new AlertDialog.Builder(this).setTitle("需要 Shizuku")
                .setMessage("请先安装 Shizuku，并按其说明启动服务。启动后返回本应用再申请授权。")
                .setPositiveButton("知道了",null).show(); return;
        }
        if(Shizuku.checkSelfPermission()==PackageManager.PERMISSION_GRANTED){
            Toast.makeText(this,"已获得授权",Toast.LENGTH_SHORT).show(); return;
        }
        if(Shizuku.shouldShowRequestPermissionRationale())
            new AlertDialog.Builder(this).setTitle("Shizuku 授权")
                .setMessage("授权后，应用才可调用 Shizuku 提供的特权接口。")
                .setPositiveButton("继续",(d,w)->Shizuku.requestPermission(SHIZUKU_REQUEST))
                .setNegativeButton("取消",null).show();
        else Shizuku.requestPermission(SHIZUKU_REQUEST);
    }
    private void loadApps() {
        list.removeAllViews(); PackageManager pm=getPackageManager();
        List<ApplicationInfo> apps=pm.getInstalledApplications(PackageManager.GET_META_DATA);
        Collections.sort(apps,(a,b)->pm.getApplicationLabel(a).toString().compareToIgnoreCase(pm.getApplicationLabel(b).toString()));
        for(ApplicationInfo info:apps){
            String name=pm.getApplicationLabel(info).toString();
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12),dp(9),dp(8),dp(9)); row.setBackground(bg(0xFFFFFFFF,13));
            LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2); rp.bottomMargin=dp(6); list.addView(row,rp);
            ImageView icon=new ImageView(this); try{icon.setImageDrawable(pm.getApplicationIcon(info));}catch(Exception ignored){}
            row.addView(icon,new LinearLayout.LayoutParams(dp(38),dp(38)));
            TextView label=text(name,14,0xFF26324B,true); label.setPadding(dp(10),0,dp(4),0);
            row.addView(label,new LinearLayout.LayoutParams(0,-2,1));
            row.addView(text("管理 ›",12,blue,true));
            row.setOnClickListener(v->{Intent i=new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+info.packageName));startActivity(i);});
        }
    }
}
