package com.mirutina.calistenia;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;

import androidx.core.content.IntentCompat;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.annotation.CapacitorPlugin;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Recibe un plan de rutina enviado desde "Compartir" o "Abrir con" de Android
 * y se lo pasa a la web como evento "planReceived".
 *
 * - App cerrada: el intent de arranque se procesa en load(); el evento queda
 *   retenido hasta que la web registra su listener.
 * - App abierta: la actividad es singleTask, así que llega por onNewIntent.
 */
@CapacitorPlugin(name = "SharedPlan")
public class SharedPlanPlugin extends Plugin {

    private static final int MAX_BYTES = 2 * 1024 * 1024;

    @Override
    public void load() {
        handleIntent(getActivity().getIntent());
    }

    @Override
    protected void handleOnNewIntent(Intent intent) {
        super.handleOnNewIntent(intent);
        handleIntent(intent);
    }

    private void handleIntent(Intent intent) {
        if (intent == null) return;
        // Al volver desde "Recientes" Android reenvía el intent original: no reimportar.
        if ((intent.getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0) return;

        String action = intent.getAction();
        JSObject data;
        if (Intent.ACTION_SEND.equals(action)) {
            Uri stream = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri.class);
            if (stream != null) {
                data = readUri(stream);
            } else {
                CharSequence text = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
                if (text == null) return;
                data = new JSObject();
                data.put("texto", text.toString());
                data.put("nombre", "");
            }
        } else if (Intent.ACTION_VIEW.equals(action) && intent.getData() != null) {
            data = readUri(intent.getData());
        } else {
            return;
        }

        // Marcar como procesado para no repetirlo si la actividad se recrea.
        intent.setAction(null);
        notifyListeners("planReceived", data, true);
    }

    private JSObject readUri(Uri uri) {
        JSObject data = new JSObject();
        data.put("nombre", displayName(uri));
        try (InputStream in = getContext().getContentResolver().openInputStream(uri)) {
            if (in == null) throw new Exception("sin contenido");
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
                if (out.size() > MAX_BYTES) {
                    data.put("error", "El archivo es demasiado grande (máx. 2 MB). ¿Seguro que es un plan de rutina?");
                    return data;
                }
            }
            String text = new String(out.toByteArray(), StandardCharsets.UTF_8);
            if (text.startsWith("﻿")) text = text.substring(1); // BOM
            data.put("texto", text);
        } catch (Exception e) {
            data.put("error", "No se pudo leer el archivo compartido (" + e.getMessage() + ").");
        }
        return data;
    }

    private String displayName(Uri uri) {
        if ("content".equals(uri.getScheme())) {
            try (Cursor c = getContext().getContentResolver()
                    .query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
                if (c != null && c.moveToFirst() && !c.isNull(0)) return c.getString(0);
            } catch (Exception ignored) { }
        }
        String last = uri.getLastPathSegment();
        return last != null ? last : "";
    }
}
