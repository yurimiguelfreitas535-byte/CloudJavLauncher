package com.cloudjavlauncher;

import java.io.*;
import java.net.URL;
import org.json.*;

public class Baixar {
    public interface Aviso { void progresso(int porcento); }

    public static void cliente(String id, File pasta, Aviso aviso) throws Exception {
        JSONArray lista = new JSONObject(texto(
            "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"))
            .getJSONArray("versions");
        for (int i = 0; i < lista.length(); i++) {
            JSONObject v = lista.getJSONObject(i);
            if (!v.getString("id").equals(id)) continue;
            JSONObject jar = new JSONObject(texto(v.getString("url")))
                .getJSONObject("downloads").getJSONObject("client");
            long total = jar.getLong("size"), feito = 0;
            pasta.mkdirs();
            try (InputStream in = new URL(jar.getString("url")).openStream();
                 OutputStream out = new FileOutputStream(new File(pasta, id + ".jar"))) {
                byte[] b = new byte[8192];
                for (int n; (n = in.read(b)) != -1; ) {
                    out.write(b, 0, n);
                    feito += n;
                    aviso.progresso((int) (feito * 100 / total));
                }
            }
            return;
        }
        throw new Exception("Versão não encontrada");
    }

    private static String texto(String url) throws IOException {
        try (InputStream in = new URL(url).openStream()) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] b = new byte[8192];
            for (int n; (n = in.read(b)) != -1; ) out.write(b, 0, n);
            return out.toString("UTF-8");
        }
    }
}
