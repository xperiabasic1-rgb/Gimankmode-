package com.crotcon.iconpack.activities;

import android.app.Activity;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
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
    private final Handler previewHandler = new Handler();
    private HorizontalScrollView previewScroller;
    private Runnable previewTicker;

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
        top.addView(text("CROTCON", 23, WHITE, true),
                new LinearLayout.LayoutParams(0, -2, 1));
        top.addView(text("💧", 26, CYAN, true));
        root.addView(top);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(8), dp(18), dp(22));
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        root.addView(makeNavigation());
    }

    private LinearLayout makeNavigation() {
        LinearLayout nav = new LinearLayout(this);
        nav.setPadding(dp(10), dp(8), dp(10), dp(10));
        nav.setBackgroundColor(Color.rgb(9, 13, 31));
        String[] labels = {"DASHBOARD", "ABOUT"};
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
        return nav;
    }

    private void showPage(int page) {
        stopPreviewTicker();
        selected = page;
        content.removeAllViews();
        if (page == 0) home(); else about();
        root.removeViewAt(root.getChildCount() - 1);
        root.addView(makeNavigation());
        if (page == 0) startPreviewTicker();
    }

    private void home() {
        addText("PIXEL GRID / ICON SYSTEM", 11, CYAN, true, 4, 12);
        content.addView(text("Your home.\nReimagined.", 32, WHITE, true));
        addText("A clean icon experience with Crotcon's own visual identity.",
                14, MUTED, false, 0, 22);

        LinearLayout hero = panel();
        hero.setPadding(dp(18), dp(20), dp(18), dp(20));
        hero.addView(text("💧", 44, WHITE, true));
        addTextTo(hero, "CROTCON ICON PACK", 18, WHITE, true, 0, 6);
        addTextTo(hero, "Version 1.0.2  •  Pixel Grid", 12, MUTED, false, 0, 16);
        Button apply = actionButton("APPLY ICON PACK");
        apply.setOnClickListener(v -> openLauncherPicker());
        hero.addView(apply, new LinearLayout.LayoutParams(-1, dp(52)));
        content.addView(hero, margin(-1, -2, 0, 0, 0, 22));

        addText("ICON PREVIEW", 11, CYAN, true, 0, 10);
        HorizontalScrollView horizontal = new HorizontalScrollView(this);
        previewScroller = horizontal;
        horizontal.setHorizontalScrollBarEnabled(false);
        horizontal.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        strip.setPadding(dp(2), dp(2), dp(2), dp(10));
        String[] icons = {
            "com_android_contacts", "com_android_camera2", "com_android_settings",
            "com_android_calendar", "com_android_dialer", "com_android_mms",
            "com_android_music", "com_android_gallery3d", "com_android_browser",
            "com_xiaomi_notes", "com_xiaomi_smarthome", "com_android_clock"
        };
        String[] names = {
            "Contacts", "Camera", "Settings", "Calendar", "Phone", "Messages",
            "Music", "Gallery", "Browser", "Notes", "Home", "Clock"
        };
        int shown = 0;
        for (int copy = 0; copy < 2; copy++) {
        for (int i = 0; i < icons.length; i++) {
            int id = getResources().getIdentifier(icons[i], "drawable", getPackageName());
            if (id == 0) continue;
            LinearLayout item = new LinearLayout(this);
            item.setGravity(Gravity.CENTER);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setPadding(dp(9), dp(12), dp(9), dp(8));
            item.setBackground(round(PANEL, 16));
            ImageView image = new ImageView(this);
            image.setImageResource(id);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            item.addView(image, new LinearLayout.LayoutParams(dp(48), dp(48)));
            TextView label = text(names[i], 10, MUTED, false);
            label.setGravity(Gravity.CENTER);
            item.addView(label, margin(dp(66), -2, 0, 7, 0, 0));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.setMargins(0, 0, dp(9), 0);
            strip.addView(item, lp);
            shown++;
        }
        }
        if (shown == 0) {
            addText("Icon artwork will appear here as soon as the icon resources are included in the APK.",
                    13, MUTED, false, 0, 0);
        } else {
            horizontal.addView(strip);
            content.addView(horizontal);
        }
        addText("Crotcon icons keep moving in a continuous loop.",
                12, MUTED, false, 2, 18);
        addText("GETTING STARTED", 11, CYAN, true, 12, 8);
        addText("Tap APPLY ICON PACK, then choose a supported launcher. You can also select Crotcon from your launcher's icon settings.",
                14, MUTED, false, 0, 0);
    }

    private void about() {
        addText("ABOUT CROTCON", 11, CYAN, true, 4, 8);
        content.addView(text("Made for your\nhome screen.", 30, WHITE, true));
        addText("Crotcon is an Android icon pack featuring a distinctive Pixel Grid visual style, designed to give your home screen a consistent new look.",
                14, MUTED, false, 12, 20);

        LinearLayout p = panel();
        p.setPadding(dp(18), dp(18), dp(18), dp(18));
        addTextTo(p, "APP NAME", 10, CYAN, true, 0, 5);
        addTextTo(p, "Crotcon Icon Pack", 16, WHITE, true, 0, 16);
        addTextTo(p, "VERSION", 10, CYAN, true, 0, 5);
        addTextTo(p, "1.0.2", 16, WHITE, true, 0, 16);
        addTextTo(p, "DESIGN", 10, CYAN, true, 0, 5);
        addTextTo(p, "Pixel Grid", 16, WHITE, true, 0, 16);
        addTextTo(p, "PLATFORM", 10, CYAN, true, 0, 5);
        addTextTo(p, "Android", 16, WHITE, true, 0, 0);
        content.addView(p);
        addText("Crotcon • A fresh look for everyday apps.", 12, MUTED, false, 18, 0);
    }

    private void startPreviewTicker() {
        if (previewScroller == null || previewTicker != null) return;
        previewTicker = new Runnable() {
            @Override public void run() {
                if (selected != 0 || previewScroller == null) { stopPreviewTicker(); return; }
                int loopWidth = previewScroller.getChildAt(0).getWidth() / 2;
                if (loopWidth > 0 && previewScroller.getScrollX() >= loopWidth) previewScroller.scrollTo(0, 0);
                else previewScroller.scrollBy(dp(1), 0);
                previewHandler.postDelayed(this, 20);
            }
        };
        previewScroller.post(() -> previewHandler.post(previewTicker));
    }

    private void stopPreviewTicker() {
        if (previewTicker != null) { previewHandler.removeCallbacks(previewTicker); previewTicker = null; }
    }

    @Override protected void onPause() { stopPreviewTicker(); super.onPause(); }
    @Override protected void onResume() { super.onResume(); if (selected == 0) startPreviewTicker(); }
    private void openLauncherPicker() {
        // Current Lawnchair builds expose this public action for direct icon-pack application.
        Intent lawnchair = new Intent("app.lawnchair.APPLY_ICONS");
        lawnchair.putExtra("packageName", getPackageName());
        try {
            startActivity(lawnchair);
            return;
        } catch (ActivityNotFoundException ignored) {
            // Continue to the universal manual-selection guidance below.
        } catch (Exception ignored) {
            // A launcher may reject external apply requests; do not crash the dashboard.
        }

        new android.app.AlertDialog.Builder(this)
            .setTitle("Apply Crotcon")
            .setMessage("Buka pengaturan launcher, masuk ke Icon style / Icon pack, lalu pilih Crotcon. Pada Lawnchair: Home settings > General > Icon style.")
            .setPositiveButton("OK", null)
            .show();
    }

    private LinearLayout panel() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(round(PANEL, 22));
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