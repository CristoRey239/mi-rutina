package com.mirutina.calistenia;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.widget.RemoteViews;

import java.util.Calendar;
import java.util.List;

/**
 * Dibuja los dos widgets de la pantalla de inicio:
 *  - "Qué llevar hoy" (WidgetMaterial): el material del día.
 *  - "Entrenamiento de hoy" (WidgetEntreno): los ejercicios del día con su esquema.
 * Se actualizan cuando la app guarda el plan (WidgetPlugin), a medianoche (WidgetsActualizador)
 * y cuando cambia la hora o la zona horaria del celular.
 */
final class Widgets {

    static final String ACCION_MEDIANOCHE = "com.mirutina.calistenia.WIDGETS_MEDIANOCHE";
    private static final int GRIS = 0xFFA0A0A8;

    private Widgets() {}

    static void actualizarTodos(Context ctx) {
        AppWidgetManager am = AppWidgetManager.getInstance(ctx);
        int[] mat = am.getAppWidgetIds(new ComponentName(ctx, WidgetMaterial.class));
        int[] ent = am.getAppWidgetIds(new ComponentName(ctx, WidgetEntreno.class));
        for (int id : mat) dibujarMaterial(ctx, am, id);
        for (int id : ent) dibujarEntreno(ctx, am, id);
        if (mat.length + ent.length > 0) programarMedianoche(ctx);
    }

    // ---- "Qué llevar hoy" ----
    static void dibujarMaterial(Context ctx, AppWidgetManager am, int id) {
        RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.widget_material);
        WidgetsDatos.Hoy h = WidgetsDatos.hoy(ctx);
        String dia, lista;
        if (h.dia == null) {
            dia = "Mi Rutina";
            lista = "Carga tu plan en la app para ver aquí qué llevar.";
        } else if (h.terminado) {
            dia = "Terminaste tu plan 🏁";
            lista = "Carga tu próximo plan en Ajustes → Mi plan.";
        } else if (!h.dia.entreno) {
            dia = "Hoy descansas";
            lista = h.proximo == null ? "No quedan entrenamientos en este plan."
                : cuando(h.diasHastaProximo) + ": " + h.proximo.nombre + "\n"
                  + (h.proximo.material.isEmpty() ? "Sin material extra." : "Lleva: " + String.join(", ", h.proximo.material));
        } else {
            dia = prefijoInicio(h) + h.dia.nombre;
            lista = h.dia.material.isEmpty() ? "Hoy no necesitas material extra." : vinetas(h.dia.material);
        }
        v.setTextViewText(R.id.wDia, dia);
        v.setTextViewText(R.id.wLista, lista);
        v.setOnClickPendingIntent(R.id.wRaiz, abrirApp(ctx));
        am.updateAppWidget(id, v);
    }

    // ---- "Entrenamiento de hoy" ----
    static void dibujarEntreno(Context ctx, AppWidgetManager am, int id) {
        RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.widget_entreno);
        v.setInt(R.id.wLista, "setMaxLines", Integer.MAX_VALUE); // el launcher conserva el límite anterior
        WidgetsDatos.Hoy h = WidgetsDatos.hoy(ctx);
        String dia, intensidad = null;
        CharSequence lista;
        if (h.dia == null) {
            dia = "Mi Rutina";
            lista = "Carga tu plan en la app para ver aquí tu entrenamiento.";
        } else if (h.terminado) {
            dia = "Terminaste tu plan 🏁";
            lista = "Carga tu próximo plan en Ajustes → Mi plan.";
        } else if (!h.dia.entreno) {
            dia = "Hoy descansas";
            if (h.proximo == null) lista = "No quedan entrenamientos en este plan.";
            else {
                // El próximo entrenamiento, con sus ejercicios (una línea menos: la usa el encabezado).
                int filas = filasQueCaben(am, id);
                SpannableStringBuilder sb = new SpannableStringBuilder(cuando(h.diasHastaProximo) + ": " + h.proximo.nombre + "\n");
                sb.setSpan(new ForegroundColorSpan(0xFFFF8A3D), 0, sb.length() - 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                sb.append(ejercicios(h.proximo.ejercicios, filas - 1));
                lista = sb;
                v.setInt(R.id.wLista, "setMaxLines", filas);
            }
        } else {
            dia = prefijoInicio(h) + h.dia.nombre;
            intensidad = h.dia.intensidad;
            int filas = filasQueCaben(am, id);
            lista = ejercicios(h.dia.ejercicios, filas);
            v.setInt(R.id.wLista, "setMaxLines", filas); // si un nombre largo ocupa dos líneas, se corta con "…"
        }
        v.setTextViewText(R.id.wDia, dia);
        v.setTextViewText(R.id.wLista, lista);
        v.setTextViewText(R.id.wIntensidad, intensidad != null ? intensidad : "");
        v.setViewVisibility(R.id.wIntensidad, intensidad != null ? android.view.View.VISIBLE : android.view.View.GONE);
        v.setOnClickPendingIntent(R.id.wRaiz, abrirApp(ctx));
        am.updateAppWidget(id, v);
    }

    /** Un ejercicio por línea: nombre en negrita y el esquema al lado en gris; si no caben todos, "+N más". */
    private static CharSequence ejercicios(List<WidgetsDatos.Ejercicio> l, int max) {
        SpannableStringBuilder sb = new SpannableStringBuilder();
        int n = l.size() > max ? Math.max(1, max - 1) : l.size();
        for (int i = 0; i < n; i++) {
            WidgetsDatos.Ejercicio e = l.get(i);
            if (sb.length() > 0) sb.append("\n");
            int a = sb.length();
            sb.append(e.nombre);
            sb.setSpan(new StyleSpan(Typeface.BOLD), a, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            if (!e.esquema.isEmpty()) {
                sb.append("   ");
                int b = sb.length();
                sb.append(e.esquema);
                sb.setSpan(new ForegroundColorSpan(GRIS), b, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                sb.setSpan(new RelativeSizeSpan(0.88f), b, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        if (n < l.size()) {
            sb.append("\n");
            int c = sb.length();
            sb.append("+").append(String.valueOf(l.size() - n)).append(" más");
            sb.setSpan(new ForegroundColorSpan(0xFFFF8A3D), c, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return sb;
    }

    /** Cuántas líneas (~21 dp) caben bajo el encabezado (~84 dp) en el alto actual del widget. */
    private static int filasQueCaben(AppWidgetManager am, int id) {
        Bundle o = am.getAppWidgetOptions(id);
        int alto = o != null ? o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0) : 0;
        if (alto <= 0) alto = 180;
        return Math.max(2, (alto - 84) / 21);
    }

    private static String vinetas(List<String> l) {
        StringBuilder sb = new StringBuilder();
        for (String s : l) { if (sb.length() > 0) sb.append("\n"); sb.append("•  ").append(s); }
        return sb.toString();
    }

    private static String prefijoInicio(WidgetsDatos.Hoy h) {
        return h.diasParaEmpezar > 0 ? "Empieza " + (h.diasParaEmpezar == 1 ? "mañana" : "en " + h.diasParaEmpezar + " días") + " · " : "";
    }

    private static String cuando(int dias) { return dias == 1 ? "Mañana" : "En " + dias + " días"; }

    private static PendingIntent abrirApp(Context ctx) {
        Intent i = new Intent(ctx, MainActivity.class).setAction(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return PendingIntent.getActivity(ctx, 0, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    /** A la medianoche (más un minuto) los widgets pasan al día siguiente. Alarma no exacta: no gasta batería. */
    static void programarMedianoche(Context ctx) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, 1);
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 1); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
        Intent i = new Intent(ctx, WidgetsActualizador.class).setAction(ACCION_MEDIANOCHE);
        PendingIntent pi = PendingIntent.getBroadcast(ctx, 0, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        AlarmManager al = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (al != null) al.set(AlarmManager.RTC, c.getTimeInMillis(), pi);
    }
}
