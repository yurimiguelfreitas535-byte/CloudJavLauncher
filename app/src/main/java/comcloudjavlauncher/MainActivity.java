package com.cloudjavlauncher;

import android.app.Activity;
import android.app.ProgressDialog;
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
        raiz.setBackgroundColor(0xFF0B3D91);

        LinearLayout menu = coluna(raiz, 1);
        for (String nome : new String[]{"Início", "Contas", "Versões", "Controles",
                "Ajustes", "Baixar 26.3", "▶ Jogar"})
            botao(menu, nome, 14);

        LinearLayout centro = coluna(raiz, 3);
        botao(centro, "☁ CloudJavLauncher\nBem-vindo!\nVersão 26.3", 22);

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
        fundo.setCornerRadius(40);
        t.setBackground(fundo);
        t.setOnClickListener(v -> tocar(texto));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, 0, 1);
        p.setMargins(8, 8, 8, 8);
        coluna.addView(t, p);
    }

    private void tocar(String item) {
        if (!item.equals("Baixar 26.3")) {
            avisar("Em breve");
            return;
        }
        ProgressDialog barra = new ProgressDialog(this);
        barra.setTitle("Baixando 26.3");
        barra.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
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

    private void avisar(String texto) {
        Toast.makeText(this, texto, Toast.LENGTH_LONG).show();
    }
}
