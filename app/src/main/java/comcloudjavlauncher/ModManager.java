package com.cloudjavlauncher;

import android.app.Activity;
import android.app.ProgressDialog;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.*;
import android.text.InputType;
import org.json.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public final class ModManager {
    private final Activity a;
    private final LinearLayout root, results;
    private final EditText query, mcVersion;
    private final Spinner kind, loader;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private String projectType() {
        int p=kind.getSelectedItemPosition();
        return p==1?"modpack":p==2?"shader":"mod";
    }
    private String loaderName() {
        int p=loader.getSelectedItemPosition();
        return p==1?"fabric":p==2?"forge":p==3?"neoforge":"";
    }
    public ModManager(Activity activity, LinearLayout panel) {
        a=activity; root=panel;
        TextView title=new TextView(a); title.setText("Central de conteúdo · Modrinth");
        title.setTextColor(0xffffffff); title.setTextSize(22); root.addView(title);
        TextView info=new TextView(a); info.setText("Pesquise e baixe conteúdo direto pelo aplicativo. Os arquivos ficam salvos nas pastas do CloudJavLauncher.");
        info.setTextColor(0xffe5efff); root.addView(info);
        query=new EditText(a); query.setSingleLine(true); query.setHint("Pesquisar mods, modpacks e shaders");
        root.addView(query);
        mcVersion=new EditText(a); mcVersion.setSingleLine(true); mcVersion.setHint("Versão Minecraft (ex.: 1.21.4)");
        mcVersion.setInputType(InputType.TYPE_CLASS_TEXT); root.addView(mcVersion);
        kind=new Spinner(a); kind.setAdapter(new ArrayAdapter<>(a,android.R.layout.simple_spinner_dropdown_item,new String[]{"Mods","Modpacks","Shaders"})); root.addView(kind);
        loader=new Spinner(a); loader.setAdapter(new ArrayAdapter<>(a,android.R.layout.simple_spinner_dropdown_item,new String[]{"Todos os loaders","Fabric","Forge","NeoForge"})); root.addView(loader);
        Button search=new Button(a); search.setText("Pesquisar catálogo"); root.addView(search);
        results=new LinearLayout(a); results.setOrientation(LinearLayout.VERTICAL);
        ScrollView scroll=new ScrollView(a); scroll.addView(results); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        search.setOnClickListener(v->search());
        search();
    }
    private void search() {
        results.removeAllViews(); TextView wait=new TextView(a); wait.setText("Buscando no catálogo…"); wait.setTextColor(-1); results.addView(wait);
        final String q=query.getText().toString().trim(), type=projectType(), l=loaderName(), ver=mcVersion.getText().toString().trim();
        new Thread(()->{
            try {
                String facets="[["+JSONObject.quote("project_type:"+type)+"]";
                if(!l.isEmpty()) facets+=",["+JSONObject.quote("categories:"+l)+"]";
                if(!ver.isEmpty()) facets+=",["+JSONObject.quote("versions:"+ver)+"]";
                facets+="]";
                String url="https://api.modrinth.com/v2/search?query="+enc(q)+"&facets="+enc(facets)+"&limit=30&index=relevance";
                JSONObject data=new JSONObject(get(url));
                JSONArray hits=data.optJSONArray("hits");
                ui.post(()->{
                    results.removeAllViews();
                    if(hits==null||hits.length()==0){ addText(results,"Nenhum resultado. Tente outra versão ou loader."); return; }
                    for(int i=0;i<hits.length();i++){
                        JSONObject item=hits.optJSONObject(i); if(item==null)continue;
                        String id=item.optString("project_id"), slug=item.optString("slug"), name=item.optString("title","Projeto");
                        String desc=item.optString("description"), downloads=item.optString("downloads","0");
                        LinearLayout card=new LinearLayout(a); card.setOrientation(LinearLayout.VERTICAL); card.setPadding(12,10,12,10);
                        GradientDrawable bg=new GradientDrawable(); bg.setColor(0x332e8bff); bg.setCornerRadius(18); bg.setStroke(1,0x66ffffff); card.setBackground(bg);
                        addText(card,name+"  ·  "+downloads+" downloads");
                        addText(card,desc);
                        Button install=new Button(a); install.setText(type.equals("modpack")?"Baixar modpack":"Baixar");
                        install.setOnClickListener(v->download(id,slug,name,type,l,ver));
                        card.addView(install); results.addView(card);
                    }
                });
            } catch(Exception e){ ui.post(()->{results.removeAllViews();addText(results,"Falha na busca: "+e.getMessage());}); }
        }).start();
    }
    private void download(String id,String slug,String name,String type,String selectedLoader,String gameVersion) {
        ProgressDialog d=new ProgressDialog(a); d.setMessage("Baixando "+name+"…"); d.setCancelable(false); d.show();
        new Thread(()->{
            try {
                JSONArray versions=new JSONArray(get("https://api.modrinth.com/v2/project/"+enc(id)+"/version"));
                JSONObject chosen=null;
                for(int i=0;i<versions.length();i++){
                    JSONObject v=versions.getJSONObject(i); JSONArray games=v.optJSONArray("game_versions"), loaders=v.optJSONArray("loaders");
                    boolean gameOk=gameVersion.isEmpty(), loaderOk=selectedLoader.isEmpty();
                    if(games!=null)for(int j=0;j<games.length();j++)if(gameVersion.equals(games.optString(j)))gameOk=true;
                    if(loaders!=null)for(int j=0;j<loaders.length();j++)if(selectedLoader.equals(loaders.optString(j)))loaderOk=true;
                    if(gameOk&&loaderOk){chosen=v;break;}
                }
                if(chosen==null)throw new Exception("Não há versão compatível com os filtros escolhidos.");
                JSONArray files=chosen.optJSONArray("files"); if(files==null||files.length()==0)throw new Exception("Este projeto não possui arquivo para baixar.");
                JSONObject file=files.getJSONObject(0); String fileName=file.optString("filename","download.bin");
                String downloadUrl=file.optString("url"); if(downloadUrl.isEmpty())throw new Exception("Link de download indisponível.");
                String folder=type.equals("shader")?"shaderpacks":type.equals("modpack")?"modpacks":"mods";
                File dir=new File(a.getFilesDir(), "content/"+folder); if(!dir.exists()&&!dir.mkdirs())throw new Exception("Não foi possível criar a pasta.");
                File target=new File(dir,fileName);
                downloadFile(downloadUrl,target);
                ui.post(()->{d.dismiss(); Toast.makeText(a,"Baixado! Salvo em "+target.getAbsolutePath(),Toast.LENGTH_LONG).show();});
            }catch(Exception e){ui.post(()->{d.dismiss();Toast.makeText(a,"Erro: "+e.getMessage(),Toast.LENGTH_LONG).show();});}
        }).start();
    }
    private static String get(String address)throws Exception{
        HttpURLConnection c=(HttpURLConnection)new URL(address).openConnection(); c.setConnectTimeout(15000); c.setReadTimeout(30000);
        c.setRequestProperty("User-Agent","CloudJavLauncher/1.2 (Android)");
        try(InputStream in=c.getInputStream(); ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1)out.write(b,0,n);return out.toString("UTF-8");}
        finally{c.disconnect();}
    }
    private static void downloadFile(String address,File target)throws Exception{
        HttpURLConnection c=(HttpURLConnection)new URL(address).openConnection(); c.setConnectTimeout(15000);c.setReadTimeout(60000);
        c.setRequestProperty("User-Agent","CloudJavLauncher/1.2 (Android)");
        try(InputStream in=c.getInputStream();FileOutputStream out=new FileOutputStream(target)){byte[] b=new byte[16384];int n;while((n=in.read(b))!=-1)out.write(b,0,n);}
        finally{c.disconnect();}
    }
    private static String enc(String s)throws Exception{return java.net.URLEncoder.encode(s,"UTF-8");}
    private void addText(LinearLayout p,String s){TextView t=new TextView(a);t.setText(s);t.setTextColor(0xffffffff);t.setPadding(4,5,4,5);p.addView(t);}
}
