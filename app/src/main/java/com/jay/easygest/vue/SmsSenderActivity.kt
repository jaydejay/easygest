package com.jay.easygest.vue

import android.Manifest
import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.telephony.SmsManager
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.jay.easygest.R
import com.jay.easygest.controleur.SmsSendercontrolleur
import com.jay.easygest.model.SmsnoSentModel
import com.jay.easygest.vue.viewmodels.SettingsViewModel

private const val MSM_NON_ENVOYE = "non envoyé"

class SmsSenderActivity : AppCompatActivity() {

    private lateinit var editPhoneNumber: EditText
    private lateinit var editMessage: EditText
    private lateinit var buttonSend: Button
    private lateinit var buttonRedirectToListeCredits: Button
    private lateinit var textStatus: TextView

    // Actions utilisées pour les PendingIntent renvoyés par le système SMS
    private val ACTION_SMS_SENT = "com.jay.easygest.SMS_SENT"
    private val ACTION_SMS_DELIVERED = "com.jay.easygest.SMS_DELIVERED"

    private val REQUEST_CODE_SEND_SMS = 100

    // Message en attente d'envoi si la permission vient d'être demandée
    private var pendingPhoneNumber: String? = null
    private var pendingMessage: String? = null
    private var settingsViewModel: SettingsViewModel? = null
    private lateinit var smsModel: SmsnoSentModel
    private var isMessageInserted = false // Flag anti-doublon


    // --- Listener : statut d'ENVOI (le SMS a-t-il quitté le téléphone ?) ---
    private val smsSentReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val sms_id = intent.getIntExtra("sms_id", 1)
            var status = when (resultCode) {
                Activity.RESULT_OK -> "envoyé"
                else -> MSM_NON_ENVOYE
            }
            val statusText = when (resultCode) {
                Activity.RESULT_OK ->
                    "✅ SMS envoyé avec succès"
                SmsManager.RESULT_ERROR_GENERIC_FAILURE ->
                    "❌ Échec de l'envoi : erreur générique"
                SmsManager.RESULT_ERROR_NO_SERVICE ->
                    "❌ Échec de l'envoi : pas de service réseau"
                SmsManager.RESULT_ERROR_NULL_PDU ->
                    "❌ Échec de l'envoi : PDU nul"
                SmsManager.RESULT_ERROR_RADIO_OFF ->
                    "❌ Échec de l'envoi : radio éteinte (mode avion ?)"
                else ->
                    "❌ Échec de l'envoi : code inconnu ($resultCode)"
            }
            textStatus.text = statusText
//            Toast.makeText(this@SmsSenderActivity, statusText, Toast.LENGTH_SHORT).show()
            if (status.equals(MSM_NON_ENVOYE)){
                val smsid = smsModel.smsid
                if (smsid == sms_id && !isMessageInserted ){
                    val smsSendercontrolleur = SmsSendercontrolleur.getSmsSendercotrolleurInstance(context)
                    val success = smsSendercontrolleur.insert(smsModel)
                    val intenttoaff = Intent(this@SmsSenderActivity, AfficherclientActivity::class.java)
                    if (success){
                        isMessageInserted = true // Empêche double insertion
                        intenttoaff.putExtra("smssentmessge", " client notifier")
                    }
                    context.startActivity( intenttoaff, null)
                }
            }
        }
    }

    // --- Listener : statut de LIVRAISON (le destinataire a-t-il reçu le SMS ?) ---
    private val smsDeliveredReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val deliveryText = when (resultCode) {
                Activity.RESULT_OK -> "📩 SMS livré au destinataire"
                Activity.RESULT_CANCELED -> "⚠️ SMS non livré"
                else -> "⚠️ Statut de livraison inconnu"
            }
            // On complète le texte de statut sans écraser le message d'envoi
            textStatus.append("\n$deliveryText")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_smssender)
        val bundle: Bundle? = intent.extras
        val destinataire: String? = intent.getStringExtra("phonenumber")
        val message: String? = intent.getStringExtra("message")
        val clientId: Int = intent.getIntExtra("clientId",1)
        smsModel = SmsnoSentModel(clientId, message);
//        editPhoneNumber = findViewById(R.id.editPhoneNumber)
//        editPhoneNumber.setText(destinataire)
//        editMessage = findViewById(R.id.editMessage)
//        editMessage.setText(message)
        buttonSend = findViewById(R.id.buttonSend)
        buttonRedirectToListeCredits = findViewById(R.id.buttonRedirectToCredits)
        textStatus = findViewById(R.id.textStatus)

        // Enregistrement dynamique des BroadcastReceiver
        registerSmsReceivers()
        sendSmsWithPermissionCheck(destinataire, message)
        buttonSend.setOnClickListener {
            buttonSend.isEnabled = false
//            val phone = editPhoneNumber.text.toString().trim()
//            val message = editMessage.text.toString().trim()

//            if (destinataire?.isEmpty() == true || message?.isEmpty() == true) {
//                Toast.makeText(this, "Veuillez remplir le numéro et le message", Toast.LENGTH_SHORT).show()
//                buttonSend.isEnabled = true
//                return@setOnClickListener
//            }

            sendSmsWithPermissionCheck(destinataire, message)
        }
    }



    /**
     * Enregistre les deux receivers qui écoutent les broadcasts déclenchés
     * par les PendingIntent transmis à SmsManager.
     */
    private fun registerSmsReceivers() {
        val sentFilter = IntentFilter(ACTION_SMS_SENT)
        val deliveredFilter = IntentFilter(ACTION_SMS_DELIVERED)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(smsSentReceiver, sentFilter, Context.RECEIVER_NOT_EXPORTED)
            registerReceiver(smsDeliveredReceiver, deliveredFilter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(smsSentReceiver, sentFilter)
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(smsDeliveredReceiver, deliveredFilter)
        }
    }


    /**
     * Vérifie la permission SEND_SMS. Si elle n'est pas accordée, la demande
     * à l'utilisateur et mémorise le message pour l'envoyer une fois la
     * permission obtenue (voir onRequestPermissionsResult).
     */
    private fun sendSmsWithPermissionCheck(phone: String?, message: String?) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            pendingPhoneNumber = phone
            pendingMessage = message
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.SEND_SMS),
                REQUEST_CODE_SEND_SMS
            )
//            buttonSend.isEnabled = true
        } else {
            Log.d("TAG", "sendSmsWithPermissionCheck: evoie 1 ")
            sendSms(phone, message, smsModel)

        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_SEND_SMS) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                val phone = pendingPhoneNumber
                val message = pendingMessage
                if (phone != null && message != null) {
                    Log.d("TAG", "onRequestPermissionsResult: envoie 2 ")
                    sendSms(phone, message,smsModel)
                }
            } else {
                Toast.makeText(
                    this,
                    "Permission SEND_SMS refusée : impossible d'envoyer le SMS",
                    Toast.LENGTH_LONG
                ).show()
                buttonSend.isEnabled = true
            }
            pendingPhoneNumber = null
            pendingMessage = null
        }
    }

    /**
     * Envoie le SMS via SmsManager. On attache deux PendingIntent :
     * - sentPendingIntent : déclenché quand le SMS quitte l'appareil (ou échoue)
     * - deliveredPendingIntent : déclenché quand l'accusé de réception réseau arrive
     *
     * Un message long (>160 caractères) est automatiquement découpé en
     * plusieurs parties via divideMessage / sendMultipartTextMessage.
     */
    private fun sendSms(phoneNumber: String?, message: String?, smsmodel: SmsnoSentModel) {
        val smsManager: SmsManager =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }

        val piFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_IMMUTABLE
        } else {
            0
        }
           val sentIntent = Intent(ACTION_SMS_SENT)
        sentIntent.putExtra("sms_id", smsmodel.smsid)
        val sentPendingIntent = PendingIntent.getBroadcast(
            this, smsmodel.smsid, sentIntent , piFlags
        )
        val deliveredIntent = Intent(ACTION_SMS_DELIVERED)
        deliveredIntent.putExtra("sms_id", smsmodel.smsid)
        val deliveredPendingIntent = PendingIntent.getBroadcast(
            this, smsmodel.smsid, deliveredIntent , piFlags
        )

        textStatus.text = "⏳ Envoi en cours..."

        val parts = smsManager.divideMessage(message)
        if (parts.size > 1) {
            // Message multipart : une liste de PendingIntent par partie
            val sentIntents = ArrayList<PendingIntent>()
            val deliveredIntents = ArrayList<PendingIntent>()
            for (i in parts.indices) {
                sentIntents.add(sentPendingIntent)
                deliveredIntents.add(deliveredPendingIntent)
            }
            smsManager.sendMultipartTextMessage(
                phoneNumber, null, parts, sentIntents, deliveredIntents
            )
        } else {
            smsManager.sendTextMessage(
                phoneNumber, null, message, sentPendingIntent, deliveredPendingIntent
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Toujours désinscrire les receivers pour éviter les fuites mémoire
        unregisterReceiver(smsSentReceiver)
        unregisterReceiver(smsDeliveredReceiver)
    }
}
