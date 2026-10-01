package com.jay.easygest.outils;

import android.Manifest;
import android.app.Activity;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.telephony.SmsManager;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

/**
 * Classe utilitaire pour envoyer des SMS avec suivi d'état.
 */
public class SenderSms {

    private static final int SMS_PERMISSION_REQUEST_CODE = 100;
    public static final String SENT_ACTION = "SMS_SENT";
    public static final String DELIVERED_ACTION = "SMS_DELIVERED";

    /**
     * Vérifie et demande la permission SEND_SMS.
     */
    public static boolean checkAndRequestPermission(Activity activity) {
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(activity,
                    new String[]{Manifest.permission.SEND_SMS},
                    SMS_PERMISSION_REQUEST_CODE);
            return false;
        }
        return true;
    }

    /**
     * Envoie un SMS avec suivi d'état.
     */
    public static void sendSMS(Activity activity, String phoneNumber, String message) {
        Toast.makeText(activity, "Envoi en cours...", Toast.LENGTH_SHORT).show();
        try {
            if (!checkAndRequestPermission(activity)) {
                Toast.makeText(activity, "Permission SEND_SMS requise", Toast.LENGTH_SHORT).show();
                return;
            }

            // Intent pour suivi d'envoi

            Intent sentIntent = new Intent(SENT_ACTION);
            sentIntent.putExtra("phone", phoneNumber);
            sentIntent.putExtra("message", message);
            PendingIntent sentPI = PendingIntent.getBroadcast(
                    activity, 0, sentIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            // Intent pour suivi de livraison
            Intent deliveredIntent = new Intent(DELIVERED_ACTION);
            deliveredIntent.putExtra("phone", phoneNumber);
            deliveredIntent.putExtra("message", message);
            PendingIntent deliveredPI = PendingIntent.getBroadcast(
                    activity, 0,deliveredIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(phoneNumber, null, message, null, null);
            Toast.makeText(activity, "Envoi en finition...", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(activity, "Erreur lors de l'envoi : " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}