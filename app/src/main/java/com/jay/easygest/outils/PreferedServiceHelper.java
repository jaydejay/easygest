package com.jay.easygest.outils;

import static com.jay.easygest.outils.VariablesStatique.DEV_NOTIFY_STATE;
import static com.jay.easygest.outils.VariablesStatique.DRIVE_FILE_ID;
import static com.jay.easygest.outils.VariablesStatique.SETTING_SHARED_PREF_VARIABLE;
import static com.jay.easygest.outils.VariablesStatique.DRIVE_FILE_STATE;
import static com.jay.easygest.outils.VariablesStatique.DRIVE_SHARED_PREF_NAME;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferedServiceHelper {
private final SharedPreferences sharedPreferences;
    private final SharedPreferences.Editor editor;

    public PreferedServiceHelper(Context context) {

        sharedPreferences = context.getSharedPreferences(DRIVE_SHARED_PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    public void saveDriveSession(String drivedatabaseFileId){
        editor.putString(DRIVE_FILE_ID,drivedatabaseFileId).commit();
    }
    public String getDriveSession(){
        return sharedPreferences.getString(DRIVE_FILE_ID,"");
    }

    public void saveDriveFileSyncedState(boolean state){
        editor.putBoolean(DRIVE_FILE_STATE,state).commit();
    }

    public boolean isDriveFileSynced(){
       return sharedPreferences.getBoolean(DRIVE_FILE_STATE,false);
    }

    public void saveDevNotifyState(boolean state){
        editor.putBoolean(DEV_NOTIFY_STATE,state).commit();
    }
    public boolean isDevNotified(){
       return sharedPreferences.getBoolean(DEV_NOTIFY_STATE,false);
    }

}
