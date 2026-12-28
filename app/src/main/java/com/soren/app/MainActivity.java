package com.soren.app;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        mostrarInicio();
    }

    private void mostrarInicio() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 64, 48, 48);
        layout.setBackgroundColor(Color.parseColor("#0B0B12"));
        scroll.addView(layout);

        TextView titulo = new TextView(this);
        titulo.setText("SOREN");
        titulo.setTextSize(42);
        titulo.setTextColor(Color.WHITE);
        titulo.setTypeface(Typeface.DEFAULT_BOLD);
        titulo.setGravity(Gravity.CENTER);
        layout.addView(titulo);

        TextView subtitulo = new TextView(this);
        subtitulo.setText("Llegó el rival 😎");
        subtitulo.setTextSize(18);
        subtitulo.setTextColor(Color.parseColor("#B8B8D0"));
        subtitulo.setGravity(Gravity.CENTER);
        subtitulo.setPadding(0, 8, 0, 40);
        layout.addView(subtitulo);

        EditText buscador = new EditText(this);
        buscador.setHint("¿Qué querís buscar?");
        buscador.setHintTextColor(Color.GRAY);
        buscador.setTextColor(Color.WHITE);
        buscador.setBackgroundColor(Color.parseColor("#1C1C2E"));
        buscador.setPadding(32, 32, 32, 32);
        layout.addView(buscador);

        Button buscar = new Button(this);
        buscar.setText("🔍 BUSCAR");
        buscar.setOnClickListener(v -> {
            String q = buscador.getText().toString().trim();
            if (q.isEmpty()) {
                mostrarError();
            } else {
                abrir("https://www.google.com/search?q=" + Uri.encode(q));
            }
        });
        layout.addView(buscar);

        String[][] apps = {
            {"▶️ YouTube", "https://www.youtube.com"},
            {"🎵 TikTok", "https://www.tiktok.com"},
            {"📸 Instagram", "https://www.instagram.com"},
            {"💬 Discord", "https://discord.com/app"},
            {"🟢 WhatsApp", "https://web.whatsapp.com"},
            {"🎧 Spotify", "https://open.spotify.com"},
            {"🟣 Twitch", "https://www.twitch.tv"},
            {"🎮 Roblox", "https://www.roblox.com"}
        };

        for (String[] app : apps) {
            Button boton = new Button(this);
            boton.setText(app[0]);
            boton.setTextSize(18);
            boton.setTextColor(Color.WHITE);
            boton.setBackgroundColor(Color.parseColor("#1C1C2E"));
            boton.setPadding(0, 36, 0, 36);
            boton.setOnClickListener(v -> abrir(app[1]));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 20, 0, 0);
            layout.addView(boton, params);
        }

        setContentView(scroll);
    }

    private void mostrarError() {
        FrameLayout pantalla = new FrameLayout(this);
        pantalla.setBackgroundColor(Color.BLACK);

        int idImagen = getResources().getIdentifier(
            "fondo_error", "drawable", getPackageName());

        if (idImagen != 0) {
            ImageView fondo = new ImageView(this);
            fondo.setImageResource(idImagen);
            fondo.setScaleType(ImageView.ScaleType.CENTER_CROP);
            pantalla.addView(fondo, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        } else {
            TextView aviso = new TextView(this);
            aviso.setText("⚠️ ERROR\nAlgo salió mal");
            aviso.setTextSize(32);
            aviso.setTextColor(Color.WHITE);
            aviso.setGravity(Gravity.CENTER);
            pantalla.addView(aviso, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        }

        Button regresar = new Button(this);
        regresar.setText("⬅️ REGRESAR");
        regresar.setTextSize(20);
        regresar.setTextColor(Color.WHITE);
        regresar.setBackgroundColor(Color.parseColor("#1C1C2E"));
        regresar.setPadding(0, 40, 0, 40);
        regresar.setOnClickListener(v -> mostrarInicio());

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT);
        params.gravity = Gravity.BOTTOM;
        params.setMargins(48, 0, 48, 64);
        pantalla.addView(regresar, params);

        setContentView(pantalla);
    }

    private void abrir(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            mostrarError();
        }
    }
}
