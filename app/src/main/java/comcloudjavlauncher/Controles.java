package com.cloudjavlauncher;

import android.content.*;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;

public class Controles {
    public static void montar(Context c, LinearLayout tela, SharedPreferences d) {
        tela.setBackground(null);
        LinearLayout p = painel(c, tela, "Layout");
        opcoes(c, p, d, "layout", "CloudJav Padrão", "CloudJav Simples", "CloudJav Tablet");
        botao(c, p, "Importar controles");
        botao(c, p, "Exportar");

        p = painel(c, tela, "Imagens de HUD");
        botao(c, p, "Importar imagens ou .zip");
        botao(c, p, "Exportar imagens");

        p = painel(c, tela, "Controles");
        barra(c, p, d, "Opacidade dos botões", 10, 100, "%", 100);
        barra(c, p, d, "Tamanho dos botões", 50, 200, "%", 100);
        barra(c, p, d, "Sensibilidade da câmera", 25, 300, "%", 100);
        barra(c, p, d, "Tempo para quebrar blocos", 100, 800, " ms", 350);
        chave(c, p, d, "Toque rápido usa / coloca", true);
        chave(c, p, d, "Vibrar ao tocar", false);
        p.addView(texto(c, "Dispositivo de entrada", 16));
        opcoes(c, p, d, "entrada", "Automático", "Toque", "Mouse e teclado", "Controle");
        chave(c, p, d, "Abrir o teclado sozinho", false);
        chave(c, p, d, "Ocultar controles", false);
        chave(c, p, d, "Toque duplo na hotbar troca de mão", true);
        chave(c, p, d, "Botões funcionam em campos de texto", false);
        chave(c, p, d, "Drop do Bedrock", true);
        barra(c, p, d, "Intervalo do drop", 50, 600, " ms", 200);
        chave(c, p, d, "Giroscópio", false);
        p.addView(texto(c, "Menu flutuante", 16));
        opcoes(c, p, d, "menu", "Padrão", "Pequeno", "Escondido");
    }

    static LinearLayout painel(Context c, LinearLayout tela, String titulo) {
        LinearLayout p = new LinearLayout(c);
        p.setOrientation(LinearLayout.VERTICAL);
        p.setPadding(40, 30, 40, 30);
        GradientDrawable f = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x55FFFFFF, 0x18FFFFFF, 0x333B82F6});
        f.setCornerRadius(50);
        f.setStroke(3, 0x77FFFFFF);
        p.setBackground(f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 0, 0, 30);
        tela.addView(p, lp);
        p.addView(texto(c, titulo, 22));
        return p;
    }

    static TextView texto(Context c, String s, int tamanho) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(tamanho);
        t.setTextColor(0xFFFFFFFF);
        t.setPadding(0, 16, 0, 16);
        return t;
    }

    static void botao(Context c, LinearLayout p, String s) {
        TextView t = texto(c, s, 15);
        t.setOnClickListener(v -> Toast.makeText(c, "Em breve", Toast.LENGTH_SHORT).show());
        p.addView(t);
    }

    static void chave(Context c, LinearLayout p, SharedPreferences d, String nome, boolean padrao) {
        Switch s = new Switch(c);
        s.setText(nome);
        s.setTextColor(0xFFFFFFFF);
        s.setPadding(0, 24, 0, 24);
        s.setChecked(d.getBoolean(nome, padrao));
        s.setOnCheckedChangeListener((v, ligado) -> d.edit().putBoolean(nome, ligado).apply());
        p.addView(s);
    }

    static void opcoes(Context c, LinearLayout p, SharedPreferences d, String chave, String... nomes) {
        RadioGroup g = new RadioGroup(c);
        for (int i = 0; i < nomes.length; i++) {
            RadioButton r = new RadioButton(c);
            r.setId(i + 1);
            r.setText(nomes[i]);
            r.setTextColor(0xFFFFFFFF);
            g.addView(r);
        }
        g.check(d.getInt(chave, 1));
        g.setOnCheckedChangeListener((grupo, id) -> d.edit().putInt(chave, id).apply());
        p.addView(g);
    }

    static void barra(Context c, LinearLayout p, SharedPreferences d, String nome,
                      int min, int max, String unidade, int padrao) {
        int atual = d.getInt(nome, padrao);
        TextView rotulo = texto(c, nome + ": " + atual + unidade, 16);
        SeekBar s = new SeekBar(c);
        s.setMax(max - min);
        s.setProgress(atual - min);
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int valor, boolean usuario) {
                rotulo.setText(nome + ": " + (min + valor) + unidade);
                d.edit().putInt(nome, min + valor).apply();
            }
            public void onStartTrackingTouch(SeekBar b) {}
            public void onStopTrackingTouch(SeekBar b) {}
        });
        p.addView(rotulo);
        p.addView(s);
    }
}
