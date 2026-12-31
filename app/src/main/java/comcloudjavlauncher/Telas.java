package com.cloudjavlauncher;

import android.app.*;
import android.content.*;
import android.database.Cursor;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.text.*;
import android.widget.*;
import java.io.*;
import java.net.URL;
import java.util.*;
import org.json.*;

public class Telas {
    static MediaPlayer som;

    public static void abrir(Activity a, LinearLayout tela, SharedPreferences d, String aba) {
        tela.setBackground(null);
        if (aba.equals("📦")) versoes(a, tela);
        else if (aba.equals("🎵")) musica(a, tela, d);
        else if (aba.equals("🖥")) {
            LinearLayout p = Controles.painel(a, tela, "Resolução");
            int l = a.getResources().getDisplayMetrics().widthPixels;
            int h = a.getResources().getDisplayMetrics().heightPixels;
            p.addView(Controles.texto(a, "Tela: " + l + " x " + h, 14));
            Controles.barra(a, p, d, "Porcentagem", 25, 100, "%", 100);
            p = Controles.painel(a, tela, "Renderizador");
            Controles.opcoes(a, p, d, "render", "Automático", "Vulkan", "OpenGL");
        } else if (aba.equals("🎨")) {
            LinearLayout p = Controles.painel(a, tela, "Interface");
            p.addView(Controles.texto(a, "Tema: azul liquid glass", 16));
            Controles.barra(a, p, d, "Opacidade do fundo", 0, 100, "%", 50);
            Controles.barra(a, p, d, "Tamanho da fonte", 60, 150, "%", 100);
        } else {
            Controles.painel(a, tela, "Em breve");
        }
    }

    static LinearLayout linha(Activity a, LinearLayout pai) {
        HorizontalScrollView rolagem = new HorizontalScrollView(a);
        LinearLayout l = new LinearLayout(a);
        rolagem.addView(l);
        pai.addView(rolagem);
        return l;
    }

    static void acao(Activity a, LinearLayout pai, String s, Runnable r) {
        TextView t = Controles.texto(a, s, 15);
        t.setPadding(30, 20, 30, 20);
        t.setOnClickListener(v -> r.run());
        pai.addView(t);
    }

    static void avisar(Activity a, String s) {
        Toast.makeText(a, s, Toast.LENGTH_SHORT).show();
    }

    static void versoes(Activity a, LinearLayout tela) {
        LinearLayout p = Controles.painel(a, tela, "Versões");
        LinearLayout cima = linha(a, p);
        for (String s : new String[]{"Modpacks", "Mods", "Resource packs", "Shaders", "Importar"})
            acao(a, cima, s, () -> avisar(a, "Em breve"));
        LinearLayout filtros = linha(a, p);
        EditText busca = new EditText(a);
        busca.setHint("🔍 Pesquisar");
        busca.setTextColor(0xFFFFFFFF);
        busca.setHintTextColor(0xAAFFFFFF);
        p.addView(busca);
        LinearLayout lista = new LinearLayout(a);
        lista.setOrientation(LinearLayout.VERTICAL);
        tela.addView(lista);

        String[] tipo = {"release"};
        JSONArray[] todas = {new JSONArray()};
        Runnable mostrar = () -> {
            lista.removeAllViews();
            int total = 0;
            for (int i = 0; i < todas[0].length() && total < 60; i++) {
                JSONObject v = todas[0].optJSONObject(i);
                String id = v.optString("id");
                if (!v.optString("type").startsWith(tipo[0])
                        || !id.contains(busca.getText().toString())) continue;
                String data = v.optString("releaseTime").split("T")[0];
                LinearLayout cartao = Controles.painel(a, lista, id);
                cartao.addView(Controles.texto(a, data + "  •  tocar para baixar", 14));
                cartao.setOnClickListener(x -> baixar(a, id));
                total++;
            }
        };
        acao(a, filtros, "Lançamentos", () -> { tipo[0] = "release"; mostrar.run(); });
        acao(a, filtros, "Snapshots", () -> { tipo[0] = "snapshot"; mostrar.run(); });
        acao(a, filtros, "Antigas", () -> { tipo[0] = "old"; mostrar.run(); });
        busca.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int i, int c, int f) {}
            public void onTextChanged(CharSequence s, int i, int b, int c) { mostrar.run(); }
            public void afterTextChanged(Editable e) {}
        });

        new Thread(() -> {
            try (InputStream in = new URL(
                    "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json").openStream()) {
                String json = new Scanner(in, "UTF-8").useDelimiter("\\A").next();
                todas[0] = new JSONObject(json).getJSONArray("versions");
                a.runOnUiThread(mostrar);
            } catch (Exception e) {
                a.runOnUiThread(() -> avisar(a, "Sem internet"));
            }
        }).start();
    }

    static void baixar(Activity a, String id) {
        ProgressDialog barra = new ProgressDialog(a);
        barra.setTitle("Baixando " + id);
        barra.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        barra.setCancelable(false);
        barra.show();
        new Thread(() -> {
            String fim;
            try {
                Baixar.cliente(id, a.getFilesDir(),
                        n -> a.runOnUiThread(() -> barra.setProgress(n)));
                fim = id + " baixada!";
            } catch (Exception e) {
                fim = "Erro: " + e.getMessage();
            }
            String msg = fim;
            a.runOnUiThread(() -> { barra.dismiss(); avisar(a, msg); });
        }).start();
    }

    static void musica(Activity a, LinearLayout tela, SharedPreferences d) {
        LinearLayout p = Controles.painel(a, tela, "Músicas");
        acao(a, p, "➕ Escolher nos arquivos", () -> {
            Escolher e = new Escolher();
            e.depois = () -> { tela.removeAllViews(); musica(a, tela, d); };
            a.getFragmentManager().beginTransaction().add(e, "musica").commit();
        });
        acao(a, p, "⏯ Tocar / Pausar", () -> {
            if (som == null) avisar(a, "Escolha uma música");
            else if (som.isPlaying()) som.pause();
            else som.start();
        });
        for (String s : d.getStringSet("musicas", new HashSet<>())) {
            Uri uri = Uri.parse(s);
            String nome = "Música";
            try (Cursor c = a.getContentResolver().query(uri, null, null, null, null)) {
                if (c != null && c.moveToFirst())
                    nome = c.getString(c.getColumnIndexOrThrow("_display_name"));
            } catch (Exception ignorar) {}
            acao(a, p, "🎵 " + nome, () -> {
                if (som != null) som.release();
                som = MediaPlayer.create(a, uri);
                if (som != null) som.start();
                else avisar(a, "Não consegui tocar");
            });
        }
    }

    public static class Escolher extends Fragment {
        Runnable depois;

        @Override
        public void onCreate(Bundle estado) {
            super.onCreate(estado);
            if (estado != null) return;
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("audio/*");
            startActivityForResult(i, 2);
        }

        @Override
        public void onActivityResult(int pedido, int resultado, Intent r) {
            if (resultado != Activity.RESULT_OK || r == null) return;
            Activity a = getActivity();
            a.getContentResolver().takePersistableUriPermission(r.getData(),
                    Intent.FLAG_GRANT_READ_URI_PERMISSION);
            SharedPreferences d = a.getSharedPreferences("config", Context.MODE_PRIVATE);
            Set<String> lista = new HashSet<>(d.getStringSet("musicas", new HashSet<>()));
            lista.add(r.getData().toString());
            d.edit().putStringSet("musicas", lista).apply();
            if (depois != null) depois.run();
        }
    }
}
