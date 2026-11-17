package com.mirutina.calistenia;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;

/** Widget "Qué llevar hoy": el material del día. El contenido lo arma {@link Widgets}. */
public class WidgetMaterial extends AppWidgetProvider {
    @Override
    public void onUpdate(Context ctx, AppWidgetManager am, int[] ids) {
        for (int id : ids) Widgets.dibujarMaterial(ctx, am, id);
        Widgets.programarMedianoche(ctx);
    }
}
