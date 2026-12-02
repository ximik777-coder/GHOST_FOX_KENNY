package com.ghostfox.kenny.wallpaper;

import android.app.Activity;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private TextView status;
    private Button apply;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(28), dp(28), dp(28), dp(28));
        root.setBackgroundColor(Color.BLACK);

        TextView logo = new TextView(this);
        logo.setText("GHOST FOX KENNY");
        logo.setTextSize(26f);
        logo.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        logo.setTextColor(Color.rgb(0, 255, 136));
        logo.setGravity(Gravity.CENTER);

        TextView sub = new TextView(this);
        sub.setText("живые обои · матрица · снег · северное сияние");
        sub.setTextSize(13f);
        sub.setTypeface(Typeface.MONOSPACE);
        sub.setTextColor(Color.rgb(255, 136, 0));
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, dp(8), 0, dp(28));

        apply = new Button(this);
        apply.setText("ВКЛЮЧИТЬ ОБОИ");
        apply.setTextSize(16f);
        apply.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        apply.setTextColor(Color.BLACK);
        apply.setBackground(rounded(Color.rgb(0, 255, 136), dp(14)));
        apply.setPadding(dp(24), dp(14), dp(24), dp(14));
        apply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openWallpaperPicker();
            }
        });

        status = new TextView(this);
        status.setTextSize(13f);
        status.setTypeface(Typeface.MONOSPACE);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, dp(24), 0, 0);

        TextView hint = new TextView(this);
        hint.setText("Если Xiaomi не применил обои:\nНастройки → Обои → «Живые обои»\n→ выбрать GHOST FOX KENNY.\n\nЕсли экран станет чёрным через время —\nв «Питание и производительность» убери\nэкономию батареи для этого приложения.");
        hint.setTextSize(12f);
        hint.setTypeface(Typeface.MONOSPACE);
        hint.setTextColor(Color.rgb(160, 160, 160));
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, dp(24), 0, 0);

        root.addView(logo);
        root.addView(sub);
        root.addView(apply);
        root.addView(status);
        root.addView(hint);
        setContentView(root);
    }

    private void refreshStatus() {
        boolean ours = isOurWallpaperActive();
        if (ours) {
            status.setText("✔ ОБОИ УЖЕ ВКЛЮЧЕНЫ — КЕННИ ЖИВ");
            status.setTextColor(Color.rgb(0, 255, 136));
            apply.setText("ОТКРЫТЬ НАСТРОЙКИ ОБОЕВ");
        } else {
            status.setText("○ обои ещё не включены");
            status.setTextColor(Color.rgb(255, 136, 0));
            apply.setText("ВКЛЮЧИТЬ ОБОИ");
        }
    }

    private boolean isOurWallpaperActive() {
        try {
            WallpaperManager wm = WallpaperManager.getInstance(this);
            ComponentName cur = wm.getWallpaperInfo() != null ? wm.getWallpaperInfo().getComponent() : null;
            ComponentName mine = new ComponentName(this, KennyWallpaper.class);
            return mine.equals(cur);
        } catch (Exception e) {
            return false;
        }
    }

    private void openWallpaperPicker() {
        ComponentName me = new ComponentName(this, KennyWallpaper.class);
        try {
            Intent i = new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
            i.putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, me);
            startActivity(i);
            return;
        } catch (Exception ignored) {
        }
        try {
            Intent i = new Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER);
            i.putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, me);
            startActivity(i);
            return;
        } catch (Exception ignored) {
        }
        try {
            Intent i = new Intent(Intent.ACTION_SET_WALLPAPER);
            startActivity(i);
            return;
        } catch (Exception ignored) {
        }
        try {
            startActivity(new Intent(Settings.ACTION_DISPLAY_SETTINGS));
        } catch (Exception e) {
            Toast.makeText(this, "Открой: Настройки → Обои → Живые обои", Toast.LENGTH_LONG).show();
        }
    }

    private GradientDrawable rounded(int color, float radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radiusPx);
        return d;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
