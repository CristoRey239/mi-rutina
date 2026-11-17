package com.mirutina.calistenia;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.os.Bundle;

/** Widget "Entrenamiento de hoy": los ejercicios del día. El contenido lo arma {@link Widgets}. */
public class WidgetEntreno extends AppWidgetProvider {
    @Override
    public void onUpdate(Context ctx, AppWidgetManager am, int[] ids) {
        for (int id : ids) Widgets.dibujarEntreno(ctx, am, id);
        Widgets.programarMedianoche(ctx);
    }

    /** Al agrandarlo o achicarlo caben más o menos ejercicios. */
    @Override
    public void onAppWidgetOptionsChanged(Context ctx, AppWidgetManager am, int id, Bundle opciones) {
        Widgets.dibujarEntreno(ctx, am, id);
    }
}
