package com.cloudjavlauncher;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.ImageDecoder;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.Build;
import android.view.*;
import android.widget.*;
import java.lang.reflect.*;

public class Ponteiro {
    public static void ligar(Activity a, SharedPreferences d) {
        ImageView seta = new ImageView(a);
        seta.setVisibility(View.GONE);
        ((ViewGroup) a.getWindow().getDecorView()).addView(seta, new FrameLayout.LayoutParams(1, 1));
        Window.Callback original = a.getWindow().getCallback();
        String[] atual = {""};

        a.getWindow().setCallback((Window.Callback) Proxy.newProxyInstance(
                Window.Callback.class.getClassLoader(), new Class[]{Window.Callback.class},
                (proxy, metodo, args) -> {
                    if (metodo.getName().equals("dispatchTouchEvent"))
                        mover(a, d, seta, atual, (MotionEvent) args[0]);
                    try {
                        return metodo.invoke(original, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                }));
    }

    static void mover(Activity a, SharedPreferences d, ImageView seta, String[] atual, MotionEvent e) {
        String s = d.getString("cursor", null);
        if (s == null || !d.getBoolean("virtual", true)) {
            seta.setVisibility(View.GONE);
            return;
        }
        if (!s.equals(atual[0])) {
            atual[0] = s;
            carregar(a, seta, Uri.parse(s));
        }
        int lado = Math.round(32 * a.getResources().getDisplayMetrics().density
                * d.getInt("tamanho", 100) / 100f);
        if (seta.getLayoutParams().width != lado) {
            seta.getLayoutParams().width = lado;
            seta.getLayoutParams().height = lado;
            seta.requestLayout();
        }
        int meio = d.getBoolean("centro", true) ? lado / 2 : 0;
        seta.setX(e.getX() - meio);
        seta.setY(e.getY() - meio);
        seta.setVisibility(View.VISIBLE);
        seta.bringToFront();
    }

    static void carregar(Activity a, ImageView seta, Uri uri) {
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                Drawable img = ImageDecoder.decodeDrawable(
                        ImageDecoder.createSource(a.getContentResolver(), uri));
                seta.setImageDrawable(img);
                if (img instanceof AnimatedImageDrawable) ((AnimatedImageDrawable) img).start();
                return;
            } catch (Exception ignorar) {}
        }
        seta.setImageURI(uri);
    }
}
