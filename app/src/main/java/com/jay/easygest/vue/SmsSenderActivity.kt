package com.jay.easygest.vue

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.telephony.SmsManager
import android.telephony.SubscriptionManager
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.jay.easygest.R
import com.jay.easygest.controleur.SmsSendercontrolleur
import com.jay.easygest.model.SmsnoSentModel
import com.jay.easygest.outils.PreferedServiceHelper
import com.jay.easygest.outils.VariablesStatique.ATTENTION
import com.jay.easygest.outils.VariablesStatique.ECHEC_BUTTON
import com.jay.easygest.outils.VariablesStatique.OK_BUTTON
import com.jay.easygest.outils.VariablesStatique.PARTI
import com.jay.easygest.outils.VariablesStatique.PENDING
import com.jay.easygest.vue.ui.clients.ClientViewModel
import com.jay.easygest.vue.viewmodels.RecycleViewSmsAdapter
import com.jay.easygest.vue.viewmodels.SettingsViewModel
import androidx.appcompat.app.AlertDialog
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.jay.easygest.outils.SmsRappelWorker


private const val SMS_NON_ENVOYE = "non envoyé"
private const val SMS_ENVOYE = "envoyé"

class SmsSenderActivity : AppCompatActivity() {

    private var adapter: RecyclerView.Adapter<*>? = null
    private lateinit var recyclerView: RecyclerView
    private val clientViewModel: ClientViewModel by viewModels()
    private val settingsViewModel: SettingsViewModel by viewModels()
    private lateinit var buttonSend: Button
    private lateinit var buttonRedirectToListeCredits: TextView
    private lateinit var textStatus: TextView

    // Actions utilisées pour les PendingIntent renvoyés par le système SMS
    private val ACTION_SMS_SENT = "com.jay.easygest.SMS_SENT"
    private val ACTION_SMS_DELIVERED = "com.jay.easygest.SMS_DELIVERED"

    private val REQUEST_CODE_SEND_SMS = 100

    // Message en attente d'envoi si la permission vient d'être demandée
    private var pendingPhoneNumber: String? = null
    private var pendingMessage: String? = null

    private  var requestCodeResentSms: Int? = null
    private  var smsid: Int = 0
    private var sms: SmsnoSentModel? = null
    private var isinialSendTriggered = false
    private lateinit var buttonRappelTousClients: Button
    private val REQUEST_CODE_RAPPEL_MASSE = 200



    // --- Listener : statut d'ENVOI (le SMS a-t-il quitté le téléphone ?) ---
    private val smsSentReceiver = object : BroadcastReceiver() {

        override fun onReceive(context: Context, intent: Intent) {
            Log.d("TAG", "onReceive: invoked")

            var status = when (resultCode) {
                RESULT_OK -> SMS_ENVOYE
                else -> SMS_NON_ENVOYE
            }
            val statusText = when (resultCode) {
                RESULT_OK ->
                    "${OK_BUTTON}SMS envoyé avec succès"
                SmsManager.RESULT_ERROR_GENERIC_FAILURE ->
                    "$ECHEC_BUTTON Échec de l'envoi : erreur générique"
                SmsManager.RESULT_ERROR_NO_SERVICE ->
                    "$ECHEC_BUTTON Échec de l'envoi : pas de service réseau"
                SmsManager.RESULT_ERROR_NULL_PDU ->
                    "$ECHEC_BUTTON Échec de l'envoi : PDU nul"
                SmsManager.RESULT_ERROR_RADIO_OFF ->
                    "$ECHEC_BUTTON Échec de l'envoi : radio éteinte (mode avion ?)"
                else ->
                    "$ECHEC_BUTTON Échec de l'envoi : code inconnu ($resultCode)"
            }
            textStatus.text = statusText
            val intentclientId = intent.getIntExtra("clientId", 0)
            val intentsmsId = intent.getIntExtra("smsid", 0)

            val requestCodeResendSms = settingsViewModel.requestCodeResentSms.value
            Log.d("TAG", "onReceive: status : $status  intentclientId = $intentclientId smsclientid = ${sms?.client?.id}  requestCodeResendSms = $requestCodeResendSms  sms?.message = ${sms?.message}")
            if (status.equals(SMS_NON_ENVOYE)){
                textStatus.append("\n message archivé")
                status = ""
//                clientViewModel.smsnoSentModel.value = null
                settingsViewModel.requestCodeResentSms.value = null

            }

            if (status.equals(SMS_ENVOYE) && intentclientId != 0 && intentclientId == sms?.client?.id && intentsmsId == sms?.id  && requestCodeResendSms == 0){
                Log.d("TAG", "onReceive: envoyer 1")
                val smsSendercontrolleur = SmsSendercontrolleur.getSmsSendercotrolleurInstance(context)
                val success = smsSendercontrolleur.delete(sms)
                if (success){
                    val intenttoaff = Intent(this@SmsSenderActivity, GestionActivity::class.java)
                    intenttoaff.putExtra("msg",statusText)
                    startActivity(intenttoaff)

                }

            }

            if (status.equals(SMS_ENVOYE) && requestCodeResendSms == 1){

                if (sms != null){
                    Log.d("TAG", "onReceive: envoyer 2")
                    val smsSendercontrolleur = SmsSendercontrolleur.getSmsSendercotrolleurInstance(context)
                    val success = smsSendercontrolleur.delete(sms)
                    if (success){
                        status = ""
                        settingsViewModel.requestCodeResentSms.value = null
                        creerliste()

                    }
                }

            }


            if (status.equals(SMS_ENVOYE) && intentclientId == 0 ){
                val preferedServiceHelper = PreferedServiceHelper(this@SmsSenderActivity)
                preferedServiceHelper.saveDevNotifyState(true)
                status = ""
            }

        }


    }


    // --- Listener : statut de LIVRAISON (le destinataire a-t-il reçu le SMS ?) ---
    private val smsDeliveredReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val deliveryText = when (resultCode) {
                RESULT_OK -> "$PARTI SMS livré au destinataire"
                RESULT_CANCELED -> "$ATTENTION SMS non livré"
                else -> "$ATTENTION statut de livraison inconnu"
            }
            // On complète le texte de statut sans écraser le message d'envoi
            textStatus.append("\n$deliveryText")
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_smssender)
        val smsSendercontrolleur = SmsSendercontrolleur.getSmsSendercotrolleurInstance(this)

        requestCodeResentSms = intent.getIntExtra("requestCodeResentSms",0)
        smsid = intent.getIntExtra("smsid",0)
        sms = smsSendercontrolleur.findSmsnoSentByid(smsid)
        settingsViewModel.requestCodeResentSms.value = requestCodeResentSms

//        Log.d("TAG", "onCreate: invoked: smsid extra intent : $smsid  clientId : ${sms?.clientid} objet : ${sms?.objet} destinataire : ${sms?.client?.telephone} message : ${sms?.message}   requestCodeResentSms : $requestCodeResentSms ")
        buttonRedirectToListeCredits = findViewById(R.id.buttonRedirectToCredits)
        textStatus = findViewById(R.id.textStatus)

        recyclerView = findViewById(R.id.sms_recycleView)
        val layoutManager: RecyclerView.LayoutManager = LinearLayoutManager(this)
        recyclerView.setLayoutManager(layoutManager)
        recyclerView.setHasFixedSize(true)
        clientViewModel.smsnoSentModels

        // methode pour envoyer automatiquement le message
        if (sms != null){
            // Enregistrement dynamique des BroadcastReceiver
            registerSmsReceivers()
            val rawphone = sms?.client?.telephone?.replace("\\s+".toRegex(), "") ?:""
            val destinataire = if (rawphone.startsWith("+")) rawphone else "+225$rawphone"
            if (!isinialSendTriggered){
              isinialSendTriggered = true
              sendSmsWithPermissionCheck(destinataire, sms)
            }

        }
        buttonRappelTousClients = findViewById(R.id.buttonRappelTousClients)
        buttonRappelTousClients.setOnClickListener {
            confirmerEtLancerRappelMasse()
        }


        creerliste()
        redirectToArticle()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            // Toujours désinscrire les receivers pour éviter les fuites mémoire
            unregisterReceiver(smsSentReceiver)
            unregisterReceiver(smsDeliveredReceiver)
        }catch (e: Exception){
            //do nothing
            Log.d("TAG", "onDestroy: ${e.message}")
        }

    }

    private fun redirectToArticle() {
        buttonRedirectToListeCredits.setOnClickListener {
            val intenttoaff = Intent(this@SmsSenderActivity, GestionActivity::class.java)
            startActivity(intenttoaff)
        }

    }


    fun creerliste() {
        try {
            clientViewModel.smsnoSentModels.observe(
                this,
                Observer { smss ->
                     adapter = RecycleViewSmsAdapter(this, smss)
                    recyclerView.setAdapter(adapter)
                })
        } catch (e: Exception) {
            Toast.makeText(this, "un problème rencontré", Toast.LENGTH_SHORT).show()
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
            registerReceiver(smsSentReceiver, sentFilter, RECEIVER_NOT_EXPORTED)
            registerReceiver(smsDeliveredReceiver, deliveredFilter, RECEIVER_NOT_EXPORTED)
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
    private fun sendSmsWithPermissionCheck(phone: String?, smsnoSentModel: SmsnoSentModel?) {

        val permissionNeed = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
            != PackageManager.PERMISSION_GRANTED
        ){
            permissionNeed.add(Manifest.permission.SEND_SMS)
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)
            != PackageManager.PERMISSION_GRANTED
        ){
            permissionNeed.add(Manifest.permission.READ_PHONE_STATE)
        }
        if ( permissionNeed.isNotEmpty()) {
            pendingPhoneNumber = phone
            pendingMessage = smsnoSentModel?.message
            ActivityCompat.requestPermissions(
                this,
                permissionNeed.toTypedArray(),
                REQUEST_CODE_SEND_SMS
            )
            if (::buttonSend.isInitialized){
                buttonSend.isEnabled = true
            }

        } else {
            if (phone != null &&  smsnoSentModel?.message != null) {
                sendSms(phone, smsnoSentModel.message)
            }

        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_SEND_SMS) {
            val isSendSmsPermissionGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
            if (isSendSmsPermissionGranted) {
                val phone = pendingPhoneNumber
                val message = pendingMessage
                if (phone != null && message != null) {
                    sendSms(phone, message)
                }
            } else {
                Toast.makeText(
                    this,
                    "Permission SEND_SMS refusée : impossible d'envoyer le SMS",
                    Toast.LENGTH_LONG
                ).show()
                if (::buttonSend.isInitialized){
                    buttonSend.isEnabled = true
                }
            }
            pendingPhoneNumber = null
            pendingMessage = null
        }

        if (requestCode == REQUEST_CODE_RAPPEL_MASSE) {
            val isSendSmsGranted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.SEND_SMS
            ) == PackageManager.PERMISSION_GRANTED

            if (isSendSmsGranted) {
                demarrerRappelWorkManager()
            } else {
                Toast.makeText(
                    this,
                    "Permission SEND_SMS refusée : impossible de lancer les rappels.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    }

    /**
     * Envoie le SMS via SmsManager. On attache deux PendingIntent :
     * - sentPendingIntent : déclenché quand le SMS quitte l'appareil (ou échoue). DeliveredPendingIntent : déclenché quand l'accusé de réception réseau arrive.
     *
     * Un méssage long (>160 caractères) est automatiquement découpé en
     * plusieurs parties via divideMessage / sendMultipartTextMessage.
     */
    private fun sendSms(phoneNumber: String?, message: String?) {
        val smsManager: SmsManager = getActiveSmsManager()
        val piFlags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        val pendingMessage = "$PENDING Envoi en cours..."
        textStatus.text = pendingMessage

        val parts = smsManager.divideMessage(message)
        if (parts.size > 1) {
            // Message multipart : une liste de PendingIntent par partie
            val sentIntents = ArrayList<PendingIntent>()
            val deliveredIntents = ArrayList<PendingIntent>()
            for (i in parts.indices) {
                val sentIntent = Intent(ACTION_SMS_SENT).apply {
                    setPackage(`package`)
                    putExtra("clientId", sms?.client?.id)
                    putExtra("smsid", sms?.id)
                    putExtra("partIndex",i)
                }
                sentIntents.add(
                     PendingIntent.getBroadcast(applicationContext, i, sentIntent , piFlags)
                )
                val deliveredIntent = Intent(ACTION_SMS_DELIVERED).apply {
                    setPackage(`package`)
                    putExtra("clientId", sms?.client?.id)
                    putExtra("smsid", sms?.id)
                    putExtra("partIndex",i)
                }
                deliveredIntents.add(
                   PendingIntent.getBroadcast(applicationContext, i, deliveredIntent , piFlags)
                )
            }
            smsManager.sendMultipartTextMessage(
                phoneNumber, null, parts, sentIntents, deliveredIntents
            )
        } else {
            val sentIntent = Intent(ACTION_SMS_SENT).apply {
                setPackage(`package`)
                putExtra("clientId", sms?.client?.id)
                putExtra("smsid", sms?.id)

            }
          val  sentPendingIntent = PendingIntent.getBroadcast(applicationContext, 0, sentIntent , piFlags)
            val deliveredIntent = Intent(ACTION_SMS_DELIVERED).apply {
                setPackage(`package`)
                putExtra("clientId", sms?.client?.id)
                putExtra("smsid", sms?.id)
            }
            val  deliveredPendingIntent =  PendingIntent.getBroadcast(applicationContext, 0, deliveredIntent , piFlags)
            smsManager.sendTextMessage(
                phoneNumber, null, message, sentPendingIntent, deliveredPendingIntent
            )
        }

    }
    private fun getActiveSmsManager(): SmsManager{
            //1 definir l'id par de defaut defini par le systeme
        val  defaultSubId = SmsManager.getDefaultSmsSubscriptionId()
        if (defaultSubId != SubscriptionManager.INVALID_SUBSCRIPTION_ID){
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getSystemService(SmsManager::class.java).createForSubscriptionId(defaultSubId)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getSmsManagerForSubscriptionId(defaultSubId)
            }
        }
        // 2 sinon chercher manuellement la seule carte sim active indispensable sur android 11 double sim
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED){
            val subscriptionManager = getSystemService(SubscriptionManager::class.java)
            val activeSubs = subscriptionManager.activeSubscriptionInfoList
            if (!activeSubs.isNullOrEmpty()){
                return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    getSystemService(SmsManager::class.java).createForSubscriptionId(defaultSubId)
                } else {
                    @Suppress("DEPRECATION")
                    SmsManager.getSmsManagerForSubscriptionId(defaultSubId)
                }
            }
        }

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            getSystemService(SmsManager::class.java)
        } else {
            @Suppress("DEPRECATION")
            SmsManager.getDefault()
        }
    }



    fun resendSms(smsnoSentModel: SmsnoSentModel) {
        sms  = smsnoSentModel
        clientViewModel.smsnoSentModel.value = smsnoSentModel
        settingsViewModel.updateRequestCodeResentSms(1)

        val rawphone = smsnoSentModel.client?.telephone?.replace("\\s+".toRegex(), "") ?:""
        val destinationAdress = if (rawphone.startsWith("+")) rawphone else "+225$rawphone"
        textStatus.text = destinationAdress
        // Enregistrement dynamique des BroadcastReceiver
        sendSmsWithPermissionCheck(destinationAdress, sms)
        registerSmsReceivers()

    }

    /**
     * Affiche une confirmation avant de lancer l'envoi massif en arrière-plan.
     */
    private fun confirmerEtLancerRappelMasse() {
        AlertDialog.Builder(this)
            .setTitle("Rappel de paiement")
            .setMessage("Voulez-vous envoyer un SMS de rappel à tous les clients ayant un reste à payer ?")
            .setPositiveButton("Envoyer") { _, _ ->
                verifierPermissionsEtLancerWorker()
            }
            .setNegativeButton("Annuler", null)
            .show()
    }


    /**
     * Vérifie SEND_SMS, READ_PHONE_STATE (Android 11 double SIM) et POST_NOTIFICATIONS (Android 13+).
     */
    private fun verifierPermissionsEtLancerWorker() {
        val permissionsRequises = mutableListOf<String>()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            permissionsRequises.add(Manifest.permission.SEND_SMS)
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)
            != PackageManager.PERMISSION_GRANTED
        ) {
            permissionsRequises.add(Manifest.permission.READ_PHONE_STATE)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                permissionsRequises.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (permissionsRequises.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                this,
                permissionsRequises.toTypedArray(),
                REQUEST_CODE_RAPPEL_MASSE
            )
        } else {
            demarrerRappelWorkManager()
        }
    }


    /**
     * Lance SmsRappelWorker en arrière-plan sans bloquer l'interface.
     */
    private fun demarrerRappelWorkManager() {
        val rappelWorkRequest = OneTimeWorkRequestBuilder<SmsRappelWorker>().build()

        WorkManager.getInstance(applicationContext).enqueueUniqueWork(
            "campagne_rappel_sms",
            ExistingWorkPolicy.KEEP, // Ignore si une campagne est déjà en cours
            rappelWorkRequest
        )

        textStatus.text = "$PENDING Campagne de rappel lancée en arrière-plan..."
        Toast.makeText(
            this,
            "Envoi des rappels en cours. Suivez la progression dans vos notifications.",
            Toast.LENGTH_LONG
        ).show()
    }

    

}




