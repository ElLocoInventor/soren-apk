package com.soren.app.seguridad;
import android.app.Activity;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class PatronSoren {
    public static void mostrar(Activity a, Runnable alAutorizar) {
        SharedPreferences p = a.getSharedPreferences("soren_patron", 0);
        boolean creando = !p.contains("patron");
        Dialog d = new Dialog(a, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        d.setCancelable(false);
        LinearLayout root = new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.parseColor("#0b0714"));
        TextView t = new TextView(a);
        t.setText(creando ? "🦅 Crea tu patrón\nUne 4 puntitos o más" : "🦅 Dibuja tu patrón");
        t.setTextColor(Color.WHITE); t.setTextSize(24); t.setGravity(Gravity.CENTER);
        root.addView(t);
        Vista v = new Vista(a);
        root.addView(v, new LinearLayout.LayoutParams(900, 900));
        LinearLayout fila = new LinearLayout(a);
        fila.setGravity(Gravity.CENTER);
        Button cancelar = new Button(a); cancelar.setText("Cancelar");
        Button borrar = new Button(a); borrar.setText("Borrar");
        Button guardar = new Button(a); guardar.setText(creando ? "Guardar" : "Confirmar");
        fila.addView(cancelar); fila.addView(borrar); fila.addView(guardar);
        root.addView(fila);
        cancelar.setOnClickListener(x -> d.dismiss());
        borrar.setOnClickListener(x -> { v.sel.clear(); v.invalidate(); });
        guardar.setOnClickListener(x -> {
            if (v.sel.size() < 4) { t.setText("Une 4 puntitos o más 🦅"); return; }
            String s = v.sel.toString();
            if (creando) {
                p.edit().putString("patron", s).apply();
                d.dismiss();
                if (alAutorizar != null) alAutorizar.run();
            } else if (s.equals(p.getString("patron", ""))) {
                d.dismiss();
                if (alAutorizar != null) alAutorizar.run();
            } else {
                t.setText("Ese no es, bórralo e inténtalo de nuevo 🦅");
            }
        });
        d.setContentView(root);
        d.show();
    }
    static class Vista extends View {
        List<Integer> sel = new ArrayList<>();
        float x, y; boolean tocando;
        Vista(Activity a) { super(a); }
        float cx(int i) { return getWidth() * (0.2f + 0.3f * (i % 3)); }
        float cy(int i) { return getHeight() * (0.2f + 0.3f * (i / 3)); }
        protected void onDraw(Canvas c) {
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setStrokeWidth(14); paint.setColor(Color.parseColor("#8b5cf6"));
            for (int i = 1; i < sel.size(); i++)
                c.drawLine(cx(sel.get(i-1)), cy(sel.get(i-1)), cx(sel.get(i)), cy(sel.get(i)), paint);
            if (tocando && !sel.isEmpty())
                c.drawLine(cx(sel.get(sel.size()-1)), cy(sel.get(sel.size()-1)), x, y, paint);
            for (int i = 0; i < 9; i++) {
                paint.setColor(sel.contains(i) ? Color.parseColor("#67e8f9") : Color.WHITE);
                c.drawCircle(cx(i), cy(i), sel.contains(i) ? 34 : 24, paint);
            }
        }
        public boolean onTouchEvent(MotionEvent e) {
            x = e.getX(); y = e.getY();
            if (e.getAction() == MotionEvent.ACTION_DOWN) tocando = true;
            if (e.getAction() == MotionEvent.ACTION_DOWN || e.getAction() == MotionEvent.ACTION_MOVE) {
                for (int i = 0; i < 9; i++)
                    if (Math.hypot(x - cx(i), y - cy(i)) < 90 && !sel.contains(i)) sel.add(i);
            }
            if (e.getAction() == MotionEvent.ACTION_UP) tocando = false;
            invalidate();
            return true;
        }
    }
}
