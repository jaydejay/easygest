package com.jay.easygest.vue.ui.account;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.jay.easygest.controleur.Usercontrolleur;
import com.jay.easygest.databinding.FragmentListeAccountsClientBinding;
import com.jay.easygest.model.AccountModel;
import com.jay.easygest.model.AppKessModel;
import com.jay.easygest.outils.CheckProductKey;
import com.jay.easygest.outils.MesOutils;
import com.jay.easygest.outils.SessionManagement;
import com.jay.easygest.vue.MainActivity;
import com.jay.easygest.vue.ui.clients.ClientViewModel;

import java.util.ArrayList;


/**
 * A simple {@link Fragment} subclass.
 * create an instance of this fragment.
 */
public class ListeAccountsClientFragment extends Fragment implements CheckProductKey {


    private SessionManagement sessionManagement;
    private ClientViewModel clientViewModel;
    private  ListeClientAccountAdapter adapter;
    private ArrayList<AccountModel> listeaccounts;
    private FragmentListeAccountsClientBinding binding;

    public ListeAccountsClientFragment() {
        // Required empty public constructor
    }



    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        sessionManagement = new SessionManagement(requireContext());
        binding = FragmentListeAccountsClientBinding.inflate(inflater,container,false);

        this.clientViewModel = new ViewModelProvider(this).get(ClientViewModel.class);
        AccountViewModel accountViewModel = new ViewModelProvider(this).get(AccountViewModel.class);
        this.listeaccounts = accountViewModel.getAccounts().getValue();
        NavController navController = NavHostFragment.findNavController(this) ;
        checkProductKey(navController);
        creerListe();
        return binding.getRoot();
    }

    @Override
    public void checkProductKey(@Nullable NavController navController) {
        Usercontrolleur usercontrolleur = Usercontrolleur.getUsercontrolleurInstance(getContext()) ;
        AppKessModel appKessModel = usercontrolleur.getAppCredentials();
        MesOutils.checkProductKey(navController,appKessModel);
    }
    public void creerListe() {

        clientViewModel.getClient().observe(getViewLifecycleOwner(),clientModel -> {

            adapter = new ListeClientAccountAdapter(getContext(), listeaccounts);
            adapter.notifyDataSetChanged();
            binding.accountlistv.setAdapter(adapter);

        });

    }

    public void onStart() {
        super.onStart();
        if (!sessionManagement.getSession()){
            Intent intent = new Intent(getActivity(), MainActivity.class);
            startActivity(intent);

        }

    }


    @Override
    public void onResume() {
        super.onResume();
        if (!sessionManagement.getSession()){
            Intent intent = new Intent(getActivity(), MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        }
    }
}