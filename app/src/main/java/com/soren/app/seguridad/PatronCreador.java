package com.soren.app.seguridad;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.ArrayList;

public class PatronCreador {

    public static void mostrar(Activity a) {
        FrameLayout fondo = new FrameLayout(a);
        fondo.setBackgroundColor(Color.parseColor("#071a33"));

        try {
            InputStream entrada = a.getAssets().open("IMG-20261229-WA0107.jpg");
            Bitmap imagen = BitmapFactory.decodeStream(entrada);
            entrada.close();
            fondo.setBackground(new BitmapDrawable(a.getResources(), imagen));
        } catch (Exception e) {
        }

        LinearLayout caja = new LinearLayout(a);
        caja.setOrientation(LinearLayout.VERTICAL);
        caja.setGravity(Gravity.CENTER_HORIZONTAL);
        caja.setPadding(40, 90, 40, 40);

        TextView titulo = new TextView(a);
        titulo.setText("💧 Pone la contraseña\ndel patrón Creador 💧");
        titulo.setTextColor(Color.parseColor("#bfe9ff"));
        titulo.setTextSize(28);
        titulo.setGravity(Gravity.CENTER);
        caja.addView(titulo);

        TextView aviso = new TextView(a);
        aviso.setTextColor(Color.WHITE);
        aviso.setTextSize(16);
        aviso.setGravity(Gravity.CENTER);
        aviso.setPadding(0, 30, 0, 10);
        caja.addView(aviso);

        PatronView patron = new PatronView(a, aviso, fondo);
        caja.addView(patron, new LinearLayout.LayoutParams(-1, 900));

        Button cerrar = new Button(a);
        cerrar.setText("Volver");
        cerrar.setOnClickListener(v ->
            ((ViewGroup) fondo.getParent()).removeView(fondo));
        caja.addView(cerrar);

        fondo.addView(caja);
        a.addContentView(fondo, new FrameLayout.LayoutParams(-1, -1));

        SharedPreferences p =
            a.getSharedPreferences("soren_creador", Context.MODE_PRIVATE);
        aviso.setText(p.contains("patron")
            ? "Dibuja tu patrón una vez"
            : "Crea tu patrón de creador");
    }

    static String hash(String texto) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256")
                .digest(("SOREN_CREADOR_" + texto).getBytes("UTF-8"));
            StringBuilder s = new StringBuilder();
            for (byte x : d) s.append(String.format("%02x", x));
            return s.toString();
        } catch (Exception e) {
            return "";
        }
    }

    static class PatronView extends View {
        Paint punto = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint linea = new Paint(Paint.ANTI_ALIAS_FLAG);
        ArrayList<Integer> elegidos = new ArrayList<>();
        float dedoX = -1, dedoY = -1;
        String primero = "";
        TextView aviso;
        FrameLayout fondo;

        PatronView(Activity a, TextView aviso, FrameLayout fondo) {
            super(a);
            this.aviso = aviso;
            this.fondo = fondo;
            punto.setColor(Color.parseColor("#7dd3fc"));
            linea.setColor(Color.parseColor("#38bdf8"));
            linea.setStrokeWidth(14);
            linea.setStrokeCap(Paint.Cap.ROUND);
        }

        float cx(int i) { return getWidth() * (0.22f + (i % 3) * 0.28f); }
        float cy(int i) { return getHeight() * (0.22f + (i / 3) * 0.28f); }

        protected void onDraw(Canvas c) {
            super.onDraw(c);
            for (int i = 1; i < elegidos.size(); i++) {
                int a = elegidos.get(i - 1), b = elegidos.get(i);
                c.drawLine(cx(a), cy(a), cx(b), cy(b), linea);
            }
            if (!elegidos.isEmpty() && dedoX >= 0) {
                int a = elegidos.get(elegidos.size() - 1);
                c.drawLine(cx(a), cy(a), dedoX, dedoY, linea);
            }
            for (int i = 0; i < 9; i++) {
                punto.setColor(elegidos.contains(i)
                    ? Color.WHITE : Color.parseColor("#7dd3fc"));
                c.drawCircle(cx(i), cy(i), elegidos.contains(i) ? 34 : 24, punto);
            }
        }

        public boolean onTouchEvent(MotionEvent e) {
            dedoX = e.getX();
            dedoY = e.getY();

            if (e.getAction() == MotionEvent.ACTION_DOWN ||
                e.getAction() == MotionEvent.ACTION_MOVE) {
                for (int i = 0; i < 9; i++) {
                    double d = Math.hypot(dedoX - cx(i), dedoY - cy(i));
                    if (d < 85 && !elegidos.contains(i)) elegidos.add(i);
                }
            }

            if (e.getAction() == MotionEvent.ACTION_UP) {
                terminar();
                elegidos.clear();
                dedoX = dedoY = -1;
            }
            invalidate();
            return true;
        }

        void terminar() {
            if (elegidos.size() < 4) {
                aviso.setText("Usa por lo menos 4 puntitos");
                return;
            }

            StringBuilder s = new StringBuilder();
            for (int i : elegidos) s.append(i);
            String patron = s.toString();

            SharedPreferences p = getContext()
                .getSharedPreferences("soren_creador", Context.MODE_PRIVATE);

            if (!p.contains("patron")) {
                if (primero.isEmpty()) {
                    primero = patron;
                    aviso.setText("Dibújalo de nuevo para confirmar");
                } else if (primero.equals(patron)) {
                    p.edit().putString("patron", hash(patron)).apply();
                    abrirPanel();
                } else {
                    primero = "";
                    aviso.setText("No coincidió, créalo de nuevo");
                }
            } else if (hash(patron).equals(p.getString("patron", ""))) {
                abrirPanel();
            } else {
                aviso.setText("Patrón incorrecto");
            }
        }

        void abrirPanel() {
            fondo.removeAllViews();

            LinearLayout caja = new LinearLayout(getContext());
            caja.setOrientation(LinearLayout.VERTICAL);
            caja.setGravity(Gravity.CENTER);
            caja.setPadding(50, 50, 50, 50);

            TextView titulo = new TextView(getContext());
            titulo.setText("👑 Panel del Creador");
            titulo.setTextColor(Color.WHITE);
            titulo.setTextSize(32);
            titulo.setGravity(Gravity.CENTER);
            caja.addView(titulo);

            TextView texto = new TextView(getContext());
            texto.setText("\nAquí vas a meter las actualizaciones de Soren.");
            texto.setTextColor(Color.parseColor("#bfe9ff"));
            texto.setTextSize(18);
            texto.setGravity(Gravity.CENTER);
            caja.addView(texto);

            Button cerrar = new Button(getContext());
            cerrar.setText("Cerrar panel");
            cerrar.setOnClickListener(v ->
                ((ViewGroup) fondo.getParent()).removeView(fondo));
            caja.addView(cerrar);

            fondo.addView(caja);
        }
    }
}
