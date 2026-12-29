package com.soren.app.live;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.widget.Toast;
import com.soren.app.seguridad.PatronSoren;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class SorenLive {

    public static final String URL_VERSION =
        "https://soren-live.pages.dev/version.json";

    static boolean esTelefonoCreador(Activity activity) {
        SharedPreferences p = activity.getSharedPreferences(
            "soren_patron", Context.MODE_PRIVATE);
        SharedPreferences viejo = activity.getSharedPreferences(
            "soren_creador", Context.MODE_PRIVATE);
        return p.contains("patron") || viejo.contains("patron");
    }

    public static void revisar(Activity activity) {
        new Thread(() -> {
            try {
                JSONObject datos = new JSONObject(descargarTexto(URL_VERSION));
                int nueva = datos.optInt("versionCode", 0);
                String nombre = datos.optString("versionName", "");
                String apk = datos.optString("apkUrl", "");
                String notas = datos.optString("notas", "Mejoras nuevas");

                PackageInfo info = activity.getPackageManager()
                    .getPackageInfo(activity.getPackageName(), 0);
                long actual = info.getLongVersionCode();

                if (nueva > actual && !apk.isEmpty()) {
                    activity.runOnUiThread(() -> {
                        if (esTelefonoCreador(activity)) {
                            PatronSoren.mostrar(activity, () ->
                                descargarEInstalar(activity, apk));
                        } else {
                            new AlertDialog.Builder(activity)
                                .setTitle("🦅 Soren Live")
                                .setMessage("Hay una version nueva: " + nombre
                                    + "\n\n" + notas
                                    + "\n\nSe descarga sola, tu solo confirmas instalar.")
                                .setPositiveButton("Actualizar", (d, w) ->
                                    descargarEInstalar(activity, apk))
                                .setNegativeButton("Despues", null)
                                .show();
                        }
                    });
                }
            } catch (Exception e) {
            }
        }).start();
    }

    static String descargarTexto(String direccion) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(direccion).openConnection();
        c.setConnectTimeout(8000);
        c.setReadTimeout(8000);
        BufferedReader lector = new BufferedReader(
            new InputStreamReader(c.getInputStream(), "UTF-8"));
        StringBuilder texto = new StringBuilder();
        String linea;
        while ((linea = lector.readLine()) != null) texto.append(linea);
        lector.close();
        return texto.toString();
    }

    static void descargarEInstalar(Activity activity, String apkUrl) {
        Toast.makeText(activity, "Descargando Soren nuevo...", Toast.LENGTH_LONG).show();
        new Thread(() -> {
            try {
                PackageInstaller instalador =
                    activity.getPackageManager().getPackageInstaller();
                PackageInstaller.SessionParams params =
                    new PackageInstaller.SessionParams(
                        PackageInstaller.SessionParams.MODE_FULL_INSTALL);
                params.setAppPackageName(activity.getPackageName());

                int sesionId = instalador.createSession(params);
                PackageInstaller.Session sesion = instalador.openSession(sesionId);

                HttpURLConnection c =
                    (HttpURLConnection) new URL(apkUrl).openConnection();
                c.setConnectTimeout(15000);
                c.setReadTimeout(30000);

                InputStream entrada = c.getInputStream();
                OutputStream salida = sesion.openWrite("soren.apk", 0, -1);
                byte[] buffer = new byte[8192];
                int leido;
                while ((leido = entrada.read(buffer)) != -1) {
                    salida.write(buffer, 0, leido);
                }
                sesion.fsync(salida);
                salida.close();
                entrada.close();

                Intent intent = new Intent(activity, activity.getClass());
                PendingIntent pendiente = PendingIntent.getActivity(
                    activity, sesionId, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_MUTABLE);

                sesion.commit(pendiente.getIntentSender());
                sesion.close();
            } catch (Exception e) {
                activity.runOnUiThread(() ->
                    Toast.makeText(activity,
                        "No se pudo actualizar: " + e.getMessage(),
                        Toast.LENGTH_LONG).show());
            }
        }).start();
    }
}
