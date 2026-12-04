package com.nexusaim;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int OVERLAY_REQUEST = 410;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER);
        page.setPadding(28, 28, 28, 28);
        page.setBackgroundColor(Color.rgb(12, 15, 23));

        TextView title = new TextView(this);
        title.setText("NEXUSAIM ESP");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);
        page.addView(title, new LinearLayout.LayoutParams(-1, 80));

        TextView info = new TextView(this);
        info.setText("Painel flutuante com ESP Real. Use o botão 'Simular Detecção' no painel para testar.");
        info.setTextColor(Color.LTGRAY);
        info.setTextSize(15);
        info.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(-1, -2);
        ip.bottomMargin = 24;
        page.addView(info, ip);

        Button demo = new Button(this);
        demo.setText("ABRIR SIMULADOR ESP");
        page.addView(demo, new LinearLayout.LayoutParams(-1, -2));
        demo.setOnClickListener(v -> startActivity(new Intent(this, DemoActivity.class)));

        Button start = new Button(this);
        start.setText("ATIVAR PAINEL FLUTUANTE");
        page.addView(start, new LinearLayout.LayoutParams(-1, -2));
        start.setOnClickListener(v -> enablePanel());

        Button stop = new Button(this);
        stop.setText("FECHAR PAINEL FLUTUANTE");
        page.addView(stop, new LinearLayout.LayoutParams(-1, -2));
        stop.setOnClickListener(v -> stopService(new Intent(this, FloatingPanelService.class)));
        setContentView(page);
    }

    private void enablePanel() {
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            Intent permission = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivityForResult(permission, OVERLAY_REQUEST);
            return;
        }
        startService(new Intent(this, FloatingPanelService.class));
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, Intent data);
        if (request == OVERLAY_REQUEST && (Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this))) {
            startService(new Intent(this, FloatingPanelService.class));
        }
    }
}