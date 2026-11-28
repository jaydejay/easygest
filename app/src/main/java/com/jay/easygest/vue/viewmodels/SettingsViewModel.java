package com.jay.easygest.vue.viewmodels;


import androidx.annotation.Nullable;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.jay.easygest.model.SmsnoSentModel;

public class SettingsViewModel extends ViewModel {

    private final MutableLiveData<Integer>  requestCodeResentSms;
    private final MutableLiveData<String> owner ;
    private final MutableLiveData<String> base_code ;
    private final MutableLiveData<String> telephone ;
    private final MutableLiveData<String> email ;
    private final MutableLiveData<String> setting_password ;
    private final MutableLiveData<SmsnoSentModel> sms ;
    private final MutableLiveData<Boolean> _isMessageInserted = new MutableLiveData<>(false);
//   private final Boolean isMessageInserted;

    public SettingsViewModel() {

        owner = new MutableLiveData<>();
        base_code = new MutableLiveData<>();
        telephone = new MutableLiveData<>();
        email = new MutableLiveData<>();
        setting_password = new MutableLiveData<>();
        sms = new MutableLiveData<>();
//        _isMessageInserted = new MutableLiveData<>(false);
        requestCodeResentSms = new MutableLiveData<>(0);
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

    public MutableLiveData<Boolean> getIsMessageInserted() {return _isMessageInserted;}

    public void updateIsMessageInserted(boolean success) {
        _isMessageInserted.setValue(success);
    }


    public MutableLiveData<Integer> getRequestCodeResentSms() {
        return requestCodeResentSms;
    }
    public void updateRequestCodeResentSms(int code) {
        requestCodeResentSms.setValue(code);
    }

    public MutableLiveData<SmsnoSentModel> getSms() {
        return sms;
    }
}
