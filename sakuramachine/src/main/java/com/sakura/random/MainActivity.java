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
    private final int ink = Color.rgb(73, 55, 91);
    private final int plum = Color.rgb(132, 91, 166);
    private final int pink = Color.rgb(238, 126, 177);
    private final int lilac = Color.rgb(239, 230, 250);
    private String last = "";
    private String mode = "组合随机";
    private TextView resultText, previousText, historyText;
    private LinearLayout modeGrid;
    private final ArrayList<String> history = new ArrayList<>();
    private final String[] all = {"大", "小", "单", "双", "大单", "大双", "小单", "小双"};
    private final Random random = new Random();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(246, 239, 252));
        getWindow().setNavigationBarColor(Color.rgb(246, 239, 252));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        buildScreen();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private GradientDrawable bg(int[] colors, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, colors);
        d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private GradientDrawable solid(int color, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w < 0 ? w : dp(w), h < 0 ? h : dp(h));
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = column();
        page.setPadding(dp(18), dp(14), dp(18), dp(20));
        page.setBackgroundColor(Color.rgb(246, 239, 252));
        scroll.addView(page, new ScrollView.LayoutParams(-1, -2));

        LinearLayout hero = column();
        hero.setPadding(dp(18), dp(16), dp(18), dp(16));
        hero.setBackground(bg(new int[]{Color.rgb(255, 218, 237), Color.rgb(225, 213, 250)}, 26, 0));
        TextView eyebrow = text("✦  SAKURA  ·  RANDOM  ✦", 11, plum, true);
        eyebrow.setGravity(Gravity.CENTER);
        hero.addView(eyebrow, lp(-1, 24));
        TextView title = text("樱花随机转盘", 29, ink, true);
        title.setGravity(Gravity.CENTER);
        hero.addView(title, lp(-1, 48));
        TextView subtitle = text("四种玩法 · 独立随机 · 允许连续重复", 13, ink, false);
        subtitle.setGravity(Gravity.CENTER);
        hero.addView(subtitle, lp(-1, 26));
        page.addView(hero, lp(-1, -2));

        LinearLayout resultCard = column();
        resultCard.setGravity(Gravity.CENTER);
        resultCard.setPadding(dp(16), dp(14), dp(16), dp(14));
        resultCard.setBackground(solid(Color.WHITE, 24, Color.rgb(235, 220, 247)));
        TextView resultLabel = text("✿  本次抽取  ✿", 14, plum, true);
        resultLabel.setGravity(Gravity.CENTER);
        resultCard.addView(resultLabel, lp(-1, 28));
        resultText = text("— —", 42, pink, true);
        resultText.setGravity(Gravity.CENTER);
        resultCard.addView(resultText, lp(-1, 76));
        previousText = text("上一条：暂无", 12, Color.rgb(145, 127, 157), false);
        previousText.setGravity(Gravity.CENTER);
        resultCard.addView(previousText, lp(-1, 24));
        LinearLayout.LayoutParams rp = lp(-1, -2);
        rp.setMargins(0, dp(14), 0, dp(16));
        page.addView(resultCard, rp);

        TextView modeTitle = text("选择玩法", 18, ink, true);
        page.addView(modeTitle, lp(-1, 34));
        TextView modeSub = text("玩法保持不变，点选后开始生成", 12, Color.rgb(145, 127, 157), false);
        page.addView(modeSub, lp(-1, 24));

        modeGrid = column();
        LinearLayout.LayoutParams mp = lp(-1, -2);
        mp.topMargin = dp(6);
        page.addView(modeGrid, mp);
        addModeRow("大小随机", "单双随机");
        addModeRow("组合随机", "全项随机");

        TextView generate = text("✧    开始生成    ✧", 17, Color.WHITE, true);
        generate.setGravity(Gravity.CENTER);
        generate.setBackground(bg(new int[]{Color.rgb(238, 126, 177), Color.rgb(160, 112, 190)}, 19, 0));
        generate.setElevation(dp(3));
        LinearLayout.LayoutParams gp = lp(-1, 58);
        gp.setMargins(0, dp(16), 0, dp(18));
        page.addView(generate, gp);
        generate.setOnClickListener(v -> generateResult());

        LinearLayout historyPanel = column();
        historyPanel.setPadding(dp(16), dp(12), dp(16), dp(14));
        historyPanel.setBackground(solid(Color.WHITE, 22, Color.rgb(235, 220, 247)));
        LinearLayout historyHeader = new LinearLayout(this);
        historyHeader.setGravity(Gravity.CENTER_VERTICAL);
        TextView historyTitle = text("最近记录", 16, ink, true);
        historyHeader.addView(historyTitle, new LinearLayout.LayoutParams(0, dp(30), 1));
        TextView count = text("最多显示 10 条", 11, Color.rgb(160, 145, 171), false);
        count.setGravity(Gravity.CENTER);
        historyHeader.addView(count, lp(-2, 30));
        historyPanel.addView(historyHeader);
        historyText = text("还没有记录，生成一次试试看", 13, Color.rgb(145, 127, 157), false);
        historyText.setGravity(Gravity.CENTER_VERTICAL);
        historyText.setLineSpacing(dp(7), 1f);
        historyText.setMinHeight(dp(54));
        historyPanel.addView(historyText, lp(-1, -2));
        page.addView(historyPanel, lp(-1, -2));

        TextView footer = text("仅供随机娱乐使用", 11, Color.rgb(160, 145, 171), false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fp = lp(-1, 36);
        fp.topMargin = dp(5);
        page.addView(footer, fp);
        setContentView(scroll);
    }

    private void addModeRow(String first, String second) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams p = lp(-1, 62);
        p.setMargins(0, dp(4), 0, dp(4));
        modeGrid.addView(row, p);
        addModeButton(row, first);
        addModeButton(row, second);
    }

    private void addModeButton(LinearLayout row, String name) {
        LinearLayout card = column();
        card.setGravity(Gravity.CENTER);
        card.setBackground(solid(name.equals(mode) ? Color.rgb(255, 226, 241) : Color.WHITE,
                18, name.equals(mode) ? pink : Color.rgb(235, 220, 247)));
        TextView icon = text(name.equals("大小随机") ? "◐" : name.equals("单双随机") ? "◑" :
                name.equals("组合随机") ? "✿" : "✧", 19, plum, true);
        icon.setGravity(Gravity.CENTER);
        card.addView(icon, lp(-1, 25));
        TextView label = text(name, 13, ink, true);
        label.setGravity(Gravity.CENTER);
        card.addView(label, lp(-1, 23));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, -1, 1f);
        cp.setMargins(dp(4), 0, dp(4), 0);
        row.addView(card, cp);
        card.setOnClickListener(v -> {
            mode = name;
            refreshModeButtons();
        });
    }

    private void refreshModeButtons() {
        String[] names = {"大小随机", "单双随机", "组合随机", "全项随机"};
        for (int i = 0; i < modeGrid.getChildCount(); i++) {
            LinearLayout row = (LinearLayout) modeGrid.getChildAt(i);
            for (int j = 0; j < row.getChildCount(); j++) {
                LinearLayout card = (LinearLayout) row.getChildAt(j);
                String name = names[i * 2 + j];
                card.setBackground(solid(name.equals(mode) ? Color.rgb(255, 226, 241) : Color.WHITE,
                        18, name.equals(mode) ? pink : Color.rgb(235, 220, 247)));
            }
        }
    }

    private String weightedPick(String[] options) {
        // If the previous result is still available in this mode, give it a 45% chance to repeat.
        // Otherwise choose uniformly from all options.
        if (!last.isEmpty() && random.nextFloat() < 0.45f) {
            for (String option : options) {
                if (option.equals(last)) return last;
            }
        }
        return options[random.nextInt(options.length)];
    }

    private void generateResult() {
        String value;
        if ("大小随机".equals(mode)) value = weightedPick(new String[]{"大", "小"});
        else if ("单双随机".equals(mode)) value = weightedPick(new String[]{"单", "双"});
        else if ("组合随机".equals(mode)) value = weightedPick(new String[]{"大单", "大双", "小单", "小双"});
        else value = weightedPick(all);

        resultText.setText(value);
        previousText.setText("上一条：" + lastOrNone());
        last = value;
        history.add(0, value);
        if (history.size() > 10) history.remove(10);
        historyText.setText(android.text.TextUtils.join("     ·     ", history));
    }

    private String lastOrNone() {
        return last.isEmpty() ? "暂无" : last;
    }
}