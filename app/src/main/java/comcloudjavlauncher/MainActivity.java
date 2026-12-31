package com.cloudjavlauncher;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private LinearLayout conteudo;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        raiz.setFitsSystemWindows(true);
        raiz.setPadding(dp(12), dp(12), dp(12), dp(12));
        raiz.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF041033, 0xFF0B4FB3, 0xFF38BDF8}));

        LinearLayout abas = new LinearLayout(this);
        String[] nomes = {"Jogar", "Controles", "Mouse", "Vídeo", "Música", "Tema", "Ajustes"};
        for (String nome : nomes) {
            TextView aba = vidro(nome, 14);
            aba.setOnClickListener(v -> abrir(nome));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(48), 1);
            p.setMargins(dp(3), 0, dp(3), 0);
            abas.addView(aba, p);
        }
        raiz.addView(abas);

        ScrollView rolagem = new ScrollView(this);
        conteudo = new LinearLayout(this);
        conteudo.setOrientation(LinearLayout.VERTICAL);
        rolagem.addView(conteudo);
        raiz.addView(rolagem, new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(raiz);
        abrir("Jogar");
    }

    private void abrir(String aba) {
        conteudo.removeAllViews();
        String[] itens;
        switch (aba) {
            case "Jogar": itens = new String[]{"Contas", "Baixar 26.3", "Logs", "Gerenciar", "▶ Jogar"}; break;
            case "Controles": itens = new String[]{"Layout padrão", "Importar controles", "Exportar"}; break;
            case "Mouse": itens = new String[]{"Mouse virtual", "Velocidade do cursor", "Cursor personalizado"}; break;
            case "Vídeo": itens = new String[]{"Resolução", "Renderizador"}; break;
            case "Música": itens = new String[]{"Minhas músicas", "Favoritas", "Playlists"}; break;
            case "Tema": itens = new String[]{"Fonte", "Opacidade", "Papel de parede"}; break;
            default: itens = new String[]{"Segundo plano", "Limpar cache", "Discord"};
        }
        for (String item : itens) {
            TextView cartao = vidro(item, 18);
            cartao.setOnClickListener(v -> tocar(item));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(58));
            p.setMargins(dp(3), dp(10), dp(3), 0);
            conteudo.addView(cartao, p);
        }
    }

    private void tocar(String item) {
        if (!item.equals("Baixar 26.3")) {
            avisar(item + ": em breve");
            return;
        }
        avisar("Baixando...");
        new Thread(() -> {
            try {
                Baixar.cliente("26.3", getFilesDir());
                runOnUiThread(() -> avisar("26.3 baixada!"));
            } catch (Exception e) {
                runOnUiThread(() -> avisar("Erro: " + e.getMessage()));
            }
        }).start();
    }

    private void avisar(String texto) {
        Toast.makeText(this, texto, Toast.LENGTH_LONG).show();
    }

    // Efeito de vidro
    private TextView vidro(String texto, int tamanho) {
        TextView t = new TextView(this);
        t.setText(texto);
        t.setTextSize(tamanho);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        GradientDrawable fundo = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x66FFFFFF, 0x22FFFFFF, 0x333B82F6});
        fundo.setCornerRadius(dp(22));
        fundo.setStroke(dp(1), 0x88FFFFFF);
        t.setBackground(fundo);
        return t;
    }

    private int dp(int valor) {
        return Math.round(valor * getResources().getDisplayMetrics().density);
    }
}
