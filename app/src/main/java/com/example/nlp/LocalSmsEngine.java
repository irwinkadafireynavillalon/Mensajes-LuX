package com.example.nlp;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.telephony.SmsManager;
import java.util.ArrayList;

/**
 * LocalSmsEngine (Java - Compatible con AIDE y Termux)
 *
 * Enrutador local de SMS para Android que utiliza exclusivamente
 * el SmsManager oficial de la plataforma, sin librerías externas ni servidores proxy.
 */
public class LocalSmsEngine {

    public interface SendCallback {
        void onSuccess(String destinationNumber, int partsSent);
        void onError(String destinationNumber, String errorMessage);
    }

    private final Context context;

    public LocalSmsEngine(Context context) {
        this.context = context.getApplicationContext();
    }

    /**
     * Obtiene la instancia adecuada de SmsManager según la versión del SDK.
     */
    @SuppressWarnings("deprecation")
    private SmsManager getSystemSmsManager() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return context.getSystemService(SmsManager.class);
        } else {
            return SmsManager.getDefault();
        }
    }

    /**
     * Valida si un número telefónico es apto para envío SMS.
     */
    public boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null) return false;
        String clean = phoneNumber.replaceAll("[\\s\\-\\(\\)]", "");
        return clean.matches("^\\+?[0-9]{7,15}$");
    }

    /**
     * Envía un mensaje SMS dividiéndolo automáticamente en fragmentos
     * si supera el límite estándar de 160 caracteres (multipart SMS).
     *
     * @param destinationNumber Número del destinatario.
     * @param text Contenido del mensaje.
     * @param callback Notificador de resultado.
     */
    public void sendDirectSms(String destinationNumber, String text, SendCallback callback) {
        if (!isValidPhoneNumber(destinationNumber)) {
            if (callback != null) {
                callback.onError(destinationNumber, "Formato de número telefónico no válido para SMS: " + destinationNumber);
            }
            return;
        }

        if (text == null || text.trim().isEmpty()) {
            if (callback != null) {
                callback.onError(destinationNumber, "El contenido del mensaje no puede estar vacío.");
            }
            return;
        }

        try {
            SmsManager smsManager = getSystemSmsManager();
            ArrayList<String> parts = smsManager.divideMessage(text);

            if (parts.size() == 1) {
                smsManager.sendTextMessage(destinationNumber, null, text, null, null);
            } else {
                smsManager.sendMultipartTextMessage(destinationNumber, null, parts, null, null);
            }

            if (callback != null) {
                callback.onSuccess(destinationNumber, parts.size());
            }
        } catch (SecurityException se) {
            if (callback != null) {
                callback.onError(destinationNumber, "Permiso android.permission.SEND_SMS no concedido: " + se.getMessage());
            }
        } catch (Exception e) {
            if (callback != null) {
                callback.onError(destinationNumber, "Fallo al despachar SMS por el módem local: " + e.getMessage());
            }
        }
    }
}
