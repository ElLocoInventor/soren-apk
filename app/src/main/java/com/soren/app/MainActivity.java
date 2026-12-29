package com.soren.app;
import com.soren.app.seguridad.EscudoSoren;
import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.net.URLEncoder;

public class MainActivity extends Activity {
    WebView web;
    EditText input;

    String home() {
        return "<html><head><meta name='viewport' content='width=device-width,initial-scale=1'>"
        + "<style>body{margin:0;font-family:sans-serif;color:white;text-align:center;background:linear-gradient(180deg,#2e1065,#05030d);min-height:100vh}"
        + "h1{font-size:52px;letter-spacing:6px;margin:70px 0 5px;text-shadow:0 0 35px #a78bfa}"
        + "p{opacity:.85}.grid{display:grid;grid-template-columns:1fr 1fr;gap:14px;padding:28px}"
        + "a{color:white;text-decoration:none;background:#ffffff1c;border:1px solid #ffffff33;border-radius:22px;padding:26px 8px;font-size:19px}</style></head><body>"
        + "<h1>SOREN</h1><p>Tu navegador. Gratis. Sin Google. Sin rastreo.</p><div class='grid'>"
        + "<a href='https://www.youtube.com'>▶️<br>Videos</a>"
        + "<a href='https://listado.mercadolibre.cl/'>🛍️<br>Tienda</a>"
        + "<a href='https://es.wikipedia.org'>📖<br>Leer</a>"
        + "<a href='https://www.tiktok.com'>🎵<br>TikTok</a>"
        + "</div></body></html>";
    }

    boolean esPago(String url) {
        if (url == null) return false;
        String u = url.toLowerCase();
        return u.contains("pay.google.com")
            || u.contains("payments.google.com")
            || u.contains("play.google.com/store/payment")
            || u.contains("youtube.com/premium")
            || u.contains("youtube.com/paid_memberships");
    }

    boolean esPirata(String texto) {
        if (texto == null) return false;
        String u = texto.toLowerCase();
        return u.contains("piratear")
            || u.contains("pirateado")
            || u.contains("pirateada")
            || u.contains("descargar crack")
            || u.contains("juego crack")
            || u.contains("crackeado")
            || u.contains("keygen")
            || u.contains("torrent")
            || u.contains("magnet:?")
            || u.contains("peliculas gratis completas")
            || u.contains("películas gratis completas")
            || u.contains("ver peliculas gratis online")
            || u.contains("descargar juegos gratis completos")
            || u.contains("apk mod")
            || u.contains("mod apk")
            || u.contains("hackear cuenta")
            || u.contains("robux gratis")
            || u.contains("v-bucks gratis")
            || u.contains("diamantes gratis");
    }

    void mostrarPagina(String titulo, String mensaje) {
        web.loadDataWithBaseURL(null,
            "<html><body style='background:#0b0714;color:white;font-family:sans-serif;text-align:center;padding:80px 24px'>"
            + "<h1>" + titulo + "</h1><p>" + mensaje + "</p>"
            + "</body></html>", "text/html", "UTF-8", null);
    }

    void mostrarGratis() {
        mostrarPagina("🦅 SOREN ES GRATIS",
            "Bloqueamos esa pantalla de pago.<br><br>No tienes que pagar nada para usar Soren.");
    }

    void mostrarPirata() {
        mostrarPagina("🛡️ SOREN TE PROTEGE",
            "Bloqueamos esa página de piratería.<br><br>Soren es limpio: sin juegos pirateados, sin películas pirateadas y sin cracks.");
    }

    void mostrarEscudo() {
        mostrarPagina("🛡️ ESCUDO SOREN",
            "Bloqueamos esa página porque no es segura.<br><br>Soren te protege.");
    }

    boolean bloqueadoPorEscudo(String url) {
        if (url == null) return false;
        if (EscudoSoren.debeExpulsar(url)) return true;
        return !EscudoSoren.esSeguro(url);
    }

    void buscar(String q) {
        q = q.trim();
        if (q.isEmpty()) return;
        String low = q.toLowerCase();
        if (esPago(low)) { mostrarGratis(); return; }
        if (esPirata(low)) { mostrarPirata(); return; }
        if (EscudoSoren.debeExpulsar(low)) { mostrarEscudo(); return; }
        if (low.contains("porno") || low.contains("xxx") || low.contains("onlyfans") || low.contains("hentai")) {
            mostrarPagina("🛡️ SOREN TE PROTEGE", "Contenido bloqueado. Soren es limpio.");
            return;
        }
        if (q.contains(".") && !q.contains(" ")) {
            String url = q.startsWith("http") ? q : "https://" + q;
            if (bloqueadoPorEscudo(url)) { mostrarEscudo(); return; }
            web.loadUrl(url);
            return;
        }
        try {
            String e = URLEncoder.encode(q, "UTF-8");
            String html = "<html><head><meta name='viewport' content='width=device-width,initial-scale=1'>"
            + "<style>body{margin:0;padding:24px;font-family:sans-serif;color:white;background:linear-gradient(180deg,#2e1065,#05030d);min-height:100vh}"
            + "h1{letter-spacing:4px}h1 span{color:#67e8f9}a{display:block;color:white;text-decoration:none;background:#ffffff18;border:1px solid #ffffff2c;border-radius:18px;padding:18px;margin:12px 0}"
            + "small{opacity:.75}</style></head><body><h1>SOREN <span>SEARCH</span></h1><p>Resultados para: " + q + "</p>"
            + "<a href='https://es.wikipedia.org/wiki/Especial:Buscar?search=" + e + "'><b>📖 Wikipedia</b><br><small>Información de " + q + "</small></a>"
            + "<a href='https://www.youtube.com/results?search_query=" + e + "'><b>▶️ YouTube</b><br><small>Videos de " + q + "</small></a>"
            + "<a href='https://www.tiktok.com/search?q=" + e + "'><b>🎵 TikTok</b><br><small>Videos cortos de " + q + "</small></a>"
            + "<a href='https://listado.mercadolibre.cl/" + e + "'><b>🛍️ Mercado Libre</b><br><small>Comprar " + q + "</small></a>"
            + "</body></html>";
            web.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
        } catch (Exception ex) {}
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0b0714"));

        LinearLayout bar = new LinearLayout(this);
        bar.setPadding(18, 28, 18, 14);
        bar.setGravity(Gravity.CENTER_VERTICAL);

        TextView logo = new TextView(this);
        logo.setText("SOREN ");
        logo.setTextColor(Color.WHITE);
        logo.setTextSize(19);
        bar.addView(logo);

        input = new EditText(this);
        input.setHint("Buscar en Soren");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.LTGRAY);
        input.setSingleLine(true);
        bar.addView(input, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        Button go = new Button(this);
        go.setText("Ir");
        go.setOnClickListener(v -> buscar(input.getText().toString()));
        bar.addView(go);
        root.addView(bar);

        web = new WebView(this);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (esPago(url)) { mostrarGratis(); return true; }
                if (esPirata(url)) { mostrarPirata(); return true; }
                if (bloqueadoPorEscudo(url)) { mostrarEscudo(); return true; }
                return false;
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (esPago(url)) { mostrarGratis(); return true; }
                if (esPirata(url)) { mostrarPirata(); return true; }
                if (bloqueadoPorEscudo(url)) { mostrarEscudo(); return true; }
                return false;
            }
        });
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        root.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));

        input.setOnKeyListener((v, code, ev) -> {
            if (code == KeyEvent.KEYCODE_ENTER && ev.getAction() == KeyEvent.ACTION_DOWN) {
                buscar(input.getText().toString());
                return true;
            }
            return false;
        });

        setContentView(root);
        web.loadDataWithBaseURL(null, home(), "text/html", "UTF-8", null);
    }

    @Override public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
}
