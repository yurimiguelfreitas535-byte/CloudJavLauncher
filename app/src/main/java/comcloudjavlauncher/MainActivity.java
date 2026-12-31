package com.cloudjavlauncher;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {
    // SUAS CORES
    int TEXTO = 0xFFFFFFFF;
    int[] FUNDO = {0xFF041033, 0xFF0B4FB3, 0xFF38BDF8};

    private LinearLayout area;
    private SharedPreferences dados;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        dados = getSharedPreferences("config", MODE_PRIVATE);
        LinearLayout raiz = new LinearLayout(this);
        raiz.setFitsSystemWindows(true);
        raiz.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR, FUNDO));

        LinearLayout menu = caixa(true);
        for (String s : new String[]{"▶", "🎮", "🖱", "📦", "🖥", "🎵", "🎨", "⚙"})
            menu.addView(botao(s, () -> abrir(s)), new LinearLayout.LayoutParams(-1, 0, 1));
        raiz.addView(menu, new LinearLayout.LayoutParams(dp(60), -1));

        area = caixa(true);
        raiz.addView(area, new LinearLayout.LayoutParams(0, -1, 1));
        setContentView(raiz);
        abrir("▶");
    }

    private void abrir(String aba) {
        area.removeAllViews();
        if (aba.equals("▶")) {
            inicio();
            return;
        }
        LinearLayout painel = caixa(true);
        painel.setBackground(vidro());
        painel.setPadding(dp(16), dp(12), dp(16), dp(12));
        ScrollView rolagem = new ScrollView(this);
        rolagem.addView(painel);
        area.addView(rolagem);

        if (aba.equals("🎮")) Controles.montar(this, painel, dados);
        else if (aba.equals("🖱")) mouse(painel);
        else painel.addView(texto("Em breve", 18));
    }

    private void inicio() {
        area.addView(texto("CloudJavLauncher", 22));
        for (String s : new String[]{"👤 Contas", "📄 Logs", "ℹ Info"})
            area.addView(botao(s, () -> avisar("Em breve")),
                    new LinearLayout.LayoutParams(-1, 0, 1));
        area.addView(botao("Baixar 26.3", this::baixar), new LinearLayout.LayoutParams(-1, 0, 1));
        area.addView(botao("▶ Jogar", () -> avisar("Em breve")),
                new LinearLayout.LayoutParams(-1, 0, 1));
    }

    private void mouse(LinearLayout p) {
        p.addView(texto("Mouse", 22));
        chave(p, "Mouse virtual nos menus", "virtual", true);
        barra(p, "Velocidade do cursor", "velocidade", 25, 300, 25, 100);
        barra(p, "Tamanho do cursor", "tamanho", 50, 200, 5, 100);
        chave(p, "Toque fora dos botões", "toqueFora", true);
        chave(p, "Segurar para atacar ou quebrar", "segurar", false);
    }

    private void chave(LinearLayout p, String titulo, String nome, boolean padrao) {
        Switch s = new Switch(this);
        s.setText(titulo);
        s.setTextColor(TEXTO);
        s.setPadding(0, dp(12), 0, dp(12));
        s.setChecked(dados.getBoolean(nome, padrao));
        s.setOnCheckedChangeListener((v, ligado) -> dados.edit().putBoolean(nome, ligado).apply());
        p.addView(s);
    }

    private void barra(LinearLayout p, String titulo, String nome,
                       int min, int max, int passo, int padrao) {
        TextView rotulo = texto("", 16);
        SeekBar s = new SeekBar(this);
        s.setMax((max - min) / passo);
        int atual = dados.getInt(nome, padrao);
        s.setProgress((atual - min) / passo);
        rotulo.setText(titulo + ": " + atual / 100f + "x");
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int valor, boolean usuario) {
                int novo = min + valor * passo;
                rotulo.setText(titulo + ": " + novo / 100f + "x");
                dados.edit().putInt(nome, novo).apply();
            }
            public void onStartTrackingTouch(SeekBar b) {}
            public void onStopTrackingTouch(SeekBar b) {}
        });
        p.addView(rotulo);
        p.addView(s);
    }

    private void baixar() {
        ProgressDialog d = new ProgressDialog(this);
        d.setTitle("Baixando 26.3");
        d.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        d.setCancelable(false);
        d.show();
        new Thread(() -> {
            try {
                Baixar.cliente("26.3", getFilesDir(),
                        n -> runOnUiThread(() -> d.setProgress(n)));
                runOnUiThread(() -> { d.dismiss(); avisar("26.3 baixada!"); });
            } catch (Exception e) {
                runOnUiThread(() -> { d.dismiss(); avisar("Erro: " + e.getMessage()); });
            }
        }).start();
    }

    private LinearLayout caixa(boolean vertical) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(vertical ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        l.setPadding(dp(4), dp(4), dp(4), dp(4));
        return l;
    }

    private GradientDrawable vidro() {
        GradientDrawable f = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x55FFFFFF, 0x18FFFFFF, 0x333B82F6});
        f.setCornerRadius(dp(20));
        f.setStroke(dp(1), 0x77FFFFFF);
        return f;
    }

    private TextView texto(String s, int tamanho) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(tamanho);
        t.setTextColor(TEXTO);
        t.setPadding(0, dp(6), 0, dp(6));
        return t;
    }

    private View botao(String s, Runnable acao) {
        TextView t = texto(s, 15);
        t.setGravity(Gravity.CENTER);
        t.setBackground(vidro());
        t.setOnClickListener(v -> acao.run());
        return t;
    }

    private void avisar(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
