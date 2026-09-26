package com.jay.easygest.vue.ui.upgrade;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.jay.easygest.R;
import com.jay.easygest.controleur.Usercontrolleur;
import com.jay.easygest.databinding.FragmentUpgradeBinding;
import com.jay.easygest.model.AppKessModel;
import com.jay.easygest.outils.AccessLocalAppKes;
import com.jay.easygest.outils.MesOutils;

import java.util.Objects;

public class UpgradeFragment extends Fragment {

    private FragmentUpgradeBinding binding;
    private String[] appcredentials;
    private AppKessModel appKessModel;
    private AccessLocalAppKes accessLocalAppKes;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentUpgradeBinding.inflate(inflater, container, false);
         accessLocalAppKes = new AccessLocalAppKes(getContext());
         appKessModel = accessLocalAppKes.getAppkes();
        upgradeAppli();
        return  binding.getRoot();
    }

    private void upgradeAppli(){
        binding.btnValidateKey.setOnClickListener(v -> {
            binding.btnValidateKey.setEnabled(false);
            try {
                String cleproduit = Objects.requireNonNull(binding.editKey.getText()).toString().trim();
                String appnumber = String.valueOf(appKessModel.getAppnumber());
                if (cleproduit.isEmpty()){
                    Toast.makeText(getContext(), "champ obligatoire", Toast.LENGTH_SHORT).show();
                    binding.btnValidateKey.setEnabled(true);
                }else {
                    if (MesOutils.isKeyvalide(cleproduit,appnumber)){
                        AppKessModel _appKessModel = new AppKessModel(
                                appKessModel.getAppnumber(),
                                cleproduit,
                                appKessModel.getOwner(),
                                appKessModel.getBasecode(),
                                appKessModel.getTelephone(),
                                appKessModel.getAdresseelectro()
                        );
                        getUpgrade(_appKessModel);
                    }else {
                        binding.btnValidateKey.setEnabled(true);
                        Toast.makeText(getContext(), " produit non conforme", Toast.LENGTH_SHORT).show();
                    }

                }
            }catch (NullPointerException e){
                binding.btnValidateKey.setEnabled(true);
                Toast.makeText(getContext(), "champs de la cle null", Toast.LENGTH_SHORT).show();
            }
            catch (Exception e) {
                binding.btnValidateKey.setEnabled(true);
                Toast.makeText(getContext(), "un probleme innatendu s'est produit", Toast.LENGTH_SHORT).show();
            }

        });
    }


    private void getUpgrade(AppKessModel _appKessModel) {
            boolean success =  accessLocalAppKes.updateAppkesKey(_appKessModel);
            if (success){
                binding.editKey.setText("");
                binding.btnValidateKey.setEnabled(true);
                Toast.makeText(getContext(), "félicitation licence activée", Toast.LENGTH_LONG).show();
                NavController navController = NavHostFragment.findNavController(this) ;
                navController.navigate(R.id.nav_articles);
            }else {
                Toast.makeText(getContext(), "un probleme est survenue", Toast.LENGTH_SHORT).show();
                binding.btnValidateKey.setEnabled(true);
            }

    }


}