package com.jay.easygest.vue.ui.account;

import static android.view.View.GONE;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.jay.easygest.controleur.Accountcontroller;
import com.jay.easygest.controleur.Usercontrolleur;
import com.jay.easygest.databinding.FragmentListeaccountBinding;
import com.jay.easygest.model.AccountModel;
import com.jay.easygest.model.AppKessModel;
import com.jay.easygest.outils.CheckProductKey;
import com.jay.easygest.outils.MesOutils;

import java.util.ArrayList;

/**
 * A simple {@link Fragment} subclass.
 * create an instance of this fragment.
 */
public class ListeaccountFragment extends Fragment implements CheckProductKey {

    private FragmentListeaccountBinding binding;
    private AccountViewModel accountViewModel;
    private ArrayList<AccountModel> accounts;


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        accountViewModel = new ViewModelProvider(this).get(AccountViewModel.class);
        Accountcontroller accountcontroller = Accountcontroller.getAccountcontrolleurInstance(getContext());
        accountcontroller.listeaccounts();
        accounts = accountViewModel.getAccounts().getValue();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentListeaccountBinding.inflate(inflater, container, false);
        NavController navController = NavHostFragment.findNavController(this) ;
        checkProductKey(navController);
        creerListe();
        desactiveSearch();
        // Inflate the layout for this fragment
        return binding.getRoot();
    }

    @Override
    public void checkProductKey(@Nullable NavController navController) {
        Usercontrolleur usercontrolleur = Usercontrolleur.getUsercontrolleurInstance(getContext()) ;
        AppKessModel appKessModel = usercontrolleur.getAppCredentials();
        MesOutils.checkProductKey(navController,appKessModel);
    }
    public void creerListe() {
        try {
            accounts = accountViewModel.getAccounts().getValue();
            ListeaccountAdapter adapter = new ListeaccountAdapter(getContext(), accounts);
            adapter.notifyDataSetChanged();
            binding.lstviewaccounts.setAdapter(adapter);
        }catch (Exception e){
            //
        }
    }

    private void desactiveSearch() {
        accountViewModel.getAccounts().observe(getViewLifecycleOwner(), accountModels -> {
            if (accountModels.isEmpty()){
                binding.searchAccount.setVisibility(GONE);
            }
        });

    }
}