package com.nexusaim;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

public class DemoSceneView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final SharedPreferences prefs;
    private final Handler handler = new Handler(Looper.getMainLooper());
    
    // Variáveis para coordenadas dinâmicas do ESP
    private float targetX = -1;
    private float targetY = -1;
    private boolean isTracking = false;

    public DemoSceneView(Context context) {
        super(context);
        prefs = context.getSharedPreferences("nexusaim_settings", Context.MODE_PRIVATE);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    // Método público para atualizar a posição do ESP
    public void updateTargetPosition(float x, float y) {
        this.targetX = x;
        this.targetY = y;
        this.isTracking = true;
        invalidate();
    }

    public void stopTracking() {
        this.isTracking = false;
        invalidate();
    }

    private int accent() {
        int c = prefs.getInt("esp_color", 0);
        if (c == 1) return Color.rgb(255, 190, 40);
        if (c == 2) return Color.rgb(80, 160, 255);
        return Color.rgb(0, 230, 170);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Color.rgb(13, 19, 29));
        float w = getWidth(), h = getHeight(), cx = w / 2f, cy = h / 2f;

        // Desenhar grade de fundo
        paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(1.5f);
        paint.setColor(Color.rgb(45, 59, 77));
        for (int i = 1; i <= 5; i++) {
            float y = h * i / 6f;
            canvas.drawLine(0, y, w, y, paint);
        }

        // Desenhar FOV se ativo
        if (prefs.getBoolean("fov", true)) {
            paint.setColor(Color.WHITE); paint.setStrokeWidth(2f);
            canvas.drawCircle(cx, cy, prefs.getInt("fov_radius", 120), paint);
        }

        // Desenhar o ESP REAL (se estiver rastreando)
        if (isTracking && targetX > 0 && targetY > 0) {
            drawRealEsp(canvas, targetX, targetY);
        } else {
            // Mensagem de status
            paint.setStyle(Paint.Style.FILL); paint.setColor(Color.WHITE); paint.setTextSize(14f);
            canvas.drawText("AGUARDANDO DETECÇÃO DE ALVO...", 20, 30, paint);
        }

        // FPS
        if (prefs.getBoolean("fps", true)) {
            paint.setColor(Color.rgb(0, 230, 170)); paint.setTextSize(14f);
            canvas.drawText("ESP ATIVO • RASTREAMENTO", 20, 50, paint);
        }
    }

    private void drawRealEsp(Canvas canvas, float x, float y) {
        int color = accent();
        float bw = 60f, bh = 120f; // Tamanho do box ESP
        
        paint.setColor(color); 
        paint.setStrokeWidth(3f); 
        paint.setStyle(Paint.Style.STROKE);
        
        // Desenhar o retângulo ao redor do alvo
        RectF box = new RectF(x - bw / 2, y - bh / 2, x + bw / 2, y + bh / 2);
        canvas.drawRoundRect(box, 4, 4, paint);
        
        // Desenhar linha central (opcional, estilo aimbot)
        if (prefs.getBoolean("lines", false)) {
            canvas.drawLine(getWidth() / 2f, getHeight(), x, y, paint);
        }

        // Texto de identificação
        paint.setStyle(Paint.Style.FILL); paint.setColor(Color.WHITE); paint.setTextSize(12f);
        canvas.drawText("ALVO DETECTADO", x - 40, y + bh / 2 + 20, paint);
    }
}