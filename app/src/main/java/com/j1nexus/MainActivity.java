package com.j1nexus;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.os.Environment;
import android.content.Intent;
import android.provider.Settings;
import android.content.Context;
import android.app.ActivityManager;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import java.io.File;

public class MainActivity extends Activity {
    private LinearLayout root;
    private TextView stats;
    private int cyan = Color.rgb(0, 220, 235);
    private int bg = Color.rgb(7, 13, 25);

    public void onCreate(Bundle state) {
        super.onCreate(state);
        buildUi();
    }

    private void buildUi() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(20));
        root.setBackgroundColor(bg);

        TextView brand = new TextView(this);
        brand.setText("J1  /  NEXUS");
        brand.setTextColor(cyan);
        brand.setTextSize(27);
        brand.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(brand);

        TextView sub = new TextView(this);
        sub.setText("LEGACY DEVICE CONTROL CENTER  •  KITKAT");
        sub.setTextColor(Color.LTGRAY);
        sub.setTextSize(10);
        sub.setPadding(0, dp(5), 0, dp(22));
        root.addView(sub);

        TextView heading = new TextView(this);
        heading.setText("SYSTEM STATUS");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(14);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(heading);

        stats = new TextView(this);
        stats.setTextColor(Color.rgb(190, 220, 230));
        stats.setTextSize(13);
        stats.setPadding(dp(14), dp(14), dp(14), dp(14));
        stats.setBackground(panel());
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.setMargins(0, dp(10), 0, dp(22));
        root.addView(stats, sp);

        addButton("WI-FI SETTINGS", new View.OnClickListener() {
            public void onClick(View v) { open(Settings.ACTION_WIFI_SETTINGS); }
        });
        addButton("BLUETOOTH SETTINGS", new View.OnClickListener() {
            public void onClick(View v) { open(Settings.ACTION_BLUETOOTH_SETTINGS); }
        });
        addButton("USB / TETHERING SETTINGS", new View.OnClickListener() {
            public void onClick(View v) { open(Settings.ACTION_WIRELESS_SETTINGS); }
        });
        addButton("ANDROID SYSTEM SETTINGS", new View.OnClickListener() {
            public void onClick(View v) { open(Settings.ACTION_SETTINGS); }
        });

        TextView note = new TextView(this);
        note.setText("NEXUS CORE  •  Safe mode\nThis build provides system shortcuts and diagnostics. It does not root the phone or install another operating system.");
        note.setTextColor(Color.GRAY);
        note.setTextSize(11);
        note.setPadding(0, dp(18), 0, 0);
        root.addView(note);
        setContentView(root);
        refreshStats();
    }

    private void addButton(String label, View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(cyan);
        b.setTextSize(12);
        b.setAllCaps(false);
        b.setBackground(panel());
        b.setOnClickListener(listener);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(52));
        p.setMargins(0, 0, 0, dp(10));
        root.addView(b, p);
    }

    private GradientDrawable panel() {
        GradientDrawable d = new GradientDrawable();
        d.setColor(Color.rgb(15, 27, 43));
        d.setCornerRadius(dp(9));
        d.setStroke(dp(1), Color.rgb(0, 100, 125));
        return d;
    }

    private void refreshStats() {
        ActivityManager am = (ActivityManager)getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);
        File path = Environment.getDataDirectory();
        long free = path.getFreeSpace() / (1024L * 1024L);
        stats.setText("DEVICE     Samsung Galaxy J1\n"
            + "MODEL      " + Build.MODEL + "\n"
            + "ANDROID    " + Build.VERSION.RELEASE + "  (API " + Build.VERSION.SDK_INT + ")\n"
            + "RAM FREE   " + (mi.availMem / (1024L * 1024L)) + " MB\n"
            + "STORAGE    " + free + " MB free");
    }

    private void open(String action) {
        try { startActivity(new Intent(action)); }
        catch (Exception e) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
    }

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
}
