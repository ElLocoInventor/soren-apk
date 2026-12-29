package com.soren.app;
import com.soren.app.seguridad.EscudoSoren;
import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.net.URLDecoder;
import java.net.URLEncoder;

public class MainActivity extends Activity {
    WebView web;
    EditText input;
    LinearLayout bar;
    String ultimaUrl = "";
    boolean mostrandoError = false;
    boolean corrigiendo = false;

    String home() {
        return "<html><head><meta name='viewport' content='width=device-width,initial-scale=1'>"
        + "<style>*{margin:0;padding:0;box-sizing:border-box;font-family:sans-serif;-webkit-tap-highlight-color:transparent}"
        + "body{background:#05030d;color:white;overflow:hidden}"
        + ".app{position:fixed;inset:0;background:url('IMG-20261228-WA0441.webp') center/100% 100% no-repeat}"
        + ".zona{position:absolute;display:block;background:transparent;border:0;cursor:pointer}"
        + ".zona:active{background:#ffffff22;border-radius:24px}"
        + "form{position:absolute;left:5%;top:43.2%;width:90%;height:7.2%;display:flex}"
        + "input{flex:1;background:transparent;border:0;outline:0;color:white;font-size:16px;padding:0 10px 0 15%;min-width:0;text-shadow:0 1px 8px #000}"
        + "input::placeholder{color:#ffffffdd}"
        + "form button{width:17%;background:transparent;border:0;cursor:pointer}"
        + ".videos{left:3%;top:52.3%;width:23%;height:11.5%}"
        + ".tienda{left:27%;top:52.3%;width:23%;height:11.5%}"
        + ".leer{left:51%;top:52.3%;width:23%;height:11.5%}"
        + ".mas{left:75%;top:52.3%;width:23%;height:11.5%}"
        + ".favoritos{left:4%;top:68%;width:45%;height:16.5%}"
        + ".historial{left:51%;top:68%;width:45%;height:16.5%}"
        + ".inicio{left:0;top:88%;width:25%;height:12%}"
        + ".explorar{left:25%;top:88%;width:25%;height:12%}"
        + ".fav2{left:50%;top:88%;width:25%;height:12%}"
        + ".mas2{left:75%;top:88%;width:25%;height:12%}"
        + ".screen{display:none;position:fixed;inset:0;background:radial-gradient(circle at top,#7c3aedcc,#0b0714 65%);z-index:99;padding:56px 20px 30px;overflow:auto;text-align:center}"
        + ".screen h1{font-size:44px;margin:12px 0;text-shadow:0 0 50px #a78bfa}"
        + ".screen>button{margin-top:30px;padding:14px 28px;font-size:16px;border:0;border-radius:999px;background:linear-gradient(135deg,#8b5cf6,#06b6d4);color:white}"
        + ".screen a{display:block;color:white;text-decoration:none;background:#ffffff14;border:1px solid #ffffff2a;border-radius:20px;padding:16px;margin:12px 0;font-size:17px;text-align:left}"
        + "</style></head><body>"
        + "<div class='app'>"
        + "<form onsubmit='go(event)'><input id='q' autocomplete='off' placeholder='A⃨q⃨u⃨í c⃨o⃨m⃨i⃨e⃨n⃨z⃨a⃨ t⃨u⃨ h⃨i⃨s⃨t⃨o⃨r⃨i⃨a⃨...'><button aria-label='Buscar'></button></form>"
        + "<a class='zona videos' href='https://www.youtube.com'></a>"
        + "<a class='zona tienda' href='https://listado.mercadolibre.cl/'></a>"
        + "<a class='zona leer' href='https://es.wikipedia.org'></a>"
        + "<button class='zona mas' onclick=\"show('menu')\"></button>"
        + "<button class='zona favoritos' onclick=\"show('favs')\"></button>"
        + "<button class='zona historial' onclick='verHistorial()'></button>"
        + "<button class='zona inicio' onclick='location.reload()'></button>"
        + "<button class='zona explorar' onclick=\"document.getElementById('q').focus()\"></button>"
        + "<button class='zona fav2' onclick=\"show('favs')\"></button>"
        + "<button class='zona mas2' onclick=\"show('menu')\"></button>"
        + "</div>"
        + "<div id='menu' class='screen'><h1>Más</h1>"
        + "<a href='https://www.tiktok.com'>🎵 TikTok</a><a href='https://www.instagram.com'>📸 Instagram</a>"
        + "<a href='https://open.spotify.com'>🎧 Spotify</a><a href='https://www.pinterest.com'>📌 Pinterest</a>"
        + "<a href='https://github.com'>🐙 GitHub</a><a href='https://discord.com'>💬 Discord</a>"
        + "<button onclick=\"hide('menu')\">Volver</button></div>"
        + "<div id='favs' class='screen'><h1>Favoritos</h1>"
        + "<a href='https://www.youtube.com'>▶️ YouTube</a><a href='https://www.tiktok.com'>🎵 TikTok</a>"
        + "<a href='https://www.instagram.com'>📸 Instagram</a><a href='https://listado.mercadolibre.cl/'>🛍️ Mercado Libre</a>"
        + "<button onclick=\"hide('favs')\">Volver</button></div>"
        + "<div id='hist' class='screen'><h1>Historial</h1><div id='lista'></div>"
        + "<button onclick=\"hide('hist')\">Volver</button></div>"
        + "<script>"
        + "function show(id){document.getElementById(id).style.display='block'}"
        + "function hide(id){document.getElementById(id).style.display='none'}"
        + "function verHistorial(){let h=JSON.parse(localStorage.getItem('soren_hist')||'[]');"
        + "document.getElementById('lista').innerHTML=h.length?h.map(x=>'<a href=\"soren://buscar?q='+encodeURIComponent(x)+'\">'+x+'</a>').join(''):'<p>Todavía no buscas nada.</p>';show('hist')}"
        + "function go(e){e.preventDefault();let q=document.getElementById('q').value.trim();if(!q)return;"
        + "let h=JSON.parse(localStorage.getItem('soren_hist')||'[]');h.unshift(q);localStorage.setItem('soren_hist',JSON.stringify(h.slice(0,20)));"
        + "location.href='soren://buscar?q='+encodeURIComponent(q)}"
        + "</script></body></html>";
    }

    String paginaError() {
        return "<html><head><meta name='viewport' content='width=device-width,initial-scale=1'>"
        + "<style>*{margin:0;padding:0;box-sizing:border-box;-webkit-tap-highlight-color:transparent}"
        + "body{background:#1a0f1e;overflow:hidden}"
        + ".app{position:fixed;inset:0;background:url('IMG-20261228-WA0451.webp') center/100% 100% no-repeat}"
        + ".zona{position:absolute;display:block;background:transparent;border:0;cursor:pointer}"
        + ".zona:active{background:#ffffff33;border-radius:999px}"
        + ".nav1{left:63%;top:1%;width:10%;height:5%}"
        + ".nav2{left:73%;top:1%;width:11%;height:5%}"
        + ".nav3{left:84%;top:1%;width:9%;height:5%}"
        + ".nav4{left:93%;top:1%;width:7%;height:5%}"
        + ".volver{left:1%;top:66.5%;width:22%;height:4.5%}"
        + ".reintentar{left:24%;top:66.5%;width:18%;height:4.5%}"
        + ".regresar{left:1%;top:71.5%;width:33%;height:4.5%}"
        + "</style></head><body><div class='app'>"
        + "<a class='zona nav1' href='soren://home'></a>"
        + "<a class='zona nav2' href='soren://home'></a>"
        + "<a class='zona nav3' href='soren://home'></a>"
        + "<a class='zona nav4' href='soren://home'></a>"
        + "<a class='zona volver' href='soren://home'></a>"
        + "<a class='zona reintentar' href='soren://reintentar'></a>"
        + "<a class='zona regresar' href='soren://regresar'></a>"
        + "</div></body></html>";
    }

    void irHome() {
        mostrandoError = false;
        web.loadDataWithBaseURL("file:///android_asset/", home(), "text/html", "UTF-8", null);
    }

    void mostrarError(String url) {
        if (mostrandoError) return;
        if (url != null && !url.isEmpty() && !url.contains("android_asset")) ultimaUrl = url;
        mostrandoError = true;
        web.loadDataWithBaseURL("file:///android_asset/", paginaError(), "text/html", "UTF-8", null);
    }

    boolean esPago(String url) {
        if (url == null) return false;
        String u = url.toLowerCase();
        return u.contains("pay.google.com") || u.contains("payments.google.com")
            || u.contains("play.google.com/store/payment") || u.contains("youtube.com/premium")
            || u.contains("youtube.com/paid_memberships");
    }

    boolean esPirata(String texto) {
        if (texto == null) return false;
        String u = texto.toLowerCase();
        return u.contains("piratear") || u.contains("pirateado") || u.contains("pirateada")
            || u.contains("descargar crack") || u.contains("juego crack") || u.contains("crackeado")
            || u.contains("keygen") || u.contains("torrent") || u.contains("magnet:?")
            || u.contains("peliculas gratis completas") || u.contains("películas gratis completas")
            || u.contains("ver peliculas gratis online") || u.contains("descargar juegos gratis completos")
            || u.contains("apk mod") || u.contains("mod apk") || u.contains("hackear cuenta")
            || u.contains("robux gratis") || u.contains("v-bucks gratis") || u.contains("diamantes gratis");
    }

    void mostrarPagina(String titulo, String mensaje) {
        web.loadDataWithBaseURL(null,
            "<html><body style='background:#0b0714;color:white;font-family:sans-serif;text-align:center;padding:80px 24px'>"
            + "<h1>" + titulo + "</h1><p>" + mensaje + "</p>"
            + "<p><a href='soren://home' style='color:#67e8f9'>Volver al inicio</a></p>"
            + "</body></html>", "text/html", "UTF-8", null);
    }

    void mostrarGratis() {
        mostrarPagina("🦅 SOREN ES GRATIS", "Bloqueamos esa pantalla de pago.<br><br>No tienes que pagar nada para usar Soren.");
    }

    void mostrarPirata() {
        mostrarPagina("🛡️ SOREN TE PROTEGE", "Bloqueamos esa página de piratería.<br><br>Soren es limpio: sin juegos pirateados, sin películas pirateadas y sin cracks.");
    }

    void mostrarEscudo() {
        mostrarPagina("🛡️ ESCUDO SOREN", "Bloqueamos esa página porque no es segura.<br><br>Soren te protege.");
    }

    boolean bloqueadoPorEscudo(String url) {
        if (url == null) return false;
        if (EscudoSoren.debeExpulsar(url)) return true;
        return !EscudoSoren.esSeguro(url);
    }

    boolean manejar(String url) {
        if (url == null) return false;
        if (url.startsWith("soren://home")) { corrigiendo = false; irHome(); return true; }
        if (url.startsWith("soren://reintentar")) {
            mostrandoError = false;
            if (!ultimaUrl.isEmpty()) web.loadUrl(ultimaUrl); else irHome();
            return true;
        }
        if (url.startsWith("soren://regresar")) {
            corrigiendo = true;
            irHome();
            input.setText(ultimaUrl);
            input.setSelection(input.getText().length());
            bar.setVisibility(View.VISIBLE);
            input.requestFocus();
            return true;
        }
        if (url.startsWith("soren://buscar?q=")) {
            try { buscar(URLDecoder.decode(url.substring(17), "UTF-8")); } catch (Exception e) {}
            return true;
        }
        if (esPago(url)) { mostrarGratis(); return true; }
        if (esPirata(url)) { mostrarPirata(); return true; }
        if (bloqueadoPorEscudo(url)) { mostrarEscudo(); return true; }
        ultimaUrl = url;
        return false;
    }

    void buscar(String q) {
        q = q.trim();
        if (q.isEmpty()) return;
        corrigiendo = false;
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
            ultimaUrl = url;
            mostrandoError = false;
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
            + "<a href='soren://home'><b>🏠 Volver a tu diseño</b></a>"
            + "</body></html>";
            web.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
        } catch (Exception ex) {}
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0b0714"));

        bar = new LinearLayout(this);
        bar.setPadding(18, 28, 18, 14);
        bar.setGravity(Gravity.CENTER_VERTICAL);

        TextView logo = new TextView(this);
        logo.setText("SOREN ");
        logo.setTextColor(Color.WHITE);
        logo.setTextSize(19);
        logo.setOnClickListener(v -> { corrigiendo = false; irHome(); });
        bar.addView(logo);

        input = new EditText(this);
        input.setHint("Aquí comienza tu historia...");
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
                return manejar(request.getUrl().toString());
            }
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return manejar(url);
            }
            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                boolean esDiseno = url != null && url.contains("android_asset");
                bar.setVisibility(esDiseno && !corrigiendo ? View.GONE : View.VISIBLE);
                if (!esDiseno && url != null && url.startsWith("http")) ultimaUrl = url;
            }
            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) mostrarError(request.getUrl().toString());
            }
            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                mostrarError(failingUrl);
            }
            @Override
            public void onReceivedHttpError(WebView view, WebResourceRequest request, WebResourceResponse response) {
                if (request.isForMainFrame() && response.getStatusCode() >= 400) {
                    mostrarError(request.getUrl().toString());
                }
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
        irHome();
    }

    @Override public void onBackPressed() {
        if (mostrandoError) { corrigiendo = false; irHome(); }
        else if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
}
