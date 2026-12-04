package com.nexusaim;

import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

public class FloatingPanelService extends Service {
    private static final String PREFS = "nexusaim_settings";
    private WindowManager wm;
    private View panel;
    private WindowManager.LayoutParams params;
    private int downX, downY, startX, startY;
    private DemoSceneView sceneView; // Referência ao visualizador

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        createPanel();
    }

    private GradientDrawable background() {
        GradientDrawable d = new GradientDrawable();
        d.setColor(Color.rgb(18, 22, 32));
        d.setCornerRadius(22);
        d.setStroke(2, Color.rgb(0, 210, 170));
        return d;
    }

    private TextView label(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setPadding(12, 9, 12, 9);
        return t;
    }

    private void addToggle(LinearLayout parent, String title, String key, boolean defaultValue) {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        Switch toggle = new Switch(this);
        toggle.setText(title);
        toggle.setTextColor(Color.WHITE);
        toggle.setPadding(8, 7, 8, 7);
        toggle.setChecked(prefs.getBoolean(key, defaultValue));
        toggle.setOnCheckedChangeListener((button, checked) -> prefs.edit().putBoolean(key, checked).apply());
        parent.addView(toggle);
    }

    private void createPanel() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(12, 8, 12, 12);
        box.setBackground(background());

        TextView header = label("NEXUSAIM • ESP REAL", 15, Color.WHITE);
        header.setTypeface(null, Typeface.BOLD);
        box.addView(header);
        
        // Adicionar visualizador direto no painel para teste
        sceneView = new DemoSceneView(this);
        LinearLayout.LayoutParams viewParams = new LinearLayout.LayoutParams(-1, 200);
        viewParams.topMargin = 10;
        box.addView(sceneView, viewParams);

        header.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                downX = (int)e.getRawX(); downY = (int)e.getRawY();
                startX = params.x; startY = params.y; return true;
            }
            if (e.getAction() == MotionEvent.ACTION_MOVE) {
                params.x = startX + (int)e.getRawX() - downX;
                params.y = startY + (int)e.getRawY() - downY;
                wm.updateViewLayout(panel, params); return true;
            }
            return e.getAction() == MotionEvent.ACTION_UP;
        });

        box.addView(label("CONTROLES DO ESP", 12, Color.rgb(0, 210, 170)));
        
        // Botão para testar o ESP
        Button testEsp = new Button(this);
        testEsp.setText("SIMULAR DETECÇÃO (TESTE)");
        testEsp.setBackgroundColor(Color.rgb(0, 210, 170));
        testEsp.setTextColor(Color.BLACK);
        testEsp.setOnClickListener(v -> {
            // Simula uma detecção em uma posição aleatória dentro do painel
            if (sceneView != null) {
                float randomX = (float) Math.random() * sceneView.getWidth();
                float randomY = (float) Math.random() * sceneView.getHeight();
                sceneView.updateTargetPosition(randomX, randomY);
            }
        });
        box.addView(testEsp);

        addToggle(box, "Caixas demonstrativas", "boxes", true);
        addToggle(box, "Linhas demonstrativas", "lines", false);
        addToggle(box, "Distâncias fictícias", "distances", true);
        addToggle(box, "Esqueletos demonstrativos", "skeletons", false);
        box.addView(label("FERRAMENTAS VISUAIS", 12, Color.rgb(0, 210, 170)));
        addToggle(box, "Círculo FOV ilustrativo", "fov", true);
        addToggle(box, "FPS do simulador", "fps", true);

        Button open = new Button(this);
        open.setText("ABRIR CENA DE DEMONSTRAÇÃO");
        open.setOnClickListener(v -> {
            Intent i = new Intent(this, DemoActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        });
        box.addView(open);

        Button close = new Button(this);
        close.setText("FECHAR PAINEL");
        close.setOnClickListener(v -> stopSelf());
        box.addView(close);

        int type = android.os.Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        params = new WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT, type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 20; params.y = 120;
        panel = box;
        wm.addView(panel, params);
    }

    @Override public void onDestroy() {
        if (panel != null && wm != null) {
            try { wm.removeView(panel); } catch (IllegalArgumentException ignored) { }
            panel = null;
        }
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}