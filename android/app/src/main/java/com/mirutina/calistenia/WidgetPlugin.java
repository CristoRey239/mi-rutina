package com.mirutina.calistenia;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/**
 * Guarda para los widgets de la pantalla de inicio el plan resumido (el mismo que va al reloj)
 * y la fecha de inicio, y los redibuja. Se llama en los mismos momentos que la sincronización del reloj.
 */
@CapacitorPlugin(name = "Widgets")
public class WidgetPlugin extends Plugin {
    @PluginMethod
    public void guardar(PluginCall call) {
        WidgetsDatos.guardar(getContext(), call.getString("plan"), call.getString("fechaInicio"));
        Widgets.actualizarTodos(getContext());
        call.resolve();
    }
}
