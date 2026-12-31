package com.cloudjavlauncher;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.io.InputStream;

public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private LinearLayout root;
    private TextView status;
    private ProgressBar progress;
    private TextView percent;
    private int fishing = 0;
    private ImageView skinPreview;
    private Bitmap selectedSkin;\n    private String skinModel = "classic";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("cloudjav", MODE_PRIVATE);
        getWindow().setStatusBarColor(Color.rgb(4,16,51));
        getWindow().setNavigationBarColor(Color.rgb(4,16,51));
        home();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }
    private TextView label(String text, int size) {
        TextView t = new TextView(this); t.setText(text); t.setTextColor(Color.WHITE);
        t.setTextSize(size); t.setGravity(Gravity.CENTER); t.setPadding(dp(8),dp(8),dp(8),dp(8)); return t;
    }
    private GradientDrawable panel() {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xff09265c,0xff0756a5,0xff08234f});
        d.setCornerRadius(dp(18)); d.setStroke(dp(1),0xff65c9ff); return d;
    }
    private Button button(String text, Runnable action) {
        Button b = new Button(this); b.setText(text); b.setOnClickListener(v -> action.run()); return b;
    }
    private void base(String title) {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18),dp(10),dp(18),dp(14)); root.setBackgroundColor(0xff041033);
        setContentView(root); root.addView(label(title,24));
    }
    private void home() {
        base("CLOUDJAVLAUNCHER");
        LinearLayout credits = new LinearLayout(this); credits.setGravity(Gravity.CENTER); credits.setOrientation(LinearLayout.VERTICAL);
        credits.setBackground(panel()); credits.setPadding(dp(8),dp(8),dp(8),dp(8));
        credits.addView(label("CRIADO POR YURI MIGUEL",16));
        credits.addView(label("Com agradecimento a todos que ajudaram no projeto",11));
        root.addView(credits,new LinearLayout.LayoutParams(-1,-2));
        root.addView(label("MINECRAFT JAVA · 26.3",20));
        root.addView(button("▶ JOGAR", this::play));
        root.addView(button("👤 CONTA E SKIN", this::account));
        root.addView(button("⬇ BAIXAR ARQUIVOS DO MINECRAFT", this::download));
        status=label("Pronto para preparar o Minecraft.",13); root.addView(status);
        TextView note=label("A skin selecionada aparece aqui como prévia.",12);
        root.addView(note);
        skinPreview=new ImageView(this); skinPreview.setAdjustViewBounds(true);
        skinPreview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        if(selectedSkin!=null) skinPreview.setImageBitmap(selectedSkin);
        root.addView(skinPreview,new LinearLayout.LayoutParams(dp(110),dp(110)));
    }
    private void account() {
        base("CONTA E SKIN");
        EditText name=new EditText(this); name.setSingleLine(true); name.setText(prefs.getString("player_name",""));
        name.setHint("Escolha seu nome offline"); name.setTextColor(Color.WHITE); name.setHintTextColor(0xffb8d8ff);
        root.addView(label("Nome do jogador (modo offline)",14)); root.addView(name);
        root.addView(button("ENTRAR COM MICROSOFT",()->{ try { Intent i=new Intent(); i.setClassName(this,"dev.horizonlab.horizon.MsaLoginActivity"); startActivity(i); } catch(Exception e){toast("Login Microsoft indisponível nesta versão.");} }));\n        root.addView(button("SALVAR NOME",()->{
            String n=name.getText().toString().trim();
            if(n.isEmpty()){toast("Digite um nome.");return;}
            prefs.edit().putString("player_name",n).apply(); toast("Nome salvo!"); home();
        }));
        root.addView(button("ESCOLHER SKIN PNG",this::chooseSkin));
        root.addView(label("PNG reconhecido: 64×64 ou 64×32 · Modelo detectado: "+skinModel,12));
        if(selectedSkin!=null){
            ImageView preview=new ImageView(this); preview.setImageBitmap(selectedSkin);
            preview.setAdjustViewBounds(true); root.addView(preview,new LinearLayout.LayoutParams(dp(160),dp(160)));
        }
        root.addView(button("VOLTAR",this::home));
    }
    private void chooseSkin() {
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("image/png");
        startActivityForResult(i,41);
    }
    @Override protected void onActivityResult(int request,int result,Intent data) {
        super.onActivityResult(request,result,data);
        if(request!=41 || result!=RESULT_OK || data==null || data.getData()==null)return;
        Uri uri=data.getData();
        try {
            getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);
            Bitmap bitmap;
            try(InputStream in=getContentResolver().openInputStream(uri)){bitmap=BitmapFactory.decodeStream(in);}
            if(bitmap==null || !((bitmap.getWidth()==64 && bitmap.getHeight()==64)||(bitmap.getWidth()==64 && bitmap.getHeight()==32))){
                toast("PNG inválido. Use uma skin de 64×64 ou 64×32."); return;
            }
            selectedSkin=bitmap;\n            skinModel = (bitmap.getWidth()==64 && bitmap.getHeight()==64 && Color.alpha(bitmap.getPixel(54,20))==0) ? "slim (Alex)" : "classic (Steve)";\n            prefs.edit().putString("skin_uri",uri.toString()).putString("skin_model",skinModel).apply();
            toast("Skin reconhecida!"); account();
        } catch(Exception e){toast("Não foi possível abrir essa skin.");}
    }
    private void play() {
        try {
            Intent i=new Intent(); i.setClassName(this,"dev.horizonlab.horizon.SetupActivity"); startActivity(i);
        } catch(Exception e) { toast("O motor do Minecraft ainda não está pronto nesta instalação."); }
    }
    private void download() {
        final Dialog dialog=new Dialog(this);
        LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18),dp(14),dp(18),dp(14)); box.setBackground(panel());
        box.addView(label("PREPARANDO MINECRAFT 26.3",18));
        percent=label("0%",20); box.addView(percent);
        progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); progress.setMax(100);
        box.addView(progress,new LinearLayout.LayoutParams(-1,dp(16)));
        status=label("Baixando os arquivos disponíveis…",12); box.addView(status);
        box.addView(label("🎣 PESCARIA — toque para tentar pegar um peixe!",15));
        TextView fish=label("🎣 LANÇAR / PUXAR A VARA",16); fish.setBackground(panel());
        fish.setOnClickListener(v->{fishing=Math.min(100,fishing+20); fish.setText(fishing>=100?"🐟 PEIXE PESCADO! TOQUE DE NOVO":"🎣 "+fishing+"% — CONTINUE PESCANDO"); if(fishing>=100)fishing=0;});
        box.addView(fish);
        dialog.setContentView(box); dialog.setCancelable(false); dialog.show();
        dialog.getWindow().setLayout((int)(getResources().getDisplayMetrics().widthPixels*.82),-2);
        new Thread(()->{
            try {
                Baixar.cliente("26.3",getFilesDir(),n->runOnUiThread(()->{
                    progress.setProgress(n); percent.setText(n+"%");
                    status.setText("Baixando o arquivo do jogo… "+n+"%");
                }));
                runOnUiThread(()->{status.setText("Download do arquivo principal concluído."); toast("Arquivo principal baixado.");});
            } catch(Exception e) { runOnUiThread(()->status.setText("Falha no download: "+e.getMessage())); }
        }).start();
    }
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
