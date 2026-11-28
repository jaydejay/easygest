package com.jay.easygest.vue;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.jay.easygest.controleur.Usercontrolleur;
import com.jay.easygest.databinding.ActivityInitMdpBinding;
import com.jay.easygest.model.AppKessModel;
import com.jay.easygest.model.UserModel;
import com.jay.easygest.outils.AccessLocalAppKes;
import com.jay.easygest.outils.MesOutils;

import java.util.Objects;

public class InitMdpActivity extends AppCompatActivity {
    private ActivityInitMdpBinding binding;
    private Usercontrolleur usercontrolleur;
    private AccessLocalAppKes accessLocalAppKes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        accessLocalAppKes = new AccessLocalAppKes(this);
        usercontrolleur = Usercontrolleur.getUsercontrolleurInstance(this);
        binding = ActivityInitMdpBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        initMdp();
    }

    private void initMdp(){

        binding.btnInitMdp.setOnClickListener(view -> {
            try {
                binding.btnInitMdp.setEnabled(false);
                String username = Objects.requireNonNull(binding.editTextInitMdpUsername.getText()).toString().trim();
                String owner = Objects.requireNonNull(binding.editTextInitMdpOwner.getText()).toString().trim();
                String appid = Objects.requireNonNull(binding.editTextInitMdpAppnumber.getText()).toString().trim();
                UserModel utilisateur = usercontrolleur.recupProprietaire();
                AppKessModel appli_data = accessLocalAppKes.getAppkes();

                if (username.isEmpty() || owner.isEmpty() || appid.isEmpty()){
                    Toast.makeText(InitMdpActivity.this, "champs obligatoires", Toast.LENGTH_SHORT).show();
                    binding.btnInitMdp.setEnabled(true);
                }else {

                    if (utilisateur.getUsername().equals(username) && appli_data.getOwner().equals(owner) && String.valueOf(appli_data.getAppnumber()).equals(appid))
                    {
                        afficherMdpAlertebefor(utilisateur);
                    }else {
                        Toast.makeText(InitMdpActivity.this, "informations incorecttes", Toast.LENGTH_SHORT).show();
                        binding.btnInitMdp.setEnabled(true);
                    }
                }
            }catch (NullPointerException e){
                Toast.makeText(this, "erreur structurelle", Toast.LENGTH_SHORT).show();
            }

        });
    }


    private void afficherMdpAlertebefor(UserModel utilisateur) {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("reinitialisation du mot de passe ");
        builder.setMessage("en cliquant sur OK "+"\n"
                + "votre mot de passe sera reinitialisé");

        builder.setPositiveButton("OK", (dialog, which) -> {
            usercontrolleur.initMpdp(utilisateur);
            MesOutils.saveDriveFileSyncedState(this,false);
            afficherMdpAlerte();
        });

        builder.setNegativeButton("annuller",(dialog, which) -> binding.btnInitMdp.setEnabled(true));
        builder.create().show();
    }

    private void afficherMdpAlerte() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("mot de passe reinitialisé");
        builder.setMessage("votre mot de passe a été reinitialisé, il est fortement recommender de le noter." +
                "vous pouvez le changer en accédant à modifier mot de passe dans le menu." +
                "ceci est une alerte elle disparaitra lorsque vous aurez cliquer sur ok." +
                "mot de passe : "+usercontrolleur.getProprietaireMdpInit());

        builder.setPositiveButton("ok", (dialog, which) -> {
            MesOutils.saveDriveFileSyncedState(this,false);
            Intent intent = new Intent(InitMdpActivity.this,MainActivity.class);
            startActivity(intent);
            finish();
        });

        builder.create().show();
    }


}