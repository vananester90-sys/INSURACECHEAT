package com.example.phantomstyle;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

public class MainActivity extends Activity {
    private static final long DAY = 24L * 60L * 60L * 1000L;
    private SharedPreferences prefs;
    private int[] th;
    private String pendingPkg = null;

    /** Локальная система ключей. Чтобы добавить новый ключ — добавь строку сюда. */
    private long durationFor(String k) {
        if (k.equalsIgnoreCase("INSURACE")) return DAY;      // 1 день
        // if (k.equalsIgnoreCase("NEWKEY")) return 7 * DAY;  // пример: 7 дней
        return 0;
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("license", MODE_PRIVATE);
        showHome();
    }

    @Override protected void onResume() {
        super.onResume();
        if (pendingPkg != null && (Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this))) {
            String p = pendingPkg;
            pendingPkg = null;
            launchGame(p);
        }
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        d.setStroke(1, th[Themes.ACCENT]);
        return d;
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(size);
        v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        v.setPadding(0, dp(3), 0, dp(3));
        return v;
    }

    private LinearLayout base() {
        th = Themes.get(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(24), dp(16), dp(16));
        root.setBackgroundColor(th[Themes.BG]);
        return root;
    }

    private Button button(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setAllCaps(false);
        b.setTextColor(th[Themes.BTN]);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setBackground(shape(th[Themes.ACCENT], 14));
        return b;
    }

    private void card(LinearLayout parent, View child) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(12), dp(10), dp(12), dp(10));
        box.setBackground(shape(th[Themes.PANEL], 16));
        box.addView(child);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, dp(10), 0, 0);
        parent.addView(box, lp);
    }

    private boolean active() {
        return prefs.getLong("expires", 0) > System.currentTimeMillis();
    }

    private void showHome() {
        LinearLayout root = base();
        TextView title = label("INSURACE CHEAT", 25, th[Themes.TEXT], true);
        title.setLetterSpacing(0.06f);
        root.addView(title);
        root.addView(label("MOBILE CONTROL PANEL  •  BUILD 3.0", 10, th[Themes.MUTED], false));

        String info;
        if (active()) {
            long left = prefs.getLong("expires", 0) - System.currentTimeMillis();
            long h = left / 3600000L, m = (left / 60000L) % 60;
            info = "● ЛИЦЕНЗИЯ АКТИВНА\nКлюч: " + prefs.getString("key", "")
                + "\nДо: " + DateFormat.getDateTimeInstance().format(new Date(prefs.getLong("expires", 0)))
                + "\nОсталось: " + h + " ч " + m + " мин";
        } else {
            info = "● ТРЕБУЕТСЯ АКТИВАЦИЯ\nВведи ключ, чтобы открыть запуск.";
        }
        card(root, label(info, 14, active() ? th[Themes.ACCENT] : th[Themes.TEXT], true));

        Button launch = button("Запустить");
        launch.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (!active()) {
                    Toast.makeText(MainActivity.this, "Сначала активируй ключ", Toast.LENGTH_SHORT).show();
                    showLicense();
                } else {
                    showAppPicker();
                }
            }
        });
        card(root, launch);

        Button license = button("Ввести ключ");
        license.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showLicense(); }
        });
        card(root, license);

        Button theme = button("Тема лаунчера: " + Themes.NAMES[Themes.index(this)]);
        theme.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Themes.next(MainActivity.this);
                showHome();
            }
        });
        card(root, theme);

        Button stop = button("Закрыть плавающее окно");
        stop.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                stopService(new Intent(MainActivity.this, FloatingMenuService.class));
                Toast.makeText(MainActivity.this, "Плавающее окно закрыто", Toast.LENGTH_SHORT).show();
            }
        });
        card(root, stop);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(th[Themes.BG]);
        scroll.addView(root);
        setContentView(scroll);
    }

    private void showAppPicker() {
        PackageManager pm = getPackageManager();
        Intent main = new Intent(Intent.ACTION_MAIN);
        main.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> list = pm.queryIntentActivities(main, 0);
        final List<String[]> apps = new ArrayList<>();
        for (ResolveInfo ri : list) {
            String pkg = ri.activityInfo.packageName;
            if (pkg.equals(getPackageName())) continue;
            apps.add(new String[]{ri.loadLabel(pm).toString(), pkg});
        }
        Collections.sort(apps, new Comparator<String[]>() {
            @Override public int compare(String[] a, String[] b) {
                return a[0].compareToIgnoreCase(b[0]);
            }
        });
        String[] names = new String[apps.size()];
        for (int i = 0; i < names.length; i++) names[i] = apps.get(i)[0];
        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
            .setTitle("Выбери игру")
            .setItems(names, new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int i) {
                    launchGame(apps.get(i)[1]);
                }
            })
            .setNegativeButton("Отмена", null)
            .show();
    }

    private void launchGame(String pkg) {
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            pendingPkg = pkg;
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())));
            Toast.makeText(this, "Разреши «Поверх других приложений» и вернись назад", Toast.LENGTH_LONG).show();
            return;
        }
        Intent service = new Intent(this, FloatingMenuService.class);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(service);
        else startService(service);
        Intent li = getPackageManager().getLaunchIntentForPackage(pkg);
        if (li != null) {
            startActivity(li);
        } else {
            Toast.makeText(this, "Не удалось открыть приложение", Toast.LENGTH_SHORT).show();
        }
    }

    private void showLicense() {
        LinearLayout root = base();
        root.addView(label("АКТИВАЦИЯ КЛЮЧА", 22, th[Themes.TEXT], true));
        root.addView(label("Введи ключ доступа.", 13, th[Themes.MUTED], false));
        final EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setTextColor(th[Themes.TEXT]);
        input.setHintTextColor(th[Themes.MUTED]);
        input.setHint("Ключ");
        input.setPadding(dp(12), dp(8), dp(12), dp(8));
        input.setBackground(shape(th[Themes.PANEL], 12));
        root.addView(input);

        Button activate = button("Активировать");
        activate.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String k = input.getText().toString().trim();
                long d = durationFor(k);
                if (d > 0) {
                    long end = System.currentTimeMillis() + d;
                    prefs.edit().putString("key", k).putLong("expires", end).apply();
                    Toast.makeText(MainActivity.this, "Ключ активирован", Toast.LENGTH_SHORT).show();
                    showHome();
                } else {
                    Toast.makeText(MainActivity.this, "Неверный ключ", Toast.LENGTH_SHORT).show();
                }
            }
        });
        card(root, activate);
        Button back = button("Назад");
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showHome(); }
        });
        card(root, back);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(th[Themes.BG]);
        scroll.addView(root);
        setContentView(scroll);
    }
}
