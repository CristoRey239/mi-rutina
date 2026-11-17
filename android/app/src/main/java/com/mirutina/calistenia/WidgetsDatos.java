package com.mirutina.calistenia;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Datos de los widgets: el plan resumido que arma el celular para el reloj (planParaReloj en
 * www/index.html, mismas claves de FORMATO_RUTINA.md) y la fecha de inicio. Lo guarda WidgetPlugin
 * y los widgets lo leen sin abrir la app.
 *
 * El día de hoy se calcula como computeTodayIndex del celular y Plan.kt del reloj: días desde la
 * fecha de inicio, con todos los días de todas las semanas en orden.
 */
final class WidgetsDatos {

    private static final String PREFS = "widgets";
    private static final String K_PLAN = "plan";
    private static final String K_INICIO = "fechaInicio";

    private WidgetsDatos() {}

    static void guardar(Context ctx, String plan, String fechaInicio) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(K_PLAN, plan)
            .putString(K_INICIO, fechaInicio)
            .apply();
    }

    static final class Ejercicio {
        String nombre;
        String esquema; // "3 × 8 · 2 min"
    }

    static final class Dia {
        String nombre;
        String intensidad;      // "Intensidad alta"… (calculado en el celular)
        boolean entreno;
        List<String> material = new ArrayList<>();
        List<Ejercicio> ejercicios = new ArrayList<>();
    }

    /** Qué mostrar hoy. Sin plan: {@code dia == null}. */
    static final class Hoy {
        Dia dia;
        Dia proximo;            // próximo entrenamiento (si hoy es descanso)
        int diasHastaProximo;
        int diasParaEmpezar;    // > 0: el plan aún no empieza (se muestra su primer día)
        boolean terminado;      // ya pasó el último día del plan
    }

    static Hoy hoy(Context ctx) {
        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        Hoy r = new Hoy();
        String json = p.getString(K_PLAN, null);
        if (json == null) return r;
        try {
            JSONObject raiz = new JSONObject(json);
            List<Dia> dias = leerDias(raiz);
            if (dias.isEmpty()) return r;
            Calendar inicio = fecha(p.getString(K_INICIO, null));
            if (inicio == null) inicio = fecha(raiz.optString("fechaInicio", null));
            if (inicio == null) inicio = hoyCal();
            long diff = TimeUnit.MILLISECONDS.toDays(hoyCal().getTimeInMillis() - inicio.getTimeInMillis() + TimeUnit.HOURS.toMillis(12));
            int i;
            if (diff < 0) { r.diasParaEmpezar = (int) -diff; i = 0; }
            else if (diff >= dias.size()) { r.terminado = true; i = dias.size() - 1; }
            else i = (int) diff;
            r.dia = dias.get(i);
            if (!r.dia.entreno) {
                for (int k = i + 1; k < dias.size(); k++) {
                    if (dias.get(k).entreno) { r.proximo = dias.get(k); r.diasHastaProximo = k - i; break; }
                }
            }
        } catch (Exception e) {
            r.dia = null;
        }
        return r;
    }

    private static List<Dia> leerDias(JSONObject raiz) {
        List<Dia> out = new ArrayList<>();
        JSONArray semanas = raiz.optJSONArray("semanas");
        if (semanas == null) return out;
        for (int s = 0; s < semanas.length(); s++) {
            JSONObject sem = semanas.optJSONObject(s);
            JSONArray dias = sem != null ? sem.optJSONArray("dias") : null;
            if (dias == null) continue;
            for (int j = 0; j < dias.length(); j++) {
                JSONObject d = dias.optJSONObject(j);
                if (d == null) continue;
                Dia dia = new Dia();
                dia.nombre = texto(d, "nombre", "Día " + d.optInt("dia", j + 1));
                dia.intensidad = texto(d, "intensidadTexto", null);
                JSONArray mat = d.optJSONArray("material");
                if (mat != null) for (int k = 0; k < mat.length(); k++) {
                    String m = sinNegrita(mat.optString(k, "")).trim();
                    if (!m.isEmpty()) dia.material.add(m);
                }
                JSONArray ejs = d.optJSONArray("ejercicios");
                if (ejs != null) for (int k = 0; k < ejs.length(); k++) {
                    JSONObject ex = ejs.optJSONObject(k);
                    if (ex == null) continue;
                    Ejercicio e = new Ejercicio();
                    e.nombre = texto(ex, "nombre", "Ejercicio " + (k + 1));
                    e.esquema = esquema(ex);
                    dia.ejercicios.add(e);
                }
                dia.entreno = !d.optBoolean("descanso", false) && !dia.ejercicios.isEmpty();
                out.add(dia);
            }
        }
        return out;
    }

    /** "3 × 8 · 2 min", "3 × 20s" o solo las reps si no hay series fijas. */
    private static String esquema(JSONObject ex) {
        String reps = texto(ex, "repeticiones", "");
        int series = ex.isNull("series") ? 0 : ex.optInt("series", 0);
        String s = series > 0 ? series + " × " + reps : reps;
        Integer seg = segundos(texto(ex, "descansoEntreSeries", null));
        if (seg != null) s += (s.isEmpty() ? "" : " · ") + duracion(seg);
        return s.trim();
    }

    private static final Pattern RE_MIN = Pattern.compile("([\\d.]+)\\s*min");
    private static final Pattern RE_SEG = Pattern.compile("([\\d.]+)\\s*s\\b");

    /** Igual que parseTimeToSeconds: "90s" → 90, "2 min" → 120, "-" → sin descanso. */
    private static Integer segundos(String t) {
        if (t == null || t.trim().isEmpty() || t.trim().equals("-")) return null;
        String s = t.toLowerCase();
        try {
            Matcher m = RE_MIN.matcher(s);
            if (m.find()) return (int) Math.round(Double.parseDouble(m.group(1)) * 60);
            m = RE_SEG.matcher(s);
            if (m.find()) return (int) Math.round(Double.parseDouble(m.group(1)));
        } catch (NumberFormatException ignored) {}
        return null;
    }

    private static String duracion(int seg) {
        if (seg < 120) return seg + " s";
        if (seg % 60 == 0) return (seg / 60) + " min";
        return String.format("%d:%02d min", seg / 60, seg % 60);
    }

    private static String texto(JSONObject o, String k, String porDefecto) {
        if (!o.has(k) || o.isNull(k)) return porDefecto;
        String s = sinNegrita(o.optString(k, "")).trim();
        return s.isEmpty() ? porDefecto : s;
    }

    /** El plan usa **negrita**; el widget muestra texto simple. */
    private static String sinNegrita(String s) { return s.replace("**", ""); }

    private static Calendar hoyCal() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
        return c;
    }

    /** "2026-11-16" → medianoche local de ese día. */
    private static Calendar fecha(String s) {
        if (s == null || !s.trim().matches("\\d{4}-\\d{2}-\\d{2}")) return null;
        String[] p = s.trim().split("-");
        Calendar c = hoyCal();
        c.set(Integer.parseInt(p[0]), Integer.parseInt(p[1]) - 1, Integer.parseInt(p[2]));
        return c;
    }
}
