package com.cloudjavlauncher;

import android.app.Activity;
import android.app.ProgressDialog;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    // TROQUE AS CORES AQUI (deixe o 0xFF na frente)
    int FUNDO = 0xFF3D0502;
    int BOTAO = 0xFF1E0302;
    int JOGAR = 0xFFA86400;
    int TEXTO = 0xFFFFFFFF;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        LinearLayout raiz = new LinearLayout(this);
        raiz.setFitsSystemWindows(true);
        raiz.setBackgroundColor(FUNDO);

        LinearLayout esquerda = grupo(raiz, true, dp(64), -1, 0);
        for (String s : new String[]{"▶", "🎮", "🖱", "📦", "🖥", "🎵", "🎨", "⚙"})
            botao(esquerda, s, BOTAO, 1);

        LinearLayout meio = grupo(raiz, true, 0, -1, 1);
        TextView nome = new TextView(this);
        nome.setText("CloudJavLauncher");
        nome.setTextColor(TEXTO);
        nome.setTextSize(18);
        nome.setPadding(dp(12), dp(12), 0, 0);
        meio.addView(nome);

        LinearLayout direita = grupo(raiz, true, dp(240), -1, 0);
        for (String s : new String[]{"👤 Contas", "📄 Logs", "💲 Doação",
                "⚠ Reportar", "ℹ Info", "📦 Gerenciar"})
            botao(direita, s, BOTAO, 1);

        LinearLayout baixo = grupo(direita, false, -1, 0, 1.4f);
        botao(baixo, "Versões\n26.3", BOTAO, 1);
        botao(baixo, "▶ Jogar", JOGAR, 1);

        setContentView(raiz);
    }

    private LinearLayout grupo(LinearLayout pai, boolean vertical, int largura, int altura, float peso) {
        LinearLayout g = new LinearLayout(this);
        g.setOrientation(vertical ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        pai.addView(g, new LinearLayout.LayoutParams(largura, altura, peso));
        return g;
    }

    private void botao(LinearLayout pai, String texto, int cor, float peso) {
        TextView t = new TextView(this);
        t.setText(texto);
        t.setTextColor(TEXTO);
        t.setTextSize(14);
        t.setGravity(Gravity.CENTER);
        GradientDrawable f = new GradientDrawable();
        f.setColor(cor);
        f.setCornerRadius(dp(16));
        t.setBackground(f);
        t.setOnClickListener(v -> tocar(texto));
        boolean vertical = pai.getOrientation() == LinearLayout.VERTICAL;
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                vertical ? -1 : 0, vertical ? 0 : -1, peso);
        p.setMargins(dp(4), dp(3), dp(4), dp(3));
        pai.addView(t, p);
    }

    private void tocar(String item) {
        if (!item.startsWith("Versões")) {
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

    private void avisar(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
