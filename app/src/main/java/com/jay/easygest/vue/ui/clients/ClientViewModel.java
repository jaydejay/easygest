package com.jay.easygest.vue.ui.clients;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.jay.easygest.controleur.Clientcontrolleur;
import com.jay.easygest.controleur.SmsSendercontrolleur;
import com.jay.easygest.model.ClientModel;
import com.jay.easygest.model.SmsnoSentModel;
import com.jay.easygest.outils.CoroutineUtilsKt;

import java.util.ArrayList;

public class ClientViewModel extends ViewModel {
    private final MutableLiveData<ClientModel> mclient ;
    private final MutableLiveData<ArrayList<ClientModel>> mlisteClients ;

    private MutableLiveData<ArrayList<SmsnoSentModel>> smsnoSentModels = new MutableLiveData<>();
    private final MutableLiveData<SmsnoSentModel> smsnoSentModel = new MutableLiveData<>();


    public ClientViewModel() {
        Clientcontrolleur clientcontrolleur = Clientcontrolleur.getClientcontrolleurInstance(null);
        mclient = clientcontrolleur.getMclient();
        mlisteClients = clientcontrolleur.getMlisteClients();
    }

    public MutableLiveData<ClientModel> getClient(){return mclient;}

    public MutableLiveData<ArrayList<ClientModel>> getListeClients(){
        return mlisteClients;
    }

    public MutableLiveData<ArrayList<SmsnoSentModel>> getSmsnoSentModels() {
        SmsSendercontrolleur smsSendercontrolleur = SmsSendercontrolleur.getSmsSendercotrolleurInstance(null);
        smsnoSentModels.setValue(smsSendercontrolleur.getSmsnoSentList());
        return smsnoSentModels;
    }

    public MutableLiveData<SmsnoSentModel> getSmsnoSentModel() {
        return smsnoSentModel;
    }

//    public MutableLiveData<String> getMessage() {
//        return message;
//    }
//    public void loadDataAsync() {
//        // Utilisation de la fonction Kotlin utilitaire
//        CoroutineUtilsKt.launchInViewModelScope(this, scope -> {
//            // Simulation d'un traitement long
////            Thread.sleep(2000); // 2 secondes
//            message.postValue("Données chargées depuis coroutine (Java ViewModel)");
//            return null; // Obligatoire car Java ne gère pas Unit
//        });
//    }


}
