package com.soren.app.seguridad;

public class EscudoSoren {

    private static int acciones = 0;
    private static long inicio = System.currentTimeMillis();

    public static boolean esSeguro(String url) {
        if (url == null) return false;
        String u = url.toLowerCase();
        if (u.contains("malware")) return false;
        if (u.contains("phishing")) return false;
        if (u.contains("virus")) return false;
        return u.startsWith("https://");
    }

    public static boolean debeExpulsar() {
        long ahora = System.currentTimeMillis();
        if (ahora - inicio > 10000) {
            inicio = ahora;
            acciones = 0;
        }
        acciones++;
        return acciones > 20;
    }
}
