// TROQUE pela primeira linha do seu MainActivity.java
package com.cloudjavlauncher;

import java.io.*;
import java.net.URL;
import org.json.*;

public class Baixar {
    public static void cliente(String id, File pasta) throws Exception {
        JSONArray versoes = new JSONObject(texto(
            "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"))
            .getJSONArray("versions");

        for (int i = 0; i < versoes.length(); i++) {
            JSONObject v = versoes.getJSONObject(i);
            if (!v.getString("id").equals(id)) continue;

            String jar = new JSONObject(texto(v.getString("url")))
                .getJSONObject("downloads").getJSONObject("client").getString("url");
            pasta.mkdirs();
            try (InputStream in = new URL(jar).openStream();
                 OutputStream out = new FileOutputStream(new File(pasta, id + ".jar"))) {
                copiar(in, out);
            }
            return;
        }
        throw new Exception("Versão não encontrada");
    }

    private static String texto(String url) throws IOException {
        try (InputStream in = new URL(url).openStream()) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            copiar(in, out);
            return out.toString("UTF-8");
        }
    }

    private static void copiar(InputStream in, OutputStream out) throws IOException {
        byte[] b = new byte[8192];
        for (int n; (n = in.read(b)) != -1; ) out.write(b, 0, n);
    }
}
