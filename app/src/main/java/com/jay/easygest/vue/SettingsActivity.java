package com.jay.easygest.vue;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.jay.easygest.R;
import com.jay.easygest.databinding.ActivitySettingsBinding;
import com.jay.easygest.model.AppKessModel;
import com.jay.easygest.outils.AccessLocalAppKes;
import com.jay.easygest.outils.MesOutils;
import com.jay.easygest.outils.PasswordHascher;
import com.jay.easygest.outils.PreferedServiceHelper;
import com.jay.easygest.outils.SessionManagement;
import com.jay.easygest.outils.VariablesStatique;
import com.jay.easygest.vue.viewmodels.SettingsViewModel;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

public class SettingsActivity extends AppCompatActivity {

    private SessionManagement sessionManagement;
    private SharedPreferences.Editor editor;
    private ActivitySettingsBinding binding;
    private AccessLocalAppKes accessLocalAppKes;
    private AppKessModel appkess;
    private SettingsViewModel settingsViewModel;

    private PasswordHascher passwordHascher;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManagement = new SessionManagement(this);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        accessLocalAppKes = new AccessLocalAppKes(this);
        appkess = accessLocalAppKes.getAppkes();
        passwordHascher = new PasswordHascher();
        SharedPreferences sharedPreferences = this.getSharedPreferences(VariablesStatique.SETTING_SHARED_PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();

        settingsViewModel = new ViewModelProvider(this).get(SettingsViewModel.class);
        settingsViewModel.getOwner().setValue(appkess.getOwner());
        settingsViewModel.getBase_code().setValue(appkess.getBasecode());
        settingsViewModel.getTelephone().setValue(appkess.getTelephone());
        settingsViewModel.getEmail().setValue(appkess.getAdresseelectro());
        settingsViewModel.getSetting_password().setValue(Objects.requireNonNull(Objects.requireNonNull(getIntent().getExtras()).getString("mdp")).toString());

        setContentView(binding.getRoot());
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

    }

    @Override
    protected void onStart() {
        super.onStart();

        initField();
        afficherOwnerForm();
        afficherBasecodeForm();
        afficherTelephoneForm();
        afficherMailForm();
        afficherPasswordForm();
        updateSettingOwner();
        updateSettingbasecode();
        updateSettingTelephone();
        updateSettingMail();
        updateSettingPassword();


    }

    public void initField(){
        try {

           String level = MesOutils.getLicenceLevel(appkess.getApppkey()).toString();
            PreferedServiceHelper preferedServiceHelper = new PreferedServiceHelper(this);
           String drive_id = preferedServiceHelper.getDriveSession();
            String appnumber_text = "application id : "+ appkess.getAppnumber() +"\n" + "licence :" ;
            String appkey_text = "cle du produit : "+ appkess.getApppkey();
            binding.textSettingDriveId.setText(drive_id);
            binding.textSettingAppnumber.setText(appnumber_text);
            binding.textSettingLicencelevel.setText(level);
            binding.textSettingAppkey.setText(appkey_text);

            settingsViewModel.getOwner().observe(this,owner->{
                String proprietaire = "Propriétaire "+"\n"+owner;
                binding.txtsettingOwner.setText(proprietaire);

            });

            settingsViewModel.getBase_code().observe(this,baseCode->{
                String base_code = "Base Code Client"+"\n"+ baseCode;
                binding.txtsettingBaseCode.setText(base_code);

            });

            settingsViewModel.getTelephone().observe(this,_telephone->{
                String telephone = "Telephone"+"\n"+_telephone;
                binding.txtsettingTelephone.setText(telephone);

            });

            settingsViewModel.getEmail().observe(this,email->{
                String e_mail = "Emal"+"\n"+email;
                binding.txtsettingMail.setText(e_mail);

            });

            settingsViewModel.getSetting_password().observe(this,password->{
                String pass_word = "MDP setting"+"\n"+password;
                binding.txtsettingPassword.setText(pass_word);

            });
        }catch (Exception e){
            //do nothings
        }

    }

    public void afficherOwnerForm(){
        AtomicBoolean hiden = new AtomicBoolean(false);

        binding.txtsettingToggleOwnerEdit.setOnClickListener(view ->{
           if (hiden.get()){
               binding.txtsettingToggleOwnerEdit.setText(R.string.modifier);
               binding.llsettingOwnerEdit.setVisibility(View.GONE);
               hiden.set(false);
           }else {
               binding.txtsettingToggleOwnerEdit.setText(R.string.annuller);
               binding.llsettingOwnerEdit.setVisibility(View.VISIBLE);
               hiden.set(true);
           }


        } );
    }

    public void updateSettingOwner(){

        binding.settingButtonOwner.setOnClickListener(view -> {
            String setting_owner = Objects.requireNonNull(binding.editsettingOwner.getText()).toString().trim();
            if (setting_owner.isEmpty()){
                binding.lleditsettingOwner.setError("obligatoire");

            }else if (setting_owner.length() < 5 ) {
                binding.lleditsettingOwner.setError("5 minimum");

            }else if (setting_owner.length() > 50 ) {
                binding.lleditsettingOwner.setError("50 maximum");

            }else {

                AppKessModel _appkes = new AppKessModel(appkess.getAppnumber(),appkess.getApppkey(),setting_owner.toUpperCase(),appkess.getBasecode(),appkess.getTelephone(),appkess.getAdresseelectro());
                boolean success = accessLocalAppKes.updateAppkes(_appkes);
                if (success){
                    MesOutils.saveDriveFileSyncedState(this,false);
                    settingsViewModel.getOwner().postValue(setting_owner);
                    binding.llsettingOwnerEdit.setVisibility(View.GONE);
                    binding.txtsettingToggleOwnerEdit.setText(R.string.modifier);

                }else {
                    binding.lleditsettingOwner.setError("enregistrement avorté");
                }
            }
        });
    }




    public void afficherBasecodeForm(){
        AtomicBoolean hiden = new AtomicBoolean(false);
        binding.txtsettingToggleBaseCodeEdit.setOnClickListener(view -> {
            if (hiden.get()){
                binding.txtsettingToggleBaseCodeEdit.setText(R.string.modifier);
                binding.llsettingBaseCodeEdit.setVisibility(View.GONE);
                hiden.set(false);
            }else {
                binding.txtsettingToggleBaseCodeEdit.setText(R.string.annuller);
                binding.llsettingBaseCodeEdit.setVisibility(View.VISIBLE);
                hiden.set(true);
            }

        });
    }

    public void updateSettingbasecode(){

        binding.settinButtonBaseCode.setOnClickListener(view -> {
            String setting_base_code = Objects.requireNonNull(binding.editsettingBaseCode.getText()).toString().trim();
            if (setting_base_code.isEmpty()){
                binding.lleditsettingBaseCode.setError("obligatoire");

            } else if (setting_base_code.length() != 4 ) {
                binding.lleditsettingBaseCode.setError("4 lettres attendus ");

            } else {
                AppKessModel _appkes = new AppKessModel(appkess.getAppnumber(),appkess.getApppkey(),appkess.getOwner(),setting_base_code,appkess.getTelephone(),appkess.getAdresseelectro());
                boolean success = accessLocalAppKes.updateAppkes(_appkes);
                if (success){
                    MesOutils.saveDriveFileSyncedState(this,false);
                    binding.llsettingBaseCodeEdit.setVisibility(View.GONE);
                    settingsViewModel.getBase_code().postValue(setting_base_code);
                    binding.txtsettingToggleBaseCodeEdit.setText(R.string.modifier);

                }else {
                    binding.lleditsettingBaseCode.setError("enregistrement avorté");

                }
            }
        });
    }

    public void afficherTelephoneForm(){
        AtomicBoolean hiden = new AtomicBoolean(false);
        binding.txtsettingToggleTelephoneEdit.setOnClickListener(view -> {

            if (hiden.get()){
                binding.txtsettingToggleTelephoneEdit.setText(R.string.modifier);
                binding.llsettingTelephoneEdit.setVisibility(View.GONE);
                hiden.set(false);
            }else {
                binding.txtsettingToggleTelephoneEdit.setText(R.string.annuller);
                binding.llsettingTelephoneEdit.setVisibility(View.VISIBLE);
                hiden.set(true);
            }

        });
    }

    public void updateSettingTelephone(){

        binding.settingButtonTelephone.setOnClickListener(view -> {
            String setting_telephone = Objects.requireNonNull(binding.editsettingTelephone.getText()).toString().trim();
            if (setting_telephone.isEmpty()){
                binding.lleditsettingTelephone.setError("obligatoire");

            } else if (setting_telephone.length() != 10) {
                binding.lleditsettingTelephone.setError("10 caractères");

            } else {
                AppKessModel _appkes = new AppKessModel(appkess.getAppnumber(),appkess.getApppkey(),appkess.getOwner(),appkess.getBasecode(),setting_telephone,appkess.getAdresseelectro());
                boolean success = accessLocalAppKes.updateAppkes(_appkes);
                if (success){
                    MesOutils.saveDriveFileSyncedState(this,false);
                    settingsViewModel.getTelephone().postValue(setting_telephone);
                    binding.llsettingTelephoneEdit.setVisibility(View.GONE);
                    binding.txtsettingToggleTelephoneEdit.setText(R.string.modifier);
                }else {
                    binding.lleditsettingTelephone.setError("enregistrement avorté");
                }
            }
        });
    }

    public void afficherMailForm(){
        AtomicBoolean hiden = new AtomicBoolean(false);
        binding.txtsettingToggleMailEdit.setOnClickListener(view ->{
            if (hiden.get()){
                binding.txtsettingToggleMailEdit.setText(R.string.modifier);
                binding.llsettingMailEdit.setVisibility(View.GONE);
                hiden.set(false);
            }else {
                binding.txtsettingToggleMailEdit.setText(R.string.annuller);
                binding.llsettingMailEdit.setVisibility(View.VISIBLE);
                hiden.set(true);
            }

        });
    }

    public void updateSettingMail(){

        binding.settingButtonMail.setOnClickListener(view -> {
            String setting_mail = Objects.requireNonNull(binding.editsettingMail.getText()).toString().trim();
            if (setting_mail.isEmpty()){
                binding.lleditsettingMail.setError("obligatoire");
            } else {
                AppKessModel _appkes = new AppKessModel(appkess.getAppnumber(),appkess.getApppkey(),appkess.getOwner(),appkess.getBasecode(),appkess.getTelephone(),setting_mail);
                boolean success = accessLocalAppKes.updateAppkes(_appkes);
                if (success){
                    MesOutils.saveDriveFileSyncedState(this,false);
                    settingsViewModel.getEmail().postValue(setting_mail);
                    binding.llsettingMailEdit.setVisibility(View.GONE);
                    binding.txtsettingToggleMailEdit.setText(R.string.modifier);

                }else {
                    binding.lleditsettingMail.setError("enregistrement avorté");
                }
            }
        });
    }

    public void afficherPasswordForm(){
        AtomicBoolean hiden = new AtomicBoolean(false);
        binding.txtsettingTogglePasswordEdit.setOnClickListener(view ->{
            if (hiden.get()){
                binding.txtsettingTogglePasswordEdit.setText(R.string.modifier);
                binding.llsettingPasswordEdit.setVisibility(View.GONE);
                hiden.set(false);
            }else {
                binding.txtsettingTogglePasswordEdit.setText(R.string.annuller);
                binding.llsettingPasswordEdit.setVisibility(View.VISIBLE);
                hiden.set(true);
            }

        });
    }

    public void updateSettingPassword(){

        binding.settingButtonPassword.setOnClickListener(view -> {
            String setting_password = Objects.requireNonNull(binding.editsettingPassword.getText()).toString().trim();
            if (setting_password.isEmpty()){
                binding.lleditsettingPassword.setError("obligatoire");
            } else {
              String _setting_password = passwordHascher.getHashingPass(setting_password,VariablesStatique.MY_SALT);
                editor.putString(VariablesStatique.SETTING_SHARED_PREF_VARIABLE,_setting_password).commit();
                settingsViewModel.getSetting_password().postValue(setting_password);
                binding.llsettingPasswordEdit.setVisibility(View.GONE);
                binding.txtsettingTogglePasswordEdit.setText(R.string.modifier);
                MesOutils.saveDriveFileSyncedState(this,false);
            }
        });
    }


    @Override
    protected void onResume() {
        super.onResume();
        if (!sessionManagement.getSession()){
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);

        }
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        sessionManagement.removeSession();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

}