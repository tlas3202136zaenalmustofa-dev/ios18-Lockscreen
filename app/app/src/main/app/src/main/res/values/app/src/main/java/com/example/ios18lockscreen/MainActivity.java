package com.example.ios18lockscreen;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.Intent;
import android.net.Uri;
import android.provider.MediaStore;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    LinearLayout root, controls;
    TextView clock, date, widget;
    int clockColor = Color.WHITE;
    int bgColor = Color.rgb(20, 31, 65);
    int widgetMode = 0;
    String[] widgets = {"Cuaca  28°  •  Cerah", "Baterai  85%  •  Kalender", "Agenda  •  Tidak ada acara"};
    int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density); }

    GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    TextView text(String s, int size, int color) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER); return t;
    }
    void refreshClock() {
        clock.setText(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()));
        date.setText(new SimpleDateFormat("EEEE, d MMMM", new Locale("id", "ID")).format(new Date()));
    }
    void updatePreview() {
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{bgColor, Color.rgb(7, 12, 28)}));
        clock.setTextColor(clockColor); widget.setText(widgets[widgetMode]);
        refreshClock();
    }
    void button(LinearLayout parent, String label, Runnable action) {
        Button b = new Button(this); b.setText(label); b.setAllCaps(false);
        b.setOnClickListener(v -> action.run());
        parent.addView(b, new LinearLayout.LayoutParams(-1, dp(48)));
    }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(18), dp(20), dp(12)); root.setGravity(Gravity.CENTER_HORIZONTAL);
        setContentView(root);

        TextView heading = text("LOCK SCREEN STUDIO", 13, Color.LTGRAY);
        heading.setTypeface(null, Typeface.BOLD);
        root.addView(heading);

        View space = new View(this); root.addView(space, new LinearLayout.LayoutParams(1, dp(34)));
        date = text("", 16, Color.WHITE); root.addView(date);
        clock = text("09:41", 76, Color.WHITE); clock.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        root.addView(clock);
        widget = text(widgets[0], 14, Color.WHITE);
        widget.setPadding(dp(12), dp(12), dp(12), dp(12)); widget.setBackground(rounded(0x553FFFFFF, 18));
        LinearLayout.LayoutParams wp = new LinearLayout.LayoutParams(-1, dp(58));
        wp.setMargins(dp(12), dp(24), dp(12), dp(0)); root.addView(widget, wp);

        TextView hint = text("PREVIEW • Tampilan kustomisasi", 11, 0xFFCFD5E8);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, dp(40));
        hp.topMargin = dp(20); root.addView(hint, hp);

        controls = new LinearLayout(this); controls.setOrientation(LinearLayout.VERTICAL);
        controls.setPadding(0, dp(8), 0, 0); root.addView(controls, new LinearLayout.LayoutParams(-1, -2));
        button(controls, "Warna jam: Putih / Biru", () -> {
            clockColor = clockColor == Color.WHITE ? Color.rgb(130, 190, 255) : Color.WHITE; updatePreview();
        });
        button(controls, "Ganti gaya jam", () -> {
            clock.setTypeface(clock.getTypeface().getStyle() == Typeface.NORMAL ?
                Typeface.create("sans-serif", Typeface.BOLD) :
                Typeface.create("sans-serif-light", Typeface.NORMAL));
        });
        button(controls, "Ganti widget", () -> { widgetMode = (widgetMode + 1) % widgets.length; updatePreview(); });
        button(controls, "Ganti warna wallpaper", () -> {
            bgColor = bgColor == Color.rgb(20,31,65) ? Color.rgb(75,32,92) :
                (bgColor == Color.rgb(75,32,92) ? Color.rgb(20,75,73) : Color.rgb(20,31,65));
            updatePreview();
        });
        button(controls, "Pilih foto wallpaper", () -> {
            Intent i = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(i, 42);
        });
        button(controls, "Terapkan sebagai wallpaper", () -> {
            Toast.makeText(this, "Untuk memasang foto, pilih wallpaper dari pengaturan Android. Preview ini tidak mengganti lockscreen sistem.", Toast.LENGTH_LONG).show();
        });
        updatePreview();
    }
    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 42 && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            try {
                android.graphics.Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                root.setBackground(new android.graphics.drawable.BitmapDrawable(getResources(), bitmap));
            } catch (Exception e) {
                Toast.makeText(this, "Foto tidak dapat dibuka", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
