package com.jay.easygest.vue;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteConstraintException;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.jay.easygest.BuildConfig;
import com.jay.easygest.controleur.Usercontrolleur;
import com.jay.easygest.databinding.ActivityCreercompteBinding;
import com.jay.easygest.outils.AuthInterface;
import com.jay.easygest.outils.MesOutils;
import com.jay.easygest.outils.PasswordHascher;
import com.jay.easygest.outils.SessionManagement;
import com.jay.easygest.outils.VariablesStatique;

import java.util.Objects;


public class CreercompteActivity extends AppCompatActivity implements AuthInterface {

    private SharedPreferences.Editor editor;
   private ActivityCreercompteBinding binding;
   private Usercontrolleur usercontrolleur;
   private PasswordHascher passwordHascher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences sharedPreferences = this.getSharedPreferences(VariablesStatique.SETTING_SHARED_PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
        binding = ActivityCreercompteBinding.inflate(getLayoutInflater());
        passwordHascher = new PasswordHascher();
        setContentView(binding.getRoot());
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        usercontrolleur = Usercontrolleur.getUsercontrolleurInstance(this);
        isUtilisateurCreated(new SessionManagement(this));
        init();
        creerCompte();
    }

    public void init(){
        afficherMesage();
        desactivatebtncreation();
    }

    public void creerCompte(){
        binding.btncreercompte.setOnClickListener(view -> {
            binding.btncreercompte.setEnabled(false);
            String username = Objects.requireNonNull(binding.txtcreercompteusername.getText()).toString().trim();
            String password = Objects.requireNonNull(binding.txtcreercomptepassword.getText()).toString().trim();
            String repassword = Objects.requireNonNull(binding.txtcreercompterepeat.getText()).toString().trim();

            if (username.isEmpty() || password.isEmpty() || repassword.isEmpty()){
                Toast.makeText(CreercompteActivity.this, "champs sont obligatoires", Toast.LENGTH_SHORT).show();
                binding.btncreercompte.setEnabled(true);
            }
            else{
                if (username.length() >= 6 && password.length() >= 8 ){
                    if (MesOutils.asDigit(password)){
                        if (repassword.equals(password)){
                            try {
                                int nbrutilisateur = usercontrolleur.nbrUtilisateur();
                                if (nbrutilisateur < 1){
                                    String _password = passwordHascher.getHashingPass(password, BuildConfig.MY_SALT);
                                    boolean success = usercontrolleur.creerUser(username, _password);
                                    if (success){
                                        MesOutils.saveDriveFileSyncedState(this,false);
                                        editor.putString(VariablesStatique.SETTING_SHARED_PREF_VARIABLE,_password).commit();
                                        SessionManagement sessionManagement = new SessionManagement(this);
                                        sessionManagement.saveUtilisateurCreated(true);
                                        Intent intent = new Intent(CreercompteActivity.this, MainActivity.class);
                                        startActivity(intent);
                                    }
                                }else {
                                    Toast.makeText(CreercompteActivity.this, "action non autorisée", Toast.LENGTH_SHORT).show();
                                    binding.btncreercompte.setEnabled(true);
                                }

                            }catch (SQLiteConstraintException e){
                                Toast.makeText(CreercompteActivity.this, "formulaire invalide", Toast.LENGTH_SHORT).show();
                                binding.btncreercompte.setEnabled(true);
                            }
                        }else {
                            Toast.makeText(CreercompteActivity.this, "mot de passes différents", Toast.LENGTH_SHORT).show();
                            binding.btncreercompte.setEnabled(true);
                        }

                    }else {
                        Toast.makeText(CreercompteActivity.this, "mot de passe doit contenir au moins un chiffre", Toast.LENGTH_SHORT).show();
                        binding.btncreercompte.setEnabled(true);
                    }

                }else{
                    Toast.makeText(CreercompteActivity.this, "username ou mot de passe trop court", Toast.LENGTH_SHORT).show();
                    binding.btncreercompte.setEnabled(true);
                }
            }

        });
    }

    public void desactivatebtncreation(){
        int nbrutilisateur = usercontrolleur.nbrUtilisateur();
        if(nbrutilisateur >=1){
            binding.btncreercompte.setVisibility(View.GONE);
        }
    }

    public void afficherMesage(){
        try {
            Intent intent = getIntent();
            if (intent.getExtras() != null){
                String msg = Objects.requireNonNull(getIntent().getExtras()).getString("msgactivation");
                if (msg != null && !msg.isEmpty()) {
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                }
            }
        }catch (NullPointerException e){
            Toast.makeText(this, "erreur structurelle", Toast.LENGTH_SHORT).show();
        }



    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    public void iskeyActivated(SessionManagement sessionManagement) {}

    @Override
    public void isAgenceCreated(SessionManagement sessionManagement) {}

    @Override
    public void isUtilisateurCreated(SessionManagement sessionManagement) {
         if (sessionManagement.getUtilisateurCreated()){
             Intent intent = new Intent(CreercompteActivity.this, MainActivity.class);
             startActivity(intent);
             finish();
         }
    }
}