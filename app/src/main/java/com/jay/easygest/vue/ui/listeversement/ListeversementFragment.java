package com.jay.easygest.vue.ui.listeversement;


import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.jay.easygest.controleur.Versementcontrolleur;
import com.jay.easygest.databinding.FragmentListeversementBinding;
import com.jay.easygest.model.VersementsModel;
import com.jay.easygest.outils.MesOutils;
import com.jay.easygest.outils.SessionManagement;
import com.jay.easygest.vue.MainActivity;
import com.jay.easygest.vue.ui.versement.VersementViewModel;

import java.util.ArrayList;
import java.util.Date;


public class ListeversementFragment extends Fragment {

    private SessionManagement sessionManagement;
    private RecycleViewVersementAdapter adapter;
    private FragmentListeversementBinding binding;
    private VersementViewModel versementViewModel;
    ArrayList<VersementsModel> listeVersements;
    Versementcontrolleur versementcontrolleur;


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        sessionManagement = new SessionManagement(requireContext());
        binding = FragmentListeversementBinding.inflate(inflater,container,false);
         versementcontrolleur = Versementcontrolleur.getVersementcontrolleurInstance(getContext());
        versementViewModel = new ViewModelProvider(this).get(VersementViewModel.class);
        listeVersements = versementcontrolleur.listeversements();
        RecyclerView recyclerView = binding.lstviewversement;
        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setHasFixedSize(true);
        View root = binding.getRoot();
        creerListe();
        rechercherversement();
        return root;
    }


public void creerListe() {

    versementViewModel.getMversements().observe(getViewLifecycleOwner(),listeversements ->{
            adapter = new RecycleViewVersementAdapter(getContext(),listeversements);
            binding.lstviewversement.setAdapter(adapter);
        });

}

    public ArrayList<VersementsModel> getFilter(String mtext){
        ArrayList<VersementsModel> filterliste = new ArrayList<>();
            for (VersementsModel versement: listeVersements) {
                if (MesOutils.convertDateToString(new Date(versement.getDateversement())).contains(mtext) || String.valueOf(versement.getSommeverse()).contains(mtext) ){
                    filterliste.add(versement);
                }
            }

        return filterliste;
    }

    public void rechercherversement(){

        binding.searchversement.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                ArrayList<VersementsModel> versements = ListeversementFragment.this.getFilter(newText);
                adapter = new RecycleViewVersementAdapter(getContext(),versements );
                binding.lstviewversement.setAdapter(adapter);
                return false;
            }
        });
    }



    @Override
    public void onResume() {
        super.onResume();
        if (!sessionManagement.getSession()){
            Intent intent = new Intent(getActivity(), MainActivity.class);
            startActivity(intent);
        }
    }

}