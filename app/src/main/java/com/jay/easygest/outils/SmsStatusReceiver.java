package com.jay.easygest.outils;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.telephony.SmsManager;
import android.widget.Toast;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class SmsStatusReceiver extends BroadcastReceiver {

    private static final Log log = LogFactory.getLog(SmsStatusReceiver.class);

    @Override
    public void onReceive(Context context, Intent intent) {
//        SmsDatabaseHelper dbHelper = new SmsDatabaseHelper(context);

        String phone = intent.getStringExtra("phone");
        String message = intent.getStringExtra("message");
        android.util.Log.d("TAG", "onReceive: " + phone + " " + message);
        if (SenderSms.SENT_ACTION.equals(intent.getAction())) {
            String status;
            switch (getResultCode()) {
                case Activity.RESULT_OK:
                    status = "Envoyé";
                    Toast.makeText(context, "SMS envoyé", Toast.LENGTH_SHORT).show();
                    break;
                case SmsManager.RESULT_ERROR_GENERIC_FAILURE:
                    status = "Erreur générique";
                    Toast.makeText(context, "Erreur générique", Toast.LENGTH_SHORT).show();
                    break;
                case SmsManager.RESULT_ERROR_NO_SERVICE:
                    status = "Pas de service";
                    Toast.makeText(context, "Pas de service", Toast.LENGTH_SHORT).show();
                    break;
                case SmsManager.RESULT_ERROR_NULL_PDU:
                    status = "PDU null";
                    Toast.makeText(context, "PDU null", Toast.LENGTH_SHORT).show();
                    break;
                case SmsManager.RESULT_ERROR_RADIO_OFF:
                    status = "Radio éteinte";
                    Toast.makeText(context, "Radio éteinte", Toast.LENGTH_SHORT).show();
                    break;
                default:
                    status = "Inconnu";
                    Toast.makeText(context, "sms non envoyé", Toast.LENGTH_SHORT).show();
            }
//            dbHelper.insertSms(phone, message, status);

        } else if (SenderSms.DELIVERED_ACTION.equals(intent.getAction())) {
            String status = (getResultCode() == Activity.RESULT_OK) ? "Livré" : "Non livré";
            Toast.makeText(context, "Statut livraison : " + status, Toast.LENGTH_SHORT).show();
//            dbHelper.insertSms(phone, message, status);
        }
    }
}

