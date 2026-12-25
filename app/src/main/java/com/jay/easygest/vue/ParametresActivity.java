package com.jay.easygest.vue;

import static com.jay.easygest.outils.VariablesStatique.MESSAGE_DE_SECURITE;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.jay.easygest.controleur.Usercontrolleur;
import com.jay.easygest.databinding.ActivityParametresBinding;
import com.jay.easygest.model.UserModel;
import com.jay.easygest.outils.MesOutils;
import com.jay.easygest.outils.PasswordHascher;

import java.util.Objects;

public class  ParametresActivity extends AppCompatActivity {


    private ActivityParametresBinding binding;
   private Usercontrolleur usercontrolleur;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityParametresBinding.inflate(getLayoutInflater());
        usercontrolleur = Usercontrolleur.getUsercontrolleurInstance(this);
        setContentView(binding.getRoot());
        debloqueapp();

    }

    /**
     * Permet de débloquer l'application apres un gele
     */
    public void debloqueapp(){

        binding.btnApikey.setOnClickListener(v -> {
            binding.btnApikey.setEnabled(false);
            try {
                UserModel user = usercontrolleur.recupProprietaire();
                String proprietaire = Objects.requireNonNull(binding.editAppowner.getText()).toString().trim();
                String cleproduit = Objects.requireNonNull(binding.editAppKey.getText()).toString().trim();
                String mdp = Objects.requireNonNull(binding.editAppmdpasse.getText()).toString().trim();


                if (!proprietaire.isEmpty() && !cleproduit.isEmpty()){
                    if (usercontrolleur.authApp(proprietaire,cleproduit)){
                        PasswordHascher passwordHascher = new PasswordHascher();
                        if (passwordHascher.verifyHashingPass(mdp,user.getPassword())){
                            MesOutils.saveDriveFileSyncedState(this,false);
                            afficherAlerte();
                        }else {
                            Toast.makeText(ParametresActivity.this, "echec de la verification", Toast.LENGTH_SHORT).show();
                            binding.btnApikey.setEnabled(true);
                        }

                    }else {
                        Toast.makeText(ParametresActivity.this, "produit non conforme", Toast.LENGTH_SHORT).show();
                        binding.btnApikey.setEnabled(true);
                    }
                }else {
                    Toast.makeText(ParametresActivity.this, "champs obligatoire", Toast.LENGTH_SHORT).show();
                    binding.btnApikey.setEnabled(true);
                }
            }catch (NullPointerException e){
                Toast.makeText(ParametresActivity.this, "champs de la cle null", Toast.LENGTH_SHORT).show();
                binding.btnApikey.setEnabled(true);
            }

        });
    }

    private void afficherAlerte() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("App débloqué");
        builder.setMessage("votre application vient d'être débloqué." );

        builder.setPositiveButton("ok", (dialog, which) -> afficherConseil());

        builder.create().show();
    }

    private void afficherConseil() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("compte reactivé");
        builder.setMessage(MESSAGE_DE_SECURITE);
        builder.setPositiveButton("ok", (dialog, which) -> {
            Intent intent = new Intent(ParametresActivity.this,MainActivity.class);
            startActivity(intent);
        });

        builder.create().show();
    }


}