package com.jay.easygest.vue.viewmodels;


import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.jay.easygest.model.SmsnoSentModel;

public class SettingsViewModel extends ViewModel {

    private final MutableLiveData<String> owner ;
    private final MutableLiveData<String> base_code ;
    private final MutableLiveData<String> telephone ;
    private final MutableLiveData<String> email ;
    private final MutableLiveData<String> cle ;

    private final MutableLiveData<String> setting_password ;

    private final MutableLiveData<String> creditOrccount ;
    private final MutableLiveData<SmsnoSentModel> sms ;

    public SettingsViewModel() {

        owner = new MutableLiveData<>();
        base_code = new MutableLiveData<>();
        telephone = new MutableLiveData<>();
        email = new MutableLiveData<>();
        cle = new MutableLiveData<>();
        creditOrccount = new MutableLiveData<>();
        setting_password = new MutableLiveData<>();
        sms = new MutableLiveData<>();
    }


    public MutableLiveData<String> getOwner() {
        return owner;
    }

    public MutableLiveData<String> getBase_code() {
        return base_code;
    }

    public MutableLiveData<String> getTelephone() {
        return telephone;
    }

    public MutableLiveData<String> getEmail() {
        return email;
    }
    public MutableLiveData<String> getSetting_password() {
        return setting_password;
    }

    public MutableLiveData<SmsnoSentModel> getSms() {return sms;}

    public MutableLiveData<String> getCreditOrccount() {return creditOrccount;}
}
