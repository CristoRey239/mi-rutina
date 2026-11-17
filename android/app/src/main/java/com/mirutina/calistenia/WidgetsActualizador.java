package com.mirutina.calistenia;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Pasa los widgets al día siguiente a medianoche y cuando cambia la fecha, la hora o la zona horaria. */
public class WidgetsActualizador extends BroadcastReceiver {
    @Override
    public void onReceive(Context ctx, Intent intent) {
        Widgets.actualizarTodos(ctx);
    }
}
