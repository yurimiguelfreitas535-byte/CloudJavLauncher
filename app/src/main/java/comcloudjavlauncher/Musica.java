package com.cloudjavlauncher;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.view.Gravity;
import android.widget.*;
import java.util.*;

public class Musica {
    static MediaPlayer som;
    static List<String> lista = new ArrayList<>();
    static String atual, titulo = "Nenhuma música", aba = "Músicas";
    static boolean aleatorio, repetir;

    public static void montar(Activity a, LinearLayout tela, SharedPreferences d) {
        tela.removeAllViews();
        tela.setBackground(null);
        tela.setOrientation(LinearLayout.HORIZONTAL);
        lista = new ArrayList<>(d.getStringSet("musicas", new HashSet<>()));
        Collections.sort(lista);

        LinearLayout player = coluna(a);
        player.setBackground(vidro(50));
        player.setPadding(30, 30, 30, 30);
        tela.addView(player, new LinearLayout.LayoutParams(0, -2, 2));

        TextView capa = texto(a, "♫", 72);
        capa.setBackground(vidro(40));
        player.addView(capa, new LinearLayout.LayoutParams(-1, 350));
        TextView nome = texto(a, titulo, 15);
        nome.setSingleLine();
        player.addView(nome);
        SeekBar barra = new SeekBar(a);
        player.addView(barra);
        TextView tempo = texto(a, "0:00 / 0:00", 12);
        player.addView(tempo);

        LinearLayout botoes = new LinearLayout(a);
        player.addView(botoes);
        TextView mistura = botao(a, botoes, "🔀");
        TextView antes = botao(a, botoes, "⏮");
        TextView tocar = botao(a, botoes, "▶");
        TextView depois = botao(a, botoes, "⏭");
        TextView repete = botao(a, botoes, "🔁");
        mistura.setAlpha(aleatorio ? 1 : 0.4f);
        repete.setAlpha(repetir ? 1 : 0.4f);
        mistura.setOnClickListener(v -> mistura.setAlpha((aleatorio = !aleatorio) ? 1 : 0.4f));
        repete.setOnClickListener(v -> repete.setAlpha((repetir = !repetir) ? 1 : 0.4f));
        antes.setOnClickListener(v -> pular(a, -1));
        depois.setOnClickListener(v -> pular(a, 1));
        tocar.setOnClickListener(v -> {
            if (som == null) pular(a, 1);
            else if (som.isPlaying()) som.pause();
            else som.start();
        });

        LinearLayout direita = coluna(a);
        direita.setPadding(20, 0, 0, 0);
        tela.addView(direita, new LinearLayout.LayoutParams(0, -2, 3));
        LinearLayout abas = new LinearLayout(a);
        direita.addView(abas);
        for (String s : new String[]{"Músicas", "Favoritas", "Playlists", "➕"}) {
            TextView t = botao(a, abas, s);
            t.setTextSize(12);
            if (s.equals(aba)) t.setBackground(vidro(30));
            t.setOnClickListener(v -> {
                if (s.equals("➕")) {
                    Telas.Escolher e = new Telas.Escolher();
                    e.depois = () -> montar(a, tela, d);
                    a.getFragmentManager().beginTransaction().add(e, "musica").commit();
                } else {
                    aba = s;
                    montar(a, tela, d);
                }
            });
        }

        Set<String> favoritas = new HashSet<>(d.getStringSet("favoritas", new HashSet<>()));
        if (aba.equals("Playlists")) direita.addView(texto(a, "Em breve", 16));
        else for (String s : lista) {
            if (aba.equals("Favoritas") && !favoritas.contains(s)) continue;
            LinearLayout linha = new LinearLayout(a);
            linha.setBackground(vidro(30));
            linha.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
            p.setMargins(0, 10, 0, 0);
            direita.addView(linha, p);
            TextView t = texto(a, "🎵 " + nomeDe(a, s), 14);
            t.setSingleLine();
            t.setGravity(Gravity.START);
            t.setOnClickListener(v -> tocar(a, s));
            linha.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
            TextView coracao = texto(a, favoritas.contains(s) ? "♥" : "♡", 22);
            coracao.setOnClickListener(v -> {
                if (!favoritas.remove(s)) favoritas.add(s);
                d.edit().putStringSet("favoritas", favoritas).apply();
                montar(a, tela, d);
            });
            linha.addView(coracao);
            TextView excluir = texto(a, "✕", 18);
            excluir.setOnClickListener(v -> {
                Set<String> nova = new HashSet<>(lista);
                nova.remove(s);
                d.edit().putStringSet("musicas", nova).apply();
                if (s.equals(atual) && som != null) {
                    som.release();
                    som = null;
                    titulo = "Nenhuma música";
                }
                montar(a, tela, d);
            });
            linha.addView(excluir);
        }

        barra.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int v, boolean usuario) {
                if (usuario && som != null) som.seekTo(v);
            }
            public void onStartTrackingTouch(SeekBar b) {}
            public void onStopTrackingTouch(SeekBar b) {}
        });
        barra.postDelayed(new Runnable() {
            public void run() {
                if (!barra.isAttachedToWindow()) return;
                nome.setText(titulo);
                tocar.setText(som != null && som.isPlaying() ? "⏸" : "▶");
                if (som != null) {
                    barra.setMax(som.getDuration());
                    barra.setProgress(som.getCurrentPosition());
                    tempo.setText(hora(som.getCurrentPosition()) + " / " + hora(som.getDuration()));
                }
                barra.postDelayed(this, 500);
            }
        }, 300);
    }

    static void tocar(Activity a, String s) {
        if (som != null) som.release();
        som = MediaPlayer.create(a.getApplicationContext(), Uri.parse(s));
        if (som == null) {
            Toast.makeText(a, "Não consegui tocar", Toast.LENGTH_SHORT).show();
            return;
        }
        atual = s;
        titulo = nomeDe(a, s);
        som.setOnCompletionListener(m -> {
            if (repetir) m.start();
            else pular(a, 1);
        });
        som.start();
    }

    static void pular(Activity a, int passo) {
        if (lista.isEmpty()) return;
        int i = aleatorio ? new Random().nextInt(lista.size())
                : Math.floorMod(lista.indexOf(atual) + passo, lista.size());
        tocar(a, lista.get(i));
    }

    static String nomeDe(Activity a, String s) {
        try (android.database.Cursor c = a.getContentResolver()
                .query(Uri.parse(s), null, null, null, null)) {
            if (c != null && c.moveToFirst())
                return c.getString(c.getColumnIndexOrThrow("_display_name"));
        } catch (Exception ignorar) {}
        return "Música";
    }

    static String hora(int ms) {
        return String.format("%d:%02d", ms / 60000, ms / 1000 % 60);
    }

    static LinearLayout coluna(Activity a) {
        LinearLayout l = new LinearLayout(a);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    static TextView texto(Activity a, String s, int tamanho) {
        TextView t = new TextView(a);
        t.setText(s);
        t.setTextSize(tamanho);
        t.setTextColor(0xFFFFFFFF);
        t.setGravity(Gravity.CENTER);
        t.setPadding(16, 16, 16, 16);
        return t;
    }

    static TextView botao(Activity a, LinearLayout pai, String s) {
        TextView t = texto(a, s, 18);
        pai.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        return t;
    }

    static GradientDrawable vidro(int canto) {
        GradientDrawable f = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0x6638BDF8, 0x223B82F6, 0x550B4FB3});
        f.setCornerRadius(canto);
        f.setStroke(3, 0x88FFFFFF);
        return f;
    }
}
