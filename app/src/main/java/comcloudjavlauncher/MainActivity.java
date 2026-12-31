package com.cloudjavlauncher;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        LinearLayout raiz = new LinearLayout(this);
        raiz.setFitsSystemWindows(true);
        raiz.setPadding(dp(8), dp(8), dp(8), dp(8));
        raiz.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF041033, 0xFF0B4FB3, 0xFF38BDF8}));

        LinearLayout menu = coluna(raiz, 1);
        for (String nome : new String[]{"Início", "Contas", "Versões", "Controles", "Ajustes"})
            botao(menu, nome, 14);

        LinearLayout centro = coluna(raiz, 2);
        botao(centro, "☁ CloudJavLauncher\nBem-vindo!", 22);

        LinearLayout direita = coluna(raiz, 1);
        botao(direita, "Versão 26.3", 18);
        botao(direita, "Baixar 26.3", 16);
        botao(direita, "▶ Jogar", 20);

        setContentView(raiz);
    }

    private LinearLayout coluna(LinearLayout raiz, int peso) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        raiz.addView(c, new LinearLayout.LayoutParams(0, -1, peso));
        return c;
    }

    private void botao(LinearLayout coluna, String texto, int tamanho) {
        TextView t = new TextView(this);
        t.setText(texto);
        t.setTextSize(tamanho);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        GradientDrawable fundo = new GradientDrawable();
        fundo.setColor(0x44FFFFFF);
        fundo.setCornerRadius(dp(20));
        fundo.setStroke(dp(1), 0x88FFFFFF);
        t.setBackground(fundo);
        t.setOnClickListener(v -> tocar(texto));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, 0, 1);
        p.setMargins(dp(4), dp(4), dp(4), dp(4));
        coluna.addView(t, p);
    }

    private void tocar(String item) {
    if (!item.equals("Baixar 26.3")) {
        avisar("Em breve");
        return;
    }
    android.app.ProgressDialog barra = new android.app.ProgressDialog(this);
    barra.setTitle("Baixando 26.3");
    barra.setProgressStyle(android.app.ProgressDialog.STYLE_HORIZONTAL);
    barra.setCancelable(false);
    barra.show();
    new Thread(() -> {
        try {
            Baixar.cliente("26.3", getFilesDir(),
                p -> runOnUiThread(() -> barra.setProgress(p)));
            runOnUiThread(() -> { barra.dismiss(); avisar("26.3 baixada!"); });
        } catch (Exception e) {
            runOnUiThread(() -> { barra.dismiss(); avisar("Erro: " + e.getMessage()); });
        }
    }).start();
    }
