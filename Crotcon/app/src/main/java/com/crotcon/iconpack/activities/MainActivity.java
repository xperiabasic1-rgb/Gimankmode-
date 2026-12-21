package com.crotcon.iconpack.activities;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(5, 8, 23);
    private static final int PANEL = Color.rgb(15, 22, 46);
    private static final int CYAN = Color.rgb(66, 200, 255);
    private static final int WHITE = Color.rgb(245, 248, 255);
    private static final int MUTED = Color.rgb(157, 174, 205);
    private LinearLayout root;
    private LinearLayout content;
    private int selected = 0;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);
        buildShell();
        showPage(0);
    }

    private void buildShell() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        setContentView(root);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(22), dp(18), dp(22), dp(12));
        TextView brand = text("CROTCON", 23, WHITE, true);
        top.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        TextView mark = text("💧", 26, CYAN, true);
        top.addView(mark);
        root.addView(top);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(8), dp(18), dp(22));
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout nav = new LinearLayout(this);
        nav.setPadding(dp(10), dp(8), dp(10), dp(10));
        nav.setBackgroundColor(Color.rgb(9, 13, 31));
        String[] labels = {"HOME", "PREVIEW", "ABOUT"};
        for (int i = 0; i < labels.length; i++) {
            final int page = i;
            Button b = new Button(this);
            b.setText(labels[i]);
            b.setTextSize(11);
            b.setAllCaps(false);
            b.setTextColor(i == selected ? CYAN : MUTED);
            b.setBackgroundColor(Color.TRANSPARENT);
            b.setOnClickListener(v -> showPage(page));
            nav.addView(b, new LinearLayout.LayoutParams(0, dp(48), 1));
        }
        root.addView(nav);
    }

    private void showPage(int page) {
        selected = page;
        content.removeAllViews();
        if (page == 0) home();
        else if (page == 1) preview();
        else about();
        // Rebuild the bottom navigation to refresh selected state.
        root.removeViewAt(root.getChildCount() - 1);
        LinearLayout nav = new LinearLayout(this);
        nav.setPadding(dp(10), dp(8), dp(10), dp(10));
        nav.setBackgroundColor(Color.rgb(9, 13, 31));
        String[] labels = {"HOME", "PREVIEW", "ABOUT"};
        for (int i = 0; i < labels.length; i++) {
            final int target = i;
            Button b = new Button(this);
            b.setText(labels[i]);
            b.setTextSize(11);
            b.setAllCaps(false);
            b.setTextColor(i == selected ? CYAN : MUTED);
            b.setBackgroundColor(Color.TRANSPARENT);
            b.setOnClickListener(v -> showPage(target));
            nav.addView(b, new LinearLayout.LayoutParams(0, dp(48), 1));
        }
        root.addView(nav);
    }

    private void home() {
        addText("PIXEL GRID / ICON SYSTEM", 11, CYAN, true, 4, 12);
        TextView title = text("Your home.\nReimagined.", 32, WHITE, true);
        content.addView(title);
        addText("A clean icon experience with Crotcon's own visual identity.", 14, MUTED, false, 0, 22);

        LinearLayout hero = panel();
        hero.setPadding(dp(18), dp(20), dp(18), dp(20));
        TextView symbol = text("💧", 44, WHITE, true);
        hero.addView(symbol);
        addTextTo(hero, "CROTCON ICON PACK", 18, WHITE, true, 0, 6);
        addTextTo(hero, "Version 1.0.2  •  Pixel Grid", 12, MUTED, false, 0, 16);
        Button apply = actionButton("APPLY ICON PACK");
        apply.setOnClickListener(v -> openLauncherPicker());
        hero.addView(apply, new LinearLayout.LayoutParams(-1, dp(52)));
        content.addView(hero, margin(-1, -2, 0, 0, 0, 18));

        LinearLayout stats = new LinearLayout(this);
        stats.addView(stat("01", "DASHBOARD"), new LinearLayout.LayoutParams(0, -2, 1));
        stats.addView(stat("AOSP", "FRIENDLY"), new LinearLayout.LayoutParams(0, -2, 1));
        content.addView(stats);

        addText("GETTING STARTED", 11, CYAN, true, 22, 8);
        addText("Tap APPLY ICON PACK, then choose a supported launcher. If your launcher does not appear, open its icon settings and select Crotcon manually.", 14, MUTED, false, 0, 0);
    }

    private void preview() {
        addText("ICON GALLERY", 11, CYAN, true, 4, 8);
        content.addView(text("Preview", 30, WHITE, true));
        addText("The gallery is ready for the icon artwork and app mappings.", 14, MUTED, false, 0, 18);
        LinearLayout p = panel();
        p.setPadding(dp(18), dp(18), dp(18), dp(18));
        String[] names = {"System", "Communication", "Media", "Tools"};
        String[] glyphs = {"▦", "◉", "♫", "⌘"};
        for (int i = 0; i < names.length; i++) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(10), 0, dp(10));
            TextView icon = text(glyphs[i], 25, CYAN, true);
            row.addView(icon, new LinearLayout.LayoutParams(dp(48), dp(48)));
            TextView label = text(names[i], 15, WHITE, true);
            row.addView(label);
            p.addView(row);
            if (i != names.length - 1) {
                View line = new View(this);
                line.setBackgroundColor(Color.rgb(39, 51, 82));
                p.addView(line, new LinearLayout.LayoutParams(-1, dp(1)));
            }
        }
        content.addView(p);
        addText("Icon artwork and appfilter mappings are separate assets; this build provides the standalone dashboard shell.", 12, MUTED, false, 16, 0);
    }

    private void about() {
        addText("ABOUT CROTCON", 11, CYAN, true, 4, 8);
        content.addView(text("Small details.\nA different feel.", 30, WHITE, true));
        addText("Crotcon is an independent Android icon pack project built around a dark Pixel Grid interface and water-drop identity.", 14, MUTED, false, 12, 18);
        LinearLayout p = panel();
        p.setPadding(dp(18), dp(18), dp(18), dp(18));
        addTextTo(p, "PROJECT", 10, CYAN, true, 0, 5);
        addTextTo(p, "Crotcon Icon Pack", 16, WHITE, true, 0, 14);
        addTextTo(p, "VERSION", 10, CYAN, true, 0, 5);
        addTextTo(p, "1.0.2", 16, WHITE, true, 0, 14);
        addTextTo(p, "DASHBOARD", 10, CYAN, true, 0, 5);
        addTextTo(p, "Standalone native Android UI — no CandyBar dependency.", 14, MUTED, false, 0, 0);
        content.addView(p);
    }

    private void openLauncherPicker() {
        Intent intent = new Intent("com.novalauncher.THEME");
        intent.setPackage("com.teslacoilsw.launcher");
        try { startActivity(intent); }
        catch (Exception e) {
            new android.app.AlertDialog.Builder(this)
                .setTitle("Launcher settings")
                .setMessage("Nova Launcher tidak ditemukan atau tidak menerima pemilih tema. Buka pengaturan launcher, lalu cari menu Icon style / Icon pack dan pilih Crotcon.")
                .setPositiveButton("OK", null).show();
        }
    }

    private LinearLayout panel() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(round(PANEL, 22));
        return box;
    }
    private LinearLayout stat(String value, String caption) {
        LinearLayout box = panel();
        box.setPadding(dp(14), dp(16), dp(10), dp(14));
        addTextTo(box, value, 20, WHITE, true, 0, 4);
        addTextTo(box, caption, 9, MUTED, true, 0, 0);
        return box;
    }
    private Button actionButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.rgb(4, 12, 27));
        b.setTextSize(13);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setBackground(round(CYAN, 14));
        return b;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private void addText(String value, int size, int color, boolean bold, int top, int bottom) {
        TextView t = text(value, size, color, bold);
        t.setLineSpacing(dp(3), 1f);
        content.addView(t, margin(-1, -2, 0, top, 0, bottom));
    }
    private void addTextTo(LinearLayout parent, String value, int size, int color, boolean bold, int top, int bottom) {
        TextView t = text(value, size, color, bold);
        parent.addView(t, margin(-1, -2, 0, top, 0, bottom));
    }
    private LinearLayout.LayoutParams margin(int w, int h, int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.setMargins(dp(l), dp(t), dp(r), dp(b));
        return p;
    }
    private GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }
    private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }
}
