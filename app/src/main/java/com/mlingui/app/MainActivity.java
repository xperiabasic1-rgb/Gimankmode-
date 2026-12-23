package com.mlingui.app;

import android.app.Activity;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(12, 13, 27);
    private static final int PANEL = Color.rgb(28, 29, 51);
    private static final int MUTED = Color.rgb(166, 171, 196);
    private static final String[] NAMES = {"Black", "Blue", "Dark Green", "Pink", "White"};
    private static final int[][] PALETTES = {
        {0xff17131f, 0xff7151a2, 0xffd4a7df},
        {0xff101a36, 0xff3869c8, 0xff8bd5ff},
        {0xff101f1c, 0xff267a62, 0xffb4df9b},
        {0xff321b34, 0xffc65c9c, 0xffffc1d9},
        {0xffdce6ee, 0xff8ea7c6, 0xfff8fbff}
    };
    private int selected = 1;
    private LinearLayout root;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        selected = getSharedPreferences("mlingui", MODE_PRIVATE).getInt("wallpaper", 1);
        showHome();
    }

    private GradientDrawable gradient(int[] colors, int radius) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, colors);
        d.setCornerRadius(dp(radius));
        return d;
    }
    private GradientDrawable solid(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density + .5f); }
    private TextView label(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l;
    }

    private void showHome() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        root = column();
        root.setPadding(dp(20), dp(22), dp(20), dp(24));
        root.setBackground(gradient(new int[]{0xff21183f, BG, 0xff0b2434}, 0));
        scroll.addView(root); setContentView(scroll);

        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(nav, new LinearLayout.LayoutParams(-1, dp(34)));
        TextView brand = label("✦  MLINGUI", 14, 0xffd2c5ff, true);
        brand.setLetterSpacing(.12f);
        nav.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        TextView about = label("ABOUT  ↗", 11, MUTED, true);
        about.setPadding(dp(12), dp(8), 0, dp(8));
        about.setOnClickListener(v -> showAbout()); nav.addView(about);

        TextView title = label("Make your Android\nyour own.", 30, Color.WHITE, true);
        title.setPadding(0, dp(18), 0, dp(7)); root.addView(title);
        root.addView(label("A little more color, a little more you.", 13, MUTED, false));

        LinearLayout hero = column();
        hero.setPadding(dp(18), dp(18), dp(18), dp(16));
        hero.setBackground(gradient(new int[]{0xff7658d6, 0xff3676b7, 0xff1b345e}, 26));
        LinearLayout.LayoutParams heroP = new LinearLayout.LayoutParams(-1, dp(176));
        heroP.topMargin = dp(22); root.addView(hero, heroP);
        hero.addView(label("GRADIENT COLLECTION   •   05 STYLES", 10, 0xfff0eaff, true));
        TextView h = label("Color in\nmotion.", 26, Color.WHITE, true);
        h.setPadding(0, dp(12), 0, dp(4)); hero.addView(h);
        hero.addView(label("Animated live wallpapers for Android", 12, 0xffe1e8ff, false));

        TextView section = label("PICK YOUR MOOD", 11, MUTED, true);
        section.setLetterSpacing(.1f); section.setPadding(0, dp(24), 0, dp(10)); root.addView(section);
        HorizontalScrollView horizontal = new HorizontalScrollView(this);
        horizontal.setHorizontalScrollBarEnabled(false);
        LinearLayout choices = new LinearLayout(this);
        choices.setOrientation(LinearLayout.HORIZONTAL); horizontal.addView(choices); root.addView(horizontal);
        for (int i = 0; i < NAMES.length; i++) addWallpaperCard(choices, i);

        Button apply = new Button(this);
        apply.setText("Apply live wallpaper  →");
        apply.setTextColor(Color.WHITE); apply.setAllCaps(false); apply.setTextSize(14);
        apply.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        apply.setBackground(gradient(new int[]{0xff8a65ee, 0xff4b79d4}, 18));
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-1, dp(54));
        ap.topMargin = dp(16); root.addView(apply, ap);
        apply.setOnClickListener(v -> applyWallpaper());

        TextView explore = label("MORE TO EXPLORE", 11, MUTED, true);
        explore.setPadding(0, dp(26), 0, dp(10)); root.addView(explore);
        addFeature("◈", "Icon Pack", "Launcher icon themes are coming next.", new int[]{0xff4e438c, 0xff2b315d});
        addFeature("▦", "Widgets", "Matching home-screen widgets are coming next.", new int[]{0xff286b72, 0xff23445e});
        TextView footer = label("MLINGUI  •  MADE FOR ANDROID", 10, 0xff858ba9, true);
        footer.setGravity(Gravity.CENTER); footer.setPadding(0, dp(20), 0, 0); root.addView(footer);
    }

    private void addWallpaperCard(LinearLayout parent, int index) {
        LinearLayout card = column();
        card.setPadding(dp(7), dp(7), dp(7), dp(9));
        card.setBackground(solid(selected == index ? 0xff484064 : PANEL, 20));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(dp(112), dp(164));
        cp.rightMargin = dp(9); parent.addView(card, cp);
        View preview = new View(this);
        preview.setBackground(gradient(PALETTES[index], 15));
        card.addView(preview, new LinearLayout.LayoutParams(-1, 0, 1));
        TextView name = label(NAMES[index], 12, Color.WHITE, true);
        name.setPadding(dp(4), dp(8), 0, 0); card.addView(name);
        TextView state = label(selected == index ? "SELECTED  ✓" : "TAP TO SELECT", 8,
                selected == index ? 0xffd4c3ff : MUTED, true);
        state.setPadding(dp(4), dp(3), 0, 0); card.addView(state);
        card.setOnClickListener(v -> {
            selected = index;
            getSharedPreferences("mlingui", MODE_PRIVATE).edit().putInt("wallpaper", selected).apply();
            showHome();
        });
    }

    private void addFeature(String icon, String name, String desc, int[] colors) {
        LinearLayout card = new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL); card.setPadding(dp(14), dp(13), dp(14), dp(13));
        card.setBackground(solid(PANEL, 20));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(82));
        p.bottomMargin = dp(9); root.addView(card, p);
        TextView glyph = label(icon, 22, Color.WHITE, true);
        glyph.setGravity(Gravity.CENTER); glyph.setBackground(gradient(colors, 15));
        card.addView(glyph, new LinearLayout.LayoutParams(dp(48), dp(48)));
        LinearLayout info = column();
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(0, -2, 1);
        ip.leftMargin = dp(12); card.addView(info, ip);
        info.addView(label(name, 15, Color.WHITE, true));
        TextView detail = label(desc, 10, MUTED, false);
        detail.setPadding(0, dp(4), 0, 0); info.addView(detail);
        card.addView(label("SOON", 9, 0xffc9baff, true));
    }

    private void applyWallpaper() {
        getSharedPreferences("mlingui", MODE_PRIVATE).edit().putInt("wallpaper", selected).apply();
        Intent intent = new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
        intent.putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                new ComponentName(this, GradientWallpaperService.class));
        try { startActivity(intent); }
        catch (Exception e) {
            Toast.makeText(this, "Live wallpaper preview is unavailable on this device.", Toast.LENGTH_LONG).show();
        }
    }

    private void showAbout() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout page = column();
        page.setPadding(dp(22), dp(24), dp(22), dp(24));
        page.setBackground(gradient(new int[]{0xff21183f, BG, 0xff0b2434}, 0));
        scroll.addView(page); setContentView(scroll);
        TextView back = label("←  BACK", 12, 0xffd2c5ff, true);
        back.setOnClickListener(v -> showHome()); page.addView(back);
        TextView title = label("About Mlingui", 28, Color.WHITE, true);
        title.setPadding(0, dp(28), 0, dp(12)); page.addView(title);
        page.addView(label("Mlingui is an Android customization app focused on expressive wallpapers, icons and widgets.", 14, MUTED, false));
        TextView version = label("VERSION 1.1  •  ANDROID", 11, 0xffc7baff, true);
        version.setPadding(0, dp(24), 0, 0); page.addView(version);
        TextView note = label("Icon pack and widgets are still in development. Live wallpaper rendering uses Android's standard WallpaperService.", 12, MUTED, false);
        note.setPadding(0, dp(18), 0, 0); page.addView(note);
    }
}