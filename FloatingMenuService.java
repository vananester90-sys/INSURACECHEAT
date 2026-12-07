package com.example.phantomstyle;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

public class FloatingMenuService extends Service {
    private static final String[] STYLES = {"Точка", "Крест", "Крест с зазором", "Круг", "Круг + точка"};
    private static final int[] COLORS = {
        Color.rgb(255, 40, 40), Color.rgb(40, 255, 80), Color.WHITE,
        Color.rgb(0, 230, 255), Color.rgb(255, 235, 40), Color.rgb(255, 60, 255)};

    private WindowManager wm;
    private SharedPreferences sp;
    private int[] th;
    private View panel, body;
    private TextView header;
    private WindowManager.LayoutParams pParams, xParams;
    private CrosshairView xv;
    private boolean expanded = true, xOn;
    private int xStyle, xColor, xSize, xOffX, xOffY;

    @Override public void onCreate() {
        super.onCreate();
        sp = getSharedPreferences("crosshair", MODE_PRIVATE);
        xOn = sp.getBoolean("on", true);
        xStyle = sp.getInt("style", 1);
        xColor = sp.getInt("color", 0);
        xSize = sp.getInt("size", 12);
        xOffX = sp.getInt("ox", 0);
        xOffY = sp.getInt("oy", 0);
        th = Themes.get(this);
        startAsForeground();
        try {
            wm = (WindowManager) getSystemService(WINDOW_SERVICE);
            showCrosshair();
            showPanel();
        } catch (Exception e) {
            stopSelf();
        }
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private int overlayType() {
        return Build.VERSION.SDK_INT >= 26
            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            : WindowManager.LayoutParams.TYPE_PHONE;
    }

    private void startAsForeground() {
        String channel = "insurace_overlay";
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(channel, "Floating menu", NotificationManager.IMPORTANCE_LOW);
            ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch);
        }
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(this, channel) : new Notification.Builder(this);
        b.setContentTitle("INSURACE CHEAT")
            .setContentText("Плавающее окно запущено")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setOngoing(true);
        startForeground(41, b.build());
    }

    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        d.setStroke(2, th[Themes.ACCENT]);
        return d;
    }

    private TextView item(String text, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(dp(8), dp(6), dp(8), dp(6));
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    // ---------- Прицел ----------
    private void showCrosshair() {
        xv = new CrosshairView(this);
        xParams = new WindowManager.LayoutParams(dp(240), dp(240), overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT);
        xParams.gravity = Gravity.CENTER;
        if (Build.VERSION.SDK_INT >= 31) xParams.alpha = 0.8f; // иначе Android 12+ блокирует касания под оверлеем
        wm.addView(xv, xParams);
        applyCrosshair();
    }

    private void applyCrosshair() {
        xv.configure(xStyle, COLORS[xColor], dp(4 + xSize), dp(2));
        xv.setVisibility(xOn ? View.VISIBLE : View.INVISIBLE);
        xParams.x = dp(xOffX);
        xParams.y = dp(xOffY);
        try { wm.updateViewLayout(xv, xParams); } catch (Exception ignored) {}
        sp.edit().putBoolean("on", xOn).putInt("style", xStyle).putInt("color", xColor)
            .putInt("size", xSize).putInt("ox", xOffX).putInt("oy", xOffY).apply();
    }

    // ---------- Панель ----------
    private TextView offsetBtn(String s, final int dx, final int dy) {
        TextView t = item(s, 16, th[Themes.TEXT], true);
        t.setGravity(Gravity.CENTER);
        t.setBackground(bg(th[Themes.BG], 8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        lp.setMargins(dp(2), 0, dp(2), 0);
        t.setLayoutParams(lp);
        t.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (dx == 0 && dy == 0) { xOffX = 0; xOffY = 0; }
                else { xOffX += dx; xOffY += dy; }
                applyCrosshair();
            }
        });
        return t;
    }

    private void refreshOn(TextView onOff) {
        onOff.setText(xOn ? "● Прицел: ВКЛ" : "○ Прицел: ВЫКЛ");
        onOff.setTextColor(xOn ? th[Themes.ACCENT] : th[Themes.MUTED]);
    }

    private void showPanel() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(6), dp(6), dp(6), dp(6));
        box.setMinimumWidth(dp(230));
        box.setBackground(bg(th[Themes.PANEL], 14));

        header = item("INSURACE CHEAT  ▾", 14, th[Themes.TEXT], true);
        header.setBackground(bg(th[Themes.BG], 10));
        box.addView(header);

        LinearLayout b = new LinearLayout(this);
        b.setOrientation(LinearLayout.VERTICAL);
        body = b;
        box.addView(b);

        final TextView onOff = item("", 13, th[Themes.TEXT], true);
        refreshOn(onOff);
        onOff.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { xOn = !xOn; refreshOn(onOff); applyCrosshair(); }
        });
        b.addView(onOff);

        final TextView style = item("Стиль: " + STYLES[xStyle], 13, th[Themes.TEXT], false);
        style.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                xStyle = (xStyle + 1) % STYLES.length;
                style.setText("Стиль: " + STYLES[xStyle]);
                applyCrosshair();
            }
        });
        b.addView(style);

        final TextView color = item("Цвет: ●●●", 13, COLORS[xColor], true);
        color.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                xColor = (xColor + 1) % COLORS.length;
                color.setTextColor(COLORS[xColor]);
                applyCrosshair();
            }
        });
        b.addView(color);

        final TextView sizeLbl = item("Размер: " + (4 + xSize), 13, th[Themes.TEXT], false);
        b.addView(sizeLbl);
        SeekBar sb = new SeekBar(this);
        sb.setMax(36);
        sb.setProgress(xSize);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                xSize = p;
                sizeLbl.setText("Размер: " + (4 + p));
                applyCrosshair();
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        b.addView(sb);

        b.addView(item("Позиция прицела:", 12, th[Themes.MUTED], false));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.addView(offsetBtn("◀", -2, 0));
        row.addView(offsetBtn("▲", 0, -2));
        row.addView(offsetBtn("▼", 0, 2));
        row.addView(offsetBtn("▶", 2, 0));
        row.addView(offsetBtn("⟲", 0, 0));
        b.addView(row);

        TextView close = item("ЗАКРЫТЬ", 12, Color.WHITE, true);
        close.setGravity(Gravity.CENTER);
        close.setBackground(bg(Color.rgb(116, 45, 62), 10));
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(-1, -2);
        cl.setMargins(0, dp(8), 0, 0);
        close.setLayoutParams(cl);
        close.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { stopSelf(); }
        });
        b.addView(close);

        panel = box;
        pParams = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        pParams.gravity = Gravity.TOP | Gravity.LEFT;
        pParams.x = dp(12);
        pParams.y = dp(80);

        header.setOnTouchListener(new View.OnTouchListener() {
            private int startX, startY;
            private float downX, downY;
            private boolean moved;
            @Override public boolean onTouch(View v, MotionEvent e) {
                int a = e.getAction();
                if (a == MotionEvent.ACTION_DOWN) {
                    startX = pParams.x; startY = pParams.y;
                    downX = e.getRawX(); downY = e.getRawY();
                    moved = false;
                    return true;
                }
                if (a == MotionEvent.ACTION_MOVE) {
                    float mx = e.getRawX() - downX, my = e.getRawY() - downY;
                    if (Math.abs(mx) > dp(6) || Math.abs(my) > dp(6)) moved = true;
                    if (moved) {
                        pParams.x = startX + (int) mx;
                        pParams.y = startY + (int) my;
                        wm.updateViewLayout(panel, pParams);
                    }
                    return true;
                }
                if (a == MotionEvent.ACTION_UP) {
                    if (!moved) toggle();
                    return true;
                }
                return false;
            }
        });
        wm.addView(panel, pParams);
    }

    private void toggle() {
        expanded = !expanded;
        body.setVisibility(expanded ? View.VISIBLE : View.GONE);
        header.setText(expanded ? "INSURACE CHEAT  ▾" : "INSURACE  ▸");
        try { wm.updateViewLayout(panel, pParams); } catch (Exception ignored) {}
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        return START_NOT_STICKY;
    }

    @Override public void onDestroy() {
        if (wm != null) {
            if (panel != null) { try { wm.removeView(panel); } catch (Exception ignored) {} }
            if (xv != null) { try { wm.removeView(xv); } catch (Exception ignored) {} }
        }
        stopForeground(true);
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
