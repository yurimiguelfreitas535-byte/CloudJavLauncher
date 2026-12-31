
package com.cloudjavlauncher;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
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
            item(menu, s, () -> abrir(s));
        raiz.addView(menu, new LinearLayout.LayoutParams(dp(60), -1));

        area = caixa(true);
        raiz.addView(area, new LinearLayout.LayoutParams(0, -1, 1));
        setContentView(raiz);
        Ponteiro.ligar(this, dados);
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

        if (aba.equals("👤")) contas(painel);
        else if (aba.equals("🎮")) Controles.montar(this, painel, dados);
        else if (aba.equals("🖱")) mouse(painel);
        else if (aba.equals("⚙")) Ajustes.montar(this, painel, dados);
        else if (aba.equals("🎵")) Musica.montar(this, painel, dados);
        else Telas.abrir(this, painel, dados, aba);
    }

    private void inicio() {
        LinearLayout tela = caixa(false);
        area.addView(tela, new LinearLayout.LayoutParams(-1, -1));

        LinearLayout identidade = caixa(true);
        identidade.setGravity(Gravity.CENTER_VERTICAL);
        tela.addView(identidade, new LinearLayout.LayoutParams(0, -1, 1));

        String skinMenu = dados.getString("offline_skin_png", null);
        if (skinMenu != null) {
            ImageView personagem = new ImageView(this);
            try {
                personagem.setImageURI(Uri.parse(skinMenu));
            } catch (Exception ignored) {}
            personagem.setScaleType(ImageView.ScaleType.FIT_CENTER);
            identidade.addView(personagem, new LinearLayout.LayoutParams(dp(150), dp(190)));
        } else {
            TextView dicaSkin = texto("Sua skin aparecerá aqui", 14);
            identidade.addView(dicaSkin);
        }

        String nomeOffline = dados.getString("offline_nome", "");
        TextView nome = texto("CloudJavLauncher" +
                (nomeOffline.isEmpty() ? "" : "\\n" + nomeOffline), 22);
        identidade.addView(nome);

        LinearLayout direita = caixa(true);
        tela.addView(direita, new LinearLayout.LayoutParams(dp(240), -1));
        for (String s : new String[]{"👤 Contas", "📄 Logs", "💲 Doação",
                "⚠ Reportar", "ℹ Info", "📦 Gerenciar"})
            item(direita, s, () -> {
                if (s.equals("👤 Contas")) abrir("👤");
                else avisar("Em breve");
            });
        item(direita, "Baixar 26.3", this::baixar);
        item(direita, "▶ Jogar", this::jogarMinecraft);
    }

    private void contas(LinearLayout p) {
        p.addView(texto("Perfil offline", 22));
        p.addView(texto("Escolha o nome que aparecerá no jogo. Não precisa entrar na Microsoft.", 14));

        EditText nome = new EditText(this);
        nome.setSingleLine(true);
        nome.setTextColor(TEXTO);
        nome.setHintTextColor(0xFFB8D8FF);
        nome.setHint("Seu nome no Minecraft");
        nome.setText(dados.getString("offline_nome", ""));
        nome.setBackground(vidro());
        p.addView(nome, new LinearLayout.LayoutParams(-1, dp(52)));

        p.addView(texto("Skin personalizada (PNG)", 20));
        String skin = dados.getString("offline_skin_png", null);
        if (skin != null) {
            ImageView preview = new ImageView(this);
            preview.setImageURI(Uri.parse(skin));
            preview.setAdjustViewBounds(true);
            preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
            p.addView(preview, new LinearLayout.LayoutParams(dp(128), dp(160)));
        }

        p.addView(botao("Escolher skin PNG", () -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/png");
            startActivityForResult(i, 2);
        }));
        p.addView(botao("Salvar perfil offline", () -> {
            String escolhido = nome.getText().toString().trim();
            if (escolhido.isEmpty()) {
                avisar("Digite um nome para o perfil.");
                return;
            }
            if (escolhido.length() > 16 || !escolhido.matches("[A-Za-z0-9_]+")) {
                avisar("Use até 16 letras, números ou _ no nome.");
                return;
            }
            dados.edit().putString("offline_nome", escolhido).apply();
            avisar("Perfil offline salvo!");
        }));
        p.addView(texto("O modo offline e a aplicação da skin no jogo dependem da integração com o motor Horizon.", 12));
    }

    private void item(LinearLayout pai, String s, Runnable acao) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, 0, 1);
        p.setMargins(0, dp(2), 0, dp(2));
        View b = botao(s, acao);
        b.setPadding(0, 0, 0, 0);
        pai.addView(b, p);
    }

    private void mouse(LinearLayout p) {
        p.addView(texto("Mouse", 22));
        chave(p, "Mouse virtual nos menus", "virtual", true);
        barra(p, "Velocidade do cursor", "velocidade", 25, 300, 25, 100);
        barra(p, "Tamanho do cursor", "tamanho", 50, 200, 5, 100);
        chave(p, "Toque fora dos botões", "toqueFora", true);
        chave(p, "Segurar para atacar ou quebrar", "segurar", false);

        p.addView(texto("Cursor personalizado", 22));
        String cursor = dados.getString("cursor", null);
        if (cursor != null) {
            ImageView imagem = new ImageView(this);
            imagem.setImageURI(Uri.parse(cursor));
            p.addView(imagem, new LinearLayout.LayoutParams(dp(64), dp(64)));
        }
        p.addView(botao("Usar cursor padrão", () -> {
            dados.edit().remove("cursor").apply();
            abrir("🖱");
        }));
        p.addView(botao("Escolher imagem ou GIF", () -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            startActivityForResult(i, 1);
        }));
        chave(p, "Ponta do cursor no centro da imagem", "centro", true);
    }

    @Override
    protected void onActivityResult(int pedido, int resultado, Intent resposta) {
        super.onActivityResult(pedido, resultado, resposta);
        if (resultado != RESULT_OK || resposta == null) return;
        Uri imagem = resposta.getData();
        if (imagem == null) return;
        try {
            getContentResolver().takePersistableUriPermission(imagem,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (SecurityException ignored) {}
        if (pedido == 1) {
            dados.edit().putString("cursor", imagem.toString()).apply();
            abrir("🖱");
        } else if (pedido == 2) {
            dados.edit().putString("offline_skin_png", imagem.toString()).apply();
            abrir("👤");
        }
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
        int atual = dados.getInt(nome, padrao);
        TextView rotulo = texto(titulo + ": " + atual / 100f + "x", 16);
        SeekBar s = new SeekBar(this);
        s.setMax((max - min) / passo);
        s.setProgress((atual - min) / passo);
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


    private void jogarMinecraft() {
        try {
            Intent jogo = new Intent(this, com.lukagejak.horizon.HorizonActivity.class);
            jogo.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(jogo);
        } catch (Exception e) {
            avisar("Não foi possível iniciar o motor: " + e.getMessage());
        }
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
