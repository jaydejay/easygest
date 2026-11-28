package com.jay.easygest.vue.ui.versementacc;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.jay.easygest.databinding.FragmentListeVersementaccBinding;
import com.jay.easygest.model.VersementsaccModel;
import com.jay.easygest.outils.MesOutils;

import java.util.ArrayList;
import java.util.Date;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link ListeVersementaccFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class  ListeVersementaccFragment extends Fragment {
    private FragmentListeVersementaccBinding binding;

    private VersementaccViewModel versementaccViewModel;

    public ListeVersementaccFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @return A new instance of fragment ListeVersementaccFragment.
     */
    public static ListeVersementaccFragment newInstance() {
        return new ListeVersementaccFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
         versementaccViewModel = new ViewModelProvider(this).get(VersementaccViewModel.class);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentListeVersementaccBinding.inflate(getLayoutInflater());
        RecyclerView recyclerView = binding.lstviewversementacc;
        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(layoutManager);
        creerliste();
        rechercherversement();
        return binding.getRoot();
    }

    public void creerliste(){
        versementaccViewModel.getMlisteversementacc().observe(getViewLifecycleOwner(), versementsaccModels -> {
            RecycleViewVersementaccAdapter adapter = new RecycleViewVersementaccAdapter(getContext() , versementsaccModels);
            binding.lstviewversementacc.setAdapter(adapter);
        });
    }

    public void rechercherversement(){

        binding.searchversementacc.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                ArrayList<VersementsaccModel> versements = ListeVersementaccFragment.this.getFilter(newText);
               RecycleViewVersementaccAdapter adapter = new RecycleViewVersementaccAdapter(getContext(),versements );
                binding.lstviewversementacc.setAdapter(adapter);
                return false;
            }
        });
    }

    public ArrayList<VersementsaccModel> getFilter(String mtext){
        ArrayList<VersementsaccModel> filterliste = new ArrayList<>();
        versementaccViewModel.getMlisteversementacc().observe(getViewLifecycleOwner(), versementsaccModels -> {
            for (VersementsaccModel versement: versementsaccModels) {
                if (MesOutils.convertDateToString(new Date(versement.getDateversement())).contains(mtext) || String.valueOf(versement.getSommeverse()).contains(mtext) ){
                    filterliste.add(versement);
                }
            }
        });

        return filterliste;
    }


}