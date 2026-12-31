package com.cloudjavlauncher;

import android.content.*;
import android.widget.*;
import java.io.File;
import java.util.UUID;

public class Ajustes {
    public static void montar(Context c, LinearLayout tela, SharedPreferences d) {
        tela.setBackground(null);
        LinearLayout p = Controles.painel(c, tela, "Extras");
        Controles.chave(c, p, d, "Manter aberto em segundo plano", true);
        Controles.chave(c, p, d, "Limpar logs e crash reports", true);
        botao(c, p, "🧹 Limpar cache", () -> {
            apagar(c.getCacheDir());
            avisar(c, "Cache limpo!");
        });

        p = Controles.painel(c, tela, "Data do jogo");
        Controles.opcoes(c, p, d, "data", "Data real", "Natal", "Halloween");

        p = Controles.painel(c, tela, "ID do launcher");
        String salvo = d.getString("id", null);
        if (salvo == null) {
            salvo = "CJ-" + UUID.randomUUID().toString().substring(0, 13).toUpperCase();
            d.edit().putString("id", salvo).apply();
        }
        String id = salvo;
        p.addView(Controles.texto(c, id, 18));
        botao(c, p, "📋 Copiar", () -> {
            ClipboardManager area = (ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE);
            area.setPrimaryClip(ClipData.newPlainText("ID", id));
            avisar(c, "Copiado!");
        });

        p = Controles.painel(c, tela, "Discord");
        botao(c, p, "Vincular o Discord", () -> avisar(c, "Em breve"));
    }

    static void botao(Context c, LinearLayout p, String s, Runnable acao) {
        TextView t = Controles.texto(c, s, 16);
        t.setOnClickListener(v -> acao.run());
        p.addView(t);
    }

    static void avisar(Context c, String s) {
        Toast.makeText(c, s, Toast.LENGTH_SHORT).show();
    }

    static void apagar(File pasta) {
        File[] itens = pasta.listFiles();
        if (itens == null) return;
        for (File f : itens) {
            apagar(f);
            f.delete();
        }
    }
}
