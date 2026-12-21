package com.sakura.random;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class MainActivity extends Activity {
    private final int pink = Color.rgb(218, 91, 151);
    private final int dark = Color.rgb(105, 66, 94);
    private final int pale = Color.rgb(255, 242, 248);
    private String last = "";
    private String mode = "四项轮换";
    private TextView resultText, previousText, historyText;
    private LinearLayout root, modeGrid;
    private final ArrayList<String> history = new ArrayList<>();
    private final ArrayList<String> comboBag = new ArrayList<>();
    private final String[] all = {"大", "小", "单", "双", "大单", "大双", "小单", "小双"};
    private final Random random = new Random();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(255, 232, 243));
        getWindow().setNavigationBarColor(Color.rgb(255, 232, 243));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        refillComboBag();
        buildScreen();
    }

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color, int radius, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (strokeColor != 0) d.setStroke(dp(1), strokeColor);
        return d;
    }

    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private TextView label(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setIncludeFontPadding(true);
        return t;
    }

    private LinearLayout.LayoutParams widthHeight(int width, int height) {
        return new LinearLayout.LayoutParams(width < 0 ? width : dp(width), height < 0 ? height : dp(height));
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setPadding(0, 0, 0, dp(12));

        root = vertical();
        root.setPadding(dp(16), dp(12), dp(16), dp(16));
        root.setBackgroundColor(pale);
        scroll.addView(root, new ScrollView.LayoutParams(-1, -2));

        TextView title = label("樱花随机小站", 24, pink);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(title, widthHeight(-1, 42));

        TextView subtitle = label("简单选择 · 一键生成", 13, dark);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle, widthHeight(-1, 25));

        LinearLayout resultCard = vertical();
        resultCard.setPadding(dp(16), dp(12), dp(16), dp(12));
        resultCard.setBackground(shape(Color.WHITE, 20, Color.rgb(250, 204, 225)));
        TextView resultHeading = label("本次结果", 15, dark);
        resultHeading.setGravity(Gravity.CENTER);
        resultCard.addView(resultHeading, widthHeight(-1, 28));

        resultText = label("点击下方按钮开始", 32, pink);
        resultText.setGravity(Gravity.CENTER);
        resultText.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        resultCard.addView(resultText, widthHeight(-1, 66));

        previousText = label("上一条：暂无", 13, dark);
        previousText.setGravity(Gravity.CENTER);
        resultCard.addView(previousText, widthHeight(-1, 26));
        LinearLayout.LayoutParams cardParams = widthHeight(-1, -2);
        cardParams.setMargins(0, dp(10), 0, dp(14));
        root.addView(resultCard, cardParams);

        addSectionTitle("选择玩法");
        modeGrid = vertical();
        root.addView(modeGrid, widthHeight(-1, -2));
        addModeRow("大小随机", "单双随机");
        addModeRow("四项轮换", "重复上一条");

        Button generate = new Button(this);
        generate.setText("开始生成");
        generate.setTextSize(17);
        generate.setTextColor(Color.WHITE);
        generate.setAllCaps(false);
        generate.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        generate.setMinHeight(dp(52));
        generate.setPadding(dp(12), dp(8), dp(12), dp(8));
        generate.setBackground(shape(pink, 16, 0));
        LinearLayout.LayoutParams generateParams = widthHeight(-1, 54);
        generateParams.setMargins(0, dp(14), 0, dp(16));
        root.addView(generate, generateParams);
        generate.setOnClickListener(v -> generateResult());

        addSectionTitle("最近 10 条记录");
        LinearLayout historyCard = vertical();
        historyCard.setPadding(dp(14), dp(10), dp(14), dp(12));
        historyCard.setBackground(shape(Color.WHITE, 18, Color.rgb(250, 214, 230)));
        historyText = label("暂无记录", 14, dark);
        historyText.setGravity(Gravity.CENTER_VERTICAL);
        historyText.setLineSpacing(dp(4), 1f);
        historyText.setMinHeight(dp(48));
        historyCard.addView(historyText, widthHeight(-1, -2));
        root.addView(historyCard, widthHeight(-1, -2));

        TextView note = label("结果仅为随机娱乐，不代表真实开奖结果。", 11, Color.rgb(140, 111, 130));
        note.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams noteParams = widthHeight(-1, 34);
        noteParams.topMargin = dp(8);
        root.addView(note, noteParams);

        setContentView(scroll);
    }

    private void addSectionTitle(String name) {
        TextView t = label(name, 16, dark);
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        LinearLayout.LayoutParams p = widthHeight(-1, 34);
        p.setMargins(dp(2), dp(2), 0, dp(4));
        root.addView(t, p);
    }

    private void addModeRow(String first, String second) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowParams = widthHeight(-1, 52);
        rowParams.setMargins(0, dp(3), 0, dp(3));
        modeGrid.addView(row, rowParams);
        addModeButton(row, first);
        addModeButton(row, second);
    }

    private void addModeButton(LinearLayout row, String name) {
        Button b = new Button(this);
        b.setText(name);
        b.setTextSize(14);
        b.setTextColor(name.equals(mode) ? Color.WHITE : dark);
        b.setAllCaps(false);
        b.setSingleLine(false);
        b.setMaxLines(2);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setPadding(dp(5), dp(4), dp(5), dp(4));
        b.setTypeface(Typeface.DEFAULT, name.equals(mode) ? Typeface.BOLD : Typeface.NORMAL);
        b.setBackground(shape(name.equals(mode) ? pink : Color.WHITE, 14,
                name.equals(mode) ? 0 : Color.rgb(248, 205, 225)));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1f);
        p.setMargins(dp(3), 0, dp(3), 0);
        row.addView(b, p);
        b.setOnClickListener(v -> {
            mode = name;
            refreshModeButtons();
        });
    }

    private void refreshModeButtons() {
        for (int i = 0; i < modeGrid.getChildCount(); i++) {
            LinearLayout row = (LinearLayout) modeGrid.getChildAt(i);
            for (int j = 0; j < row.getChildCount(); j++) {
                Button b = (Button) row.getChildAt(j);
                boolean selected = b.getText().toString().equals(mode);
                b.setTextColor(selected ? Color.WHITE : dark);
                b.setTypeface(Typeface.DEFAULT, selected ? Typeface.BOLD : Typeface.NORMAL);
                b.setBackground(shape(selected ? pink : Color.WHITE, 14,
                        selected ? 0 : Color.rgb(248, 205, 225)));
            }
        }
    }

    private void refillComboBag() {
        comboBag.clear();
        Collections.addAll(comboBag, "大单", "大双", "小单", "小双");
        Collections.shuffle(comboBag, random);
    }

    private void generateResult() {
        String value;
        if ("大小随机".equals(mode)) value = random.nextBoolean() ? "大" : "小";
        else if ("单双随机".equals(mode)) value = random.nextBoolean() ? "单" : "双";
        else if ("重复上一条".equals(mode)) value = last.isEmpty() ? all[random.nextInt(all.length)] : last;
        else {
            if (comboBag.isEmpty()) refillComboBag();
            value = comboBag.remove(0);
        }

        resultText.setText(value);
        last = value;
        previousText.setText("上一条：" + value);
        history.add(0, value);
        if (history.size() > 10) history.remove(10);
        historyText.setText(android.text.TextUtils.join("     ·     ", history));
    }
}
