package com.j1nexus;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.os.Environment;
import android.content.Intent;
import android.content.ComponentName;
import android.database.Cursor;
import android.provider.OpenableColumns;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.FileOutputStream;
import android.content.Context;
import android.content.pm.PackageManager;
import android.app.ActivityManager;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import android.net.Uri;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.Toast;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import java.io.File;

public class MainActivity extends Activity {
    private LinearLayout root, content;
    private WebView games;
    private TextView stats;
    private int cyan = Color.rgb(0, 220, 235);
    private int bg = Color.rgb(7, 13, 25);
    private static final String NETMOD_PACKAGE = "com.netmod.syna";
    private String pendingGameTitle = "";
    private String pendingGamePlatform = "";
    private static final int PICK_GAME_ROM = 7319;

    public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        dashboard();
    }

    private void base(String title) {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg);
        TextView brand = new TextView(this);
        brand.setText("J1  /  NEXUS");
        brand.setTextColor(cyan); brand.setTextSize(25);
        brand.setTypeface(Typeface.DEFAULT_BOLD);
        brand.setPadding(dp(16), dp(14), dp(16), dp(2));
        root.addView(brand);
        TextView sub = new TextView(this);
        sub.setText(title + "   •   KITKAT API 19");
        sub.setTextColor(Color.LTGRAY); sub.setTextSize(10);
        sub.setPadding(dp(17), 0, dp(17), dp(12));
        root.addView(sub);
    }

    private void dashboard() {
        base("RETRO CONSOLE / CONTROL CENTER");
        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(15), dp(5), dp(15), dp(18));
        scroll.addView(content);
        TextView head = label("SYSTEM TELEMETRY", 14, Color.WHITE);
        content.addView(head);
        stats = label("", 13, Color.rgb(190,220,230));
        stats.setPadding(dp(13),dp(13),dp(13),dp(13)); stats.setBackground(panel());
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1,-2); sp.setMargins(0,dp(8),0,dp(14)); content.addView(stats,sp);
        add("🎮  NEXUS ARCADE — BIBLIOTECA", new View.OnClickListener(){ public void onClick(View v){ arcade(); }});
        add("🌐  NETMOD — ABRIR SERVICIO", new View.OnClickListener(){ public void onClick(View v){ openNetMod(); }});
        add("📡  WIFI / CONECTIVIDAD", new View.OnClickListener(){ public void onClick(View v){ open(SettingsAction.WIFI); }});
        add("🔌  USB / COMPARTIR INTERNET", new View.OnClickListener(){ public void onClick(View v){ open(SettingsAction.WIRELESS); }});
        add("🕹  GAMEPAD / BLUETOOTH", new View.OnClickListener(){ public void onClick(View v){ open(SettingsAction.BLUETOOTH); }});
        add("📁  ARCHIVOS DEL DISPOSITIVO", new View.OnClickListener(){ public void onClick(View v){ openFiles(); }});
        add("⚙  AJUSTES DEL SISTEMA", new View.OnClickListener(){ public void onClick(View v){ open(SettingsAction.ALL); }});
        TextView note = label("NEXUS CORE · MODO SEGURO\nNetMod se inicia como aplicación independiente cuando está instalado y es compatible. El tethering USB requiere activación desde Android. Gamepad: cruceta/Enter o botones del mando.", 11, Color.GRAY);
        note.setPadding(0,dp(12),0,0); content.addView(note);
        root.addView(scroll, new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root); refreshStats();
    }

    private static class SettingsAction { static final int WIFI=1, WIRELESS=2, BLUETOOTH=3, ALL=4; }
    private void open(int action) {
        String s = action==1 ? "android.settings.WIFI_SETTINGS" :
                   action==2 ? "android.settings.WIRELESS_SETTINGS" :
                   action==3 ? "android.settings.BLUETOOTH_SETTINGS" : "android.settings.SETTINGS";
        try { startActivity(new Intent(s)); } catch(Exception e) { startActivity(new Intent("android.settings.SETTINGS")); }
    }
    private void openNetMod() {
        try {
            Intent i = getPackageManager().getLaunchIntentForPackage(NETMOD_PACKAGE);
            if (i != null) { startActivity(i); }
            else {
                new android.app.AlertDialog.Builder(this).setTitle("NetMod no está disponible")
                    .setMessage("No se encontró NetMod instalado. El APK proporcionado requiere una versión de Android más nueva que KitKat (API 19), por lo que no se puede instalar en este J1. J1 NEXUS no modifica ni suplanta el servicio.")
                    .setPositiveButton("Entendido", null).show();
            }
        } catch(Exception e) { Toast.makeText(this,"No se pudo abrir NetMod",Toast.LENGTH_LONG).show(); }
    }
    private void openFiles() {
        try { Intent i = new Intent("android.intent.action.GET_CONTENT"); i.setType("*/*"); startActivity(Intent.createChooser(i,"Explorar archivos")); }
        catch(Exception e) { Toast.makeText(this,"Explorador no disponible",Toast.LENGTH_SHORT).show(); }
    }
    private void arcade() {
        base("ARCADE / GAMEPAD READY");
        TextView hint=label("Elegí uno de los juegos homebrew incluidos o cargá un archivo propio. NEXUS copia el juego a su carpeta y lo envía a RetroArch.",11,Color.LTGRAY);
        hint.setPadding(dp(14),dp(8),dp(14),dp(8)); root.addView(hint);
        games = new WebView(this);
        games.getSettings().setJavaScriptEnabled(true);
        games.getSettings().setDomStorageEnabled(false);
        games.addJavascriptInterface(new NexusBridge(), "NexusBridge");
        games.setBackgroundColor(bg);
        games.setWebViewClient(new WebViewClient());
        root.addView(games,new LinearLayout.LayoutParams(-1,0,1));
        Button back=new Button(this); back.setText("VOLVER AL PANEL"); back.setTextColor(cyan); back.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(games!=null){games.destroy();games=null;} dashboard();}});
        root.addView(back);
        setContentView(root);
        games.loadUrl("file:///android_asset/arcade/index.html");
    }

    private class NexusBridge {
        @JavascriptInterface
        public void playBundledGame(String fileName, String title) {
            runOnUiThread(new Runnable() { public void run() {
                try {
                    File dir = getExternalFilesDir("roms");
                    if (dir == null) throw new Exception("Almacenamiento externo no disponible");
                    if (!dir.exists() && !dir.mkdirs()) throw new Exception("No se pudo crear la carpeta de juegos");
                    String lowerName = fileName == null ? "" : fileName.toLowerCase();
                    String romExt = lowerName.endsWith(".bin") ? ".md" : lowerName.endsWith(".gbc") ? ".gbc" : lowerName.endsWith(".gb") ? ".gb" : ".nes";
                    File target = new File(dir, safeFileName(title) + romExt);
                    InputStream in = getAssets().open("roms/" + fileName);
                    OutputStream out = new FileOutputStream(target);
                    byte[] buffer = new byte[8192]; int count;
                    while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
                    out.flush(); in.close(); out.close();
                    pendingGameTitle = title;
                    launchRetroArch(target);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "No se pudo iniciar el juego incluido: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }});
        }
        @JavascriptInterface
        public void chooseGame(String title, String platform) {
            pendingGameTitle = title; pendingGamePlatform = platform;
            runOnUiThread(new Runnable() { public void run() {
                try {
                    Intent pick = new Intent(Intent.ACTION_GET_CONTENT);
                    pick.setType("*/*"); pick.addCategory(Intent.CATEGORY_OPENABLE);
                    startActivityForResult(Intent.createChooser(pick, "Elegí el archivo de " + pendingGameTitle), PICK_GAME_ROM);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "No hay selector de archivos disponible", Toast.LENGTH_LONG).show();
                }
            }});
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PICK_GAME_ROM || resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        InputStream in = null;
        OutputStream out = null;
        try {
            File dir = getExternalFilesDir("roms");
            if (dir == null) throw new Exception("Almacenamiento externo no disponible");
            if (!dir.exists() && !dir.mkdirs()) throw new Exception("No se pudo crear la carpeta de juegos");
            String ext = extensionForPlatform(pendingGamePlatform);
            File target = new File(dir, safeFileName(pendingGameTitle) + "_" + System.currentTimeMillis() + ext);
            in = getContentResolver().openInputStream(uri);
            if (in == null) throw new Exception("No se pudo leer el archivo elegido");
            out = new FileOutputStream(target);
            byte[] buffer = new byte[8192];
            int count;
            while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            out.flush();
            launchRetroArch(target);
        } catch (Exception e) {
            Toast.makeText(this, "No se pudo importar el juego: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            try { if (in != null) in.close(); } catch (Exception ignored) {}
            try { if (out != null) out.close(); } catch (Exception ignored) {}
        }
    }

    private String extensionForPlatform(String platform) {
        if ("nes".equals(platform)) return ".nes";
        if ("gb".equals(platform)) return ".gb";
        if ("gbc".equals(platform)) return ".gbc";
        if ("gba".equals(platform)) return ".gba";
        if ("md".equals(platform)) return ".md";
        if ("sfc".equals(platform)) return ".sfc";
        return ".rom";
    }

    private String safeFileName(String value) {
        if (value == null) return "game";
        return value.toLowerCase().replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
    }

    private void launchRetroArch(File rom) throws Exception {
        String[] packages = new String[] { "com.retroarch.ra32", "com.retroarch" };
        for (String pkg : packages) {
            if (getPackageManager().getLaunchIntentForPackage(pkg) == null) continue;
            Intent play = new Intent(Intent.ACTION_MAIN);
            play.addCategory(Intent.CATEGORY_LAUNCHER);
            play.setComponent(new ComponentName(pkg, pkg + ".browser.retroactivity.RetroActivityFuture"));
            play.putExtra("ROM", rom.getAbsolutePath());
            play.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try {
                startActivity(play);
                Toast.makeText(this, "Enviado a RetroArch: " + pendingGameTitle, Toast.LENGTH_SHORT).show();
                return;
            } catch (Exception ignored) {
                Intent fallback = getPackageManager().getLaunchIntentForPackage(pkg);
                if (fallback != null) {
                    fallback.putExtra("ROM", rom.getAbsolutePath());
                    startActivity(fallback);
                    return;
                }
            }
        }
        new android.app.AlertDialog.Builder(this)
            .setTitle("RetroArch no está instalado")
            .setMessage("El archivo quedó guardado en la carpeta privada de NEXUS. Instalá RetroArch compatible con Android 4.4 y arquitectura ARM de 32 bits; después volvé a seleccionar el juego.")
            .setPositiveButton("Entendido", null).show();
    }

    private void add(String text, View.OnClickListener listener) {
        Button b = new Button(this); b.setText(text); b.setTextColor(cyan); b.setTextSize(12); b.setAllCaps(false); b.setBackground(panel()); b.setOnClickListener(listener);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,dp(51)); p.setMargins(0,0,0,dp(8)); content.addView(b,p);
    }
    private TextView label(String text,int size,int color) { TextView t=new TextView(this); t.setText(text); t.setTextColor(color); t.setTextSize(size); return t; }
    private GradientDrawable panel() { GradientDrawable d=new GradientDrawable(); d.setColor(Color.rgb(15,27,43)); d.setCornerRadius(dp(9)); d.setStroke(dp(1),Color.rgb(0,100,125)); return d; }
    private void refreshStats() {
        ActivityManager am=(ActivityManager)getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo(); am.getMemoryInfo(mi);
        File path=Environment.getDataDirectory();
        long free=path.getFreeSpace()/(1024L*1024L);
        stats.setText("DEVICE     "+Build.MODEL+"\nANDROID    "+Build.VERSION.RELEASE+" (API "+Build.VERSION.SDK_INT+")\nRAM FREE   "+(mi.availMem/(1024L*1024L))+" MB\nSTORAGE    "+free+" MB free\nNETMOD     "+(getPackageManager().getLaunchIntentForPackage(NETMOD_PACKAGE)!=null?"DETECTADO":"NO INSTALADO / INCOMPATIBLE"));
    }
    private int dp(int v) { return (int)(v*getResources().getDisplayMetrics().density+0.5f); }
    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if(games!=null) {
            if(keyCode==KeyEvent.KEYCODE_BACK){games.destroy();games=null;dashboard();return true;}
            games.dispatchKeyEvent(event); return true;
        }
        return super.onKeyDown(keyCode,event);
    }
}