private void tocar(String item) {
    if (!item.equals("Baixar 26.3")) {
        avisar("Em breve");
        return;
    }
    android.app.ProgressDialog barra = new android.app.ProgressDialog(this);
    barra.setTitle("Baixando 26.3");
    barra.setProgressStyle(android.app.ProgressDialog.STYLE_HORIZONTAL);
    barra.setCancelable(false);
    barra.show();
    new Thread(() -> {
        try {
            Baixar.cliente("26.3", getFilesDir(),
                p -> runOnUiThread(() -> barra.setProgress(p)));
            runOnUiThread(() -> { barra.dismiss(); avisar("26.3 baixada!"); });
        } catch (Exception e) {
            runOnUiThread(() -> { barra.dismiss(); avisar("Erro: " + e.getMessage()); });
        }
    }).start();
}
