package com.jay.easygest.outils


import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SmsManager
import android.telephony.SubscriptionManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import com.jay.easygest.R
import com.jay.easygest.controleur.Accountcontroller
import com.jay.easygest.controleur.Clientcontrolleur
import com.jay.easygest.controleur.Creditcontrolleur
import com.jay.easygest.outils.AccessLocalAppKes
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds


class SmsRappelWorker (private val context: Context, workerParams: WorkerParameters) : CoroutineWorker(context, workerParams){
    private val channelId = "rappel_sms_channel"
    private val notificationId = 1001

    override suspend fun doWork(): Result {
        // 1. Vérifier la permission SEND_SMS
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS)
            != PackageManager.PERMISSION_GRANTED) {
            return Result.failure()
        }

        // 2. Passer en mode Foreground avec une notification de progression
        setForeground(createForegroundInfo("Préparation des rappels de paiement..."))

        val clientControlleur = Clientcontrolleur.getClientcontrolleurInstance(context)
        val creditControlleur = Creditcontrolleur.getCreditcontrolleurInstance(context)
        val accountControlleur = Accountcontroller.getAccountcontrolleurInstance(context)
        val appKessModel = AccessLocalAppKes(context).appkes
        val expediteur = appKessModel?.owner ?: "EasyGest"

        // Récupérer tous vos clients (adaptez selon le nom exact de votre méthode)
        val listeClients = clientControlleur.listeClientsEnArrierePlan() ?: return Result.failure()
        val smsManager = getActiveSmsManager()

        var compteurEnvoyes = 0

        for (client in listeClients) {
            // Vérifier le reste à payer du client
            val resteCreditAPayer = creditControlleur.getTresteCreditClient(client)
            val resteAccountAPayer =  accountControlleur.getTresteAccountClient(client)

            val message = if (resteCreditAPayer > 0 && resteAccountAPayer > 0 ){
                "$expediteur\n" +
                "Bonjour ${client.nom} ${client.prenoms} "+
                "Rappel : il vous reste $resteCreditAPayer FCFA a regler sur votre credit. "
                "et $resteAccountAPayer FCFA pour votre account. " +
                "Merci de votre confiance."
            }else if (resteCreditAPayer > 0 && resteAccountAPayer == 0 ){
                "$expediteur\n" +
                "Bonjour ${client.nom} ${client.prenoms} " +
                "Rappel : il vous reste $resteCreditAPayer FCFA a regler sur votre credit. " +
                "Merci de votre confiance."

            }else if (resteCreditAPayer == 0 && resteAccountAPayer > 0 ){
                "$expediteur\n" +
                "Bonjour ${client.nom} ${client.prenoms} " +
                "Rappel : il vous reste $resteAccountAPayer FCFA a régler sur votre account. " +
                "Merci de votre confiance."
            }else {
                ""
            }

            // On n'envoie le rappel que si le client doit encore de l'argent
            if (resteCreditAPayer > 0 && !client.telephone.isNullOrBlank() || resteAccountAPayer > 0 && !client.telephone.isNullOrBlank() ) {
                val numero = formaterNumeroTelephone(client.telephone)
                try {
                    val parts = smsManager.divideMessage(message)
                    if (parts.size > 1) {
                        smsManager.sendMultipartTextMessage(numero, null, parts, null, null)
                    } else {
                        smsManager.sendTextMessage(numero, null, message, null, null)
                    }
                    compteurEnvoyes++

                    // Mettre à jour la notification sans bloquer l'UI
                    setForeground(createForegroundInfo("Rappels envoyés : $compteurEnvoyes"))

                    // Pause obligatoire de 2.5 secondes pour éviter le rejet opérateur (anti-spam)
                    delay(2500L.milliseconds)
                } catch (e: Exception) {
                    // En cas d'échec sur un numéro, on continue avec les autres clients
                    MesOutils.getSmsnoSentModel(context, client, message,"rappel")
                }
            }
        }

        afficherNotificationFinale(compteurEnvoyes)
        return Result.success()
    }

    private fun getActiveSmsManager(): SmsManager{
        //1 definir l'id par de defaut defini par le systeme
        val  defaultSubId = SmsManager.getDefaultSmsSubscriptionId()
        if (defaultSubId != SubscriptionManager.INVALID_SUBSCRIPTION_ID){
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(SmsManager::class.java).createForSubscriptionId(defaultSubId)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getSmsManagerForSubscriptionId(defaultSubId)
            }
        }
        // 2 sinon chercher manuellement la seule carte sim active indispensable sur android 11 double sim
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED){
            val subscriptionManager = context.getSystemService(SubscriptionManager::class.java)
            val activeSubs = subscriptionManager.activeSubscriptionInfoList
            if (!activeSubs.isNullOrEmpty()){
                val activeSubId = activeSubs[0].subscriptionId
                return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    context.getSystemService(SmsManager::class.java).createForSubscriptionId(activeSubId)
                } else {
                    @Suppress("DEPRECATION")
                    SmsManager.getSmsManagerForSubscriptionId(activeSubId)
                }
            }
        }

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(SmsManager::class.java)
        } else {
            @Suppress("DEPRECATION")
            SmsManager.getDefault()
        }
    }

    private fun createForegroundInfo(progressText: String): ForegroundInfo {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Envoi des rappels SMS",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setContentTitle("Rappels de paiement")
            .setContentText(progressText)
            .setSmallIcon(R.mipmap.ic_launcher1_round) // Remplacez par votre icône
            .setOngoing(true)
            .build()

        return ForegroundInfo(notificationId, notification)
    }

    private fun afficherNotificationFinale(total: Int) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val notification = NotificationCompat.Builder(context, channelId)
            .setContentTitle("Rappels terminés")
            .setContentText("$total SMS de rappel envoyés avec succès.")
            .setSmallIcon(R.mipmap.ic_launcher1_round)
            .setAutoCancel(true)
            .build()
        manager.notify(notificationId + 1, notification)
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