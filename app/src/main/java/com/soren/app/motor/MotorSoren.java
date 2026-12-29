package com.soren.app.motor;

import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MotorSoren {

    public static class Resultado {
        public String titulo, descripcion, url, icono;
        public int puntaje;
        public Resultado(String t, String d, String u, String i) {
            titulo = t; descripcion = d; url = u; icono = i;
        }
    }

    static String norm(String s) {
        return s.toLowerCase(Locale.ROOT)
            .replace("á","a").replace("é","e").replace("í","i")
            .replace("ó","o").replace("ú","u").replace("ñ","n");
    }

    static String esc(String s) {
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
                .replace("\"","&quot;");
    }

    static List<Resultado> indice(String q, String e) {
        List<Resultado> r = new ArrayList<>();
        // Paginas propias de Soren
        r.add(new Resultado("Soren Bots", "Crea bots para Discord facil, rapido y gratis", "soren://bots", "🤖"));
        r.add(new Resultado("Soren Aprender", "Tareas, matematicas y estudio", "soren://aprender", "📚"));
        r.add(new Resultado("Soren Juegos", "Juegos limpios dentro de Soren", "soren://juegos", "🎮"));
        r.add(new Resultado("Favoritos", "Tus paginas guardadas", "soren://favoritos", "⭐"));
        // Indice curado por nosotros, sin Google
        r.add(new Resultado("Wikipedia: " + q, "Informacion y definiciones", "https://es.wikipedia.org/wiki/Especial:Buscar?search=" + e, "📖"));
        r.add(new Resultado("YouTube: " + q, "Videos", "https://www.youtube.com/results?search_query=" + e, "▶️"));
        r.add(new Resultado("TikTok: " + q, "Videos cortos", "https://www.tiktok.com/search?q=" + e, "🎵"));
        r.add(new Resultado("Mercado Libre: " + q, "Precios y compras en Chile", "https://listado.mercadolibre.cl/" + e, "🛍️"));
        r.add(new Resultado("Discord", "Servidores y comunidades", "https://discord.com", "💬"));
        r.add(new Resultado("GitHub: " + q, "Codigo y proyectos", "https://github.com/search?q=" + e, "🐙"));
        r.add(new Resultado("Spotify: " + q, "Musica", "https://open.spotify.com/search/" + e, "🎧"));
        r.add(new Resultado("Pinterest: " + q, "Imagenes e ideas", "https://www.pinterest.com/search/pins/?q=" + e, "📌"));
        r.add(new Resultado("Instagram", "Fotos y reels", "https://www.instagram.com", "📸"));
        return r;
    }

    static int puntuar(Resultado x, String[] palabras, String intencion) {
        String texto = norm(x.titulo + " " + x.descripcion + " " + x.url);
        int p = 0;
        for (String w : palabras) {
            if (w.length() < 2) continue;
            if (norm(x.titulo).contains(w)) p += 50;
            if (texto.contains(w)) p += 20;
        }
        if (x.url.startsWith("soren://")) p += 15;
        if (intencion.equals("video") && (texto.contains("youtube") || texto.contains("tiktok"))) p += 60;
        if (intencion.equals("comprar") && texto.contains("mercadolibre")) p += 60;
        if (intencion.equals("aprender") && (texto.contains("wikipedia") || texto.contains("aprender"))) p += 60;
        if (intencion.equals("bot") && (texto.contains("bots") || texto.contains("discord"))) p += 80;
        if (intencion.equals("musica") && texto.contains("spotify")) p += 60;
        if (intencion.equals("juego") && texto.contains("juegos")) p += 60;
        if (intencion.equals("codigo") && texto.contains("github")) p += 60;
        return p;
    }

    static String intencion(String q) {
        String s = norm(q);
        if (s.contains("bot") || s.contains("discord")) return "bot";
        if (s.contains("video") || s.contains("ver ") || s.contains("youtube") || s.contains("tiktok")) return "video";
        if (s.contains("comprar") || s.contains("precio") || s.contains("cuanto vale")) return "comprar";
        if (s.contains("que es") || s.contains("tarea") || s.contains("explica") || s.contains("resumen")) return "aprender";
        if (s.contains("cancion") || s.contains("musica") || s.contains("escuchar")) return "musica";
        if (s.contains("juego") || s.contains("jugar")) return "juego";
        if (s.contains("codigo") || s.contains("programar") || s.contains("github")) return "codigo";
        return "general";
    }

    static String respuestaDirecta(String q) {
        String s = norm(q).trim();
        if (s.equals("hora") || s.contains("que hora")) {
            return "🕐 Son las " + new SimpleDateFormat("HH:mm", Locale.ROOT).format(new Date());
        }
        if (s.contains("que dia") || s.equals("fecha")) {
            return "📅 Hoy es " + new SimpleDateFormat("dd/MM/yyyy", Locale.ROOT).format(new Date());
        }
        // Calculadora simple: 12+5, 8x4, 100/4, 9-3
        try {
            String c = s.replace(" ", "").replace("x", "*").replace(",", ".");
            if (c.matches("[0-9.]+[+\\-*/][0-9.]+")) {
                String[] partes = c.split("(?<=[0-9.])(?=[+\\-*/])|(?<=[+\\-*/])(?=[0-9.])");
                double a = Double.parseDouble(partes[0]);
                double b = Double.parseDouble(partes[2]);
                double res = 0;
                if (partes[1].equals("+")) res = a + b;
                if (partes[1].equals("-")) res = a - b;
                if (partes[1].equals("*")) res = a * b;
                if (partes[1].equals("/")) res = b == 0 ? 0 : a / b;
                String txt = res == Math.floor(res) ? String.valueOf((long) res) : String.valueOf(res);
                return "🧮 " + esc(q) + " = <b>" + txt + "</b>";
            }
        } catch (Exception ignored) {}
        return null;
    }

    public static String buscarHtml(String consulta) {
        String q = consulta.trim();
        String e = "";
        try { e = URLEncoder.encode(q, "UTF-8"); } catch (Exception ignored) {}
        String inten = intencion(q);
        String[] palabras = norm(q).split("\\s+");

        List<Resultado> lista = indice(q, e);
        for (Resultado x : lista) x.puntaje = puntuar(x, palabras, inten);
        Collections.sort(lista, (a, b) -> b.puntaje - a.puntaje);

        StringBuilder h = new StringBuilder();
        h.append("<html><head><meta name='viewport' content='width=device-width,initial-scale=1'>")
         .append("<style>body{margin:0;padding:24px;font-family:sans-serif;color:white;background:linear-gradient(180deg,#2e1065,#05030d);min-height:100vh}")
         .append("h1{letter-spacing:4px}h1 span{color:#67e8f9}a{display:block;color:white;text-decoration:none;background:#ffffff18;border:1px solid #ffffff2c;border-radius:18px;padding:18px;margin:12px 0}")
         .append("small{opacity:.75}.directa{background:#8b5cf633;border:1px solid #a78bfa;border-radius:18px;padding:20px;font-size:20px;margin:16px 0}")
         .append(".motor{opacity:.6;font-size:13px}</style></head><body>")
         .append("<h1>SOREN <span>ENGINE</span></h1>")
         .append("<p>Resultados para: ").append(esc(q)).append("</p>")
         .append("<p class='motor'>Motor original de Soren · intencion: ").append(inten).append("</p>");

        String directa = respuestaDirecta(q);
        if (directa != null) h.append("<div class='directa'>").append(directa).append("</div>");

        for (Resultado x : lista) {
            h.append("<a href='").append(x.url).append("'><b>")
             .append(x.icono).append(" ").append(esc(x.titulo))
             .append("</b><br><small>").append(esc(x.descripcion))
             .append("</small></a>");
        }
        h.append("<a href='soren://home'><b>🏠 Volver a tu diseno</b></a></body></html>");
        return h.toString();
    }
}
