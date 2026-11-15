package com.mirutina.calistenia;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.CommonStatusCodes;
import com.google.android.gms.wearable.Asset;
import com.google.android.gms.wearable.DataMap;
import com.google.android.gms.wearable.PutDataMapRequest;
import com.google.android.gms.wearable.PutDataRequest;
import com.google.android.gms.wearable.Wearable;

import java.nio.charset.StandardCharsets;

/**
 * Envía al reloj (app Wear OS "Mi Rutina", mismo paquete y misma firma) el plan
 * resumido, la fecha de inicio y el modo, con la Data Layer API.
 *
 * Se guarda como un DataItem en la ruta /mi-rutina/plan: Google Play Services lo
 * entrega al reloj cuando esté conectado (aunque ahora no lo esté) y el reloj lo
 * guarda para usarlo sin conexión. El plan va como Asset para no topar con el
 * límite de 100 KB de un DataItem.
 */
@CapacitorPlugin(name = "WearSync")
public class WearSyncPlugin extends Plugin {

    static final String RUTA = "/mi-rutina/plan";

    @PluginMethod
    public void sincronizar(PluginCall call) {
        String plan = call.getString("plan");          // null = no hay plan cargado
        String fechaInicio = call.getString("fechaInicio");
        String modo = call.getString("modo", "detallado");

        PutDataMapRequest req = PutDataMapRequest.create(RUTA);
        DataMap m = req.getDataMap();
        if (plan != null) m.putAsset("plan", Asset.createFromBytes(plan.getBytes(StandardCharsets.UTF_8)));
        m.putString("fechaInicio", fechaInicio != null ? fechaInicio : "");
        m.putString("modo", modo);
        // Siempre distinto: así cada envío llega aunque el contenido no haya cambiado.
        m.putLong("enviado", System.currentTimeMillis());
        PutDataRequest put = req.asPutDataRequest().setUrgent();

        try {
            Wearable.getDataClient(getContext()).putDataItem(put)
                .addOnSuccessListener(item ->
                    Wearable.getNodeClient(getContext()).getConnectedNodes()
                        .addOnSuccessListener(nodos -> {
                            JSObject r = new JSObject();
                            r.put("relojes", nodos.size());
                            call.resolve(r);
                        })
                        .addOnFailureListener(e -> {
                            JSObject r = new JSObject();
                            r.put("relojes", 0);
                            call.resolve(r);
                        }))
                .addOnFailureListener(e -> call.reject(mensajeError(e)));
        } catch (Exception e) {
            call.reject(mensajeError(e));
        }
    }

    private static String mensajeError(Exception e) {
        // Sin la app del reloj (Galaxy Wearable / Wear OS) en el celular, la Data Layer no está disponible.
        if (e instanceof ApiException && ((ApiException) e).getStatusCode() == CommonStatusCodes.API_NOT_CONNECTED) {
            return "Este celular no tiene un reloj emparejado. Empareja tu reloj con la app Galaxy Wearable y vuelve a intentarlo.";
        }
        return "No se pudo enviar al reloj (" + e.getMessage() + ").";
    }
}
