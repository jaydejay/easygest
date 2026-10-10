package com.jay.easygest.controleur;

import android.content.Context;

import androidx.lifecycle.MutableLiveData;

import com.jay.easygest.model.SmsnoSentModel;
import com.jay.easygest.outils.AccessLocalSmsSender;

import java.util.ArrayList;

public class SmsSendercontrolleur {


    private static SmsSendercontrolleur smsSendercotrolleurInstance = null;
    private static AccessLocalSmsSender accessLocalSmsSender;
    private final  MutableLiveData<ArrayList<SmsnoSentModel>> mSmsnoSentModels = new MutableLiveData<>();
    public SmsSendercontrolleur() {
        super();
    }

    public static SmsSendercontrolleur getSmsSendercotrolleurInstance(Context context){
        if (SmsSendercontrolleur.smsSendercotrolleurInstance == null){
            SmsSendercontrolleur.smsSendercotrolleurInstance = new SmsSendercontrolleur();
             accessLocalSmsSender = new AccessLocalSmsSender(context);
        }
        return smsSendercotrolleurInstance;
    }


    public boolean insert(SmsnoSentModel sms){
       return  accessLocalSmsSender.insert(sms);
    }
    public boolean delete(SmsnoSentModel sms){return accessLocalSmsSender.delete(sms);}
    public boolean deleteAll(){return accessLocalSmsSender.deleteAll();}
    public ArrayList<SmsnoSentModel> getSmsnoSentList(){
        mSmsnoSentModels.postValue(accessLocalSmsSender.listSmsnoSent());
        return accessLocalSmsSender.listSmsnoSent();
    }


    public MutableLiveData<ArrayList<SmsnoSentModel>> getmSmsnoSentModels() {
        return mSmsnoSentModels;
    }
}
