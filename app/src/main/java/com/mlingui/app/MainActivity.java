package com.mlingui.app;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(12, 13, 24);
    private final int muted = Color.rgb(165, 170, 195);
    private LinearLayout root;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(17, 18, 36));
        getWindow().setNavigationBarColor(bg);
        getWindow().getDecorView().setSystemUiVisibility(0);
        showHome();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void showHome() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 28, 22, 18);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(31, 24, 65), bg, Color.rgb(10, 29, 48)}));
        setContentView(root);

        TextView brand = text("MLINGUI", 13, Color.rgb(190, 178, 255), true);
        brand.setLetterSpacing(.22f);
        root.addView(brand);

        TextView title = text("Make your Android\nyour own.", 30, Color.WHITE, true);
        title.setPadding(0, 14, 0, 8);
        root.addView(title);
        root.addView(text("A customization space for your device.", 14, muted, false));

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(20, 20, 20, 20);
        hero.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(104, 73, 190), Color.rgb(35, 76, 139), Color.rgb(20, 35, 63)}));
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, 174);
        hp.topMargin = 26;
        root.addView(hero, hp);
        hero.addView(text("GRADIENT COLLECTION", 11, Color.WHITE, true));
        TextView heroTitle = text("Color in motion.", 25, Color.WHITE, true);
        heroTitle.setPadding(0, 12, 0, 4);
        hero.addView(heroTitle);
        hero.addView(text("Five live wallpaper styles", 13, Color.rgb(230,230,245), false));

        TextView section = text("EXPLORE", 12, muted, true);
        section.setPadding(0, 28, 0, 12);
        root.addView(section);

        addFeature("◈", "Icon Pack", "A unified icon style for compatible launchers", "Coming next");
        addFeature("▦", "Widgets", "Useful widgets with a matching visual system", "Coming next");
        addFeature("✦", "Live Wallpapers", "Five Gradient motion wallpapers", "In development");

        TextView foot = text("MLINGUI  •  ANDROID CUSTOMIZATION", 10, muted, true);
        foot.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-1, -2);
        fp.topMargin = 20;
        root.addView(foot, fp);
    }

    private void addFeature(String symbol, String name, String desc, String status) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(16, 13, 16, 13);
        card.setBackground(shape(Color.rgb(29, 31, 51), 22));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.bottomMargin = 10;
        root.addView(card, cp);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView icon = text(symbol, 23, Color.rgb(190, 168, 255), true);
        top.addView(icon, new LinearLayout.LayoutParams(42, -2));
        TextView label = text(name, 17, Color.WHITE, true);
        top.addView(label, new LinearLayout.LayoutParams(0, -2, 1));
        top.addView(text(status, 10, Color.rgb(190, 168, 255), true));
        card.addView(top);
        TextView detail = text(desc, 12, muted, false);
        detail.setPadding(42, 5, 0, 0);
        card.addView(detail);
    }
}
