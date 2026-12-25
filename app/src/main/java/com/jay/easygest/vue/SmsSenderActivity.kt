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
import com.jay.easygest.outils.VariablesStatique.ECHEC_BUTTON
import com.jay.easygest.outils.VariablesStatique.OK_BUTTON
import com.jay.easygest.outils.VariablesStatique.PENDING
import com.jay.easygest.vue.ui.clients.ClientViewModel
import com.jay.easygest.vue.viewmodels.RecycleViewSmsAdapter
import com.jay.easygest.vue.viewmodels.SettingsViewModel

//private const val SMS_NON_ENVOYE = "non envoyé"
//private const val SMS_ENVOYE = "envoyé"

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
//    private val ACTION_SMS_DELIVERED = "com.jay.easygest.SMS_DELIVERED"

    private val REQUEST_CODE_SEND_SMS = 100

    // Message en attente d'envoi si la permission vient d'être demandée
    private var pendingPhoneNumber: String? = null
    private var pendingClientId: Int? = null
    private var pendingSmsId: Int? = null
    private var pendingMessage: String? = null

    private  var requestCodeResentSms: Int? = null
//    private  var smsid: Int = 0
    private var sms: SmsnoSentModel? = null
    private var isinialSendTriggered = false


    // --- Listener : statut d'ENVOI (le SMS a-t-il quitté le téléphone ?) ---
    private val smsSentReceiver = object : BroadcastReceiver() {

        override fun onReceive(context: Context, intent: Intent) {
//            var status = when (resultCode) {
//                RESULT_OK -> SMS_ENVOYE
//                else -> SMS_NON_ENVOYE
//            }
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
            val intentsmsId = intent.getIntExtra("receiversmsid", 0)

            if (resultCode != RESULT_OK){
                textStatus.append("\n message archivé")

            }

            if (resultCode == RESULT_OK && intentsmsId == sms?.smsid && requestCodeResentSms == 0){

                val smsSendercontrolleur = SmsSendercontrolleur.getSmsSendercotrolleurInstance(context)
                val success = smsSendercontrolleur.delete(sms)
                if (success){
                    val intenttoaff = Intent(this@SmsSenderActivity, GestionActivity::class.java)
                    intenttoaff.putExtra("msg",statusText)
                    startActivity(intenttoaff)

                }

            }

            if (resultCode == RESULT_OK && requestCodeResentSms == 1){

                if (sms != null){
                    val smsSendercontrolleur = SmsSendercontrolleur.getSmsSendercotrolleurInstance(context)
                    val success = smsSendercontrolleur.delete(sms)
                    if (success){
                        creerliste()

                    }
                }

            }


            if (resultCode == RESULT_OK && intentclientId == 0 ){
                val preferedServiceHelper = PreferedServiceHelper(this@SmsSenderActivity)
                preferedServiceHelper.saveDevNotifyState(true)
            }

        }


    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_smssender)
        val smsSendercontrolleur = SmsSendercontrolleur.getSmsSendercotrolleurInstance(this)

        requestCodeResentSms = intent.getIntExtra("requestCodeResentSms",0)
        val smsid = intent.getIntExtra("smsid",0)
        sms = smsSendercontrolleur.findSmsnoSentByid(smsid)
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
            val destinataire = formaterNumeroTelephone(sms?.client?.telephone)
            if (!isinialSendTriggered){
                isinialSendTriggered = true
                sendSmsWithPermissionCheck(destinataire, sms)
            }

        }

        creerliste()
        redirectToArticle()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            // Toujours désinscrire les receivers pour éviter les fuites mémoire
            unregisterReceiver(smsSentReceiver)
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

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(smsSentReceiver, sentFilter, RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(smsSentReceiver, sentFilter)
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
            pendingClientId = smsnoSentModel?.clientid
            pendingSmsId = smsnoSentModel?.smsid

            ActivityCompat.requestPermissions(
                this,
                permissionNeed.toTypedArray(),
                REQUEST_CODE_SEND_SMS
            )
            if (::buttonSend.isInitialized){
                buttonSend.isEnabled = true
            }

        } else {
            if (phone != null && smsnoSentModel != null) {
                sendSms(phone, smsnoSentModel.message, smsnoSentModel.smsid,smsnoSentModel.clientid )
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
                val clientId = pendingClientId
                val smsId = pendingSmsId
                if (phone != null && message != null && clientId != null && smsId != null) {
                    sendSms(phone, message, smsId,clientId)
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
            pendingSmsId = null
            pendingClientId = null
        }
    }

    /**
     * Envoie le SMS via SmsManager. On attache deux PendingIntent :
     * - sentPendingIntent : déclenché quand le SMS quitte l'appareil (ou échoue). DeliveredPendingIntent : déclenché quand l'accusé de réception réseau arrive.
     *
     * Un méssage long (>160 caractères) est automatiquement découpé en
     * plusieurs parties via divideMessage / sendMultipartTextMessage.
     */
    private fun sendSms(phoneNumber: String, message: String, smsId: Int, clientid: Int) {
        val smsManager = getActiveSmsManager()
        val piFlags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        val pendingMessage = "$PENDING Envoi en cours..."
        textStatus.text = pendingMessage

//        val parts = smsManager.divideMessage(message)
//        Log.d("TAG", "sendSms parts : $parts")
//        if (parts.size > 1) {
//            // Message multipart : une liste de PendingIntent par partie
//            val sentIntents = ArrayList<PendingIntent>()
//
//            for (i in parts.indices) {
//                val sentIntent = Intent(ACTION_SMS_SENT).apply {
//                    setPackage(`package`)
//                    putExtra("clientId", clientid)
//                    putExtra("smsid", smsId)
//                }
//                sentIntents.add(
//                    PendingIntent.getBroadcast(applicationContext, i+100, sentIntent , piFlags)
//                )
//
//            }
//            smsManager.sendMultipartTextMessage(
//                phoneNumber, null, parts, sentIntents, null
//            )
//        } else {
            val sentIntent = Intent(ACTION_SMS_SENT).apply {
                setPackage(`package`)
                putExtra("clientId", clientid)
                putExtra("receiversmsid", smsId)

            }
            val  sentPendingIntent = PendingIntent.getBroadcast(this,
                smsId, sentIntent , piFlags)


//            val  deliveredPendingIntent =  PendingIntent.getBroadcast(applicationContext, 2, deliveredIntent , piFlags)
            smsManager.sendTextMessage(phoneNumber, null, message, sentPendingIntent, null)
//        }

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
                val activeSubId = activeSubs[0].subscriptionId
                return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    getSystemService(SmsManager::class.java).createForSubscriptionId(activeSubId)
                } else {
                    @Suppress("DEPRECATION")
                    SmsManager.getSmsManagerForSubscriptionId(activeSubId)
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
//        clientViewModel.smsnoSentModel.value = smsnoSentModel
        settingsViewModel.updateRequestCodeResentSms(1)
        val destinationAdress = formaterNumeroTelephone(smsnoSentModel.client?.telephone)
//        textStatus.text = destinationAdress
        sendSmsWithPermissionCheck(destinationAdress, sms)
        // Enregistrement dynamique des BroadcastReceiver
        registerSmsReceivers()
    }

    private fun formaterNumeroTelephone(telephone: String?): String {
        if (telephone.isNullOrBlank()) return ""
        // Garde uniquement les chiffres (supprime espaces, tirets, parenthèses, +)
        var chiffres = telephone.replace("[^0-9]".toRegex(), "")

        // Si le numéro commence par 00225, on retire 00
        if (chiffres.startsWith("00225")) {
            chiffres = chiffres.substring(2)
        }

        // Si le numéro fait 10 chiffres (ex: 0708091011), on ajoute +225
        return if (chiffres.length == 10) {
            "+225$chiffres"
        } else if (chiffres.startsWith("225") && chiffres.length == 13) {
            "+$chiffres"
        } else {
            "+225$chiffres"
        }
    }


}